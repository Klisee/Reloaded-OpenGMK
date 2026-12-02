package com.klisee.reloaded.gmk

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// =================================================================================================
// Piezas comunes: tarjetas de elección con vista previa, como las de los controles táctiles.
// Las vistas previas se dibujan con Canvas: no pesan en el APK, escalan sin perder nitidez y salen
// igual en Android y en escritorio.
// =================================================================================================

private val PreviewTop = Color(0xFF262B3B)
private val PreviewBottom = Color(0xFF10121A)

/** Tarjeta para elegir una opción, con una vista previa arriba (opcional), título, texto y marca. */
@Composable
internal fun ChoiceCard(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    preview: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val border by animateColorAsState(if (selected) scheme.primary else scheme.outlineVariant, tween(180), label = "card-border")
    val container by animateColorAsState(
        if (selected) scheme.primaryContainer.copy(alpha = 0.35f) else scheme.surfaceContainerLow,
        tween(180),
        label = "card-container",
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = container,
        contentColor = scheme.onSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
        modifier = modifier.fillMaxWidth().semantics {
            role = Role.RadioButton
            this.selected = selected
        },
    ) {
        Column(Modifier.padding(12.dp)) {
            if (preview != null) {
                preview()
                Spacer(Modifier.height(12.dp))
            }
            Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface.copy(alpha = 0.78f))
                }
                Spacer(Modifier.width(12.dp))
                SelectionMark(selected)
            }
        }
    }
}

/** Opción compacta: un icono, el título, un texto corto y la marca de selección. */
@Composable
internal fun OptionCard(
    icon: ImageVector,
    title: String,
    body: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val border by animateColorAsState(if (selected) scheme.primary else scheme.outlineVariant, tween(180), label = "option-border")
    val container by animateColorAsState(
        if (selected) scheme.primaryContainer.copy(alpha = 0.35f) else scheme.surfaceContainerLow,
        tween(180),
        label = "option-container",
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = container,
        contentColor = scheme.onSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
        modifier = Modifier.fillMaxWidth().semantics {
            role = Role.RadioButton
            this.selected = selected
        },
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(if (selected) scheme.primary.copy(alpha = 0.2f) else scheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = if (selected) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(body, style = MaterialTheme.typography.bodySmall, color = scheme.onSurface.copy(alpha = 0.78f))
            }
            Spacer(Modifier.width(12.dp))
            SelectionMark(selected)
        }
    }
}

@Composable
internal fun PageTitle(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsPage(
    title: String,
    onBack: () -> Unit,
    snackbar: SnackbarHostState? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text(title, modifier = Modifier.padding(start = 2.dp)) },
                navigationIcon = { ReloadedBackButton(onBack) },
            )
        },
        snackbarHost = { snackbar?.let { SnackbarHost(it, modifier = Modifier.padding(bottom = 16.dp)) } },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            content()
            Spacer(Modifier.height(BottomNavSpace))
        }
    }
}

// =================================================================================================
// Idioma
// =================================================================================================

