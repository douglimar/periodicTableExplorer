package br.com.ddmsoftware.periodictableexplorer.data.seed

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/** Origem do conteúdo inicial. A implementação padrão lê os JSON empacotados em assets. */
interface SeedSource {
    fun readElements(): ElementsSeed
    fun readTexts(): List<ElementTextsSeed>
}

@Singleton
class AssetSeedSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : SeedSource {
    private val json = Json { ignoreUnknownKeys = true }

    override fun readElements(): ElementsSeed =
        json.decodeFromString(read("elements/elements.json"))

    override fun readTexts(): List<ElementTextsSeed> =
        context.assets.list("elements/i18n").orEmpty()
            .filter { it.endsWith(".json") }
            .sorted()
            .map { json.decodeFromString(read("elements/i18n/$it")) }

    private fun read(path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
}
