package com.periodicexplorer.data

import com.periodicexplorer.data.entities.ContentVersionEntity
import com.periodicexplorer.data.entities.ElementEntity
import com.periodicexplorer.data.entities.ElementTextEntity
import com.periodicexplorer.data.seed.ContentSeeder
import com.periodicexplorer.data.seed.ContentStore
import com.periodicexplorer.data.seed.ElementSeed
import com.periodicexplorer.data.seed.ElementTextSeed
import com.periodicexplorer.data.seed.ElementTextsSeed
import com.periodicexplorer.data.seed.ElementsSeed
import com.periodicexplorer.data.seed.SeedSource
import com.periodicexplorer.data.seed.TimeSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentSeederTest {

    private class FakeStore : ContentStore {
        var version = 0
        val elements = mutableMapOf<Int, ElementEntity>()
        val texts = mutableMapOf<Pair<Int, String>, ElementTextEntity>()
        var writes = 0

        override suspend fun currentVersion() = version
        override suspend fun replaceContent(
            version: ContentVersionEntity,
            elements: List<ElementEntity>,
            texts: List<ElementTextEntity>,
        ) {
            writes++
            elements.forEach { this.elements[it.atomicNumber] = it }
            texts.forEach { this.texts[it.atomicNumber to it.locale] = it }
            this.version = version.dataVersion
        }
    }

    private class FakeSource(var version: Int) : SeedSource {
        override fun readElements() = ElementsSeed(
            dataVersion = version,
            sources = emptyList(),
            fieldSources = emptyMap(),
            elements = listOf(
                ElementSeed(1, "H", 1.008, false, 1, 1, "s", "nonmetal", "gas", "1s1", 2.2),
                ElementSeed(2, "He", 4.0026, false, 18, 1, "s", "noble_gas", "gas", "1s2"),
            ),
        )
        override fun readTexts() = listOf(
            ElementTextsSeed("en", mapOf("1" to ElementTextSeed("Hydrogen"), "2" to ElementTextSeed("Helium"))),
            ElementTextsSeed("pt-BR", mapOf("1" to ElementTextSeed("Hidrogênio"), "99" to ElementTextSeed("ignorado"))),
        )
    }

    private val clock = TimeSource { 1_000L }

    @Test fun firstRunAppliesContent() = runTest {
        val store = FakeStore()
        val outcome = ContentSeeder(FakeSource(1), store, clock).seedIfNeeded()
        assertEquals(ContentSeeder.Outcome.Applied(1), outcome)
        assertEquals(2, store.elements.size)
        assertEquals(3, store.texts.size) // texto de Z=99 é ignorado
    }

    @Test fun runningTwiceDoesNotWriteAgain() = runTest {
        val store = FakeStore()
        val seeder = ContentSeeder(FakeSource(1), store, clock)
        seeder.seedIfNeeded()
        val second = seeder.seedIfNeeded()
        assertEquals(ContentSeeder.Outcome.UpToDate(1), second)
        assertEquals(1, store.writes)
        assertEquals(2, store.elements.size)
    }

    @Test fun newerBundledVersionIsApplied() = runTest {
        val store = FakeStore()
        val source = FakeSource(1)
        val seeder = ContentSeeder(source, store, clock)
        seeder.seedIfNeeded()
        source.version = 2
        assertTrue(seeder.seedIfNeeded() is ContentSeeder.Outcome.Applied)
        assertEquals(2, store.version)
        assertEquals(2, store.elements.size)
    }
}
