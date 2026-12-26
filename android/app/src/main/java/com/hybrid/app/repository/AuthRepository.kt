package com.hybrid.app.repository

import com.hybrid.app.models.AuthState
import com.hybrid.app.models.Credentials
import com.hybrid.app.models.UserProfile
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import com.hybrid.app.security.CredentialStore
import com.hybrid.app.settings.SettingsStore
import kotlin.time.Clock

object AuthRepository {

    fun login(credentials: Credentials): ApiResult<UserProfile> {

        val checkResult = ApiClient.check(credentials.url)
        if (checkResult !is ApiResult.Ok) return ApiResult.InvalidUrl

        val loginResult = ApiClient.login(credentials)
        if (loginResult !is ApiResult.Ok) return ApiResult.Unauthorized

        if (!loginResult.value) return ApiResult.Unauthorized
        CredentialStore.save(credentials)

        // 3. Profil de l'utilisateur, cette fois en Basic Auth
        val userResult = ApiClient.currentUser()
        if (userResult !is ApiResult.Ok) return userResult

        // 4. On n'enregistre qu'après un succès complet, jamais avant
        SettingsStore.saveProfile(userResult.value)
        SettingsStore.lastLoginAt = Clock.System.now().toString()
        // Le web s'en sert pour ne télécharger les données de référence qu'une fois
        SettingsStore.firstConnexion = true

        return userResult
    }

    /**
     * Y a-t-il des identifiants enregistrés ?
     * Aucun appel réseau : un utilisateur déjà connecté garde l'accès hors ligne.
     */
    fun currentState(): AuthState =
        if (CredentialStore.hasCredentials()) {
            AuthState(
                loggedIn = true,
                profile = SettingsStore.profile(),
                firstConnexion = SettingsStore.firstConnexion,
            )
        } else {
            AuthState(loggedIn = false)
        }

    fun logout() {
        CredentialStore.clear()
        SettingsStore.clear()
    }
}
