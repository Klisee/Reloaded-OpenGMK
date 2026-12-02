package com.klisee.reloaded.gmk

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Los zips de partidas exportados antes de la 1.1.0 (rutas `partidas/…`, sin manifiesto) tienen que seguir entrando. */
class LegacySavesZipTest {
    private fun tempDir(name: String) = File(System.getProperty("java.io.tmpdir"), "reloaded-legacy-$name").apply {
        deleteRecursively(); mkdirs()
    }

    private fun legacyZip(name: String, entries: Map<String, ByteArray>): File {
        val file = File(tempDir(name), "partidas-reloaded.zip")
        ZipOutputStream(file.outputStream()).use { zip ->
            for ((n, bytes) in entries) { zip.putNextEntry(ZipEntry(n)); zip.write(bytes); zip.closeEntry() }
        }
        return file
    }

    private val entries = mapOf(
        "partidas/reloaded1.savc" to ByteArray(50) { 1 },
        "partidas/reloaded1.nfo" to "Ash".toByteArray(),
        "partidas/reloaded1_bk.savc" to ByteArray(40) { 2 },
        "partidas/reloaded2.sav" to ByteArray(30) { 3 },
        "partidas/reloaded2.savb" to ByteArray(30) { 4 },
        "partidas/preonline/reloaded2_preonline_1/reloaded2.savc" to ByteArray(20) { 5 },
        "equipos/a.team" to ByteArray(10) { 6 },
        "char_custom/x/skin.png" to ByteArray(10) { 7 },
    )

    @Test
    fun importar_todas_las_partidas_de_un_zip_antiguo() {
        val repo = GameRepository(tempDir("all"))
        File(repo.gameDir, "data").mkdirs()
        // Cuenta ranuras con .savc propio (la 1 y la de preonline, como siempre).
        repo.importSaves(legacyZip("all-zip", entries)).getOrThrow()
        for ((name, bytes) in entries) {
            assertEquals(bytes.toList(), File(repo.gameDir, "data/$name").readBytes().toList(), name)
        }
    }

    @Test
    fun importar_una_ranura_de_un_zip_antiguo_en_otra_ranura() {
        val repo = GameRepository(tempDir("slot"))
        File(repo.gameDir, "data/partidas").mkdirs()
        repo.importSlot(legacyZip("slot-zip", entries), 4).getOrThrow()
        val folder = File(repo.gameDir, "data/partidas")
        assertTrue(File(folder, "reloaded4.savc").isFile && File(folder, "reloaded4.nfo").isFile && File(folder, "reloaded4_bk.savc").isFile)
    }
}
