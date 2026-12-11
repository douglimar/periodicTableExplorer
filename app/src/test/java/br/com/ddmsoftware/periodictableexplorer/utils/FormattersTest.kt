package br.com.ddmsoftware.periodictableexplorer.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FormattersTest {
    private val pt = Locale.forLanguageTag("pt-BR")
    private val en = Locale.US

    @Test fun temperatureShowsKelvinAndCelsius() {
        assertEquals("1.811 K (1.537,85 °C)", formatTemperatureK(1811.0, pt))
        assertEquals("234.32 K (-38.83 °C)", formatTemperatureK(234.32, en))
    }

    @Test fun gasDensityKeepsSignificantDigits() =
        assertEquals("0.00008988 g/cm³", formatDensity(8.988e-5, en))

    @Test fun configurationUsesSuperscripts() =
        assertEquals("[Ar] 3d⁶ 4s²", prettyConfiguration("[Ar] 3d6 4s2"))

    @Test fun oxidationStatesHaveSigns() =
        assertEquals("+3, +2, -1", formatOxidationStates(listOf(2, -1, 3)))
}
