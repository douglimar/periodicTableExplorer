package com.periodicexplorer.data.repository

import com.periodicexplorer.data.dao.FavoriteDao
import com.periodicexplorer.data.dao.QuizDao
import com.periodicexplorer.data.entities.FavoriteElementEntity
import com.periodicexplorer.data.entities.QuizSessionEntity
import com.periodicexplorer.data.seed.TimeSource
import com.periodicexplorer.domain.quiz.Difficulty
import com.periodicexplorer.domain.repository.DifficultyStatistics
import com.periodicexplorer.domain.repository.FavoritesRepository
import com.periodicexplorer.domain.repository.QuizRepository
import com.periodicexplorer.domain.repository.QuizSessionRecord
import com.periodicexplorer.domain.repository.QuizStatistics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavoritesRepositoryImpl @Inject constructor(
    private val dao: FavoriteDao,
    private val timeSource: TimeSource,
) : FavoritesRepository {
    override fun observeFavoriteNumbers(): Flow<Set<Int>> =
        dao.observeFavorites().map { list -> list.map { it.atomicNumber }.toSet() }

    override suspend fun setFavorite(atomicNumber: Int, favorite: Boolean) {
        if (favorite) dao.upsert(FavoriteElementEntity(atomicNumber, timeSource.nowMs()))
        else dao.delete(atomicNumber)
    }

    override suspend fun clearAll() = dao.deleteAll()
}

class QuizRepositoryImpl @Inject constructor(
    private val dao: QuizDao,
) : QuizRepository {
    override fun observeStatistics(historyLimit: Int): Flow<QuizStatistics> =
        combine(dao.observeStatistics(), dao.observeRecentSessions(historyLimit)) { stats, sessions ->
            val byDifficulty = Difficulty.entries.associateWith { d ->
                stats.firstOrNull { it.difficulty == d.name }?.let {
                    DifficultyStatistics(d, it.gamesPlayed, it.bestScore, it.totalCorrect, it.totalWrong, it.bestStreak)
                } ?: DifficultyStatistics(d)
            }
            QuizStatistics(
                byDifficulty = byDifficulty,
                recentSessions = sessions.mapNotNull { s ->
                    val d = Difficulty.entries.firstOrNull { it.name == s.difficulty } ?: return@mapNotNull null
                    QuizSessionRecord(d, s.score, s.correct, s.wrong, s.bestStreak, s.durationMs, s.timerEnabled, s.finishedAtEpochMs)
                },
            )
        }

    override suspend fun recordSession(record: QuizSessionRecord) {
        dao.recordSession(
            QuizSessionEntity(
                difficulty = record.difficulty.name,
                score = record.score,
                correct = record.correct,
                wrong = record.wrong,
                bestStreak = record.bestStreak,
                durationMs = record.durationMs,
                timerEnabled = record.timerEnabled,
                finishedAtEpochMs = record.finishedAtEpochMs,
            ),
        )
    }

    override suspend fun clearAll() = dao.clearAll()
}
