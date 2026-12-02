package com.klisee.reloaded.gmk

import android.content.res.AssetManager
import java.io.File
import kotlin.math.roundToInt

object EngineConfig {
    fun write(
        root: File,
        settings: AppSettings,
        assets: AssetManager,
        padConnected: Boolean,
        refreshRate: Float = 60f,
    ) {
        root.mkdirs()
        val scaling = if (settings.keepAspect) "aspect" else "full"
        val detectedHz = refreshRate.roundToInt().coerceAtLeast(60)
        val render = when (settings.fpsMode) {
            "60" -> "60"
            "120" -> "120"
            "uncapped" -> detectedHz.toString()
            else -> "native"
        }
        val showFps = if (settings.showFps) "1" else "0"
        File(root, "video.conf").writeText(
            buildString {
                appendLine("scaling=$scaling")
                appendLine("render=$render")
                appendLine("show_fps=$showFps")
                appendLine("renderer=${settings.renderer}")
            },
        )
        settings.writeControls(settings.controlBindings, settings.stickEnabled, padConnected)
        // Con los controles oficiales dibuja el juego: el launcher no pinta ninguno y enciende la
        // interfaz del propio juego. Son dos formas de jugar, no dos capas a la vez.
        val gameOverlay = settings.touchAppearance.controls == TouchControls.OFFICIAL
        // Los dos diseños tienen la misma distribución (la del overlay clásico del motor): solo cambian
        // los sprites. El Transparente los trae planos y translúcidos.
        val transparent = settings.touchAppearance.design == TouchDesign.TRANSPARENT
        val touchStyle = when {
            gameOverlay -> "none"
            settings.touchStyle == "none" -> "none"
            else -> "classic"
        }
        applyTouchSkin(root, assets, transparent)
        File(root, "touch.conf").writeText(
            buildString {
                appendLine("style=$touchStyle")
                appendLine("move=${settings.moveMode}")
                appendLine("scale=${settings.touchScale}")
                appendLine("opacity=${settings.touchOpacity}")
                // Interfaz táctil del propio juego. Cuando está activa, el motor calla los
                // controles del launcher: son dos formas de jugar, no dos capas.
                appendLine("game_overlay=${if (gameOverlay) "1" else "0"}")
            },
        )
        File(root, "touch-layout.conf").writeText(com.klisee.reloaded.gmk.TouchLayouts.encode(settings.touchLayouts))
        File(root, "touch-appearance.conf").writeText(settings.touchAppearance.encode())
        File(root, "game/data/text").mkdirs()
        // La posición del idioma en data/text/lan.txt del juego: 0 español, 1 inglés, 2 portugués.
        // Las versiones del juego anteriores a la 1.9.3 no traen portugués: ahí se usa inglés.
        val language = when (settings.language) {
            "es", "en", "pt" -> settings.language
            else -> when (java.util.Locale.getDefault().language) {
                "es" -> "es"
                "pt" -> "pt"
                else -> "en"
            }
        }
        val hasPortuguese = File(root, "game/data/text/br").isDirectory
        File(root, "game/data/text/config.ini").writeText(
            when {
                language == "pt" && hasPortuguese -> " 2"
                language == "es" -> " 0"
                else -> " 1"
            },
        )
        TouchLabels.writeRuntime(root)
        TouchSpriteRuntime.writeRuntime(root, assets, settings.touchSprites)
    }

    /**
     * Añade a un manifiesto ya instalado los textos en inglés que le falten. Solo añade esas
     * claves: el interruptor y los ajustes que haya tocado el jugador no se pisan.
     */
    private fun backfillEnglish(target: File, builtin: String) {
        fun pairs(text: String) = text.lines().mapNotNull { line ->
            val clean = line.trim()
            if (clean.isEmpty() || clean.startsWith("#") || clean.startsWith(";") || !clean.contains('=')) null
            else clean.substringBefore('=').trim().lowercase() to clean.substringAfter('=').trim()
        }
        val current = target.readText()
        val have = pairs(current).map { it.first }.toSet()
        val missing = pairs(builtin).filter { (key, value) -> key in ENGLISH_KEYS && key !in have && value.isNotEmpty() }
        if (missing.isEmpty()) return
        val separator = if (current.endsWith("\n")) "" else "\n"
        target.writeText(current + separator + missing.joinToString("") { (key, value) -> "$key=$value\n" })
    }

    private val ENGLISH_KEYS = setOf("name_en", "description_en", "name_pt", "description_pt")

    /** Deja los shaders incluidos (CRT y Game Boy) en la carpeta del juego. No pisa los que ya existen. */
    fun installBuiltInShaders(root: File, assets: AssetManager) {
        // Shaders que se incluyeron antes y ya no.
        File(root, "game/mods/scale6x").deleteRecursively()
        val ids = runCatching { assets.list("mods")?.toList() }.getOrNull().orEmpty()
        for (id in ids) {
            val target = File(root, "game/mods/$id/mod.ini")
            runCatching {
                val builtin = assets.open("mods/$id/mod.ini").use { it.readBytes().toString(Charsets.UTF_8) }
                if (!target.isFile) {
                    target.parentFile?.mkdirs()
                    target.writeText(builtin)
                } else {
                    backfillEnglish(target, builtin)
                }
            }
        }
    }

    /**
     * Deja junto al juego los sprites del diseño elegido. Los del Clásico son los de la raíz de assets;
     * los del Transparente viven en `assets/transparent` y se copian encima. Al volver al Clásico se
     * restauran los originales y se quitan los que solo existen en el Transparente (números, letras,
     * cruceta...), para que ese diseño no muestre botones planos sueltos.
     */
    fun applyTouchSkin(root: File, assets: AssetManager, transparent: Boolean) {
        val skin = runCatching { assets.list("transparent")?.toList() }.getOrNull().orEmpty().filter { it.endsWith(".png") }
        val originals = runCatching { assets.list("")?.toSet() }.getOrNull().orEmpty()
        for (name in skin) {
            runCatching {
                when {
                    transparent -> assets.open("transparent/$name").use { input -> File(root, name).outputStream().use { input.copyTo(it) } }
                    name in originals -> assets.open(name).use { input -> File(root, name).outputStream().use { input.copyTo(it) } }
                    else -> File(root, name).delete()
                }
            }
        }
    }

    /**
     * Copia los sprites y recursos de la app junto al juego. Los sprites del diseño elegido se aplican al
     * final: esta función repone los originales, así que si el diseño se aplicara antes se perdería.
     */
    fun copyAssets(root: File, assets: AssetManager, transparent: Boolean = false) {
        root.mkdirs()
        val names = runCatching { assets.list("")?.toList() }.getOrNull().orEmpty()
        for (name in names) {
            if (!name.endsWith(".png", true) && name != "soundfont.sf2") continue
            runCatching {
                assets.open(name).use { input ->
                    File(root, name).outputStream().use { output -> input.copyTo(output) }
                }
            }
        }
        applyTouchSkin(root, assets, transparent)
        installBuiltInShaders(root, assets)
        val soundfont = File(root, "soundfont.sf2")
        if (soundfont.isFile) {
            val game = File(root, "game")
            if (game.isDirectory) soundfont.copyTo(File(game, "soundfont.sf2"), overwrite = true)
        }
    }
}
