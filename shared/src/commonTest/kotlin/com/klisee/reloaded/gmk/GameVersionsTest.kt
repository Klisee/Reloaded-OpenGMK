package com.klisee.reloaded.gmk

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameVersionsTest {
    @Test
    fun avisa_mientras_la_version_instalada_sea_anterior_a_la_1_9_3() {
        assertTrue(GameVersions.isOutdated("1.9.2.2"))
        assertTrue(GameVersions.isOutdated("1.9.2"))
        assertTrue(GameVersions.isOutdated("1.9.0"))
        assertTrue(GameVersions.isOutdated("1.8.9.9"))
        assertTrue(GameVersions.isOutdated("0.9"))
    }

    @Test
    fun deja_de_avisar_con_la_1_9_3_o_cualquiera_superior() {
        assertFalse(GameVersions.isOutdated("1.9.3"))
        assertFalse(GameVersions.isOutdated("1.9.3.0"))
        assertFalse(GameVersions.isOutdated("1.9.3.1"))
        assertFalse(GameVersions.isOutdated("1.9.4"))
        assertFalse(GameVersions.isOutdated("1.10.0"), "1.10 es posterior a 1.9: se compara por números, no por texto")
        assertFalse(GameVersions.isOutdated("2.0"))
    }

    @Test
    fun sin_version_legible_no_se_dice_que_este_desactualizada() {
        assertFalse(GameVersions.isOutdated(null))
        assertFalse(GameVersions.isOutdated(""))
        assertFalse(GameVersions.isOutdated("desconocida"))
        assertFalse(GameVersions.isOutdated("1.x.3"))
        assertFalse(GameVersions.isOutdated("19"))
    }

    @Test
    fun la_version_se_compara_rellenando_con_ceros() {
        assertEquals(0, GameVersions.compare(listOf(1, 9, 3), listOf(1, 9, 3, 0)))
        assertTrue(GameVersions.compare(listOf(1, 9, 3, 1), listOf(1, 9, 3)) > 0)
        assertTrue(GameVersions.compare(listOf(1, 9, 2, 2), listOf(1, 9, 3)) < 0)
    }

    @Test
    fun el_aviso_y_la_etiqueta_existen_en_los_dos_idiomas() {
        for (language in listOf("es", "en")) {
            val t = launcherStrings(language)
            assertTrue(GameVersions.CURRENT in t.updateBannerTitle, "$language: el aviso debe nombrar la versión")
            assertTrue(t.importAndUpdate.isNotBlank() && t.importAndUpdate != t.importShort)
            assertTrue(ZIBELAN_ONLINE_URL.startsWith("https://reloadedonline.duckdns.org"))
            assertTrue(t.onlinePromoBody.isNotBlank() && t.onlinePromoAction.isNotBlank())
        }
        assertEquals("Importar y Actualizar", launcherStrings("es").importAndUpdate)
    }
}
