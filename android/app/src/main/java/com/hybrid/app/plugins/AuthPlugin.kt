package com.hybrid.app.plugins

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.hybrid.app.models.AuthState
import com.hybrid.app.models.Credentials
import com.hybrid.app.models.LoginResult
import com.hybrid.app.models.UserProfile
import com.hybrid.app.repository.AuthRepository
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@CapacitorPlugin(name = "Auth")
class AuthPlugin: Plugin() {
    private val json = Json { encodeDefaults = true}
    @PluginMethod
    fun login(call: PluginCall) {
        try {
            val credentials = json.decodeFromString<Credentials>(call.data.toString())
            when (val result = AuthRepository.login(credentials)) {
                is LoginResult.Success ->
                    call.resolve(JSObject(json.encodeToString(UserProfile.serializer(), result.profile)))
                LoginResult.InvalidCredentials ->
                    call.reject("Identifiants incorrects", "INVALID_CREDENTIALS")
                LoginResult.InvalidUrl ->
                    call.reject("Adresse du serveur invalide", "INVALID_URL")
                LoginResult.Offline ->
                    call.reject("Aucune connexion réseau", "OFFLINE")
                LoginResult.InvalidResponse ->
                    call.reject("Réponse inattendue du serveur", "INVALID_RESPONSE")
                is LoginResult.ServerError ->
                    call.reject("Erreur serveur (${result.code})", "SERVER_ERROR")
            }
        }catch (e: SerializationException) {
            call.reject("Données invalides : ${e.message}", e)
        }catch (e: Exception) {
            call.reject("Impossible de se connecter", e)
        }
    }

    /** Lecture locale, sans réseau : y a-t-il une session enregistrée ? */
    @PluginMethod
    fun getState(call: PluginCall) {
        try {
            val state = AuthRepository.currentState()
            call.resolve(JSObject(json.encodeToString(AuthState.serializer(), state)))
        } catch (e: Exception) {
            call.reject("Impossible de lire l'état de connexion", e)
        }
    }

    /** Efface identifiants et profil de l'appareil. */
    @PluginMethod
    fun logout(call: PluginCall) {
        try {
            AuthRepository.logout()
            call.resolve()
        } catch (e: Exception) {
            call.reject("Impossible de se déconnecter", e)
        }
    }
}