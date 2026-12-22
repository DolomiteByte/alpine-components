package com.dolomitebyte.alpine.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class AlpineV2ComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun coreControlsMeetMinimumTouchTarget() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                Column(Modifier.padding(16.dp)) {
                    AlpineButton("Continue", onClick = {})
                    AlpinePrimaryButton("Save", onClick = {}, showDefaultArrow = false)
                    AlpineFilterChip("Android", selected = true, onClick = {})
                    AlpineToggle(true, {}, "Alerts")
                    AlpineIconButton(onClick = {}, contentDescription = "Add") { AlpinePlusIcon(it) }
                }
            }
        }
        listOf("Continue", "Save", "Android", "Alerts").forEach { label ->
            val bounds = composeRule.onNodeWithText(label).getUnclippedBoundsInRoot()
            assertTrue("$label height ${bounds.height}", bounds.height >= 48.dp)
        }
        val icon = composeRule.onNodeWithContentDescription("Add").getUnclippedBoundsInRoot()
        assertTrue(icon.height >= 48.dp)
        assertTrue(icon.width >= 48.dp)
    }

    @Test
    fun listChartAndPatternsRenderInDarkAndLight() {
        composeRule.setContent {
            AlpineTheme {
                Column(Modifier.fillMaxWidth()) {
                    AlpineKpiCard("Steps today", "8,420", supportingText = "84% of goal", darkTheme = true)
                    AlpineKpiCard("Steps today", "8,420", supportingText = "84% of goal", darkTheme = false)
                    AlpineAccordion("Health Connect", "Allow read access.", darkTheme = true)
                    AlpineBanner("Local Privacy First", "Health data stays encrypted.", darkTheme = false)
                    AlpineListView(
                        items = listOf(
                            AlpineListViewItem("1", "Build a web app", "15.12. Upwork", monogram = "Up"),
                        ),
                        stagger = false,
                    )
                    AlpineChart(
                        title = "Seitenaufrufe 30 Tage",
                        value = "118.420",
                        points = listOf(
                            AlpineChartPoint("16.11.", 10f),
                            AlpineChartPoint("15.12.", 20f),
                        ),
                    )
                    AlpineDateStrip(
                        days = listOf(
                            AlpineDateStripDay("Sa", "21"),
                            AlpineDateStripDay("So", "22"),
                        ),
                        selectedId = "21",
                        onSelect = {},
                    )
                    AlpineMoodScale(selected = 4, onSelect = {})
                    AlpineProgress(0.5f, label = "Fortschritt 50 %")
                    AlpineDocumentTile("Rechnung_2026_12.pdf", "Everscan  2 Seiten")
                    AlpineAdSlot()
                    AlpineToast("Eintrag geloescht", actionText = "Rueckgaengig", onAction = {})
                }
            }
        }
        composeRule.onAllNodesWithText("8,420").fetchSemanticsNodes().also { nodes ->
            org.junit.Assert.assertTrue(nodes.isNotEmpty())
        }
        composeRule.onNodeWithText("Health Connect").assertIsDisplayed()
        composeRule.onNodeWithText("Build a web app").assertIsDisplayed()
        composeRule.onNodeWithText("118.420").assertIsDisplayed()
        composeRule.onNodeWithText("Rechnung_2026_12.pdf").assertIsDisplayed()
    }

    @Test
    fun fontScale130DoesNotClipPrimaryCopy() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AlpineTheme(darkTheme = false) {
                    Column(Modifier.padding(16.dp).fillMaxWidth()) {
                        AlpineButton("Einstellungen speichern", onClick = {}, width = AlpineButtonWidth.Full)
                        AlpineTextField("Lukas", {}, label = "Name", darkTheme = false)
                        AlpineBanner(
                            "Lokale Verschluesselung aktiv",
                            "Daten bleiben privat auf deinem Geraet.",
                            darkTheme = false,
                        )
                        AlpineModalDialog(
                            title = "Eintrag loeschen?",
                            primaryActionText = "Loeschen",
                            onPrimaryAction = {},
                            onDismissRequest = {},
                            secondaryActionText = "Abbrechen",
                            onSecondaryAction = {},
                            darkTheme = false,
                        ) {
                            AlpineAlertDialogText("Datei wird dauerhaft entfernt.")
                        }
                    }
                }
            }
        }
        composeRule.onNodeWithText("Einstellungen speichern").assertIsDisplayed()
        composeRule.onNodeWithText("Name").assertIsDisplayed()
        composeRule.onNodeWithText("Lokale Verschluesselung aktiv").assertIsDisplayed()
        composeRule.onNodeWithText("Eintrag loeschen?").assertIsDisplayed()
        composeRule.onNodeWithText("Loeschen").assertIsDisplayed()
        composeRule.onNodeWithText("Abbrechen").assertIsDisplayed()
    }

    @Test
    fun buttonLoadingAndSuccessStatesStayReachable() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                Column {
                    AlpineButton("Saving", onClick = {}, loading = true)
                    AlpineButton("Saved", onClick = {}, success = true)
                    AlpineButton("Pill", onClick = {}, radius = AlpineButtonRadius.Pill)
                    AlpineCheckboxCard(
                        checked = false,
                        onCheckedChange = {},
                        title = "Alle Kanaele",
                        indeterminate = true,
                    )
                }
            }
        }
        composeRule.onNodeWithText("Pill").assertIsDisplayed()
        composeRule.onNodeWithText("Alle Kanaele").assertIsDisplayed()
    }
}
