package com.klisee.reloaded.gmk

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val LocalLiquidGlass = staticCompositionLocalOf { false }

/** Verdadero con el tema Pixel (morado, fuente Pixelify Sans e iconos de pixel art). */
val LocalPixelTheme = staticCompositionLocalOf { false }

private val ReloadedShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(44.dp),
)

@Composable
fun ReloadedTheme(
    theme: String = "material",
    darkMode: String = "auto",
    fontFamily: FontFamily = FontFamily.SansSerif,
    colorSchemeOverride: ColorScheme? = null,
    shapesOverride: Shapes? = null,
    content: @Composable () -> Unit,
) {
    val pixel = theme == "pixel"
    // Con el tema Pixel la tipografía es siempre Pixelify Sans, con los títulos más gruesos.
    val family = if (pixel) reloadedPixelFont() else fontFamily
    val base = Typography()
    val typography = remember(family, pixel) {
        val fontFamily = family
        fun TextStyle.titled() = if (pixel) copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold) else copy(fontFamily = fontFamily)
        Typography(
            displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
            displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
            displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
            headlineLarge = base.headlineLarge.titled(),
            headlineMedium = base.headlineMedium.titled(),
            headlineSmall = base.headlineSmall.titled(),
            titleLarge = base.titleLarge.titled(),
            titleMedium = base.titleMedium.titled(),
            titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
            bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
            labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
            labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
            labelSmall = base.labelSmall.copy(fontFamily = fontFamily),
        )
    }
    val liquid = theme == "liquid"
    // El modo claro/oscuro es un ajuste propio y no depende del estilo visual elegido.
    // El orden importa: "auto" consulta primero la detección nativa de la plataforma, porque
    // `isSystemInDarkTheme()` de Compose no lee el tema de Windows en escritorio y devuelve
    // siempre claro. Solo si la plataforma no sabe (null) se usa el de Compose.
    val dark = when (darkMode) {
        "light" -> false
        "dark" -> true
        else -> systemPrefersDark() ?: isSystemInDarkTheme()
    }
    // El tema Pixel lleva su propia paleta y formas: el escritorio no las pisa con los colores del sistema.
    val scheme = if (pixel) pixelScheme(dark) else colorSchemeOverride ?: if (liquid) liquidGlassScheme(dark) else platformColorScheme(dark)
    CompositionLocalProvider(LocalLiquidGlass provides liquid, LocalPixelTheme provides pixel, LocalPixelIcons provides pixel, LocalPixelDark provides dark) {
        MaterialTheme(
            colorScheme = scheme,
            shapes = if (pixel) PixelShapes else shapesOverride ?: ReloadedShapes,
            typography = typography,
        ) {
            // El anillo de foco permite seguir qué elemento está seleccionado al usar el mando.
            CompositionLocalProvider(
                androidx.compose.foundation.LocalIndication provides FocusRingIndication(scheme.tertiary),
                content = content,
            )
        }
    }
}

/** Si el tema Pixel está en oscuro: lo lee el fondo degradado y las vistas previas. */
val LocalPixelDark = staticCompositionLocalOf { true }

/** Formas del tema Pixel: más redondeadas y rotundas, con el aire de Material Expressive. */
private val PixelShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(28.dp),
    large = RoundedCornerShape(36.dp),
    extraLarge = RoundedCornerShape(48.dp),
)

/**
 * Paleta del tema Pixel, sacada de los morados de la app oficial: tarjetas `#392846`, filas
 * `#1F112C`, botones `#67447E` y un fondo que baja de `#230540` a casi negro.
 */
private fun pixelScheme(dark: Boolean): ColorScheme = if (dark) {
    darkColorScheme(
        primary = Color(0xFFC9A0E6),
        onPrimary = Color(0xFF2A0F3D),
        primaryContainer = Color(0xFF67447E),
        onPrimaryContainer = Color(0xFFF6E8FF),
        secondary = Color(0xFFCDBFDB),
        onSecondary = Color(0xFF2C2038),
        secondaryContainer = Color(0xFF392846),
        onSecondaryContainer = Color(0xFFEBDDF6),
        tertiary = Color(0xFF76E085),
        onTertiary = Color(0xFF053A10),
        tertiaryContainer = Color(0xFF1B4725),
        onTertiaryContainer = Color(0xFFCFF7D6),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        // El fondo lo pinta el degradado de PixelBackground: aquí queda transparente.
        background = Color.Transparent,
        onBackground = Color(0xFFEDE3F5),
        surface = Color(0xFF1A0D26),
        onSurface = Color(0xFFEDE3F5),
        surfaceVariant = Color(0xFF392846),
        onSurfaceVariant = Color(0xFFD0C2DC),
        outline = Color(0xFF8E7F9B),
        outlineVariant = Color(0xFF513E5E),
        inverseSurface = Color(0xFFEDE3F5),
        inverseOnSurface = Color(0xFF2B1E38),
        inversePrimary = Color(0xFF67447E),
        scrim = Color.Black,
    ).copy(
        surfaceContainerLowest = Color(0xFF12071C),
        surfaceContainerLow = Color(0xFF1F112C),
        surfaceContainer = Color(0xFF261735),
        surfaceContainerHigh = Color(0xFF2F1F3E),
        surfaceContainerHighest = Color(0xFF392846),
    )
} else {
    lightColorScheme(
        primary = Color(0xFF67447E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFEBD7F7),
        onPrimaryContainer = Color(0xFF2A0F3D),
        secondary = Color(0xFF6F5D80),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE7DDF0),
        onSecondaryContainer = Color(0xFF2C2038),
        tertiary = Color(0xFF1E7A2E),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFC9F0CF),
        onTertiaryContainer = Color(0xFF05250B),
        background = Color.Transparent,
        onBackground = Color(0xFF241730),
        surface = Color(0xFFFBF7FF),
        onSurface = Color(0xFF241730),
        surfaceVariant = Color(0xFFE7DDF0),
        onSurfaceVariant = Color(0xFF4E4058),
        outline = Color(0xFF8A7B96),
        outlineVariant = Color(0xFFD3C6DD),
        inverseSurface = Color(0xFF392846),
        inverseOnSurface = Color(0xFFF6E8FF),
        inversePrimary = Color(0xFFC9A0E6),
    ).copy(
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF6EFFB),
        surfaceContainer = Color(0xFFF0E7F6),
        surfaceContainerHigh = Color(0xFFEADFF2),
        surfaceContainerHighest = Color(0xFFE3D6EC),
    )
}

