package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion
import com.dolomitebyte.alpine.components.theme.withTabularNumbers
import kotlinx.coroutines.delay

enum class AlpineListViewState { Default, Detailed, Empty, Loading, Error }

enum class AlpineListViewLayout {
    Default,
    NoIcon,
    Multiline,
    Truncated,
    Document,
    ThreeLine,
    Settings,
    SettingsToggle,
    SettingsTrigger,
    Checkbox,
    MultiSelect,
}

data class AlpineListViewItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val meta: String? = null,
    val monogram: String? = null,
    val documentTag: String? = null,
    val trailing: String? = null,
    val checked: Boolean = false,
    val statusLabel: String? = null,
)

@Composable
fun AlpineListView(
    items: List<AlpineListViewItem>,
    modifier: Modifier = Modifier,
    state: AlpineListViewState = AlpineListViewState.Default,
    layout: AlpineListViewLayout = AlpineListViewLayout.Default,
    darkTheme: Boolean = alpineDarkTheme(),
    emptyTitle: String? = null,
    emptyBody: String? = null,
    errorTitle: String = "Laden fehlgeschlagen",
    errorBody: String = "Bitte versuche es erneut.",
    onRetry: (() -> Unit)? = null,
    onItemClick: ((AlpineListViewItem) -> Unit)? = null,
    selectedIds: Set<String> = emptySet(),
    onToggleSelect: ((String) -> Unit)? = null,
    stagger: Boolean = true,
    onToggleChange: ((AlpineListViewItem, Boolean) -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val resolvedEmptyTitle = emptyTitle ?: stringResource(R.string.alpine_list_empty_title)
    val resolvedEmptyBody = emptyBody ?: stringResource(R.string.alpine_list_empty_body)
    AnimatedContent(
        targetState = state,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = {
            fadeIn(tween(if (reduced) AlpineMotion.ReducedMotionMs else AlpineMotion.StandardMs, delayMillis = if (reduced) 0 else 100)) togetherWith
                fadeOut(tween(if (reduced) AlpineMotion.ReducedMotionMs else 150))
        },
        label = "list state",
    ) { current ->
        when (current) {
            AlpineListViewState.Empty -> AlpineListEmptyState(resolvedEmptyTitle, resolvedEmptyBody, darkTheme)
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
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.hairline, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AlpineWarningIcon(colors.error.fg, Modifier.size(22.dp))
                    AlpineText(errorTitle, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
                }
                AlpineText(errorBody, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
                if (onRetry != null) {
                    AlpineText(
                        "Erneut versuchen",
                        AlpineTypography.Default.labelMedium,
                        Modifier.clickable(onClick = onRetry).padding(vertical = 8.dp),
                        colors.accent.accentText,
                    )
                }
            }
            AlpineListViewState.Default, AlpineListViewState.Detailed -> Column(Modifier.fillMaxWidth()) {
                if (layout == AlpineListViewLayout.MultiSelect && selectedIds.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AlpineText(
                            "${selectedIds.size} ausgewählt",
                            AlpineTypography.Default.labelMedium.withTabularNumbers(),
                            color = colors.textPrimary,
                        )
                    }
                }
                items.forEachIndexed { index, item ->
                    AlpineListViewRow(
                        item = item,
                        index = index,
                        last = index == items.lastIndex,
                        layout = layout,
                        detailed = current == AlpineListViewState.Detailed,
                        darkTheme = darkTheme,
                        selected = item.id in selectedIds || item.checked,
                        stagger = stagger && !reduced,
                        onClick = {
                            if (layout == AlpineListViewLayout.MultiSelect || layout == AlpineListViewLayout.Checkbox) {
                                onToggleSelect?.invoke(item.id)
                            } else {
                                onItemClick?.invoke(item)
                            }
                        },
                        onToggleChange = onToggleChange,
                    )
                }
            }
        }
    }
}

@Composable
fun AlpineListEmptyState(
    title: String,
    body: String,
    darkTheme: Boolean = alpineDarkTheme(),
    modifier: Modifier = Modifier,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp)
            .dashedBorder(colors.borderStrong, 0.dp)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AlpineClockIcon(colors.textMuted)
        Spacer(Modifier.height(8.dp))
        AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
        Spacer(Modifier.height(4.dp))
        AlpineText(body, AlpineTypography.Default.bodyMedium, color = colors.textMuted)
    }
}

