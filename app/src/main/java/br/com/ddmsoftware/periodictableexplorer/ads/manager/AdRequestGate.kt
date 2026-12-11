package br.com.ddmsoftware.periodictableexplorer.ads.manager

import br.com.ddmsoftware.periodictableexplorer.ads.child_safety.AdTreatment
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdFormat
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdsConfig
import br.com.ddmsoftware.periodictableexplorer.ads.consent.ConsentState

enum class BlockReason {
    ADS_DISABLED,
    TREATMENT_NOT_APPLIED,
    CONSENT_PENDING,
    CONSENT_NOT_GIVEN,
    OFFLINE,
    SDK_NOT_READY,
    FORMAT_NOT_ALLOWED,
}

sealed interface AdDecision {
    data class Allowed(val treatment: AdTreatment) : AdDecision
    data class Blocked(val reason: BlockReason) : AdDecision
}

/** Tudo o que decide se um anúncio pode ser pedido agora. */
data class AdContext(
    val config: AdsConfig,
    val consent: ConsentState,
    /** Tratamento já aplicado ao SDK (RequestConfiguration). null = ainda não aplicado. */
    val appliedTreatment: AdTreatment?,
    val sdkReady: Boolean,
    val online: Boolean,
)

/**
 * Regra única para qualquer requisição de anúncio. Na dúvida, bloqueia: o app continua funcionando
 * normalmente sem anúncios.
 */
object AdRequestGate {
    fun decide(ctx: AdContext, format: AdFormat): AdDecision {
        val treatment = ctx.appliedTreatment
        return when {
            !ctx.config.enabled -> AdDecision.Blocked(BlockReason.ADS_DISABLED)
            !ctx.consent.resolved -> AdDecision.Blocked(BlockReason.CONSENT_PENDING)
            !ctx.consent.canRequestAds -> AdDecision.Blocked(BlockReason.CONSENT_NOT_GIVEN)
            treatment == null -> AdDecision.Blocked(BlockReason.TREATMENT_NOT_APPLIED)
            format !in treatment.allowedFormats -> AdDecision.Blocked(BlockReason.FORMAT_NOT_ALLOWED)
            !ctx.sdkReady -> AdDecision.Blocked(BlockReason.SDK_NOT_READY)
            !ctx.online -> AdDecision.Blocked(BlockReason.OFFLINE)
            else -> AdDecision.Allowed(treatment)
        }
    }
}

/** Frequência do intersticial: nunca seguidos, nunca logo ao abrir o app. */
class InterstitialPacing(
    private val minIntervalMs: Long,
    private val everyGames: Int,
    startedAtMs: Long,
) {
    private var lastShownAtMs = startedAtMs
    private var gamesSinceLast = 0

    fun onGameFinished() {
        gamesSinceLast++
    }

    fun shouldShow(nowMs: Long): Boolean =
        gamesSinceLast >= everyGames && nowMs - lastShownAtMs >= minIntervalMs

    fun onShown(nowMs: Long) {
        lastShownAtMs = nowMs
        gamesSinceLast = 0
    }
}
