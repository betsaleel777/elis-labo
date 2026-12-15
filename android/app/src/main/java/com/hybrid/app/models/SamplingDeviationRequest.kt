package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class SamplingDeviationServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class SamplingDeviationLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class SamplingDeviationEntity: Entity() {
    var id by SamplingDeviationTable.id
    var uid by SamplingDeviationTable.uid
    var title by SamplingDeviationTable.title
    var description by SamplingDeviationTable.description
}

object SamplingDeviationTable : Table<App, SamplingDeviationEntity>("sampling_deviations", ::SamplingDeviationEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun SamplingDeviationEntity.toSamplingDeviationLocal() =
    SamplingDeviationLocal(id, uid, title, description)