/** Submenú de Ajustes para elegir el idioma de la interfaz y del texto del juego. */
@Composable
internal fun LanguageScreen(repo: GameStore, settings: SettingsStore, onBack: () -> Unit) {
    var language by remember { mutableStateOf(settings.language) }
    val installed = repo.status() as? GameStatus.Ready
    // Los textos del juego en portugués llegaron con la 1.9.3.
    val noPortugueseInGame = GameVersions.isOutdated(installed?.version)
    val options = listOf(
        Triple("auto", tr("Automático", "Automatic", "Automático"), tr("Según el idioma del teléfono", "Follow the phone language", "Segue o idioma do celular")),
        Triple("es", "Español", tr("Interfaz y texto del juego en español", "Interface and game text in Spanish", "Interface e texto do jogo em espanhol")),
        Triple("en", "English", tr("Interfaz y texto del juego en inglés", "Interface and game text in English", "Interface e texto do jogo em inglês")),
        Triple("pt", "Português", tr("Interfaz y texto del juego en portugués", "Interface and game text in Portuguese", "Interface e texto do jogo em português")),
    )
    SettingsPage(tr("Idioma", "Language", "Idioma"), onBack) {
        Text(
            tr(
                "Cambia el idioma de la aplicación y el del propio juego. Se aplica al momento.",
                "Changes the language of the app and of the game itself. It applies right away.",
                "Muda o idioma do aplicativo e do próprio jogo. A mudança vale na hora.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        options.forEach { (mode, title, body) ->
            ChoiceCard(
                selected = language == mode,
                onClick = {
                    language = mode
                    settings.language = mode
                    UiLanguage.set(mode)
                },
                title = title,
                body = body,
                preview = { FlagPreview(mode) },
            )
        }
        if (noPortugueseInGame && (language == "pt" || (language == "auto" && resolveLauncherLanguage("auto") == "pt"))) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    tr(
                        "Tu versión del juego no incluye portugués. La app se verá en portugués y el juego en inglés. Con la 1.9.3 el juego también se ve en portugués.",
                        "Your version of the game has no Portuguese. The app will be in Portuguese and the game in English. With 1.9.3 the game also shows in Portuguese.",
                        "Sua versão do jogo não inclui português. O aplicativo ficará em português e o jogo em inglês. Com a 1.9.3 o jogo também aparece em português.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
    }
}

/** La bandera de cada idioma (o un globo para «automático»), dibujada con Canvas sobre un fondo neutro. */
@Composable
internal fun FlagPreview(code: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(2.4f)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(PreviewTop, PreviewBottom))),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxHeight(0.68f).aspectRatio(1.5f)) { drawFlag(code) }
    }
}

private fun DrawScope.drawFlag(code: String) {
    val w = size.width
    val h = size.height
    val corner = CornerRadius(h * 0.09f)
    val shape = Path().apply { addRoundRect(RoundRect(0f, 0f, w, h, corner)) }
    clipPath(shape) {
        when (code) {
            // España: rojo, amarillo (el doble de alto) y rojo.
            "es" -> {
                drawRect(Color(0xFFAA151B))
                drawRect(Color(0xFFF1BF00), Offset(0f, h * 0.25f), Size(w, h * 0.5f))
            }
            // Estados Unidos: trece franjas y el cantón azul con sus estrellas.
            "en" -> {
                val stripe = h / 13f
                for (i in 0 until 13) {
                    drawRect(if (i % 2 == 0) Color(0xFFB22234) else Color.White, Offset(0f, i * stripe), Size(w, stripe + 1f))
                }
                val cantonW = w * 0.4f
                val cantonH = stripe * 7f
                drawRect(Color(0xFF3C3B6E), Offset.Zero, Size(cantonW, cantonH))
                for (row in 0 until 9) {
                    val count = if (row % 2 == 0) 6 else 5
                    val y = (row + 1) * cantonH / 10f
                    for (column in 0 until count) {
                        val x = (column * 2 + (if (row % 2 == 0) 1 else 2)) * cantonW / 12f
                        drawCircle(Color.White, h * 0.028f, Offset(x, y))
                    }
                }
            }
            // Brasil: fondo verde, rombo amarillo y globo azul con su franja blanca.
            "pt" -> {
                drawRect(Color(0xFF009C3B))
                val diamond = Path().apply {
                    moveTo(w * 0.5f, h * 0.11f)
                    lineTo(w * 0.92f, h * 0.5f)
                    lineTo(w * 0.5f, h * 0.89f)
                    lineTo(w * 0.08f, h * 0.5f)
                    close()
                }
                drawPath(diamond, Color(0xFFFFDF00))
                val centre = Offset(w * 0.5f, h * 0.5f)
                val radius = h * 0.27f
                drawCircle(Color(0xFF002776), radius, centre)
                val disc = Path().apply { addOval(Rect(centre.x - radius, centre.y - radius, centre.x + radius, centre.y + radius)) }
                clipPath(disc) {
                    rotate(-10f, pivot = centre) {
                        val band = radius * 1.5f
                        drawArc(
                            color = Color.White,
                            startAngle = 50f,
                            sweepAngle = 80f,
                            useCenter = false,
                            topLeft = Offset(centre.x - band, centre.y - radius * 1.45f - band),
                            size = Size(band * 2f, band * 2f),
                            style = Stroke(width = radius * 0.22f),
                        )
                    }
                }
            }
            // Automático: un globo.
            else -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF3B6FD8), Color(0xFF1B3A8C))))
                val centre = Offset(w * 0.5f, h * 0.5f)
                val radius = h * 0.34f
                val line = Stroke(width = h * 0.028f)
                drawCircle(Color.White, radius, centre, style = line)
                drawLine(Color.White, Offset(centre.x - radius, centre.y), Offset(centre.x + radius, centre.y), strokeWidth = h * 0.028f)
                drawLine(Color.White, Offset(centre.x, centre.y - radius), Offset(centre.x, centre.y + radius), strokeWidth = h * 0.028f)
                drawOval(Color.White, Offset(centre.x - radius * 0.5f, centre.y - radius), Size(radius, radius * 2f), style = line)
                for (offset in listOf(-0.5f, 0.5f)) {
                    val half = kotlin.math.sqrt(1f - offset * offset) * radius
                    drawLine(Color.White, Offset(centre.x - half, centre.y + radius * offset), Offset(centre.x + half, centre.y + radius * offset), strokeWidth = h * 0.02f)
                }
            }
        }
    }
    drawRoundRect(Color.White.copy(alpha = 0.22f), cornerRadius = corner, style = Stroke(width = 2f))
}

