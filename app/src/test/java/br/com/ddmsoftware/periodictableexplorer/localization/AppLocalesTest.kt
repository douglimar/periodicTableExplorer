package br.com.ddmsoftware.periodictableexplorer.localization

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class AppLocalesTest {
    private fun resolve(tag: String) = AppLocales.resolve(Locale.forLanguageTag(tag))

    @Test fun brazilianPortuguese() = assertEquals("pt-BR", resolve("pt-BR"))
    @Test fun otherPortugueseMapsToPtBr() = assertEquals("pt-BR", resolve("pt-PT"))
    @Test fun englishVariant() = assertEquals("en", resolve("en-GB"))
    @Test fun unsupportedFallsBackToEnglish() = assertEquals("en", resolve("sv-SE"))
    @Test fun regionalVariantsUseTheLanguage() {
        assertEquals("es", resolve("es-ES"))
        assertEquals("es", resolve("es-MX"))
        assertEquals("de", resolve("de-AT"))
        assertEquals("fr", resolve("fr-CA"))
        assertEquals("hi", resolve("hi-IN"))
        assertEquals("ja", resolve("ja-JP"))
        assertEquals("ko", resolve("ko-KR"))
        assertEquals("it", resolve("it-IT"))
    }
    @Test fun simplifiedChinese() {
        assertEquals("zh-CN", resolve("zh-CN"))
        assertEquals("zh-CN", resolve("zh-Hans-CN"))
    }
    @Test fun tenLanguages() = assertEquals(10, AppLocales.SUPPORTED.toSet().size)
}
