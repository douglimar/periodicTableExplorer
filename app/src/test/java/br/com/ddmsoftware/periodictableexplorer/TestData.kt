package br.com.ddmsoftware.periodictableexplorer

import br.com.ddmsoftware.periodictableexplorer.data.repository.ElementRepositoryImpl
import br.com.ddmsoftware.periodictableexplorer.data.seed.ElementTextsSeed
import br.com.ddmsoftware.periodictableexplorer.data.seed.ElementsSeed
import br.com.ddmsoftware.periodictableexplorer.data.seed.toEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementTextEntity
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import kotlinx.serialization.json.Json
import java.io.File

/** Carrega os elementos reais empacotados no app, como o app faria. */
object TestData {
    private val json = Json { ignoreUnknownKeys = true }
    private val assets = File("src/main/assets/elements")

    fun elements(locale: String = "pt-BR"): List<Element> {
        val seed = json.decodeFromString<ElementsSeed>(File(assets, "elements.json").readText())
        val texts = listOf("en", locale).distinct().flatMap { loc ->
            json.decodeFromString<ElementTextsSeed>(File(assets, "i18n/$loc.json").readText())
                .elements.map { (z, t) ->
                    ElementTextEntity(
                        z.toInt(), loc, t.name, t.appearance, t.uses, t.occurrence,
                        t.industry, t.natureAndLife, t.curiosity, t.everyday,
                    )
                }
        }
        return ElementRepositoryImpl.mergeWithTexts(seed.elements.map { it.toEntity() }, texts, locale)
    }
}
