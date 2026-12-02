package com.klisee.reloaded.gmk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Una línea de log ya separada: nivel, etiqueta y mensaje. Las que no tienen formato de logcat van como información. */
internal data class LogLine(
    val level: Char,
    val tag: String,
    val message: String,
    val separator: Boolean = false,
    val time: String = "",
)

/** Las líneas que escribe el propio launcher: «2026-12-02 01:05:36.890 [categoría] mensaje». */
private val appLine = Regex("^\\d{4}-\\d\\d-\\d\\d (\\d\\d:\\d\\d:\\d\\d)(?:\\.\\d+)? \\[(.+?)\\] ?(.*)$")

private fun guessLevel(message: String): Char {
    val m = message.lowercase()
    return when {
        listOf("error", "fallo", "falló", "excepci", "exception", "no se pudo", "crash", "fatal").any { it in m } -> 'E'
        listOf("aviso", "warn", "advertencia", "no se encontr").any { it in m } -> 'W'
        else -> 'I'
    }
}

private val logcatLine = Regex("^([VDIWEF])/(.+?)\\(\\s*\\d+\\):\\s?(.*)$")

internal fun parseLog(text: String): List<LogLine> =
    text.lineSequence()
        .filter { it.isNotBlank() }
        .map { raw ->
            val line = raw.trimEnd()
            val match = logcatLine.matchEntire(line)
            val app = appLine.matchEntire(line)
            when {
                app != null -> LogLine(guessLevel(app.groupValues[3]), app.groupValues[2], app.groupValues[3], time = app.groupValues[1])
                match != null -> LogLine(match.groupValues[1][0], match.groupValues[2].trim(), match.groupValues[3])
                line.startsWith("---") -> LogLine('I', "", line.trim('-', ' '), separator = true)
                else -> LogLine('I', "", line.trim())
            }
        }
        .toList()

private fun levelColor(level: Char, scheme: androidx.compose.material3.ColorScheme): Color = when (level) {
    'E', 'F' -> scheme.error
    'W' -> Color(0xFFFFB74D)
    'I' -> scheme.primary
    else -> scheme.outline
}

private enum class LogFilter { All, Errors, Warnings, Info }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LogsScreen(repo: GameStore, revision: Int, onSettings: () -> Unit, onShare: ((String) -> Unit)?) {
    var text by remember { mutableStateOf<String?>(null) }
    var nonce by remember { mutableStateOf(0) }
    var filter by remember { mutableStateOf(LogFilter.All) }
    val scheme = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()

    LaunchedEffect(revision, nonce) {
        text = withContext(Dispatchers.IO) { readLog(repo) }
    }

    val lines = remember(text) { text?.let(::parseLog).orEmpty() }
    val errors = remember(lines) { lines.count { it.level == 'E' || it.level == 'F' } }
    val warnings = remember(lines) { lines.count { it.level == 'W' } }
    val visible = remember(lines, filter) {
        when (filter) {
            LogFilter.All -> lines
            LogFilter.Errors -> lines.filter { it.level == 'E' || it.level == 'F' }
            LogFilter.Warnings -> lines.filter { it.level == 'W' || it.level == 'E' || it.level == 'F' }
            LogFilter.Info -> lines.filter { it.level == 'I' || it.level == 'W' || it.level == 'E' || it.level == 'F' }
        }
    }

    // Los logs se leen de abajo hacia arriba: lo más reciente está al final, así que se empieza ahí.
    LaunchedEffect(visible) {
        if (visible.isNotEmpty()) listState.scrollToItem(visible.lastIndex)
    }
    val atBottom by remember { derivedStateOf { val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0; last >= visible.lastIndex - 1 } }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text("Logs") },
                actions = {
                    IconButton(onClick = { nonce++ }) { Icon(Icons.Filled.Refresh, tr("Actualizar", "Refresh", "Atualizar")) }
                    IconButton(onClick = { text?.let { clipboard.setText(AnnotatedString(it)) } }) {
                        Icon(Icons.Filled.ContentCopy, tr("Copiar", "Copy", "Copiar"))
                    }
                    if (onShare != null) {
                        IconButton(onClick = { text?.let(onShare) }) { Icon(Icons.Filled.Share, tr("Compartir", "Share", "Compartilhar")) }
                    }
                    CircleIconButton(Icons.Filled.Settings, tr("Ajustes", "Settings", "Configurações"), onSettings)
                    Spacer(Modifier.width(6.dp))
                },
            )
        },
        floatingActionButton = {
            if (!atBottom && visible.isNotEmpty()) {
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                SmallFloatingActionButton(
                    onClick = { scope.launch { listState.animateScrollToItem(visible.lastIndex) } },
                    modifier = Modifier.padding(bottom = BottomNavSpace - 16.dp),
                ) { Icon(Icons.Filled.KeyboardArrowDown, tr("Ir al final", "Jump to latest", "Ir ao fim")) }
            }
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            // Resumen y filtros.
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    when {
                        text == null -> tr("Cargando…", "Loading…", "Carregando…")
                        else -> tr(
                            "${lines.size} líneas · $errors errores · $warnings avisos",
                            "${lines.size} lines · $errors errors · $warnings warnings",
                            "${lines.size} linhas · $errors erros · $warnings avisos",
                        )
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(filter == LogFilter.All, { filter = LogFilter.All }, { Text(tr("Todo", "All", "Tudo")) })
                    FilterChip(filter == LogFilter.Info, { filter = LogFilter.Info }, { Text("Info+") })
                    FilterChip(filter == LogFilter.Warnings, { filter = LogFilter.Warnings }, { Text(tr("Avisos", "Warnings", "Avisos") + if (warnings + errors > 0) " (${warnings + errors})" else "") })
                    FilterChip(filter == LogFilter.Errors, { filter = LogFilter.Errors }, { Text(tr("Errores", "Errors", "Erros") + if (errors > 0) " ($errors)" else "") })
                }
            }

            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = scheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, scheme.outlineVariant),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (text != null && visible.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            tr("No hay líneas con este filtro.", "No lines match this filter.", "Nenhuma linha com este filtro."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                } else {
                    SelectionContainer {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = BottomNavSpace + 8.dp),
                        ) {
                            itemsIndexed(visible) { _, line -> LogRow(line) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogRow(line: LogLine) {
    val scheme = MaterialTheme.colorScheme
    if (line.separator) {
        Text(
            line.message.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.outline,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        )
        return
    }
    val color = levelColor(line.level, scheme)
    val strong = line.level == 'E' || line.level == 'F' || line.level == 'W'
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Box(Modifier.width(3.dp).fillMaxHeight().background(color.copy(alpha = if (strong) 1f else 0.45f)))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            if (line.tag.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        line.level.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = color,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (line.time.isEmpty()) line.tag else line.time + " · " + line.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                line.message,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = if (strong) scheme.onSurface else scheme.onSurface.copy(alpha = 0.82f),
            )
        }
    }
}
