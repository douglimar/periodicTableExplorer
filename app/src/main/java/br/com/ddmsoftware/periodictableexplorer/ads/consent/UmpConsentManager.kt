package br.com.ddmsoftware.periodictableexplorer.ads.consent

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Implementação com o Google User Messaging Platform. */
@Singleton
class UmpConsentManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : ConsentManager {

    private val info: ConsentInformation by lazy { UserMessagingPlatform.getConsentInformation(context) }
    private val _state = MutableStateFlow(ConsentState())
    override val state: StateFlow<ConsentState> = _state.asStateFlow()

    override fun gatherConsent(activity: Activity, underAgeOfConsent: Boolean, onDone: () -> Unit) {
        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(underAgeOfConsent)
            .build()
        runCatching {
            info.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { error ->
                        if (error != null) Log.w(TAG, "Formulário de consentimento: ${error.message}")
                        publish(umpError = error != null)
                        onDone()
                    }
                },
                { error ->
                    Log.w(TAG, "UMP indisponível: ${error.message}")
                    publish(umpError = true)
                    onDone()
                },
            )
        }.onFailure {
            Log.w(TAG, "UMP falhou", it)
            publish(umpError = true)
            onDone()
        }
    }

    override fun showPrivacyOptions(activity: Activity, onDone: () -> Unit) {
        runCatching {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
                if (error != null) Log.w(TAG, "Opções de privacidade: ${error.message}")
                publish(umpError = error != null)
                onDone()
            }
        }.onFailure { onDone() }
    }

    override fun reset() {
        runCatching { info.reset() }
        _state.value = ConsentState(resolved = false)
    }

    private fun publish(umpError: Boolean) {
        _state.value = ConsentState(
            resolved = true,
            canRequestAds = runCatching { info.canRequestAds() }.getOrDefault(false),
            privacyOptionsRequired = runCatching {
                info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
            }.getOrDefault(false),
            umpError = umpError,
        )
    }

    private companion object {
        const val TAG = "Consent"
    }
}
