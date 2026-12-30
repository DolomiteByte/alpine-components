package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import com.dolomitebyte.alpine.components.theme.AlpineSpaceGrotesk
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.withAlpineMetrics
import kotlinx.coroutines.launch

enum class AlpineAlertActions { One, Two, Stacked }

enum class AlpineAlertTone { Default, Warning, Destructive }

private val AlertShape = RoundedCornerShape(16.dp)
private val AlertButtonShape = RoundedCornerShape(12.dp)

private val AlertTitleStyle = TextStyle(
    fontFamily = AlpineSpaceGrotesk,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    lineHeight = 26.sp,
).withAlpineMetrics()

private val AlertBodyStyle = TextStyle(
    fontFamily = AlpineManrope,
    fontWeight = FontWeight.Medium,
    fontSize = 15.sp,
    lineHeight = 22.sp,
).withAlpineMetrics()

private val AlertButtonStyle = TextStyle(
    fontFamily = AlpineManrope,
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 20.sp,
).withAlpineMetrics()

/**
 * Alpine v2-alpha L3 alert. Width 312 dp, radius 16, padding 24, buttons 48 dp / radius 12.
 * Scrim is 60% black in dark mode and 40% `#0B0C0E` in light mode. No shadow.
 */
@Composable
fun AlpineAlert(
    title: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    body: String? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    actions: AlpineAlertActions = if (secondaryLabel.isNullOrBlank()) AlpineAlertActions.One else AlpineAlertActions.Two,
    tone: AlpineAlertTone = AlpineAlertTone.Default,
    icon: Boolean = false,
    close: Boolean = false,
    darkTheme: Boolean = alpineDarkTheme(),
    primaryEnabled: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    require(actions == AlpineAlertActions.One || (!secondaryLabel.isNullOrBlank() && onSecondary != null)) {
        "Two and stacked alerts need a secondary label and action"
    }
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    val scrimProgress = remember { Animatable(0f) }
    val dialogProgress = remember { Animatable(0f) }
    val scale = remember { Animatable(0.96f) }

    fun dismissThen(after: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            launch { scrimProgress.animateTo(0f, tween(200, easing = EaseOut)) }
            dialogProgress.animateTo(0f, tween(200, easing = EaseOut))
            after()
        }
    }

    LaunchedEffect(Unit) {
        launch { scrimProgress.animateTo(1f, tween(200)) }
        launch { dialogProgress.animateTo(1f, tween(220, easing = EaseOut)) }
        scale.animateTo(1f, tween(220, easing = EaseOut))
    }

    val scrim = if (darkTheme) Color(0x99000000) else Color(0x660B0C0E)
    Dialog(
        onDismissRequest = { dismissThen(onDismissRequest) },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val view = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.SideEffect {
            (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.setDimAmount(0f)
        }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = scrimProgress.value }
                    .background(scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { dismissThen(onDismissRequest) },
                    ),
            )
            AlpineAlertCard(
                title = title,
                body = body,
                primaryLabel = primaryLabel,
                onPrimary = onPrimary,
                secondaryLabel = secondaryLabel,
                onSecondary = onSecondary,
                onClose = { dismissThen(onDismissRequest) },
                actions = actions,
                tone = tone,
                icon = icon,
                close = close,
                darkTheme = darkTheme,
                primaryEnabled = primaryEnabled,
                modifier = modifier
                    .graphicsLayer {
                        alpha = dialogProgress.value
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                content = content,
            )
        }
    }
}

/** The alert panel without the modal scrim, for previews and embedded states. */
@Composable
fun AlpineAlertCard(
    title: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    body: String? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    actions: AlpineAlertActions = if (secondaryLabel.isNullOrBlank()) AlpineAlertActions.One else AlpineAlertActions.Two,
    tone: AlpineAlertTone = AlpineAlertTone.Default,
    icon: Boolean = false,
    close: Boolean = false,
    darkTheme: Boolean = alpineDarkTheme(),
    primaryEnabled: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val sheet = if (darkTheme) Color(0xFF16181C) else Color.White
    val hairline = if (darkTheme) Color(0xFF24272C) else Color(0xFFE6E8EB)
    val titleColor = if (darkTheme) Color(0xFFF3F4F6) else Color(0xFF0B0C0E)
    val bodyColor = if (darkTheme) Color(0xFFA1A7B3) else Color(0xFF4B5260)
    val maxHeight = (LocalConfiguration.current.screenHeightDp.dp - 48.dp).coerceAtLeast(240.dp)
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val cardWidth = 312.dp.coerceAtMost((screenWidth - 32.dp).coerceAtLeast(280.dp)).coerceAtMost(360.dp)

    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.navigationBars).union(WindowInsets.ime))
            .width(cardWidth)
            .heightIn(max = maxHeight)
            .clip(AlertShape)
            .background(sheet)
            .border(1.dp, hairline, AlertShape)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (icon) {
                    AlpineAlertToneIcon(tone = tone, darkTheme = darkTheme)
                }
                AlpineText(
                    text = title,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                    style = AlertTitleStyle,
                    color = titleColor,
                )
                if (close && onClose != null) {
                    AlpineAlertCloseButton(onClick = onClose, darkTheme = darkTheme)
                }
            }
            if (!body.isNullOrBlank()) {
                AlpineText(
                    text = body,
                    modifier = Modifier.fillMaxWidth(),
                    style = AlertBodyStyle,
                    color = bodyColor,
                )
            }
            content?.invoke(this)
        }
        AlpineAlertActionsRow(
            actions = actions,
            tone = tone,
            darkTheme = darkTheme,
            primaryLabel = primaryLabel,
            onPrimary = onPrimary,
            primaryEnabled = primaryEnabled,
            secondaryLabel = secondaryLabel,
            onSecondary = onSecondary,
        )
    }
}

