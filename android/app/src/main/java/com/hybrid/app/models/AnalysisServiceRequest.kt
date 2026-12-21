package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class AnalysisServiceServer(
    val uid: String,
    val title: String,
    val description: String? = null,
)

@Serializable
data class AnalysisServiceLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val description: String? = null,
)

class AnalysisServiceEntity: Entity() {
    var id by AnalysisServiceTable.id
    var uid by AnalysisServiceTable.uid
    var title by AnalysisServiceTable.title
    var description by AnalysisServiceTable.description
}

object AnalysisServiceTable : Table<App, AnalysisServiceEntity>("analysis_services", ::AnalysisServiceEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val description by Column.Text().nullable()
}

fun AnalysisServiceEntity.toAnalysisServiceLocal() =
    AnalysisServiceLocal(id, uid, title, description)
