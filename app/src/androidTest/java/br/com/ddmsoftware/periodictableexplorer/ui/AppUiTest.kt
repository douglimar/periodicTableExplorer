package br.com.ddmsoftware.periodictableexplorer.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.ddmsoftware.periodictableexplorer.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Fluxos principais no app real (banco local de verdade, anúncios de teste). */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppUiTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun waitForTable() = rule.waitUntilAtLeastOneExists(hasTestTag("element_1"), timeoutMillis = 20_000)

    @Test fun opensOnTableAndShowsElementDetails() {
        waitForTable()
        rule.onNodeWithTag("periodic_table_grid").assertIsDisplayed()
        rule.onNodeWithTag("element_1").performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("element_detail"), timeoutMillis = 5_000)
    }

    @Test fun searchFindsElementBySymbol() {
        waitForTable()
        rule.onNodeWithTag("search_field").performTextInput("Fe")
        rule.waitUntilAtLeastOneExists(hasTestTag("search_results"), timeoutMillis = 5_000)
    }

    @Test fun quizShowsFeedbackAfterAnswer() {
        waitForTable()
        rule.onNodeWithTag("nav_quiz").performClick()
        rule.onNodeWithTag("quiz_start").performScrollTo().performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("quiz_game"), timeoutMillis = 5_000)
        rule.onNodeWithTag("quiz_prompt").assertIsDisplayed()
        rule.onNodeWithTag("quiz_option_0").performScrollTo().performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("quiz_feedback"), timeoutMillis = 5_000)
        rule.onNodeWithTag("quiz_next").performScrollTo().assertIsDisplayed()
    }

    @Test fun privacyPolicyOpensFromSettings() {
        waitForTable()
        rule.onNodeWithTag("nav_settings").performClick()
        rule.onNodeWithTag("privacy_policy_button").performScrollTo().performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("privacy_policy"), timeoutMillis = 5_000)
    }

    @Test fun adPreferencesAndDeleteDataAreAvailable() {
        waitForTable()
        rule.onNodeWithTag("nav_settings").performClick()
        rule.onNodeWithTag("ad_privacy_button").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("delete_data_button").performScrollTo().performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("delete_confirm"), timeoutMillis = 5_000)
    }
}
