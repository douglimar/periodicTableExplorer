package com.periodicexplorer.presentation.screens.quiz_setup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.periodicexplorer.R

/** Tela provisória: o quiz completo é construído na etapa 2. */
@Composable
fun QuizSetupScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.quiz_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.quiz_coming_soon),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
