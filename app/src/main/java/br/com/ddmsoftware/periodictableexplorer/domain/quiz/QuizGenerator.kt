package br.com.ddmsoftware.periodictableexplorer.domain.quiz

import br.com.ddmsoftware.periodictableexplorer.domain.model.Block
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementCategory
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementSearch
import br.com.ddmsoftware.periodictableexplorer.domain.model.StandardState
import kotlin.random.Random

/**
 * Gera perguntas a partir dos dados dos elementos, sem textos fixos: o enunciado e a explicação
 * vêm dos recursos de idioma, então cada pergunta funciona nos dez idiomas.
 */
class QuizGenerator(private val elements: List<Element>, private val random: Random = Random.Default) {

    private val known = elements.filter { !it.isPredicted }

    /** Elementos mais conhecidos, usados no nível fácil. */
    private val easyPool = known.filter { it.atomicNumber <= 38 || it.symbol in EASY_EXTRA }

    fun generateRound(difficulty: Difficulty, count: Int = DEFAULT_ROUND_SIZE): List<QuizQuestion> {
        val kinds = QuestionKind.entries.filter { it.difficulty == difficulty }
        val usedSubjects = mutableSetOf<Int>()
        val usedKeys = mutableSetOf<String>()
        val questions = mutableListOf<QuizQuestion>()
        var attempts = 0
        while (questions.size < count && attempts < count * 50) {
            attempts++
            val kind = kinds[random.nextInt(kinds.size)]
            val q = generate(kind) ?: continue
            val key = "${q.kind}:${q.subject.atomicNumber}"
            if (q.subject.atomicNumber in usedSubjects || key in usedKeys) continue
            usedSubjects += q.subject.atomicNumber
            usedKeys += key
            questions += q
        }
        return questions
    }

    fun generate(kind: QuestionKind): QuizQuestion? = when (kind) {
        QuestionKind.SYMBOL_OF_ELEMENT -> pick(easyPool)?.let { e ->
            build(kind, e, Answer.ElementSymbol(e), distractorElements(e, easyPool).map { Answer.ElementSymbol(it) })
        }
        QuestionKind.ELEMENT_OF_SYMBOL -> pick(easyPool)?.let { e ->
            build(kind, e, Answer.ElementName(e), distractorElements(e, easyPool).map { Answer.ElementName(it) })
        }
        QuestionKind.NUMBER_OF_ELEMENT -> pick(easyPool)?.let { e ->
            build(kind, e, Answer.Number(e.atomicNumber), numberDistractors(e.atomicNumber, 1..118).map { Answer.Number(it) })
        }
        QuestionKind.ELEMENT_OF_NUMBER -> pick(easyPool)?.let { e ->
            build(kind, e, Answer.ElementName(e), distractorElements(e, easyPool).map { Answer.ElementName(it) })
        }
        QuestionKind.CATEGORY_OF_ELEMENT -> pick(known)?.let { e ->
            val others = ElementCategory.entries.filter { it != e.category }.shuffled(random).take(3)
            build(kind, e, Answer.Category(e.category), others.map { Answer.Category(it) })
        }
        QuestionKind.ELEMENT_IN_CATEGORY -> {
            val category = ElementCategory.entries[random.nextInt(ElementCategory.entries.size)]
            val inCategory = known.filter { it.category == category }
            val outside = known.filter { it.category != category }
            pick(inCategory)?.let { e ->
                build(kind, e, Answer.ElementName(e), outside.shuffled(random).take(3).map { Answer.ElementName(it) }, category = category)
            }
        }
        QuestionKind.ELEMENT_IN_STATE -> {
            val state = listOf(StandardState.GAS, StandardState.LIQUID)[random.nextInt(2)]
            val matching = known.filter { it.standardState == state }
            val solids = known.filter { it.standardState == StandardState.SOLID }
            pick(matching)?.let { e ->
                build(kind, e, Answer.ElementName(e), solids.shuffled(random).take(3).map { Answer.ElementName(it) }, state = state)
            }
        }
        QuestionKind.GROUP_OF_ELEMENT -> pick(known.filter { it.group != null })?.let { e ->
            build(kind, e, Answer.Number(e.group!!), numberDistractors(e.group, 1..18).map { Answer.Number(it) })
        }
        QuestionKind.PERIOD_OF_ELEMENT -> pick(known)?.let { e ->
            build(kind, e, Answer.Number(e.period), numberDistractors(e.period, 1..7).map { Answer.Number(it) })
        }
        QuestionKind.ELEMENT_WITH_USE -> pick(known.filter { it.atomicNumber <= 95 && usesTextHidesName(it) })?.let { e ->
            build(kind, e, Answer.ElementName(e), distractorElements(e, known).map { Answer.ElementName(it) })
        }
        QuestionKind.ELEMENT_OF_CONFIGURATION -> pick(known)?.let { e ->
            build(kind, e, Answer.ElementName(e), neighbours(e).map { Answer.ElementName(it) })
        }
        QuestionKind.BLOCK_OF_ELEMENT -> pick(known)?.let { e ->
            build(kind, e, Answer.BlockAnswer(e.block), Block.entries.filter { it != e.block }.map { Answer.BlockAnswer(it) })
        }
        QuestionKind.SHELL_COUNT_OF_ELEMENT -> pick(known)?.let { e ->
            val shells = e.electronsPerShell.size
            build(kind, e, Answer.Number(shells), numberDistractors(shells, 1..7).map { Answer.Number(it) })
        }
        QuestionKind.HIGHEST_ELECTRONEGATIVITY -> highest(kind) { it.electronegativityPauling }
        QuestionKind.HIGHEST_MELTING_POINT -> highest(kind) { it.meltingPointK }
        QuestionKind.HIGHEST_DENSITY -> highest(kind) { e ->
            e.densityGPerCm3.takeIf { e.standardState != StandardState.GAS }
        }
    }

