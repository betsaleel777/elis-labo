package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.SamplePreservationEntity
import com.hybrid.app.models.SamplePreservationLocal
import com.hybrid.app.models.SamplePreservationServer
import com.hybrid.app.models.SamplePreservationTable
import com.hybrid.app.models.toSamplePreservationLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object SamplePreservationRepository {
    /**
     * Télécharge la liste des préservations, la recopie en local, puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<SamplePreservationLocal>> =
        when (val result = ApiClient.getSamplePreservationSelectList()) {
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
    fun selectList(): List<SamplePreservationLocal> =
        db.autocommit { SamplePreservationTable.find {}.map { it.toSamplePreservationLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(preservations: List<SamplePreservationServer>) = db.transaction {
        SamplePreservationTable.deleteWhere {}
        SamplePreservationTable.insertAll(
            preservations.map { preservation ->
                SamplePreservationEntity().apply {
                    uid = preservation.uid
                    title = preservation.title
                    description = preservation.description
                }
            }
        )
    }
}
