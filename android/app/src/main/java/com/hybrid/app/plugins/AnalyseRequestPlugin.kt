package com.hybrid.app.plugins

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.hybrid.app.models.AnalyseRequest
import com.hybrid.app.models.AnalyseRequestInput
import com.hybrid.app.repository.AnalyseRequestRepository
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.json.JSONArray

@CapacitorPlugin(name="AnalyseRequest")
class AnalyseRequestPlugin: Plugin() {
   private val json = Json { encodeDefaults = true}

    @PluginMethod
    fun list(call: PluginCall){
        try {
            val items: List<AnalyseRequest> = AnalyseRequestRepository.all()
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
        try {
           val input = json.decodeFromString<AnalyseRequestInput>(call.data.toString())
           val analyseCreated = AnalyseRequestRepository.create(input)
           call.resolve(JSObject(json.encodeToString(AnalyseRequest.serializer(), analyseCreated)))
        }catch (e: SerializationException){
           call.reject("Données invalides : ${e.message}", e)
        }
        catch (e: Exception) {
           call.reject("Impossible de create", e)
        }
    }
}