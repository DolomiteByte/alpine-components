package com.dolomitebyte.alpine.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.alpineColors
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w840dp-h1100dp-xhdpi")
class AlpineInputsScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun renderInputsAndControlsVerificationPng() {
        composeRule.setContent {
            AlpineTheme {
                Row(Modifier.fillMaxWidth()) {
                    VerificationColumn(darkTheme = false, modifier = Modifier.weight(1f))
                    VerificationColumn(darkTheme = true, modifier = Modifier.weight(1f))
                }
            }
        }
        composeRule.waitForIdle()

        val bitmap = composeRule.runOnUiThread {
            val view = composeRule.activity.window.decorView
            val width = view.width.coerceAtLeast(1)
            val height = view.height.coerceAtLeast(1)
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { output ->
                view.draw(Canvas(output))
            }
        }

        val outputDir = File(System.getProperty("alpine.screenshotDir") ?: "build/outputs/alpine-screenshots")
        val output = File(outputDir, "inputs-and-controls-verify.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { stream ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) { "Failed to write verification PNG" }
        }
        check(output.exists() && output.length() > 0L) { "Verification PNG was not written" }
    }
}

@Composable
private fun VerificationColumn(darkTheme: Boolean, modifier: Modifier = Modifier) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .background(colors.canvas)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineSearchBar(
            query = "",
            onQueryChange = {},
            placeholder = "Search services",
            darkTheme = darkTheme,
        )
        AlpineSearchBar(
            query = "Alpine",
            onQueryChange = {},
            placeholder = "Search scans",
            darkTheme = darkTheme,
        )
        AlpineTextField(
            value = "",
            onValueChange = {},
            label = "Name",
            placeholder = "Dein Name",
            leadingIcon = { AlpineSearchIcon(it) },
            darkTheme = darkTheme,
        )
        AlpineTextField(
            value = "Lukas",
            onValueChange = {},
            label = "Betreff",
            darkTheme = darkTheme,
        )
        AlpineNumberField(
            value = "12,5",
            onValueChange = {},
            label = "Betrag",
            allowDecimal = true,
            darkTheme = darkTheme,
            onDecrement = {},
            onIncrement = {},
        )
        AlpinePasswordField(
            value = "Alpine2026",
            onValueChange = {},
            label = "Passwort",
            darkTheme = darkTheme,
        )
        AlpineDropdownField(
            label = "Einheit",
            options = listOf(
                AlpineDropdownOption("tablets", "Tablet(s)"),
                AlpineDropdownOption("drops", "Drop(s)"),
            ),
            selectedId = "tablets",
            onSelected = {},
            darkTheme = darkTheme,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AlpineFilterChip("All", selected = true, onClick = {}, darkTheme = darkTheme)
            AlpineFilterChip("Revenue", selected = false, onClick = {}, darkTheme = darkTheme)
            AlpineFilterChip("Ad spend", selected = false, onClick = {}, darkTheme = darkTheme)
        }
        AlpinePrimaryButton("Continue", onClick = {}, darkTheme = darkTheme, showDefaultArrow = false)
        AlpineSecondaryButton("Manage", onClick = {}, darkTheme = darkTheme)
        AlpineGhostButton("Skip", onClick = {}, darkTheme = darkTheme)
        AlpineDestructiveButton("Delete", onClick = {}, darkTheme = darkTheme)
        AlpineBottomTabs(
            items = listOf(
                AlpineBottomTabItem("Home", icon = { AlpinePlusIcon(it) }),
                AlpineBottomTabItem("Modules", icon = { AlpineSearchIcon(it) }),
                AlpineBottomTabItem("Settings", icon = { AlpineCheckIcon(it) }),
            ),
            selectedIndex = 1,
            onTabSelected = {},
            darkTheme = darkTheme,
            windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        )
    }
}
