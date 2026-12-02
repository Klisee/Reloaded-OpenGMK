package com.klisee.reloaded.gmk

import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Los controles que vienen de Pokémon Reloaded Android: el paquete que exportaba esa app y las
 * preferencias que dejó en el dispositivo. Los formatos son los de su código fuente
 * (TouchControlPack.kt, TouchLayouts.kt, TouchSprites.kt, TouchAppearance.kt).
 */
class LegacyControlsTest {
    private fun tempDir(name: String): File =
        Files.createTempDirectory("reloaded-legacy-$name").toFile().also { it.deleteOnExit() }

    private val layoutsText = "touch-layout-v1\n" +
        "world t 0.61 0.07 1.0 1\n" +
        "world l 0.70 0.07 1.2 1\n" +
        "battle z 0.80 0.80 1.0 1\n"

    // El formato de apariencia de la app antigua: sus estilos eran «modern» y «classic».
    private val appearanceText = "touch-appearance-v1\nstyle=classic\ntint=FF8800\nanimations=1\nhaptics=0\nstrength=STRONG\n"

    private val hash = "a".repeat(64)

    private fun legacyPack(dir: File, manifest: String, sprites: Map<String, ByteArray> = emptyMap()): File {
        val zip = File(dir, "controles-android.zip")
        ZipOutputStream(zip.outputStream()).use { out ->
            out.putNextEntry(ZipEntry("manifest.json"))
            out.write(manifest.toByteArray())
            out.closeEntry()
            for ((path, bytes) in sprites) {
                out.putNextEntry(ZipEntry(path))
                out.write(bytes)
                out.closeEntry()
            }
        }
        return zip
    }

    private fun escape(text: String) = text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

    private fun manifest(
        version: Int = 2,
        sprites: String = "{}",
        original: String = "[]",
        includes: Boolean = true,
        opacity: Int = 70,
    ) = """{
  "format": "pokemon-reloaded-touch-controls",
  "version": $version,
  "layouts": "${escape(layoutsText)}",
  "appearance": "${escape(appearanceText)}",
  "opacity": $opacity,
  "includesSprites": $includes,
  "sprites": $sprites,
  "originalSprites": $original
}"""

    // --- paquete exportado por la app antigua -------------------------------------------------

    @Test
    fun importa_un_paquete_de_la_app_antigua() {
        val dir = tempDir("pack")
        val png = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10, 1, 2, 3)
        val zip = legacyPack(
            dir,
            manifest(
                sprites = """{"world/m": "sprites/world/m.png", "t": "sprites/t.png"}""",
                original = """["battle/e"]""",
            ),
            mapOf("sprites/world/m.png" to png, "sprites/t.png" to png),
        )
        val settings = AppSettings(File(dir, "app"))
        settings.touchScale = 1.4f
        settings.touchAppearance = TouchAppearance(controls = TouchControls.OFFICIAL)

        TouchPack.apply(settings, TouchPack.read(zip), applySettings = true, applySprites = true)

