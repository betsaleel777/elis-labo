package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class SamplePreservationServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class SamplePreservationLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class SamplePreservationEntity: Entity() {
    var id by SamplePreservationTable.id
    var uid by SamplePreservationTable.uid
    var title by SamplePreservationTable.title
    var description by SamplePreservationTable.description
}

object SamplePreservationTable : Table<App, SamplePreservationEntity>("sample_preservations", ::SamplePreservationEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun SamplePreservationEntity.toSamplePreservationLocal() =
    SamplePreservationLocal(id, uid, title, description)
