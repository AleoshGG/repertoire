package dev.aleosh.repertoire.features.home.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme

@Composable
fun HomeAdaptiveNavigationLayout(
    selectedItem: HomeNavigationItem,
    onItemSelected: (HomeNavigationItem) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    RepertoireBackgroundBox(modifier = modifier.fillMaxSize()) {
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                HomeSideNavigationRail(
                    selectedItem = selectedItem,
                    onItemSelected = onItemSelected
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .safeDrawingPadding()
                ) {
                    content()
                }
            }
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    HomeBottomNavigationBar(
                        selectedItem = selectedItem,
                        onItemSelected = onItemSelected
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    content()
                }
            }
        }
    }
}

@Preview(name = "Navegación vertical 01", showBackground = true, widthDp = 430, heightDp = 932)
@Preview(name = "Navegación horizontal 01", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun HomeAdaptiveNavigationLayoutPreview() {
    RepertoireTheme {
        HomeAdaptiveNavigationLayout(
            selectedItem = HomeNavigationItem.Home,
            onItemSelected = {}
        ) {}
    }
}
