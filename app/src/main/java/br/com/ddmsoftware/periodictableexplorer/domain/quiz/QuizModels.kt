package br.com.ddmsoftware.periodictableexplorer.domain.quiz

import br.com.ddmsoftware.periodictableexplorer.domain.model.Block
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementCategory
import br.com.ddmsoftware.periodictableexplorer.domain.model.StandardState

enum class Difficulty(val timerSeconds: Int) {
    EASY(30), MEDIUM(20), HARD(15);
}

/** Tipos de pergunta. O texto de cada tipo vem dos recursos de idioma do app. */
enum class QuestionKind(val difficulty: Difficulty) {
    // Fácil
    SYMBOL_OF_ELEMENT(Difficulty.EASY),
    ELEMENT_OF_SYMBOL(Difficulty.EASY),
    NUMBER_OF_ELEMENT(Difficulty.EASY),
    ELEMENT_OF_NUMBER(Difficulty.EASY),

    // Médio
    CATEGORY_OF_ELEMENT(Difficulty.MEDIUM),
    ELEMENT_IN_CATEGORY(Difficulty.MEDIUM),
    ELEMENT_IN_STATE(Difficulty.MEDIUM),
    GROUP_OF_ELEMENT(Difficulty.MEDIUM),
    PERIOD_OF_ELEMENT(Difficulty.MEDIUM),
    ELEMENT_WITH_USE(Difficulty.MEDIUM),

    // Difícil
    ELEMENT_OF_CONFIGURATION(Difficulty.HARD),
    BLOCK_OF_ELEMENT(Difficulty.HARD),
    SHELL_COUNT_OF_ELEMENT(Difficulty.HARD),
    HIGHEST_ELECTRONEGATIVITY(Difficulty.HARD),
    HIGHEST_MELTING_POINT(Difficulty.HARD),
    HIGHEST_DENSITY(Difficulty.HARD),
}

/** Uma alternativa. A interface decide como exibir cada tipo no idioma atual. */
sealed interface Answer {
    data class ElementName(val element: Element) : Answer
    data class ElementSymbol(val element: Element) : Answer
    data class Number(val value: Int) : Answer
    data class Category(val category: ElementCategory) : Answer
    data class BlockAnswer(val block: Block) : Answer
}

data class QuizQuestion(
    val kind: QuestionKind,
    /** Elemento sobre o qual a pergunta é feita (ou a resposta correta, nas comparações). */
    val subject: Element,
    val options: List<Answer>,
    val correctIndex: Int,
    /** Usado em ELEMENT_IN_CATEGORY e ELEMENT_IN_STATE. */
    val category: ElementCategory? = null,
    val state: StandardState? = null,
) {
    init {
        require(options.size == 4) { "Cada pergunta tem quatro alternativas" }
        require(correctIndex in options.indices)
        require(options.toSet().size == options.size) { "Alternativas repetidas" }
    }
    val correctAnswer: Answer get() = options[correctIndex]
}
