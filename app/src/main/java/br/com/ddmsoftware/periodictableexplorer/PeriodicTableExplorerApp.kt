package br.com.ddmsoftware.periodictableexplorer

import android.app.Application
import android.util.Log
import br.com.ddmsoftware.periodictableexplorer.data.seed.ContentSeeder
import br.com.ddmsoftware.periodictableexplorer.di.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class PeriodicTableExplorerApp : Application() {

    @Inject lateinit var contentSeeder: ContentSeeder

    @Inject @ApplicationScope lateinit var appScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        // Carrega o conteúdo empacotado no Room (idempotente, sem internet).
        appScope.launch(Dispatchers.IO) {
            runCatching { contentSeeder.seedIfNeeded() }
                .onFailure { Log.e(TAG, "Falha ao carregar o conteúdo local", it) }
        }
    }

    private companion object {
        const val TAG = "PeriodicTableExplorer"
    }
}
