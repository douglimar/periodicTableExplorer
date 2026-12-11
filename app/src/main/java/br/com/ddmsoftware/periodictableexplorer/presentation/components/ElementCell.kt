package br.com.ddmsoftware.periodictableexplorer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.domain.model.Element
import br.com.ddmsoftware.periodictableexplorer.domain.model.ElementCategory
import br.com.ddmsoftware.periodictableexplorer.localization.currentUiLocale
import br.com.ddmsoftware.periodictableexplorer.presentation.theme.LocalDarkTheme
import br.com.ddmsoftware.periodictableexplorer.presentation.theme.categoryColors
import br.com.ddmsoftware.periodictableexplorer.utils.formattedAtomicMass

/**
 * Card de um elemento na tabela. O texto escala com o tamanho do card (zoom).
 * A categoria aparece por cor e também por um código curto, para não depender só da cor.
 */
@Composable
fun ElementCell(
    element: Element,
    size: Dp,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    dimmed: Boolean = false,
    favorite: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = categoryColors(element.category, LocalDarkTheme.current)
    val categoryLabel = stringResource(element.category.labelRes())
    val selectedLabel = stringResource(R.string.element_cell_selected)
    val favoriteLabel = stringResource(R.string.element_cell_favorite)
    val description = buildString {
        append(stringResource(R.string.element_cell_description, element.name, element.symbol, element.atomicNumber, categoryLabel))
        if (favorite) append(", ").append(favoriteLabel)
        if (selected) append(", ").append(selectedLabel)
    }
    val scale = size.value / 64f
    val locale = currentUiLocale()
    Column(
        modifier = modifier
            .size(size)
            .alpha(if (dimmed) 0.25f else 1f)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.container)
            .then(
                if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                else Modifier,
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding((3 * scale).dp)
            .testTag("element_${element.atomicNumber}")
            .clearAndSetSemantics {
                contentDescription = description
                this.selected = selected
                role = Role.Button
                if (onClick != null) onClick { onClick(); true }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(element.atomicNumber.toString(), color = colors.content, fontSize = (9 * scale).sp, maxLines = 1)
            Text(
                (if (favorite) "★ " else "") + element.category.shortCode(),
                color = colors.content,
                fontSize = (8 * scale).sp,
                maxLines = 1,
            )
        }
        Text(
            text = element.symbol,
            color = colors.content,
            fontSize = (18 * scale).sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Text(
            text = element.name,
            color = colors.content,
            fontSize = (7.5f * scale).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = element.formattedAtomicMass(locale),
            color = colors.content,
            fontSize = (7.5f * scale).sp,
            maxLines = 1,
        )
    }
}

/** Amostra de cor + código usada na legenda. */
@Composable
fun CategorySwatch(category: ElementCategory, size: Dp = 20.dp) {
    val colors = categoryColors(category, LocalDarkTheme.current)
    Box(
        Modifier.size(size).clip(RoundedCornerShape(4.dp)).background(colors.container),
        contentAlignment = Alignment.Center,
    ) {
        Text(category.shortCode(), color = colors.content, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}

/** Código curto e neutro em relação ao idioma, mostrado no card e na legenda. */
fun ElementCategory.shortCode(): String = when (this) {
    ElementCategory.ALKALI_METAL -> "AM"
    ElementCategory.ALKALINE_EARTH_METAL -> "AEM"
    ElementCategory.TRANSITION_METAL -> "TM"
    ElementCategory.POST_TRANSITION_METAL -> "OM"
    ElementCategory.METALLOID -> "MD"
    ElementCategory.NONMETAL -> "NM"
    ElementCategory.HALOGEN -> "HA"
    ElementCategory.NOBLE_GAS -> "NG"
    ElementCategory.LANTHANIDE -> "LN"
    ElementCategory.ACTINIDE -> "AN"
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
