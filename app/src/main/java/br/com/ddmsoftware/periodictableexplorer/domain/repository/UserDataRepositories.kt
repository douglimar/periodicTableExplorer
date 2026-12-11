package br.com.ddmsoftware.periodictableexplorer.domain.repository

import br.com.ddmsoftware.periodictableexplorer.domain.quiz.Difficulty
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observeFavoriteNumbers(): Flow<Set<Int>>
    suspend fun setFavorite(atomicNumber: Int, favorite: Boolean)
    suspend fun clearAll()
}

data class QuizSessionRecord(
    val difficulty: Difficulty,
    val score: Int,
    val correct: Int,
    val wrong: Int,
    val bestStreak: Int,
    val durationMs: Long,
    val timerEnabled: Boolean,
    val finishedAtEpochMs: Long,
)

data class DifficultyStatistics(
    val difficulty: Difficulty,
    val gamesPlayed: Int = 0,
    val bestScore: Int = 0,
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    val bestStreak: Int = 0,
) {
    val accuracyPercent: Int
        get() {
            val total = totalCorrect + totalWrong
            return if (total == 0) 0 else (totalCorrect * 100 + total / 2) / total
        }
}

data class QuizStatistics(
    val byDifficulty: Map<Difficulty, DifficultyStatistics>,
    val recentSessions: List<QuizSessionRecord>,
) {
    val overall: DifficultyStatistics
        get() = byDifficulty.values.fold(DifficultyStatistics(Difficulty.EASY)) { acc, s ->
            acc.copy(
                gamesPlayed = acc.gamesPlayed + s.gamesPlayed,
                bestScore = maxOf(acc.bestScore, s.bestScore),
                totalCorrect = acc.totalCorrect + s.totalCorrect,
                totalWrong = acc.totalWrong + s.totalWrong,
                bestStreak = maxOf(acc.bestStreak, s.bestStreak),
            )
        }
}

interface QuizRepository {
    fun observeStatistics(historyLimit: Int = 20): Flow<QuizStatistics>
    suspend fun recordSession(record: QuizSessionRecord)
    suspend fun clearAll()
}
