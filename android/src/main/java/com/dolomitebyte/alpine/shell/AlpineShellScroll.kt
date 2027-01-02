package com.dolomitebyte.alpine.shell

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.alpineCollapseProgress
import kotlin.math.max

internal fun shellDestinationKey(settings: Boolean, pageName: String, tabId: String): String {
    return if (settings) "settings" else if (pageName != "Tabs") "page:$pageName" else "tab:$tabId"
}

@Composable
internal fun rememberShellScrollState(key: String): ScrollState {
    return rememberSaveable(key, saver = ScrollState.Saver) { ScrollState(0) }
}

internal class AlpineShellScrollOffsets {
    val values = mutableStateMapOf<String, Float>()

    fun offset(key: String): Float = values[key] ?: 0f

    fun connection(key: String): NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            val next = (offset(key) - consumed.y).coerceAtLeast(0f)
            values[key] = next
            return Offset.Zero
        }
    }
}

@Composable
internal fun rememberShellScrollOffsets(): AlpineShellScrollOffsets = remember { AlpineShellScrollOffsets() }

@Composable
internal fun shellCollapseProgress(scrollState: ScrollState, nestedOffset: Float): Float {
    val density = LocalDensity.current.density
    val scrollPx = max(scrollState.value.toFloat(), nestedOffset)
    return alpineCollapseProgress(scrollPx, density)
}

internal fun shellCollapseRangePx(density: Float): Float = 70f * density
