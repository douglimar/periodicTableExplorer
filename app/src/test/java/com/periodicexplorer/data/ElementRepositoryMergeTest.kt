package com.periodicexplorer.data

import com.periodicexplorer.data.entities.ElementEntity
import com.periodicexplorer.data.entities.ElementTextEntity
import com.periodicexplorer.data.repository.ElementRepositoryImpl
import org.junit.Assert.assertEquals
import org.junit.Test

class ElementRepositoryMergeTest {
    private fun entity(z: Int, s: String) =
        ElementEntity(z, s, 1.0, false, 1, 1, "s", "nonmetal", "gas", "1s1", null, false)

    @Test fun usesRequestedLocaleThenFallsBackToEnglish() {
        val elements = listOf(entity(1, "H"), entity(2, "He"))
        val texts = listOf(
            ElementTextEntity(1, "en", "Hydrogen"),
            ElementTextEntity(2, "en", "Helium"),
            ElementTextEntity(1, "pt-BR", "Hidrogênio"),
        )
        val merged = ElementRepositoryImpl.mergeWithTexts(elements, texts, "pt-BR")
        assertEquals(listOf("Hidrogênio", "Helium"), merged.map { it.name })
    }
}
