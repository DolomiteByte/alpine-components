package com.dolomitebyte.alpine.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.withTabularNumbers

/** Maps a scroll offset onto the 40 dp to 70 dp collapse range. */
fun alpineCollapseProgress(scrollOffsetPx: Float, density: Float): Float {
    val start = 40f * density
    val end = 70f * density
    return ((scrollOffsetPx - start) / (end - start)).coerceIn(0f, 1f)
}

@Composable
fun rememberAlpineCollapseProgress(scrollState: ScrollState): Float {
    val density = LocalDensity.current.density
    return alpineCollapseProgress(scrollState.value.toFloat(), density)
}

@Composable
fun rememberAlpineCollapseProgress(listState: LazyListState): Float {
    val density = LocalDensity.current.density
    val offset = if (listState.firstVisibleItemIndex > 0) {
        70f * density
    } else {
        listState.firstVisibleItemScrollOffset.toFloat()
    }
    return alpineCollapseProgress(offset, density)
}

/**
 * DB Metrics collapsing header. Expanded state shows a large title; collapsed
 * state centers the app bar title and draws the bottom hairline.
 */
@Composable
fun AlpineCollapsingHeader(
    title: String,
    modifier: Modifier = Modifier,
    collapseProgress: Float = 0f,
    scrollOffsetPx: Float? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = alpineColors(darkTheme)
    val density = LocalDensity.current.density
    val progress = (scrollOffsetPx?.let { alpineCollapseProgress(it, density) } ?: collapseProgress)
        .coerceIn(0f, 1f)
    val numeric = title.any { it.isDigit() }
    val largeStyle = if (numeric) {
        AlpineTypography.Default.headline.withTabularNumbers()
    } else {
        AlpineTypography.Default.headline
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.canvas)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 8.dp),
        ) {
            if (navigationIcon != null) {
                Box(Modifier.align(Alignment.CenterStart)) { navigationIcon() }
            }
            AlpineText(
                text = title,
                style = AlpineTypography.Default.appBarTitle.copy(textAlign = TextAlign.Center),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 64.dp)
                    .alpha(progress)
                    .semantics { heading() },
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
        AlpineText(
            text = title,
            style = largeStyle,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .alpha(1f - progress)
                .semantics { heading() },
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .alpha(progress)
                .background(colors.hairline),
        )
    }
}
