package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class SampleConditionServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class SampleConditionLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class SampleConditionEntity: Entity() {
    var id by SampleConditionTable.id
    var uid by SampleConditionTable.uid
    var title by SampleConditionTable.title
    var description by SampleConditionTable.description
}

object SampleConditionTable : Table<App, SampleConditionEntity>("sample_conditions", ::SampleConditionEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun SampleConditionEntity.toSampleConditionLocal() =
    SampleConditionLocal(id, uid, title, description)
