package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class SampleContainerServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class SampleContainerLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class SampleContainerEntity: Entity() {
    var id by SampleContainerTable.id
    var uid by SampleContainerTable.uid
    var title by SampleContainerTable.title
    var description by SampleContainerTable.description
}

object SampleContainerTable : Table<App, SampleContainerEntity>("sample_containers", ::SampleContainerEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun SampleContainerEntity.toSampleContainerLocal() =
    SampleContainerLocal(id, uid, title, description)
