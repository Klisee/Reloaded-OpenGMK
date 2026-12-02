package com.klisee.reloaded.gmk

import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** El zip de partidas tiene que ser el mismo que hace (y lee) la versión oficial de Android. */
class OfficialSavesZipTest {
    private fun tempDir(name: String) = File(System.getProperty("java.io.tmpdir"), "reloaded-saves-$name").apply {
        deleteRecursively(); mkdirs()
    }

    private fun sha(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02X".format(it) }

    private fun repoWithSaves(name: String): GameRepository {
        val repo = GameRepository(tempDir(name))
        val folder = File(repo.gameDir, "data/partidas").apply { mkdirs() }
        File(folder, "reloaded1.savc").writeBytes(ByteArray(300) { (it * 7).toByte() })
        File(folder, "reloaded1.nfo").writeBytes("Ash\r\n1\r\n1\r\nRuta 1\r\n21\r\n447\r\n20261129".toByteArray())
        File(folder, "reloaded1.data").writeBytes("5050\r\n4214\r\n".toByteArray())
        File(folder, "reloaded1_bk.savc").writeBytes(ByteArray(280) { it.toByte() })
        File(folder, "reloaded1_bk.nfo").writeBytes("Ash\r\n0".toByteArray())
        File(folder, "reloaded1_bk.data").writeBytes("5050\r\n".toByteArray())
        File(folder, "reloaded3.savc").writeBytes(ByteArray(120) { 3 })
        File(folder, "reloaded3.nfo").writeBytes("Blaze".toByteArray())
        // Cosas que la oficial no conoce y no deben ir en el zip.
        File(folder, "reloaded2.sav").writeBytes(ByteArray(10))
        File(folder, "preonline").mkdirs()
        File(folder, "preonline/reloaded1.savc").writeBytes(ByteArray(10))
        File(repo.gameDir, "data/equipos").mkdirs()
        File(repo.gameDir, "data/equipos/a.team").writeBytes(ByteArray(10))
        return repo
    }

    @Test
    fun el_zip_lleva_manifiesto_y_las_rutas_de_la_oficial() {
        val zip = repoWithSaves("export").exportSaves().getOrThrow()
        ZipFile(zip).use { z ->
            val names = z.entries().asSequence().map { it.name }.toList()
            assertEquals("ogmk-partidas.txt", names.first(), "el manifiesto va primero")
            assertTrue(names.drop(1).all { it.startsWith("data/partidas/") && it.count { c -> c == '/' } == 2 }, names.toString())
            assertEquals(
                listOf(
                    "reloaded1.savc", "reloaded1.nfo", "reloaded1.data", "reloaded1_bk.savc", "reloaded1_bk.nfo", "reloaded1_bk.data",
                    "reloaded3.savc", "reloaded3.nfo",
                ),
                names.drop(1).map { it.substringAfterLast('/') },
            )
            val text = z.getInputStream(z.getEntry("ogmk-partidas.txt")).readBytes().toString(Charsets.UTF_8)
            val lines = text.split("\n")
            assertEquals("OGMK_SAVES_ZIP 1", lines[0])
            assertEquals("product reloaded", lines[1])
            assertTrue(lines[2].startsWith("origin ") && lines[3].startsWith("version "))
            assertEquals(listOf("slot 1", "slot 3"), lines.filter { it.startsWith("slot ") })
            // Cada componente: nombre, tamaño, SHA-256 y función, y coinciden con los archivos del zip.
            val kinds = mutableMapOf<String, String>()
            for (line in lines.filter { it.startsWith("component ") }) {
                val (_, file, size, hash, kind) = line.split(" ")
                val bytes = z.getInputStream(z.getEntry("data/partidas/$file")).readBytes()
                assertEquals(size.toInt(), bytes.size, file)
                assertEquals(sha(bytes), hash, file)
                kinds[file] = kind
            }
            assertEquals("load", kinds["reloaded1.savc"])
            assertEquals("presentation", kinds["reloaded1.nfo"])
            assertEquals("auxiliary", kinds["reloaded1.data"])
            assertEquals("game-backup", kinds["reloaded1_bk.savc"])
            // La última línea es el SHA-256 de todo lo anterior.
            val endIndex = lines.indexOfFirst { it.startsWith("end ") }
            val before = lines.take(endIndex).joinToString("") { it + "\n" }
            assertEquals("end " + sha(before.toByteArray()), lines[endIndex])
            assertEquals("", lines.last(), "termina en salto de línea")
        }
    }

    @Test
    fun exportar_una_ranura_solo_lleva_esa_ranura() {
        val zip = repoWithSaves("slot").exportSlot(3).getOrThrow()
        ZipFile(zip).use { z ->
            val names = z.entries().asSequence().map { it.name }.toList()
            assertEquals(listOf("ogmk-partidas.txt", "data/partidas/reloaded3.savc", "data/partidas/reloaded3.nfo"), names)
        }
    }

    @Test
    fun lo_que_exportamos_se_vuelve_a_importar() {
        val zip = repoWithSaves("roundtrip-a").exportSaves().getOrThrow()
        val other = GameRepository(tempDir("roundtrip-b"))
        File(other.gameDir, "data").mkdirs()
        assertEquals(2, other.importSaves(zip).getOrThrow())
        val folder = File(other.gameDir, "data/partidas")
        assertTrue(File(folder, "reloaded1.savc").isFile && File(folder, "reloaded3.savc").isFile)
        assertTrue(File(folder, "reloaded1_bk.data").isFile)
    }

    @Test
    fun una_ranura_del_zip_de_la_oficial_se_importa_en_otra_ranura() {
        val zip = repoWithSaves("slotimport-a").exportSlot(1).getOrThrow()
        val other = GameRepository(tempDir("slotimport-b"))
        File(other.gameDir, "data/partidas").mkdirs()
        assertEquals(6, other.importSlot(zip, 2).getOrThrow())
        assertTrue(File(other.gameDir, "data/partidas/reloaded2.savc").isFile)
        assertTrue(File(other.gameDir, "data/partidas/reloaded2_bk.nfo").isFile)
    }
}
