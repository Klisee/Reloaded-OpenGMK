package com.klisee.reloaded.gmk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Dónde se descarga Reloaded Online, la versión con online cooperativo que mantiene Zibelan. */
const val ZIBELAN_ONLINE_URL = "https://reloadedonline.duckdns.org/"

/**
 * La versión del juego que el launcher da por actual. Mientras la instalada sea anterior, se avisa
 * y el botón de importar pasa a decir «Importar y Actualizar».
 */
object GameVersions {
    const val CURRENT = "1.9.3"

    /** «1.9.2.2» → [1, 9, 2, 2]; `null` si no es una versión con números separados por puntos. */
    internal fun parse(version: String?): List<Int>? {
        val parts = version?.trim()?.split('.') ?: return null
        if (parts.size < 2) return null
        return parts.map { it.toIntOrNull() ?: return null }
    }

    /** Compara dos versiones rellenando con ceros: 1.9.3 == 1.9.3.0, y 1.9.3.1 > 1.9.3. */
    internal fun compare(a: List<Int>, b: List<Int>): Int {
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }

    /**
     * `true` solo si hay una versión instalada y es anterior a la actual. Una igual o superior
     * (1.9.3, 1.9.3.1, 1.9.4…) no avisa, y una versión que no se pudo leer tampoco: sin saber cuál
     * es, no se puede decir que esté desactualizada.
     */
    fun isOutdated(installed: String?): Boolean {
        val have = parse(installed) ?: return false
        return compare(have, parse(CURRENT)!!) < 0
    }
}

/**
 * Aviso de que hay una versión nueva del juego: una cápsula pequeña, suelta encima de la tarjeta
 * principal. Toda ella es el botón de descarga, para no meter otro botón dentro.
 */
@Composable
fun UpdateGameBanner(
    strings: LauncherStrings,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val accent = scheme.tertiary
    Surface(
        onClick = onDownload,
        shape = RoundedCornerShape(28.dp),
        color = scheme.tertiaryContainer.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth().semantics { role = Role.Button },
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.SystemUpdateAlt, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    strings.updateBannerTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    fontWeight = FontWeight.Bold,
                    color = scheme.onTertiaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    strings.updateBannerBody,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                    color = scheme.onTertiaryContainer.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.Download, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * Promoción de Reloaded Online, de Zibelan. Reloaded OpenGMK no incluye online: esto manda a quien
 * lo quiera a la versión que sí lo tiene. Es una cápsula pequeña y pulsable que sustituye a la
 * antigua fila «Reloaded Online».
 */
@Composable
fun ZibelanOnlinePromo(
    strings: LauncherStrings,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(24.dp),
        color = scheme.surface.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.14f)),
        modifier = modifier.fillMaxWidth().semantics { role = Role.Button },
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Language, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        strings.onlinePromoTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        strings.onlinePromoTag,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    strings.onlinePromoBody,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                    color = contentColor.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    ZIBELAN_ONLINE_URL.removePrefix("https://").trimEnd('/'),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = scheme.primary.copy(alpha = 0.85f),
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
