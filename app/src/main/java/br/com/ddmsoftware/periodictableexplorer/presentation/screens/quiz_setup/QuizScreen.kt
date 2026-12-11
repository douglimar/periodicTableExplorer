package br.com.ddmsoftware.periodictableexplorer.presentation.screens.quiz_setup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.presentation.components.AdBanner
import br.com.ddmsoftware.periodictableexplorer.presentation.components.findActivity
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.Difficulty
import br.com.ddmsoftware.periodictableexplorer.localization.currentContentLocaleTag
import br.com.ddmsoftware.periodictableexplorer.presentation.components.descriptionRes
import br.com.ddmsoftware.periodictableexplorer.presentation.components.labelRes

private val CorrectGreen = Color(0xFF1E7D32)
private val WrongRed = Color(0xFFB3261E)

@Composable
fun QuizScreen(
    onBackToTable: () -> Unit,
    onOpenStatistics: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val tag = currentContentLocaleTag()
    LaunchedEffect(tag) { viewModel.onLocaleChanged(tag) }
    val phase by viewModel.phase.collectAsStateWithLifecycle()

    when (val p = phase) {
        QuizPhase.Setup -> QuizSetupContent(viewModel, onOpenStatistics)
        is QuizPhase.Playing -> {
            BackHandler { viewModel.quit() }
            QuizGameContent(p, viewModel::answer, viewModel::next, viewModel::quit)
        }
        is QuizPhase.Result -> {
            BackHandler { viewModel.backToSetup() }
            val activity = LocalContext.current.findActivity()
            QuizResultContent(
                result = p,
                onPlayAgain = { viewModel.leaveResult(activity) { viewModel.start(p.difficulty) } },
                onChangeDifficulty = { viewModel.leaveResult(activity) { viewModel.backToSetup() } },
                onBackToTable = {
                    viewModel.leaveResult(activity) {
                        viewModel.backToSetup()
                        onBackToTable()
                    }
                },
            )
        }
    }
}

@Composable
private fun QuizSetupContent(viewModel: QuizViewModel, onOpenStatistics: () -> Unit) {
    val difficulty by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val timerEnabled by viewModel.timerEnabled.collectAsStateWithLifecycle()
    val stats by viewModel.statistics.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.quiz_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(stringResource(R.string.quiz_instructions), style = MaterialTheme.typography.bodyMedium)

        Text(stringResource(R.string.quiz_choose_difficulty), style = MaterialTheme.typography.titleMedium)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Difficulty.entries.forEach { d ->
                val best = stats?.byDifficulty?.get(d)?.bestScore ?: 0
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(selected = d == difficulty, onClick = { viewModel.selectDifficulty(d) }, role = Role.RadioButton)
                        .testTag("difficulty_${d.name.lowercase()}"),
                    border = if (d == difficulty) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = d == difficulty, onClick = null)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(stringResource(d.labelRes()), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(d.descriptionRes()), style = MaterialTheme.typography.bodySmall)
                            Text(
                                if (timerEnabled) stringResource(R.string.quiz_timer_seconds, d.timerSeconds)
                                else stringResource(R.string.quiz_timer_off),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(stringResource(R.string.quiz_best_score, best), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(value = timerEnabled, onValueChange = viewModel::setTimerEnabled, role = Role.Switch),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.quiz_timer_toggle), modifier = Modifier.weight(1f))
            Switch(checked = timerEnabled, onCheckedChange = null)
        }

        Button(
            onClick = { viewModel.start() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("quiz_start"),
        ) { Text(stringResource(R.string.quiz_start)) }

        stats?.let { s ->
            val overall = s.overall
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(12.dp).fillMaxWidth()) {
                    Text("${stringResource(R.string.stats_games)}: ${overall.gamesPlayed}")
                    Text("${stringResource(R.string.stats_best_score)}: ${overall.bestScore}")
                    Text("${stringResource(R.string.stats_accuracy)}: ${overall.accuracyPercent}%")
                }
            }
        }
        OutlinedButton(onClick = onOpenStatistics, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.quiz_stats_button))
        }
    }
}

