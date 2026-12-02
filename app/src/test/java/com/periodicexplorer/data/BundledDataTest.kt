package com.periodicexplorer.data

import com.periodicexplorer.data.seed.ElementTextsSeed
import com.periodicexplorer.data.seed.ElementsSeed
import com.periodicexplorer.data.seed.toEntity
import com.periodicexplorer.data.repository.toDomain
import com.periodicexplorer.domain.model.ElectronShells
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Lê os JSON empacotados no APK e confere que o app consegue interpretá-los. */
class BundledDataTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val assets = File("src/main/assets/elements")

    private fun elements() = json.decodeFromString<ElementsSeed>(File(assets, "elements.json").readText())

    @Test fun has118ElementsInOrder() {
        val seed = elements()
        assertEquals(118, seed.elements.size)
        assertEquals((1..118).toList(), seed.elements.map { it.atomicNumber })
    }

    @Test fun everyElementMapsToDomainWithUniqueGridCell() {
        val domain = elements().elements.map { it.toEntity().toDomain("x") }
        val positions = domain.map { it.tablePosition }
        assertEquals(positions.size, positions.toSet().size)
    }

    @Test fun shellsSumToAtomicNumber() {
        elements().elements.forEach {
            assertEquals("Z=${it.atomicNumber}", it.atomicNumber, ElectronShells.fromConfiguration(it.electronConfiguration).sum())
        }
    }

    @Test fun englishAndPortugueseNamesForAll() {
        for (locale in listOf("en", "pt-BR")) {
            val texts = json.decodeFromString<ElementTextsSeed>(File(assets, "i18n/$locale.json").readText())
            assertEquals(locale, texts.locale)
            assertTrue((1..118).all { !texts.elements[it.toString()]?.name.isNullOrBlank() })
        }
    }
}
