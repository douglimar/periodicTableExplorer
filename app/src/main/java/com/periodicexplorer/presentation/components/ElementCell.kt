package com.periodicexplorer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.periodicexplorer.R
import com.periodicexplorer.domain.model.Element
import com.periodicexplorer.domain.model.ElementCategory
import com.periodicexplorer.presentation.theme.LocalDarkTheme
import com.periodicexplorer.presentation.theme.categoryColors
import com.periodicexplorer.utils.formattedAtomicMass
import androidx.compose.ui.res.stringResource

@Composable
fun ElementCell(element: Element, size: Dp, modifier: Modifier = Modifier) {
    val colors = categoryColors(element.category, LocalDarkTheme.current)
    val description = stringResource(
        R.string.element_cell_description,
        element.name,
        element.symbol,
        element.atomicNumber,
        stringResource(element.category.labelRes()),
    )
    Column(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.container)
            .padding(4.dp)
            .clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = element.atomicNumber.toString(),
            color = colors.content,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.Start),
        )
        Text(
            text = element.symbol,
            color = colors.content,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = element.name,
            color = colors.content,
            fontSize = 8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = element.formattedAtomicMass(),
            color = colors.content,
            fontSize = 8.sp,
            maxLines = 1,
        )
    }
}

fun ElementCategory.labelRes(): Int = when (this) {
    ElementCategory.ALKALI_METAL -> R.string.category_alkali_metal
    ElementCategory.ALKALINE_EARTH_METAL -> R.string.category_alkaline_earth_metal
    ElementCategory.TRANSITION_METAL -> R.string.category_transition_metal
    ElementCategory.POST_TRANSITION_METAL -> R.string.category_post_transition_metal
    ElementCategory.METALLOID -> R.string.category_metalloid
    ElementCategory.NONMETAL -> R.string.category_nonmetal
    ElementCategory.HALOGEN -> R.string.category_halogen
    ElementCategory.NOBLE_GAS -> R.string.category_noble_gas
    ElementCategory.LANTHANIDE -> R.string.category_lanthanide
    ElementCategory.ACTINIDE -> R.string.category_actinide
}
