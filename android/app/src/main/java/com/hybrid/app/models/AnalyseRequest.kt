package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.ResultRow
import io.github.kormium.Table
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

enum class SyncStatus {PENDING, SYNCED, FAIL}

/**
 * Raison d'un envoi non abouti, stockée telle quelle dans `sync_error` et rendue au
 * web dans `syncError`. C'est un code, jamais une phrase : la traduction est faite
 * côté front (voir app/utils/analyse-request.ts), pour n'avoir qu'un seul endroit à
 * tenir à jour quand l'application passera en multilingue.
 */
enum class SyncErrorCode {
    /** Pas de réseau au moment de l'envoi : la ligne reste en attente. */
    OFFLINE,
    /** Session expirée côté serveur : la ligne reste en attente. */
    UNAUTHORIZED,
    /** 5xx : la ligne reste en attente, un renvoi peut aboutir. */
    SERVER_ERROR,
    /** Déjà envoyée ou déjà en échec : rien à faire. */
    ALREADY_PROCESSED,
    /** Le client de la demande n'est plus en base locale : relancer la mise à jour. */
    CLIENT_NOT_FOUND,
    /** Refus définitif : l'adresse enregistrée ne convient pas. */
    INVALID_URL,
    /** Refus définitif : le serveur a répondu autre chose que le JSON attendu. */
    INVALID_RESPONSE,
}

