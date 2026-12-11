package br.com.ddmsoftware.periodictableexplorer.data

import br.com.ddmsoftware.periodictableexplorer.data.seed.ElementTextsSeed
import br.com.ddmsoftware.periodictableexplorer.data.seed.ElementsSeed
import br.com.ddmsoftware.periodictableexplorer.data.seed.toEntity
import br.com.ddmsoftware.periodictableexplorer.data.repository.toDomain
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElectronShells
import br.com.ddmsoftware.periodictableexplorer.localization.AppLocales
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

    @Test fun physicalPropertiesComeFromPubChem() {
        val seed = elements()
        val iron = seed.elements.first { it.symbol == "Fe" }
        assertEquals(7.874, iron.densityGPerCm3!!, 1e-9)
        assertEquals("pubchem", seed.fieldSources["meltingPointK"])
        assertEquals(3, seed.dataVersion)
    }

    @Test fun educationalTextsForAllInEveryLanguage() {
        for (locale in AppLocales.SUPPORTED) {
            val texts = json.decodeFromString<ElementTextsSeed>(File(assets, "i18n/$locale.json").readText())
            (1..118).forEach { z ->
                val t = texts.elements[z.toString()]!!
                listOf(t.appearance, t.uses, t.occurrence, t.industry, t.natureAndLife, t.curiosity, t.everyday)
                    .forEach { assertTrue("$locale Z=$z", !it.isNullOrBlank()) }
            }
        }
    }

    @Test fun namesForAllInEveryLanguage() {
        for (locale in AppLocales.SUPPORTED) {
            val texts = json.decodeFromString<ElementTextsSeed>(File(assets, "i18n/$locale.json").readText())
            assertEquals(locale, texts.locale)
            assertTrue((1..118).all { !texts.elements[it.toString()]?.name.isNullOrBlank() })
        }
    }
}
