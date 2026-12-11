package br.com.ddmsoftware.periodictableexplorer.ads

import br.com.ddmsoftware.periodictableexplorer.ads.child_safety.AgeGroup
import br.com.ddmsoftware.periodictableexplorer.ads.child_safety.ChildSafetyPolicy
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdFormat
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdUnitIds
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdsConfig
import br.com.ddmsoftware.periodictableexplorer.ads.config.AudienceMode
import br.com.ddmsoftware.periodictableexplorer.ads.consent.ConsentState
import br.com.ddmsoftware.periodictableexplorer.ads.manager.AdContext
import br.com.ddmsoftware.periodictableexplorer.ads.manager.AdDecision
import br.com.ddmsoftware.periodictableexplorer.ads.manager.AdRequestGate
import br.com.ddmsoftware.periodictableexplorer.ads.manager.BlockReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cenários da seção 12.11 da especificação. Cada teste diz qual cenário cobre. */
class ChildAdsScenariosTest {

    private val units = AdUnitIds("banner", "interstitial", "rewarded")
    private val mixed = AdsConfig(enabled = true, testMode = true, units = units, audience = AudienceMode.MIXED)
    private val childrenOnly = mixed.copy(audience = AudienceMode.CHILDREN_ONLY)
    private val granted = ConsentState(resolved = true, canRequestAds = true)

    private fun ctx(
        config: AdsConfig = mixed,
        consent: ConsentState = granted,
        age: AgeGroup = AgeGroup.UNKNOWN,
        sdkReady: Boolean = true,
        online: Boolean = true,
        treatmentApplied: Boolean = true,
    ) = AdContext(
        config = config,
        consent = consent,
        appliedTreatment = if (treatmentApplied) ChildSafetyPolicy.treatmentFor(config, age) else null,
        sdkReady = sdkReady,
        online = online,
    )

    private fun blockedBy(c: AdContext, format: AdFormat = AdFormat.BANNER) =
        (AdRequestGate.decide(c, format) as? AdDecision.Blocked)?.reason

    // 1. Usuário identificado como criança
    @Test fun childGetsChildTreatment() {
        val t = ChildSafetyPolicy.treatmentFor(mixed, AgeGroup.CHILD)
        assertTrue(t.childDirected)
        assertTrue(t.underAgeOfConsent)
        assertTrue(t.nonPersonalized)
        assertEquals("G", t.maxAdContentRating)
        assertFalse(AdFormat.REWARDED in t.allowedFormats)
    }

    // 2. Idade desconhecida (o caso real do app: não há tela de idade)
    @Test fun unknownAgeIsTreatedAsChild() {
        val t = ChildSafetyPolicy.treatmentFor(mixed, AgeGroup.UNKNOWN)
        assertTrue(t.childDirected)
        assertTrue(t.underAgeOfConsent)
        assertEquals("G", t.maxAdContentRating)
        assertTrue(t.nonPersonalized)
    }

    // 3. Adulto em público misto
    @Test fun adultInMixedAudienceIsNotChildDirected() {
        val t = ChildSafetyPolicy.treatmentFor(mixed, AgeGroup.ADULT)
        assertFalse(t.childDirected)
        assertFalse(t.underAgeOfConsent)
        // Mesmo para adultos o app continua pedindo anúncios não personalizados.
        assertTrue(t.nonPersonalized)
    }

    // 4. App só para crianças: idade informada não muda nada
    @Test fun childrenOnlyAppAlwaysChildDirected() {
        AgeGroup.entries.forEach { age ->
            val t = ChildSafetyPolicy.treatmentFor(childrenOnly, age)
            assertTrue("$age", t.childDirected && t.underAgeOfConsent && t.maxAdContentRating == "G")
        }
    }

    // 5. Público misto: só um adulto confirmado sai do tratamento infantil
    @Test fun mixedAudienceDependsOnAge() {
        assertTrue(ChildSafetyPolicy.treatmentFor(mixed, AgeGroup.CHILD).childDirected)
        assertTrue(ChildSafetyPolicy.treatmentFor(mixed, AgeGroup.UNKNOWN).childDirected)
        assertFalse(ChildSafetyPolicy.treatmentFor(mixed, AgeGroup.ADULT).childDirected)
    }

    // 6. Consentimento concedido
    @Test fun consentGrantedAllowsBannerAndInterstitial() {
        assertTrue(AdRequestGate.decide(ctx(), AdFormat.BANNER) is AdDecision.Allowed)
        assertTrue(AdRequestGate.decide(ctx(), AdFormat.INTERSTITIAL) is AdDecision.Allowed)
    }

    // 7. Consentimento negado
    @Test fun consentDeniedBlocksAds() {
        val denied = ConsentState(resolved = true, canRequestAds = false)
        assertEquals(BlockReason.CONSENT_NOT_GIVEN, blockedBy(ctx(consent = denied)))
        assertEquals(BlockReason.CONSENT_NOT_GIVEN, blockedBy(ctx(consent = denied), AdFormat.INTERSTITIAL))
    }

