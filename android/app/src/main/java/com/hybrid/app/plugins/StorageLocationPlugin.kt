package com.hybrid.app.plugins

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.hybrid.app.models.StorageLocationLocal
import com.hybrid.app.network.ApiResult
import com.hybrid.app.repository.StorageLocationRepository
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.json.JSONArray

@CapacitorPlugin(name = "StorageLocation")
class StorageLocationPlugin: Plugin() {

    private val json = Json { encodeDefaults = true }
    private fun items(locations: List<StorageLocationLocal>) = JSObject().put(
        "items",
        JSONArray(json.encodeToString(ListSerializer(StorageLocationLocal.serializer()), locations))
    )

    @PluginMethod
    fun fetchList(call: PluginCall) {
        try {
            when (val result = StorageLocationRepository.fetchList()) {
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
            call.reject("Impossible de récupérer la liste des emplacements de stockage", e)
        }
    }

    @PluginMethod
    fun getSelectList(call: PluginCall) {
        try {
            call.resolve(items(StorageLocationRepository.selectList()))
        } catch (e: Exception) {
            call.reject("Impossible de lire les emplacements de stockage enregistrés", e)
        }
    }
}
