package com.hybrid.app.models

import kotlinx.serialization.Serializable

@Serializable
data class Credentials (
    val username: String,
    val password: String,
    val site: String,
    val host: String,
 )

/**
 * Enveloppe commune à toutes les réponses de senaite.jsonapi :
 * le contenu utile est toujours dans "items".
 */
@Serializable
data class SenaiteResponse<T>(
    val count: Int = 0,
    val items: List<T> = emptyList(),
)

/** Profil renvoyé par GET <base>/users/current */
@Serializable
data class UserProfile(
    val username: String,
    val roles: List<String> = emptyList(),
    val authenticated: Boolean = false,
)

sealed interface LoginResult {
    data class Success(val profile: UserProfile) : LoginResult
    data object InvalidCredentials : LoginResult   // 401 : mauvais identifiants
    data object InvalidUrl : LoginResult           // host ou site inexploitable
    data object Offline : LoginResult              // pas de réseau
    data object InvalidResponse : LoginResult      // JSON inattendu
    data class ServerError(val code: Int) : LoginResult
}

/**
 * État rendu au JS : y a-t-il des identifiants enregistrés ?
 * Déterminé sans appel réseau, donc valable hors ligne.
 */
@Serializable
data class AuthState(
    val loggedIn: Boolean,
    val profile: UserProfile? = null,
)
