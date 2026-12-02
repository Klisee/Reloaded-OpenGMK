package com.klisee.reloaded.gmk

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LicensesAndPixelTest {
    private fun licenseFile(name: String) = File("src/commonMain/composeResources/files/licenses/$name.txt")

    @Test
    fun cada_licencia_de_la_pantalla_tiene_su_texto() {
        val names = licenseGroups().flatMap { it.items }.flatMap { it.texts }.toSet()
        assertTrue(names.size >= 8, "debe haber varias licencias distintas: $names")
        for (name in names) {
            val file = licenseFile(name)
            assertTrue(file.isFile && file.length() > 200, "falta el texto de la licencia «$name» en ${file.path}")
        }
    }

    @Test
    fun los_textos_dentro_de_la_app_son_los_mismos_que_los_del_repositorio() {
        val inApp = File("src/commonMain/composeResources/files/licenses").listFiles().orEmpty().filter { it.extension == "txt" }
        assertTrue(inApp.isNotEmpty())
        for (file in inApp) {
            val inRepo = File("../licenses/${file.name}")
            assertTrue(inRepo.isFile, "${file.name} falta en la carpeta licenses/ del repositorio")
            assertEquals(file.readText(), inRepo.readText(), "${file.name} difiere entre la app y el repositorio")
        }
    }

    @Test
    fun las_licencias_conocidas_dicen_lo_que_deben() {
        assertTrue("GNU GENERAL PUBLIC LICENSE" in licenseFile("gpl-2.0").readText())
        assertEquals(File("../LICENSE").readText(), licenseFile("gpl-2.0").readText(), "la GPL de la app es la del repositorio")
        assertTrue("Apache License" in licenseFile("apache-2.0").readText())
        assertTrue("SIL OPEN FONT LICENSE" in licenseFile("ofl-arimo").readText())
        assertTrue("Copyright" in licenseFile("ofl-arimo").readText() && "Arimo" in licenseFile("ofl-arimo").readText())
        assertTrue("Pixelarticons" in licenseFile("mit-pixelarticons").readText() || "Gerrit Halfmann" in licenseFile("mit-pixelarticons").readText())
        assertTrue("wgpu" in licenseFile("rust-dependencies").readText(), "la lista de Rust debe incluir wgpu")
    }

    @Test
    fun los_iconos_pixel_se_construyen_y_cubren_los_de_la_app() {
        val usados = listOf(
            "CatchingPokemon", "Info", "Language", "Article", "SportsEsports", "Speed", "Settings", "Save", "FolderOpen",
            "Download", "Build", "Palette", "Memory", "VideogameAsset", "Tune", "SystemUpdate", "RestartAlt", "PlayArrow",
            "Delete", "ArrowBack", "Refresh", "LightMode", "Storage", "Opacity", "KeyboardArrowRight", "Home", "Favorite",
            "Description", "DarkMode", "Check", "CalendarMonth", "AspectRatio", "Tv", "SystemUpdateAlt", "Share", "Place",
            "Person", "OpenInNew", "NewReleases", "Fullscreen", "FileUpload", "FileDownload", "ErrorOutline", "CloudDownload",
            "ChevronRight", "CheckCircle", "CalendarToday", "Brush", "AutoAwesome",
        )
        for (name in usados) {
            val icon = assertNotNull(PixelIcons.forMaterial(name), "sin icono pixel para $name")
            assertEquals(24f, icon.viewportWidth)
            assertTrue(icon.root.size > 0, "el icono pixel de $name está vacío")
        }
        assertNull(PixelIcons.forMaterial("UnIconoQueNoExiste"))
        assertNull(PixelIcons.named("no-existe"))
    }
}