/** El fondo degradado del tema Pixel: del morado de arriba al casi negro de abajo. */
@Composable
fun PixelBackground() {
    val dark = LocalPixelDark.current
    val colors = if (dark) {
        listOf(Color(0xFF230540), Color(0xFF0E0019), Color(0xFF000002))
    } else {
        listOf(Color(0xFFF3E9FB), Color(0xFFE9DCF4), Color(0xFFF8F3FC))
    }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colors)))
}

private fun liquidGlassScheme(dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = Color(0xFF0A84FF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0x330A84FF),
        onPrimaryContainer = Color(0xFFEAF4FF),
        secondary = Color(0xFFD6D9DE),
        onSecondary = Color(0xFF111214),
        secondaryContainer = Color(0x33FFFFFF),
        onSecondaryContainer = Color(0xFFF7F8FA),
        tertiary = Color(0xFFE8EAED),
        onTertiary = Color(0xFF111214),
        background = Color.Transparent,
        onBackground = Color(0xFFF7F8FA),
        surface = Color(0x66101012),
        onSurface = Color(0xFFF7F8FA),
        surfaceVariant = Color(0x33FFFFFF),
        onSurfaceVariant = Color(0xFFD6D9DE),
        outline = Color(0x3DFFFFFF),
        outlineVariant = Color(0x1FFFFFFF),
        inverseSurface = Color(0xFFF1F2F4),
        inverseOnSurface = Color(0xFF17181A),
        inversePrimary = Color(0xFF5E6065),
        scrim = Color.Black,
    ).copy(
        surfaceContainerLowest = Color(0xFF09090A),
        surfaceContainerLow = Color(0xFF101012),
        surfaceContainer = Color(0xFF151517),
        surfaceContainerHigh = Color(0xFF1A1B1E),
        surfaceContainerHighest = Color(0xFF202124),
    )
} else {
    lightColorScheme(
        primary = Color(0xFF007AFF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE5F0FF),
        onPrimaryContainer = Color(0xFF003A75),
        secondary = Color(0xFF4A4D53),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0x66FFFFFF),
        onSecondaryContainer = Color(0xFF18191C),
        tertiary = Color(0xFF3A3D43),
        onTertiary = Color(0xFFFFFFFF),
        background = Color.Transparent,
        onBackground = Color(0xFF151619),
        surface = Color(0x66FFFFFF),
        onSurface = Color(0xFF151619),
        surfaceVariant = Color(0x33FFFFFF),
        onSurfaceVariant = Color(0xFF4A4D53),
        outline = Color(0x2E000000),
        outlineVariant = Color(0x16000000),
        inverseSurface = Color(0xFF1B1C1F),
        inverseOnSurface = Color(0xFFF4F5F7),
        inversePrimary = Color(0xFFE1E3E7),
        scrim = Color.Black,
    ).copy(
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7F8),
        surfaceContainer = Color(0xFFF0F1F3),
        surfaceContainerHigh = Color(0xFFE9EAED),
        surfaceContainerHighest = Color(0xFFE2E3E7),
    )
}

@Composable
fun LiquidGlassBackground() {
    val dark = isSystemInDarkTheme()
    val base = if (dark) {
        listOf(Color(0xFF050506), Color(0xFF121315), Color(0xFF1D1E21), Color(0xFF09090A))
    } else {
        listOf(Color(0xFFF8F8F9), Color(0xFFEAEBED), Color(0xFFDCDEE2), Color(0xFFFDFDFD))
    }
    val glow = if (dark) Color.White else Color.Black
    Box(
        modifier = Modifier.fillMaxSize().background(Brush.linearGradient(base)),
    ) {
        Box(
            modifier = Modifier
                .offset(x = (-140).dp, y = (-120).dp)
                .size(520.dp)
                .blur(64.dp)
                .background(
                    Brush.radialGradient(listOf(glow.copy(alpha = if (dark) 0.16f else 0.10f), Color.Transparent)),
                    CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .offset(x = 520.dp, y = 80.dp)
                .size(480.dp)
                .blur(64.dp)
                .background(
                    Brush.radialGradient(listOf(glow.copy(alpha = if (dark) 0.10f else 0.07f), Color.Transparent)),
                    CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .offset(x = 240.dp, y = 520.dp)
                .size(420.dp)
                .blur(56.dp)
                .background(
                    Brush.radialGradient(listOf(glow.copy(alpha = if (dark) 0.07f else 0.05f), Color.Transparent)),
                    CircleShape,
                ),
        )
    }
}