@Composable
private fun QuizGameContent(
    p: QuizPhase.Playing,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onQuit: () -> Unit,
) {
    val q = p.question
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("quiz_game"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.quiz_question_progress, p.index + 1, p.questions.size),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(R.string.quiz_score, p.score.score),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.testTag("quiz_score"),
            )
        }
        LinearProgressIndicator(
            progress = { (p.index + 1f) / p.questions.size },
            modifier = Modifier.fillMaxWidth(),
        )
        if (p.timerEnabled) {
            val description = stringResource(R.string.quiz_time_left_description, p.secondsLeft)
            Text(
                stringResource(R.string.quiz_time_left, p.secondsLeft),
                style = MaterialTheme.typography.titleMedium,
                color = if (p.secondsLeft <= 5) WrongRed else MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { contentDescription = description }.testTag("quiz_timer"),
            )
        }

        Text(
            promptText(q),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }.testTag("quiz_prompt"),
        )

        val selectedLabel = stringResource(R.string.quiz_option_selected)
        val correctLabel = stringResource(R.string.quiz_option_correct)
        val wrongLabel = stringResource(R.string.quiz_option_wrong)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            q.options.forEachIndexed { i, option ->
                val isCorrect = i == q.correctIndex
                val isSelected = i == p.selectedIndex
                val border = when {
                    p.revealed && isCorrect -> BorderStroke(3.dp, CorrectGreen)
                    p.revealed && isSelected -> BorderStroke(3.dp, WrongRed)
                    isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                }
                val marker = when {
                    p.revealed && isCorrect -> "✓ "
                    p.revealed && isSelected -> "✗ "
                    else -> ""
                }
                val state = listOfNotNull(
                    selectedLabel.takeIf { isSelected },
                    correctLabel.takeIf { p.revealed && isCorrect },
                    wrongLabel.takeIf { p.revealed && isSelected && !isCorrect },
                ).joinToString(", ")
                OutlinedButton(
                    onClick = { onAnswer(i) },
                    enabled = !p.revealed,
                    border = border,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("quiz_option_$i")
                        .semantics { if (state.isNotEmpty()) stateDescription = state },
                ) {
                    Text(
                        marker + answerText(option),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (p.revealed) {
            val (title, color) = when (p.outcome) {
                AnswerOutcome.CORRECT -> stringResource(R.string.quiz_correct) to CorrectGreen
                AnswerOutcome.WRONG -> stringResource(R.string.quiz_wrong) to WrongRed
                else -> stringResource(R.string.quiz_time_up) to WrongRed
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }.testTag("quiz_feedback"),
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(title, color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    if (p.bonusEarned) Text(stringResource(R.string.quiz_bonus), fontWeight = FontWeight.SemiBold)
                    Text(explanationText(q), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("quiz_next")) {
                Text(stringResource(if (p.isLast) R.string.quiz_see_result else R.string.quiz_next))
            }
        }

        TextButton(onClick = onQuit, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.quiz_quit))
        }
    }
}

@Composable
private fun QuizResultContent(
    result: QuizPhase.Result,
    onPlayAgain: () -> Unit,
    onChangeDifficulty: () -> Unit,
    onBackToTable: () -> Unit,
) {
    val s = result.score
    val message = when {
        s.accuracyPercent >= 90 -> R.string.result_msg_excellent
        s.accuracyPercent >= 70 -> R.string.result_msg_good
        s.accuracyPercent >= 40 -> R.string.result_msg_ok
        else -> R.string.result_msg_low
    }
    val seconds = result.durationMs / 1000
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("quiz_result"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.result_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text(stringResource(result.difficulty.labelRes()), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.result_score, s.score),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("result_score"),
        )
        if (result.newRecord) Text(stringResource(R.string.result_new_record), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        Text(stringResource(message), style = MaterialTheme.typography.bodyLarge)

        Card(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ResultLine(stringResource(R.string.result_correct), "${s.correct}")
                ResultLine(stringResource(R.string.result_wrong), "${s.wrong}")
                ResultLine(stringResource(R.string.result_accuracy), "${s.accuracyPercent}%")
                ResultLine(stringResource(R.string.result_best_streak), "${s.bestStreak}")
                ResultLine(stringResource(R.string.result_time), "%d:%02d".format(seconds / 60, seconds % 60))
            }
        }

        Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("result_play_again")) {
            Text(stringResource(R.string.result_play_again))
        }
        OutlinedButton(onClick = onChangeDifficulty, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.result_change_difficulty))
        }
        OutlinedButton(onClick = onBackToTable, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.result_back_to_table))
        }
        // Banner só no resultado, abaixo de todos os botões e separado deles.
        Spacer(Modifier.height(16.dp))
        AdBanner()
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