@Composable
private fun AlpineListViewRow(
    item: AlpineListViewItem,
    index: Int,
    last: Boolean,
    layout: AlpineListViewLayout,
    detailed: Boolean,
    darkTheme: Boolean,
    selected: Boolean,
    stagger: Boolean,
    onClick: () -> Unit,
    onToggleChange: ((AlpineListViewItem, Boolean) -> Unit)?,
) {
    val colors = alpineColors(darkTheme)
    var progress by remember { mutableFloatStateOf(if (stagger) 0f else 1f) }
    LaunchedEffect(stagger, index) {
        if (stagger) {
            delay((index.coerceAtMost(8) * AlpineMotion.ListStaggerMs).toLong())
            progress = 1f
        } else {
            progress = 1f
        }
    }
    val animated by androidx.compose.animation.core.animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(AlpineMotion.ListEnterMs, easing = AlpineMotion.ListEnterEasing),
        label = "list enter",
    )
    val settingsToggle = layout == AlpineListViewLayout.SettingsToggle || layout == AlpineListViewLayout.Settings
    val settingsTrigger = layout == AlpineListViewLayout.SettingsTrigger
    val checkbox = layout == AlpineListViewLayout.Checkbox || layout == AlpineListViewLayout.MultiSelect
    val showIcon = layout != AlpineListViewLayout.NoIcon && !settingsToggle && !settingsTrigger
    val inset = when (layout) {
        AlpineListViewLayout.NoIcon, AlpineListViewLayout.Settings, AlpineListViewLayout.SettingsToggle, AlpineListViewLayout.SettingsTrigger -> 16.dp
        AlpineListViewLayout.Document -> 72.dp
        else -> 64.dp
    }
    val rowLayout = if (detailed) AlpineListViewLayout.Multiline else layout
    Column(
        Modifier
            .fillMaxWidth()
            .alpha(animated)
            .offset(y = ((1f - animated) * 12f).dp)
            .background(if (selected && checkbox) colors.accent.primary.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(role = Role.Button, indication = ripple(color = colors.textPrimary), interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onClick),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = if (rowLayout == AlpineListViewLayout.ThreeLine || rowLayout == AlpineListViewLayout.Multiline) {
                Alignment.Top
            } else {
                Alignment.CenterVertically
            },
        ) {
            if (checkbox) {
                AlpineCheckbox(selected, { onClick() }, darkTheme = darkTheme)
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
                            .background(colors.surface2),
                        contentAlignment = Alignment.Center,
                    ) {
                        AlpineText(
                            (item.monogram ?: item.title.take(2)),
                            AlpineTypography.Default.monogram,
                            color = colors.textSecondary,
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
                    maxLines = if (rowLayout == AlpineListViewLayout.Multiline) 2 else 1,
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
            when {
                detailed -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(colors.accent.primary))
                        AlpineText(
                            item.statusLabel ?: item.trailing ?: "offen",
                            AlpineTypography.Default.caption,
                            color = colors.textMuted,
                        )
                    }
                }
                settingsToggle -> AlpineToggle(
                    checked = item.checked,
                    onCheckedChange = { onToggleChange?.invoke(item, it) },
                    label = item.title,
                    darkTheme = darkTheme,
                    modifier = Modifier.width(72.dp),
                )
                settingsTrigger -> {
                    if (!item.trailing.isNullOrBlank()) {
                        AlpineText(item.trailing, AlpineTypography.Default.caption.withTabularNumbers(), color = colors.textMuted)
                        Spacer(Modifier.width(8.dp))
                    }
                    AlpineChevron(colors.textMuted)
                }
                !item.trailing.isNullOrBlank() -> {
                    Spacer(Modifier.width(12.dp))
                    AlpineText(item.trailing, AlpineTypography.Default.caption.withTabularNumbers(), color = colors.textMuted)
                }
                !checkbox -> AlpineChevron(colors.textMuted)
            }
        }
        if (!last) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = inset)
                    .height(1.dp)
                    .background(colors.hairline),
            )
        }
    }
}