@Serializable
data class AnalyseRequest(
    val id: Long,
    val clientUid: String,
    val clientLabel: String?,
    val contactUid: String,
    val contactLabel: String?,
    val ccContactUids: List<String>,
    val ccEmails: String?,
    val numberOfSamples: Int,
    val clientSampleId: String?,
    val primarySampleUid: String?,
    val composed: Boolean,
    val dateSampled: LocalDate,
    val sampleTypeUid: String,
    val sampleTypeLabel: String?,
    val samplePointUid: String?,
    val samplePointLabel: String?,
    val samplingDeviationUid: String?,
    val environmentalConditions: String?,
    val sampleConditionUid: String?,
    val containerUid: String?,
    val preservationUid: String?,
    val preservationDate: LocalDate?,
    val storedByUid: String?,
    val storageLocationUid: String?,
    val analysisServiceUids: List<String>,
    val sampleTemplateUid: String?,
    val analysisProfileUids: List<String>,
    val analysisSpecificationUid: String?,
    val publicationSpecificationUid: String?,
    val clientOrderNumber: String?,
    val clientReference: String?,
    val priority: Int,
    val excludeFromInvoice: Boolean,
    val batchSubGroupUid: String?,
    val remarks: String?,
    val internalUse: Boolean,
    val status: SyncStatus,
    val remoteUid: String?,
    val syncError: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

@Serializable
data class AnalyseRequestInput(
    val id: Long? = null,
    val clientUid: String,
    val clientLabel: String? = null,
    val contactUid: String,
    val contactLabel: String? = null,
    val ccContactUids: List<String> = emptyList(),
    val ccEmails: String? = null,
    val numberOfSamples: Int = 1,
    val clientSampleId: String? = null,
    val primarySampleUid: String? = null,
    val composed: Boolean = false,
    val dateSampled: LocalDate,
    val sampleTypeUid: String,
    val sampleTypeLabel: String? = null,
    val samplePointUid: String? = null,
    val samplePointLabel: String? = null,
    val samplingDeviationUid: String? = null,
    val environmentalConditions: String? = null,
    val sampleConditionUid: String? = null,
    val containerUid: String? = null,
    val preservationUid: String? = null,
    val preservationDate: LocalDate? = null,
    val storedByUid: String? = null,
    val storageLocationUid: String? = null,
    val analysisServiceUids: List<String> = emptyList(),
    val sampleTemplateUid: String? = null,
    val analysisProfileUids: List<String> = emptyList(),
    val analysisSpecificationUid: String? = null,
    val publicationSpecificationUid: String? = null,
    val clientOrderNumber: String? = null,
    val clientReference: String? = null,
    val priority: Int = 3,
    val excludeFromInvoice: Boolean = false,
    val batchSubGroupUid: String? = null,
    val remarks: String? = null,
    val internalUse: Boolean = false,
)

class AnalyseRequestEntity : Entity() {
    // Étape 1 : Client et échantillon
    var id by AnalyseRequestTable.id
    var clientUid by AnalyseRequestTable.clientUid
    var clientLabel by AnalyseRequestTable.clientLabel
    var contactUid by AnalyseRequestTable.contactUid
    var contactLabel by AnalyseRequestTable.contactLabel
    var ccContactUids by AnalyseRequestTable.ccContactUids
    var ccEmails by AnalyseRequestTable.ccEmails
    var numberOfSamples by AnalyseRequestTable.numberOfSamples
    var clientSampleId by AnalyseRequestTable.clientSampleId
    var primarySampleUid by AnalyseRequestTable.primarySampleUid
    var composed by AnalyseRequestTable.composed

    // Étape 2 : Prélèvement et conservation
    var dateSampled by AnalyseRequestTable.dateSampled
    var sampleTypeUid by AnalyseRequestTable.sampleTypeUid
    var sampleTypeLabel by AnalyseRequestTable.sampleTypeLabel
    var samplePointUid by AnalyseRequestTable.samplePointUid
    var samplePointLabel by AnalyseRequestTable.samplePointLabel
    var samplingDeviationUid by AnalyseRequestTable.samplingDeviationUid
    var environmentalConditions by AnalyseRequestTable.environmentalConditions
    var sampleConditionUid by AnalyseRequestTable.sampleConditionUid
    var containerUid by AnalyseRequestTable.containerUid
    var preservationUid by AnalyseRequestTable.preservationUid
    var preservationDate by AnalyseRequestTable.preservationDate
    var storedByUid by AnalyseRequestTable.storedByUid
    var storageLocationUid by AnalyseRequestTable.storageLocationUid

    // Étape 3 : Analyses
    var analysisServiceUids by AnalyseRequestTable.analysisServiceUids
    var sampleTemplateUid by AnalyseRequestTable.sampleTemplateUid
    var analysisProfileUids by AnalyseRequestTable.analysisProfileUids
    var analysisSpecificationUid by AnalyseRequestTable.analysisSpecificationUid
    var publicationSpecificationUid by AnalyseRequestTable.publicationSpecificationUid

    // Étape 4 : Références et finalisation
    var clientOrderNumber by AnalyseRequestTable.clientOrderNumber
    var clientReference by AnalyseRequestTable.clientReference
    var priority by AnalyseRequestTable.priority
    var excludeFromInvoice by AnalyseRequestTable.excludeFromInvoice
    var batchSubGroupUid by AnalyseRequestTable.batchSubGroupUid
    var remarks by AnalyseRequestTable.remarks
    var internalUse by AnalyseRequestTable.internalUse

    // Métadonnées locales
    var status by AnalyseRequestTable.status
    var remoteUid by AnalyseRequestTable.remoteUid
    var syncError by AnalyseRequestTable.syncError
    var createdAt by AnalyseRequestTable.createdAt
    var updatedAt by AnalyseRequestTable.updatedAt
}

/**
 * Les noms SQL sont donnés explicitement : sans eux kormium prend le nom de la
 * propriété, et la table est en snake_case (« table analyse_requests has no column
 * named clientUid »). Les tables de référence s'en passent parce que leurs colonnes
 * sont des mots simples, identiques dans les deux conventions.
 */
object AnalyseRequestTable : Table<App, AnalyseRequestEntity>("analyse_requests", ::AnalyseRequestEntity) {
    val id by Column.Long("id").primaryKey()
    val clientUid by Column.Text("client_uid")
    val clientLabel by Column.Text("client_label").nullable()
    val contactUid by Column.Text("contact_uid")
    val contactLabel by Column.Text("contact_label").nullable()
    val ccContactUids by Column.Text("cc_contact_uids")                      // JSON
    val ccEmails by Column.Text("cc_emails").nullable()
    val numberOfSamples by Column.Int("number_of_samples")
    val clientSampleId by Column.Text("client_sample_id").nullable()
    val primarySampleUid by Column.Text("primary_sample_uid").nullable()
    val composed by Column.Boolean("composed")

    val dateSampled by Column.LocalDate("date_sampled")
    val sampleTypeUid by Column.Text("sample_type_uid")
    val sampleTypeLabel by Column.Text("sample_type_label").nullable()
    val samplePointUid by Column.Text("sample_point_uid").nullable()
    val samplePointLabel by Column.Text("sample_point_label").nullable()
    val samplingDeviationUid by Column.Text("sampling_deviation_uid").nullable()
    val environmentalConditions by Column.Text("environmental_conditions").nullable()
    val sampleConditionUid by Column.Text("sample_condition_uid").nullable()
    val containerUid by Column.Text("container_uid").nullable()
    val preservationUid by Column.Text("preservation_uid").nullable()
    val preservationDate by Column.LocalDate("preservation_date").nullable()
    val storedByUid by Column.Text("stored_by_uid").nullable()
    val storageLocationUid by Column.Text("storage_location_uid").nullable()

    val analysisServiceUids by Column.Text("analysis_service_uids")          // JSON
    val sampleTemplateUid by Column.Text("sample_template_uid").nullable()
    val analysisProfileUids by Column.Text("analysis_profile_uids")          // JSON
    val analysisSpecificationUid by Column.Text("analysis_specification_uid").nullable()
    val publicationSpecificationUid by Column.Text("publication_specification_uid").nullable()

    val clientOrderNumber by Column.Text("client_order_number").nullable()
    val clientReference by Column.Text("client_reference").nullable()
    val priority by Column.Int("priority")
    val excludeFromInvoice by Column.Boolean("exclude_from_invoice")
    val batchSubGroupUid by Column.Text("batch_sub_group_uid").nullable()
    val remarks by Column.Text("remarks").nullable()
    val internalUse by Column.Boolean("internal_use")

    val status by Column.Text("status")
    val remoteUid by Column.Text("remote_uid").nullable()
    val syncError by Column.Text("sync_error").nullable()
    val createdAt by Column.LocalDateTime("created_at")
    val updatedAt by Column.LocalDateTime("updated_at")
}

fun AnalyseRequestEntity.toAnalyseRequest() = AnalyseRequest(
    id = id,
    clientUid = clientUid,
    clientLabel = clientLabel,
    contactUid = contactUid,
    contactLabel = contactLabel,
    ccContactUids = Json.decodeFromString(ccContactUids),
    ccEmails = ccEmails,
    numberOfSamples = numberOfSamples,
    clientSampleId = clientSampleId,
    primarySampleUid = primarySampleUid,
    composed = composed,
    dateSampled = dateSampled,
    sampleTypeUid = sampleTypeUid,
    sampleTypeLabel = sampleTypeLabel,
    samplePointUid = samplePointUid,
    samplePointLabel = samplePointLabel,
    samplingDeviationUid = samplingDeviationUid,
    environmentalConditions = environmentalConditions,
    sampleConditionUid = sampleConditionUid,
    containerUid = containerUid,
    preservationUid = preservationUid,
    preservationDate = preservationDate,
    storedByUid = storedByUid,
    storageLocationUid = storageLocationUid,
    analysisServiceUids = Json.decodeFromString(analysisServiceUids),
    sampleTemplateUid = sampleTemplateUid,
    analysisProfileUids = Json.decodeFromString(analysisProfileUids),
    analysisSpecificationUid = analysisSpecificationUid,
    publicationSpecificationUid = publicationSpecificationUid,
    clientOrderNumber = clientOrderNumber,
    clientReference = clientReference,
    priority = priority,
    excludeFromInvoice = excludeFromInvoice,
    batchSubGroupUid = batchSubGroupUid,
    remarks = remarks,
    internalUse = internalUse,
    status = SyncStatus.valueOf(status.uppercase()),
    remoteUid = remoteUid,
    syncError = syncError,
    createdAt = createdAt,
    updatedAt = updatedAt,
)