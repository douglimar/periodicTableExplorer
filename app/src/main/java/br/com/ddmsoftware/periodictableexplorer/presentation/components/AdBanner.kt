package br.com.ddmsoftware.periodictableexplorer.presentation.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.ads.config.AdFormat
import br.com.ddmsoftware.periodictableexplorer.ads.manager.AdsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AdBannerViewModel @Inject constructor(val ads: AdsManager) : ViewModel()

/**
 * Banner em área própria, identificado como "Anúncio" e separado dos controles.
 * Sem permissão, sem internet ou se o anúncio falhar, não ocupa espaço nenhum.
 */
@Composable
fun AdBanner(modifier: Modifier = Modifier, viewModel: AdBannerViewModel = hiltViewModel()) {
    val allowed by viewModel.ads.bannerAllowed.collectAsStateWithLifecycle()
    if (!allowed) return
    BoxWithConstraints(modifier.fillMaxWidth().testTag("ad_banner"), contentAlignment = Alignment.Center) {
        val widthDp = maxWidth.value.toInt()
        var loaded by remember { mutableStateOf(false) }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (loaded) {
                Text(
                    stringResource(R.string.ad_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                )
            }
            AndroidView(
                factory = { ctx ->
                    AdView(ctx).apply {
                        setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, widthDp))
                        adUnitId = viewModel.ads.config.unitFor(AdFormat.BANNER)
                        adListener = object : AdListener() {
                            override fun onAdLoaded() { loaded = true }
                            override fun onAdFailedToLoad(error: LoadAdError) { loaded = false }
                        }
                        viewModel.ads.requestFor(AdFormat.BANNER)?.let { loadAd(it) }
                    }
                },
                onRelease = { it.destroy() },
                modifier = if (loaded) Modifier.padding(bottom = 8.dp) else Modifier.height(0.dp),
            )
        }
    }
}

fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
