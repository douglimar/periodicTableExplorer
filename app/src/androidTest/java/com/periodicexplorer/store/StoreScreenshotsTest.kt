package com.periodicexplorer.store

import android.graphics.Bitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.periodicexplorer.MainActivity
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Capturas para a ficha da Play Store. Não roda no CI normal: só quando o workflow
 * "Capturas da Play Store" passa `-e storeShots full|dark` (veja store/README.md).
 * As imagens ficam em files/store/ do app e o workflow as copia com `run-as`.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class StoreScreenshotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val mode: String? = InstrumentationRegistry.getArguments().getString("storeShots")

    private val outDir: File by lazy {
        File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "store").apply { mkdirs() }
    }

    @Before fun onlyWhenRequested() = assumeTrue(mode == "full" || mode == "dark")

    private fun shot(name: String) {
        rule.waitForIdle()
        Thread.sleep(1_200)
        rule.waitForIdle()
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: error("screenshot falhou")
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitForTable() {
        rule.waitUntilAtLeastOneExists(hasTestTag("element_1"), timeoutMillis = 30_000)
    }

    private fun twoPane() = rule.onAllNodesWithTag("detail_pane").fetchSemanticsNodes().isNotEmpty()

    private fun openElement(number: Int) {
        rule.onNodeWithTag("element_$number").performScrollTo().performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("element_detail"), timeoutMillis = 10_000)
    }

    private fun closeElement() {
        if (!twoPane()) {
            Espresso.pressBack()
            waitForTable()
        }
    }

    private fun favorite(number: Int) {
        openElement(number)
        rule.onNodeWithTag("favorite_toggle").performClick()
        closeElement()
    }

    @Test fun capture() {
        waitForTable()
        if (mode == "dark") {
            shot("06_table_dark")
            openElement(79)
            shot("07_detail_dark")
            return
        }

        shot("01_table")

        rule.onNodeWithTag("filters_button").performClick()
        shot("03_filters")
        rule.onNodeWithTag("filters_button").performClick()

        listOf(8, 26, 79).forEach(::favorite)
        openElement(6)
        rule.onNodeWithTag("favorite_toggle").performClick()
        shot("02_detail")
        closeElement()

        rule.onNodeWithTag("search_field").performTextInput("Ca")
        rule.waitUntilAtLeastOneExists(hasTestTag("search_results"), timeoutMillis = 10_000)
        Espresso.closeSoftKeyboard()
        shot("08_search")

        rule.onNodeWithTag("nav_quiz").performClick()
        rule.onNodeWithTag("quiz_start").performScrollTo()
        shot("09_quiz_setup")
        rule.onNodeWithTag("quiz_start").performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("quiz_game"), timeoutMillis = 10_000)
        shot("04_quiz")
        rule.onNodeWithTag("quiz_option_0").performScrollTo().performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("quiz_feedback"), timeoutMillis = 10_000)
        shot("05_feedback")
    }
}