// =================================================================================================
// Apariencia
// =================================================================================================

/** Tema (claro, oscuro, sistema) y estilo visual (Material You o Liquid Glass). */
@Composable
internal fun AppearanceScreen(
    theme: String,
    onThemeChange: (String) -> Unit,
    darkMode: String,
    onDarkModeChange: (String) -> Unit,
    desktop: Boolean,
    onBack: () -> Unit,
) {
    SettingsPage(tr("Apariencia", "Appearance", "Aparência"), onBack) {
        PageTitle(tr("Tema", "Theme", "Tema"))
        ChoiceCard(
            selected = darkMode == "auto",
            onClick = { onDarkModeChange("auto") },
            title = tr("Automático", "Automatic", "Automático"),
            body = if (desktop) tr("Sigue el tema del sistema.", "Follows the system theme.", "Segue o tema do sistema.")
            else tr("Sigue al teléfono: cambia solo cuando el teléfono pasa de claro a oscuro.", "Follows the phone: it changes by itself when the phone goes from light to dark.", "Segue o celular: muda sozinho quando o celular passa de claro para escuro."),
            preview = { ThemePreview("auto") },
        )
        ChoiceCard(
            selected = darkMode == "light",
            onClick = { onDarkModeChange("light") },
            title = tr("Claro", "Light", "Claro"),
            body = tr("Siempre claro, también si el sistema no informa su tema.", "Always light, also if the system doesn't report its theme.", "Sempre claro, também se o sistema não informar o tema."),
            preview = { ThemePreview("light") },
        )
        ChoiceCard(
            selected = darkMode == "dark",
            onClick = { onDarkModeChange("dark") },
            title = tr("Oscuro", "Dark", "Escuro"),
            body = if (desktop) tr("Siempre oscuro, en negro y azul como Windows 11.", "Always dark, in black and blue like Windows 11.", "Sempre escuro, em preto e azul como o Windows 11.")
            else tr("Siempre oscuro, aunque el teléfono esté en modo claro.", "Always dark, even if the phone is in light mode.", "Sempre escuro, mesmo com o celular no modo claro."),
            preview = { ThemePreview("dark") },
        )

        PageTitle(tr("Estilo", "Style", "Estilo"))
        ChoiceCard(
            selected = theme == "material",
            onClick = { onThemeChange("material") },
            title = "Material You",
            body = tr("Colores adaptados al sistema y formas suaves.", "Colours adapted to the system and soft shapes.", "Cores adaptadas ao sistema e formas suaves."),
            preview = { StylePreview(glass = false) },
        )
        ChoiceCard(
            selected = theme == "pixel",
            onClick = { onThemeChange("pixel") },
            title = "PixelReloaded",
            body = tr(
                "Morados profundos, formas redondeadas y llamativas, fuente Pixelify Sans e iconos de pixel art.",
                "Deep purples, bold rounded shapes, the Pixelify Sans font and pixel-art icons.",
                "Roxos profundos, formas arredondadas e marcantes, a fonte Pixelify Sans e ícones de pixel art.",
            ),
            preview = { PixelStylePreview() },
        )
        ChoiceCard(
            selected = theme == "liquid",
            onClick = { onThemeChange("liquid") },
            title = "Liquid Glass",
            body = tr("Cristal translúcido, reflejos y fondo degradado.", "Translucent glass, reflections and gradient background.", "Vidro translúcido, reflexos e fundo degradê."),
            preview = { StylePreview(glass = true) },
        )
    }
}

