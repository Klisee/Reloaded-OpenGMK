package com.klisee.reloaded.gmk

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.hypot

/** Lo que el mando está haciendo ahora mismo: botones pulsados y posición de sticks y gatillos. */
data class PadSnapshot(
    val pressed: Set<Int> = emptySet(),
    val leftX: Float = 0f,
    val leftY: Float = 0f,
    val rightX: Float = 0f,
    val rightY: Float = 0f,
    val leftTrigger: Float = 0f,
    val rightTrigger: Float = 0f,
)

/** Códigos de botón de Android (KeyEvent) que dibuja el mando. */
object PadButton {
    const val A = 96
    const val B = 97
    const val X = 99
    const val Y = 100
    const val L1 = 102
    const val R1 = 103
    const val L2 = 104
    const val R2 = 105
    const val THUMB_L = 106
    const val THUMB_R = 107
    const val START = 108
    const val SELECT = 109
    const val UP = 19
    const val DOWN = 20
    const val LEFT = 21
    const val RIGHT = 22
}

/*
 * El dibujo del mando parte de «Xbox One» de TheHoodieGuy02 (OpenGameArt, CC0 / dominio público):
 * https://opengameart.org/content/8th-gen-console-vector-gamepad-collection
 * Las formas vienen de su SVG (coordenadas 2048 x 2048); aquí solo se recolorean y se animan.
 */
private const val ORIGIN_X = 265f
private const val ORIGIN_Y = 505f
private const val W = 1460f
private const val H = 1080f

