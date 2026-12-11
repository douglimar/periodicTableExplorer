package br.com.ddmsoftware.periodictableexplorer.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import br.com.ddmsoftware.periodictableexplorer.data.entities.QuizSessionEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.UserStatisticsEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class QuizDao {
    @Query("SELECT * FROM quiz_sessions ORDER BY finishedAtEpochMs DESC LIMIT :limit")
    abstract fun observeRecentSessions(limit: Int): Flow<List<QuizSessionEntity>>

    @Query("SELECT * FROM user_statistics")
    abstract fun observeStatistics(): Flow<List<UserStatisticsEntity>>

    @Query("SELECT * FROM user_statistics WHERE difficulty = :difficulty")
    abstract suspend fun statisticsFor(difficulty: String): UserStatisticsEntity?

    @Insert
    abstract suspend fun insertSession(session: QuizSessionEntity): Long

    @Upsert
    abstract suspend fun upsertStatistics(stats: UserStatisticsEntity)

    @Query("DELETE FROM quiz_sessions")
    abstract suspend fun deleteAllSessions()

    @Query("DELETE FROM user_statistics")
    abstract suspend fun deleteAllStatistics()

    /** Registra a partida e atualiza os totais na mesma transação. */
    @Transaction
    open suspend fun recordSession(session: QuizSessionEntity) {
        insertSession(session)
        val current = statisticsFor(session.difficulty) ?: UserStatisticsEntity(session.difficulty)
        upsertStatistics(
            current.copy(
                gamesPlayed = current.gamesPlayed + 1,
                bestScore = maxOf(current.bestScore, session.score),
                totalCorrect = current.totalCorrect + session.correct,
                totalWrong = current.totalWrong + session.wrong,
                bestStreak = maxOf(current.bestStreak, session.bestStreak),
            ),
        )
    }

    @Transaction
    open suspend fun clearAll() {
        deleteAllSessions()
        deleteAllStatistics()
    }
}
