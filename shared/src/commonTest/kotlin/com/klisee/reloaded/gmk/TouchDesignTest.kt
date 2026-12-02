package com.klisee.reloaded.gmk

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TouchDesignTest {
    @Test
    fun el_diseno_se_guarda_y_se_lee() {
        for (design in TouchDesign.entries) {
            val parsed = TouchAppearance.parse(TouchAppearance(design = design).encode())
            assertEquals(design, parsed.design)
        }
    }

    @Test
    fun sin_diseno_guardado_se_usa_el_clasico() {
        assertEquals(TouchDesign.CLASSIC, TouchAppearance.parse("touch-appearance-v1\ncontrols=default\n").design)
    }

    private val skin = File("../androidApp/src/main/assets/transparent")

    @Test
    fun el_diseno_transparente_tiene_sprite_en_todos_los_botones_con_forma_de_boton() {
        val names = skin.listFiles().orEmpty().map { it.name }.toSet()
        // Todo control del catálogo que sea un botón cuadrado (el resto lo dibuja el motor con su forma).
        val needed = TouchLayouts.controls
            .filter { !it.joystick && it.aspect in 0.95f..1.05f }
            .map { "${it.id}.png" }
        val missing = needed.filter { it !in names }
        assertTrue(missing.isEmpty(), "faltan sprites transparentes: $missing")
        for (file in listOf("joystick-base.png", "joystick-knob.png", "dpad.png", "dpad-up.png", "dpad-down.png", "dpad-left.png", "dpad-right.png")) {
            assertTrue(file in names, "falta $file")
        }
    }
}
