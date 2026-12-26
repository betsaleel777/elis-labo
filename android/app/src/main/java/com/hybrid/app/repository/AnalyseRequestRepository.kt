package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.AnalyseRequest
import com.hybrid.app.models.AnalyseRequestEntity
import com.hybrid.app.models.AnalyseRequestInput
import com.hybrid.app.models.AnalyseRequestTable
import com.hybrid.app.models.SyncErrorCode
import com.hybrid.app.models.SyncStatus
import com.hybrid.app.models.toAnalyseRequest
import com.hybrid.app.models.toPayload
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import com.hybrid.app.network.isOnline
import io.github.kormium.autocommit
import io.github.kormium.eq
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlin.time.Clock

/**
 * Issue d'un envoi, pour le compte rendu rendu au web. Les raisons sont des codes
 * (`SyncErrorCode`), pas des phrases : c'est le front qui les traduit.
 */
sealed interface SyncOutcome {
    data class Sent(val remoteUid: String, val remoteId: String) : SyncOutcome
    /** Rien envoyé, la ligne reste en attente : hors ligne, erreur serveur, session expirée. */
    data class Postponed(val reason: SyncErrorCode) : SyncOutcome
    /** Refus définitif : la ligne passe en échec, l'utilisateur doit corriger. */
    data class Failed(val reason: SyncErrorCode) : SyncOutcome
    data object NotFound : SyncOutcome
}

object AnalyseRequestRepository {

    private val pendingStatus = SyncStatus.PENDING.name.lowercase()

    fun all(): List<AnalyseRequest> =
        db.autocommit { AnalyseRequestTable.find {}.map { it.toAnalyseRequest() } }

    fun byId(id: Long): AnalyseRequest? =
        db.autocommit { AnalyseRequestTable.findOne { where { AnalyseRequestTable.id eq id } } }
            ?.toAnalyseRequest()

    fun pending(): List<AnalyseRequest> = db.autocommit {
        AnalyseRequestTable
            .find { where { AnalyseRequestTable.status eq pendingStatus } }
            .map { it.toAnalyseRequest() }
    }

    fun create(input: AnalyseRequestInput): AnalyseRequest = db.autocommit {
        val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        AnalyseRequestTable.insert(AnalyseRequestEntity().apply {
            // Étape 1 : Client et échantillon
            clientUid = input.clientUid
            clientLabel = input.clientLabel
            contactUid = input.contactUid
            contactLabel = input.contactLabel
            ccContactUids = Json.encodeToString(input.ccContactUids)
            ccEmails = input.ccEmails
            numberOfSamples = input.numberOfSamples
            clientSampleId = input.clientSampleId
            primarySampleUid = input.primarySampleUid
            composed = input.composed

            // Étape 2 : Prélèvement et conservation
            dateSampled = input.dateSampled
            sampleTypeUid = input.sampleTypeUid
            sampleTypeLabel = input.sampleTypeLabel
            samplePointUid = input.samplePointUid
            samplePointLabel = input.samplePointLabel
            samplingDeviationUid = input.samplingDeviationUid
            environmentalConditions = input.environmentalConditions
            sampleConditionUid = input.sampleConditionUid
            containerUid = input.containerUid
            preservationUid = input.preservationUid
            preservationDate = input.preservationDate
            storedByUid = input.storedByUid
            storageLocationUid = input.storageLocationUid

            // Étape 3 : Analyses
            analysisServiceUids = Json.encodeToString(input.analysisServiceUids)
            sampleTemplateUid = input.sampleTemplateUid
            analysisProfileUids = Json.encodeToString(input.analysisProfileUids)
            analysisSpecificationUid = input.analysisSpecificationUid
            publicationSpecificationUid = input.publicationSpecificationUid

            // Étape 4 : Références et finalisation
            clientOrderNumber = input.clientOrderNumber
            clientReference = input.clientReference
            priority = input.priority
            excludeFromInvoice = input.excludeFromInvoice
            batchSubGroupUid = input.batchSubGroupUid
            remarks = input.remarks
            internalUse = input.internalUse

            // Métadonnées locales (jamais fournies par le JS)
            // Minuscules, comme le défaut SQL : la file se lit par `status eq "pending"`,
            // et une casse divergente la rendrait invisible.
            status = pendingStatus
            remoteUid = null
            syncError = null
            createdAt = now
            updatedAt = now
        }, returning = true).toAnalyseRequest()
    }

    /**
     * Envoie une demande en attente. Ne fait rien si le réseau est absent : la ligne
     * reste en attente et sera reprise au prochain appel.
     */
    fun sync(id: Long): SyncOutcome {
        if (!isOnline()) return SyncOutcome.Postponed(SyncErrorCode.OFFLINE)

        val request = byId(id) ?: return SyncOutcome.NotFound
        if (request.status != SyncStatus.PENDING) {
            return SyncOutcome.Postponed(SyncErrorCode.ALREADY_PROCESSED)
        }

        val client = ClientRepository.byUid(request.clientUid)
            ?: return SyncOutcome.Failed(SyncErrorCode.CLIENT_NOT_FOUND)

        return when (val result = ApiClient.createAnalysisRequest(request.toPayload(client.path))) {
            is ApiResult.Ok -> {
                markSynced(id, result.value.uid)
                SyncOutcome.Sent(result.value.uid, result.value.id)
            }
            // Transitoires : la ligne reste en attente, rien n'est marqué.
            ApiResult.Offline -> SyncOutcome.Postponed(SyncErrorCode.OFFLINE)
            ApiResult.Unauthorized -> SyncOutcome.Postponed(SyncErrorCode.UNAUTHORIZED)
            is ApiResult.ServerError -> SyncOutcome.Postponed(SyncErrorCode.SERVER_ERROR)
            // Définitifs : le corps posté ne convient pas, un renvoi n'y changerait rien.
            ApiResult.InvalidUrl -> markFailed(id, SyncErrorCode.INVALID_URL)
            ApiResult.InvalidResponse -> markFailed(id, SyncErrorCode.INVALID_RESPONSE)
        }
    }

    /** Envoie toutes les demandes en attente, dans l'ordre de création. */
    fun syncAll(): List<Pair<Long, SyncOutcome>> {
        if (!isOnline()) return emptyList()
        return pending().sortedBy { it.createdAt }.map { it.id to sync(it.id) }
    }

    private fun markSynced(id: Long, uid: String) = db.autocommit {
        AnalyseRequestTable.update(
            AnalyseRequestEntity().apply {
                status = SyncStatus.SYNCED.name.lowercase()
                remoteUid = uid
                syncError = null
                updatedAt = Clock.System.now().toLocalDateTime(TimeZone.UTC)
            }
        ) { where { AnalyseRequestTable.id eq id } }
    }

    private fun markFailed(id: Long, reason: SyncErrorCode): SyncOutcome {
        db.autocommit {
            AnalyseRequestTable.update(
                AnalyseRequestEntity().apply {
                    status = SyncStatus.FAIL.name.lowercase()
                    syncError = reason.name
                    updatedAt = Clock.System.now().toLocalDateTime(TimeZone.UTC)
                }
            ) { where { AnalyseRequestTable.id eq id } }
        }
        return SyncOutcome.Failed(reason)
    }
}
