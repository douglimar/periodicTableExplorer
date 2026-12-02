package com.periodicexplorer.presentation.screens.periodic_table

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.ConfigurationCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.periodicexplorer.R
import com.periodicexplorer.domain.model.Element
import com.periodicexplorer.domain.model.TablePosition
import com.periodicexplorer.localization.AppLocales
import com.periodicexplorer.presentation.components.ElementCell
import java.util.Locale

@Composable
fun PeriodicTableScreen(viewModel: PeriodicTableViewModel = hiltViewModel()) {
    val configuration = LocalConfiguration.current
    val locale = ConfigurationCompat.getLocales(configuration)[0] ?: Locale.getDefault()
    LaunchedEffect(locale) { viewModel.onLocaleChanged(AppLocales.resolve(locale)) }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.table_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        when (val s = state) {
            PeriodicTableUiState.Loading -> LoadingTable()
            is PeriodicTableUiState.Ready -> PeriodicTableGrid(s.cells)
        }
    }
}

@Composable
private fun LoadingTable() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Text(stringResource(R.string.table_loading), modifier = Modifier.padding(top = 12.dp))
        }
    }
}

/** Grade 18 × 10 com rolagem nos dois sentidos. Zoom e legenda chegam na etapa 2. */
@Composable
fun PeriodicTableGrid(cells: Map<TablePosition, Element>, cellSize: Dp = 64.dp) {
    val gap = 3.dp
    Box(
        Modifier
            .fillMaxSize()
            .testTag("periodic_table_grid")
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 1..TablePosition.ROWS) {
                if (row == 8) {
                    Spacer(Modifier.size(cellSize / 3))
                    continue
                }
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for (col in 1..TablePosition.COLUMNS) {
                        val element = cells[TablePosition(row, col)]
                        when {
                            element != null -> ElementCell(element, cellSize)
                            row == 6 && col == 3 -> SeriesMarker(
                                stringResource(R.string.table_lanthanides_placeholder),
                                stringResource(R.string.table_lanthanides),
                                cellSize,
                            )
                            row == 7 && col == 3 -> SeriesMarker(
                                stringResource(R.string.table_actinides_placeholder),
                                stringResource(R.string.table_actinides),
                                cellSize,
                            )
                            else -> Spacer(Modifier.size(cellSize))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeriesMarker(range: String, label: String, size: Dp) {
    Box(
        Modifier
            .size(size)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .semantics { contentDescription = "$label $range" },
        contentAlignment = Alignment.Center,
    ) {
        Text(range, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
