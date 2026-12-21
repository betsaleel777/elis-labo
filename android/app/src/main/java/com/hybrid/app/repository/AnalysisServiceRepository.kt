package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.AnalysisServiceEntity
import com.hybrid.app.models.AnalysisServiceLocal
import com.hybrid.app.models.AnalysisServiceServer
import com.hybrid.app.models.AnalysisServiceTable
import com.hybrid.app.models.toAnalysisServiceLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object AnalysisServiceRepository {
    /**
     * Télécharge la liste des analyses de laboratoire, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<AnalysisServiceLocal>> =
        when (val result = ApiClient.getAnalysisServiceSelectList()) {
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
    fun selectList(): List<AnalysisServiceLocal> =
        db.autocommit { AnalysisServiceTable.find {}.map { it.toAnalysisServiceLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(services: List<AnalysisServiceServer>) = db.transaction {
        AnalysisServiceTable.deleteWhere {}
        AnalysisServiceTable.insertAll(
            services.map { service ->
                AnalysisServiceEntity().apply {
                    uid = service.uid
                    title = service.title
                    description = service.description
                }
            }
        )
    }
}
