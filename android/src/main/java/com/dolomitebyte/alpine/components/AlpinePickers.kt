package com.dolomitebyte.alpine.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.dolomitebyte.alpine.components.theme.alpineColors

/** Date picker dialog in Alpine chrome. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlpineDatePickerDialog(
    onConfirm: (Long) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    initialSelectedDateMillis: Long? = null,
    selectableDates: SelectableDates = object : SelectableDates {},
    darkTheme: Boolean = isSystemInDarkTheme(),
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
) {
    val colors = alpineColors(darkTheme)
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedDateMillis,
        selectableDates = selectableDates,
    )
    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            AlpinePrimaryButton(
                text = confirmText,
                onClick = { state.selectedDateMillis?.let(onConfirm) },
                enabled = state.selectedDateMillis != null,
                darkTheme = darkTheme,
                showDefaultArrow = false,
            )
        },
        dismissButton = {
            AlpineGhostButton(dismissText, onDismissRequest, darkTheme = darkTheme)
        },
        modifier = modifier,
        colors = androidx.compose.material3.DatePickerDefaults.colors(
            containerColor = colors.surfaceRaised,
        ),
    ) {
        DatePicker(state = state)
    }
}

/** Time picker dialog with confirm and cancel actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlpineTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
    is24Hour: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    val state = rememberTimePickerState(initialHour, initialMinute, is24Hour)
    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AlpineCard(darkTheme = darkTheme, raised = true) {
                TimePicker(state = state)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AlpineSecondaryButton(dismissText, onDismissRequest, Modifier.weight(1f), darkTheme = darkTheme)
                    AlpinePrimaryButton(
                        confirmText,
                        { onConfirm(state.hour, state.minute) },
                        Modifier.weight(1f),
                        darkTheme = darkTheme,
                        showDefaultArrow = false,
                    )
                }
            }
        }
    }
}

/** Date trigger field that opens [AlpineDatePickerDialog]. */
@Composable
fun AlpineDateSelectionField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    Box(modifier) {
        AlpineTextField(
            value = value,
            onValueChange = {},
            label = label,
            enabled = enabled,
            readOnly = true,
            darkTheme = darkTheme,
            trailingIcon = { AlpineChevron(it) },
        )
        Box(
            Modifier
                .matchParentSize()
                .clickable(enabled = enabled, onClick = onClick),
        )
    }
}

/** Time trigger field that opens [AlpineTimePickerDialog]. */
@Composable
fun AlpineTimeSelectionField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
) = AlpineDateSelectionField(label, value, onClick, modifier, enabled, darkTheme)
