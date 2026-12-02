package com.periodicexplorer.domain

import com.periodicexplorer.data.preferences.UserPreferencesRepository
import com.periodicexplorer.domain.repository.FavoritesRepository
import com.periodicexplorer.domain.repository.QuizRepository
import com.periodicexplorer.domain.usecase.DeleteUserDataUseCase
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
