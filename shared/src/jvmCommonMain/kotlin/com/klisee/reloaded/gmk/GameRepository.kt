package com.klisee.reloaded.gmk

import com.klisee.reloaded.gmk.carrier.CarrierReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.IOException
import java.nio.charset.Charset
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Locale
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipFile
import kotlin.math.max

class GameRepository(
    private val root: File,
    /**
     * Lee el directorio central de un zip con el charset dado (`null` es UTF-8). Es un parámetro
     * para poder probar el comportamiento de Android: allí un nombre que no es UTF-8 lanza
     * `IllegalArgumentException: MALFORMED[1]` al recorrer las entradas, mientras que la JVM de
     * escritorio lanza `ZipException` al abrir el archivo.
     */
    private val readZipEntries: (File, Charset?) -> List<ZipEntry> = ::readZipEntriesDefault,
) {

    sealed interface Status {
        data object Missing : Status
        data class Ready(
            val exe: String,
            val version: String?,
            val installedAt: Long,
            val sizeBytes: Long,
        ) : Status
    }

    val gameDir: File get() = File(root, "game")
    val logFile: File get() = File(root, "app.log")
    private val metaFile: File get() = File(root, "game.json")
    private val saveFolders = listOf("partidas", "equipos", "char_custom")

    data class SaveSlot(
        val index: Int,
        val name: String?,
        val seen: String?,
        val caught: String?,
        val place: String?,
        val spriteId: Int? = null,
        val pkmnId: Int? = null,
    )

    data class SlotArt(
        val portraitPath: String? = null,
        val pkmnPath: String? = null,
    )

    fun status(): Status {
        val exe = findExe(gameDir) ?: return Status.Missing
        val data = File(gameDir, "data")
        if (!data.isDirectory || (data.listFiles()?.size ?: 0) < 5) return Status.Missing
        val lines = runCatching { metaFile.readLines() }.getOrDefault(emptyList())
        val values = lines.mapNotNull { line ->
            val key = line.substringBefore('=', "").trim()
            if (key.isEmpty()) null else key to line.substringAfter('=', "").trim()
        }.toMap()
        val storedSize = values["sizeBytes"]?.toLongOrNull()?.takeIf { it > 0L }
        val sizeBytes = storedSize ?: runCatching {
            gameDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }.getOrDefault(0L)
        val storedInstalledAt = values["installedAt"]?.toLongOrNull()?.takeIf { it > 0L }
        val installedAt = storedInstalledAt ?: exe.lastModified().takeIf { it > 0L }
            ?: gameDir.lastModified().takeIf { it > 0L }
            ?: System.currentTimeMillis()
        if (storedSize == null || storedInstalledAt == null) {
            runCatching {
                metaFile.writeText("installedAt=$installedAt\nsizeBytes=$sizeBytes\n")
            }
        }
        return Status.Ready(
            exe = exe.name,
            version = versionFromName(exe.name),
            installedAt = installedAt,
            sizeBytes = sizeBytes,
        )
    }

    fun prepare() {
        root.mkdirs()
        gameDir.mkdirs()
        gameDir.listFiles().orEmpty()
            .filter { it.isFile && it.extension.equals("exe", true) && it.name.contains("online", true) }
            .forEach { it.delete() }
    }

    fun gameExe(): File? = findExe(gameDir)

    data class ModEntry(
        val id: String,
        val name: String,
        val version: String,
        val author: String,
        val description: String,
        val enabled: Boolean,
        val manifest: File,
        val nameEn: String = "",
        val descriptionEn: String = "",
        val namePt: String = "",
        val descriptionPt: String = "",
    )

    fun modsEnabled(): Boolean {
        val mods = File(gameDir, "mods")
        return File(mods, "enabled.flag").isFile && !File(mods, "disabled.flag").isFile
    }

    fun setModsEnabled(enabled: Boolean) {
        val mods = File(gameDir, "mods").apply { mkdirs() }
        val enabledFlag = File(mods, "enabled.flag")
        val disabledFlag = File(mods, "disabled.flag")
        if (enabled) {
            disabledFlag.delete()
            enabledFlag.writeText("1")
        } else {
            enabledFlag.delete()
            disabledFlag.writeText("1")
        }
    }

    fun mods(): List<ModEntry> {
        val dir = File(gameDir, "mods")
        if (!dir.isDirectory) return emptyList()
        // Un estado anterior al límite puede traer más de dos activados: se recorta al listar.
        enforceShaderLimit()
        return dir.listFiles().orEmpty()
            .filter { it.isDirectory && File(it, "mod.ini").isFile }
            .sortedBy { it.name.lowercase() }
            .map { folder ->
                val manifest = File(folder, "mod.ini")
                val values = manifest.readLines().mapNotNull { line ->
                    val text = line.trim()
                    if (text.isEmpty() || text.startsWith("#") || text.startsWith(";") || !text.contains('=')) null
                    else text.substringBefore('=').trim().lowercase() to text.substringAfter('=').trim()
                }.toMap()
                ModEntry(
                    id = folder.name,
                    name = values["name"].orEmpty().ifEmpty { folder.name },
                    version = values["version"].orEmpty(),
                    author = values["author"].orEmpty(),
                    description = values["description"].orEmpty(),
                    enabled = values["enabled"].orEmpty().lowercase().let { it != "0" && it != "false" && it != "no" && it != "off" },
                    manifest = manifest,
                    nameEn = values["name_en"].orEmpty(),
                    descriptionEn = values["description_en"].orEmpty(),
                    namePt = values["name_pt"].orEmpty(),
                    descriptionPt = values["description_pt"].orEmpty(),
                )
            }
    }

    /** Cuántos shaders pueden estar activos a la vez; el motor aplica el mismo límite. */
    private val maxActiveShaders = 2

    private fun manifestValue(manifest: File, key: String): String? =
        manifest.readLines().firstOrNull { it.substringBefore('=').trim().equals(key, ignoreCase = true) && it.contains('=') }
            ?.substringAfter('=')?.trim()

    private fun writeManifestKey(manifest: File, key: String, value: String) {
        val lines = manifest.readLines().toMutableList()
        val index = lines.indexOfFirst { it.substringBefore('=').trim().equals(key, ignoreCase = true) }
        if (index >= 0) lines[index] = "$key=$value" else lines.add("$key=$value")
        manifest.writeText(lines.joinToString("\n") + "\n")
    }

    private fun isManifestEnabled(manifest: File): Boolean =
        manifestValue(manifest, "enabled").orEmpty().lowercase().let { it != "0" && it != "false" && it != "no" && it != "off" }

    /** Los shaders activados, del más antiguo al más reciente (`order`; sin él cuentan como los más antiguos). */
    private fun enabledOldestFirst(): List<ModEntry> =
        File(gameDir, "mods").listFiles().orEmpty()
            .filter { it.isDirectory && File(it, "mod.ini").isFile }
            .map { it to File(it, "mod.ini") }
            .filter { (_, manifest) -> isManifestEnabled(manifest) }
            .sortedWith(compareBy({ (_, manifest) -> manifestValue(manifest, "order")?.toLongOrNull() ?: 0L }, { (folder, _) -> folder.name }))
            .map { (folder, manifest) -> ModEntry(folder.name, manifestValue(manifest, "name").orEmpty().ifEmpty { folder.name }, "", "", "", true, manifest,
                nameEn = manifestValue(manifest, "name_en").orEmpty(), descriptionEn = "", namePt = manifestValue(manifest, "name_pt").orEmpty()) }

    /** Si hay más de dos shaders activados, apaga los más antiguos. Devuelve los que apagó. */
    fun enforceShaderLimit(): List<ModEntry> {
        val list = enabledOldestFirst()
        val off = list.take((list.size - maxActiveShaders).coerceAtLeast(0))
        off.forEach { writeManifestKey(it.manifest, "enabled", "0") }
        return off
    }

    /**
     * Activa o desactiva un shader. Al activar se apunta cuándo, y si ya había dos activados se apaga
     * el más antiguo: devuelve esos shaders para poder avisar.
     */
    fun setModEnabled(entry: ModEntry, enabled: Boolean): List<ModEntry> {
        writeManifestKey(entry.manifest, "enabled", if (enabled) "1" else "0")
        if (!enabled) return emptyList()
        val newest = File(gameDir, "mods").listFiles().orEmpty()
            .mapNotNull { File(it, "mod.ini").takeIf(File::isFile)?.let { m -> manifestValue(m, "order")?.toLongOrNull() } }
            .maxOrNull() ?: 0L
        writeManifestKey(entry.manifest, "order", (newest + 1).toString())
        return enforceShaderLimit()
    }

    fun saveSlots(): List<SaveSlot> {
        val folder = File(gameDir, "data/partidas")
        val pattern = Regex("^reloaded(\\d+)\\.[a-z]+$", RegexOption.IGNORE_CASE)
        val used = folder.listFiles().orEmpty()
            .mapNotNull { pattern.find(it.name)?.groupValues?.get(1)?.toIntOrNull() }
            .toSet()
        return (1..maxOf(3, used.maxOrNull() ?: 0)).map { index ->
            if (index !in used) return@map SaveSlot(index, null, null, null, null)
            val lines = runCatching { File(folder, "reloaded$index.nfo").readLines() }
                .getOrDefault(emptyList())
                .filter { it.isNotBlank() }
            fun field(at: Int) = lines.getOrNull(at)?.trim()?.takeIf { it.isNotEmpty() }?.let(::decodeGameText)
            fun intField(at: Int) = lines.getOrNull(at)?.trim()?.toIntOrNull()
            SaveSlot(index, field(0), field(1), field(2), field(3), intField(4), intField(5))
        }
    }

    fun slotArt(slot: SaveSlot): SlotArt = slotArt(slot.spriteId, slot.pkmnId)

    fun slotArt(spriteId: Int?, pkmnId: Int?): SlotArt {
        fun art(name: String): String? {
            val file = File(gameDir, "data/cache/ui/$name")
            return if (file.isFile && file.canRead()) file.absolutePath else null
        }
        return SlotArt(
            portraitPath = spriteId?.let { art("prota_$it.png") },
            pkmnPath = pkmnId?.let { art("pkmn_$it.png") },
        )
    }

    fun deleteSlot(index: Int): Result<Unit> = runCatching {
        val folder = File(gameDir, "data/partidas")
        val files = folder.listFiles().orEmpty()
            .filter { it.name.startsWith("reloaded$index.") || it.name.startsWith("reloaded${index}_") }
        if (files.isEmpty()) error(tr("Esa partida ya no está.", "That save no longer exists.", "Esse jogo salvo não existe mais."))
        files.forEach { it.delete() }
    }

    /**
     * Exporta una ranura en el formato de la versión oficial: `ogmk-partidas.txt` con los hashes y
     * los archivos bajo `data/partidas/`. Es el mismo zip que hace la app oficial, así que sirve en las dos.
     */
    fun exportSlot(index: Int): Result<File> = runCatching {
        val out = File(root, "reloaded-partidas.zip")
        if (writeOfficialSavesZip(out, listOf(index)) == 0) error(tr("Esa partida está vacía.", "That save is empty.", "Esse jogo salvo está vazio."))
        out
    }

    fun importSlot(zip: File, index: Int): Result<Int> = runCatching {
        val folder = File(gameDir, "data/partidas")
        if (!folder.isDirectory) error(tr("Primero instala el juego.", "Install the game first.", "Instale o jogo primeiro."))
        val numbered = Regex("^reloaded\\d+(\\.|_)(.*)$", RegexOption.IGNORE_CASE)
        var written = 0
        java.util.zip.ZipInputStream(zip.inputStream().buffered()).use { input ->
            var entry = input.nextEntry
            while (entry != null) {
                val name = entry.name.substringAfterLast('/')
                val match = numbered.find(name)
                // Vale el zip de Reloaded OpenGMK («partidas/…») y el de la oficial («data/partidas/…»).
                if (!entry.isDirectory && entry.name.removePrefix("data/").startsWith("partidas/") && match != null) {
                    val target = File(folder, "reloaded$index${match.groupValues[1]}${match.groupValues[2]}")
                    target.outputStream().use { input.copyTo(it) }
                    written++
                }
                input.closeEntry()
                entry = input.nextEntry
            }
        }
        if (written == 0) error(tr("Ese zip no trae ninguna partida.", "That zip contains no saves.", "Esse zip não contém nenhum jogo salvo."))
        written
    }

    /** Todas las partidas, en el formato de la versión oficial (ver [exportSlot]). */
    fun exportSaves(): Result<File> = runCatching {
        val out = File(root, "reloaded-partidas.zip")
        if (writeOfficialSavesZip(out, null) == 0) error(tr("No hay partidas que exportar.", "There are no saves to export.", "Não há jogos salvos para exportar."))
        out
    }

    /**
     * Escribe el zip de partidas con el formato de la oficial: primero el manifiesto
     * `ogmk-partidas.txt` (cada archivo con su tamaño, su SHA-256 y su función, y al final el SHA-256
     * de todo lo anterior) y después los archivos en `data/partidas/`. Solo van los archivos que la
     * oficial conoce; cualquier otra cosa la rechazaría por estar fuera de la carpeta de partidas.
     * Devuelve cuántas ranuras se escribieron.
     */
    private fun writeOfficialSavesZip(out: File, only: List<Int>?): Int {
        val folder = File(gameDir, "data/partidas")
        val nameRe = Regex("^reloaded(\\d+)(_bk)?\\.(savc|nfo|data)$", RegexOption.IGNORE_CASE)
        val bySlot = sortedMapOf<Int, MutableList<Pair<File, String>>>()
        for (file in folder.listFiles().orEmpty().filter { it.isFile }.sortedBy { it.name }) {
            val m = nameRe.matchEntire(file.name) ?: continue
            val slot = m.groupValues[1].toInt()
            if (only != null && slot !in only) continue
            val kind = when {
                m.groupValues[2].isNotEmpty() -> "game-backup"
                m.groupValues[3].equals("savc", true) -> "load"
                m.groupValues[3].equals("nfo", true) -> "presentation"
                else -> "auxiliary"
            }
            bySlot.getOrPut(slot) { mutableListOf() }.add(file to kind)
        }
        // Sin la partida en sí (.savc) la ranura no sirve de nada.
        val slots = bySlot.filter { (_, list) -> list.any { (f, k) -> k == "load" && f.name.endsWith(".savc", true) } }
        if (slots.isEmpty()) return 0
        fun sha(bytes: ByteArray) = java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02X".format(it) }
        val android = System.getProperty("java.vendor").orEmpty().contains("Android", true)
        val manifest = StringBuilder()
        manifest.append("OGMK_SAVES_ZIP 1\n")
        manifest.append("product reloaded\n")
        manifest.append("origin ").append(if (android) "android" else "windows").append('\n')
        manifest.append("version 1.9.3 R4 (datos R5)\n")
        val contents = mutableListOf<Pair<String, ByteArray>>()
        for ((slot, list) in slots) {
            manifest.append("slot ").append(slot).append('\n')
            // Primero los de la partida y después las copias, como en el zip de la oficial.
            for ((file, kind) in list.sortedBy { (f, k) -> (if (k == "game-backup") 3 else 0) + listOf("savc", "nfo", "data").indexOf(f.extension.lowercase()) }) {
                val bytes = file.readBytes()
                manifest.append("component ").append(file.name).append(' ').append(bytes.size).append(' ')
                    .append(sha(bytes)).append(' ').append(kind).append('\n')
                contents.add("data/partidas/" + file.name to bytes)
            }
        }
        val manifestText = manifest.toString()
        val end = sha(manifestText.toByteArray(Charsets.UTF_8))
        val fixedTime = 315532800000L // 1980-01-01, como la oficial: el zip sale igual si las partidas no cambian
        java.util.zip.ZipOutputStream(out.outputStream().buffered()).use { zip ->
            fun put(name: String, bytes: ByteArray) {
                zip.putNextEntry(java.util.zip.ZipEntry(name).also { it.time = fixedTime })
                zip.write(bytes)
                zip.closeEntry()
            }
            put("ogmk-partidas.txt", (manifestText + "end " + end + "\n").toByteArray(Charsets.UTF_8))
            contents.forEach { (name, bytes) -> put(name, bytes) }
        }
        return slots.size
    }

    fun importSaves(zip: File): Result<Int> = runCatching {
        val data = File(gameDir, "data")
        if (!data.isDirectory) error(tr("Primero instala el juego.", "Install the game first.", "Instale o jogo primeiro."))
        var files = 0
        var saves = 0
        java.util.zip.ZipInputStream(zip.inputStream().buffered()).use { input ->
            var entry = input.nextEntry
            while (entry != null) {
                // El zip de la oficial trae las rutas con «data/» delante; el nuestro antiguo, sin él.
                val name = entry.name.removePrefix("data/")
                val target = File(data, name)
                val wanted = saveFolders.any { name.startsWith("$it/") }
                val safe = target.canonicalPath.startsWith(data.canonicalPath + File.separator)
                if (!entry.isDirectory && wanted && safe) {
                    target.parentFile?.mkdirs()
                    target.outputStream().use { input.copyTo(it) }
                    files++
                    if (name.startsWith("partidas/") && name.endsWith(".savc", true) && !name.contains("_bk", true)) saves++
                }
                input.closeEntry()
                entry = input.nextEntry
            }
        }
        if (files == 0) error(tr("Ese zip no trae partidas del juego.", "That zip contains no game saves.", "Esse zip não contém jogos salvos do jogo."))
        saves
    }

    suspend fun deleteGame(): Unit = withContext(Dispatchers.IO) {
        gameDir.deleteRecursively()
        metaFile.delete()
    }

    /** Escribe una línea con marca de tiempo en `app.log`, para diagnóstico en todas las plataformas. */
    fun log(message: String) {
        ImportLog(logFile).line(message)
    }

    /** Hace que el log de importación también salga por otro canal (logcat en Android). */
    fun mirrorLogTo(sink: ((String) -> Unit)?) {
        ImportLog.mirror = sink
    }

    suspend fun importZip(
        zip: File,
        onProgress: (Int) -> Unit = {},
        onLog: (String) -> Unit = {},
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val fileLog = ImportLog(logFile)
        fun say(message: String) {
            fileLog.line(message)
            runCatching { onLog(message) }
        }

        try {
            importZipInto(zip, ::say, onProgress)
            Result.success(Unit)
        } catch (error: kotlinx.coroutines.CancellationException) {
            fileLog.line("Importación cancelada.")
            throw error
        } catch (error: Throwable) {
            say("IMPORTACIÓN FALLIDA: ${error.javaClass.simpleName}: ${error.message}")
            fileLog.stackTrace(error)
            Result.failure(error)
        }
    }

    private fun importZipInto(zip: File, say: (String) -> Unit, onProgress: (Int) -> Unit) {
        // Un callback de la interfaz que falle no debe tumbar una importación ya correcta.
        fun progress(value: Int) {
            runCatching { onProgress(value.coerceIn(0, 100)) }
        }
        val staging = File(root, "game.staging")
        val previous = File(root, "game.old")
        root.mkdirs()
        staging.deleteRecursively()

        // Si un intento anterior murió después de apartar el juego, queda en game.old.
        if (previous.isDirectory && !looksInstalled(gameDir)) {
            say("Recuperando el juego anterior desde ${previous.name}.")
            gameDir.deleteRecursively()
            if (!moveDirectory(previous, gameDir, say)) {
                error(tr("Había un juego anterior en ${previous.absolutePath} pero no pude restaurarlo.", "There was a previous game at ${previous.absolutePath} but I couldn't restore it.", "Havia um jogo anterior em ${previous.absolutePath}, mas não consegui restaurá-lo."))
            }
        }
        val hadGame = gameDir.isDirectory
        previous.deleteRecursively()

        val saved = File(root, "game.saves")
        if (saved.isDirectory && hadGame) {
            // Restos de una importación anterior que no llegó a restaurar las partidas.
            var merged = 0
            for (folder in saveFolders) {
                val from = File(saved, folder)
                if (!from.isDirectory) continue
                runCatching { from.copyRecursively(File(gameDir, "data/$folder"), overwrite = false) }
                    .onSuccess { merged++ }
                    .onFailure { say("Aviso: no pude recuperar las partidas de $folder: ${it.message}") }
            }
            if (merged > 0) say("Partidas de una importación interrumpida recuperadas.")
            saved.deleteRecursively()
        } else if (saved.isDirectory) {
            say("Encontré partidas de una instalación anterior; se restaurarán al terminar.")
        }
        var movedAside = false
        var installed = false
        var keepSavesBackup = false

        say(
            "Importando ${zip.name} (${formatBytes(zip.length())}) en ${root.absolutePath}; " +
                "libre ${if (freeBytes() > 0) formatBytes(freeBytes()) else "desconocido"}, Android=${isAndroid()}",
        )

        try {
            val plan = planZip(zip, say)
            say(
                "Plan: ${plan.files.count { !it.directory }} archivos, " +
                    "${plan.files.count { it.directory }} carpetas, root=«${plan.root.ifEmpty { "(raíz)" }}», " +
                    "esperado ${formatBytes(plan.totalBytes)}" +
                    (if (plan.unknownSizes > 0) " (${plan.unknownSizes} entradas sin tamaño declarado)" else ""),
            )
            if (plan.skipped.isNotEmpty()) {
                say("Omitidas ${plan.skipped.size} entradas: ${plan.skipped.take(8).joinToString(", ")}")
            }
            if (plan.duplicates.isNotEmpty()) {
                say(
                    "Duplicadas ${plan.duplicates.size} entradas; gana la última: " +
                        plan.duplicates.take(8).joinToString(", "),
                )
            }
            if (plan.longNames.isNotEmpty()) {
                say("Nombres largos (posible truncado): ${plan.longNames.take(5).joinToString(", ")}")
            }

            val saveBytes = if (hadGame) {
                saveFolders.sumOf { folder ->
                    val from = File(gameDir, "data/$folder")
                    if (from.isDirectory) from.walkTopDown().filter { it.isFile }.sumOf { it.length() } else 0L
                }
            } else {
                0L
            }
            val required = plan.totalBytes + saveBytes + max(32L * 1024 * 1024, plan.totalBytes / 50)
            val free = freeBytes()
            say(
                "Espacio: necesito ~${formatBytes(required)} (juego ${formatBytes(plan.totalBytes)} + " +
                    "partidas ${formatBytes(saveBytes)} + margen), libre ${if (free > 0) formatBytes(free) else "desconocido"}.",
            )
            if (free > 0 && free < required) {
                error(
                    tr(
                        "No hay espacio suficiente: el juego necesita ~${formatBytes(required)} y solo quedan " +
                        "${formatBytes(free)} libres. Libera al menos ${formatBytes(required - free)} y reinténtalo.",
                        "Not enough space: the game needs ~${formatBytes(required)} and only " +
                        "${formatBytes(free)} free. Free up at least ${formatBytes(required - free)} and try again.",
                        "Não há espaço suficiente: o jogo precisa de ~${formatBytes(required)} e restam apenas " +
                        "${formatBytes(free)} livres. Libere pelo menos ${formatBytes(required - free)} e tente novamente.",
                    ),
                )
            }

            if (hadGame) {
                for (folder in saveFolders) {
                    val from = File(gameDir, "data/$folder")
                    if (!from.isDirectory) continue
                    try {
                        from.copyRecursively(File(saved, folder), overwrite = true)
                    } catch (error: Throwable) {
                        throw IOException(
                            tr("No pude conservar tus partidas ($folder): ", "I couldn't preserve your saves ($folder): ", "Não consegui preservar seus jogos salvos ($folder): ") +
                                "${error.javaClass.simpleName}: ${error.message}",
                            error,
                        )
                    }
                }
                if (saved.isDirectory) {
                    val bytes = saved.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                    say("Partidas guardadas aparte: ${formatBytes(bytes)} (se restauran al final).")
                }
            }

            if (!staging.mkdirs() && !staging.isDirectory) {
                error(tr("No pude crear la carpeta temporal ${staging.absolutePath}.", "I couldn't create the temporary folder ${staging.absolutePath}.", "Não consegui criar a pasta temporária ${staging.absolutePath}."))
            }
            var written = 0L
            var filesWritten = 0
            val expectedFiles = plan.files.count { !it.directory }
            val allSizesKnown = plan.unknownSizes == 0
            val stagingBasePath = staging.canonicalPath + File.separator
            openZip(zip, plan.charset, say).use { archive ->
                for (item in plan.files) {
                    val target = File(staging, item.relative)
                    if (!target.canonicalPath.startsWith(stagingBasePath)) {
                        error(tr("El zip trae una ruta fuera de la carpeta de instalación: ${item.relative}", "The zip contains a path outside the installation folder: ${item.relative}", "O zip contém um caminho fora da pasta de instalação: ${item.relative}"))
                    }
                    if (item.directory) {
                        if (!target.isDirectory && !target.mkdirs() && !target.isDirectory) {
                            say("Aviso: no pude crear la carpeta ${item.relative}")
                        }
                        continue
                    }
                    target.parentFile?.mkdirs()
                    val crc = CRC32()
                    var count = 0L
                    try {
                        archive.getInputStream(item.entry).use { raw ->
                            BufferedInputStream(raw).use { input ->
                                BufferedOutputStream(target.outputStream()).use { output ->
                                    val buffer = ByteArray(64 * 1024)
                                    while (true) {
                                        val read = input.read(buffer)
                                        if (read < 0) break
                                        output.write(buffer, 0, read)
                                        crc.update(buffer, 0, read)
                                        count += read
                                        // Corta un zip que miente sobre el tamaño antes de llenar el disco.
                                        if (item.declaredStrict && count > item.expectedSize) {
                                            throw IOException(
                                                tr("«${item.relative}» produce más datos de los ${item.expectedSize} bytes declarados.", "«${item.relative}» produces more data than the ${item.expectedSize} bytes declared.", "«${item.relative}» produz mais dados do que os ${item.expectedSize} bytes declarados."),
                                            )
                                        }
                                        if (!allSizesKnown && written + count > plan.totalBytes * 2 + 64L * 1024 * 1024) {
                                            throw IOException(
                                                tr("El zip descomprime mucho más de lo esperado; se cancela por seguridad.", "The zip decompresses to much more than expected; cancelled for safety.", "O zip descompacta muito mais do que o esperado; cancelado por segurança."),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } catch (error: Throwable) {
                        target.delete()
                        val detail = error.message.orEmpty()
                        val friendly = when {
                            detail.contains("encrypted", true) ->
                                tr("la entrada está cifrada; el zip necesita contraseña.", "the entry is encrypted; the zip needs a password.", "a entrada está criptografada; o zip precisa de senha.")
                            detail.contains("No space", true) || detail.contains("ENOSPC", true) ->
                                tr("no queda espacio en el almacenamiento interno.", "there is no space left in internal storage.", "não há mais espaço no armazenamento interno.")
                            else -> "${error.javaClass.simpleName}${if (detail.isEmpty()) "" else ": $detail"}"
                        }
                        throw IOException(tr("Zip dañado en «${item.relative}»: $friendly", "Corrupted zip at «${item.relative}»: $friendly", "Zip corrompido em «${item.relative}»: $friendly"), error)
                    }
                    if (item.declaredStrict && count != item.expectedSize) {
                        target.delete()
                        throw IOException(
                            tr("«${item.relative}» se extrajo incompleto: $count de ${item.expectedSize} bytes.", "«${item.relative}» was extracted incompletely: $count of ${item.expectedSize} bytes.", "«${item.relative}» foi extraído de forma incompleta: $count de ${item.expectedSize} bytes."),
                        )
                    }
                    if (!item.declaredStrict && item.entry.size == 0L && count > 0) {
                        say("Aviso: «${item.relative}» declaraba 0 bytes pero ocupa ${formatBytes(count)}; se acepta.")
                    }
                    if (item.declaredStrict && item.entry.crc >= 0 && crc.value != item.entry.crc) {
                        target.delete()
                        throw IOException(
                            tr("«${item.relative}» está corrupto (CRC ${crc.value} != ${item.entry.crc}).", "«${item.relative}» is corrupt (CRC ${crc.value} != ${item.entry.crc}).", "«${item.relative}» está corrompido (CRC ${crc.value} != ${item.entry.crc})."),
                        )
                    }
                    written += count
                    filesWritten++
                    val percent = if (allSizesKnown && plan.totalBytes > 0) {
                        ((written * 100) / plan.totalBytes).toInt()
                    } else {
                        (filesWritten * 100) / max(1, expectedFiles)
                    }
                    progress(percent.coerceAtMost(99))
                }
            }

            say(
                "Extraídos $filesWritten archivos (${formatBytes(written)}); " + "plan ${formatBytes(plan.totalBytes)}.",
            )
            if (allSizesKnown && plan.totalBytes > 0 && written != plan.totalBytes) {
                throw IOException(
                    tr(
                        "La extracción no cuadra con el plan: se escribieron ${formatBytes(written)} " +
                        "de ${formatBytes(plan.totalBytes)} previstos. El zip está incompleto o dañado.",
                        "The extraction doesn't match the plan: ${formatBytes(written)} were written " +
                        "of ${formatBytes(plan.totalBytes)} expected. The zip is incomplete or corrupted.",
                        "A extração não confere com o plano: foram gravados ${formatBytes(written)} " +
                        "de ${formatBytes(plan.totalBytes)} previstos. O zip está incompleto ou corrompido.",
                    ),
                )
            }
            if (filesWritten != expectedFiles) {
                error(
                    tr(
                        "La extracción quedó incompleta: $filesWritten archivos de " +
                        "$expectedFiles previstos.",
                        "The extraction is incomplete: $filesWritten files out of " +
                        "$expectedFiles expected.",
                        "A extração ficou incompleta: $filesWritten arquivos de " +
                        "$expectedFiles previstos.",
                    ),
                )
            }

            normalizeStaging(staging, say)

            // Desde la 1.9.3 el lanzador oficial de Windows lleva el ejecutable de GameMaker
            // cifrado dentro (OGMK-A3). Si es el caso, se desempaqueta aqui para que el resto
            // del importador lo trate como un juego normal.
            CarrierReader.unpackInto(staging, say)

            val exe = findExe(staging)
                ?: throw IOException(
                    tr("El zip no trae el .exe en la carpeta del juego. ", "The zip doesn't contain the .exe in the game folder. ", "O zip não traz o .exe na pasta do jogo. ") +
                        tr("Contenido: ${staging.list()?.take(10)?.joinToString(", ").orEmpty()} ", "Contents: ${staging.list()?.take(10)?.joinToString(", ").orEmpty()} ", "Conteúdo: ${staging.list()?.take(10)?.joinToString(", ").orEmpty()} ") +
                        tr("Recuerda que el paquete «Data» de Android no incluye el juego: usa el zip de PC.", "Remember that the Android \"Data\" package doesn't include the game: use the PC zip.", "Lembre-se de que o pacote «Data» do Android não inclui o jogo: use o zip de PC."),
                )
            val data = File(staging, "data")
            if (!data.isDirectory) error(tr("El zip no trae la carpeta data/ junto al ejecutable (${exe.name}).", "The zip doesn't contain the data/ folder next to the executable (${exe.name}).", "O zip não traz a pasta data/ junto ao executável (${exe.name})."))
            val dataEntries = data.listFiles()?.size ?: 0
            if (dataEntries < 5) {
                say("Aviso: data/ solo tiene $dataEntries entradas; puede que el zip esté incompleto.")
            }
            val extracted = countFiles(staging)
            if (extracted != filesWritten) {
                error(tr("Tras ordenar la carpeta hay $extracted archivos, pero se escribieron $filesWritten.", "After organizing the folder there are $extracted files, but $filesWritten were written.", "Após organizar a pasta há $extracted arquivos, mas foram gravados $filesWritten."))
            }
            if (exe.length() == 0L) {
                say("Aviso: el ejecutable «${exe.name}» está vacío (0 bytes); puede que el zip esté dañado.")
            }
            val dataFiles = data.walkTopDown().count { it.isFile }
            if (dataFiles == 0) error(tr("La carpeta data/ del zip está vacía; no parece el juego completo.", "The zip's data/ folder is empty; it doesn't look like the complete game.", "A pasta data/ do zip está vazia; não parece ser o jogo completo."))
            say(
                "Verificado: ${exe.name} (${formatBytes(exe.length())}) + data/ con $dataEntries entradas " + "y $dataFiles archivos, $extracted archivos en total.",
            )

            staging.listFiles().orEmpty()
                .filter { it.isFile && it.extension.equals("exe", true) && it.name.contains("online", true) }
                .forEach { if (it.delete()) say("Quitado lanzador online: ${it.name}") }

            if (hadGame) {
                if (!moveDirectory(gameDir, previous, say)) {
                    error(
                        tr(
                            "No pude apartar el juego anterior (${gameDir.absolutePath}). " +
                            "Si el juego está abierto, ciérralo y vuelve a intentarlo.",
                            "Couldn't move the previous game aside (${gameDir.absolutePath}). " +
                            "If the game is open, close it and try again.",
                            "Não consegui separar o jogo anterior (${gameDir.absolutePath}). " +
                            "Se o jogo estiver aberto, feche-o e tente novamente.",
                        ),
                    )
                }
                movedAside = true
            }
            if (!moveDirectory(staging, gameDir, say)) {
                error(tr("No pude mover el juego extraído a ${gameDir.absolutePath}.", "Couldn't move the extracted game to ${gameDir.absolutePath}.", "Não consegui mover o jogo extraído para ${gameDir.absolutePath}."))
            }
            installed = true

            previous.deleteRecursively()
            if (previous.exists()) {
                say("Aviso: no pude borrar ${previous.absolutePath}; se limpiará en la próxima importación.")
            }

            if (saved.isDirectory) {
                for (folder in saveFolders) {
                    val from = File(saved, folder)
                    if (!from.isDirectory) continue
                    // Las partidas del jugador mandan sobre las que traiga el zip.
                    runCatching { from.copyRecursively(File(gameDir, "data/$folder"), overwrite = true) }
                        .onFailure {
                            keepSavesBackup = true
                            say(
                                "ERROR: no pude restaurar las partidas de $folder " +
                                    tr("(quedan en ${saved.absolutePath}): ", "(they remain in ${saved.absolutePath}): ", "(continuam em ${saved.absolutePath}): ") +
                                    "${it.javaClass.simpleName}: ${it.message}",
                            )
                        }
                }
                say("Partidas conservadas.")
            }

            runCatching {
                metaFile.writeText(
                    listOf(
                        "installedAt=${System.currentTimeMillis()}",
                        "sizeBytes=$written",
                    ).joinToString("\n"),
                )
            }.onFailure { say("Aviso: no pude escribir game.json: ${it.javaClass.simpleName}: ${it.message}") }

            if (!keepSavesBackup) saved.deleteRecursively()
            progress(100)
            say("Juego instalado en ${gameDir.absolutePath} (${formatBytes(written)}).")
        } catch (error: Throwable) {
            staging.deleteRecursively()
            if (!installed) {
                if (movedAside) {
                    if (gameDir.exists() && !gameDir.deleteRecursively()) {
                        say("Aviso: no pude limpiar la instalación a medias en ${gameDir.absolutePath}.")
                    }
                    if (moveDirectory(previous, gameDir, say)) {
                        say("Juego anterior restaurado en ${gameDir.absolutePath}.")
                        saved.deleteRecursively()
                    } else {
                        keepSavesBackup = true
                        say(
                            "ERROR: no pude restaurar el juego anterior; sigue en ${previous.absolutePath} " + "y tus partidas en ${saved.absolutePath}.",
                        )
                    }
                } else if (gameDir.isDirectory) {
                    // El juego anterior nunca se tocó: las partidas siguen dentro de él.
                    say("El juego anterior (${gameDir.absolutePath}) sigue intacto; no hay nada que restaurar.")
                    saved.deleteRecursively()
                } else if (saved.isDirectory) {
                    keepSavesBackup = true
                }
            }
            if (!keepSavesBackup) saved.deleteRecursively()
            throw error
        } finally {
            // Pase lo que pase, no puede quedar basura de la extracción ni un juego a medias.
            runCatching {
                if (staging.exists()) {
                    say("Limpiando la carpeta temporal ${staging.absolutePath}.")
                    staging.deleteRecursively()
                }
                if (movedAside && !installed) {
                    if (!previous.isDirectory) {
                        say("El juego anterior ya está restaurado en ${gameDir.absolutePath}.")
                    } else if (looksInstalled(gameDir)) {
                        say("El juego anterior sigue intacto; descarto ${previous.absolutePath}.")
                        previous.deleteRecursively()
                    } else {
                        say("Restauración de emergencia desde ${previous.absolutePath}.")
                        if (gameDir.exists()) gameDir.deleteRecursively()
                        if (moveDirectory(previous, gameDir, say)) {
                            say("Juego anterior restaurado en ${gameDir.absolutePath}.")
                        } else {
                            say("ERROR: no pude restaurar el juego anterior; sigue en ${previous.absolutePath}.")
                        }
                    }
                }
            }.onFailure {
                say("ERROR al limpiar/restaurar: ${it.javaClass.simpleName}: ${it.message}")
            }
        }
    }

    /**
     * Some Reloaded ZIPs were made with a legacy code page and have no UTF-8 flag on their
     * entries. Java 17+ rejects those central directories, while CP437 reads them correctly.
     */
    private fun openZip(file: File, charset: Charset?, say: (String) -> Unit): ZipFile {
        if (charset != null) return ZipFile(file, charset)
        return try {
            ZipFile(file)
        } catch (error: Exception) {
            if (error !is ZipException && error !is IllegalArgumentException) throw error
            if (looksEncrypted(file)) {
                throw IOException(tr("El zip está cifrado con contraseña; descomprímelo y vuelve a comprimirlo sin clave.", "The zip is password-protected; extract it and re-zip it without a password.", "O zip está protegido por senha; descompacte-o e compacte-o novamente sem senha."), error)
            }
            say("Cabecera no UTF-8 (${error.message}); reintento con Cp437.")
            try {
                ZipFile(file, Charset.forName("Cp437"))
            } catch (second: Exception) {
                if (second !is ZipException && second !is IllegalArgumentException) throw second
                if (looksEncrypted(file)) {
                    throw IOException(tr("El zip está cifrado con contraseña; descomprímelo y vuelve a comprimirlo sin clave.", "The zip is password-protected; extract it and re-zip it without a password.", "O zip está protegido por senha; descompacte-o e compacte-o novamente sem senha."), second)
                }
                throw IOException(tr("No pude leer el zip: ${second.javaClass.simpleName}: ${second.message}", "Couldn't read the zip: ${second.javaClass.simpleName}: ${second.message}", "Não consegui ler o zip: ${second.javaClass.simpleName}: ${second.message}"), second)
            }
        }
    }

    private data class ZipItem(
        val entry: ZipEntry,
        val relative: String,
        val directory: Boolean,
        /** Tamaño que declara el directorio central, o -1 si no es fiable. */
        val expectedSize: Long,
        /** Estimación para calcular el espacio libre cuando el tamaño no es fiable. */
        val estimateSize: Long,
    ) {
        /** El tamaño y el CRC del directorio central son fiables y se pueden exigir. */
        val declaredStrict: Boolean get() = !directory && expectedSize > 0
        val sizeKnown: Boolean get() = !directory && expectedSize >= 0
    }

    private data class ZipPlan(
        val files: List<ZipItem>,
        val totalBytes: Long,
        val root: String,
        val skipped: List<String>,
        val duplicates: List<String>,
        val unknownSizes: Int,
        val longNames: List<String>,
        val charset: Charset?,
    )

    private fun planZip(zip: File, say: (String) -> Unit): ZipPlan {
        if (!zip.isFile) error(tr("No encuentro el zip (${zip.absolutePath}).", "Can't find the zip (${zip.absolutePath}).", "Não encontro o zip (${zip.absolutePath})."))
        if (zip.length() == 0L) error(tr("El archivo del juego está vacío.", "The game file is empty.", "O arquivo do jogo está vazio."))
        val (entries, charset) = readEntries(zip) { say(it) }
        if (entries.isEmpty()) error(tr("El zip está vacío.", "The zip is empty.", "O zip está vazio."))

        val skipped = mutableListOf<String>()
        val duplicates = mutableListOf<String>()
        // LinkedHashMap: al duplicar un nombre gana la última entrada y se conserva el orden.
        val byName = LinkedHashMap<String, ZipItem>()
        var backslashes = 0
        var zeroSized = 0
        // Con ISO-8859-1 cada carácter de entry.name es un byte del nombre original: se decodifica
        // aquí, entrada por entrada, en vez de dejar que cada versión de Android lo interprete.
        //
        // Las entradas con la marca UTF-8 ya vienen decodificadas, también al abrir el zip como
        // ISO-8859-1. Para distinguirlas de los bytes en bruto se lee el directorio una segunda vez
        // con otra página de códigos: un nombre idéntico en las dos lecturas es ASCII o UTF-8 marcado
        // (se deja tal cual) y uno distinto son bytes sin interpretar (se decodifican a mano).
        val reference = if (charset == Charsets.ISO_8859_1) {
            runCatching { readZipEntries(zip, legacyNameCharset) }.getOrNull()?.takeIf { it.size == entries.size }
        } else {
            null
        }
        var legacyNames = 0
        for ((index, entry) in entries.withIndex()) {
            val raw = when {
                reference == null -> entry.name
                reference[index].name == entry.name -> entry.name
                else -> decodeEntryName(entry.name) { legacyNames++ }
            }
            val normalized = normalizeEntryName(raw)
            if (normalized == null) {
                skipped += raw.take(120)
                continue
            }
            if (raw.contains('\\')) backslashes++
            val directory = entry.isDirectory || raw.endsWith("/") || raw.endsWith("\\")
            if (isNoiseEntry(normalized)) {
                skipped += normalized
                continue
            }
            val entrySize = entry.size
            val compressed = entry.compressedSize
            // size == 0 con datos comprimidos significa que el empaquetador no lo declaró.
            val expected = when {
                entrySize > 0 -> entrySize
                entrySize == 0L && compressed <= 0 -> 0L
                else -> -1L
            }
            if (!directory && expected < 0) zeroSized++
            val estimate = if (expected >= 0) expected else max(compressed.coerceAtLeast(0) * 4, 16L)
            val item = ZipItem(entry, normalized, directory, expected, estimate)
            // Clave sin distinguir mayúsculas: el juego viene de Windows y su sistema de archivos
            // tampoco las distingue. Así un zip con "Data/A.txt" y "data/a.txt" no crea dos carpetas.
            if (byName.put(normalized.lowercase(Locale.ROOT), item) != null) duplicates += normalized
        }
        if (legacyNames > 0) {
            say("$legacyNames nombres sin marca UTF-8; se leen como ${legacyNameCharset.name()}.")
        }
        if (backslashes > 0) say("Normalizadas $backslashes rutas con barra invertida.")
        if (zeroSized > 0) say("$zeroSized entradas no declaran tamaño; se aceptarán al leerlas.")
        if (byName.isEmpty()) error(tr("El zip no tiene archivos que instalar.", "The zip has no files to install.", "O zip não tem arquivos para instalar."))

        val files = byName.values.toList()
        val root = detectRoot(files, say)
        val rootPrefix = if (root.isEmpty()) "" else "$root/"
        // Las entradas duplicadas tras recortar la raíz se resuelven igual: gana la última.
        val scopedByName = LinkedHashMap<String, ZipItem>()
        for (item in files) {
            if (!item.relative.startsWith(rootPrefix, ignoreCase = true) || item.relative.length <= rootPrefix.length) {
                skipped += item.relative
                continue
            }
            val relative = item.relative.substring(rootPrefix.length)
            if (relative.isEmpty()) continue
            if (scopedByName.put(relative.lowercase(Locale.ROOT), item.copy(relative = relative)) != null) {
                duplicates += relative
            }
        }
        val scoped = scopedByName.values.toList()
        if (scoped.isEmpty()) error(tr("El zip no tiene archivos dentro de la carpeta del juego.", "The zip has no files inside the game folder.", "O zip não tem arquivos dentro da pasta do jogo."))

        val filePaths = scoped.filter { !it.directory }.map { it.relative.lowercase(Locale.ROOT) }.toSet()
        for (path in scoped.filter { !it.directory }.map { it.relative }) {
            var parent = path.substringBeforeLast('/', "")
            while (parent.isNotEmpty()) {
                if (parent.lowercase(Locale.ROOT) in filePaths) {
                    error(tr("El zip mezcla un archivo y una carpeta con el mismo nombre: «$parent».", "The zip mixes a file and a folder with the same name: «$parent».", "O zip mistura um arquivo e uma pasta com o mesmo nome: «$parent»."))
                }
                parent = parent.substringBeforeLast('/', "")
            }
        }

        var total = 0L
        var unknown = 0
        val longNames = mutableListOf<String>()
        for (item in scoped) {
            if (item.directory) continue
            total += item.estimateSize
            if (!item.sizeKnown) unknown++
            if (item.relative.length > 180) longNames += item.relative.take(200)
        }
        return ZipPlan(
            files = scoped,
            totalBytes = total,
            root = root,
            skipped = skipped.distinct(),
            duplicates = duplicates.distinct(),
            unknownSizes = unknown,
            longNames = longNames,
            charset = charset,
        )
    }

    /**
     * Lee el directorio central. Lo normal es abrirlo como ISO-8859-1, que conserva cada byte del
     * nombre sin perder nada, y decodificar los nombres a mano (ver [decodeEntryName]). Abrirlo como
     * UTF-8 depende de la versión de Android: unas lanzan MALFORMED[1] y otras sustituyen los bytes
     * inválidos por U+FFFD, y entonces la entrada ya no se puede volver a localizar al extraerla.
     * Si eso fallara, se prueban las páginas de códigos de los ZIP antiguos. Devuelve también el
     * charset que funcionó, para extraer con él.
     */
    private fun readEntries(zip: File, say: (String) -> Unit): Pair<List<ZipEntry>, Charset?> {
        var firstError: Throwable? = null
        // Cp437 es el nombre de Java; Android solo expone algunas páginas de código (IBM437) y,
        // si no hay ninguna, ISO-8859-1 al menos conserva los bytes altos sin romper la lectura.
        for (charsetName in listOf("ISO-8859-1", null, "Cp850", "IBM850", "Cp437", "IBM437", "windows-1252")) {
            val charset = charsetName?.let { name ->
                try {
                    Charset.forName(name)
                } catch (error: Throwable) {
                    say("Charset $name no disponible en este dispositivo; probando el siguiente.")
                    null
                }
            } ?: if (charsetName == null) null else continue
            try {
                val entries = readZipEntries(zip, charset)
                if (charset != null && charset != Charsets.ISO_8859_1) {
                    say("No pude leer los nombres en bruto (${firstError?.message}); se leen como $charset.")
                }
                return entries to charset
            } catch (error: ZipException) {
                if (firstError == null) firstError = error
            } catch (error: IllegalArgumentException) {
                // Android lanza esto (MALFORMED[1]) en vez de ZipException cuando un nombre del zip
                // no es UTF-8 válido: es el caso de los zips hechos con una página de códigos
                // antigua. Se trata igual: probar la siguiente codificación.
                if (firstError == null) firstError = error
            }
        }
        if (looksEncrypted(zip)) {
            error(tr("El zip está cifrado con contraseña; descomprímelo y vuelve a comprimirlo sin clave.", "The zip is password-protected; extract it and compress it again without a password.", "O zip está protegido por senha; descompacte-o e compacte-o novamente sem senha."))
        }
        error(
            tr(
                "No pude leer el zip: ${firstError?.javaClass?.simpleName}: ${firstError?.message}. " +
                "Puede estar dañado o incompleto; vuelve a descargarlo.",
                "Couldn't read the zip: ${firstError?.javaClass?.simpleName}: ${firstError?.message}. " +
                "It may be corrupted or incomplete; download it again.",
                "Não consegui ler o zip: ${firstError?.javaClass?.simpleName}: ${firstError?.message}. " +
                "Pode estar corrompido ou incompleto; baixe-o novamente.",
            ),
        )
    }

    /** Página de códigos de los zips antiguos sin marca UTF-8 (Windows en español usa CP850). */
    private val legacyNameCharset: Charset by lazy {
        listOf("Cp850", "IBM850", "Cp437", "IBM437").firstNotNullOfOrNull { name ->
            runCatching { Charset.forName(name) }.getOrNull()
        } ?: Charsets.ISO_8859_1
    }

    /**
     * Recupera el nombre original de una entrada leída como ISO-8859-1: si sus bytes son UTF-8
     * válido se decodifica como UTF-8 y, si no, con la página de códigos antigua.
     */
    private fun decodeEntryName(latin1: String, onLegacy: () -> Unit): String {
        if (latin1.all { it.code < 0x80 }) return latin1
        val bytes = latin1.toByteArray(Charsets.ISO_8859_1)
        val utf8 = runCatching {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                .decode(java.nio.ByteBuffer.wrap(bytes))
                .toString()
        }.getOrNull()
        if (utf8 != null) return utf8
        onLegacy()
        return String(bytes, legacyNameCharset)
    }

    private fun normalizeEntryName(raw: String): String? {
        var name = raw
        if (name.startsWith("\uFEFF")) name = name.substring(1)
        name = name.replace('\\', '/')
        name = name.replace(Regex("/{2,}"), "/")
        while (name.startsWith("./")) name = name.substring(2)
        name = name.trimStart('/')
        name = name.replace(Regex("^[A-Za-z]:/"), "")
        while (name.endsWith("/")) name = name.dropLast(1)
        if (name.isEmpty()) return null
        if ('\u0000' in name) return null
        val segments = name.split('/').filter { it.isNotEmpty() && it != "." }
        if (segments.isEmpty()) return null
        if (segments.any { it == ".." }) return null
        return segments.joinToString("/")
    }

    private fun isNoiseEntry(path: String): Boolean {
        val segments = path.split('/')
        if (segments.any { it.equals("__MACOSX", ignoreCase = true) }) return true
        val last = segments.lastOrNull() ?: return true
        if (last.startsWith("._")) return true
        return last.equals(".DS_Store", ignoreCase = true) ||
            last.equals("Thumbs.db", ignoreCase = true) ||
            last.equals("desktop.ini", ignoreCase = true)
    }

    private fun detectRoot(files: List<ZipItem>, say: (String) -> Unit): String {
        val filePaths = files.filter { !it.directory }.map { it.relative }
        val exes = filePaths.filter { it.substringAfterLast('/').endsWith(".exe", true) }
        if (exes.isEmpty()) {
            error(tr("El zip no contiene ningún .exe. Archivos: ${filePaths.take(10).joinToString(", ")}", "The zip doesn't contain any .exe. Files: ${filePaths.take(10).joinToString(", ")}", "O zip não contém nenhum .exe. Arquivos: ${filePaths.take(10).joinToString(", ")}"))
        }
        val exe = exes.sortedWith(
            compareBy({ it.contains("online", ignoreCase = true) }, { it.count { c -> c == '/' } }, { it }),
        ).first()
        if (exes.size > 1) say("Varios .exe (${exes.take(5).joinToString(", ")}); uso «$exe».")
        val exeParent = exe.substringBeforeLast('/', "")

        val allDirs = linkedSetOf<String>()
        fun addParents(path: String) {
            var parent = path.substringBeforeLast('/', "")
            while (parent.isNotEmpty()) {
                allDirs += parent
                parent = parent.substringBeforeLast('/', "")
            }
        }
        filePaths.forEach(::addParents)
        files.filter { it.directory }.forEach { addParents(it.relative) }
        val dataDirs = allDirs
            .filter { it.substringAfterLast('/').equals("data", ignoreCase = true) }
            .sortedWith(compareBy({ it.count { c -> c == '/' } }, { it }))
        if (dataDirs.isEmpty()) {
            error(tr("El zip no contiene la carpeta data/. Archivos: ${filePaths.take(10).joinToString(", ")}", "The zip doesn't contain the data/ folder. Files: ${filePaths.take(10).joinToString(", ")}", "O zip não contém a pasta data/. Arquivos: ${filePaths.take(10).joinToString(", ")}"))
        }

        val sameLevel = dataDirs.firstOrNull {
            it.substringBeforeLast('/', "").equals(exeParent, ignoreCase = true)
        }
        if (sameLevel != null) return exeParent

        val dataDir = dataDirs.first()
        val root = commonAncestor(exeParent, dataDir.substringBeforeLast('/', ""))
        say(
            "El .exe («$exe») y data/ («$dataDir») no están al mismo nivel; " +
                "raíz común «${root.ifEmpty { "(raíz)" }}».",
        )
        return root
    }

    private fun commonAncestor(a: String, b: String): String {
        val left = a.split('/').filter { it.isNotEmpty() }
        val right = b.split('/').filter { it.isNotEmpty() }
        var index = 0
        while (index < left.size && index < right.size && left[index].equals(right[index], ignoreCase = true)) {
            index++
        }
        return left.take(index).joinToString("/")
    }

    /** Deja el .exe y data/ en la raíz de la instalación aunque el zip los anide. */
    private fun normalizeStaging(staging: File, say: (String) -> Unit) {
        var exe = findExe(staging)
        if (exe == null) {
            val nested = deepFindExe(staging, 0)
            if (nested != null) {
                val from = nested.parentFile
                if (from != null && from != staging) {
                    say("El .exe está en ${from.relativeTo(staging).invariantSeparatorsPath}; moviéndolo a la raíz.")
                    from.listFiles().orEmpty()
                        .filter { !it.name.equals("data", ignoreCase = true) }
                        .forEach { child ->
                            val target = File(staging, child.name)
                            if (target.exists()) return@forEach
                            if (child.renameTo(target)) return@forEach
                            runCatching {
                                if (child.isDirectory) child.copyRecursively(target, overwrite = false)
                                else child.copyTo(target, overwrite = false)
                            }.onSuccess {
                                if (!child.deleteRecursively()) {
                                    say("Aviso: copiado ${child.name}, pero no pude borrar el original.")
                                }
                            }.onFailure { say("Aviso: no pude mover ${child.name}: ${it.message}") }
                        }
                    exe = findExe(staging)
                }
            }
        }
        val data = File(staging, "data")
        if (!data.isDirectory) {
            val nestedData = deepFindDir(staging, "data", 0)
            if (nestedData != null && nestedData != staging) {
                say("data/ está en ${nestedData.relativeTo(staging).invariantSeparatorsPath}; moviéndola a la raíz.")
                if (data.exists() && !data.deleteRecursively()) {
                    say("Aviso: no pude quitar ${data.absolutePath} antes de mover data/.")
                }
                if (!nestedData.renameTo(data)) {
                    runCatching { nestedData.copyRecursively(data, overwrite = true) }
                        .onSuccess { nestedData.deleteRecursively() }
                        .onFailure { say("Aviso: no pude mover data/: ${it.message}") }
                }
            }
        }
        // El motor y status() buscan exactamente "data"; un "DATA" del zip se renombra.
        staging.listFiles().orEmpty()
            .firstOrNull { it.isDirectory && it.name != "data" && it.name.equals("data", ignoreCase = true) }
            ?.let { folder ->
                val target = File(staging, "data")
                if (target.exists()) {
                    say("Aviso: hay más de una carpeta data/ en el zip; uso ${folder.name}.")
                } else if (folder.renameTo(target)) {
                    say("Carpeta «${folder.name}» renombrada a data/ (el juego la busca en minúsculas).")
                } else {
                    say("Aviso: la carpeta se llama «${folder.name}» y no pude renombrarla a data/.")
                }
            }
    }

    private fun deepFindExe(dir: File, depth: Int): File? {
        if (depth > 3) return null
        dir.listFiles().orEmpty()
            .filter { it.isFile && it.extension.equals("exe", true) }
            .sortedWith(compareBy({ it.name.contains("online", ignoreCase = true) }, { it.name }))
            .firstOrNull()
            ?.let { return it }
        dir.listFiles().orEmpty()
            .filter { it.isDirectory && !it.name.equals("data", ignoreCase = true) && !it.name.startsWith(".") }
            .sortedBy { it.name }
            .forEach { child -> deepFindExe(child, depth + 1)?.let { return it } }
        return null
    }

    private fun looksInstalled(dir: File): Boolean =
        dir.isDirectory && findExe(dir) != null && File(dir, "data").isDirectory

    private fun deepFindDir(dir: File, name: String, depth: Int): File? {
        if (depth > 3) return null
        dir.listFiles().orEmpty().filter { it.isDirectory }.forEach { child ->
            if (child.name.equals(name, ignoreCase = true)) return child
            deepFindDir(child, name, depth + 1)?.let { return it }
        }
        return null
    }

    /**
     * Mueve una carpeta entera; si `renameTo` falla (filesystem distinto, archivos abiertos en
     * Android) prueba `Files.move` y, como último recurso, copia y verifica antes de borrar.
     */
    private fun moveDirectory(from: File, to: File, say: (String) -> Unit): Boolean {
        if (!from.exists()) return false
        to.deleteRecursively()
        if (from.renameTo(to)) return true
        runCatching {
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.ATOMIC_MOVE)
            return true
        }.onFailure { say("rename/ATOMIC_MOVE falló (${it.javaClass.simpleName}: ${it.message}); probando Files.move.") }
        runCatching {
            Files.move(from.toPath(), to.toPath())
            return true
        }.onFailure { say("Files.move falló (${it.javaClass.simpleName}: ${it.message}); copiando.") }
        return try {
            from.copyRecursively(to, overwrite = false)
            val expected = fileStats(from)
            val actual = fileStats(to)
            if (expected != actual) {
                say("Copia incompleta: $actual de $expected; no borro el original.")
                to.deleteRecursively()
                false
            } else {
                val deleted = from.deleteRecursively()
                if (!deleted) say("Aviso: copiado, pero no pude borrar ${from.absolutePath}.")
                true
            }
        } catch (error: Throwable) {
            say("No pude copiar ${from.absolutePath} a ${to.absolutePath}: ${error.javaClass.simpleName}: ${error.message}")
            to.deleteRecursively()
            false
        }
    }

    private data class FileStats(val files: Int, val bytes: Long)

    private fun fileStats(dir: File): FileStats {
        var files = 0
        var bytes = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) {
                files++
                bytes += file.length()
            }
        }
        return FileStats(files, bytes)
    }

    private fun countFiles(dir: File): Int = dir.walkTopDown().count { it.isFile }

    /** Detecta el bit de cifrado del directorio central sin descomprimir nada. */
    private fun looksEncrypted(file: File): Boolean = runCatching {
        java.io.RandomAccessFile(file, "r").use { raf ->
            val length = raf.length()
            if (length < 22) return@runCatching false
            val tailSize = minOf(length, 70_000L).toInt()
            val tail = ByteArray(tailSize)
            raf.seek(length - tailSize)
            raf.readFully(tail)
            var eocd = -1
            for (index in tail.size - 22 downTo 0) {
                if (le32(tail, index) == 0x06054b50L) {
                    eocd = index
                    break
                }
            }
            if (eocd < 0) return@runCatching false
            val count = le16(tail, eocd + 10)
            var offset = le32(tail, eocd + 16)
            if (count == 0xFFFF || offset == 0xFFFFFFFFL) return@runCatching false
            val header = ByteArray(46)
            repeat(count) {
                raf.seek(offset)
                raf.readFully(header)
                if (le32(header, 0) != 0x02014b50L) return@runCatching false
                if (le16(header, 8) and 1 != 0) return@runCatching true
                offset += 46L + le16(header, 28) + le16(header, 30) + le16(header, 32)
            }
            false
        }
    }.getOrDefault(false)

    private fun le16(bytes: ByteArray, at: Int): Int =
        (bytes[at].toInt() and 0xFF) or ((bytes[at + 1].toInt() and 0xFF) shl 8)

    private fun le32(bytes: ByteArray, at: Int): Long =
        (bytes[at].toLong() and 0xFF) or
            ((bytes[at + 1].toLong() and 0xFF) shl 8) or
            ((bytes[at + 2].toLong() and 0xFF) shl 16) or
            ((bytes[at + 3].toLong() and 0xFF) shl 24)

    private fun freeBytes(): Long = runCatching { root.usableSpace }.getOrDefault(0L)

    private fun isAndroid(): Boolean =
        System.getProperty("java.vm.name").orEmpty().contains("dalvik", ignoreCase = true) ||
            System.getProperty("java.runtime.name").orEmpty().contains("android", ignoreCase = true)

    private fun findExe(dir: File): File? {
        val exes = dir.listFiles().orEmpty().filter { it.isFile && it.extension.equals("exe", true) }
        return exes.firstOrNull { !it.name.contains("online", ignoreCase = true) } ?: exes.firstOrNull()
    }

    private fun versionFromName(name: String): String? =
        Regex("""\d+\.\d+(?:\.\d+){1,2}""").find(name)?.value

    private fun formatBytes(bytes: Long): String = when {
        bytes >= 1_000_000_000L -> String.format(Locale.US, "%.1f GB", bytes / 1_000_000_000.0)
        bytes >= 1_000_000L -> String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)
        bytes >= 1_000L -> String.format(Locale.US, "%.0f KB", bytes / 1_000.0)
        else -> "$bytes B"
    }
}

private fun readZipEntriesDefault(zip: File, charset: Charset?): List<ZipEntry> =
    (if (charset == null) ZipFile(zip) else ZipFile(zip, charset)).use { it.entries().toList() }
