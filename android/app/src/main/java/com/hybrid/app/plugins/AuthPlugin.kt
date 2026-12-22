package com.hybrid.app.plugins

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.hybrid.app.models.AuthState
import com.hybrid.app.models.Credentials
import com.hybrid.app.models.UserProfile
import com.hybrid.app.network.ApiResult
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
                is ApiResult.Ok ->
                    call.resolve(JSObject(json.encodeToString(UserProfile.serializer(), result.value)))
                ApiResult.Unauthorized ->
                    call.reject("Identifiants incorrects", "INVALID_CREDENTIALS")
                ApiResult.InvalidUrl ->
                    call.reject("Adresse du serveur invalide", "INVALID_URL")
                ApiResult.Offline ->
                    call.reject("Aucune connexion réseau", "OFFLINE")
                ApiResult.InvalidResponse ->
                    call.reject("Réponse inattendue du serveur", "INVALID_RESPONSE")
                is ApiResult.ServerError ->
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