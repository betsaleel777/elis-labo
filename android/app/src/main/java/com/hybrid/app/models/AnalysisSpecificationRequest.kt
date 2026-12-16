package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class AnalysisSpecificationServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class AnalysisSpecificationLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class AnalysisSpecificationEntity: Entity() {
    var id by AnalysisSpecificationTable.id
    var uid by AnalysisSpecificationTable.uid
    var title by AnalysisSpecificationTable.title
    var description by AnalysisSpecificationTable.description
}

object AnalysisSpecificationTable : Table<App, AnalysisSpecificationEntity>("analysis_specifications", ::AnalysisSpecificationEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun AnalysisSpecificationEntity.toAnalysisSpecificationLocal() =
    AnalysisSpecificationLocal(id, uid, title, description)
