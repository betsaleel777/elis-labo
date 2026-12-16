package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.LabContactEntity
import com.hybrid.app.models.LabContactLocal
import com.hybrid.app.models.LabContactServer
import com.hybrid.app.models.LabContactTable
import com.hybrid.app.models.toLabContactLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object LabContactRepository {
    /**
     * Télécharge la liste des contacts du laboratoire, la recopie en local,
     * puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<LabContactLocal>> =
        when (val result = ApiClient.getLabContactSelectList()) {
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
    fun selectList(): List<LabContactLocal> =
        db.autocommit { LabContactTable.find {}.map { it.toLabContactLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(labContacts: List<LabContactServer>) = db.transaction {
        LabContactTable.deleteWhere {}
        LabContactTable.insertAll(
            labContacts.map { labContact ->
                LabContactEntity().apply {
                    uid = labContact.uid
                    title = labContact.title
                    email = labContact.email
                }
            }
        )
    }
}
