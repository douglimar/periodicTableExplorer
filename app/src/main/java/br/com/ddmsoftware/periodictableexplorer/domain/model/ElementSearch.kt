package br.com.ddmsoftware.periodictableexplorer.domain.model

import java.text.Normalizer
import java.util.Locale

/** Critérios de pesquisa e filtro da tabela. Conjuntos vazios significam "todos". */
data class ElementFilter(
    val query: String = "",
    val categories: Set<ElementCategory> = emptySet(),
    val states: Set<StandardState> = emptySet(),
) {
    val hasQuery: Boolean get() = query.isNotBlank()
    val hasFilters: Boolean get() = categories.isNotEmpty() || states.isNotEmpty()
    val isActive: Boolean get() = hasQuery || hasFilters
}

/** Pesquisa local por nome (com ou sem acentos, no idioma atual ou em inglês), símbolo e número. */
object ElementSearch {

    fun matchesFilters(element: Element, filter: ElementFilter): Boolean =
        (filter.categories.isEmpty() || element.category in filter.categories) &&
            (filter.states.isEmpty() || element.standardState in filter.states)

    /** Elementos que atendem a pesquisa e aos filtros, do resultado mais relevante ao menos. */
    fun search(elements: List<Element>, filter: ElementFilter): List<Element> {
        val q = normalize(filter.query)
        val filtered = elements.filter { matchesFilters(it, filter) }
        if (q.isEmpty()) return filtered
        return filtered
            .mapNotNull { e -> rank(e, q)?.let { e to it } }
            .sortedWith(compareBy<Pair<Element, Int>> { it.second }.thenBy { it.first.atomicNumber })
            .map { it.first }
    }

    private fun rank(e: Element, q: String): Int? {
        val number = q.toIntOrNull()
        if (number != null) return if (e.atomicNumber == number) 0 else null
        val symbol = e.symbol.lowercase(Locale.ROOT)
        val names = listOf(normalize(e.name), normalize(e.englishName))
        return when {
            symbol == q -> 0
            names.any { it == q } -> 1
            names.any { it.startsWith(q) } -> 2
            symbol.startsWith(q) -> 3
            names.any { it.contains(q) } -> 4
            else -> null
        }
    }

    fun normalize(text: String): String =
        Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase(Locale.ROOT)
}
