package com.periodicexplorer.domain.usecase

import com.periodicexplorer.data.preferences.UserPreferencesRepository
import com.periodicexplorer.domain.repository.FavoritesRepository
import com.periodicexplorer.domain.repository.QuizRepository
import javax.inject.Inject

/**
 * Apaga todos os dados pessoais guardados no aparelho: favoritos, partidas, estatísticas e preferências.
 * O conteúdo científico (que não é dado pessoal) continua instalado. As escolhas de consentimento do UMP
 * são apagadas pelo AdsManager logo em seguida.
 */
class DeleteUserDataUseCase @Inject constructor(
    private val favorites: FavoritesRepository,
    private val quiz: QuizRepository,
    private val preferences: UserPreferencesRepository,
) {
    suspend operator fun invoke() {
        favorites.clearAll()
        quiz.clearAll()
        preferences.clear()
    }
}
