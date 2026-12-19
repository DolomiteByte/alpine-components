package com.dolomitebyte.alpine.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.withTabularNumbers

/** Document reader page and zoom controls. */
@Composable
fun DocumentReaderControls(
    currentPage: Int,
    pageCount: Int,
    zoom: Float,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val page = currentPage.coerceIn(1, pageCount.coerceAtLeast(1))
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.hairline, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            AlpineIconButton(onPreviousPage, "Previous page", enabled = page > 1, darkTheme = darkTheme) { AlpineBackIcon(it) }
            AlpineText(
                "Page $page of ${pageCount.coerceAtLeast(1)}",
                AlpineTypography.Default.labelMedium.withTabularNumbers(),
                color = colors.textPrimary,
            )
            AlpineIconButton(onNextPage, "Next page", enabled = page < pageCount, darkTheme = darkTheme) { AlpineChevron(it) }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            AlpineIconButton(onZoomOut, "Zoom out", enabled = zoom > 1f, darkTheme = darkTheme) { AlpineMinusIcon(it) }
            AlpineText(
                "${(zoom * 100).toInt()}%",
                AlpineTypography.Default.caption.withTabularNumbers(),
                color = colors.textSecondary,
            )
            AlpineIconButton(onZoomIn, "Zoom in", enabled = zoom < 4f, darkTheme = darkTheme) { AlpinePlusIcon(it) }
            AlpineGhostButton("Reset", onResetZoom, darkTheme = darkTheme)
        }
    }
}

enum class AlpineMarkdownMode { Edit, Preview }

/** Markdown editor with toolbar and edit or preview switcher. */
@Composable
fun MarkdownEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Notes",
    supportingText: String? = null,
    mode: AlpineMarkdownMode = AlpineMarkdownMode.Edit,
    onModeChange: (AlpineMarkdownMode) -> Unit = {},
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
        if (!supportingText.isNullOrBlank()) {
            AlpineText(supportingText, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
        }
        AlpineSegmentedTabs(
            items = listOf(AlpineSegmentedTabItem("Edit"), AlpineSegmentedTabItem("Preview")),
            selectedIndex = if (mode == AlpineMarkdownMode.Edit) 0 else 1,
            onTabSelected = { onModeChange(if (it == 0) AlpineMarkdownMode.Edit else AlpineMarkdownMode.Preview) },
            darkTheme = darkTheme,
        )
        if (mode == AlpineMarkdownMode.Edit) {
            MarkdownToolbar(
                onBold = {
                    val (next, _) = alpineMarkdownWrap(value.text, value.selection.min, value.selection.max, "**")
                    onValueChange(TextFieldValue(next, TextRange(next.length)))
                },
                onItalic = {
                    val (next, _) = alpineMarkdownWrap(value.text, value.selection.min, value.selection.max, "*")
                    onValueChange(TextFieldValue(next, TextRange(next.length)))
                },
                onHeading = {
                    onValueChange(TextFieldValue("# ${value.text}", TextRange(value.text.length + 2)))
                },
                onList = {
                    onValueChange(TextFieldValue("- ${value.text}", TextRange(value.text.length + 2)))
                },
                darkTheme = darkTheme,
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                textStyle = AlpineTypography.Default.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent.focus),
            )
        } else {
            val blocks = parseAlpineMarkdown(value.text)
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.hairline, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (blocks.isEmpty()) {
                    AlpineText("Nothing to preview yet.", AlpineTypography.Default.bodyMedium, color = colors.textMuted)
                } else {
                    blocks.forEach { block ->
                        when (block.kind) {
                            AlpineMarkdownBlockKind.Heading ->
                                AlpineText(block.text, AlpineTypography.Default.titleLarge, color = colors.textPrimary)
                            AlpineMarkdownBlockKind.Bullet ->
                                AlpineText(block.text, AlpineTypography.Default.bodyLarge, color = colors.textPrimary)
                            AlpineMarkdownBlockKind.Paragraph ->
                                AlpineText(block.text, AlpineTypography.Default.bodyLarge, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarkdownToolbar(
    onBold: () -> Unit,
    onItalic: () -> Unit,
    onHeading: () -> Unit,
    onList: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AlpineSecondaryButton("Bold", onBold, darkTheme = darkTheme)
        AlpineSecondaryButton("Italic", onItalic, darkTheme = darkTheme)
        AlpineSecondaryButton("Heading", onHeading, darkTheme = darkTheme)
        AlpineSecondaryButton("List", onList, darkTheme = darkTheme)
    }
}

/** Attachment picker field. */
@Composable
fun AttachmentField(
    displayName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    emptyLabel: String = "Choose file",
) {
    val colors = alpineColors(darkTheme)
    val border = when {
        !enabled -> colors.hairline
        isError -> colors.error.fg
        else -> colors.borderStrong
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) colors.surface else colors.surfaceSubtle)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlpineIconWell(size = AlpineIconWellSize.Small, darkTheme = darkTheme, tone = if (isError) AlpineIconWellTone.Error else AlpineIconWellTone.Neutral) {
            AlpinePlusIcon(it)
        }
        Spacer(Modifier.width(12.dp))
        AlpineText(
            displayName?.takeIf { it.isNotBlank() } ?: emptyLabel,
            AlpineTypography.Default.bodyLarge,
            color = if (enabled) colors.textPrimary else colors.textDisabled,
        )
    }
}
