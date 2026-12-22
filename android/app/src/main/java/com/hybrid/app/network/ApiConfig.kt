package com.hybrid.app.network

import com.hybrid.app.models.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object ApiConfig {

    /**
     * Fabrique la racine de l'API SENAITE à partir de l'adresse saisie :
     * <url>/@@API/senaite/v1
     *
     * Rend null si l'adresse est vide ou inexploitable. https est imposé :
     * on retire le préfixe saisi, quel qu'il soit, et on remet https.
     */
    fun baseUrl(url: String): HttpUrl? {
        val address = url.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .trim('/')

        if (address.isEmpty()) return null

        return "https://$address/@@API/senaite/v1".toHttpUrlOrNull()
    }

    /** Même chose pour une connexion déjà constituée. */
    fun baseUrl(credentials: Credentials): HttpUrl? = baseUrl(credentials.url)
}
