package com.hybrid.app.models

import kotlinx.serialization.Serializable

@Serializable
data class Credentials (
    val username: String,
    val password: String,
    /** Adresse du serveur telle que saisie : « mondomaine.com/lobakro ». */
    val url: String,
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

@Serializable
data class VersionResponse(
    val url: String,
    val version: String,
)

@Serializable
data class UserProfile(
    val username: String,
    val roles: List<String> = emptyList(),
    val authenticated: Boolean = false,
)

/**
 * État rendu au TS
 * Déterminé sans appel réseau, donc valable hors ligne.
 */
@Serializable
data class AuthState(
    val loggedIn: Boolean,
    val profile: UserProfile? = null,
    /** Première connexion : les données de référence restent à télécharger. */
    val firstConnexion: Boolean = false,
)
