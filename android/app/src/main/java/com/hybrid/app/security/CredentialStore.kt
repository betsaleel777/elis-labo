package com.hybrid.app.security

import android.content.Context
import android.content.SharedPreferences
import com.hybrid.app.models.Credentials
import androidx.core.content.edit

/**
 * La connexion active : host, site, identifiant et mot de passe.
 *
 * Fichier séparé de SettingsStore pour que clear() efface tout d'un coup.
 * Avec un store unique, logout() devrait énumérer les clés à supprimer,
 * et un champ oublié laisserait le mot de passe survivre à la déconnexion.
 *
 * Stockage en clair dans les SharedPreferences privées de l'application.
 * Si tu veux chiffrer plus tard avec une clé du Keystore, seules les trois
 * fonctions save/read/clear sont à reprendre : rien d'autre ne change.
 */

private const val FILE = "credentials"
private const val KEY_HOST = "host"
private const val KEY_SITE = "site"
private const val KEY_USERNAME = "username"
private const val KEY_PASSWORD = "password"

private var prefs: SharedPreferences? = null

fun initCredentialStore(context: Context) {
    if (prefs == null) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    }
}

private val store: SharedPreferences
    get() = prefs ?: error("CredentialStore non initialisé : appeler initCredentialStore() avant tout accès")

object CredentialStore {

    /** Appelé seulement après une connexion réussie. */
    fun save(credentials: Credentials) {
        store.edit(commit = true) {
            putString(KEY_HOST, credentials.host)
                .putString(KEY_SITE, credentials.site)
                .putString(KEY_USERNAME, credentials.username)
                .putString(KEY_PASSWORD, credentials.password)
        }
    }

    fun read(): Credentials? {
        val host = store.getString(KEY_HOST, null) ?: return null
        val site = store.getString(KEY_SITE, null) ?: return null
        val username = store.getString(KEY_USERNAME, null) ?: return null
        val password = store.getString(KEY_PASSWORD, null) ?: return null
        return Credentials(
            username = username,
            password = password,
            site = site,
            host = host,
        )
    }

    /** Pour les appels qui n'ont de sens qu'une fois connecté. */
    fun require(): Credentials =
        read() ?: error("Aucun identifiant enregistré : passer par l'écran de connexion")

    /** Sans appel réseau : utilisable hors ligne. */
    fun hasCredentials(): Boolean = read() != null

    fun clear() {
        store.edit(commit = true) { clear() }
    }
}
