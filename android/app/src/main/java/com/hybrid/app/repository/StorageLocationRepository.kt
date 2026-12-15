package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.StorageLocationEntity
import com.hybrid.app.models.StorageLocationLocal
import com.hybrid.app.models.StorageLocationServer
import com.hybrid.app.models.StorageLocationTable
import com.hybrid.app.models.toStorageLocationLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object StorageLocationRepository {
    /**
     * Télécharge la liste des emplacements de stockage, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<StorageLocationLocal>> =
        when (val result = ApiClient.getStorageLocationSelectList()) {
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
    fun selectList(): List<StorageLocationLocal> =
        db.autocommit { StorageLocationTable.find {}.map { it.toStorageLocationLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(locations: List<StorageLocationServer>) = db.transaction {
        StorageLocationTable.deleteWhere {}
        StorageLocationTable.insertAll(
            locations.map { location ->
                StorageLocationEntity().apply {
                    uid = location.uid
                    title = location.title
                    description = location.description
                }
            }
        )
    }
}
