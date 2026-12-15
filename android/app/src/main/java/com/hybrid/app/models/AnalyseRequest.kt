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

object AnalyseRequestTable : Table<App, AnalyseRequestEntity>("analyse_requests", ::AnalyseRequestEntity) {
    val id by Column.Long().primaryKey()
    val clientUid by Column.Text()
    val clientLabel by Column.Text().nullable()
    val contactUid by Column.Text()
    val contactLabel by Column.Text().nullable()
    val ccContactUids by Column.Text()                      // JSON
    val ccEmails by Column.Text().nullable()
    val numberOfSamples by Column.Int()
    val clientSampleId by Column.Text().nullable()
    val primarySampleUid by Column.Text().nullable()
    val composed by Column.Boolean()

    val dateSampled by Column.LocalDate()
    val sampleTypeUid by Column.Text()
    val sampleTypeLabel by Column.Text().nullable()
    val samplePointUid by Column.Text().nullable()
    val samplePointLabel by Column.Text().nullable()
    val samplingDeviationUid by Column.Text().nullable()
    val environmentalConditions by Column.Text().nullable()
    val sampleConditionUid by Column.Text().nullable()
    val containerUid by Column.Text().nullable()
    val preservationUid by Column.Text().nullable()
    val preservationDate by Column.LocalDate().nullable()
    val storedByUid by Column.Text().nullable()
    val storageLocationUid by Column.Text().nullable()

    val analysisServiceUids by Column.Text()                // JSON
    val sampleTemplateUid by Column.Text().nullable()
    val analysisProfileUids by Column.Text()                // JSON
    val analysisSpecificationUid by Column.Text().nullable()
    val publicationSpecificationUid by Column.Text().nullable()

    val clientOrderNumber by Column.Text().nullable()
    val clientReference by Column.Text().nullable()
    val priority by Column.Int()
    val excludeFromInvoice by Column.Boolean()
    val batchSubGroupUid by Column.Text().nullable()
    val remarks by Column.Text().nullable()
    val internalUse by Column.Boolean()

    val status by Column.Text()
    val remoteUid by Column.Text().nullable()
    val syncError by Column.Text().nullable()
    val createdAt by Column.LocalDateTime()
    val updatedAt by Column.LocalDateTime()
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