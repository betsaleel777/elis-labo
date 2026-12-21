package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class ClientLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val path: String,
    val email: String? = null,
)

@Serializable
data class ClientServer(
    val uid: String,
    val title: String,
    val path: String,
    val email: String? = null,
)

class ClientEntity: Entity() {
    var id by ClientTable.id
    var uid by ClientTable.uid
    var email by ClientTable.email
    var title by ClientTable.title
    var path by ClientTable.path
}

object ClientTable: Table<App, ClientEntity>("clients", ::ClientEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val path by Column.Text()
    val email by Column.Text().nullable()
}

fun ClientEntity.toClientLocal() = ClientLocal(id, uid, title, path, email)
