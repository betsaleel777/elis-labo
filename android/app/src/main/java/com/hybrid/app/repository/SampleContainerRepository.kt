package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.SampleContainerEntity
import com.hybrid.app.models.SampleContainerLocal
import com.hybrid.app.models.SampleContainerServer
import com.hybrid.app.models.SampleContainerTable
import com.hybrid.app.models.toSampleContainerLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object SampleContainerRepository {
    /**
     * Télécharge la liste des contenants, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<SampleContainerLocal>> =
        when (val result = ApiClient.getSampleContainerSelectList()) {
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
    fun selectList(): List<SampleContainerLocal> =
        db.autocommit { SampleContainerTable.find {}.map { it.toSampleContainerLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(containers: List<SampleContainerServer>) = db.transaction {
        SampleContainerTable.deleteWhere {}
        SampleContainerTable.insertAll(
            containers.map { container ->
                SampleContainerEntity().apply {
                    uid = container.uid
                    title = container.title
                    description = container.description
                }
            }
        )
    }
}
