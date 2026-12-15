package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.SampleTypeEntity
import com.hybrid.app.models.SampleTypeLocal
import com.hybrid.app.models.SampleTypeServer
import com.hybrid.app.models.SampleTypeTable
import com.hybrid.app.models.toSampleTypeLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object SampleTypeRepository {
    /**
     * Télécharge la liste des types d'échantillon, la recopie en local, puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<SampleTypeLocal>> =
        when (val result = ApiClient.getSampleTypeSelectList()) {
            is ApiResult.Ok -> {
                replaceAll(result.value)
                ApiResult.Ok(selectList())
            }
            ApiResult.Offline -> ApiResult.Offline
            ApiResult.Unauthorized -> ApiResult.Unauthorized
            ApiResult.InvalidUrl -> ApiResult.InvalidUrl
            ApiResult.InvalidResponse -> ApiResult.InvalidResponse
            is ApiResult.ServerError -> result
        }

    /** Lecture locale seule, sans réseau. */
    fun selectList(): List<SampleTypeLocal> =
        db.autocommit { SampleTypeTable.find {}.map { it.toSampleTypeLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(sampleTypes: List<SampleTypeServer>) = db.transaction {
        SampleTypeTable.deleteWhere {}
        SampleTypeTable.insertAll(
            sampleTypes.map { sampleType ->
                SampleTypeEntity().apply {
                    uid = sampleType.uid
                    title = sampleType.title
                    description = sampleType.description
                }
            }
        )
    }
}
