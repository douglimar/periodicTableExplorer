package com.periodicexplorer

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.periodicexplorer.ads.manager.AdsManager
import com.periodicexplorer.presentation.MainViewModel
import com.periodicexplorer.presentation.navigation.PeriodicExplorerNavHost
import com.periodicexplorer.presentation.theme.PeriodicExplorerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** AppCompatActivity permite trocar o idioma do app em tempo de execução. */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    @Inject lateinit var adsManager: AdsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Aplica as regras para crianças e consulta o consentimento antes de qualquer anúncio.
        // Não bloqueia: o conteúdo educacional abre na hora, com ou sem anúncios.
        adsManager.start(this)
        setContent {
            val prefs = viewModel.preferences.collectAsStateWithLifecycle()
            PeriodicExplorerTheme(themeMode = prefs.value.themeMode) {
                PeriodicExplorerNavHost()
            }
        }
    }
}
