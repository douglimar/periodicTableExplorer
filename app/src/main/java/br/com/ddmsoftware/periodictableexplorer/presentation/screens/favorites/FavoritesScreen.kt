package br.com.ddmsoftware.periodictableexplorer.presentation.screens.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.localization.currentContentLocaleTag
import br.com.ddmsoftware.periodictableexplorer.presentation.components.ElementCell
import br.com.ddmsoftware.periodictableexplorer.presentation.components.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onOpenElement: (Int) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val tag = currentContentLocaleTag()
    LaunchedEffect(tag) { viewModel.onLocaleChanged(tag) }
    val favorites by viewModel.favoriteElements.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.favorites_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.detail_back))
                }
            },
        )
        val list = favorites
        when {
            list == null -> Unit
            list.isEmpty() -> Text(
                stringResource(R.string.favorites_empty),
                modifier = Modifier.padding(24.dp).testTag("favorites_empty"),
                style = MaterialTheme.typography.bodyLarge,
            )
            else -> LazyColumn(Modifier.fillMaxSize().testTag("favorites_list")) {
                items(list, key = { it.atomicNumber }) { e ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenElement(e.atomicNumber) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ElementCell(e, 56.dp, favorite = true)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.name, style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(e.category.labelRes()), style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { viewModel.remove(e.atomicNumber) }) {
                            Icon(Icons.Filled.Delete, stringResource(R.string.favorites_remove, e.name))
                        }
                    }
                }
            }
        }
    }
}
