package com.hybrid.app.network

import com.hybrid.app.models.AnalysisProfileServer
import com.hybrid.app.models.AnalysisRequestCreated
import com.hybrid.app.models.AnalysisRequestPayload
import com.hybrid.app.models.AnalysisServiceServer
import com.hybrid.app.models.AnalysisSpecificationServer
import com.hybrid.app.models.ClientServer
import com.hybrid.app.models.ContactLocal
import com.hybrid.app.models.ContactServer
import com.hybrid.app.models.Credentials
import com.hybrid.app.models.LabContactServer
import com.hybrid.app.models.SampleConditionServer
import com.hybrid.app.models.SampleContainerServer
import com.hybrid.app.models.SamplePointServer
import com.hybrid.app.models.SamplePreservationServer
import com.hybrid.app.models.SampleTypeServer
import com.hybrid.app.models.SamplingDeviationServer
import com.hybrid.app.models.StorageLocationServer
import com.hybrid.app.models.SenaiteResponse
import com.hybrid.app.models.UserProfile
import com.hybrid.app.models.VersionResponse
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

/**
 * Routes d'authentification de senaite.jsonapi.
 *
 * Quand tu ajouteras les autres domaines, crée un fichier par domaine
 * (AnalyseRequestApi.kt, ReferenceApi.kt) plutôt que de faire grossir celui-ci.
 */
/** Écriture : les champs nuls sont omis plutôt qu'envoyés à SENAITE. */
private val writeJson = Json { explicitNulls = false }

object ApiClient {

    fun check(url: String): ApiResult<Boolean> =
        ApiTransport.probe(url, path = "version") { body ->
            apiJson.decodeFromString<VersionResponse>(body)
            true
        }
    /**
     * SENAITE peut répondre 200 avec authenticated: false.
     */
    fun login(credentials: Credentials): ApiResult<Boolean> =
        ApiTransport.login(credentials) { body ->
            val root = apiJson.parseToJsonElement(body) as? JsonObject
                ?: throw SerializationException("Réponse de /login inattendue")

            // Tolère les deux formes : { items: [ {...} ] } ou { ... } directement
            val node = (root["items"] as? JsonArray)?.firstOrNull() as? JsonObject ?: root

            (node["authenticated"] as? JsonPrimitive)?.booleanOrNull
                ?: throw SerializationException("Champ 'authenticated' absent de /login")
        }

    fun createAnalysisRequest(payload: AnalysisRequestPayload): ApiResult<AnalysisRequestCreated> =
        ApiTransport.post(
            path = "AnalysisRequest/create",
            body = writeJson.encodeToString(AnalysisRequestPayload.serializer(), payload),
        ) { body ->
            apiJson.decodeFromString<SenaiteResponse<AnalysisRequestCreated>>(body)
                .items
                .firstOrNull()
                ?: throw SerializationException("Création sans demande en retour")
        }

    fun currentUser(): ApiResult<UserProfile> =
        ApiTransport.get("users/current") { body ->
            apiJson.decodeFromString<SenaiteResponse<UserProfile>>(body)
                .items
                .firstOrNull()
                ?: throw SerializationException("Réponse sans utilisateur")
        }

    fun getClientSelectList(): ApiResult<List<ClientServer>> =
        ApiTransport.get(
            path = "Client",
            params = mapOf("complete" to "true", "limit" to "1000"),
        ) { body ->
            apiJson.decodeFromString<SenaiteResponse<ClientServer>>(body).items
        }

    fun getContactSelectList(): ApiResult<List<ContactServer>> =
        ApiTransport.get(
            path = "Contact",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
            body -> apiJson.decodeFromString<SenaiteResponse<ContactServer>>(body).items
        }

    fun getSampleTypeSelectList(): ApiResult<List<SampleTypeServer>> =
        ApiTransport.get(
            path = "SampleType",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
            body -> apiJson.decodeFromString<SenaiteResponse<SampleTypeServer>>(body).items
        }

    fun getSamplePointSelectList(): ApiResult<List<SamplePointServer>> =
        ApiTransport.get(
            path = "SamplePoint",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<SamplePointServer>>(body).items
        }

    fun getSamplePreservationSelectList(): ApiResult<List<SamplePreservationServer>> =
        ApiTransport.get(
            path = "SamplePreservation",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<SamplePreservationServer>>(body).items
        }

    fun getStorageLocationSelectList(): ApiResult<List<StorageLocationServer>> =
        ApiTransport.get(
            path = "StorageLocation",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<StorageLocationServer>>(body).items
        }

    fun getSampleConditionSelectList(): ApiResult<List<SampleConditionServer>> =
        ApiTransport.get(
            path = "SampleCondition",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<SampleConditionServer>>(body).items
        }

    fun getSampleContainerSelectList(): ApiResult<List<SampleContainerServer>> =
        ApiTransport.get(
            path = "SampleContainer",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<SampleContainerServer>>(body).items
        }

    fun getSamplingDeviationSelectList(): ApiResult<List<SamplingDeviationServer>> =
        ApiTransport.get(
            path = "SamplingDeviation",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<SamplingDeviationServer>>(body).items
        }

    fun getAnalysisSpecificationSelectList(): ApiResult<List<AnalysisSpecificationServer>> =
        ApiTransport.get(
            path = "AnalysisSpec",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<AnalysisSpecificationServer>>(body).items
        }

    /**
     * Les contacts du laboratoire, distincts des « Contact » qui sont ceux des clients.
     */
    fun getLabContactSelectList(): ApiResult<List<LabContactServer>> =
        ApiTransport.get(
            path = "LabContact",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<LabContactServer>>(body).items
        }

    /**
     * Les prestations du catalogue du laboratoire : le champ « Analyses de
     * laboratoire » de la demande.
     */
    fun getAnalysisServiceSelectList(): ApiResult<List<AnalysisServiceServer>> =
        ApiTransport.get(
            path = "AnalysisService",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<AnalysisServiceServer>>(body).items
        }

    fun getAnalysisProfileSelectList(): ApiResult<List<AnalysisProfileServer>> =
        ApiTransport.get(
            path = "AnalysisProfile",
            params = mapOf("complete" to "true", "limit" to "1000")
        ) {
                body -> apiJson.decodeFromString<SenaiteResponse<AnalysisProfileServer>>(body).items
        }

}
