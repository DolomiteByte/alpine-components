package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme

/**
 * Shared reminder permission card. Neutral 1 dp tile, close action, and one
 * full-width button for each missing system grant.
 */
@Composable
fun AlpineReminderPermissionCard(
    message: String,
    notificationsGranted: Boolean,
    exactRemindersGranted: Boolean,
    onRequestNotifications: () -> Unit,
    onRequestExactReminders: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Erinnerungen aktivieren",
    notificationsActionLabel: String = "Benachrichtigungen erlauben",
    exactActionLabel: String = "Pünktliche Erinnerungen erlauben",
    closeContentDescription: String = "Schließen",
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val scheme = if (darkTheme) {
        darkColorScheme(
            background = colors.bg,
            onBackground = colors.textPrimary,
            surface = colors.bg,
            onSurface = colors.textPrimary,
            onSurfaceVariant = colors.textSecondary,
            outlineVariant = colors.hairline,
            primaryContainer = colors.accent.primaryContainer,
            onPrimaryContainer = colors.accent.onPrimaryContainer,
            surfaceContainerHigh = colors.surfaceElevated,
        )
    } else {
        lightColorScheme(
            background = colors.bg,
            onBackground = colors.textPrimary,
            surface = colors.bg,
            onSurface = colors.textPrimary,
            onSurfaceVariant = colors.textSecondary,
            outlineVariant = colors.hairline,
            primaryContainer = colors.accent.primaryContainer,
            onPrimaryContainer = colors.accent.onPrimaryContainer,
            surfaceContainerHigh = colors.surfaceElevated,
        )
    }
    MaterialTheme(colorScheme = scheme) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .border(1.dp, colors.hairline, RectangleShape)
            .padding(16.dp)
            .testTag("reminder_permission_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = AlpineTypography.Default.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dismiss_reminder_permission_card")
                    .semantics { contentDescription = closeContentDescription },
            ) {
                AlpineCloseIcon(colors.textPrimary)
            }
        }
        Text(
            text = message,
            style = AlpineTypography.Default.bodyMedium,
            color = colors.textSecondary,
        )
        if (!notificationsGranted) {
            FilledTonalButton(
                onClick = onRequestNotifications,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("reminder_permission_notifications_action"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.accent.primaryContainer,
                    contentColor = colors.accent.onPrimaryContainer,
                ),
            ) {
                Text(notificationsActionLabel)
            }
        }
        if (!exactRemindersGranted) {
            FilledTonalButton(
                onClick = onRequestExactReminders,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("reminder_permission_exact_action"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.surfaceElevated,
                    contentColor = colors.textPrimary,
                ),
            ) {
                Text(exactActionLabel)
            }
        }
    }
    }
}

@Preview(name = "Reminder card dark", showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390)
@Preview(name = "Reminder card light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 390)
@Composable
private fun AlpineReminderPermissionCardPreview() {
    val dark = alpineDarkTheme()
    AlpineTheme(darkTheme = dark) {
        AlpineReminderPermissionCard(
            message = "Damit Erinnerungen auch bei geschlossener App erscheinen, braucht die App die passenden Systemfreigaben.",
            notificationsGranted = false,
            exactRemindersGranted = false,
            onRequestNotifications = {},
            onRequestExactReminders = {},
            onDismiss = {},
            darkTheme = dark,
            modifier = Modifier.padding(16.dp),
        )
    }
}
