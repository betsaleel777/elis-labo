package com.hybrid.app.repository

import com.hybrid.app.database.db
import com.hybrid.app.models.ContactEntity
import com.hybrid.app.models.ContactLocal
import com.hybrid.app.models.ContactServer
import com.hybrid.app.models.ContactTable
import com.hybrid.app.models.toContactLocal
import com.hybrid.app.network.ApiClient
import com.hybrid.app.network.ApiResult
import io.github.kormium.autocommit
import io.github.kormium.transaction

object ContactRepository {
    /**
     * Télécharge la liste des contacts, la recopie en local, puis rend la copie locale.
     */
    fun fetchList(): ApiResult<List<ContactLocal>> =
        when (val result = ApiClient.getContactSelectList()) {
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
    fun selectList(): List<ContactLocal> = db.autocommit { ContactTable.find {}.map { it.toContactLocal() } }

    /** Rafraîchissement complet : le serveur est la seule source de vérité. */
    private fun replaceAll(contacts: List<ContactServer>) = db.transaction {
        ContactTable.deleteWhere {}
        ContactTable.insertAll(
            contacts.map { contact ->
                ContactEntity().apply {
                    uid = contact.uid
                    title = contact.title
                    email = contact.email
                }
            }
        )
    }
}