/** La vista previa del tema Pixel: el degradado morado, tarjetas redondeadas e iconos de pixel art. */
@Composable
internal fun PixelStylePreview() {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(2.6f)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF230540), Color(0xFF0E0019), Color(0xFF000002)))),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("gamepad", "settings-cog", "globe", "colors-swatch").forEachIndexed { index, id ->
                Box(
                    Modifier
                        .size(if (index == 0) 64.dp else 52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (index == 0) Color(0xFF67447E) else Color(0xFF392846)),
                    contentAlignment = Alignment.Center,
                ) {
                    PixelIcons.named(id)?.let {
                        androidx.compose.material3.Icon(it, contentDescription = null, tint = if (index == 0) Color.White else Color(0xFFC9A0E6), modifier = Modifier.size(if (index == 0) 34.dp else 28.dp))
                    }
                }
            }
        }
    }
}

/** Una pantalla en miniatura: barra, dos tarjetas y la barra de navegación, en claro u oscuro. */
private fun DrawScope.drawMock(x: Float, w: Float, h: Float, dark: Boolean, accent: Color) {
    val bg = if (dark) Color(0xFF14110F) else Color(0xFFF7F2F4)
    val card = if (dark) Color(0xFF2B2523) else Color.White
    val line = if (dark) Color(0xFF8E8582) else Color(0xFFB8AEB1)
    drawRect(bg, Offset(x, 0f), Size(w, h))
    drawRoundRect(line, Offset(x + w * 0.08f, h * 0.1f), Size(w * 0.34f, h * 0.07f), CornerRadius(h * 0.035f))
    for (i in 0 until 2) {
        val y = h * (0.26f + i * 0.27f)
        drawRoundRect(card, Offset(x + w * 0.06f, y), Size(w * 0.88f, h * 0.22f), CornerRadius(h * 0.06f))
        drawCircle(accent.copy(alpha = 0.55f), h * 0.06f, Offset(x + w * 0.16f, y + h * 0.11f))
        drawRoundRect(line, Offset(x + w * 0.28f, y + h * 0.06f), Size(w * 0.4f, h * 0.045f), CornerRadius(h * 0.02f))
        drawRoundRect(line.copy(alpha = 0.6f), Offset(x + w * 0.28f, y + h * 0.13f), Size(w * 0.55f, h * 0.035f), CornerRadius(h * 0.02f))
    }
    drawRoundRect(accent.copy(alpha = 0.85f), Offset(x + w * 0.22f, h * 0.84f), Size(w * 0.56f, h * 0.1f), CornerRadius(h * 0.05f))
}

@Composable
internal fun ThemePreview(mode: String) {
    val accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().aspectRatio(2.6f).clip(RoundedCornerShape(16.dp))) {
        when (mode) {
            "light" -> drawMock(0f, size.width, size.height, dark = false, accent = accent)
            "dark" -> drawMock(0f, size.width, size.height, dark = true, accent = accent)
            else -> {
                val half = size.width / 2f
                clipRect(0f, 0f, half, size.height) { drawMock(0f, size.width, size.height, dark = false, accent = accent) }
                clipRect(half, 0f, size.width, size.height) { drawMock(0f, size.width, size.height, dark = true, accent = accent) }
            }
        }
    }
}

