package dev.aleosh.repertoire.features.home.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireFlatSearchBar
import dev.aleosh.repertoire.core.ui.components.RepertoireGroupedListCard
import dev.aleosh.repertoire.core.ui.components.RepertoireListRowDivider

@Composable
fun HomeSearchBar(
    query: String,
    results: List<String>,
    onQueryChange: (String) -> Unit,
    onResultClick: (String) -> Unit,
    onVoiceSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Column(modifier = modifier.fillMaxWidth()) {
        RepertoireFlatSearchBar(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = "Busca un canto",
            onVoiceSearchClick = onVoiceSearchClick
        )

        AnimatedVisibility(
            visible = query.isNotBlank() && results.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            RepertoireGroupedListCard(
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .height(SearchResultHeight * results.size.coerceAtMost(MaxVisibleResults))
                        .verticalScroll(rememberScrollState())
                ) {
                    results.forEachIndexed { index, result ->
                        SearchResultRow(
                            text = result,
                            onClick = {
                                focusManager.clearFocus()
                                onResultClick(result)
                            }
                        )
                        if (index < results.lastIndex) {
                            RepertoireListRowDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(SearchResultHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            color = RepertoireTheme.colors.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1
        )
    }
}

private const val MaxVisibleResults = 4
private val SearchResultHeight = 48.dp

@Preview(name = "HomeSearchBar 01", showBackground = true, widthDp = 430)
@Composable
private fun HomeSearchBarPreview() {
    RepertoireTheme {
        RepertoireBackgroundBox(modifier = Modifier.padding(24.dp)) {
            HomeSearchBar(
                query = "a",
                results = listOf("Adviento", "Añadir canto", "Esquema semanal"),
                onQueryChange = {},
                onResultClick = {},
                onVoiceSearchClick = {}
            )
        }
    }
}
