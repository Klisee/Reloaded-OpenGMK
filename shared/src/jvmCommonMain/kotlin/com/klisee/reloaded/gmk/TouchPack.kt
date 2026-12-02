package com.klisee.reloaded.gmk

import java.io.File
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object TouchPack {
    private const val FORMAT = "reloaded-opengmk-touch"
    private const val VERSION = "1"

    /** Formato del paquete de controles que exportaba Pokémon Reloaded Android (0.2.x a 0.4.x). */
    private const val LEGACY_FORMAT = "pokemon-reloaded-touch-controls"

    /** Límites al leer un paquete, para que un zip hecho a propósito no llene la memoria. */
    private const val MAX_ENTRY_BYTES = 8 * 1024 * 1024
    private const val MAX_TOTAL_BYTES = 32 * 1024 * 1024
    private const val MAX_ENTRIES = 400

    data class Pack(
        val layouts: Map<String, TouchPlacement>,
        val appearance: TouchAppearance,
        val sprites: Map<String, ByteArray>,
        val opacity: Float = .5f,
        /** `null` si el paquete no trae tamaño: se deja el que ya hay. */
        val scale: Float? = 1f,
        /** Sprites que el paquete deja en el original (solo los de perfil: `world/…` y `battle/…`). */
        val resetSprites: List<String> = emptyList(),
        /** Viene de Pokémon Reloaded Android: no sabe nada de los controles oficiales. */
        val fromLegacyApp: Boolean = false,
    )

    fun export(settings: AppSettings, includeSprites: Boolean): File {
        val output = File(settings.exportDir(), "controles.zip")
        output.parentFile?.mkdirs()
        val properties = Properties().apply {
            setProperty("format", FORMAT)
            setProperty("version", VERSION)
            setProperty("layouts", TouchLayouts.encode(settings.touchLayouts))
            setProperty("appearance", settings.touchAppearance.encode())
            setProperty("opacity", settings.touchOpacity.toString())
            setProperty("scale", settings.touchScale.toString())
            setProperty("includesSprites", includeSprites.toString())
        }
        ZipOutputStream(output.outputStream().buffered()).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.properties"))
            properties.store(zip, "Reloaded OpenGMK touch controls")
            zip.closeEntry()
            if (includeSprites) {
                for ((id, value) in settings.touchSprites) {
                    if (value == "original") continue
                    val file = settings.spriteFile(value)
                    if (!file.isFile) continue
                    zip.putNextEntry(ZipEntry("sprites/${id.replace("/", "__")}.png"))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
        return output
    }

    fun read(file: File): Pack {
        val entries = readEntries(file)
        return when {
            "manifest.properties" in entries -> readCurrent(entries)
            "manifest.json" in entries -> readLegacy(entries)
            else -> error(
                tr(
                    "El zip no es un paquete de controles. Hace falta uno exportado desde Reloaded OpenGMK " +
                    "o desde Pokémon Reloaded Android.",
                    "The zip is not a controls pack. You need one exported from Reloaded OpenGMK " +
                    "or from Pokémon Reloaded Android.",
                    "O zip não é um pacote de controles. É necessário um exportado do Reloaded OpenGMK " +
                    "ou do Pokémon Reloaded Android.",
                ),
            )
        }
    }

    /** Lee las entradas del zip con tope de tamaño y sin tocar el disco (no hay rutas que extraer). */
    private fun readEntries(file: File): Map<String, ByteArray> {
        val entries = linkedMapOf<String, ByteArray>()
        var total = 0L
        ZipInputStream(file.inputStream().buffered()).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (entries.size >= MAX_ENTRIES) error(tr("El paquete tiene demasiados archivos.", "The pack has too many files.", "O pacote tem arquivos demais."))
                if (!entry.isDirectory) {
                    val bytes = readBounded(zip, MAX_ENTRY_BYTES)
                    total += bytes.size
                    if (total > MAX_TOTAL_BYTES) error(tr("El paquete es demasiado grande.", "The pack is too large.", "O pacote é grande demais."))
                    entries[entry.name.replace('\\', '/')] = bytes
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        return entries
    }

    private fun readBounded(input: java.io.InputStream, limit: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            if (out.size().toLong() + n > limit) error(tr("Un archivo del paquete supera el tamaño permitido.", "A file in the pack exceeds the allowed size.", "Um arquivo do pacote excede o tamanho permitido."))
            out.write(buffer, 0, n)
        }
        return out.toByteArray()
    }

    private fun spriteEntries(entries: Map<String, ByteArray>): Map<String, ByteArray> {
        val sprites = linkedMapOf<String, ByteArray>()
        for ((name, bytes) in entries) {
            if (!name.startsWith("sprites/") || !name.endsWith(".png")) continue
            // Los propios guardan «world__a.png»; los de Android, «world/a.png».
            val id = name.removePrefix("sprites/").removeSuffix(".png").replace("__", "/")
            if (id in TouchSpriteCatalog.keys) sprites[id] = bytes
        }
        return sprites
    }

    private fun readCurrent(entries: Map<String, ByteArray>): Pack {
        val values = Properties().apply { load(entries.getValue("manifest.properties").toString(Charsets.ISO_8859_1).reader()) }
        if (values.getProperty("format") != FORMAT) error(tr("El paquete no es de Reloaded OpenGMK.", "The pack is not from Reloaded OpenGMK.", "O pacote não é do Reloaded OpenGMK."))
        return Pack(
            layouts = TouchLayouts.parse(values.getProperty("layouts").orEmpty()),
            appearance = TouchAppearance.parse(values.getProperty("appearance").orEmpty()),
            sprites = spriteEntries(entries),
            opacity = values.getProperty("opacity")?.toFloatOrNull()?.coerceIn(.05f, 1f) ?: .5f,
            scale = values.getProperty("scale")?.toFloatOrNull()?.coerceIn(.5f, 2f) ?: 1f,
        )
    }

    /**
     * Paquete de Pokémon Reloaded Android: `manifest.json` con las posiciones y la apariencia como
     * texto, la opacidad en porcentaje y los sprites en `sprites/<id>.png` (con subcarpeta para los
     * de perfil, p. ej. `sprites/world/a.png`).
     */
    private fun readLegacy(entries: Map<String, ByteArray>): Pack {
        val manifest = try {
            MiniJson.obj(entries.getValue("manifest.json").toString(Charsets.UTF_8))
        } catch (e: IllegalArgumentException) {
            throw IllegalStateException(tr("El paquete está dañado: ${e.message}", "The pack is corrupted: ${e.message}", "O pacote está corrompido: ${e.message}"), e)
        }
        if (manifest["format"] != LEGACY_FORMAT) error(tr("El paquete no es de Pokémon Reloaded Android.", "The pack is not from Pokémon Reloaded Android.", "O pacote não é do Pokémon Reloaded Android."))
        val version = (manifest["version"] as? Double)?.toInt()
        if (version == null || version !in 1..2) error(tr("Formato de paquete no compatible (versión ${version ?: "desconocida"}).", "Unsupported pack format (version ${version ?: "unknown"}).", "Formato de pacote não compatível (versão ${version ?: "desconhecida"})."))

        val percent = (manifest["opacity"] as? Double)?.toInt()
        val includesSprites = manifest["includesSprites"] == true
        val declared = (manifest["sprites"] as? Map<*, *>).orEmpty()
        val sprites = linkedMapOf<String, ByteArray>()
        if (includesSprites) {
            for ((id, path) in declared) {
                if (id !is String || path !is String || id !in TouchSpriteCatalog.keys) continue
                entries[path]?.let { sprites[id] = it }
            }
        }
        val reset = if (includesSprites) {
            (manifest["originalSprites"] as? List<*>).orEmpty()
                .filterIsInstance<String>()
                .filter { '/' in it && it in TouchSpriteCatalog.keys && it !in sprites }
        } else {
            emptyList()
        }
        return Pack(
            layouts = TouchLayouts.parse(manifest["layouts"] as? String ?: ""),
            appearance = TouchAppearance.parse(manifest["appearance"] as? String ?: ""),
            sprites = sprites,
            opacity = (percent ?: 50).coerceIn(5, 100) / 100f,
            scale = null,
            resetSprites = reset,
            fromLegacyApp = true,
        )
    }

    fun apply(settings: AppSettings, pack: Pack, applySettings: Boolean, applySprites: Boolean) {
        if (applySettings) {
            settings.touchLayouts = pack.layouts
            // La app antigua no conocía los controles oficiales: su paquete no debe devolver a
            // quien los tenga elegidos a los del launcher.
            settings.touchAppearance = if (pack.fromLegacyApp) {
                pack.appearance.copy(controls = settings.touchAppearance.controls)
            } else {
                pack.appearance
            }
            settings.touchOpacity = pack.opacity
            pack.scale?.let { settings.touchScale = it }
        }
        if (applySprites) {
            for ((id, bytes) in pack.sprites) settings.stageSprite(id, bytes)
            for (id in pack.resetSprites) settings.resetSprite(id)
        }
    }
}