@Composable
internal fun StylePreview(glass: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Canvas(Modifier.fillMaxWidth().aspectRatio(2.6f).clip(RoundedCornerShape(16.dp))) {
        val w = size.width
        val h = size.height
        if (glass) {
            drawRect(Brush.linearGradient(listOf(Color(0xFF2B4C8C), Color(0xFF7A3FA0), Color(0xFFD1578B)), Offset.Zero, Offset(w, h)))
            drawCircle(Color.White.copy(alpha = 0.18f), h * 0.45f, Offset(w * 0.85f, h * 0.2f))
            for (i in 0 until 2) {
                val x = w * (0.07f + i * 0.46f)
                drawRoundRect(Color.White.copy(alpha = 0.2f), Offset(x, h * 0.2f), Size(w * 0.4f, h * 0.6f), CornerRadius(h * 0.14f))
                drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(x, h * 0.2f), Size(w * 0.4f, h * 0.6f), CornerRadius(h * 0.14f), style = Stroke(width = 2f))
                drawRoundRect(Color.White.copy(alpha = 0.5f), Offset(x + w * 0.04f, h * 0.3f), Size(w * 0.22f, h * 0.07f), CornerRadius(h * 0.035f))
                drawRoundRect(Color.White.copy(alpha = 0.28f), Offset(x + w * 0.04f, h * 0.44f), Size(w * 0.3f, h * 0.05f), CornerRadius(h * 0.025f))
            }
        } else {
            drawRect(scheme.surfaceContainerLow)
            val tones = listOf(scheme.primaryContainer, scheme.secondaryContainer, scheme.tertiaryContainer)
            for (i in 0 until 3) {
                val x = w * (0.05f + i * 0.31f)
                drawRoundRect(tones[i], Offset(x, h * 0.16f), Size(w * 0.28f, h * 0.68f), CornerRadius(h * 0.16f))
                drawCircle(scheme.primary.copy(alpha = 0.6f), h * 0.1f, Offset(x + w * 0.07f, h * 0.34f))
                drawRoundRect(scheme.onSurface.copy(alpha = 0.35f), Offset(x + w * 0.03f, h * 0.55f), Size(w * 0.2f, h * 0.06f), CornerRadius(h * 0.03f))
            }
        }
    }
}

// =================================================================================================
// Gráficos
// =================================================================================================

/** Renderizador, proporción de la imagen, pantalla encendida y acceso a FPS. */
@Composable
internal fun GraphicsScreen(settings: SettingsStore, desktop: Boolean, onFps: () -> Unit, onBack: () -> Unit) {
    var renderer by remember { mutableStateOf(settings.renderer) }
    var keepAspect by remember { mutableStateOf(settings.keepAspect) }
    var keepScreenOn by remember { mutableStateOf(settings.keepScreenOn) }
    val options = rendererOptions(desktop)
    SettingsPage(tr("Gráficos", "Graphics", "Gráficos"), onBack) {
        PageTitle(tr("Renderizador", "Renderer", "Renderizador"))
        options.forEach { (value, title, body) ->
            OptionCard(
                icon = Icons.Filled.Memory,
                title = title,
                body = body,
                selected = renderer == value,
                onClick = {
                    renderer = value
                    settings.renderer = value
                },
            )
        }
        Text(
            tr("El cambio se aplica la próxima vez que abras el juego.", "The change applies the next time you open the game.", "A mudança vale na próxima vez que você abrir o jogo."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        PageTitle(tr("Imagen", "Picture", "Imagem"))
        ChoiceCard(
            selected = !keepAspect,
            onClick = { keepAspect = false; settings.keepAspect = false },
            title = tr("Rellenar la pantalla", "Fill the screen", "Preencher a tela"),
            body = if (desktop) tr("La imagen ocupa toda la ventana.", "The image fills the whole window.", "A imagem ocupa toda a janela.")
            else tr("La imagen ocupa todo el móvil, aunque se deforme un poco.", "The image fills the whole phone, even if slightly stretched.", "A imagem ocupa todo o celular, mesmo que fique um pouco deformada."),
            preview = { DisplayPreview(fill = true) },
        )
        ChoiceCard(
            selected = keepAspect,
            onClick = { keepAspect = true; settings.keepAspect = true },
            title = tr("Mantener la proporción", "Keep the aspect ratio", "Manter a proporção"),
            body = tr("El aspecto clásico del PC, con bandas oscuras a los lados.", "The classic PC look, with dark bars on the sides.", "O visual clássico do PC, com faixas escuras nas laterais."),
            preview = { DisplayPreview(fill = false) },
        )

        if (!desktop) {
            PageTitle(tr("Pantalla", "Screen", "Tela"))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SwitchRow(
                    icon = Icons.Filled.AspectRatio,
                    title = tr("Mantener la pantalla encendida", "Keep the screen on", "Manter a tela ligada"),
                    subtitle = tr("Evita que el móvil se bloquee mientras juegas", "Prevents the phone from locking while you play", "Impede que o celular bloqueie enquanto você joga"),
                    checked = keepScreenOn,
                    items = 1,
                    index = 0,
                    onCheckedChange = { keepScreenOn = it; settings.keepScreenOn = it },
                )
            }
        }

        PageTitle(tr("Rendimiento", "Performance", "Desempenho"))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            NavRow(
                icon = Icons.Filled.Speed,
                title = "FPS",
                subtitle = tr("Modifica el framerate del juego a tu gusto", "Change the game's frame rate to your liking", "Altere a taxa de quadros do jogo como preferir"),
                items = 1,
                index = 0,
                onClick = onFps,
            )
        }
    }
}

