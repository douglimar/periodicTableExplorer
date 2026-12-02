package com.periodicexplorer.localization

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class AppLocalesTest {
    @Test fun brazilianPortuguese() = assertEquals("pt-BR", AppLocales.resolve(Locale.forLanguageTag("pt-BR")))
    @Test fun otherPortugueseMapsToPtBr() = assertEquals("pt-BR", AppLocales.resolve(Locale.forLanguageTag("pt-PT")))
    @Test fun englishVariant() = assertEquals("en", AppLocales.resolve(Locale.forLanguageTag("en-GB")))
    @Test fun unsupportedFallsBackToEnglish() = assertEquals("en", AppLocales.resolve(Locale.forLanguageTag("sv-SE")))
}
