package com.klisee.reloaded.gmk

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Las dos formas de jugar con la pantalla táctil, como tarjetas con una vista previa de cómo se
 * ven los controles. Se usan al instalar el juego y en Ajustes.
 *
 * Las vistas previas se dibujan con Canvas en vez de ser imágenes: no pesan en el APK, no hay que
 * decodificar nada, escalan sin perder nitidez y salen igual en Android y en escritorio.
 */
@Composable
fun ControlsChoiceCards(
    selected: TouchControls,
    onSelect: (TouchControls) -> Unit,
    modifier: Modifier = Modifier,
    /** Diseño de los controles de Reloaded OpenGMK. Si es nulo no se ofrece la elección. */
    design: TouchDesign? = null,
    onDesign: (TouchDesign) -> Unit = {},
    /** Textos en el idioma elegido. Fuera del onboarding hay que pasarlos: ahí no hay proveedor. */
    t: LauncherStrings = LocalLauncherStrings.current,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ControlsCard(
            kind = TouchControls.DEFAULT,
            title = t.controlsReloadedTitle,
            body = t.controlsReloadedBody,
            selected = selected == TouchControls.DEFAULT,
            onClick = { onSelect(TouchControls.DEFAULT) },
        )
        // Los dos diseños de los controles de Reloaded OpenGMK, justo debajo de ellos.
        if (selected == TouchControls.DEFAULT && design != null) {
            Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ControlsCard(
                    kind = TouchControls.DEFAULT,
                    title = TouchDesign.CLASSIC.title,
                    body = tr(
                        "Botones pixel art de siempre, con su joystick.",
                        "The usual pixel-art buttons, with their joystick.",
                        "Os botões pixel art de sempre, com o seu joystick.",
                    ),
                    selected = design == TouchDesign.CLASSIC,
                    onClick = { onDesign(TouchDesign.CLASSIC) },
                    compact = true,
                )
                ControlsCard(
                    kind = TouchControls.DEFAULT,
                    title = TouchDesign.TRANSPARENT.title,
                    body = tr(
                        "La misma distribución, con botones planos y translúcidos: todos con sprite, más joystick y cruceta propios.",
                        "The same layout, with flat translucent buttons: every one with a sprite, plus their own joystick and D-pad.",
                        "O mesmo layout, com botões planos e translúcidos: todos com sprite, mais joystick e direcional próprios.",
                    ),
                    selected = design == TouchDesign.TRANSPARENT,
                    onClick = { onDesign(TouchDesign.TRANSPARENT) },
                    transparent = true,
                    compact = true,
                )
            }
        }
        ControlsCard(
            kind = TouchControls.OFFICIAL,
            title = t.controlsOfficialTitle,
            body = t.controlsOfficialBody,
            selected = selected == TouchControls.OFFICIAL,
            onClick = { onSelect(TouchControls.OFFICIAL) },
        )
    }
}

@Composable
private fun ControlsCard(
    kind: TouchControls,
    title: String,
    body: String,
    selected: Boolean,
    onClick: () -> Unit,
    transparent: Boolean = false,
    compact: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val border by animateColorAsState(
        if (selected) scheme.primary else scheme.outlineVariant,
        animationSpec = tween(180),
        label = "controls-card-border",
    )
    val container by animateColorAsState(
        if (selected) scheme.primaryContainer.copy(alpha = 0.35f) else scheme.surfaceContainerLow,
        animationSpec = tween(180),
        label = "controls-card-container",
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = container,
        // El color del contenido se fija a mano: con un fondo translúcido Material no sabe cuál
        // le corresponde y el texto salía negro sobre la tarjeta seleccionada.
        contentColor = scheme.onSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            },
    ) {
        Column(Modifier.padding(12.dp)) {
            ControlsPreview(kind, Modifier.fillMaxWidth(), transparent)
            Spacer(Modifier.size(12.dp))
            Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface.copy(alpha = 0.78f),
                    )
                }
                Spacer(Modifier.width(12.dp))
                SelectionMark(selected)
            }
        }
    }
}

