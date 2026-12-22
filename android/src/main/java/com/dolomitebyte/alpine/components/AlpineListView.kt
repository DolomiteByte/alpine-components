package com.dolomitebyte.alpine.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import kotlinx.coroutines.delay

enum class AlpineListViewState { Default, Detailed, Empty, Loading, Error }

enum class AlpineListViewLayout { Default, NoIcon, Multiline, Truncated, Document, ThreeLine, Settings, MultiSelect }

data class AlpineListViewItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val meta: String? = null,
    val monogram: String? = null,
    val documentTag: String? = null,
    val trailing: String? = null,
    val checked: Boolean = false,
)

@Composable
fun AlpineListView(
    items: List<AlpineListViewItem>,
    modifier: Modifier = Modifier,
    state: AlpineListViewState = AlpineListViewState.Default,
    layout: AlpineListViewLayout = AlpineListViewLayout.Default,
    darkTheme: Boolean = isSystemInDarkTheme(),
    emptyTitle: String = "Keine Bewerbungen",
    emptyBody: String = "Sobald Eintraege vorliegen, erscheinen sie hier.",
    errorTitle: String = "Laden fehlgeschlagen",
    errorBody: String = "Bitte versuche es erneut.",
    onRetry: (() -> Unit)? = null,
    onItemClick: ((AlpineListViewItem) -> Unit)? = null,
    selectedIds: Set<String> = emptySet(),
    onToggleSelect: ((String) -> Unit)? = null,
    stagger: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    AnimatedContent(
        targetState = state,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = {
            fadeIn(tween(AlpineMotion.StandardMs, delayMillis = 100)) togetherWith
                fadeOut(tween(150))
        },
        label = "list state",
    ) { current ->
        when (current) {
            AlpineListViewState.Empty -> AlpineEmptyChart(emptyTitle, darkTheme = darkTheme)
            AlpineListViewState.Loading -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AlpineSkeleton(Modifier.size(32.dp), darkTheme = darkTheme, radius = 10.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AlpineSkeleton(Modifier.fillMaxWidth().height(12.dp), darkTheme = darkTheme)
                            AlpineSkeleton(Modifier.fillMaxWidth(0.6f).height(10.dp), darkTheme = darkTheme)
                        }
                    }
                }
            }
            AlpineListViewState.Error -> Column(
                Modifier.fillMaxWidth().alpineFlatTile(colors).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AlpineText(errorTitle, AlpineTypography.Default.titleMedium, color = colors.error.fg)
                AlpineText(errorBody, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
                if (onRetry != null) AlpineGhostButton("Erneut versuchen", onRetry, darkTheme = darkTheme)
            }
            AlpineListViewState.Default, AlpineListViewState.Detailed -> Column(Modifier.fillMaxWidth()) {
                if (layout == AlpineListViewLayout.MultiSelect && selectedIds.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AlpineText(
                            "${selectedIds.size} ausgewaehlt",
                            AlpineTypography.Default.labelMedium,
                            color = colors.textPrimary,
                        )
                    }
                }
                items.forEachIndexed { index, item ->
                    AlpineListViewRow(
                        item = item,
                        index = index,
                        layout = if (current == AlpineListViewState.Detailed) AlpineListViewLayout.Multiline else layout,
                        darkTheme = darkTheme,
                        selected = item.id in selectedIds,
                        stagger = stagger,
                        onClick = {
                            if (layout == AlpineListViewLayout.MultiSelect) {
                                onToggleSelect?.invoke(item.id)
                            } else {
                                onItemClick?.invoke(item)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AlpineListViewRow(
    item: AlpineListViewItem,
    index: Int,
    layout: AlpineListViewLayout,
    darkTheme: Boolean,
    selected: Boolean,
    stagger: Boolean,
    onClick: () -> Unit,
) {
    val colors = alpineColors(darkTheme)
    var progress by remember { mutableFloatStateOf(if (stagger) 0f else 1f) }
    LaunchedEffect(stagger, index) {
        if (stagger) {
            delay((index.coerceAtMost(8) * AlpineMotion.ListStaggerMs).toLong())
            progress = 1f
        }
    }
    val animated by androidx.compose.animation.core.animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(AlpineMotion.ListEnterMs, easing = AlpineMotion.ListEnterEasing),
        label = "list enter",
    )
    val showIcon = layout != AlpineListViewLayout.NoIcon
    val inset = when (layout) {
        AlpineListViewLayout.NoIcon -> 16.dp
        AlpineListViewLayout.Document -> 72.dp
        else -> 64.dp
    }
    Column(
        Modifier
            .fillMaxWidth()
            .alpha(animated)
            .offset(y = ((1f - animated) * 12f).dp)
            .background(if (selected) colors.accent.primary.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(role = Role.Button, indication = ripple(color = colors.textPrimary), interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onClick),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = if (layout == AlpineListViewLayout.ThreeLine || layout == AlpineListViewLayout.Multiline) {
                Alignment.Top
            } else {
                Alignment.CenterVertically
            },
        ) {
            if (layout == AlpineListViewLayout.MultiSelect) {
                AlpineCheckbox(item.id.isNotEmpty() && selected, { onClick() }, darkTheme = darkTheme)
                Spacer(Modifier.width(8.dp))
            }
            if (showIcon) {
                if (layout == AlpineListViewLayout.Document) {
                    Box(
                        Modifier
                            .size(width = 40.dp, height = 52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surface)
                            .padding(4.dp),
                    ) {
                        AlpineText(item.documentTag ?: "PDF", AlpineTypography.Default.caption, color = colors.textMuted)
                    }
                } else {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceElevated),
                        contentAlignment = Alignment.Center,
                    ) {
                        AlpineText(
                            (item.monogram ?: item.title.take(2)),
                            AlpineTypography.Default.caption,
                            color = colors.textPrimary,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                AlpineText(
                    item.title,
                    AlpineTypography.Default.titleMedium,
                    color = colors.textPrimary,
                    maxLines = if (layout == AlpineListViewLayout.Multiline) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!item.subtitle.isNullOrBlank()) {
                    AlpineText(
                        item.subtitle,
                        AlpineTypography.Default.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = if (layout == AlpineListViewLayout.Truncated) 1 else 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (layout == AlpineListViewLayout.ThreeLine && !item.meta.isNullOrBlank()) {
                    AlpineText(item.meta, AlpineTypography.Default.caption, color = colors.textMuted, maxLines = 1)
                }
            }
            if (!item.trailing.isNullOrBlank()) {
                Spacer(Modifier.width(12.dp))
                AlpineText(item.trailing, AlpineTypography.Default.caption, color = colors.textMuted)
            } else if (layout != AlpineListViewLayout.MultiSelect) {
                AlpineChevron(colors.textMuted)
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .padding(start = inset)
                .height(1.dp)
                .background(colors.hairline),
        )
    }
}