    // 8. Consentimento revogado: a mesma sessão passa a bloquear na hora
    @Test fun revokedConsentStopsNewRequests() {
        val before = ctx()
        assertTrue(AdRequestGate.decide(before, AdFormat.INTERSTITIAL) is AdDecision.Allowed)
        val after = before.copy(consent = ConsentState(resolved = true, canRequestAds = false, privacyOptionsRequired = true))
        assertEquals(BlockReason.CONSENT_NOT_GIVEN, blockedBy(after))
        assertEquals(BlockReason.CONSENT_NOT_GIVEN, blockedBy(after, AdFormat.INTERSTITIAL))
    }

    // 9. Sem resposta ao pedido de consentimento
    @Test fun pendingConsentBlocksAds() {
        assertEquals(BlockReason.CONSENT_PENDING, blockedBy(ctx(consent = ConsentState())))
    }

    // 10. UMP indisponível: vale o que o UMP já sabia; sem histórico, bloqueia
    @Test fun umpUnavailable() {
        val noHistory = ConsentState(resolved = true, canRequestAds = false, umpError = true)
        assertEquals(BlockReason.CONSENT_NOT_GIVEN, blockedBy(ctx(consent = noHistory)))
        val cachedConsent = ConsentState(resolved = true, canRequestAds = true, umpError = true)
        assertTrue(AdRequestGate.decide(ctx(consent = cachedConsent), AdFormat.BANNER) is AdDecision.Allowed)
    }

    // 11. AdMob indisponível
    @Test fun adMobUnavailableBlocksQuietly() {
        assertEquals(BlockReason.SDK_NOT_READY, blockedBy(ctx(sdkReady = false)))
    }

    // 12. Sem internet
    @Test fun offlineHidesAds() {
        assertEquals(BlockReason.OFFLINE, blockedBy(ctx(online = false)))
    }

    // 13. Alteração de preferências: a decisão é sempre recalculada com o estado novo do UMP
    @Test fun preferenceChangeIsReevaluated() {
        val denied = ctx(consent = ConsentState(resolved = true, canRequestAds = false, privacyOptionsRequired = true))
        assertEquals(BlockReason.CONSENT_NOT_GIVEN, blockedBy(denied))
        val regranted = denied.copy(consent = granted.copy(privacyOptionsRequired = true))
        assertTrue(AdRequestGate.decide(regranted, AdFormat.BANNER) is AdDecision.Allowed)
    }

    // Nenhuma requisição antes de aplicar as regras para crianças
    @Test fun noRequestBeforeTreatmentIsApplied() {
        assertEquals(BlockReason.TREATMENT_NOT_APPLIED, blockedBy(ctx(treatmentApplied = false)))
    }

    @Test fun rewardedNeverShownToChildrenOrUnknownAge() {
        val withRewarded = mixed.copy(rewardedEnabled = true)
        listOf(AgeGroup.CHILD, AgeGroup.UNKNOWN).forEach { age ->
            assertEquals(BlockReason.FORMAT_NOT_ALLOWED, blockedBy(ctx(config = withRewarded, age = age), AdFormat.REWARDED))
        }
        assertEquals(
            BlockReason.FORMAT_NOT_ALLOWED,
            blockedBy(ctx(config = childrenOnly.copy(rewardedEnabled = true), age = AgeGroup.ADULT), AdFormat.REWARDED),
        )
        // Configuração padrão do app: recompensado desligado para todos.
        assertEquals(BlockReason.FORMAT_NOT_ALLOWED, blockedBy(ctx(age = AgeGroup.ADULT), AdFormat.REWARDED))
    }

    @Test fun interstitialCanBeTurnedOff() {
        val c = ctx(config = mixed.copy(interstitialEnabled = false))
        assertEquals(BlockReason.FORMAT_NOT_ALLOWED, blockedBy(c, AdFormat.INTERSTITIAL))
        assertTrue(AdRequestGate.decide(c, AdFormat.BANNER) is AdDecision.Allowed)
    }

    @Test fun adsDisabledInBuildBlocksEverything() {
        val c = ctx(config = mixed.copy(enabled = false))
        AdFormat.entries.forEach { assertEquals(BlockReason.ADS_DISABLED, blockedBy(c, it)) }
    }

    @Test fun appConfigIsMixedAudienceWithoutRewarded() {
        // Espelha AdsConfig.fromBuild(): público misto, recompensado desligado, classificação G.
        val defaults = AdsConfig(enabled = true, testMode = false, units = units, audience = AudienceMode.MIXED)
        assertFalse(defaults.rewardedEnabled)
        assertEquals("G", defaults.maxAdContentRating)
    }
}
