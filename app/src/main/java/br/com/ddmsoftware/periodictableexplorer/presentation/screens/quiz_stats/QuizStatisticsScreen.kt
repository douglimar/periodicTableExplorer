package br.com.ddmsoftware.periodictableexplorer.presentation.screens.quiz_stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.domain.repository.DifficultyStatistics
import br.com.ddmsoftware.periodictableexplorer.domain.repository.QuizRepository
import br.com.ddmsoftware.periodictableexplorer.domain.repository.QuizStatistics
import br.com.ddmsoftware.periodictableexplorer.localization.currentUiLocale
import br.com.ddmsoftware.periodictableexplorer.presentation.components.labelRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.text.DateFormat
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class QuizStatisticsViewModel @Inject constructor(repository: QuizRepository) : ViewModel() {
    val statistics: StateFlow<QuizStatistics?> = repository.observeStatistics(historyLimit = 50)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizStatisticsScreen(onBack: () -> Unit, viewModel: QuizStatisticsViewModel = hiltViewModel()) {
    val stats by viewModel.statistics.collectAsStateWithLifecycle()
    val locale = currentUiLocale()
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.stats_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.detail_back)) }
            },
        )
        val s = stats ?: return@Column
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("stats_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatsCard(null, s.overall)
            Text(stringResource(R.string.stats_by_difficulty), style = MaterialTheme.typography.titleMedium)
            s.byDifficulty.values.forEach { StatsCard(stringResource(it.difficulty.labelRes()), it) }

            Text(stringResource(R.string.stats_history), style = MaterialTheme.typography.titleMedium)
            if (s.recentSessions.isEmpty()) {
                Text(stringResource(R.string.stats_history_empty))
            } else {
                val fmt = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, locale)
                s.recentSessions.forEach { r ->
                    Text(
                        "${fmt.format(Date(r.finishedAtEpochMs))} — " + stringResource(
                            R.string.stats_history_item,
                            stringResource(r.difficulty.labelRes()),
                            r.score,
                            r.correct,
                            r.correct + r.wrong,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsCard(title: String?, s: DifficultyStatistics) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Line(stringResource(R.string.stats_games), s.gamesPlayed.toString())
            Line(stringResource(R.string.stats_best_score), s.bestScore.toString())
            Line(stringResource(R.string.stats_correct), s.totalCorrect.toString())
            Line(stringResource(R.string.stats_wrong), s.totalWrong.toString())
            Line(stringResource(R.string.stats_accuracy), "${s.accuracyPercent}%")
            Line(stringResource(R.string.result_best_streak), s.bestStreak.toString())
        }
    }
}

@Composable
private fun Line(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
