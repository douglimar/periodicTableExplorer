package br.com.ddmsoftware.periodictableexplorer.ads.manager

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import br.com.ddmsoftware.periodictableexplorer.ads.child_safety.AdTreatment
import br.com.ddmsoftware.periodictableexplorer.ads.child_safety.AgeProvider
import br.com.ddmsoftware.periodictableexplorer.ads.child_safety.ChildSafetyPolicy
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdFormat
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdsConfig
import br.com.ddmsoftware.periodictableexplorer.ads.consent.ConsentManager
import br.com.ddmsoftware.periodictableexplorer.data.seed.TimeSource
import br.com.ddmsoftware.periodictableexplorer.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Único ponto do app que fala com o Google Mobile Ads SDK.
 *
 * Ordem garantida: (1) aplica as regras para crianças no SDK, (2) consulta o consentimento no UMP,
 * (3) só então inicia o SDK e pede anúncios. Toda requisição passa por [AdRequestGate].
 * Falhas (sem internet, UMP ou AdMob fora do ar) apenas deixam o app sem anúncios.
 */
@Singleton
class AdsManager @Inject constructor(
    @ApplicationContext private val appContext: Context,
    val config: AdsConfig,
    private val consent: ConsentManager,
    private val ageProvider: AgeProvider,
    connectivity: ConnectivityMonitor,
    private val time: TimeSource,
    @ApplicationScope private val scope: CoroutineScope,
) {
    private val appliedTreatment = MutableStateFlow<AdTreatment?>(null)
    private val sdkReady = MutableStateFlow(false)
    private val pacing = InterstitialPacing(config.interstitialMinIntervalMs, config.interstitialEveryGames, time.nowMs())
    private var interstitial: InterstitialAd? = null
    private var interstitialLoading = false
    private var started = false

    val adContext: StateFlow<AdContext> =
        combine(consent.state, appliedTreatment, sdkReady, connectivity.online) { c, t, ready, online ->
            AdContext(config, c, t, ready, online)
        }.stateIn(scope, SharingStarted.Eagerly, AdContext(config, consent.state.value, null, false, false))

    val bannerAllowed: StateFlow<Boolean> = adContext
        .map { AdRequestGate.decide(it, AdFormat.BANNER) is AdDecision.Allowed }
        .stateIn(scope, SharingStarted.Eagerly, false)

    val privacyOptionsRequired: StateFlow<Boolean> = consent.state
        .map { it.privacyOptionsRequired }
        .stateIn(scope, SharingStarted.Eagerly, false)

    /** Chamado pela Activity ao abrir o app. Idempotente. */
    fun start(activity: Activity) {
        if (!config.enabled || started) return
        started = true
        val treatment = ChildSafetyPolicy.treatmentFor(config, ageProvider.currentAge())
        applyTreatment(treatment)
        consent.gatherConsent(activity, treatment.underAgeOfConsent) { onConsentChanged() }
    }

    /** Requisição de anúncio, ou null se não for permitido agora. */
    fun requestFor(format: AdFormat): AdRequest? {
        val decision = AdRequestGate.decide(adContext.value, format)
        if (decision !is AdDecision.Allowed) return null
        return AdRequest.Builder().apply {
            if (decision.treatment.nonPersonalized) {
                addNetworkExtrasBundle(AdMobAdapter::class.java, Bundle().apply { putString("npa", "1") })
            }
        }.build()
    }

    fun onGameFinished() {
        pacing.onGameFinished()
        preloadInterstitial()
    }

    /**
     * Mostra o intersticial numa transição natural (depois do resultado do quiz), se as regras deixarem.
     * [onContinue] sempre é chamado, com ou sem anúncio.
     */
    fun maybeShowInterstitial(activity: Activity, onContinue: () -> Unit) {
        val ad = interstitial
        val allowed = AdRequestGate.decide(adContext.value, AdFormat.INTERSTITIAL) is AdDecision.Allowed
        if (ad == null || !allowed || !pacing.shouldShow(time.nowMs())) {
            if (!allowed) interstitial = null
            onContinue()
            return
        }
        interstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() = pacing.onShown(time.nowMs())
            override fun onAdDismissedFullScreenContent() = onContinue()
            override fun onAdFailedToShowFullScreenContent(error: AdError) = onContinue()
        }
        ad.show(activity)
    }

    /** Reabre as opções de privacidade do UMP e reaplica as regras com o novo estado. */
    fun showPrivacyOptions(activity: Activity, onDone: () -> Unit) {
        consent.showPrivacyOptions(activity) {
            onConsentChanged()
            onDone()
        }
    }

    /**
     * Revoga tudo: apaga as escolhas do UMP, para de pedir anúncios na hora, reaplica o tratamento
     * infantil e pergunta de novo, como na primeira abertura.
     */
    fun resetConsent(activity: Activity) {
        consent.reset()
        interstitial = null
        started = false
        start(activity)
    }

    private fun applyTreatment(t: AdTreatment) {
        runCatching {
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder()
                    .setTagForChildDirectedTreatment(
                        if (t.childDirected) RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE
                        else RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE,
                    )
                    .setTagForUnderAgeOfConsent(
                        if (t.underAgeOfConsent) RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE
                        else RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE,
                    )
                    .setMaxAdContentRating(t.maxAdContentRating)
                    .build(),
            )
            appliedTreatment.value = t
        }.onFailure { Log.w(TAG, "Não foi possível aplicar as regras de anúncios", it) }
    }

    private fun onConsentChanged() {
        if (!consent.state.value.canRequestAds) {
            interstitial = null
            return
        }
        if (sdkReady.value || appliedTreatment.value == null) {
            preloadInterstitial()
            return
        }
        scope.launch(Dispatchers.IO) {
            runCatching {
                MobileAds.initialize(appContext) {
                    sdkReady.value = true
                    scope.launch(Dispatchers.Main) { preloadInterstitial() }
                }
            }.onFailure { Log.w(TAG, "AdMob indisponível", it) }
        }
    }

    private fun preloadInterstitial() {
        if (interstitial != null || interstitialLoading) return
        val request = requestFor(AdFormat.INTERSTITIAL) ?: return
        interstitialLoading = true
        scope.launch {
            withContext(Dispatchers.Main) {
                InterstitialAd.load(
                    appContext,
                    config.unitFor(AdFormat.INTERSTITIAL),
                    request,
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(ad: InterstitialAd) {
                            interstitial = ad
                            interstitialLoading = false
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            interstitialLoading = false
                        }
                    },
                )
            }
        }
    }

    private companion object {
        const val TAG = "Ads"
    }
}