private const val BODY = "M1169.5 737.5c45.667,-38.333 83.333,-72.667 129,-111 17.721,-16.292 27.764,-18.325 36,-17 74.333,16 148.667,32 223,48 21.544,7.396 34.369,31.51 47,56 60.416,193.717 127.677,383.857 149,598 5.803,175.234 -49.643,275.848 -158,312 -54.36,-4.982 -121.818,-41.476 -272,-277 -4.5,-7 -11.5,-18.5 -33,-18 -176.565,-2.708 -349.435,-2.708 -525.999,0 -21.501,-0.5 -28.5,11 -33,18 -150.183,235.524 -217.641,272.018 -272.001,277 -108.356,-36.152 -163.803,-136.766 -158,-312 21.324,-214.143 88.585,-404.283 149,-598 12.631,-24.49 25.457,-48.604 47,-56 74.334,-16 148.667,-32 223,-48 8.236,-1.325 18.28,0.708 36,17 45.667,38.333 83.334,72.667 129,111 26.447,18.978 257.553,18.978 284,0z"
private const val BODY_TOP = "M1169.5 737.5c31.073,-26.824 62.146,-53.649 93.219,-80.473 -9.74,-23.509 -19.479,-47.018 -29.219,-70.527 -8,-4.333 -16,-8.667 -24,-13 -122.218,1.91 -241.781,1.91 -363.999,0 -8.001,4.333 -16,8.667 -24,13 -9.74,23.509 -19.48,47.018 -29.22,70.527 31.073,26.824 62.146,53.649 93.219,80.473 30.017,19.994 253.983,19.994 284,0z"
private const val SHOULDER_R = "M1209.5 573.5c152.119,-51.86 134.466,-33.154 287,22 28.5,12.5 44.326,37.262 56.146,60.955 -72.715,-15.652 -145.431,-31.303 -218.146,-46.955 -19.656,-3.415 -46.619,26.113 -71.781,47.527 -9.74,-23.509 -19.479,-47.018 -29.219,-70.527 -8,-4.333 -16,-8.667 -24,-13z"
private const val SHOULDER_L = "M845.501 573.5c-152.12,-51.86 -134.467,-33.154 -287.001,22 -28.5,12.5 -44.325,37.262 -56.146,60.955 72.715,-15.652 145.431,-31.303 218.146,-46.955 19.657,-3.415 46.619,26.113 71.781,47.527 9.74,-23.509 19.48,-47.018 29.22,-70.527 8,-4.333 15.999,-8.667 24,-13z"
private const val TRIGGER_R = "M1408.16 561.291c6.835,-13.267 13.71,-27.035 19.34,-24.791 23.442,-2.47 51.739,13.529 82,37 12.07,15.464 19.594,33.672 25.149,53.071 -7.978,-13.824 -18.397,-24.499 -34.987,-30.019 -23.27,-9.871 -55.968,-19.759 -91.502,-35.261z"
private const val TRIGGER_L = "M646.841 561.291c-6.836,-13.267 -13.71,-27.035 -19.341,-24.791 -23.442,-2.47 -51.738,13.529 -82,37 -12.07,15.464 -19.594,33.672 -25.148,53.071 7.977,-13.824 18.396,-24.499 34.986,-30.019 23.271,-9.871 55.969,-19.759 91.503,-35.261z"
private const val DPAD = "M724.5,1146.5 L802.5,1146.5 L802.5,1224.5 L866.5,1224.5 L866.5,1146.5 L944.5,1146.5 L944.5,1082.5 L866.5,1082.5 L866.5,1004.5 L802.5,1004.5 L802.5,1082.5 L724.5,1082.5Z"
private const val LETTER_A = "M1417.781 958.549l-18.601 0 -3.32 11.451 -13.774 0 19.03 -59 14.715 0 19.086 59 -13.775 0 -3.361 -11.451zm-15.559 -10.539l12.516 0 -6.154 -21.133 -0.249 0 -6.113 21.133z"
private const val LETTER_B = "M1489.708 867l0 -59 20.261 0c7.316,0 13.028,1.355 17.135,4.066 4.108,2.711 6.155,6.749 6.155,12.115 0,2.808 -0.65,5.297 -1.978,7.482 -1.327,2.185 -3.361,3.831 -6.127,4.938 3.458,0.788 6.017,2.365 7.663,4.73 1.645,2.365 2.475,5.089 2.475,8.173 0,5.768 -1.936,10.124 -5.795,13.07 -3.859,2.946 -9.404,4.426 -16.61,4.426l-23.179 0zm13.733 -25.393l0 14.854 9.446 0c2.918,0 5.103,-0.581 6.555,-1.729 1.467,-1.148 2.2,-2.918 2.2,-5.311 0,-2.572 -0.636,-4.522 -1.895,-5.836 -1.245,-1.314 -3.278,-1.978 -6.099,-1.978l-10.207 0zm0 -9.045l6.804 0c3.112,-0.055 5.436,-0.649 6.971,-1.797 1.549,-1.149 2.31,-2.822 2.31,-5.035 0,-2.503 -0.775,-4.329 -2.352,-5.477 -1.562,-1.148 -3.969,-1.715 -7.205,-1.715l-6.528 0 0 14.024z"
private const val LETTER_X = "M1304.189,827.902 L1313.926,808 L1329.72,808 L1312.819,837.251 L1331.02,867 L1314.41,867 L1304.355,846.697 L1294.314,867 L1278.506,867 L1295.85,837.251 L1278.949,808 L1294.633,808Z"
private const val LETTER_Y = "M1407.463,734.766 L1407.712,734.766 L1419.454,709 L1434.335,709 L1414.268,747.254 L1414.268,768 L1400.617,768 L1400.617,746.563 L1380.964,709 L1395.763,709Z"
private const val ICON_VIEW = "M907.028 822.038l25 0 0 9.924 -17.057 0 0 7.076 -7.943 0 0 -17zm7.943 9.924l25.001 0 0 17 -25.001 0 0 -17z"
private const val ICON_MENU = "M1118 826.5l39 0m-39 22l39 0m-39 -11l39 0"

private class PadSpot(val code: Int, val center: Offset, val radius: Float)

private val spots = listOf(
    PadSpot(PadButton.A, Offset(1408.5f, 940.5f), 70f),
    PadSpot(PadButton.B, Offset(1512.5f, 837.5f), 70f),
    PadSpot(PadButton.X, Offset(1304.5f, 837.5f), 70f),
    PadSpot(PadButton.Y, Offset(1408.5f, 738.5f), 70f),
    PadSpot(PadButton.L1, Offset(700f, 590f), 95f),
    PadSpot(PadButton.R1, Offset(1350f, 590f), 95f),
    PadSpot(PadButton.L2, Offset(595f, 575f), 62f),
    PadSpot(PadButton.R2, Offset(1455f, 575f), 62f),
    PadSpot(PadButton.THUMB_L, Offset(653.5f, 837.5f), 112f),
    PadSpot(PadButton.THUMB_R, Offset(1210.5f, 1125.5f), 112f),
    PadSpot(PadButton.SELECT, Offset(923.5f, 835.5f), 55f),
    PadSpot(PadButton.START, Offset(1137.5f, 837.5f), 55f),
    PadSpot(PadButton.UP, Offset(834.5f, 1043f), 42f),
    PadSpot(PadButton.DOWN, Offset(834.5f, 1186f), 42f),
    PadSpot(PadButton.LEFT, Offset(765f, 1114.5f), 42f),
    PadSpot(PadButton.RIGHT, Offset(904f, 1114.5f), 42f),
)

