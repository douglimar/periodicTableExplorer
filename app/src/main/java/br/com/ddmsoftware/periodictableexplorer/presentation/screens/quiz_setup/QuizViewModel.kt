package br.com.ddmsoftware.periodictableexplorer.presentation.screens.quiz_setup

import android.app.Activity
import androidx.lifecycle.ViewModel
import br.com.ddmsoftware.periodictableexplorer.ads.manager.AdsManager
import androidx.lifecycle.viewModelScope
import br.com.ddmsoftware.periodictableexplorer.data.preferences.UserPreferencesRepository
import br.com.ddmsoftware.periodictableexplorer.data.seed.TimeSource
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.Difficulty
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.QuizGenerator
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.QuizQuestion
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.ScoreState
import br.com.ddmsoftware.periodictableexplorer.domain.repository.QuizRepository
import br.com.ddmsoftware.periodictableexplorer.domain.repository.QuizSessionRecord
import br.com.ddmsoftware.periodictableexplorer.domain.repository.QuizStatistics
import br.com.ddmsoftware.periodictableexplorer.domain.usecase.ObserveElementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AnswerOutcome { CORRECT, WRONG, TIME_UP }

sealed interface QuizPhase {
    data object Setup : QuizPhase

    data class Playing(
        val difficulty: Difficulty,
        val questions: List<QuizQuestion>,
        val index: Int = 0,
        val selectedIndex: Int? = null,
        val outcome: AnswerOutcome? = null,
        val score: ScoreState = ScoreState(),
        val timerEnabled: Boolean,
        val secondsLeft: Int,
        val bonusEarned: Boolean = false,
    ) : QuizPhase {
        val question: QuizQuestion get() = questions[index]
        val revealed: Boolean get() = outcome != null
        val isLast: Boolean get() = index == questions.lastIndex
    }

    data class Result(
        val difficulty: Difficulty,
        val score: ScoreState,
        val totalQuestions: Int,
        val durationMs: Long,
        val newRecord: Boolean,
    ) : QuizPhase
}

/**
 * Controla uma partida do quiz. O estado fica no ViewModel, então a partida sobrevive à rotação
 * da tela; o cronômetro só corre enquanto a pergunta está aberta.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class QuizViewModel @Inject constructor(
    observeElements: ObserveElementsUseCase,
    private val preferences: UserPreferencesRepository,
    private val quizRepository: QuizRepository,
    private val timeSource: TimeSource,
    private val ads: AdsManager,
) : ViewModel() {

    private val localeTag = MutableStateFlow<String?>(null)
    private val elements: StateFlow<List<Element>> = localeTag.filterNotNull()
        .flatMapLatest { observeElements(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _phase = MutableStateFlow<QuizPhase>(QuizPhase.Setup)
    val phase: StateFlow<QuizPhase> = _phase.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.EASY)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    val timerEnabled: StateFlow<Boolean> = preferences.preferences
        .map { it.quizTimerEnabled }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val statistics: StateFlow<QuizStatistics?> = quizRepository.observeStatistics()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private var timerJob: Job? = null
    private var startedAtMs = 0L

    fun onLocaleChanged(tag: String) { localeTag.value = tag }

    fun selectDifficulty(d: Difficulty) { _selectedDifficulty.value = d }

    fun setTimerEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setQuizTimerEnabled(enabled) }
    }

    fun canStart(): Boolean = elements.value.isNotEmpty()

    fun start(difficulty: Difficulty = _selectedDifficulty.value) {
        val pool = elements.value
        if (pool.isEmpty()) return
        _selectedDifficulty.value = difficulty
        val questions = QuizGenerator(pool).generateRound(difficulty)
        startedAtMs = timeSource.nowMs()
        _phase.value = QuizPhase.Playing(
            difficulty = difficulty,
            questions = questions,
            timerEnabled = timerEnabled.value,
            secondsLeft = difficulty.timerSeconds,
        )
        startTimer()
    }

    fun answer(optionIndex: Int) {
        val p = _phase.value as? QuizPhase.Playing ?: return
        if (p.revealed) return
        timerJob?.cancel()
        val correct = optionIndex == p.question.correctIndex
        val newScore = if (correct) p.score.onCorrect() else p.score.onWrong()
        _phase.value = p.copy(
            selectedIndex = optionIndex,
            outcome = if (correct) AnswerOutcome.CORRECT else AnswerOutcome.WRONG,
            score = newScore,
            bonusEarned = newScore.score - p.score.score > ScoreState.POINTS_PER_CORRECT,
        )
    }

    fun next() {
        val p = _phase.value as? QuizPhase.Playing ?: return
        if (!p.revealed) return
        if (p.isLast) {
            finish(p)
        } else {
            _phase.value = p.copy(
                index = p.index + 1,
                selectedIndex = null,
                outcome = null,
                secondsLeft = p.difficulty.timerSeconds,
                bonusEarned = false,
            )
            startTimer()
        }
    }

    fun quit() {
        timerJob?.cancel()
        _phase.value = QuizPhase.Setup
    }

    fun backToSetup() = quit()

    /**
     * Ações da tela de resultado. A partida já terminou, então é uma transição natural:
     * o AdsManager pode mostrar um intersticial (respeitando frequência e regras para crianças).
     */
    fun leaveResult(activity: Activity?, action: () -> Unit) {
        if (activity == null) action() else ads.maybeShowInterstitial(activity, action)
    }

    private fun finish(p: QuizPhase.Playing) {
        timerJob?.cancel()
        ads.onGameFinished()
        val duration = timeSource.nowMs() - startedAtMs
        val previousBest = statistics.value?.byDifficulty?.get(p.difficulty)?.bestScore ?: 0
        val previousGames = statistics.value?.byDifficulty?.get(p.difficulty)?.gamesPlayed ?: 0
        _phase.value = QuizPhase.Result(
            difficulty = p.difficulty,
            score = p.score,
            totalQuestions = p.questions.size,
            durationMs = duration,
            newRecord = p.score.score > previousBest && previousGames > 0,
        )
        viewModelScope.launch {
            quizRepository.recordSession(
                QuizSessionRecord(
                    difficulty = p.difficulty,
                    score = p.score.score,
                    correct = p.score.correct,
                    wrong = p.score.wrong,
                    bestStreak = p.score.bestStreak,
                    durationMs = duration,
                    timerEnabled = p.timerEnabled,
                    finishedAtEpochMs = timeSource.nowMs(),
                ),
            )
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        val p = _phase.value as? QuizPhase.Playing ?: return
        if (!p.timerEnabled) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000)
                val current = _phase.value as? QuizPhase.Playing ?: return@launch
                if (current.revealed) return@launch
                val left = current.secondsLeft - 1
                if (left <= 0) {
                    _phase.update {
                        current.copy(secondsLeft = 0, outcome = AnswerOutcome.TIME_UP, score = current.score.onWrong())
                    }
                    return@launch
                }
                _phase.value = current.copy(secondsLeft = left)
            }
        }
    }
}