/** Los renderizadores que se pueden elegir en esta plataforma: valor, título y descripción. */
internal fun rendererOptions(desktop: Boolean): List<Triple<String, String, String>> {
    val auto = Triple("auto", tr("Automático", "Automatic", "Automático"), tr("OpenGL, el backend probado. Es lo que se usa por defecto.", "OpenGL, the proven backend. This is the default.", "OpenGL, o backend já comprovado. É o padrão."))
    val opengl = Triple("opengl", "OpenGL", tr("Fuerza el backend clásico en todas las plataformas.", "Forces the classic backend on all platforms.", "Força o backend clássico em todas as plataformas."))
    return if (desktop) {
        listOf(
            auto,
            opengl,
            Triple("dx12", "DirectX 12", tr("wgpu sobre Direct3D 12. El más rápido en Windows modernos.", "wgpu on Direct3D 12. The fastest on modern Windows.", "wgpu sobre Direct3D 12. O mais rápido em Windows modernos.")),
            Triple("vulkan", "Vulkan", tr("wgpu sobre Vulkan. Buen rendimiento en Windows y Linux.", "wgpu on Vulkan. Good performance on Windows and Linux.", "wgpu sobre Vulkan. Bom desempenho no Windows e no Linux.")),
            Triple("gl", tr("OpenGL por wgpu", "OpenGL via wgpu", "OpenGL via wgpu"), tr("wgpu sobre OpenGL. Útil si fallan DX12 y Vulkan.", "wgpu on OpenGL. Useful if DX12 and Vulkan fail.", "wgpu sobre OpenGL. Útil se DX12 e Vulkan falharem.")),
            Triple("wgpu", tr("wgpu automático", "Automatic wgpu", "wgpu automático"), tr("Deja que wgpu elija la mejor API disponible.", "Lets wgpu pick the best available API.", "Deixa o wgpu escolher a melhor API disponível.")),
        )
    } else {
        listOf(
            auto,
            opengl,
            Triple("vulkan", gpuBackendLabel(), tr("Backend wgpu. Experimental; puede ir más fino en móviles modernos.", "wgpu backend. Experimental; may run smoother on modern phones.", "Backend wgpu. Experimental; pode rodar melhor em celulares modernos.")),
        )
    }
}

