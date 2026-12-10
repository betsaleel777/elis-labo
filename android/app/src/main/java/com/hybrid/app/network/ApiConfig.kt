package com.hybrid.app.network

import com.hybrid.app.models.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object ApiConfig {

    /**
     * Fabrique la racine de l'API SENAITE à partir de la saisie de l'utilisateur :
     * https://<host>/<site>/@@API/senaite/v1
     *
     * Rend null si host ou site est vide ou inexploitable. https est imposé :
     * on retire le préfixe saisi, quel qu'il soit, et on remet https.
     */
    fun baseUrl(credentials: Credentials): HttpUrl? {
        val host = credentials.host.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .trim('/')
        val site = credentials.site.trim().trim('/')

        if (host.isEmpty() || site.isEmpty()) return null

        return "https://$host/$site/@@API/senaite/v1".toHttpUrlOrNull()
    }
}
