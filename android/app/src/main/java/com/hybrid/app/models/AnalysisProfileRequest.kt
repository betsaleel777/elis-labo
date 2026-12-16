package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class AnalysisProfileServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class AnalysisProfileLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class AnalysisProfileEntity: Entity() {
    var id by AnalysisProfileTable.id
    var uid by AnalysisProfileTable.uid
    var title by AnalysisProfileTable.title
    var description by AnalysisProfileTable.description
}

object AnalysisProfileTable : Table<App, AnalysisProfileEntity>("analysis_profiles", ::AnalysisProfileEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun AnalysisProfileEntity.toAnalysisProfileLocal() =
    AnalysisProfileLocal(id, uid, title, description)