    /** Quatro elementos com valores bem distintos; a resposta é o de maior valor. */
    private fun highest(kind: QuestionKind, value: (Element) -> Double?): QuizQuestion? {
        val candidates = known.filter { value(it) != null }
        repeat(20) {
            val four = candidates.shuffled(random).take(4)
            if (four.size < 4) return null
            val sorted = four.sortedByDescending { value(it)!! }
            val top = value(sorted[0])!!
            val second = value(sorted[1])!!
            // Exige uma diferença clara (10%) para a pergunta não depender de arredondamentos.
            if (top > second * 1.1) {
                return build(kind, sorted[0], Answer.ElementName(sorted[0]), sorted.drop(1).map { Answer.ElementName(it) })
            }
        }
        return null
    }

    private fun build(
        kind: QuestionKind,
        subject: Element,
        correct: Answer,
        distractors: List<Answer>,
        category: ElementCategory? = null,
        state: StandardState? = null,
    ): QuizQuestion? {
        val unique = distractors.distinct().filter { it != correct }.take(3)
        if (unique.size < 3) return null
        val options = (unique + correct).shuffled(random)
        return QuizQuestion(kind, subject, options, options.indexOf(correct), category, state)
    }

    /** A pergunta mostra o texto de aplicações; ele não pode entregar o nome do elemento. */
    private fun usesTextHidesName(e: Element): Boolean {
        val uses = e.texts.uses?.let(ElementSearch::normalize) ?: return false
        val stems = listOf(e.name, e.englishName).map { ElementSearch.normalize(it).take(5) }
        return stems.none { it.length >= 3 && uses.contains(it) }
    }

    private fun pick(pool: List<Element>): Element? = if (pool.isEmpty()) null else pool[random.nextInt(pool.size)]

    /** Distratores plausíveis: preferencialmente do mesmo período ou grupo. */
    private fun distractorElements(e: Element, pool: List<Element>): List<Element> {
        val near = pool.filter { it != e && (it.period == e.period || (it.group != null && it.group == e.group)) }
        val rest = pool.filter { it != e && it !in near }
        return (near.shuffled(random) + rest.shuffled(random)).take(3)
    }

    /** Elementos vizinhos por número atômico, para configurações parecidas. */
    private fun neighbours(e: Element): List<Element> =
        known.filter { it != e && kotlin.math.abs(it.atomicNumber - e.atomicNumber) <= 4 }.shuffled(random).take(3)

    private fun numberDistractors(correct: Int, range: IntRange): List<Int> {
        val near = (correct - 3..correct + 3).filter { it in range && it != correct }.shuffled(random)
        val far = range.filter { it != correct && it !in near }.shuffled(random)
        return (near + far).take(3)
    }

    companion object {
        const val DEFAULT_ROUND_SIZE = 10
        private val EASY_EXTRA = setOf("Ag", "Sn", "I", "Xe", "Ba", "Pt", "Au", "Hg", "Pb", "Rn", "Ra", "U", "W", "Pu")
    }
}