/** Un móvil en horizontal con la imagen del juego: ocupando toda la pantalla o con bandas a los lados. */
@Composable
internal fun DisplayPreview(fill: Boolean) {
    val accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().aspectRatio(2.6f).clip(RoundedCornerShape(16.dp))) {
        val w = size.width
        val h = size.height
        drawRect(Brush.linearGradient(listOf(PreviewTop, PreviewBottom)))
        val screen = Size(w * 0.62f, h * 0.78f)
        val origin = Offset((w - screen.width) / 2f, (h - screen.height) / 2f)
        drawRoundRect(Color(0xFF05060A), origin, screen, CornerRadius(h * 0.08f))
        val game = if (fill) screen else Size(screen.height * 4f / 3f, screen.height)
        val gameOrigin = Offset(origin.x + (screen.width - game.width) / 2f, origin.y)
        val picture = Path().apply { addRoundRect(RoundRect(gameOrigin.x, gameOrigin.y, gameOrigin.x + game.width, gameOrigin.y + game.height, CornerRadius(h * 0.06f))) }
        clipPath(picture) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF5AA7E8), Color(0xFF9ED58B)), gameOrigin.y, gameOrigin.y + game.height), gameOrigin, game)
            drawCircle(Color(0xFFFFE27A), game.height * 0.12f, Offset(gameOrigin.x + game.width * 0.78f, gameOrigin.y + game.height * 0.24f))
            drawRect(accent.copy(alpha = 0.85f), Offset(gameOrigin.x + game.width * 0.25f, gameOrigin.y + game.height * 0.52f), Size(game.width * 0.14f, game.height * 0.3f))
            drawRect(Color.White.copy(alpha = 0.8f), Offset(gameOrigin.x + game.width * 0.5f, gameOrigin.y + game.height * 0.6f), Size(game.width * 0.14f, game.height * 0.22f))
        }
    }
}

// =================================================================================================
// Shaders
// =================================================================================================

private const val MAX_ACTIVE_SHADERS = 2

/** 0 escalado y nitidez, 1 pantallas retro, 2 color, 3 efectos, 4 otros (los shaders que añada el jugador). */
private fun shaderCategory(id: String): Int = when (id) {
    "bilinear", "sharp", "scale2x", "scale4x", "sharpen", "mosaic" -> 0
    "crt", "arcade", "scanlines", "lcd", "gb", "gbc", "gba", "vhs", "ntsc", "interlace",
    "phosphor", "amber", "night", "palette8", "dither" -> 1
    "sepia", "grayscale", "noir", "silent", "invert", "poster", "contrast", "vivid", "cold", "warm",
    "vapor", "duo_teal", "duo_sunset", "duo_ice", "duo_forest", "duo_candy", "heat", "solarize",
    "shadows", "moody", "swap_rb", "swap_rotate" -> 2
    "glow", "blur", "outline", "emboss", "halftone", "glitch", "water", "miniature", "cyberpunk", "toxic" -> 3
    else -> 4
}

private fun categoryName(category: Int): String = when (category) {
    0 -> tr("Escalado y nitidez", "Scaling and sharpness", "Escala e nitidez")
    1 -> tr("Pantallas retro", "Retro screens", "Telas retrô")
    2 -> tr("Color", "Colour", "Cor")
    3 -> tr("Efectos", "Effects", "Efeitos")
    else -> tr("Otros", "Other", "Outros")
}

private fun categoryIcon(category: Int): ImageVector = when (category) {
    0 -> Icons.Filled.AspectRatio
    1 -> Icons.Filled.Tv
    2 -> Icons.Filled.Palette
    3 -> Icons.Filled.AutoAwesome
    else -> Icons.Filled.Build
}

private fun ModEntry.shownName(lang: String): String =
    when (lang) { "en" -> nameEn; "pt" -> namePt; else -> "" }.ifBlank { name }

private fun ModEntry.shownDescription(lang: String): String =
    when (lang) { "en" -> descriptionEn; "pt" -> descriptionPt; else -> "" }.ifBlank { description.ifBlank { id } }