private fun spot(code: Int) = spots.first { it.code == code }

private val faceGreen = Color(0xFF5FD068)
private val faceRed = Color(0xFFFF5A52)
private val faceBlue = Color(0xFF6AA0FF)
private val faceYellow = Color(0xFFFFD84A)

private fun path(d: String): Path = PathParser().parsePathString(d).toPath()

/**
 * Un mando dibujado que se mueve con el real: se iluminan los botones al pulsarlos, los sticks se
 * desplazan y los gatillos se llenan. Tocar un botón dibujado avisa con [onTapButton], para elegirlo
 * sin tener el mando a mano. [highlight] marca los botones que se están esperando o seleccionando.
 */
@Composable
fun GamepadView(
    snapshot: PadSnapshot,
    modifier: Modifier = Modifier,
    highlight: Set<Int> = emptySet(),
    connected: Boolean = true,
    onTapButton: ((Int) -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val tap = rememberUpdatedState(onTapButton)
    val paths = remember {
        object {
            val body = path(BODY)
            val bodyTop = path(BODY_TOP)
            val shoulderR = path(SHOULDER_R)
            val shoulderL = path(SHOULDER_L)
            val triggerR = path(TRIGGER_R)
            val triggerL = path(TRIGGER_L)
            val dpad = path(DPAD)
            val a = path(LETTER_A)
            val b = path(LETTER_B)
            val x = path(LETTER_X)
            val y = path(LETTER_Y)
            val view = path(ICON_VIEW)
            val menu = path(ICON_MENU)
        }
    }
    val alpha = if (connected) 1f else 0.6f
    val bodyColor = scheme.surfaceContainerHighest.copy(alpha = alpha)
    val bodyEdge = scheme.outline.copy(alpha = 0.7f * alpha)
    val dark = scheme.surfaceContainerLowest
    val darker = scheme.surfaceContainerLow
    val active = scheme.primary
    val ring = scheme.tertiary
    val glyph = scheme.onSurfaceVariant

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(W / H)
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    val k = size.width / W
                    val x = pos.x / k + ORIGIN_X
                    val y = pos.y / k + ORIGIN_Y
                    spots
                        .map { it to hypot(x - it.center.x, y - it.center.y) }
                        .filter { (s, dist) -> dist <= s.radius }
                        .minByOrNull { it.second }
                        ?.let { tap.value?.invoke(it.first.code) }
                }
            },
    ) {
        val k = size.width / W
        scale(k, k, pivot = Offset.Zero) {
            translate(-ORIGIN_X, -ORIGIN_Y) {
                fun on(code: Int) = code in snapshot.pressed
                val edge = Stroke(width = 5f)

                // Gatillos y hombreras, detrás del cuerpo.
                val tl = snapshot.leftTrigger.coerceIn(0f, 1f).let { if (on(PadButton.L2)) 1f else it }
                val tr = snapshot.rightTrigger.coerceIn(0f, 1f).let { if (on(PadButton.R2)) 1f else it }
                drawPath(paths.triggerL, darker); drawPath(paths.triggerL, active.copy(alpha = tl)); drawPath(paths.triggerL, bodyEdge, style = edge)
                drawPath(paths.triggerR, darker); drawPath(paths.triggerR, active.copy(alpha = tr)); drawPath(paths.triggerR, bodyEdge, style = edge)
                drawPath(paths.shoulderL, if (on(PadButton.L1)) active else darker); drawPath(paths.shoulderL, bodyEdge, style = edge)
                drawPath(paths.shoulderR, if (on(PadButton.R1)) active else darker); drawPath(paths.shoulderR, bodyEdge, style = edge)

                // Cuerpo.
                drawPath(paths.body, bodyColor)
                drawPath(paths.body, bodyEdge, style = Stroke(width = 7f))
                drawPath(paths.bodyTop, dark)
                drawPath(paths.bodyTop, bodyEdge, style = edge)

                // Cruceta: se ilumina la mitad que se pulsa.
                drawPath(paths.dpad, dark)
                drawPath(paths.dpad, bodyEdge, style = edge)
                if (on(PadButton.UP) || on(PadButton.DOWN) || on(PadButton.LEFT) || on(PadButton.RIGHT)) {
                    val arm = 64f
                    val c = Offset(834.5f, 1114.5f)
                    if (on(PadButton.UP)) drawRect(active, Offset(c.x - 32f, c.y - 110f), androidx.compose.ui.geometry.Size(64f, arm + 14f))
                    if (on(PadButton.DOWN)) drawRect(active, Offset(c.x - 32f, c.y + 110f - arm - 14f), androidx.compose.ui.geometry.Size(64f, arm + 14f))
                    if (on(PadButton.LEFT)) drawRect(active, Offset(c.x - 110f, c.y - 32f), androidx.compose.ui.geometry.Size(arm + 14f, 64f))
                    if (on(PadButton.RIGHT)) drawRect(active, Offset(c.x + 110f - arm - 14f, c.y - 32f), androidx.compose.ui.geometry.Size(arm + 14f, 64f))
                }

                // Sticks: el pomo se desplaza con el stick real.
                stick(Offset(653.5f, 837.5f), snapshot.leftX, snapshot.leftY, on(PadButton.THUMB_L), dark, darker, active, bodyEdge)
                stick(Offset(1210.5f, 1125.5f), snapshot.rightX, snapshot.rightY, on(PadButton.THUMB_R), dark, darker, active, bodyEdge)

                // Vista y Menú.
                round(Offset(923.5f, 835.5f), 37f, on(PadButton.SELECT), dark, active, bodyEdge)
                round(Offset(1137.5f, 837.5f), 37f, on(PadButton.START), dark, active, bodyEdge)
                drawPath(paths.view, if (on(PadButton.SELECT)) scheme.onPrimary else glyph, style = Stroke(width = 4f))
                drawPath(paths.menu, if (on(PadButton.START)) scheme.onPrimary else glyph, style = Stroke(width = 5f))

                // Botones de acción, con los colores de siempre.
                face(Offset(1408.5f, 940.5f), paths.a, faceGreen, on(PadButton.A), dark, bodyEdge)
                face(Offset(1512.5f, 837.5f), paths.b, faceRed, on(PadButton.B), dark, bodyEdge)
                face(Offset(1304.5f, 837.5f), paths.x, faceBlue, on(PadButton.X), dark, bodyEdge)
                face(Offset(1408.5f, 738.5f), paths.y, faceYellow, on(PadButton.Y), dark, bodyEdge)

                // Marcas de selección.
                highlight.forEach { code ->
                    val s = spots.firstOrNull { it.code == code } ?: return@forEach
                    drawCircle(ring, s.radius * 0.8f + 8f, s.center, style = Stroke(width = 9f))
                }
            }
        }
    }
}

