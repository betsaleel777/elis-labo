package com.hybrid.app.network

import com.hybrid.app.models.Credentials
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Request
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Ok<T>(val value: T) : ApiResult<T>
    data object Unauthorized : ApiResult<Nothing>
    data class ServerError(val code: Int) : ApiResult<Nothing>
    data object Offline : ApiResult<Nothing>
    data object InvalidUrl : ApiResult<Nothing>
    data object InvalidResponse : ApiResult<Nothing>
}

/** SENAITE renvoie bien plus de champs que ceux qu'on déclare. */
internal val apiJson = Json { ignoreUnknownKeys = true }

internal object ApiTransport {

    /**
     * Contrôle des identifiants : GET <base>/login?__ac_name=…&__ac_password=…
     *
     * Volontairement SANS en-tête Authorization : ici ce sont les paramètres
     * d'URL qui portent les identifiants. Mélanger les deux mécanismes
     * empêcherait de savoir lequel a authentifié l'utilisateur.
     *
     * C'est le seul endroit du projet qui connaisse __ac_name et __ac_password.
     */
    fun <T> login(
        credentials: Credentials,
        parse: (String) -> T
    ): ApiResult<T> {
        val url = ApiConfig.baseUrl(credentials)
            ?.newBuilder()
            ?.addPathSegments("login")
            ?.addQueryParameter("__ac_name", credentials.username)
            ?.addQueryParameter("__ac_password", credentials.password)
            ?.build()
            ?: return ApiResult.InvalidUrl

        return execute(Request.Builder().url(url).build(), parse)
    }

    /**
     * GET authentifié en Basic Auth, pour toutes les requêtes de données.
     * Le chemin est relatif à la racine de l'API, sans barre oblique
     * initiale : "users/current", "analysisrequest".
     */
    fun <T> get(
        path: String,
        credentials: Credentials,
        parse: (String) -> T
    ): ApiResult<T> {
        val url = ApiConfig.baseUrl(credentials)
            ?.newBuilder()
            ?.addPathSegments(path.trim('/'))
            ?.build()
            ?: return ApiResult.InvalidUrl

        val request = Request.Builder()
            .url(url)
            .header(
                "Authorization",
                okhttp3.Credentials.basic(credentials.username, credentials.password)
            )
            .build()

        return execute(request, parse)
    }

    /** Exécution et traduction des erreurs, communes aux deux entrées. */
    private fun <T> execute(request: Request, parse: (String) -> T): ApiResult<T> =
        try {
            http.newCall(request).execute().use { response ->
                when {
                    response.isSuccessful -> ApiResult.Ok(parse(response.body?.string().orEmpty()))
                    response.code == 401 -> ApiResult.Unauthorized
                    else -> ApiResult.ServerError(response.code)
                }
            }
        } catch (e: IOException) {
            // Pas de réseau, DNS introuvable, délai dépassé
            ApiResult.Offline
        } catch (e: SerializationException) {
            // Réponse reçue mais illisible
            ApiResult.InvalidResponse
        }
}
