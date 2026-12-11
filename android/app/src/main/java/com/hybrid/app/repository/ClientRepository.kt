package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.ClientEntity
import com.hybrid.app.models.ClientLocal
import com.hybrid.app.models.ClientServer
import com.hybrid.app.models.ClientTable
import com.hybrid.app.models.toClientLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object ClientRepository {
    /**
     * Télécharge la liste des clients, la recopie en local, puis rend la copie locale.
     *
     * L'échec reste un ApiResult : c'est au plugin, seule frontière avec le JS,
     * de le traduire en code. Les branches sont écrites une à une parce qu'un
     * `else -> result` ne compile pas — le compilateur garde alors le type
     * ApiResult<List<ClientServer>>, sans le ramener à ApiResult<Nothing>.
     */
    fun fetchList(): ApiResult<List<ClientLocal>> =
        when (val result = ApiClient.getClientSelectList()) {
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
    fun selectList(): List<ClientLocal> = db.autocommit { ClientTable.find {}.map { it.toClientLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(clients: List<ClientServer>) = db.transaction {
        ClientTable.deleteWhere {}
        ClientTable.insertAll(
            clients.map { client ->
                ClientEntity().apply {
                    uid = client.uid
                    title = client.title
                    email = client.email
                }
            }
        )
    }
}