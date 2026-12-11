package br.com.ddmsoftware.periodictableexplorer.presentation.components

import androidx.annotation.StringRes
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.domain.model.StandardState
import br.com.ddmsoftware.periodictableexplorer.domain.quiz.Difficulty

@StringRes
fun StandardState.labelRes(): Int = when (this) {
    StandardState.SOLID -> R.string.state_solid
    StandardState.LIQUID -> R.string.state_liquid
    StandardState.GAS -> R.string.state_gas
    StandardState.UNKNOWN -> R.string.state_unknown
}

@StringRes
fun Difficulty.labelRes(): Int = when (this) {
    Difficulty.EASY -> R.string.quiz_easy
    Difficulty.MEDIUM -> R.string.quiz_medium
    Difficulty.HARD -> R.string.quiz_hard
}

@StringRes
fun Difficulty.descriptionRes(): Int = when (this) {
    Difficulty.EASY -> R.string.quiz_easy_description
    Difficulty.MEDIUM -> R.string.quiz_medium_description
    Difficulty.HARD -> R.string.quiz_hard_description
}
