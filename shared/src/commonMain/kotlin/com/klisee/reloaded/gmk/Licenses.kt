package com.klisee.reloaded.gmk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klisee.reloaded.gmk.resources.Res

/**
 * Los componentes de terceros que lleva la app y sus licencias. Cada fila abre el texto completo de
 * la licencia dentro de la app, que viene en `composeResources/files/licenses` y se copia también
 * en la carpeta `licenses/` del repositorio.
 */
internal data class LicenseItem(
    val name: String,
    /** La licencia en forma corta (SPDX), como se ve en la fila. */
    val license: String,
    val detail: String,
    /** Los textos de licencia que se enseñan, por nombre de archivo (sin `.txt`). */
    val texts: List<String>,
    /** Quién es el autor y dónde está, para los componentes cuyo texto no lo trae. */
    val credit: String? = null,
)

internal class LicenseGroup(val title: String, val items: List<LicenseItem>)

internal fun licenseGroups(): List<LicenseGroup> = listOf(
    LicenseGroup(
        tr("Este proyecto", "This project", "Este projeto"),
        listOf(
            LicenseItem("Reloaded OpenGMK", "GPL-2.0-only", tr("Este launcher", "This launcher", "Este launcher"), listOf("gpl-2.0"), "https://github.com/Klisee/Reloaded-OpenGMK"),
            LicenseItem("OpenGMK", "GPL-2.0-only", tr("El motor: Game Maker 8 reimplementado en Rust", "The engine: Game Maker 8 reimplemented in Rust", "O motor: Game Maker 8 reimplementado em Rust"), listOf("gpl-2.0"), "https://github.com/OpenGMK/OpenGMK"),
        ),
    ),
    LicenseGroup(
        tr("Motor (Rust)", "Engine (Rust)", "Motor (Rust)"),
        listOf(
            LicenseItem("wgpu", "MIT OR Apache-2.0", tr("Gráficos modernos: Vulkan, Metal y DirectX", "Modern graphics: Vulkan, Metal and DirectX", "Gráficos modernos: Vulkan, Metal e DirectX"), listOf("mit", "apache-2.0"), "https://github.com/gfx-rs/wgpu"),
            LicenseItem("naga", "MIT OR Apache-2.0", tr("Traductor de shaders de wgpu", "wgpu's shader translator", "Tradutor de shaders do wgpu"), listOf("mit", "apache-2.0"), "https://github.com/gfx-rs/wgpu"),
            LicenseItem("ash", "MIT OR Apache-2.0", tr("Enlace de Rust con Vulkan", "Rust bindings for Vulkan", "Ligação de Rust com Vulkan"), listOf("mit", "apache-2.0"), "https://github.com/ash-rs/ash"),
            LicenseItem("glow", "MIT OR Apache-2.0 OR Zlib", tr("Acceso a OpenGL y OpenGL ES", "Access to OpenGL and OpenGL ES", "Acesso a OpenGL e OpenGL ES"), listOf("mit", "apache-2.0", "zlib"), "https://github.com/grovesNL/glow"),
            LicenseItem("imgui-rs", "MIT OR Apache-2.0", tr("Interfaz de depuración de Dear ImGui", "Dear ImGui debug interface", "Interface de depuração do Dear ImGui"), listOf("mit", "apache-2.0"), "https://github.com/imgui-rs/imgui-rs"),
            LicenseItem("ramen", "Zlib", tr("Ventanas multiplataforma", "Cross-platform windows", "Janelas multiplataforma"), listOf("zlib"), "https://github.com/OpenGMK/OpenGMK"),
            LicenseItem("rustysynth", "MIT", tr("Sintetizador de MIDI con SoundFont", "SoundFont MIDI synthesizer", "Sintetizador de MIDI com SoundFont"), listOf("mit"), "https://github.com/sinshu/rustysynth"),
            LicenseItem("libsoundio", "MIT", tr("Salida de audio en escritorio", "Desktop audio output", "Saída de áudio no desktop"), listOf("mit"), "https://github.com/andrewrk/libsoundio"),
            LicenseItem(
                tr("Todas las dependencias de Rust", "All Rust dependencies", "Todas as dependências de Rust"),
                tr("MIT, Apache, Zlib, ISC, BSD", "MIT, Apache, Zlib, ISC, BSD", "MIT, Apache, Zlib, ISC, BSD"),
                tr("La lista completa de paquetes del motor, con su licencia", "The full list of engine packages, with their license", "A lista completa de pacotes do motor, com a licença de cada um"),
                listOf("rust-dependencies", "mit", "apache-2.0", "zlib", "isc", "bsd-3-clause"),
            ),
        ),
    ),
    LicenseGroup(
        tr("Launcher (Kotlin)", "Launcher (Kotlin)", "Launcher (Kotlin)"),
        listOf(
            LicenseItem("Compose Multiplatform", "Apache-2.0", tr("La interfaz, de JetBrains", "The interface, by JetBrains", "A interface, da JetBrains"), listOf("apache-2.0"), "https://github.com/JetBrains/compose-multiplatform"),
            LicenseItem("AndroidX", "Apache-2.0", tr("Componentes de Android, de Google", "Android components, by Google", "Componentes do Android, do Google"), listOf("apache-2.0"), "https://developer.android.com/jetpack/androidx"),
            LicenseItem("Kotlin y kotlinx", "Apache-2.0", tr("Lenguaje, corrutinas y serialización", "Language, coroutines and serialization", "Linguagem, corrotinas e serialização"), listOf("apache-2.0"), "https://github.com/Kotlin/kotlinx.coroutines"),
            LicenseItem("Coil", "Apache-2.0", tr("Carga de imágenes", "Image loading", "Carregamento de imagens"), listOf("apache-2.0"), "https://github.com/coil-kt/coil"),
            LicenseItem("Backdrop", "Apache-2.0", tr("El efecto de cristal de Liquid Glass, de Kyant0", "The Liquid Glass glass effect, by Kyant0", "O efeito de vidro do Liquid Glass, de Kyant0"), listOf("apache-2.0"), "https://github.com/Kyant0/AndroidLiquidGlass"),
            LicenseItem("FileKit", "MIT", tr("Selector de archivos, de Vincent Gaudiot", "File picker, by Vincent Gaudiot", "Seletor de arquivos, de Vincent Gaudiot"), listOf("mit"), "https://github.com/vinceglb/FileKit"),
        ),
    ),
    LicenseGroup(
        tr("Tipografías", "Typefaces", "Tipografias"),
        listOf(
            LicenseItem("Pixelify Sans", "SIL OFL 1.1", tr("La fuente de PixelReloaded", "The PixelReloaded font", "A fonte do PixelReloaded"), listOf("ofl-pixelify-sans")),
            LicenseItem("Google Sans Flex", "SIL OFL 1.1", tr("La fuente de la app", "The app's font", "A fonte do app"), listOf("ofl-google-sans-flex")),
            LicenseItem("Inter", "SIL OFL 1.1", tr("La fuente de los titulares", "The headline font", "A fonte dos títulos"), listOf("ofl-inter")),
        ),
    ),
    LicenseGroup(
        tr("Iconos", "Icons", "Ícones"),
        listOf(
            LicenseItem("Pixelarticons", "MIT", tr("Los iconos de pixel art del tema Pixel, de Gerrit Halfmann", "The Pixel theme's pixel-art icons, by Gerrit Halfmann", "Os ícones de pixel art do tema Pixel, de Gerrit Halfmann"), listOf("mit-pixelarticons"), "https://github.com/halfmage/pixelarticons"),
            LicenseItem(tr("Mando dibujado", "Drawn controller", "Controle desenhado"), "CC0 1.0", tr("El mando de la pantalla Controles, de TheHoodieGuy02", "The controller on the Controls screen, by TheHoodieGuy02", "O controle da tela Controles, de TheHoodieGuy02"), listOf("cc0-gamepad"), "https://opengameart.org/content/8th-gen-console-vector-gamepad-collection"),
            LicenseItem("Material Icons", "Apache-2.0", tr("Los iconos de siempre, de Google", "The standard icons, by Google", "Os ícones de sempre, do Google"), listOf("apache-2.0"), "https://github.com/google/material-design-icons"),
        ),
    ),
)

