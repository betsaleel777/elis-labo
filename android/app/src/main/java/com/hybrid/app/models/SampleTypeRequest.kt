package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class SampleTypeServer(
    val uid: String,
    val title: String,
    val description: String?=null,
)
@Serializable
data class SampleTypeLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String?=null,
)

class SampleTypeEntity: Entity() {
    var id by SampleTypeTable.id
    var uid by SampleTypeTable.uid
    var title by SampleTypeTable.title
    var description by SampleTypeTable.description
}

object SampleTypeTable : Table<App, SampleTypeEntity>("sample_types", ::SampleTypeEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun SampleTypeEntity.toSampleTypeLocal() = SampleTypeLocal(id,uid, title,description)