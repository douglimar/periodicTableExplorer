package com.periodicexplorer

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.periodicexplorer.presentation.MainViewModel
import com.periodicexplorer.presentation.navigation.PeriodicExplorerNavHost
import com.periodicexplorer.presentation.theme.PeriodicExplorerTheme
import dagger.hilt.android.AndroidEntryPoint

/** AppCompatActivity permite trocar o idioma do app em tempo de execução (etapa 3). */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = viewModel.preferences.collectAsStateWithLifecycle()
            PeriodicExplorerTheme(themeMode = prefs.value.themeMode) {
                PeriodicExplorerNavHost()
            }
        }
    }
}
