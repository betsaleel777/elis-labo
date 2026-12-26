package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class SamplePointServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class SamplePointLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class SamplePointEntity: Entity() {
    var id by SamplePointTable.id
    var uid by SamplePointTable.uid
    var title by SamplePointTable.title
    var description by SamplePointTable.description
}

object SamplePointTable : Table<App, SamplePointEntity>("sample_points", ::SamplePointEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun SamplePointEntity.toSamplePointLocal() =
    SamplePointLocal(id, uid, title, description)