@Composable
internal fun SelectionMark(selected: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (selected) scheme.primary else Color.Transparent, tween(180), label = "mark-fill")
    val edge by animateColorAsState(if (selected) scheme.primary else scheme.outline, tween(180), label = "mark-edge")
    Box(
        Modifier.size(26.dp).clip(CircleShape).background(fill),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(26.dp)) { drawCircle(edge, radius = size.minDimension / 2f - 1.5f, style = Stroke(3f)) }
        if (selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(16.dp))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Vista previa: solo la interfaz de cada modo, sobre un fondo neutro.
//
// Todo se dibuja en coordenadas de diseño (2000 x 900) y se escala al ancho disponible. Las
// posiciones de los controles son las de las capturas reales de cada modo.
// ---------------------------------------------------------------------------------------------

private const val DESIGN_W = 2000f
private const val DESIGN_H = 900f

@Composable
private fun ControlsPreview(kind: TouchControls, modifier: Modifier = Modifier, transparent: Boolean = false) {
    Canvas(modifier.aspectRatio(DESIGN_W / DESIGN_H)) {
        val s = size.width / DESIGN_W
        withTransform({ scale(s, s, pivot = Offset.Zero) }) { drawPreview(kind, transparent) }
    }
}

private fun DrawScope.box(x: Float, y: Float, w: Float, h: Float, color: Color, r: Float = 0f, alpha: Float = 1f) =
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r, r), alpha = alpha)

private fun DrawScope.disc(cx: Float, cy: Float, radius: Float, color: Color, alpha: Float = 1f) =
    drawCircle(color, radius, Offset(cx, cy), alpha = alpha)

private fun DrawScope.seg(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float, alpha: Float = 1f) =
    drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = width, cap = StrokeCap.Round, alpha = alpha)

private fun DrawScope.poly(color: Color, width: Float, vararg points: Float, alpha: Float = 1f) {
    val path = Path().apply {
        moveTo(points[0], points[1])
        for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
    }
    drawPath(path, color, alpha = alpha, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private val BackdropTop = Color(0xFF262B3B)
private val BackdropBottom = Color(0xFF10121A)

private fun DrawScope.drawPreview(kind: TouchControls, transparent: Boolean = false) {
    val shape = Path().apply { addRoundRect(RoundRect(0f, 0f, DESIGN_W, DESIGN_H, CornerRadius(56f, 56f))) }
    clipPath(shape) {
        // Fondo neutro y oscuro: deja que los controles sean lo único con color.
        drawRect(
            Brush.linearGradient(listOf(BackdropTop, BackdropBottom), Offset.Zero, Offset(DESIGN_W, DESIGN_H)),
            size = Size(DESIGN_W, DESIGN_H),
        )
        // Rejilla de puntos, apenas visible, para dar textura sin competir con la interfaz.
        val dots = ArrayList<Offset>()
        var gy = 25f
        while (gy < DESIGN_H) {
            var gx = 25f
            while (gx < DESIGN_W) { dots.add(Offset(gx, gy)); gx += 50f }
            gy += 50f
        }
        drawPoints(dots, PointMode.Points, Color.White, strokeWidth = 5f, cap = StrokeCap.Round, alpha = 0.07f)
        drawViewport()
        when (kind) {
            TouchControls.DEFAULT -> if (transparent) drawTransparentControls() else drawReloadedControls()
            TouchControls.OFFICIAL -> drawOfficialControls()
        }
    }
    drawRoundRect(
        Color.White,
        size = Size(DESIGN_W, DESIGN_H),
        cornerRadius = CornerRadius(56f, 56f),
        style = Stroke(4f),
        alpha = 0.12f,
    )
}

/** El área donde se ve el juego, sin su contenido: un marco con el emblema de una Poké Ball. */
private fun DrawScope.drawViewport() {
    val x = 400f
    val w = 1500f
    val h = 660f
    drawRoundRect(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.11f), Color.White.copy(alpha = 0.03f)), 0f, h),
        Offset(x, 0f),
        Size(w, h),
        CornerRadius(10f, 10f),
    )
    drawRoundRect(Color.White, Offset(x, 0f), Size(w, h), CornerRadius(10f, 10f), style = Stroke(3f), alpha = 0.16f)
    val cx = x + w / 2f
    val cy = h / 2f + 10f
    drawCircle(Color.White, 150f, Offset(cx, cy), alpha = 0.09f, style = Stroke(12f))
    seg(cx - 150f, cy, cx - 48f, cy, Color.White, 12f, 0.09f)
    seg(cx + 48f, cy, cx + 150f, cy, Color.White, 12f, 0.09f)
    drawCircle(Color.White, 46f, Offset(cx, cy), alpha = 0.09f, style = Stroke(12f))
}

