package com.klisee.reloaded.gmk

import androidx.compose.runtime.Composable

/**
 * Intercepta el gesto o el botón de atrás del sistema mientras `enabled` sea verdadero. En
 * Android evita que atrás cierre la app estando dentro de una pantalla secundaria; en escritorio
 * e iOS no hay gesto de atrás del sistema y no hace nada.
 */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