        val chat = assertNotNull(settings.touchLayouts["world/t"], "se pierde la posición del botón de chat")
        assertEquals(0.61f, chat.x)
        assertEquals(1.2f, settings.touchLayouts.getValue("world/l").scale)
        assertEquals(0.7f, settings.touchOpacity, "la opacidad viene en porcentaje")
        assertEquals(1.4f, settings.touchScale, "el paquete no trae tamaño: se conserva el que había")
        assertEquals("FF8800", settings.touchAppearance.colorHex)
        assertEquals(false, settings.touchAppearance.haptics)
        assertEquals(
            TouchControls.OFFICIAL,
            settings.touchAppearance.controls,
            "la app antigua no conocía los controles oficiales: no debe quitarlos",
        )
        assertTrue("world/m" in settings.touchSprites && "t" in settings.touchSprites, "${settings.touchSprites}")
        assertEquals("original", settings.touchSprites["battle/e"])
        assertEquals(png.toList(), settings.spriteFile(settings.touchSprites.getValue("t")).readBytes().toList())
    }

    @Test
    fun el_paquete_antiguo_sin_sprites_solo_cambia_las_posiciones() {
        val dir = tempDir("nosprites")
        val zip = legacyPack(dir, manifest(version = 1, includes = false))
        val settings = AppSettings(File(dir, "app"))
        TouchPack.apply(settings, TouchPack.read(zip), applySettings = true, applySprites = true)
        assertTrue(settings.touchLayouts.isNotEmpty())
        assertTrue(settings.touchSprites.isEmpty())
    }

    @Test
    fun rechaza_un_paquete_antiguo_de_otra_version_o_corrupto() {
        val dir = tempDir("bad")
        assertFailsWith<IllegalStateException> { TouchPack.read(legacyPack(dir, manifest(version = 9))) }
        val broken = File(dir, "roto.zip")
        ZipOutputStream(broken.outputStream()).use {
            it.putNextEntry(ZipEntry("manifest.json")); it.write("{ esto no es json".toByteArray()); it.closeEntry()
        }
        assertFailsWith<IllegalStateException> { TouchPack.read(broken) }
    }

    @Test
    fun un_zip_cualquiera_no_se_toma_por_un_paquete() {
        val dir = tempDir("other")
        val zip = File(dir, "otro.zip")
        ZipOutputStream(zip.outputStream()).use { it.putNextEntry(ZipEntry("juego.exe")); it.write(1); it.closeEntry() }
        val error = assertFailsWith<IllegalStateException> { TouchPack.read(zip) }
        assertTrue("Pokémon Reloaded Android" in error.message.orEmpty(), error.message)
    }

    @Test
    fun el_paquete_propio_sigue_funcionando() {
        val dir = tempDir("own")
        val source = AppSettings(File(dir, "origen"))
        source.touchLayouts = mapOf("world/t" to TouchPlacement(0.5f, 0.1f))
        source.touchOpacity = 0.8f
        source.touchScale = 1.3f
        val target = AppSettings(File(dir, "destino"))
        val exported = TouchPack.export(source, includeSprites = false)
        TouchPack.apply(target, TouchPack.read(exported), applySettings = true, applySprites = true)
        assertEquals(0.5f, target.touchLayouts.getValue("world/t").x)
        assertEquals(0.8f, target.touchOpacity)
        assertEquals(1.3f, target.touchScale)
    }

    // --- el botón de chat se llama «t», también en lo que se guardó con «chat» -----------------

    @Test
    fun el_chat_acepta_el_nombre_antiguo_y_el_intermedio() {
        val parsed = TouchLayouts.parse("touch-layout-v1\nworld t 0.6 0.1 1.0 1\nbattle chat 0.4 0.2 1.0 1\n")
        assertTrue("world/t" in parsed, "${parsed.keys}")
        assertTrue("battle/t" in parsed, "lo guardado como «chat» debe leerse como «t»: ${parsed.keys}")
    }

    @Test
    fun el_chat_tiene_su_sitio_en_la_fila_de_arriba() {
        val chat = TouchLayouts.controls.first { it.id == "t" }
        assertTrue(TouchProfile.WORLD in chat.profiles)
        assertEquals(0.588f, TouchLayouts.original(chat, TouchProfile.WORLD).x)
        assertEquals(0.050f, TouchLayouts.original(chat, TouchProfile.WORLD).y)
        // La fila de arriba no tiene huecos: PKM, O, M, E, chat, L y P, de 0.072 en 0.072.
        val row = listOf("space", "o", "m", "e", "t", "l", "p").map { id ->
            TouchLayouts.original(TouchLayouts.controls.first { it.id == id }, TouchProfile.WORLD).x
        }
        row.zipWithNext().forEach { (a, b) -> assertEquals(0.072f, b - a, 0.002f) }
        assertTrue(TouchLayouts.controls.first { it.id == "g" }.profiles.isEmpty(), "la G ya no sale por defecto")
    }

    // --- preferencias que dejó la app antigua -------------------------------------------------

    private fun legacyPrefs(vararg extra: Pair<String, Any?>): Map<String, Any?> = mapOf(
        "onboardingDone" to true,
        "keepScreenOn" to false,
        "touchOpacity" to 0.65f,
        "touchScale" to 1.2f,
        "moveMode" to "dpad",
        "touchLayoutV1" to layoutsText,
        "touchAppearanceV1" to appearanceText,
        "touchSpritesV1" to """{"world/m": "$hash", "battle/e": "original", "t": "$hash"}""",
        "controlBindings" to setOf("A=65"),
    ) + extra

    @Test
    fun migra_los_controles_de_la_app_antigua() {
        val root = tempDir("migrate")
        assertTrue(LegacyPrefsMigration.migrate(legacyPrefs(), root))
        val settings = AppSettings(root)
        assertTrue("world/t" in settings.touchLayouts, "${settings.touchLayouts.keys}")
        assertEquals("FF8800", settings.touchAppearance.colorHex)
        assertEquals(hash, settings.touchSprites["world/m"])
        assertEquals(hash, settings.touchSprites["t"], "el sprite del chat se pierde")
        assertEquals("original", settings.touchSprites["battle/e"])
        assertEquals(true, settings.onboardingDone)
        assertEquals(0.65f, settings.touchOpacity)
        assertEquals("dpad", settings.moveMode)
        assertTrue(File(root, LegacyPrefsMigration.MARKER).isFile)
        // Una segunda vez no hace nada.
        assertEquals(false, LegacyPrefsMigration.migrate(legacyPrefs("touchScale" to 2f), root))
        assertEquals(1.2f, settings.touchScale)
    }

    @Test
    fun un_valor_con_tipo_inesperado_no_impide_migrar_los_controles() {
        val root = tempDir("types")
        val prefs = legacyPrefs(
            "touchScale" to mapOf("esto" to "no es un número"),
            "keepScreenOn" to "false",
            "touchOpacity" to 1,
            "controlBindings" to 42,
        )
        LegacyPrefsMigration.migrate(prefs, root)
        val settings = AppSettings(root)
        assertTrue(settings.touchLayouts.isNotEmpty(), "los controles se perdían si fallaba un valor anterior")
        assertTrue(settings.touchSprites.isNotEmpty())
        assertEquals(false, settings.keepScreenOn, "un booleano guardado como texto se acepta")
        assertEquals(1.0f, settings.touchOpacity, "un número entero se acepta")
    }

    @Test
    fun migra_los_controles_aunque_la_app_nueva_ya_hubiera_escrito_ajustes() {
        val root = tempDir("partial")
        // La app nueva ya había arrancado una vez: tiene sus ajustes y su marca vieja (v1).
        val settings = AppSettings(root)
        settings.moveMode = "joystick"
        File(root, "legacy-migration-v1.done").writeText("settings.properties ya existia\n")
        LegacyPrefsMigration.migrate(legacyPrefs(), root)
        assertTrue(AppSettings(root).touchLayouts.isNotEmpty(), "con la marca v1 los controles no se migraban nunca")
        assertEquals("joystick", AppSettings(root).moveMode, "no debe pisar lo que ya había cambiado")
    }

    @Test
    fun un_dispositivo_sin_datos_antiguos_no_se_toca() {
        val root = tempDir("fresh")
        assertEquals(false, LegacyPrefsMigration.migrate(emptyMap(), root))
        assertNull(File(root, "settings.properties").takeIf { it.isFile })
        assertTrue(File(root, LegacyPrefsMigration.MARKER).isFile)
    }

    // --- el lector de JSON --------------------------------------------------------------------

    @Test
    fun el_lector_de_json_entiende_el_manifiesto() {
        val json = MiniJson.obj("""{"a": "x\ny \"q\" \u00e9", "n": 70, "b": true, "l": [1, "dos", null], "o": {"k": false}}""")
        assertEquals("x\ny \"q\" é", json["a"])
        assertEquals(70.0, json["n"])
        assertEquals(true, json["b"])
        assertEquals(listOf(1.0, "dos", null), json["l"])
        assertEquals(mapOf("k" to false), json["o"])
        assertFailsWith<IllegalArgumentException> { MiniJson.parse("{\"a\": }") }
        assertFailsWith<IllegalArgumentException> { MiniJson.parse("[1, 2") }
        assertFailsWith<IllegalArgumentException> { MiniJson.parse("[".repeat(100)) }
    }
}