// --- Controles de Reloaded OpenGMK ----------------------------------------------------------

private val PadFill = Color(0xFF3B3F46)
private val PadEdge = Color(0xFF7A7F8A)
private val Cyan = Color(0xFF38E8D0)

private fun DrawScope.pad(x: Float, y: Float, w: Float, h: Float, fill: Color = PadFill, alpha: Float = 0.82f) {
    box(x, y, w, h, fill, 20f, alpha)
    drawRoundRect(PadEdge, Offset(x, y), Size(w, h), CornerRadius(20f, 20f), style = Stroke(5f), alpha = alpha)
}

private fun DrawScope.drawReloadedControls() {
    // Joystick de la izquierda.
    box(90f, 445f, 360f, 365f, Color.Black, 18f, 0.55f)
    drawRoundRect(Color(0xFF8A8E98), Offset(90f, 445f), Size(360f, 365f), CornerRadius(18f, 18f), style = Stroke(7f), alpha = 0.7f)
    box(200f, 565f, 140f, 140f, Color(0xFF2A2C32), 8f, 0.95f)
    drawRoundRect(Color(0xFF6A6E78), Offset(200f, 565f), Size(140f, 140f), CornerRadius(8f, 8f), style = Stroke(5f), alpha = 0.9f)

    // Botón del fantasma.
    pad(525f, 612f, 150f, 140f, Color(0xFF4A3F66))
    poly(Color(0xFFE8362C), 14f, 553f, 650f, 590f, 668f, 600f, 686f, alpha = 1f)
    poly(Color(0xFFE8362C), 14f, 647f, 650f, 610f, 668f, 600f, 686f, alpha = 1f)
    poly(Color.White, 8f, 548f, 700f, 568f, 722f, 585f, 704f, 600f, 722f, 615f, 704f, 632f, 722f, 652f, 700f)

    // Salir y pausa.
    pad(765f, 783f, 70f, 67f)
    poly(Color(0xFFE6E8EE), 7f, 815f, 805f, 790f, 805f, 790f, 828f, 815f, 828f)
    poly(Color(0xFFE6E8EE), 7f, 800f, 816f, 826f, 816f)
    pad(958f, 812f, 85f, 78f)
    box(985f, 830f, 10f, 42f, Color(0xFFE6E8EE), 3f)
    box(1006f, 830f, 10f, 42f, Color(0xFFE6E8EE), 3f)

    // Teléfono y huellas.
    pad(1245f, 600f, 90f, 90f)
    box(1272f, 615f, 36f, 60f, Color(0xFF1B2A30), 6f)
    box(1277f, 622f, 26f, 40f, Color(0xFF35D8C2), 3f)
    pad(1248f, 762f, 84f, 78f)
    box(1272f, 790f, 36f, 38f, Color(0xFF16171B), 16f)
    disc(1279f, 780f, 6f, Color(0xFF16171B))
    disc(1292f, 776f, 6f, Color(0xFF16171B))
    disc(1305f, 780f, 6f, Color(0xFF16171B))

    // Botones de acción.
    pad(1690f, 432f, 105f, 125f, Color(0xFF4B473A))
    poly(Cyan, 16f, 1712f, 470f, 1742f, 520f, 1772f, 470f)
    pad(1530f, 575f, 128f, 105f, Color(0xFF3F4A44))
    drawArc(Cyan, 40f, 280f, false, Offset(1556f, 598f), Size(72f, 62f), style = Stroke(16f, cap = StrokeCap.Round))
    pad(1805f, 570f, 120f, 115f, Color(0xFF30443F))
    seg(1835f, 598f, 1895f, 656f, Cyan, 16f)
    seg(1895f, 598f, 1835f, 656f, Cyan, 16f)
    pad(1675f, 715f, 110f, 105f, Color(0xFF1F3A3C))
    poly(Color(0xFF16A89B), 16f, 1702f, 742f, 1758f, 742f, 1702f, 794f, 1758f, 794f)

    // Atajos de arriba, seguidos y sin huecos, en el orden de la versión de Android:
    // PKM, O, M, E, chat, L y P. Cada uno cae donde cae en el juego (0.300 + 0.072 * n).
    val tops = floatArrayOf(558f, 702f, 846f, 990f, 1134f, 1278f, 1422f)
    for ((i, left) in tops.withIndex()) {
        pad(left, 8f, 85f, 85f, Color(0xFF45413A), 0.62f)
        val cx = left + 42f
        when (i) {
            0 -> { disc(cx, 50f, 22f, Color(0xFFEFEFEF), 0.95f); box(cx - 22f, 48f, 44f, 4f, Color(0xFF2A2A2A)); disc(cx, 50f, 7f, Color(0xFFD6362C)) }
            1 -> { box(cx - 17f, 30f, 11f, 40f, Color(0xFFB77A3C), 3f); box(cx + 6f, 30f, 11f, 40f, Color(0xFFB77A3C), 3f) }
            2 -> { box(cx - 28f, 28f, 56f, 44f, Color(0xFFD7C48A), 5f); box(cx - 20f, 36f, 18f, 14f, Color(0xFF6BBF59), 3f) }
            3 -> { box(cx - 22f, 26f, 44f, 48f, Color(0xFF7F8A96), 6f); box(cx - 4f, 34f, 8f, 20f, Color(0xFFD6362C), 3f); disc(cx, 62f, 4f, Color(0xFFD6362C)) }
            4 -> {
                // Burbuja de chat: globo redondeado, cola abajo a la izquierda y tres puntos.
                box(cx - 26f, 26f, 52f, 36f, Color(0xFF8FD7C9), 12f)
                poly(Color(0xFF8FD7C9), 8f, cx - 14f, 58f, cx - 20f, 74f, cx - 2f, 60f)
                for (dot in -1..1) disc(cx + dot * 13f, 44f, 4.5f, Color(0xFF27413C))
            }
            5 -> { drawCircle(Color(0xFFDDE3EA), 16f, Offset(cx - 4f, 46f), style = Stroke(7f)); seg(cx + 8f, 58f, cx + 24f, 74f, Color(0xFFDDE3EA), 8f) }
            else -> { disc(cx, 44f, 17f, Color(0xFFFFE1C4)); box(cx - 20f, 56f, 40f, 20f, Color(0xFF8A98B8), 8f); box(cx - 18f, 26f, 36f, 12f, Color(0xFF6B4A33), 6f) }
        }
    }
}

