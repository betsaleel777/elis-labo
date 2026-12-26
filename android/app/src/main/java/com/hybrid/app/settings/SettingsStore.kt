package com.hybrid.app.settings

import android.content.Context
import android.content.SharedPreferences
import com.hybrid.app.models.UserProfile
import kotlinx.serialization.json.Json
import androidx.core.content.edit

/**
 * Ce qu'on affiche : profil de l'utilisateur et préférences.
 *
 * Remplace la table SQLite `settings`, qui n'aurait jamais eu qu'une ligne.
 * Aucun secret ici : le mot de passe vit dans CredentialStore.
 */

private const val FILE = "app_settings"
private const val KEY_USERNAME = "username"
private const val KEY_ROLES = "roles"
private const val KEY_LANGUAGE = "language"
private const val KEY_LAST_LOGIN_AT = "last_login_at"
private const val KEY_LAST_DATA_UPDATE_AT = "last_data_update_at"
private const val KEY_FIRST_CONNEXION = "first_connexion"

private const val DEFAULT_LANGUAGE = "fr"

private val json = Json { ignoreUnknownKeys = true }

private var prefs: SharedPreferences? = null

fun initSettingsStore(context: Context) {
    if (prefs == null) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    }
}

private val store: SharedPreferences
    get() = prefs ?: error("SettingsStore non initialisé : appeler initSettingsStore() avant tout accès")

object SettingsStore {

    fun saveProfile(profile: UserProfile) {
        store.edit(commit = true) {
            putString(KEY_USERNAME, profile.username)
            .putString(KEY_ROLES, json.encodeToString(profile.roles))
        }
    }

    fun profile(): UserProfile? {
        val username = store.getString(KEY_USERNAME, null) ?: return null
        val roles = store.getString(KEY_ROLES, null)
            ?.let { raw -> runCatching { json.decodeFromString<List<String>>(raw) }.getOrNull() }
            ?: emptyList()

        return UserProfile(
            username = username,
            roles = roles,
            authenticated = true,
        )
    }

    /** À la déconnexion : on efface l'identité, on garde la langue. */
    fun clear() {
        store.edit(commit = true) {
            remove(KEY_USERNAME)
            .remove(KEY_ROLES)
            .remove(KEY_LAST_LOGIN_AT)
            .remove(KEY_LAST_DATA_UPDATE_AT)
            .remove(KEY_FIRST_CONNEXION)
        }
    }

    /**
     * Vrai après une connexion réussie : le web s'en sert pour décider s'il faut
     * télécharger les données de référence. Faux par défaut, et de nouveau faux
     * après la déconnexion (clear() supprime la clé, donc on retombe sur la
     * valeur par défaut). Écrit uniquement ici, côté Kotlin.
     */
    var firstConnexion: Boolean
        get() = store.getBoolean(KEY_FIRST_CONNEXION, false)
        set(value) {
            store.edit(commit = true) { putBoolean(KEY_FIRST_CONNEXION, value) }
        }

    /** "fr" ou "en". Survit à la déconnexion. */
    var language: String
        get() = store.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
        set(value) {
            store.edit { putString(KEY_LANGUAGE, value) }
        }

    /** Horodatage ISO-8601, ou null si jamais. */
    var lastLoginAt: String?
        get() = store.getString(KEY_LAST_LOGIN_AT, null)
        set(value) {
            store.edit { putString(KEY_LAST_LOGIN_AT, value) }
        }

    /** Dernier téléchargement réussi, affiché sous « Mettre à jour les données ». */
    var lastDataUpdateAt: String?
        get() = store.getString(KEY_LAST_DATA_UPDATE_AT, null)
        set(value) {
            store.edit { putString(KEY_LAST_DATA_UPDATE_AT, value) }
        }
}
