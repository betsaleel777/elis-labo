package com.hybrid.app.database

import android.content.Context
import io.github.kormium.Catalog
import io.github.kormium.createSqliteDatabase
import io.github.kormium.database.Database
import io.github.kormium.migrate.migrate

object App: Catalog

private var dba: Database<App>? = null

fun initDatabase(context: Context) {
    if (dba == null) {
        val path = context.getDatabasePath("tasks.db").absolutePath
        dba = createSqliteDatabase(path, poolSize = 4) {
            beforeStart { migrate(AppMigrations.load(context)) }
        }
    }
}

val db: Database<App> get() = dba ?: error("Base non initialisée : appeler initDatabase() avant tout accès")