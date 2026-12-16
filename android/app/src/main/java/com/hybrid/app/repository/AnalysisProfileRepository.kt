package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.AnalysisProfileEntity
import com.hybrid.app.models.AnalysisProfileLocal
import com.hybrid.app.models.AnalysisProfileServer
import com.hybrid.app.models.AnalysisProfileTable
import com.hybrid.app.models.toAnalysisProfileLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object AnalysisProfileRepository {
    /**
     * Télécharge la liste des profils d'analyse, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<AnalysisProfileLocal>> =
        when (val result = ApiClient.getAnalysisProfileSelectList()) {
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
    fun selectList(): List<AnalysisProfileLocal> =
        db.autocommit { AnalysisProfileTable.find {}.map { it.toAnalysisProfileLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(profiles: List<AnalysisProfileServer>) = db.transaction {
        AnalysisProfileTable.deleteWhere {}
        AnalysisProfileTable.insertAll(
            profiles.map { profile ->
                AnalysisProfileEntity().apply {
                    uid = profile.uid
                    title = profile.title
                    description = profile.description
                }
            }
        )
    }
}