// --- Diseño Transparente: botones planos y translúcidos ----------------------------------------

private val FlatFill = Color(0xFF3A3D45)
private val FlatGlyph = Color(0xFFF2F2F5)

private fun DrawScope.flat(x: Float, y: Float, size: Float) = box(x, y, size, size, FlatFill, size * 0.22f, 0.78f)

private fun DrawScope.drawTransparentControls() {
    // La misma distribución que el Clásico, con botones planos y translúcidos.
    // Joystick circular.
    disc(270f, 628f, 182f, FlatFill, 0.62f)
    disc(270f, 628f, 64f, Color(0xFF8A8D96), 0.9f)

    // Botón del fantasma.
    flat(525f, 612f, 140f)
    poly(Color(0xFFE8362C), 12f, 553f, 650f, 590f, 668f, 600f, 686f)
    poly(Color(0xFFE8362C), 12f, 637f, 650f, 610f, 668f, 600f, 686f)
    poly(FlatGlyph, 7f, 548f, 700f, 568f, 722f, 585f, 704f, 600f, 722f, 615f, 704f, 632f, 722f, 652f, 700f)

    // Salir y pausa.
    flat(765f, 780f, 74f)
    poly(FlatGlyph, 7f, 815f, 805f, 790f, 805f, 790f, 828f, 815f, 828f)
    flat(955f, 805f, 88f)
    box(985f, 825f, 10f, 44f, FlatGlyph, 3f)
    box(1006f, 825f, 10f, 44f, FlatGlyph, 3f)

    // Teléfono y huellas.
    flat(1245f, 598f, 92f)
    box(1272f, 614f, 38f, 60f, FlatGlyph, 6f)
    flat(1248f, 762f, 86f)
    box(1272f, 790f, 36f, 38f, FlatGlyph, 16f)
    disc(1279f, 780f, 6f, FlatGlyph); disc(1292f, 776f, 6f, FlatGlyph); disc(1305f, 780f, 6f, FlatGlyph)

    // Botones de acción: V arriba, C a la izquierda, X a la derecha y Z abajo.
    flat(1690f, 440f, 125f); poly(FlatGlyph, 14f, 1722f, 475f, 1752f, 525f, 1782f, 475f)
    flat(1535f, 575f, 118f); poly(FlatGlyph, 14f, 1625f, 605f, 1572f, 605f, 1572f, 640f, 1625f, 640f)
    flat(1805f, 570f, 118f); seg(1835f, 598f, 1895f, 656f, FlatGlyph, 14f); seg(1895f, 598f, 1835f, 656f, FlatGlyph, 14f)
    flat(1678f, 715f, 112f); poly(FlatGlyph, 14f, 1702f, 742f, 1762f, 742f, 1702f, 792f, 1762f, 792f)

    // Atajos de arriba: PKM, O, M, E, chat, L y P.
    for (i in 0 until 7) {
        val left = 558f + i * 144f
        flat(left, 8f, 85f)
        val cx = left + 42f
        when (i) {
            0 -> { drawCircle(FlatGlyph, 20f, Offset(cx, 50f), style = Stroke(6f)); disc(cx, 50f, 6f, FlatGlyph) }
            1 -> { box(cx - 17f, 30f, 11f, 40f, FlatGlyph, 3f); box(cx + 6f, 30f, 11f, 40f, FlatGlyph, 3f) }
            2 -> { box(cx - 26f, 28f, 52f, 44f, FlatGlyph, 5f); seg(cx - 8f, 36f, cx - 8f, 64f, FlatFill, 3f); seg(cx + 8f, 36f, cx + 8f, 64f, FlatFill, 3f) }
            3 -> { box(cx - 15f, 24f, 30f, 50f, FlatGlyph, 6f); disc(cx, 62f, 3.5f, FlatFill) }
            4 -> { box(cx - 25f, 26f, 50f, 34f, FlatGlyph, 12f); for (d in -1..1) disc(cx + d * 12f, 43f, 3.6f, FlatFill) }
            5 -> { drawCircle(FlatGlyph, 15f, Offset(cx - 4f, 46f), style = Stroke(6f)); seg(cx + 8f, 58f, cx + 24f, 74f, FlatGlyph, 7f) }
            else -> { disc(cx, 40f, 14f, FlatGlyph); box(cx - 19f, 56f, 38f, 18f, FlatGlyph, 8f) }
        }
    }
}

