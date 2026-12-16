package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class LabContactServer(
    val uid: String,
    val title: String,
    val email: String? = null,
)

@Serializable
data class LabContactLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val email: String? = null,
)

class LabContactEntity: Entity() {
    var id by LabContactTable.id
    var uid by LabContactTable.uid
    var title by LabContactTable.title
    var email by LabContactTable.email
}

object LabContactTable: Table<App, LabContactEntity>("lab_contacts", ::LabContactEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val email by Column.Text().nullable()
}

fun LabContactEntity.toLabContactLocal() = LabContactLocal(id, uid, title, email)
