package com.hybrid.app.plugins

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.hybrid.app.models.SamplePreservationLocal
import com.hybrid.app.network.ApiResult
import com.hybrid.app.repository.SamplePreservationRepository
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.json.JSONArray

@CapacitorPlugin(name = "SamplePreservation")
class SamplePreservationPlugin: Plugin() {

    private val json = Json { encodeDefaults = true }
    private fun items(preservations: List<SamplePreservationLocal>) = JSObject().put(
        "items",
        JSONArray(json.encodeToString(ListSerializer(SamplePreservationLocal.serializer()), preservations))
    )

    @PluginMethod
    fun fetchList(call: PluginCall) {
        try {
            when (val result = SamplePreservationRepository.fetchList()) {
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
            call.reject("Impossible de récupérer la liste des préservations", e)
        }
    }

    @PluginMethod
    fun getSelectList(call: PluginCall) {
        try {
            call.resolve(items(SamplePreservationRepository.selectList()))
        } catch (e: Exception) {
            call.reject("Impossible de lire les préservations enregistrées", e)
        }
    }
}
