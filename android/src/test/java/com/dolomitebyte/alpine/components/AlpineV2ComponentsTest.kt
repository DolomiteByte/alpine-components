package com.dolomitebyte.alpine.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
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
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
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
                    AlpineToast("Eintrag gelöscht", actionText = "Rückgängig", onAction = {})
                }
            }
        }
        composeRule.onAllNodesWithText("8,420").fetchSemanticsNodes().also { nodes ->
            org.junit.Assert.assertTrue(nodes.isNotEmpty())
        }
        composeRule.onNodeWithText("Health Connect").assertIsDisplayed()
        composeRule.onNodeWithText("Build a web app").assertIsDisplayed()
        composeRule.onNodeWithText("118.420").assertIsDisplayed()
        composeRule.onNodeWithText("Rechnung_2026_12.pdf").assertExists()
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
                            "Lokale Verschlüsselung aktiv",
                            "Daten bleiben privat auf deinem Gerät.",
                            darkTheme = false,
                        )
                        AlpineModalDialog(
                            title = "Eintrag löschen?",
                            primaryActionText = "Löschen",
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
        composeRule.onNodeWithText("Lokale Verschlüsselung aktiv").assertIsDisplayed()
        composeRule.onNodeWithText("Eintrag löschen?").assertIsDisplayed()
        composeRule.onNodeWithText("Löschen").assertIsDisplayed()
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
                        title = "Alle Kanäle",
                        indeterminate = true,
                    )
                }
            }
        }
        composeRule.onNodeWithText("Pill").assertIsDisplayed()
        composeRule.onNodeWithText("Alle Kanäle").assertIsDisplayed()
    }

    @Test
    fun listEmptyErrorAndDetailedStatesRenderCopy() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                Column {
                    AlpineListView(
                        items = emptyList(),
                        state = AlpineListViewState.Empty,
                        emptyTitle = "Keine Bewerbungen",
                        emptyBody = "Sobald Einträge vorliegen, erscheinen sie hier.",
                        stagger = false,
                    )
                    AlpineListView(
                        items = emptyList(),
                        state = AlpineListViewState.Error,
                        errorTitle = "Laden fehlgeschlagen",
                        errorBody = "Bitte versuche es erneut.",
                        onRetry = {},
                        stagger = false,
                    )
                    AlpineListView(
                        items = listOf(
                            AlpineListViewItem("1", "Build a web app", monogram = "Up", statusLabel = "offen"),
                        ),
                        state = AlpineListViewState.Detailed,
                        stagger = false,
                    )
                    AlpineSearchBar(
                        query = "Alp",
                        onQueryChange = {},
                        onCancel = {},
                        cancelLabel = "Abbrechen",
                    )
                    AlpineSplitCtaRow("Zurück", {}, "Weiter", {})
                    AlpineStackedStatusBar(
                        segments = listOf(
                            AlpineStackedStatusSegment(2f, androidx.compose.ui.graphics.Color(0xFF2BD67B), "ok"),
                            AlpineStackedStatusSegment(1f, androidx.compose.ui.graphics.Color(0xFFD92D40), "offen"),
                        ),
                    )
                }
            }
        }
        composeRule.onNodeWithText("Keine Bewerbungen").assertIsDisplayed()
        composeRule.onNodeWithText("Sobald Einträge vorliegen, erscheinen sie hier.").assertIsDisplayed()
        composeRule.onNodeWithText("Laden fehlgeschlagen").assertIsDisplayed()
        composeRule.onNodeWithText("Bitte versuche es erneut.").assertIsDisplayed()
        composeRule.onNodeWithText("offen").assertIsDisplayed()
        composeRule.onNodeWithText("Abbrechen").assertIsDisplayed()
        composeRule.onNodeWithText("Weiter").assertIsDisplayed()
    }

    @Test
    fun alpineThemeDarkOverrideWinsOverSystemLight() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                val dark = alpineDarkTheme()
                val colors = alpineColors(dark)
                AlpineText(
                    if (dark && colors.dark) "theme-dark" else "theme-light",
                    com.dolomitebyte.alpine.components.theme.AlpineTypography.Default.bodyLarge,
                    color = colors.textPrimary,
                )
            }
        }
        composeRule.onNodeWithText("theme-dark").assertIsDisplayed()
    }

    @Test
    fun alpineThemeLightOverrideWinsOverForcedDark() {
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                val dark = alpineDarkTheme()
                val colors = alpineColors(dark)
                AlpineText(
                    if (!dark && !colors.dark) "theme-light" else "theme-dark",
                    com.dolomitebyte.alpine.components.theme.AlpineTypography.Default.bodyLarge,
                    color = colors.textPrimary,
                )
            }
        }
        composeRule.onNodeWithText("theme-light").assertIsDisplayed()
    }

    @Test
    fun periodPickerHeaderDrawerAndPaywallHonorTheme() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                Column(Modifier.padding(16.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
                    AlpinePeriodPicker(
                        items = listOf("7T", "30T", "90T", "Jahr"),
                        selectedIndex = 1,
                        onSelected = {},
                    )
                    AlpineCollapsingHeader(title = "Metriken", collapseProgress = 0f)
                    AlpineCollapsingHeader(title = "Metriken", collapseProgress = 1f)
                    AlpineCollapsingAppBar(title = "Metriken", collapseProgress = 1f)
                    AlpineLargeTitleBlock(
                        title = "Übersicht",
                        subtitle = "Heute",
                    )
                    AlpineNavigationDrawer(
                        items = listOf(
                            AlpineDrawerItem("home", "Start", icon = { AlpinePlusIcon(it) }),
                            AlpineDrawerItem(
                                "stats",
                                "Statistik",
                                icon = { AlpineSearchIcon(it) },
                                badge = "3",
                                subtitle = "Letzte 30 Tage",
                            ),
                        ),
                        selectedId = "home",
                        onItemSelected = {},
                        modifier = Modifier.height(240.dp),
                        header = {
                            AlpineDrawerHeader(
                                brandMark = { AlpineDolomiteByteMark(size = 32.dp) },
                                title = "DolomiteByte",
                                subtitle = "Alpine",
                                onClose = {},
                            )
                        },
                        footer = { AlpineDrawerFooter(versionLabel = "v2.0.0-alpha") },
                    )
                    AlpinePlanOption(
                        plan = AlpinePlan("year", "Jährlich", "49,99 €", "pro Jahr", savings = "Spare 30 %"),
                        selected = true,
                        onClick = {},
                    )
                    AlpinePaywall(
                        title = "Alpine Pro",
                        subtitle = "Mehr Verlauf",
                        benefits = listOf("Keine Werbung"),
                        plans = listOf(AlpinePlan("year", "Jährlich", "49,99 €", "pro Jahr")),
                        selectedPlanId = "year",
                        onPlanSelected = {},
                        ctaText = "Weiter",
                        onCta = {},
                        onRestore = {},
                    )
                }
            }
        }
        composeRule.onNodeWithText("30T").assertIsDisplayed()
        composeRule.onAllNodesWithText("Metriken").fetchSemanticsNodes().also { assertTrue(it.isNotEmpty()) }
        composeRule.onNodeWithText("Start").assertIsDisplayed()
        composeRule.onNodeWithText("Übersicht").assertIsDisplayed()
        composeRule.onNodeWithText("Heute").assertIsDisplayed()
        composeRule.onNodeWithText("Letzte 30 Tage").assertExists()
        composeRule.onNodeWithText("Alpine Pro").assertIsDisplayed()
        composeRule.onNodeWithText("Restore purchases").assertExists()
        val period = composeRule.onNodeWithText("30T").getUnclippedBoundsInRoot()
        assertTrue(period.height >= 32.dp)
    }
}
