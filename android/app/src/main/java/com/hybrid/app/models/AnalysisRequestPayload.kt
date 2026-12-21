package com.hybrid.app.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Corps posté sur `AnalysisRequest/create`.
 *
 * Les références partent en UID nu, en chaîne — pas en objet `{"uid": …}` comme la
 * lecture les rend. Les champs nuls sont omis du JSON (explicitNulls = false).
 */
@Serializable
data class AnalysisRequestPayload(
    @SerialName("parent_path") val parentPath: String,
    @SerialName("Client") val client: String,
    @SerialName("Contact") val contact: String,
    @SerialName("DateSampled") val dateSampled: String,
    @SerialName("SampleType") val sampleType: String,
    @SerialName("Analyses") val analyses: List<String> = emptyList(),

    @SerialName("CCContact") val ccContact: List<String>? = null,
    @SerialName("CCEmails") val ccEmails: String? = null,
    @SerialName("ClientSampleID") val clientSampleId: String? = null,
    @SerialName("ClientReference") val clientReference: String? = null,
    @SerialName("ClientOrderNumber") val clientOrderNumber: String? = null,
    @SerialName("Composite") val composite: Boolean? = null,
    @SerialName("SamplePoint") val samplePoint: String? = null,
    @SerialName("SamplingDeviation") val samplingDeviation: String? = null,
    @SerialName("SampleCondition") val sampleCondition: String? = null,
    @SerialName("EnvironmentalConditions") val environmentalConditions: String? = null,
    @SerialName("Container") val container: String? = null,
    @SerialName("Preservation") val preservation: String? = null,
    @SerialName("DatePreserved") val datePreserved: String? = null,
    @SerialName("StorageLocation") val storageLocation: String? = null,
    @SerialName("Profiles") val profiles: List<String>? = null,
    @SerialName("Template") val template: String? = null,
    @SerialName("Specification") val specification: String? = null,
    @SerialName("PublicationSpecification") val publicationSpecification: String? = null,
    /** SENAITE attend une chaîne, « 1 » à « 5 ». */
    @SerialName("Priority") val priority: String? = null,
    @SerialName("Remarks") val remarks: String? = null,
    @SerialName("InternalUse") val internalUse: Boolean? = null,
)

/** Une liste vide est omise plutôt qu'envoyée comme `[]`. */
private fun List<String>.orNullIfEmpty() = takeIf { it.isNotEmpty() }

fun AnalyseRequest.toPayload(parentPath: String) = AnalysisRequestPayload(
    parentPath = parentPath,
    client = clientUid,
    contact = contactUid,
    dateSampled = dateSampled.toString(),
    sampleType = sampleTypeUid,
    analyses = analysisServiceUids,
    ccContact = ccContactUids.orNullIfEmpty(),
    ccEmails = ccEmails,
    clientSampleId = clientSampleId,
    clientReference = clientReference,
    clientOrderNumber = clientOrderNumber,
    composite = composed,
    samplePoint = samplePointUid,
    samplingDeviation = samplingDeviationUid,
    sampleCondition = sampleConditionUid,
    environmentalConditions = environmentalConditions,
    container = containerUid,
    preservation = preservationUid,
    datePreserved = preservationDate?.toString(),
    storageLocation = storageLocationUid,
    profiles = analysisProfileUids.orNullIfEmpty(),
    template = sampleTemplateUid,
    specification = analysisSpecificationUid,
    publicationSpecification = publicationSpecificationUid,
    priority = priority.toString(),
    remarks = remarks,
    internalUse = internalUse,
)

/** Ce qu'on retient de la réponse : l'UID distant, qui devient `remote_uid`. */
@Serializable
data class AnalysisRequestCreated(
    val uid: String,
    val id: String,
)
