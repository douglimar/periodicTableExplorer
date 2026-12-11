package br.com.ddmsoftware.periodictableexplorer.domain.quiz

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreStateTest {
    @Test fun tenPointsPerCorrectAnswer() {
        val s = ScoreState().onCorrect().onCorrect()
        assertEquals(20, s.score)
        assertEquals(2, s.correct)
    }

    @Test fun wrongAnswerScoresZeroAndResetsStreak() {
        val s = ScoreState().onCorrect().onWrong()
        assertEquals(10, s.score)
        assertEquals(0, s.streak)
        assertEquals(1, s.bestStreak)
        assertEquals(1, s.wrong)
    }

    @Test fun bonusEveryFiveInARow() {
        var s = ScoreState()
        repeat(5) { s = s.onCorrect() }
        assertEquals(55, s.score)
        repeat(5) { s = s.onCorrect() }
        assertEquals(110, s.score)
        assertEquals(10, s.bestStreak)
    }

    @Test fun bonusNeedsConsecutiveAnswers() {
        var s = ScoreState()
        repeat(4) { s = s.onCorrect() }
        s = s.onWrong()
        repeat(4) { s = s.onCorrect() }
        assertEquals(80, s.score)
    }

    @Test fun accuracyIsRounded() {
        var s = ScoreState()
        repeat(2) { s = s.onCorrect() }
        s = s.onWrong()
        assertEquals(67, s.accuracyPercent)
    }
}