/** Una fila de licencia: el nombre, para qué sirve y su licencia en una etiqueta. */
@Composable
private fun LicenseRow(item: LicenseItem, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(onClick = onClick, color = scheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(item.detail, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(12.dp))
            Surface(shape = RoundedCornerShape(50), color = scheme.primary.copy(alpha = 0.16f)) {
                Text(
                    item.license,
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

/** Filas de varios componentes en una tarjeta; al tocar una se abre el texto de su licencia. */
@Composable
internal fun LicenseRows(items: List<LicenseItem>, onOpen: (LicenseItem) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            items.forEachIndexed { index, item ->
                LicenseRow(item) { onOpen(item) }
                if (index < items.lastIndex) HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))
            }
        }
    }
}

/** Todas las licencias, por grupos. Se abre desde «Acerca de». */
@Composable
internal fun LicensesScreen(onBack: () -> Unit) {
    var open by remember { mutableStateOf<LicenseItem?>(null) }
    SettingsPage(tr("Avisos y licencias", "Notices and licenses", "Avisos e licenças"), onBack) {
        Text(
            tr(
                "Reloaded OpenGMK es software libre y usa componentes de terceros. Toca uno para leer el texto completo de su licencia.",
                "Reloaded OpenGMK is free software and uses third-party components. Tap one to read the full text of its license.",
                "O Reloaded OpenGMK é software livre e usa componentes de terceiros. Toque em um para ler o texto completo da licença.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        licenseGroups().forEach { group ->
            PageTitle(group.title)
            LicenseRows(group.items) { open = it }
        }
        Text(
            tr(
                "Pokémon y sus marcas pertenecen a Nintendo, Game Freak y Creatures Inc. Pokémon Reloaded es un fangame de Fer Productions; esta app no está afiliada a ellos.",
                "Pokémon and its trademarks belong to Nintendo, Game Freak and Creatures Inc. Pokémon Reloaded is a fan game by Fer Productions; this app is not affiliated with them.",
                "Pokémon e suas marcas pertencem à Nintendo, Game Freak e Creatures Inc. Pokémon Reloaded é um fangame da Fer Productions; este app não é afiliado a eles.",
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    open?.let { LicenseTextDialog(it) { open = null } }
}

/** El texto completo de la licencia de un componente, en un cuadro que se puede desplazar. */
@Composable
internal fun LicenseTextDialog(item: LicenseItem, onDismiss: () -> Unit) {
    var text by remember(item) { mutableStateOf<String?>(null) }
    LaunchedEffect(item) {
        text = buildString {
            append(item.name).append("\n")
            append(tr("Licencia: ", "License: ", "Licença: ")).append(item.license).append("\n")
            item.credit?.let { append(it).append("\n") }
            for (file in item.texts) {
                append("\n").append("=".repeat(40)).append("\n\n")
                append(
                    runCatching { Res.readBytes("files/licenses/$file.txt").decodeToString() }
                        .getOrElse { tr("No se pudo leer el texto de la licencia.", "Couldn't read the license text.", "Não foi possível ler o texto da licença.") },
                )
            }
        }
    }
    // Algunos textos (las dependencias de Rust) pasan de 400 KB: se parten en párrafos y se dibujan
    // de forma perezosa para que abrir la licencia no congele la app.
    val chunks = remember(text) { text?.split("\n\n") ?: emptyList() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Licencia de ${item.name}", "License of ${item.name}", "Licença de ${item.name}"), style = MaterialTheme.typography.titleMedium) },
        text = {
            if (text == null) {
                Text(tr("Cargando…", "Loading…", "Carregando…"))
            } else {
                androidx.compose.foundation.lazy.LazyColumn(Modifier.heightIn(max = 440.dp)) {
                    items(chunks.size) { i ->
                        Text(
                            chunks[i] + "\n",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Cerrar", "Close", "Fechar")) } },
    )
}