private fun DrawScope.stick(c: Offset, x: Float, y: Float, pressed: Boolean, dark: Color, darker: Color, active: Color, edge: Color) {
    drawCircle(dark, 106f, c)
    drawCircle(edge, 106f, c, style = Stroke(5f))
    val knob = Offset(c.x + x.coerceIn(-1f, 1f) * 34f, c.y + y.coerceIn(-1f, 1f) * 34f)
    drawCircle(if (pressed) active else darker, 76f, knob)
    drawCircle(edge, 76f, knob, style = Stroke(5f))
    drawCircle(edge.copy(alpha = 0.5f), 44f, knob, style = Stroke(4f))
}

private fun DrawScope.round(c: Offset, r: Float, pressed: Boolean, dark: Color, active: Color, edge: Color) {
    drawCircle(if (pressed) active else dark, r, c)
    drawCircle(edge, r, c, style = Stroke(4f))
}

private fun DrawScope.face(c: Offset, letter: Path, color: Color, pressed: Boolean, dark: Color, edge: Color) {
    if (pressed) drawCircle(color.copy(alpha = 0.35f), 70f, c)
    drawCircle(if (pressed) color else dark, 50f, c)
    drawCircle(if (pressed) color else edge, 50f, c, style = Stroke(5f))
    drawPath(letter, if (pressed) Color(0xFF14101A) else color)
}