/** Shaders: interruptor general, cuáles están activos (máximo 2) y el catálogo por categorías. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShadersScreen(repo: GameStore, settings: SettingsStore, onBack: (() -> Unit)?) {
    val lang = resolveLauncherLanguage(settings.language)
    var revision by remember { mutableStateOf(0) }
    var enabled by remember(revision) { mutableStateOf(repo.modsEnabled()) }
    val mods = remember(revision) { repo.mods() }
    var filter by remember { mutableStateOf(-1) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    val active = mods.filter { it.enabled }
    val categories = mods.map { shaderCategory(it.id) }.distinct().sorted()

    SettingsPage(launcherStrings(settings.language).shadersTitle, onBack ?: {}, snackbar) {
        // Cabecera: interruptor general y estado.
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = scheme.primaryContainer.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, scheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(46.dp).clip(CircleShape).background(scheme.primary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Build, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(26.dp)) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(launcherStrings(settings.language).shadersEnableTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (enabled) launcherStrings(settings.language).shadersEnabledBody else launcherStrings(settings.language).shadersDisabledBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface.copy(alpha = 0.78f),
                        )
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it; repo.setModsEnabled(it); revision++ })
                }
                if (enabled) {
                    Text(
                        tr(
                            "Activos ahora: ${active.size} de ${MAX_ACTIVE_SHADERS}",
                            "On now: ${active.size} of ${MAX_ACTIVE_SHADERS}",
                            "Ativos agora: ${active.size} de ${MAX_ACTIVE_SHADERS}",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.primary,
                    )
                    if (active.isNotEmpty()) {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            active.forEach { mod ->
                                Surface(shape = RoundedCornerShape(50), color = scheme.primary.copy(alpha = 0.2f)) {
                                    Text(
                                        mod.shownName(lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        tr(
                            "Si activas un tercero, se apaga el más antiguo.",
                            "If you turn on a third one, the oldest is turned off.",
                            "Se você ativar um terceiro, o mais antigo é desativado.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurface.copy(alpha = 0.7f),
                    )
                }
            }
        }

        if (!enabled) return@SettingsPage
        if (mods.isEmpty()) {
            Text(launcherStrings(settings.language).shadersNone, color = scheme.onSurfaceVariant)
            return@SettingsPage
        }

        // Filtro por categoría.
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filter == -1,
                onClick = { filter = -1 },
                label = { Text("${tr("Todos", "All", "Todos")} (${mods.size})") },
            )
            categories.forEach { category ->
                FilterChip(
                    selected = filter == category,
                    onClick = { filter = category },
                    label = { Text("${categoryName(category)} (${mods.count { shaderCategory(it.id) == category }})") },
                )
            }
        }

        val shown = mods.filter { filter == -1 || shaderCategory(it.id) == filter }
        val groups = shown.groupBy { shaderCategory(it.id) }.toSortedMap()
        groups.forEach { (category, list) ->
            if (filter == -1) PageTitle(categoryName(category))
            list.forEach { mod ->
                ShaderCard(
                    name = mod.shownName(lang),
                    description = mod.shownDescription(lang),
                    category = category,
                    on = mod.enabled,
                    onToggle = { on ->
                        val turnedOff = repo.setModEnabled(mod, on)
                        revision++
                        if (turnedOff.isNotEmpty()) {
                            val names = turnedOff.joinToString(", ") { it.shownName(lang) }
                            scope.launch {
                                snackbar.showSnackbar(
                                    tr(
                                        "Máximo ${MAX_ACTIVE_SHADERS} shaders a la vez: se desactivó $names.",
                                        "At most ${MAX_ACTIVE_SHADERS} shaders at a time: $names was turned off.",
                                        "No máximo ${MAX_ACTIVE_SHADERS} shaders por vez: $names foi desativado.",
                                    ),
                                )
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ShaderCard(name: String, description: String, category: Int, on: Boolean, onToggle: (Boolean) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val border by animateColorAsState(if (on) scheme.primary else scheme.outlineVariant, tween(180), label = "shader-border")
    val container by animateColorAsState(
        if (on) scheme.primaryContainer.copy(alpha = 0.35f) else scheme.surfaceContainerLow,
        tween(180),
        label = "shader-container",
    )
    Surface(
        onClick = { onToggle(!on) },
        shape = RoundedCornerShape(20.dp),
        color = container,
        contentColor = scheme.onSurface,
        border = BorderStroke(if (on) 2.dp else 1.dp, border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(if (on) scheme.primary.copy(alpha = 0.2f) else scheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(categoryIcon(category), contentDescription = null, tint = if (on) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface.copy(alpha = 0.78f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(checked = on, onCheckedChange = onToggle)
        }
    }
}
