package br.com.ddmsoftware.periodictableexplorer.presentation.theme

import androidx.compose.ui.graphics.Color
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementCategory

// Paleta base: azul-petróleo científico com acento âmbar.
val Teal10 = Color(0xFF001F2A)
val Teal20 = Color(0xFF003547)
val Teal40 = Color(0xFF0B5C7F)
val Teal80 = Color(0xFF8ACEF2)
val Teal90 = Color(0xFFC3E8FF)
val Amber40 = Color(0xFF8A5A00)
val Amber80 = Color(0xFFFFC857)
val Amber90 = Color(0xFFFFDEA6)
val Neutral10 = Color(0xFF0F1419)
val Neutral20 = Color(0xFF1C2228)
val Neutral90 = Color(0xFFDDE3EA)
val Neutral95 = Color(0xFFEEF2F6)
val Neutral99 = Color(0xFFF7F9FC)

/**
 * Cores por categoria. No tema claro o fundo é suave e o texto escuro; no escuro, o fundo é
 * mais profundo e o texto claro. Os pares foram escolhidos para contraste de texto ≥ 4,5:1.
 * A categoria também é anunciada por texto (leitores de tela e, na etapa 2, a legenda).
 */
data class CategoryColors(val container: Color, val content: Color)

fun categoryColors(category: ElementCategory, dark: Boolean): CategoryColors {
    val (light, deep) = when (category) {
        ElementCategory.ALKALI_METAL -> Color(0xFFFFD6D1) to Color(0xFF7A2A22)
        ElementCategory.ALKALINE_EARTH_METAL -> Color(0xFFFFE3C2) to Color(0xFF74430F)
        ElementCategory.TRANSITION_METAL -> Color(0xFFFFF1B8) to Color(0xFF615014)
        ElementCategory.POST_TRANSITION_METAL -> Color(0xFFD8E8D0) to Color(0xFF2F5326)
        ElementCategory.METALLOID -> Color(0xFFC9EDE4) to Color(0xFF1C5A4E)
        ElementCategory.NONMETAL -> Color(0xFFCFE6FF) to Color(0xFF1D4A76)
        ElementCategory.HALOGEN -> Color(0xFFDCD6FF) to Color(0xFF3F3480)
        ElementCategory.NOBLE_GAS -> Color(0xFFF2D4F5) to Color(0xFF65286C)
        ElementCategory.LANTHANIDE -> Color(0xFFFFD9E8) to Color(0xFF7A2048)
        ElementCategory.ACTINIDE -> Color(0xFFE4DCD3) to Color(0xFF55412F)
    }
    return if (dark) CategoryColors(deep, Color(0xFFFDFCFF)) else CategoryColors(light, Color(0xFF1A1C1E))
}
