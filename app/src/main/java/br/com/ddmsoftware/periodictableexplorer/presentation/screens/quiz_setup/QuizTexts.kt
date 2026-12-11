package br.com.ddmsoftware.periodictableexplorer.presentation.screens.quiz_setup

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.domain.model.StandardState
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.Answer
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.QuestionKind
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.QuizQuestion
import br.com.ddmsoftware.periodictableexplorer.localization.currentUiLocale
import br.com.ddmsoftware.periodictableexplorer.presentation.components.labelRes
import br.com.ddmsoftware.periodictableexplorer.utils.formatDensity
import br.com.ddmsoftware.periodictableexplorer.utils.formatNumber
import br.com.ddmsoftware.periodictableexplorer.utils.formatTemperatureK
import br.com.ddmsoftware.periodictableexplorer.utils.prettyConfiguration

/** Enunciado no idioma atual. */
@Composable
fun promptText(q: QuizQuestion): String {
    val e = q.subject
    return when (q.kind) {
        QuestionKind.SYMBOL_OF_ELEMENT -> stringResource(R.string.q_symbol_of_element, e.name)
        QuestionKind.ELEMENT_OF_SYMBOL -> stringResource(R.string.q_element_of_symbol, e.symbol)
        QuestionKind.NUMBER_OF_ELEMENT -> stringResource(R.string.q_number_of_element, e.name)
        QuestionKind.ELEMENT_OF_NUMBER -> stringResource(R.string.q_element_of_number, e.atomicNumber)
        QuestionKind.CATEGORY_OF_ELEMENT -> stringResource(R.string.q_category_of_element, e.name)
        QuestionKind.ELEMENT_IN_CATEGORY ->
            stringResource(R.string.q_element_in_category, stringResource(q.category!!.labelRes()).lowercase(currentUiLocale()))
        QuestionKind.ELEMENT_IN_STATE ->
            stringResource(if (q.state == StandardState.LIQUID) R.string.q_element_liquid else R.string.q_element_gas)
        QuestionKind.GROUP_OF_ELEMENT -> stringResource(R.string.q_group_of_element, e.name)
        QuestionKind.PERIOD_OF_ELEMENT -> stringResource(R.string.q_period_of_element, e.name)
        QuestionKind.ELEMENT_WITH_USE -> stringResource(R.string.q_element_with_use, e.texts.uses.orEmpty())
        QuestionKind.ELEMENT_OF_CONFIGURATION ->
            stringResource(R.string.q_element_of_configuration, prettyConfiguration(e.electronConfiguration))
        QuestionKind.BLOCK_OF_ELEMENT -> stringResource(R.string.q_block_of_element, e.name)
        QuestionKind.SHELL_COUNT_OF_ELEMENT -> stringResource(R.string.q_shells_of_element, e.name)
        QuestionKind.HIGHEST_ELECTRONEGATIVITY -> stringResource(R.string.q_highest_electronegativity)
        QuestionKind.HIGHEST_MELTING_POINT -> stringResource(R.string.q_highest_melting_point)
        QuestionKind.HIGHEST_DENSITY -> stringResource(R.string.q_highest_density)
    }
}

/** Texto de uma alternativa. */
@Composable
fun answerText(a: Answer): String = when (a) {
    is Answer.ElementName -> a.element.name
    is Answer.ElementSymbol -> a.element.symbol
    is Answer.Number -> a.value.toString()
    is Answer.Category -> stringResource(a.category.labelRes())
    is Answer.BlockAnswer -> stringResource(R.string.answer_block, a.block.name.lowercase())
}

/** Explicação educativa mostrada depois da resposta. */
@Composable
fun explanationText(q: QuizQuestion): String {
    val e = q.subject
    val locale = currentUiLocale()
    return when (q.kind) {
        QuestionKind.SYMBOL_OF_ELEMENT, QuestionKind.ELEMENT_OF_SYMBOL ->
            stringResource(R.string.e_symbol, e.name, e.symbol)
        QuestionKind.NUMBER_OF_ELEMENT, QuestionKind.ELEMENT_OF_NUMBER ->
            stringResource(R.string.e_number, e.name, e.symbol, e.atomicNumber)
        QuestionKind.CATEGORY_OF_ELEMENT, QuestionKind.ELEMENT_IN_CATEGORY ->
            stringResource(R.string.e_category, e.name, e.symbol, stringResource(e.category.labelRes()))
        QuestionKind.ELEMENT_IN_STATE ->
            stringResource(if (q.state == StandardState.LIQUID) R.string.e_state_liquid else R.string.e_state_gas, e.name)
        QuestionKind.GROUP_OF_ELEMENT -> stringResource(R.string.e_group, e.name, e.group ?: 0)
        QuestionKind.PERIOD_OF_ELEMENT -> stringResource(R.string.e_period, e.name, e.period)
        QuestionKind.ELEMENT_WITH_USE -> stringResource(R.string.e_use, e.name, e.symbol)
        QuestionKind.ELEMENT_OF_CONFIGURATION -> stringResource(
            R.string.e_configuration,
            prettyConfiguration(e.electronConfiguration), e.name, e.symbol, e.atomicNumber,
        )
        QuestionKind.BLOCK_OF_ELEMENT -> stringResource(R.string.e_block, e.name, e.block.name.lowercase())
        QuestionKind.SHELL_COUNT_OF_ELEMENT -> stringResource(
            R.string.e_shells, e.name, e.electronsPerShell.size, e.electronsPerShell.joinToString("-"),
        )
        QuestionKind.HIGHEST_ELECTRONEGATIVITY ->
            stringResource(R.string.e_electronegativity, e.name, formatNumber(e.electronegativityPauling ?: 0.0, 2, locale))
        QuestionKind.HIGHEST_MELTING_POINT ->
            stringResource(R.string.e_melting_point, e.name, formatTemperatureK(e.meltingPointK ?: 0.0, locale))
        QuestionKind.HIGHEST_DENSITY ->
            stringResource(R.string.e_density, e.name, formatDensity(e.densityGPerCm3 ?: 0.0, locale))
    }
}
