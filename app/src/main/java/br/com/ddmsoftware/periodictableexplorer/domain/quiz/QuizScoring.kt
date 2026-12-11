package br.com.ddmsoftware.periodictableexplorer.domain.quiz

/**
 * Regras de pontuação: +10 por acerto; a cada 5 acertos seguidos, +5 de bônus;
 * erro ou tempo esgotado valem zero e zeram a sequência.
 */
data class ScoreState(
    val score: Int = 0,
    val correct: Int = 0,
    val wrong: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
) {
    val answered: Int get() = correct + wrong
    val accuracyPercent: Int get() = if (answered == 0) 0 else (correct * 100 + answered / 2) / answered

    fun onCorrect(): ScoreState {
        val newStreak = streak + 1
        val bonus = if (newStreak % STREAK_FOR_BONUS == 0) STREAK_BONUS else 0
        return copy(
            score = score + POINTS_PER_CORRECT + bonus,
            correct = correct + 1,
            streak = newStreak,
            bestStreak = maxOf(bestStreak, newStreak),
        )
    }

    fun onWrong(): ScoreState = copy(wrong = wrong + 1, streak = 0)

    companion object {
        const val POINTS_PER_CORRECT = 10
        const val STREAK_FOR_BONUS = 5
        const val STREAK_BONUS = 5
    }
}
