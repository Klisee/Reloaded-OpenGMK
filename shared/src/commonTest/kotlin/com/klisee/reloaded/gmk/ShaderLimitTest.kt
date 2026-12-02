package com.klisee.reloaded.gmk

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** El launcher y el motor aplican el mismo límite: dos shaders activos a la vez. */
class ShaderLimitTest {
    private fun repoWithMods(name: String, vararg ids: String): GameRepository {
        val root = File(System.getProperty("java.io.tmpdir"), "reloaded-shaders-$name").apply { deleteRecursively(); mkdirs() }
        val repo = GameRepository(root)
        for (id in ids) {
            File(repo.gameDir, "mods/$id").mkdirs()
            File(repo.gameDir, "mods/$id/mod.ini").writeText("name=$id\nenabled=0\neffect=fx\ninvert=1\n")
        }
        return repo
    }

    private fun enabledIds(repo: GameRepository) = repo.mods().filter { it.enabled }.map { it.id }.sorted()

    @Test
    fun al_activar_un_tercero_se_apaga_el_mas_antiguo() {
        val repo = repoWithMods("third", "a", "b", "c", "d")
        fun entry(id: String) = repo.mods().first { it.id == id }
        assertTrue(repo.setModEnabled(entry("a"), true).isEmpty())
        assertTrue(repo.setModEnabled(entry("b"), true).isEmpty())
        val off = repo.setModEnabled(entry("c"), true)
        assertEquals(listOf("a"), off.map { it.id })
        assertEquals(listOf("b", "c"), enabledIds(repo))
        assertEquals(listOf("b"), repo.setModEnabled(entry("d"), true).map { it.id })
        assertEquals(listOf("c", "d"), enabledIds(repo))
    }

    @Test
    fun apagar_uno_deja_sitio_sin_tocar_al_otro() {
        val repo = repoWithMods("free", "a", "b", "c")
        fun entry(id: String) = repo.mods().first { it.id == id }
        repo.setModEnabled(entry("a"), true)
        repo.setModEnabled(entry("b"), true)
        repo.setModEnabled(entry("a"), false)
        assertTrue(repo.setModEnabled(entry("c"), true).isEmpty())
        assertEquals(listOf("b", "c"), enabledIds(repo))
    }

    @Test
    fun un_estado_anterior_al_limite_se_recorta_al_listar() {
        val repo = repoWithMods("legacy", "a", "b", "c", "d")
        for (id in listOf("a", "b", "c", "d")) {
            val manifest = File(repo.gameDir, "mods/$id/mod.ini")
            manifest.writeText(manifest.readText().replace("enabled=0", "enabled=1"))
        }
        assertEquals(listOf("c", "d"), enabledIds(repo))
    }
}
