package br.com.ddmsoftware.periodictableexplorer.domain

import br.com.ddmsoftware.periodictableexplorer.TestData
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementCategory
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementFilter
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementSearch
import br.com.ddmsoftware.periodictableexplorer.domain.model.StandardState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ElementSearchTest {
    private val elements = TestData.elements("pt-BR")

    private fun search(q: String) = ElementSearch.search(elements, ElementFilter(query = q))

    @Test fun bySymbolFirst() = assertEquals("Fe", search("fe").first().symbol)
    @Test fun byNumber() = assertEquals(listOf("Au"), search("79").map { it.symbol })
    @Test fun byPortugueseNameWithoutAccents() = assertEquals("O", search("oxigenio").first().symbol)
    @Test fun byEnglishName() = assertEquals("Fe", search("iron").first().symbol)
    @Test fun noResults() = assertTrue(search("xyzzy").isEmpty())

    @Test fun filterByFamilyAndState() {
        val gases = ElementSearch.search(
            elements,
            ElementFilter(categories = setOf(ElementCategory.NOBLE_GAS), states = setOf(StandardState.GAS)),
        )
        assertEquals(listOf("He", "Ne", "Ar", "Kr", "Xe", "Rn"), gases.map { it.symbol })
    }

    @Test fun liquids() {
        val liquids = ElementSearch.search(elements, ElementFilter(states = setOf(StandardState.LIQUID)))
        assertEquals(listOf("Br", "Hg"), liquids.map { it.symbol })
    }

    @Test fun inOtherLanguages() {
        fun first(locale: String, q: String) =
            ElementSearch.search(TestData.elements(locale), ElementFilter(query = q)).first().symbol
        assertEquals("W", first("es", "wolframio"))
        assertEquals("Na", first("de", "natrium"))
        assertEquals("Nh", first("ja", "ニホニウム"))
        assertEquals("Fe", first("ko", "철"))
        assertEquals("Hg", first("zh-CN", "汞"))
        assertEquals("Au", first("hi", "सोना"))
        assertEquals("Fe", first("ja", "iron"))
    }

    @Test fun emptyFilterReturnsAll() = assertEquals(118, ElementSearch.search(elements, ElementFilter()).size)
}
