package com.hybrid.app.plugins

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.hybrid.app.models.AnalysisSpecificationLocal
import com.hybrid.app.network.ApiResult
import com.hybrid.app.repository.AnalysisSpecificationRepository
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.json.JSONArray

@CapacitorPlugin(name = "AnalysisSpecification")
class AnalysisSpecificationPlugin: Plugin() {

    private val json = Json { encodeDefaults = true }
    private fun items(specifications: List<AnalysisSpecificationLocal>) = JSObject().put(
        "items",
        JSONArray(json.encodeToString(ListSerializer(AnalysisSpecificationLocal.serializer()), specifications))
    )

    @PluginMethod
    fun fetchList(call: PluginCall) {
        try {
            when (val result = AnalysisSpecificationRepository.fetchList()) {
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
            call.reject("Impossible de récupérer la liste des spécifications d'analyse", e)
        }
    }

    @PluginMethod
    fun getSelectList(call: PluginCall) {
        try {
            call.resolve(items(AnalysisSpecificationRepository.selectList()))
        } catch (e: Exception) {
            call.reject("Impossible de lire les spécifications d'analyse enregistrées", e)
        }
    }
}
