package com.dolomitebyte.alpine.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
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
    label: String? = null,
) {
    val clearSearch = stringResource(R.string.alpine_search_clear)
    val visibleLabel = if (alpineSearchBarShowsLabel(label, placeholder)) label else null
    Column(modifier.fillMaxWidth()) {
        AlpineInputField(
            value = query,
            onValueChange = onQueryChange,
            label = visibleLabel,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            enabled = enabled,
            readOnly = false,
            isError = false,
            errorMessage = null,
            darkTheme = darkTheme,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions.Default,
            leadingIcon = { AlpineSearchIcon(it) },
            trailingIcon = null,
            trailingAction = if (query.isNotEmpty()) {
                { tint ->
                    AlpineIconButton(
                        onClick = { onQueryChange("") },
                        contentDescription = clearSearch,
                        darkTheme = darkTheme,
                    ) { AlpineCloseIcon(tint) }
                }
            } else {
                null
            },
            multiline = false,
            minLines = 1,
            pill = true,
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
