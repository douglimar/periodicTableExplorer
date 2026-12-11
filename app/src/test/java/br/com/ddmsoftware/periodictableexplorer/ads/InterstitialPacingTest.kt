package br.com.ddmsoftware.periodictableexplorer.ads

import br.com.ddmsoftware.periodictableexplorer.ads.manager.InterstitialPacing
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InterstitialPacingTest {
    private val minute = 60_000L

    @Test fun neverRightAfterOpeningTheApp() {
        val p = InterstitialPacing(minIntervalMs = 4 * minute, everyGames = 3, startedAtMs = 0)
        repeat(3) { p.onGameFinished() }
        assertFalse(p.shouldShow(1 * minute))
        assertTrue(p.shouldShow(4 * minute))
    }

    @Test fun needsEnoughGames() {
        val p = InterstitialPacing(4 * minute, 3, 0)
        p.onGameFinished(); p.onGameFinished()
        assertFalse(p.shouldShow(60 * minute))
        p.onGameFinished()
        assertTrue(p.shouldShow(60 * minute))
    }

    @Test fun neverTwoInARow() {
        val p = InterstitialPacing(4 * minute, 3, 0)
        repeat(3) { p.onGameFinished() }
        p.onShown(10 * minute)
        assertFalse(p.shouldShow(10 * minute))
        repeat(3) { p.onGameFinished() }
        assertFalse(p.shouldShow(12 * minute))
        assertTrue(p.shouldShow(14 * minute))
    }
}
