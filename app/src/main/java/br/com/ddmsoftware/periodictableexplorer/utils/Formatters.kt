package br.com.ddmsoftware.periodictableexplorer.utils

import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

/** Massa atômica para exibição: número de massa entre colchetes quando não há valor padrão. */
fun Element.formattedAtomicMass(locale: Locale = Locale.getDefault()): String =
    if (atomicMassIsMassNumber) "[${atomicMass.toInt()}]"
    else formatNumber(atomicMass, maxFractionDigits = 5, locale = locale)

fun formatNumber(value: Double, maxFractionDigits: Int = 3, locale: Locale = Locale.getDefault()): String {
    val nf = NumberFormat.getNumberInstance(locale)
    nf.maximumFractionDigits = maxFractionDigits
    nf.minimumFractionDigits = 0
    return nf.format(value)
}

/** Número com algarismos significativos (útil para densidades de gases, ex.: 0,00008988). */
fun formatSignificant(value: Double, digits: Int = 4, locale: Locale = Locale.getDefault()): String {
    if (value == 0.0) return "0"
    val bd = BigDecimal(value).round(java.math.MathContext(digits, RoundingMode.HALF_UP)).stripTrailingZeros()
    return formatNumber(bd.toDouble(), maxFractionDigits = maxOf(0, bd.scale()), locale = locale)
}

/** "1811 K (1537,85 °C)". */
fun formatTemperatureK(kelvin: Double, locale: Locale = Locale.getDefault()): String {
    val celsius = BigDecimal(kelvin - 273.15).setScale(2, RoundingMode.HALF_UP).toDouble()
    return "${formatNumber(kelvin, 2, locale)} K (${formatNumber(celsius, 2, locale)} °C)"
}

fun formatDensity(gPerCm3: Double, locale: Locale = Locale.getDefault()): String =
    "${formatSignificant(gPerCm3, 4, locale)} g/cm³"

/** Configuração eletrônica com expoentes sobrescritos: "[Ar] 3d⁶ 4s²". */
fun prettyConfiguration(config: String): String =
    config.split(" ").joinToString(" ") { token ->
        val m = Regex("""(\d[spdf])(\d+)""").matchEntire(token)
        if (m == null) token else m.groupValues[1] + m.groupValues[2].map { SUPERSCRIPTS[it - '0'] }.joinToString("")
    }

private val SUPERSCRIPTS = charArrayOf('⁰', '¹', '²', '³', '⁴', '⁵', '⁶', '⁷', '⁸', '⁹')

fun formatOxidationStates(states: List<Int>): String =
    states.sortedDescending().joinToString(", ") { if (it > 0) "+$it" else it.toString() }
