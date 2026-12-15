package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.SamplingDeviationEntity
import com.hybrid.app.models.SamplingDeviationLocal
import com.hybrid.app.models.SamplingDeviationServer
import com.hybrid.app.models.SamplingDeviationTable
import com.hybrid.app.models.toSamplingDeviationLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object SamplingDeviationRepository {
    /**
     * Télécharge la liste des écarts de prélèvement, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<SamplingDeviationLocal>> =
        when (val result = ApiClient.getSamplingDeviationSelectList()) {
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
    fun selectList(): List<SamplingDeviationLocal> =
        db.autocommit { SamplingDeviationTable.find {}.map { it.toSamplingDeviationLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(deviations: List<SamplingDeviationServer>) = db.transaction {
        SamplingDeviationTable.deleteWhere {}
        SamplingDeviationTable.insertAll(
            deviations.map { deviation ->
                SamplingDeviationEntity().apply {
                    uid = deviation.uid
                    title = deviation.title
                    description = deviation.description
                }
            }
        )
    }
}
