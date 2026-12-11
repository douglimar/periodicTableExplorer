package br.com.ddmsoftware.periodictableexplorer.domain.usecase

import br.com.ddmsoftware.periodictableexplorer.data.preferences.UserPreferencesRepository
import br.com.ddmsoftware.periodictableexplorer.domain.repository.FavoritesRepository
import br.com.ddmsoftware.periodictableexplorer.domain.repository.QuizRepository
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