@Composable
private fun AlpineAlertActionsRow(
    actions: AlpineAlertActions,
    tone: AlpineAlertTone,
    darkTheme: Boolean,
    primaryLabel: String,
    onPrimary: () -> Unit,
    primaryEnabled: Boolean,
    secondaryLabel: String?,
    onSecondary: (() -> Unit)?,
) {
    when (actions) {
        AlpineAlertActions.One -> AlpineAlertPrimaryButton(
            label = primaryLabel,
            onClick = onPrimary,
            tone = tone,
            darkTheme = darkTheme,
            enabled = primaryEnabled,
            modifier = Modifier.fillMaxWidth(),
        )
        AlpineAlertActions.Stacked -> Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AlpineAlertPrimaryButton(
                label = primaryLabel,
                onClick = onPrimary,
                tone = tone,
                darkTheme = darkTheme,
                enabled = primaryEnabled,
                modifier = Modifier.fillMaxWidth(),
            )
            AlpineAlertSecondaryButton(
                label = secondaryLabel.orEmpty(),
                onClick = onSecondary ?: {},
                darkTheme = darkTheme,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        AlpineAlertActions.Two -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlpineAlertSecondaryButton(
                label = secondaryLabel.orEmpty(),
                onClick = onSecondary ?: {},
                darkTheme = darkTheme,
                modifier = Modifier.widthIn(min = 104.dp),
            )
            AlpineAlertPrimaryButton(
                label = primaryLabel,
                onClick = onPrimary,
                tone = tone,
                darkTheme = darkTheme,
                enabled = primaryEnabled,
                modifier = Modifier.widthIn(min = 112.dp),
            )
        }
    }
}

@Composable
private fun AlpineAlertPrimaryButton(
    label: String,
    onClick: () -> Unit,
    tone: AlpineAlertTone,
    darkTheme: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val destructive = tone == AlpineAlertTone.Destructive
    val background = when {
        destructive && darkTheme -> Color(0xFFFF6B73)
        destructive -> Color(0xFFC42F3C)
        else -> Color(0xFF0054FF)
    }
    val foreground = if (destructive && darkTheme) Color(0xFF0B0C0E) else Color.White
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(AlertButtonShape)
            .background(if (enabled) background else background.copy(alpha = 0.4f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        AlpineText(text = label, style = AlertButtonStyle, color = foreground)
    }
}

@Composable
private fun AlpineAlertSecondaryButton(
    label: String,
    onClick: () -> Unit,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = if (darkTheme) Color(0xFF5C93FF) else Color(0xFF0047D9)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(AlertButtonShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        AlpineText(text = label, style = AlertButtonStyle, color = color)
    }
}

@Composable
private fun AlpineAlertToneIcon(tone: AlpineAlertTone, darkTheme: Boolean) {
    val tint = when (tone) {
        AlpineAlertTone.Default -> if (darkTheme) Color(0xFF5C93FF) else Color(0xFF0047D9)
        AlpineAlertTone.Warning -> if (darkTheme) Color(0xFFF59E0B) else Color(0xFFB45309)
        AlpineAlertTone.Destructive -> if (darkTheme) Color(0xFFFF6B73) else Color(0xFFC42F3C)
    }
    val icon = when (tone) {
        AlpineAlertTone.Default -> R.drawable.ic_alpine_alert_info
        AlpineAlertTone.Warning -> R.drawable.ic_alpine_alert_warning
        AlpineAlertTone.Destructive -> R.drawable.ic_alpine_alert_delete
    }
    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            colorFilter = ColorFilter.tint(tint),
        )
    }
}

@Composable
private fun AlpineAlertCloseButton(onClick: () -> Unit, darkTheme: Boolean) {
    val tint = if (darkTheme) Color(0xFFA1A7B3) else Color(0xFF4B5260)
    val closeLabel = stringResource(R.string.alpine_dialog_close)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(AlertButtonShape)
            .semantics { contentDescription = closeLabel }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_alpine_alert_close),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            colorFilter = ColorFilter.tint(tint),
        )
    }
}

@Preview(name = "AlpineAlert dark stacked", showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 360)
@Preview(name = "AlpineAlert light stacked", showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun AlpineAlertPreview() {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Box(Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
            AlpineAlertCard(
                title = "Zusätzliche Quelle freischalten",
                body = "Sieh dir eine Prämienanzeige an, um diese Quelle 24 Stunden lang zu nutzen.",
                primaryLabel = "Anzeige ansehen",
                onPrimary = {},
                secondaryLabel = "DolomiteByte Pro",
                onSecondary = {},
                actions = AlpineAlertActions.Stacked,
                close = true,
                onClose = {},
                darkTheme = dark,
            )
        }
    }
}

@Preview(name = "AlpineAlert destructive", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineAlertDestructivePreview() {
    AlpineTheme(darkTheme = true) {
        Box(Modifier.padding(24.dp)) {
            AlpineAlertCard(
                title = "Scan löschen?",
                body = "Das PDF und alle Seiten werden dauerhaft von diesem Gerät entfernt.",
                primaryLabel = "Löschen",
                onPrimary = {},
                secondaryLabel = "Abbrechen",
                onSecondary = {},
                actions = AlpineAlertActions.Two,
                tone = AlpineAlertTone.Destructive,
                icon = true,
                darkTheme = true,
            )
        }
    }
}
