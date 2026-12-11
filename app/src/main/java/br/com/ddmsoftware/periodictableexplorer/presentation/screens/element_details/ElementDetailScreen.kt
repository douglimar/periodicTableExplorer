package br.com.ddmsoftware.periodictableexplorer.presentation.screens.element_details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.localization.currentContentLocaleTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElementDetailScreen(onBack: () -> Unit, viewModel: ElementDetailViewModel = hiltViewModel()) {
    val tag = currentContentLocaleTag()
    LaunchedEffect(tag) { viewModel.onLocaleChanged(tag) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(state.element?.name.orEmpty()) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.detail_back))
                }
            },
        )
        val element = state.element
        if (element == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            ElementDetailContent(
                element = element,
                isFavorite = state.isFavorite,
                hasPrevious = state.hasPrevious,
                hasNext = state.hasNext,
                onToggleFavorite = viewModel::toggleFavorite,
                onPrevious = viewModel::showPrevious,
                onNext = viewModel::showNext,
            )
        }
    }
}
