package com.hybrid.app.database

import io.github.kormium.migrate.Migration
import android.content.Context

object AppMigrations {
    fun load(context: Context): List<Migration<App>> =
        context.assets.list("migrations")!!
            .sorted()
            .map { file ->
                val sql = context.assets.open("migrations/$file")
                    .bufferedReader()
                    .use { it.readText() }
                Migration<App>(file.removeSuffix(".sql"), sql)
            }
}