package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.SampleConditionEntity
import com.hybrid.app.models.SampleConditionLocal
import com.hybrid.app.models.SampleConditionServer
import com.hybrid.app.models.SampleConditionTable
import com.hybrid.app.models.toSampleConditionLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object SampleConditionRepository {
    /**
     * Télécharge la liste des états d'échantillon, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<SampleConditionLocal>> =
        when (val result = ApiClient.getSampleConditionSelectList()) {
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
    fun selectList(): List<SampleConditionLocal> =
        db.autocommit { SampleConditionTable.find {}.map { it.toSampleConditionLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(conditions: List<SampleConditionServer>) = db.transaction {
        SampleConditionTable.deleteWhere {}
        SampleConditionTable.insertAll(
            conditions.map { condition ->
                SampleConditionEntity().apply {
                    uid = condition.uid
                    title = condition.title
                    description = condition.description
                }
            }
        )
    }
}
