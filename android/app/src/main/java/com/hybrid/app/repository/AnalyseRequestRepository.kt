package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.AnalyseRequest
import com.hybrid.app.models.AnalyseRequestEntity
import com.hybrid.app.models.AnalyseRequestInput
import com.hybrid.app.models.AnalyseRequestTable
import com.hybrid.app.models.SyncStatus
import com.hybrid.app.models.toAnalyseRequest
import io.github.kormium.autocommit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlin.time.Clock

object AnalyseRequestRepository {
    fun all(): List<AnalyseRequest> = db.autocommit {  AnalyseRequestTable.find {}.map{it.toAnalyseRequest()} }

    fun create(input: AnalyseRequestInput): AnalyseRequest  = db.autocommit {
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
            status = SyncStatus.PENDING.toString()
            remoteUid = null
            syncError = null
            createdAt = now
            updatedAt = now
        }).toAnalyseRequest()
    }
}