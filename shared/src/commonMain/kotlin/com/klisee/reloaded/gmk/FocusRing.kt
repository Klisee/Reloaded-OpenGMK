package com.klisee.reloaded.gmk

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.ripple
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Indicación de toque que añade un anillo visible al elemento que tiene el foco. Sin él, al navegar
 * con el mando o el teclado no se veía cuál era el elemento seleccionado. Conserva el efecto
 * de ondulación de siempre: solo dibuja el anillo encima.
 */
class FocusRingIndication(private val ringColor: Color) : IndicationNodeFactory {
    private val base = ripple()

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        FocusRingNode(interactionSource, base.create(interactionSource), ringColor)

    override fun equals(other: Any?) = other is FocusRingIndication && other.ringColor == ringColor
    override fun hashCode() = ringColor.hashCode()
}

private class FocusRingNode(
    private val source: InteractionSource,
    rippleNode: DelegatableNode,
    private val color: Color,
) : DelegatingNode(), DrawModifierNode {
    private var focused = false

    init {
        delegate(rippleNode)
    }

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { interaction ->
                when (interaction) {
                    is FocusInteraction.Focus -> focused = true
                    is FocusInteraction.Unfocus -> focused = false
                    else -> return@collect
                }
                invalidateDraw()
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (focused) {
            val inset = 2.dp.toPx()
            drawRoundRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2),
                cornerRadius = CornerRadius(14.dp.toPx()),
                style = Stroke(width = 3.dp.toPx()),
            )
        }
    }
}