// --- Controles oficiales ---------------------------------------------------------------------

private val PanelFill = Color(0xFF17191D)
private val PanelEdge = Color(0xFF50545D)
private val ArrowGrey = Color(0xFF8E8E96)

private fun DrawScope.panel(x: Float, y: Float, w: Float, h: Float, alpha: Float) {
    box(x, y, w, h, PanelFill, 4f, 0.92f * alpha)
    drawRoundRect(PanelEdge, Offset(x, y), Size(w, h), CornerRadius(4f, 4f), style = Stroke(3f), alpha = alpha)
}

private fun DrawScope.chevron(cx: Float, cy: Float, direction: Int, alpha: Float, size: Float = 46f) {
    // direction: 0 arriba, 1 abajo, 2 izquierda, 3 derecha
    val d = size
    when (direction) {
        0 -> poly(ArrowGrey, 16f, cx - d, cy + d * 0.45f, cx, cy - d * 0.45f, cx + d, cy + d * 0.45f, alpha = alpha)
        1 -> poly(ArrowGrey, 16f, cx - d, cy - d * 0.45f, cx, cy + d * 0.45f, cx + d, cy - d * 0.45f, alpha = alpha)
        2 -> poly(ArrowGrey, 16f, cx + d * 0.45f, cy - d, cx - d * 0.45f, cy, cx + d * 0.45f, cy + d, alpha = alpha)
        else -> poly(ArrowGrey, 16f, cx - d * 0.45f, cy - d, cx + d * 0.45f, cy, cx - d * 0.45f, cy + d, alpha = alpha)
    }
}

