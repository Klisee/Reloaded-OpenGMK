package com.klisee.reloaded.gmk

import java.io.File

/**
 * Convierte los datos que dejó Pokémon Reloaded Android (0.2.x a 0.4.x) al formato de Reloaded
 * OpenGMK. La app nueva se instala como una actualización de la antigua, así que sus
 * `SharedPreferences` («launcher») siguen en el dispositivo.
 *
 * Lo recibe como un mapa (`prefs.all`) para poder probarlo sin Android. Reglas:
 *
 *  - Cada valor se migra por separado y un fallo en uno no impide migrar los demás. Antes, un solo
 *    valor con un tipo inesperado abortaba todo y los controles, que eran lo último, se perdían.
 *  - Los tipos se aceptan con tolerancia (un booleano guardado como texto o un número como entero).
 *  - Los controles (posiciones, apariencia y sprites) solo se escriben si en la app nueva todavía no
 *    hay nada, para no pisar lo que la persona ya haya cambiado.
 *  - Los ajustes sueltos solo se migran en una instalación recién estrenada (sin
 *    `settings.properties`), por la misma razón.
 */
object LegacyPrefsMigration {
    /** Es la v2: la v1 se daba por terminada tras un fallo a medias y dejaba los controles sin migrar. */
    const val MARKER = "legacy-migration-v2.done"
    private const val LOG = "legacy-migration.log"
    private val hash = Regex("[0-9a-f]{64}")

    fun migrate(prefs: Map<String, Any?>, root: File, log: (String) -> Unit = {}): Boolean {
        val marker = File(root, MARKER)
        if (marker.isFile) return false
        val notes = mutableListOf<String>()
        fun note(text: String) { notes += text; log(text) }

        // Un dispositivo sin datos antiguos (instalación nueva) no tiene nada que migrar.
        val legacyKeys = prefs.keys.filter { it in KNOWN_KEYS }
        if (legacyKeys.isEmpty()) {
            marker.writeText("sin datos antiguos\n")
            return false
        }

        val fresh = !File(root, "settings.properties").isFile
        val settings = AppSettings(root)
        fun step(name: String, block: () -> Unit) {
            try {
                block()
            } catch (error: Throwable) {
                note("No se pudo migrar «$name»: ${error.javaClass.simpleName}: ${error.message}")
            }
        }

        // Los controles primero: son lo que más se echa de menos.
        step("posiciones de los botones") {
            val text = prefs["touchLayoutV1"] as? String ?: return@step
            val layouts = TouchLayouts.parse(text)
            if (layouts.isNotEmpty() && settings.touchLayouts.isEmpty()) {
                settings.touchLayouts = layouts
                note("Migradas ${layouts.size} posiciones de botones.")
            }
        }
        step("apariencia") {
            val text = prefs["touchAppearanceV1"] as? String ?: return@step
            if (text.isNotBlank() && !File(root, "touch-appearance.conf").isFile) {
                settings.touchAppearance = TouchAppearance.parse(text)
                note("Migrada la apariencia de los controles.")
            }
        }
        step("sprites") {
            val text = prefs["touchSpritesV1"] as? String ?: return@step
            val sprites = parseLegacySprites(text)
            if (sprites.isNotEmpty() && settings.touchSprites.isEmpty()) {
                settings.touchSprites = sprites
                note("Migrados ${sprites.size} sprites personalizados.")
            }
        }

        if (fresh) {
            step("onboardingDone") { bool(prefs["onboardingDone"])?.let { settings.onboardingDone = it } }
            step("keepScreenOn") { bool(prefs["keepScreenOn"])?.let { settings.keepScreenOn = it } }
            step("stickEnabled") { bool(prefs["stickEnabled"])?.let { settings.stickEnabled = it } }
            step("keepAspect") { bool(prefs["keepAspect"])?.let { settings.keepAspect = it } }
            step("showFps") { bool(prefs["showFps"])?.let { settings.showFps = it } }
            step("modsEnabled") { bool(prefs["modsEnabled"])?.let { settings.modsEnabled = it } }
            step("touchOpacity") { number(prefs["touchOpacity"])?.let { settings.touchOpacity = it.coerceIn(.05f, 1f) } }
            step("touchScale") { number(prefs["touchScale"])?.let { settings.touchScale = it.coerceIn(.5f, 2f) } }
            step("moveMode") { (prefs["moveMode"] as? String)?.let { settings.moveMode = it } }
            step("touchStyle") {
                (prefs["touchStyle"] as? String)?.let { settings.touchStyle = if (it == "none") "none" else "classic" }
            }
            step("gameLanguage") { (prefs["gameLanguage"] as? String)?.let { settings.language = it } }
            step("renderMode") {
                (prefs["renderMode"] as? String)?.let { mode ->
                    settings.fpsMode = when (mode) {
                        "60", "120", "uncapped" -> mode
                        else -> "original"
                    }
                }
            }
            step("controlBindings") {
                val bindings = strings(prefs["controlBindings"]).mapNotNull { entry ->
                    val parts = entry.split('=')
                    val action = ControlAction.entries.firstOrNull { it.name == parts.getOrNull(0) } ?: return@mapNotNull null
                    val code = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
                    action to code
                }.toMap()
                if (bindings.isNotEmpty()) settings.controlBindings = bindings
            }
        }

        marker.writeText(if (notes.any { it.startsWith("No se pudo") }) "migrado con avisos\n" else "migrado\n")
        if (notes.isNotEmpty()) runCatching { File(root, LOG).appendText(notes.joinToString("\n", postfix = "\n")) }
        return true
    }

    /** `touchSpritesV1` es un JSON `{ "id": "<sha256>" | "original" }`; el chat se llamaba `t` y vuelve a hacerlo. */
    internal fun parseLegacySprites(text: String): Map<String, String> {
        val json = MiniJson.obj(text)
        val keys = TouchSpriteCatalog.keys
        return keys.mapNotNull { id ->
            val value = (json[id] ?: json[id.replace("/t", "/chat").takeIf { it != id } ?: if (id == "t") "chat" else id]) as? String
            value?.takeIf { hash.matches(it) || (it == "original" && '/' in id) }?.let { id to it }
        }.toMap()
    }

    private fun bool(value: Any?): Boolean? = when (value) {
        is Boolean -> value
        is String -> when (value.lowercase()) { "true", "1" -> true; "false", "0" -> false; else -> null }
        is Number -> value.toInt() != 0
        else -> null
    }

    private fun number(value: Any?): Float? = when (value) {
        is Number -> value.toFloat().takeIf { it.isFinite() }
        is String -> value.toFloatOrNull()?.takeIf { it.isFinite() }
        else -> null
    }

    private fun strings(value: Any?): List<String> = when (value) {
        is Collection<*> -> value.filterIsInstance<String>()
        is String -> value.split(',', ';', '\n').map { it.trim() }.filter { it.isNotEmpty() }
        else -> emptyList()
    }

    private val KNOWN_KEYS = setOf(
        "touchLayoutV1", "touchAppearanceV1", "touchSpritesV1", "onboardingDone", "keepScreenOn",
        "stickEnabled", "keepAspect", "showFps", "touchOpacity", "touchScale", "moveMode", "touchStyle",
        "gameLanguage", "renderMode", "controlBindings",
    )
}
