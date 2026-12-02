package com.klisee.reloaded.gmk

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class LauncherLanguageTest {
    @AfterTest
    fun restore() = UiLanguage.set("es")

    @Test
    fun los_tres_idiomas_se_resuelven() {
        assertEquals("es", resolveLauncherLanguage("es"))
        assertEquals("en", resolveLauncherLanguage("en"))
        assertEquals("pt", resolveLauncherLanguage("pt"))
    }

    @Test
    fun tr_sigue_el_idioma_elegido() {
        UiLanguage.set("es")
        assertEquals("Cerrar", tr("Cerrar", "Close", "Fechar"))
        UiLanguage.set("en")
        assertEquals("Close", tr("Cerrar", "Close", "Fechar"))
        UiLanguage.set("pt")
        assertEquals("Fechar", tr("Cerrar", "Close", "Fechar"))
    }

    @Test
    fun cada_idioma_trae_sus_propios_textos() {
        val es = launcherStrings("es")
        val en = launcherStrings("en")
        val pt = launcherStrings("pt")
        assertEquals(listOf("es", "en", "pt"), listOf(es.code, en.code, pt.code))
        assertEquals("Importar y Actualizar", es.importAndUpdate)
        assertEquals("Import & Update", en.importAndUpdate)
        assertEquals("Importar e Atualizar", pt.importAndUpdate)
        assertEquals("Português", pt.languagePortuguese)
        // El portugués no puede quedarse con textos en otro idioma por olvido.
        for ((name, es1, pt1) in listOf(
            Triple("startPlaying", es.startPlaying, pt.startPlaying),
            Triple("welcomeSubtitle", es.welcomeSubtitle, pt.welcomeSubtitle),
            Triple("touchScreenTitle", es.touchScreenTitle, pt.touchScreenTitle),
            Triple("shadersNone", es.shadersNone, pt.shadersNone),
            Triple("updateBannerBody", es.updateBannerBody, pt.updateBannerBody),
            Triple("onlinePromoBody", es.onlinePromoBody, pt.onlinePromoBody),
        )) {
            assertTrue(pt1.isNotBlank(), name)
            assertNotEquals(es1, pt1, name)
        }
        assertTrue(GameVersions.CURRENT in pt.updateBannerTitle)
        assertEquals("Passo 2 de 3", pt.stepOf(2, 3))
        assertEquals("Por Klisee.", pt.shadersBy("Klisee"))
    }
}
