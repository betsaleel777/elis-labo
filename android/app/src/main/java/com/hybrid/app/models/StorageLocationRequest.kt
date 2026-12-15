package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class StorageLocationServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class StorageLocationLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class StorageLocationEntity: Entity() {
    var id by StorageLocationTable.id
    var uid by StorageLocationTable.uid
    var title by StorageLocationTable.title
    var description by StorageLocationTable.description
}

object StorageLocationTable : Table<App, StorageLocationEntity>("storage_locations", ::StorageLocationEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun StorageLocationEntity.toStorageLocationLocal() =
    StorageLocationLocal(id, uid, title, description)
