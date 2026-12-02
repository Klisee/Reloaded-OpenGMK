package com.klisee.reloaded.gmk

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** Verdadero dentro del tema Pixel: ahí los iconos de Material se cambian por iconos de pixel art. */
internal val LocalPixelIcons = staticCompositionLocalOf { false }

/**
 * Sustituye a `androidx.compose.material3.Icon` en toda la app. Con el tema Pixel dibuja el icono
 * de pixel art equivalente; con los demás temas, el de Material de siempre.
 */
@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    // Los iconos de Material se llaman «Filled.Settings» o «AutoMirrored.Filled.ArrowBack».
    val shown = if (LocalPixelIcons.current) {
        PixelIcons.forMaterial(imageVector.name.substringAfterLast('.')) ?: imageVector
    } else {
        imageVector
    }
    androidx.compose.material3.Icon(shown, contentDescription, modifier, tint)
}
