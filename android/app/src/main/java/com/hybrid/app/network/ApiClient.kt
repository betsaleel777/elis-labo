package com.hybrid.app.network

import com.hybrid.app.models.ClientServer
import com.hybrid.app.models.Credentials
import com.hybrid.app.models.SenaiteResponse
import com.hybrid.app.models.UserProfile
import kotlinx.serialization.SerializationException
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
object ApiClient {

    /**
     * GET <base>/login?__ac_name=…&__ac_password=… — sans en-tête Basic.
     *
     * Rend la valeur du champ "authenticated" : un 200 ne suffit pas à conclure,
     * car SENAITE peut répondre 200 avec authenticated: false.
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

    fun currentUser(): ApiResult<UserProfile> =
        ApiTransport.get("users/current") { body ->
            apiJson.decodeFromString<SenaiteResponse<UserProfile>>(body)
                .items
                .firstOrNull()
                ?: throw SerializationException("Réponse sans utilisateur")
        }

    /**
     * GET <base>/clients?complete=true&limit=1000 — la liste pour le menu déroulant.
     *
     * `limit` est explicite : senaite.jsonapi pagine par défaut, et une liste
     * tronquée n'apparaîtrait sous la forme d'aucune erreur.
     */
    fun getClientSelectList(): ApiResult<List<ClientServer>> =
        ApiTransport.get(
            path = "clients",
            params = mapOf("complete" to "true", "limit" to "1000"),
        ) { body ->
            apiJson.decodeFromString<SenaiteResponse<ClientServer>>(body).items
        }
}
