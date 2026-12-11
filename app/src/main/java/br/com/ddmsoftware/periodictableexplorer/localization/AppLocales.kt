package br.com.ddmsoftware.periodictableexplorer.localization

import java.util.Locale

/** Idioma oferecido no app, com o nome escrito no próprio idioma. */
data class AppLanguage(val tag: String, val nativeName: String)

/** Idiomas com conteúdo disponível e regra de escolha (inglês quando não houver tradução). */
object AppLocales {
    const val FALLBACK = "en"

    /** Ordem exibida no seletor de idioma. A etiqueta é a mesma dos recursos e de assets/elements/i18n. */
    val LANGUAGES: List<AppLanguage> = listOf(
        AppLanguage("pt-BR", "Português (Brasil)"),
        AppLanguage("en", "English"),
        AppLanguage("es", "Español"),
        AppLanguage("zh-CN", "简体中文"),
        AppLanguage("hi", "हिन्दी"),
        AppLanguage("ja", "日本語"),
        AppLanguage("de", "Deutsch"),
        AppLanguage("fr", "Français"),
        AppLanguage("it", "Italiano"),
        AppLanguage("ko", "한국어"),
    )

    val SUPPORTED: List<String> = LANGUAGES.map { it.tag }

    fun resolve(locale: Locale): String {
        val exact = locale.toLanguageTag()
        SUPPORTED.firstOrNull { it.equals(exact, ignoreCase = true) }?.let { return it }
        return SUPPORTED.firstOrNull { Locale.forLanguageTag(it).language == locale.language } ?: FALLBACK
    }
}
