package br.com.ddmsoftware.periodictableexplorer.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/*
 * Dados do usuário. Ficam em tabelas próprias, sem chave estrangeira para o conteúdo,
 * para que atualizações dos dados científicos nunca apaguem favoritos ou estatísticas.
 */

@Entity(tableName = "favorite_elements", primaryKeys = ["atomicNumber"])
data class FavoriteElementEntity(
    val atomicNumber: Int,
    val addedAtEpochMs: Long,
    /** Reservado para anotações pessoais futuras. */
    val note: String? = null,
)

/** Uma partida concluída do quiz (histórico). */
@Entity(tableName = "quiz_sessions", indices = [Index("finishedAtEpochMs")])
data class QuizSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val difficulty: String,
    val score: Int,
    val correct: Int,
    val wrong: Int,
    val bestStreak: Int,
    val durationMs: Long,
    val timerEnabled: Boolean,
    val finishedAtEpochMs: Long,
)

/** Totais acumulados por dificuldade. */
@Entity(tableName = "user_statistics", primaryKeys = ["difficulty"])
data class UserStatisticsEntity(
    val difficulty: String,
    val gamesPlayed: Int = 0,
    val bestScore: Int = 0,
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    val bestStreak: Int = 0,
)
