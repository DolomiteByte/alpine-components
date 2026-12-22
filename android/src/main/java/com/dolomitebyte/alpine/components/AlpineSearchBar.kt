package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

/** Search field with a clear action and optional result rows. */
@Composable
fun AlpineSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    results: List<String> = emptyList(),
    onResultClick: ((String) -> Unit)? = null,
    emptyLabel: String = "No results",
    label: String? = null,
    loading: Boolean = false,
    onCancel: (() -> Unit)? = null,
    cancelLabel: String? = null,
) {
    val colors = alpineColors(darkTheme)
    val clearSearch = stringResource(R.string.alpine_search_clear)
    val resolvedCancel = cancelLabel ?: stringResource(R.string.alpine_search_cancel)
    val emptyBody = stringResource(R.string.alpine_search_empty_body)
    val visibleLabel = if (alpineSearchBarShowsLabel(label, placeholder)) label else null
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AlpineInputField(
                value = query,
                onValueChange = onQueryChange,
                label = visibleLabel,
                modifier = Modifier.weight(1f),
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
                trailingAction = { tint ->
                    if (loading) {
                        AlpineButtonLoadingIndicator(tint, size = 16.dp)
                    }
                    AnimatedVisibility(
                        visible = !loading && query.isNotEmpty(),
                        enter = scaleIn(
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 550f),
                            initialScale = 0.6f,
                        ) + fadeIn(tween(if (reduced) AlpineMotion.ReducedMotionMs else 160)),
                        exit = scaleOut() + fadeOut(),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clickable(enabled = enabled, role = Role.Button) { onQueryChange("") }
                                .semantics { contentDescription = clearSearch },
                            contentAlignment = Alignment.Center,
                        ) {
                            AlpineCloseIcon(tint)
                        }
                    }
                },
                multiline = false,
                minLines = 1,
                pill = true,
                compact = true,
            )
            AnimatedVisibility(
                visible = onCancel != null,
                enter = slideInHorizontally(
                    animationSpec = tween(if (reduced) AlpineMotion.ReducedMotionMs else 200, easing = AlpineMotion.DecelerateEasing),
                ) { it } + fadeIn(),
                exit = slideOutHorizontally { it } + fadeOut(),
            ) {
                BoxCancel(
                    label = resolvedCancel,
                    enabled = enabled,
                    color = colors.accent.accentText,
                    onClick = {
                        haptics.tick()
                        onCancel?.invoke()
                    },
                )
            }
        }
        if (query.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            val matches = alpineSearchMatches(query, results)
            if (matches.isEmpty() && results.isNotEmpty()) {
                AlpineEmptyState(title = emptyLabel, body = emptyBody, darkTheme = darkTheme)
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

@Composable
private fun BoxCancel(
    label: String,
    enabled: Boolean,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        AlpineText(label, AlpineTypography.Default.labelMedium, color = color)
    }
}
