package br.com.ddmsoftware.periodictableexplorer.ads.child_safety

import br.com.ddmsoftware.periodictableexplorer.ads.config.AdFormat
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdsConfig
import br.com.ddmsoftware.periodictableexplorer.ads.config.AudienceMode

/** Faixa etária do usuário. O app não pergunta a idade, então é sempre UNKNOWN (veja AgeProvider). */
enum class AgeGroup { CHILD, UNKNOWN, ADULT }

/** Parâmetros de publicidade aplicados ao SDK antes de qualquer requisição. */
data class AdTreatment(
    val childDirected: Boolean,
    val underAgeOfConsent: Boolean,
    val maxAdContentRating: String,
    /** Pede anúncios não personalizados (sem interesses nem remarketing). */
    val nonPersonalized: Boolean,
    val allowedFormats: Set<AdFormat>,
)

/**
 * Regras para crianças (Google Play Families e AdMob).
 * Crianças e pessoas de idade desconhecida recebem sempre o tratamento infantil.
 * No cenário A (só crianças) todos recebem esse tratamento, qualquer que seja a idade informada.
 */
object ChildSafetyPolicy {

    fun treatmentFor(config: AdsConfig, age: AgeGroup): AdTreatment {
        val child = config.audience == AudienceMode.CHILDREN_ONLY || age != AgeGroup.ADULT
        val formats = buildSet {
            add(AdFormat.BANNER)
            if (config.interstitialEnabled) add(AdFormat.INTERSTITIAL)
            // Recompensados não são usados com crianças ou idade desconhecida.
            if (config.rewardedEnabled && !child) add(AdFormat.REWARDED)
        }
        return if (child) {
            AdTreatment(
                childDirected = true,
                underAgeOfConsent = true,
                maxAdContentRating = AdsConfig.MAX_RATING_G,
                nonPersonalized = true,
                allowedFormats = formats,
            )
        } else {
            AdTreatment(
                childDirected = false,
                underAgeOfConsent = false,
                maxAdContentRating = config.maxAdContentRating,
                // Adulto: a personalização depende do consentimento (UMP); aqui continua desligada por padrão.
                nonPersonalized = true,
                allowedFormats = formats,
            )
        }
    }
}

/** De onde vem a faixa etária. Sem tela de idade, nunca há certeza de que o usuário é adulto. */
fun interface AgeProvider {
    fun currentAge(): AgeGroup
}
