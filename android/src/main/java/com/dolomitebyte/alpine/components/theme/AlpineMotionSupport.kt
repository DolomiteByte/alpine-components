package com.dolomitebyte.alpine.components.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

/** True when system animator duration scale is 0. Safe in Robolectric and previews. */
@Composable
fun rememberAlpineReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

/** Semantic Alpine haptic events. */
class AlpineHaptics(private val haptic: HapticFeedback) {
    fun tick() = perform(HapticFeedbackType.TextHandleMove)
    fun longPress() = perform(HapticFeedbackType.LongPress)
    fun confirm() = perform(runCatching { HapticFeedbackType.Confirm }.getOrDefault(HapticFeedbackType.LongPress))
    fun reject() = perform(runCatching { HapticFeedbackType.Reject }.getOrDefault(HapticFeedbackType.LongPress))

    private fun perform(type: HapticFeedbackType) {
        runCatching { haptic.performHapticFeedback(type) }
    }
}

@Composable
fun rememberAlpineHaptics(): AlpineHaptics {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) { AlpineHaptics(haptic) }
}
