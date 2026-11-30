package com.ytdlp.gui.util

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.Locale

/** Usa os locales/ de verdade da raiz do projeto. */
class I18nTest {
    @Before
    fun loadRealFiles() {
        val dir = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "locales") }
            .first { it.isDirectory && File(it, "pt-BR.json").exists() }
        I18n.load(dir.listFiles { f -> f.extension == "json" }!!.associate { it.nameWithoutExtension to it.readText() })
    }

    @Test
    fun resolvesCloseLanguages() {
        assertEquals("pt-BR", I18n.resolve("pt"))
        assertEquals("pt-BR", I18n.resolve("pt_PT"))
        assertEquals("en", I18n.resolve("en-US"))
        assertEquals("en", I18n.resolve("xx"))
    }

    @Test
    fun translatesWithVariablesAndPlural() {
        Locale.setDefault(Locale.forLanguageTag("en-US"))
        assertEquals("1 video", I18n.t("android.content.videos", "count" to 1))
        assertEquals("3 videos", I18n.t("android.content.videos", "count" to 3))
        Locale.setDefault(Locale.forLanguageTag("pt-BR"))
        assertEquals("3 vídeos", I18n.t("android.content.videos", "count" to 3))
        assertEquals("Login no YouTube", I18n.t("android.auth.login_on", "site" to "YouTube"))
    }

    @Test
    fun missingKeyShowsTheKey() {
        assertEquals("test.missing", I18n.t("test.missing"))
    }
}
