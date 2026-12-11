package br.com.ddmsoftware.periodictableexplorer

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.ddmsoftware.periodictableexplorer.ads.manager.AdsManager
import br.com.ddmsoftware.periodictableexplorer.presentation.MainViewModel
import br.com.ddmsoftware.periodictableexplorer.presentation.navigation.PeriodicTableExplorerNavHost
import br.com.ddmsoftware.periodictableexplorer.presentation.theme.PeriodicTableExplorerTheme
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
            PeriodicTableExplorerTheme(themeMode = prefs.value.themeMode) {
                PeriodicTableExplorerNavHost()
            }
        }
    }
}
