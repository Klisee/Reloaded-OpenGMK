package com.klisee.reloaded.gmk

import android.content.Context
import android.util.Log
import java.io.File

/**
 * Convierte los datos de Pokémon Reloaded Android 0.2.x a 0.4.x. La lógica vive en
 * [LegacyPrefsMigration], que se prueba sin Android; esto solo le pasa las preferencias antiguas.
 */
internal object LegacyMigration {
    fun migrate(context: Context, filesDir: File) {
        runCatching {
            val prefs = context.getSharedPreferences("launcher", Context.MODE_PRIVATE)
            LegacyPrefsMigration.migrate(prefs.all, filesDir) { Log.i("ReloadedMigration", it) }
        }.onFailure { failure ->
            runCatching { File(filesDir, "legacy-migration.log").appendText(failure.stackTraceToString() + "\n") }
        }
    }
}