private fun DrawScope.drawOfficialColumn(x: Float, w: Float, alpha: Float, left: Boolean) {
    panel(x, 87f, w, 73f, alpha)
    chevron(x + w / 2f, 125f, 0, alpha)
    panel(x, 165f, w, 150f, alpha)
    if (left) {
        // Panel del equipo: una fila por Pokémon con su barra.
        for (row in 0..2) {
            val top = 185f + row * 38f
            box(x + 22f, top, 38f, 26f, Color(if (row == 0) 0xFFD6362C else 0xFF4A5A4A), 3f, alpha)
            box(x + 70f, top + 3f, 100f, 6f, Color(0xFF4CAF50), 2f, alpha)
            box(x + 70f, top + 15f, 70f, 6f, Color(0xFFB0A04A), 2f, alpha)
        }
    } else {
        for (row in 0..2) box(x + 40f, 195f + row * 34f, w - 100f, 7f, Color(0xFFB8B4A8), 3f, alpha)
    }
    panel(x, 320f, w, 150f, alpha)
    if (left) {
        disc(x + w / 2f, 395f, 56f, Color(0xFFB02A2A), alpha)
        disc(x + w / 2f, 395f, 36f, Color(0xFFE6E6EA), alpha)
        disc(x + w / 2f, 395f, 14f, Color(0xFF30343A), alpha)
    } else {
        disc(x + w / 2f, 395f, 48f, Color(0xFFD97A8C), alpha * 0.9f)
        disc(x + w / 2f, 395f, 24f, Color(0xFFF1B6C0), alpha * 0.9f)
    }
    panel(x, 475f, w, 70f, alpha)
    chevron(x + w / 2f, 510f, 1, alpha)
}

private fun DrawScope.drawOfficialControls() {
    // Columna de la izquierda y flecha lateral.
    drawOfficialColumn(25f, 200f, 1f, left = true)
    panel(232f, 242f, 98f, 156f, 1f)
    chevron(281f, 320f, 2, 1f)

    // Joystick: aro punteado y bola.
    drawCircle(
        Color(0xFFD8D8DE),
        142f,
        Offset(280f, 688f),
        alpha = 0.75f,
        style = Stroke(5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f))),
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF6A6A6E), Color(0xFF2A2A2E), Color(0xFF0E0E10)),
            center = Offset(262f, 668f),
            radius = 110f,
        ),
        radius = 92f,
        center = Offset(280f, 688f),
    )

    // Columna de la derecha, más tenue, y su flecha lateral.
    drawOfficialColumn(1778f, 197f, 0.55f, left = false)
    panel(1675f, 243f, 90f, 153f, 0.55f)
    chevron(1720f, 320f, 3, 0.55f)

    // Botas de correr.
    box(1620f, 612f, 196f, 156f, Color(0xFF1B1920), 6f, 0.85f)
    drawRoundRect(Color(0xFF5A5662), Offset(1620f, 612f), Size(196f, 156f), CornerRadius(6f, 6f), style = Stroke(3f), alpha = 0.9f)
    box(1668f, 630f, 34f, 100f, Color(0xFF6B2F7F), 12f)
    box(1736f, 630f, 34f, 100f, Color(0xFF6B2F7F), 12f)
    disc(1685f, 740f, 17f, Color(0xFF3F1B50))
    disc(1753f, 740f, 17f, Color(0xFF3F1B50))
}
