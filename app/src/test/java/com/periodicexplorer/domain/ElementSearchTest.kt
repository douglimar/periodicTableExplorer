package com.periodicexplorer.domain

import com.periodicexplorer.TestData
import com.periodicexplorer.domain.model.ElementCategory
import com.periodicexplorer.domain.model.ElementFilter
import com.periodicexplorer.domain.model.ElementSearch
import com.periodicexplorer.domain.model.StandardState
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

    @Test fun emptyFilterReturnsAll() = assertEquals(118, ElementSearch.search(elements, ElementFilter()).size)
}
