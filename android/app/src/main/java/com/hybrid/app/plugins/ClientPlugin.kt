package com.hybrid.app.plugins

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.hybrid.app.models.ClientLocal
import com.hybrid.app.network.ApiResult
import com.hybrid.app.repository.ClientRepository
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.json.JSONArray

@CapacitorPlugin(name = "Client")
class ClientPlugin: Plugin() {
    private val json = Json { encodeDefaults = true }

    /**
     * Les deux méthodes rendent la même forme : { items: [...] }.
     * Un échec passe par reject, jamais par le corps de la réponse.
     */
    private fun items(clients: List<ClientLocal>) = JSObject().put(
        "items",
        JSONArray(json.encodeToString(ListSerializer(ClientLocal.serializer()), clients))
    )

    @PluginMethod
    fun fetchList(call: PluginCall) {
        try {
            when (val result = ClientRepository.fetchList()) {
                is ApiResult.Ok -> call.resolve(items(result.value))
                ApiResult.Unauthorized ->
                    call.reject("Identifiants refusés par le serveur", "UNAUTHORIZED")
                ApiResult.InvalidUrl ->
                    call.reject("Adresse du serveur invalide", "INVALID_URL")
                ApiResult.Offline ->
                    call.reject("Aucune connexion réseau", "OFFLINE")
                ApiResult.InvalidResponse ->
                    call.reject("Réponse inattendue du serveur", "INVALID_RESPONSE")
                is ApiResult.ServerError ->
                    call.reject("Erreur serveur (${result.code})", "SERVER_ERROR")
            }
        } catch (e: Exception) {
            // Panne locale. Le catch est obligatoire : Bridge.callPluginMethod
            // relance toute exception en RuntimeException et fait planter l'app.
            call.reject("Impossible de récupérer la liste des clients", e)
        }
    }

    @PluginMethod
    fun getSelectList(call: PluginCall) {
        try {
            call.resolve(items(ClientRepository.selectList()))
        } catch (e: Exception) {
            call.reject("Impossible de lire les clients enregistrés", e)
        }
    }
}
