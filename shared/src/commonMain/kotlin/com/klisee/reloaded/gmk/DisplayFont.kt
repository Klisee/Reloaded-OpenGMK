package com.klisee.reloaded.gmk

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.klisee.reloaded.gmk.resources.Res
import com.klisee.reloaded.gmk.resources.pixelify_sans_bold
import com.klisee.reloaded.gmk.resources.pixelify_sans_regular
import com.klisee.reloaded.gmk.resources.inter_black
import org.jetbrains.compose.resources.Font

/**
 * Tipografía de titulares: Inter Black (SIL Open Font License 1.1).
 * Es plana, ancha y con mucho peso, pensada para títulos grandes en mayúsculas.
 */
@Composable
fun reloadedDisplayFont(): FontFamily = FontFamily(Font(Res.font.inter_black, FontWeight.Black))

/**
 * Tipografía del tema Pixel: Pixelify Sans (SIL Open Font License 1.1), una fuente de pixel art
 * que se lee bien en pantallas pequeñas. Lleva dos instancias fijas (normal y negrita) de la fuente variable, que cargan igual en todas las plataformas.
 */
@Composable
fun reloadedPixelFont(): FontFamily = FontFamily(
    Font(Res.font.pixelify_sans_regular, FontWeight.Normal),
    Font(Res.font.pixelify_sans_regular, FontWeight.Medium),
    Font(Res.font.pixelify_sans_bold, FontWeight.SemiBold),
    Font(Res.font.pixelify_sans_bold, FontWeight.Bold),
    Font(Res.font.pixelify_sans_bold, FontWeight.ExtraBold),
)
