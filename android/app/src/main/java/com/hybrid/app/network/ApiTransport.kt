package com.hybrid.app.network

import com.hybrid.app.models.Credentials
import com.hybrid.app.security.CredentialStore
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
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

private val jsonMediaType = "application/json".toMediaType()

internal object ApiTransport {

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
     * Appel public, sur une adresse pas encore enregistrée : aucun identifiant
     * n'est lu ni envoyé. Sert à sonder une instance avant la connexion.
     */
    fun <T> probe(
        url: String,
        path: String,
        parse: (String) -> T
    ): ApiResult<T> {
        val target = ApiConfig.baseUrl(url)
            ?.newBuilder()
            ?.addPathSegments(path.trim('/'))
            ?.build()
            ?: return ApiResult.InvalidUrl

        return execute(Request.Builder().url(target).build(), parse)
    }

    fun <T> get(
        path: String,
        params: Map<String, String> = emptyMap(),
        parse: (String) -> T
    ): ApiResult<T> {
        val credentials = CredentialStore.read() ?: return ApiResult.Unauthorized

        val url = ApiConfig.baseUrl(credentials)
            ?.newBuilder()
            ?.addPathSegments(path.trim('/'))
            ?.apply { params.forEach { (name, value) -> addQueryParameter(name, value) } }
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

    /**
     * POST avec un corps JSON déjà sérialisé. Même contrat que [get] : l'appelant
     * fournit le chemin et la lecture de la réponse.
     */
    fun <T> post(
        path: String,
        body: String,
        parse: (String) -> T
    ): ApiResult<T> {
        val credentials = CredentialStore.read() ?: return ApiResult.Unauthorized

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
            .post(body.toRequestBody(jsonMediaType))
            .build()

        return execute(request, parse)
    }

    /** Exécution et traduction des erreurs, communes aux trois entrées. */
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
