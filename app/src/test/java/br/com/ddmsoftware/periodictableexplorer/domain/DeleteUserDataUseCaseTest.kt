package br.com.ddmsoftware.periodictableexplorer.domain

import br.com.ddmsoftware.periodictableexplorer.data.preferences.UserPreferencesRepository
import br.com.ddmsoftware.periodictableexplorer.domain.repository.FavoritesRepository
import br.com.ddmsoftware.periodictableexplorer.domain.repository.QuizRepository
import br.com.ddmsoftware.periodictableexplorer.domain.usecase.DeleteUserDataUseCase
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

/** Cenário 14 da seção 12.11: pedido de exclusão de dados. */
class DeleteUserDataUseCaseTest {
    @Test fun erasesFavoritesQuizHistoryStatisticsAndPreferences() = runTest {
        val favorites = mockk<FavoritesRepository>(relaxed = true)
        val quiz = mockk<QuizRepository>(relaxed = true)
        val prefs = mockk<UserPreferencesRepository>(relaxed = true)

        DeleteUserDataUseCase(favorites, quiz, prefs)()

        coVerify(exactly = 1) { favorites.clearAll() }
        coVerify(exactly = 1) { quiz.clearAll() }
        coVerify(exactly = 1) { prefs.clear() }
    }
}
