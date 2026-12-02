package com.klisee.reloaded.gmk

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LogsParseTest {
    @Test
    fun separa_nivel_etiqueta_y_mensaje_de_logcat() {
        val lines = parseLog("--------- beginning of system\nD/InsetsController(12774): hide(ime())\nE/AndroidRuntime( 99): boom: x\nMainActivity creada")
        assertEquals(4, lines.size)
        assertTrue(lines[0].separator)
        assertEquals(LogLine('D', "InsetsController", "hide(ime())"), lines[1])
        assertEquals('E', lines[2].level)
        assertEquals("boom: x", lines[2].message)
        assertEquals(LogLine('I', "", "MainActivity creada"), lines[3])
    }

    @Test
    fun lee_las_lineas_del_launcher() {
        val line = parseLog("2026-12-02 01:05:36.890 [import] Error: no se pudo abrir").single()
        assertEquals(LogLine('E', "import", "Error: no se pudo abrir", time = "01:05:36"), line)
    }

    @Test
    fun ignora_lineas_vacias() {
        assertEquals(1, parseLog("\n\nhola\n\n").size)
    }
}
