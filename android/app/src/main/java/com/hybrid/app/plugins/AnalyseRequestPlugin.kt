package com.hybrid.app.plugins

import android.util.Log
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.hybrid.app.models.AnalyseRequest
import com.hybrid.app.models.AnalyseRequestInput
import com.hybrid.app.service.AnalyseRequestService
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.json.JSONArray

@CapacitorPlugin(name="AnalyseRequest")
class AnalyseRequestPlugin: Plugin() {
   private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }

    @PluginMethod
    fun list(call: PluginCall){
        try {
            val items: List<AnalyseRequest> = AnalyseRequestService.list()
            val serialized = json.encodeToString(
                ListSerializer(AnalyseRequest.serializer()),
                items
            )
            call.resolve(JSObject().put("items", JSONArray(serialized)))
        }catch (e: Exception){
            call.reject("Impossible de lister les demande d'analyse")
        }
    }

    @PluginMethod
    fun create(call: PluginCall) {
        val input = try {
            json.decodeFromString<AnalyseRequestInput>(call.data.toString())
        } catch (e: SerializationException) {
            return call.reject("Données invalides : ${e.message}", e)
        }

        val created = try {
            AnalyseRequestService.create(input)
        } catch (e: Exception) {
            return call.reject("Enregistrement impossible : ${e.message}", e)
        }

        try {
            AnalyseRequestService.sync(created.id)
        } catch (e: Exception) {
            Log.w("AnalyseRequest", "Envoi impossible pour la demande ${created.id}", e)
        }

        val saved = AnalyseRequestService.byId(created.id) ?: created
        call.resolve(JSObject(json.encodeToString(AnalyseRequest.serializer(), saved)))
    }
}