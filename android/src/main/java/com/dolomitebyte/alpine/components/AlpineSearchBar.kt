package com.dolomitebyte.alpine.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Search field with a clear action and optional result rows. */
@Composable
fun AlpineSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    results: List<String> = emptyList(),
    onResultClick: ((String) -> Unit)? = null,
    emptyLabel: String = "No results",
) {
    Column(modifier.fillMaxWidth()) {
        AlpineTextField(
            value = query,
            onValueChange = onQueryChange,
            label = placeholder,
            placeholder = placeholder,
            enabled = enabled,
            darkTheme = darkTheme,
            leadingIcon = { AlpineSearchIcon(it) },
            trailingIcon = if (query.isNotEmpty()) {
                { tint ->
                    AlpineIconButton(
                        onClick = { onQueryChange("") },
                        contentDescription = "Clear search",
                        darkTheme = darkTheme,
                    ) { AlpineCloseIcon(tint) }
                }
            } else {
                null
            },
        )
        if (query.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            val matches = alpineSearchMatches(query, results)
            if (matches.isEmpty() && results.isNotEmpty()) {
                AlpineEmptyState(title = emptyLabel, body = "Try a different search.", darkTheme = darkTheme)
            } else {
                matches.forEach { item ->
                    AlpineListRow(
                        title = item,
                        onClick = { onResultClick?.invoke(item) },
                        darkTheme = darkTheme,
                        showChevron = false,
                    )
                }
            }
        }
    }
}
