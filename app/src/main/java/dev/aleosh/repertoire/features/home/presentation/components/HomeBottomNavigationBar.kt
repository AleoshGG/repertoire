package dev.aleosh.repertoire.features.home.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme

@Composable
fun HomeBottomNavigationBar(
    selectedItem: HomeNavigationItem,
    onItemSelected: (HomeNavigationItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val dockShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(RepertoireTheme.dimens.borderThin, colors.borderSubtle, dockShape),
        shape = dockShape,
        color = colors.navBarSurface,
        shadowElevation = 4.dp
    ) {
        Column {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(NavigationBarContentHeight),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(navigationItemGap(maxWidth)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeNavigationItems.forEach { item ->
                        HomeNavigationAction(
                            item = item,
                            isSelected = item == selectedItem,
                            onClick = { onItemSelected(item) }
                        )
                    }
                }
            }
            Spacer(
                modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)
            )
        }
    }
}

private fun navigationItemGap(availableWidth: Dp): Dp {
    val designWidth = availableWidth.coerceAtMost(FigmaNavigationWidth)
    return ((designWidth - NavigationItemsWidth - NavigationHorizontalPadding * 2) /
        NavigationItemGapCount).coerceIn(MinimumItemGap, FigmaItemGap)
}

private val NavigationBarContentHeight = 62.dp
private val NavigationItemsWidth = HomeNavigationItemWidth * HomeNavigationItems.size
private const val NavigationItemGapCount = 3
private val NavigationHorizontalPadding = 24.dp
private val MinimumItemGap = 8.dp
private val FigmaItemGap = 48.dp
private val FigmaNavigationWidth = 430.dp

@Preview(name = "Barra inferior 01", showBackground = true, widthDp = 430)
@Composable
private fun HomeBottomNavigationBarPreview() {
    RepertoireTheme {
        HomeBottomNavigationBar(
            selectedItem = HomeNavigationItem.Home,
            onItemSelected = {}
        )
    }
}
