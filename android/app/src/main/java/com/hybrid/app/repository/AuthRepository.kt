package com.hybrid.app.repository

import com.hybrid.app.models.AuthState
import com.hybrid.app.models.Credentials
import com.hybrid.app.models.LoginResult
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import com.hybrid.app.security.CredentialStore
import com.hybrid.app.settings.SettingsStore
import kotlin.time.Clock

object AuthRepository {

    fun login(credentials: Credentials): LoginResult {
        // 1. Contrôle des identifiants via /login (paramètres d'URL, pas d'en-tête)
        val loginResult = ApiClient.login(credentials)
        if (loginResult !is ApiResult.Ok) return loginResult.toLoginFailure()

        // Un 200 ne suffit pas : le serveur peut répondre authenticated: false
        if (!loginResult.value) return LoginResult.InvalidCredentials

        // 2. Profil de l'utilisateur, cette fois en Basic Auth
        val userResult = ApiClient.currentUser(credentials)
        if (userResult !is ApiResult.Ok) return userResult.toLoginFailure()

        // 3. On n'enregistre qu'après un succès complet, jamais avant
        CredentialStore.save(credentials)
        SettingsStore.saveProfile(userResult.value)
        SettingsStore.lastLoginAt = Clock.System.now().toString()

        return LoginResult.Success(userResult.value)
    }

    /**
     * Y a-t-il des identifiants enregistrés ?
     * Aucun appel réseau : un utilisateur déjà connecté garde l'accès hors ligne.
     */
    fun currentState(): AuthState =
        if (CredentialStore.hasCredentials()) {
            AuthState(loggedIn = true, profile = SettingsStore.profile())
        } else {
            AuthState(loggedIn = false)
        }

    fun logout() {
        CredentialStore.clear()
        SettingsStore.clearProfile()
    }
}

/** Traduit un échec de la couche réseau en échec métier. */
private fun ApiResult<*>.toLoginFailure(): LoginResult = when (this) {
    is ApiResult.Ok -> error("Ok n'est pas un échec")
    ApiResult.Unauthorized -> LoginResult.InvalidCredentials
    ApiResult.Offline -> LoginResult.Offline
    ApiResult.InvalidUrl -> LoginResult.InvalidUrl
    ApiResult.InvalidResponse -> LoginResult.InvalidResponse
    is ApiResult.ServerError -> LoginResult.ServerError(code)
}
