package com.periodicexplorer

import com.periodicexplorer.data.repository.ElementRepositoryImpl
import com.periodicexplorer.data.seed.ElementTextsSeed
import com.periodicexplorer.data.seed.ElementsSeed
import com.periodicexplorer.data.seed.toEntity
import com.periodicexplorer.data.entities.ElementTextEntity
import com.periodicexplorer.domain.model.Element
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
