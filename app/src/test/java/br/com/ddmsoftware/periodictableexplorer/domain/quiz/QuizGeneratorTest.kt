package br.com.ddmsoftware.periodictableexplorer.domain.quiz

import br.com.ddmsoftware.periodictableexplorer.TestData
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementSearch
import br.com.ddmsoftware.periodictableexplorer.domain.model.StandardState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizGeneratorTest {
    private val elements = TestData.elements()

    @Test fun everyKindProducesValidQuestions() {
        val generator = QuizGenerator(elements, Random(42))
        QuestionKind.entries.forEach { kind ->
            repeat(30) {
                val q = generator.generate(kind) ?: return@repeat
                assertEquals(4, q.options.size)
                assertEquals(4, q.options.toSet().size)
                assertTrue(q.correctIndex in 0..3)
                assertTrue("$kind uses non-predicted elements", !q.subject.isPredicted)
            }
        }
    }

    @Test fun roundHasTenQuestionsOfTheChosenDifficultyWithoutRepetition() {
        Difficulty.entries.forEach { d ->
            repeat(20) { seed ->
                val round = QuizGenerator(elements, Random(seed)).generateRound(d)
                assertEquals(10, round.size)
                assertTrue(round.all { it.kind.difficulty == d })
                assertEquals(10, round.map { it.subject.atomicNumber }.toSet().size)
            }
        }
    }

    @Test fun correctAnswerMatchesTheData() {
        val generator = QuizGenerator(elements, Random(7))
        repeat(50) {
            generator.generate(QuestionKind.SYMBOL_OF_ELEMENT)?.let { q ->
                assertEquals(Answer.ElementSymbol(q.subject), q.correctAnswer)
            }
            generator.generate(QuestionKind.ELEMENT_IN_STATE)?.let { q ->
                assertEquals(q.state, q.subject.standardState)
                q.options.filterIndexed { i, _ -> i != q.correctIndex }.forEach {
                    assertEquals(StandardState.SOLID, (it as Answer.ElementName).element.standardState)
                }
            }
            generator.generate(QuestionKind.HIGHEST_MELTING_POINT)?.let { q ->
                val max = q.options.maxOf { (it as Answer.ElementName).element.meltingPointK!! }
                assertEquals(max, q.subject.meltingPointK!!, 0.0)
            }
        }
    }

    @Test fun usesQuestionDoesNotRevealTheName() {
        val generator = QuizGenerator(elements, Random(3))
        repeat(100) {
            val q = generator.generate(QuestionKind.ELEMENT_WITH_USE) ?: return@repeat
            val uses = ElementSearch.normalize(q.subject.texts.uses!!)
            assertTrue(!uses.contains(ElementSearch.normalize(q.subject.name)))
        }
    }
}
