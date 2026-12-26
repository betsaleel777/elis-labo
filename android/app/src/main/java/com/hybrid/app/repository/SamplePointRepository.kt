package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.SamplePointEntity
import com.hybrid.app.models.SamplePointLocal
import com.hybrid.app.models.SamplePointServer
import com.hybrid.app.models.SamplePointTable
import com.hybrid.app.models.toSamplePointLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object SamplePointRepository {
    /**
     * Télécharge la liste des points de prélèvement, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<SamplePointLocal>> =
        when (val result = ApiClient.getSamplePointSelectList()) {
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
    fun selectList(): List<SamplePointLocal> =
        db.autocommit { SamplePointTable.find {}.map { it.toSamplePointLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(points: List<SamplePointServer>) = db.transaction {
        SamplePointTable.deleteWhere {}
        SamplePointTable.insertAll(
            points.map { point ->
                SamplePointEntity().apply {
                    uid = point.uid
                    title = point.title
                    description = point.description
                }
            }
        )
    }
}
