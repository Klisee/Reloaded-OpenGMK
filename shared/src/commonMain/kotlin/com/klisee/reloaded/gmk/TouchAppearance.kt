package com.klisee.reloaded.gmk


/// Quién dibuja los controles táctiles durante la partida.
///
/// Son dos formas de jugar, no dos capas: cuando se eligen los oficiales, el launcher calla los
/// suyos del todo y el juego pone los que trae desde The Last Beta 1.9.3.
enum class TouchControls(val id: String, val title: String) {
    /// Los controles del launcher, la implementación de siempre.
    DEFAULT("default", "Diseño por defecto"),
    /// La interfaz táctil que dibuja el propio juego.
    OFFICIAL("official", "Controles oficiales"),
}

/// Aspecto de los controles del launcher. No interviene cuando se usan los oficiales.
enum class TouchStyle(val id: String, val title: String) {
    /// Los sprites originales del juego.
    ORIGINAL("original", "Original"),
    MINIMAL("minimal", "Minimalista"),
    PIXEL("pixel", "Pixel"),
}

enum class TouchStrength(val title: String, val scale: Float) {
    SOFT("Suave", .5f), MEDIUM("Media", .7f), STRONG("Fuerte", 1f)
}

data class TouchAppearance(
    val controls: TouchControls = TouchControls.DEFAULT,
    val style: TouchStyle = TouchStyle.ORIGINAL,
    val colorHex: String = "original",
    val animations: Boolean = true,
    val haptics: Boolean = true,
    val strength: TouchStrength = TouchStrength.SOFT,
) {
    val tint: Int? get() = colorHex.takeIf { it.matches(Regex("[a-fA-F0-9]{6}")) }?.toIntOrNull(16)

    fun encode(): String = buildString {
        appendLine("touch-appearance-v1")
        appendLine("controls=${controls.id}")
        appendLine("style=${style.id}")
        appendLine("tint=${tint?.let { it.toString(16).uppercase().padStart(6, '0') } ?: "original"}")
        appendLine("animations=${if (animations) 1 else 0}")
        appendLine("haptics=${if (haptics) 1 else 0}")
        appendLine("strength=${strength.name}")
    }

    companion object {
        fun parse(text: String): TouchAppearance {
            if (text.length > 4096 || text.lineSequence().firstOrNull() != "touch-appearance-v1") return TouchAppearance()
            val fields = text.lineSequence().drop(1).mapNotNull { line ->
                line.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0].trim() to it[1].trim() }
            }.toMap()
            // Las versiones anteriores guardaban el estilo del juego como `style=game`; se traduce
            // a la opción nueva para que quien ya lo tenía elegido no vuelva a los controles del
            // launcher al actualizar.
            val legacyGame = fields["style"] == "game"
            return TouchAppearance(
                controls = when {
                    legacyGame -> TouchControls.OFFICIAL
                    else -> TouchControls.entries.firstOrNull { it.id == fields["controls"] } ?: TouchControls.DEFAULT
                },
                style = TouchStyle.entries.firstOrNull { it.id == fields["style"] } ?: TouchStyle.ORIGINAL,
                colorHex = fields["tint"]?.takeIf { it.matches(Regex("[a-fA-F0-9]{6}")) }?.uppercase() ?: "original",
                animations = fields["animations"] != "0",
                haptics = fields["haptics"] != "0",
                strength = TouchStrength.entries.firstOrNull { it.name == fields["strength"] } ?: TouchStrength.SOFT,
            )
        }
    }
}
