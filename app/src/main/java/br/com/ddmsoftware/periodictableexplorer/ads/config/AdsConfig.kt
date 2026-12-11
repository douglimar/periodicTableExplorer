package br.com.ddmsoftware.periodictableexplorer.ads.config

import br.com.ddmsoftware.periodictableexplorer.BuildConfig

/** Público oficial declarado no Play Console (README, seção "Público-alvo"). */
enum class AudienceMode {
    /** Cenário A: app só para crianças. */
    CHILDREN_ONLY,

    /** Cenário B: crianças, adolescentes e adultos. É o caso do Periodic Table Explorer. */
    MIXED,
}

enum class AdFormat { BANNER, INTERSTITIAL, REWARDED }

data class AdUnitIds(val banner: String, val interstitial: String, val rewarded: String)

/**
 * Configuração central de anúncios. Os IDs vêm do build (debug = IDs de teste do Google,
 * release = IDs reais configurados fora do Git). Nenhum outro ponto do app lê BuildConfig de anúncios.
 */
data class AdsConfig(
    val enabled: Boolean,
    val testMode: Boolean,
    val units: AdUnitIds,
    val audience: AudienceMode,
    /** Classificação máxima do conteúdo dos anúncios. "G" = adequado a todas as idades. */
    val maxAdContentRating: String = MAX_RATING_G,
    val interstitialEnabled: Boolean = true,
    /** Anúncios recompensados ficam desligados: o app é usado por crianças (seção 11.3 da especificação). */
    val rewardedEnabled: Boolean = false,
    /** Intervalo mínimo entre dois intersticiais. */
    val interstitialMinIntervalMs: Long = 4 * 60_000L,
    /** Intersticial no máximo a cada N partidas concluídas. */
    val interstitialEveryGames: Int = 3,
) {
    fun unitFor(format: AdFormat): String = when (format) {
        AdFormat.BANNER -> units.banner
        AdFormat.INTERSTITIAL -> units.interstitial
        AdFormat.REWARDED -> units.rewarded
    }

    companion object {
        const val MAX_RATING_G = "G"

        fun fromBuild(): AdsConfig = AdsConfig(
            enabled = BuildConfig.ADS_ENABLED,
            testMode = BuildConfig.ADS_TEST_MODE,
            units = AdUnitIds(
                banner = BuildConfig.AD_UNIT_BANNER,
                interstitial = BuildConfig.AD_UNIT_INTERSTITIAL,
                rewarded = BuildConfig.AD_UNIT_REWARDED,
            ),
            audience = AudienceMode.MIXED,
        )
    }
}
