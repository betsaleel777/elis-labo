package com.hybrid.app.models

import com.hybrid.app.database.App
import io.github.kormium.Column
import io.github.kormium.Entity
import io.github.kormium.Table
import kotlinx.serialization.Serializable

@Serializable
data class ContactServer(
    val uid: String,
    val title: String,
    val email: String? = null,
)

@Serializable
data class ContactLocal(
    val id: Long,
    val uid: String,
    val title: String,
    val email: String? = null,
)

class ContactEntity: Entity() {
    var id by ContactTable.id
    var uid by ContactTable.uid
    var title by ContactTable.title
    var email by ContactTable.email
}

object ContactTable: Table<App, ContactEntity>("contacts", ::ContactEntity) {
    val id by Column.Long().primaryKey()
    val uid by Column.Text()
    val title by Column.Text()
    val email by Column.Text().nullable()
}

fun ContactEntity.toContactLocal() = ContactLocal(id,uid,title,email)