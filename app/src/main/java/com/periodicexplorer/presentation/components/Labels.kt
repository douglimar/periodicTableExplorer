package com.periodicexplorer.presentation.components

import androidx.annotation.StringRes
import com.periodicexplorer.R
import com.periodicexplorer.domain.model.StandardState
import com.periodicexplorer.domain.quiz.Difficulty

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
