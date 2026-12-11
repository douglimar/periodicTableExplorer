package br.com.ddmsoftware.periodictableexplorer.ads.consent

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/** Estado de consentimento, sempre lido do UMP (o mecanismo oficial), nunca de uma cópia local. */
data class ConsentState(
    /** O UMP já respondeu nesta execução (com sucesso ou erro). */
    val resolved: Boolean = false,
    /** Resposta do UMP: true quando é permitido pedir anúncios nesta região e com estas escolhas. */
    val canRequestAds: Boolean = false,
    /** Existe formulário de privacidade que o usuário pode reabrir (ex.: Europa). */
    val privacyOptionsRequired: Boolean = false,
    /** O UMP falhou (sem internet, erro do SDK). */
    val umpError: Boolean = false,
)

interface ConsentManager {
    val state: StateFlow<ConsentState>

    /** Atualiza o consentimento e, se a região exigir, mostra o formulário. Nunca bloqueia o app. */
    fun gatherConsent(activity: Activity, underAgeOfConsent: Boolean, onDone: () -> Unit)

    /** Reabre as opções de privacidade do UMP (botão "Privacidade e preferências de anúncios"). */
    fun showPrivacyOptions(activity: Activity, onDone: () -> Unit)

    /** Apaga as escolhas guardadas pelo UMP (usado em "Apagar meus dados"). */
    fun reset()
}
