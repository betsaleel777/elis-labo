package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.AnalysisSpecificationEntity
import com.hybrid.app.models.AnalysisSpecificationLocal
import com.hybrid.app.models.AnalysisSpecificationServer
import com.hybrid.app.models.AnalysisSpecificationTable
import com.hybrid.app.models.toAnalysisSpecificationLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object AnalysisSpecificationRepository {
    /**
     * Télécharge la liste des spécifications d'analyse, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<AnalysisSpecificationLocal>> =
        when (val result = ApiClient.getAnalysisSpecificationSelectList()) {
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
    fun selectList(): List<AnalysisSpecificationLocal> =
        db.autocommit { AnalysisSpecificationTable.find {}.map { it.toAnalysisSpecificationLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(specifications: List<AnalysisSpecificationServer>) = db.transaction {
        AnalysisSpecificationTable.deleteWhere {}
        AnalysisSpecificationTable.insertAll(
            specifications.map { specification ->
                AnalysisSpecificationEntity().apply {
                    uid = specification.uid
                    title = specification.title
                    description = specification.description
                }
            }
        )
    }
}
