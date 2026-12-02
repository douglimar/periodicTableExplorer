package com.periodicexplorer.localization

import java.util.Locale

/** Idiomas com conteúdo disponível e regra de escolha (inglês quando não houver tradução). */
object AppLocales {
    const val FALLBACK = "en"

    /** Etiquetas usadas nos arquivos de conteúdo (assets/elements/i18n/<tag>.json). */
    val SUPPORTED: List<String> = listOf("en", "pt-BR")

    fun resolve(locale: Locale): String {
        val exact = locale.toLanguageTag()
        SUPPORTED.firstOrNull { it.equals(exact, ignoreCase = true) }?.let { return it }
        return SUPPORTED.firstOrNull { Locale.forLanguageTag(it).language == locale.language } ?: FALLBACK
    }
}
