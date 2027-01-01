package com.dolomitebyte.alpine.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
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
@Config(sdk = [34], qualifiers = "w840dp-h2200dp-xhdpi")
class AlpineV2ScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun renderDarkCoreSheet() {
        render("qa-v2-alpha-dark-core.png") {
            AlpineTheme(darkTheme = true) { CoreSheet(darkTheme = true) }
        }
    }

    @Test
    fun renderLightCoreSheet() {
        render("qa-v2-alpha-light-core.png") {
            AlpineTheme(darkTheme = false) { CoreSheet(darkTheme = false) }
        }
    }

    @Test
    fun collapsingTitlePartialDark() {
        renderCollapse("header-partial-dark.png", darkTheme = true, progress = 0.25f)
        assertTitleContrast("header-partial-dark.png", darkTheme = true)
    }

    @Test
    fun collapsingTitleCollapsedDark() {
        renderCollapse("header-collapsed-dark.png", darkTheme = true, progress = 1f)
        assertTitleContrast("header-collapsed-dark.png", darkTheme = true)
    }

    @Test
    fun collapsingTitlePartialLight() {
        renderCollapse("header-partial-light.png", darkTheme = false, progress = 0.25f)
        assertTitleContrast("header-partial-light.png", darkTheme = false)
    }

    @Test
    fun collapsingTitleCollapsedLight() {
        renderCollapse("header-collapsed-light.png", darkTheme = false, progress = 1f)
        assertTitleContrast("header-collapsed-light.png", darkTheme = false)
    }

    private fun renderCollapse(name: String, darkTheme: Boolean, progress: Float) {
        render(name) {
            AlpineTheme(darkTheme = darkTheme) {
                Column(Modifier.background(alpineColors(darkTheme).canvas)) {
                    AlpineCollapsingAppBar(
                        title = "Datenquellen",
                        collapseProgress = progress,
                        darkTheme = darkTheme,
                    )
                }
            }
        }
    }

    private fun assertTitleContrast(name: String, darkTheme: Boolean) {
        val outputDir = File(System.getProperty("alpine.screenshotDir") ?: "build/outputs/alpine-screenshots")
        val bitmap = android.graphics.BitmapFactory.decodeFile(File(outputDir, name).absolutePath)
        val background = if (darkTheme) 0xFF0B0C0E.toInt() else 0xFFFFFFFF.toInt()
        val expected = if (darkTheme) 0xFFF3F4F6.toInt() else 0xFF0B0C0E.toInt()
        var readable = 0
        val midY = (bitmap.height / 3).coerceAtLeast(8)
        for (y in 0 until bitmap.height) {
            for (x in bitmap.width / 4 until bitmap.width * 3 / 4) {
                val pixel = bitmap.getPixel(x, y)
                if (pixel == background) continue
                val distance = channelDistance(pixel, expected)
                if (distance <= 24) readable++
            }
        }
        check(readable > 40) {
            "$name title contrast too low: $readable pixels near the title color (sample y=$midY)"
        }
    }

    private fun channelDistance(pixel: Int, expected: Int): Int {
        val dr = kotlin.math.abs(((pixel shr 16) and 0xFF) - ((expected shr 16) and 0xFF))
        val dg = kotlin.math.abs(((pixel shr 8) and 0xFF) - ((expected shr 8) and 0xFF))
        val db = kotlin.math.abs((pixel and 0xFF) - (expected and 0xFF))
        return maxOf(dr, dg, db)
    }

    @Test
    fun renderCardsTilesSheet() {
        render("qa-v2-alpha-cards-tiles.png") {
            AlpineTheme {
                Row(Modifier.fillMaxWidth()) {
                    CardsSheet(darkTheme = true, modifier = Modifier.weight(1f))
                    CardsSheet(darkTheme = false, modifier = Modifier.weight(1f))
                }
            }
        }
    }

    @Test
    fun renderOverlaysPatternsSheet() {
        render("qa-v2-alpha-overlays-patterns.png") {
            AlpineTheme {
                Row(Modifier.fillMaxWidth()) {
                    OverlaySheet(darkTheme = true, modifier = Modifier.weight(1f))
                    OverlaySheet(darkTheme = false, modifier = Modifier.weight(1f))
                }
            }
        }
    }

    @Test
    fun renderDarkDrawerFooterBrandRow() {
        render("qa-v2-alpha-dark-drawer-footer.png") {
            AlpineTheme(darkTheme = true) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(alpineColors(true).bg),
                ) {
                    AlpineDrawerFooter(
                        versionLabel = "v2.0.0-alpha",
                        darkTheme = true,
                        moreAppsLabel = "More apps",
                        onMoreAppsClick = {},
                    )
                }
            }
        }
    }

    @Test
    fun renderLightDrawerFooterBrandRow() {
        render("qa-v2-alpha-light-drawer-footer.png") {
            AlpineTheme(darkTheme = false) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(alpineColors(false).bg),
                ) {
                    AlpineDrawerFooter(
                        versionLabel = "v2.0.0-alpha",
                        darkTheme = false,
                        moreAppsLabel = "Weitere Apps",
                        onMoreAppsClick = {},
                    )
                }
            }
        }
    }

    @Test
    fun renderFontScale130Sheet() {
        render("qa-v2-alpha-fontscale-130.png") {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AlpineTheme {
                    Row(Modifier.fillMaxWidth()) {
                        CoreSheet(darkTheme = true, modifier = Modifier.weight(1f))
                        CoreSheet(darkTheme = false, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    private fun render(name: String, content: @Composable () -> Unit) {
        composeRule.setContent(content)
        composeRule.waitForIdle()
        val bitmap = composeRule.runOnUiThread {
            val view = composeRule.activity.window.decorView
            val width = view.width.coerceAtLeast(1)
            val height = view.height.coerceAtLeast(1)
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { output ->
                view.draw(Canvas(output))
            }
        }.cropToContent()
        val outputDir = File(System.getProperty("alpine.screenshotDir") ?: "build/outputs/alpine-screenshots")
        val output = File(outputDir, name)
        output.parentFile?.mkdirs()
        output.outputStream().use { stream ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) { "Failed to write $name" }
        }
        check(output.exists() && output.length() > 0L) { "$name was not written" }
    }
}

private fun Bitmap.cropToContent(paddingPx: Int = 24): Bitmap {
    val background = getPixel(0, height - 1)
    var bottom = height - 1
    while (bottom > 0) {
        var empty = true
        for (x in 0 until width) {
            if (getPixel(x, bottom) != background) {
                empty = false
                break
            }
        }
        if (!empty) break
        bottom--
    }
    val croppedHeight = (bottom + 1 + paddingPx).coerceAtMost(height).coerceAtLeast(1)
    return if (croppedHeight >= height) this else Bitmap.createBitmap(this, 0, 0, width, croppedHeight)
}

@Composable
private fun CoreSheet(darkTheme: Boolean, modifier: Modifier = Modifier) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier.background(colors.canvas).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineTopBar("Start", subtitle = "Stand 16:40", darkTheme = darkTheme, scrolled = true)
        AlpineSubTopBar("dolomitebyte.com", onNavigateBack = {}, darkTheme = darkTheme)
        AlpineSegmentedTabs(
            items = listOf("Week", "Month", "Year").map(::AlpineSegmentedTabItem),
            selectedIndex = 0,
            onTabSelected = {},
            darkTheme = darkTheme,
            horizontalInset = 0.dp,
        )
        AlpinePeriodPicker(
            items = listOf("7T", "30T", "90T", "Jahr"),
            selectedIndex = 1,
            onSelected = {},
            darkTheme = darkTheme,
        )
        AlpineSectionHeader(
            title = "Kennzahlen",
            actionLabel = "Anpassen",
            onAction = {},
            darkTheme = darkTheme,
            border = false,
        )
        AlpineListRow(
            title = "Build a web app",
            subtitle = "15.12. Upwork",
            onClick = {},
            darkTheme = darkTheme,
            leading = { AlpineMonogram("Up", darkTheme = darkTheme) },
            showDivider = true,
        )
        AlpineTileGrid(
            tiles = listOf(
                AlpineTileGridItem("Saldo 2026", "12.480 €", "Einnahmen 18.200 €"),
                AlpineTileGridItem("Ungelesen", "24", "3 von 4 Postfächern"),
            ),
            darkTheme = darkTheme,
        )
        AlpineStatStrip(
            items = listOf("Proposals" to "12", "angesehen" to "8", "Connects" to "41"),
            darkTheme = darkTheme,
        )
        AlpineButton("Speichern", onClick = {}, darkTheme = darkTheme)
        AlpineButton("Wird gespeichert", onClick = {}, loading = true, darkTheme = darkTheme)
        AlpineButton("Gespeichert", onClick = {}, success = true, darkTheme = darkTheme)
        AlpineSecondaryButton("Bearbeiten", onClick = {}, darkTheme = darkTheme)
        AlpineSearchBar("", {}, placeholder = "Suche", darkTheme = darkTheme)
        AlpineTextField("lukas@dolomitebyte.com", {}, label = "E-Mail", darkTheme = darkTheme)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AlpineFilterChip("Alle", selected = true, onClick = {}, darkTheme = darkTheme)
            AlpineFilterChip("Android", selected = false, onClick = {}, darkTheme = darkTheme)
        }
        AlpineToggle(true, {}, "Benachrichtigungen", darkTheme = darkTheme)
        AlpineBottomTabs(
            items = listOf(
                AlpineBottomTabItem("Home", icon = { AlpinePlusIcon(it) }, selectedIcon = { AlpineCheckIcon(it) }),
                AlpineBottomTabItem("Journal", icon = { AlpineSearchIcon(it) }, badge = true),
                AlpineBottomTabItem("Profile", icon = { AlpineCheckIcon(it) }),
            ),
            selectedIndex = 0,
            onTabSelected = {},
            darkTheme = darkTheme,
            windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        )
    }
}

@Composable
private fun CardsSheet(darkTheme: Boolean, modifier: Modifier = Modifier) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier.background(colors.canvas).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineKpiCard("STEPS TODAY", "8,420", supportingText = "84% of goal", darkTheme = darkTheme)
        AlpinePremiumCard(
            title = "Unlock Unlimited History",
            description = "Encrypted cloud backup, PDF reports and zero ads.",
            actionText = "Upgrade",
            onClick = {},
            eyebrow = "THERABUDDY PRO",
            darkTheme = darkTheme,
            animateGradient = false,
        )
        AlpineAccordion("Health Connect Synchronisation", "Allow read access for Steps and Sleep.", darkTheme = darkTheme, initiallyExpanded = true)
        AlpineStatusBadge("Taken  +12%", tone = AlpineBadgeTone.Success, darkTheme = darkTheme)
        AlpineBanner("Local Privacy First", "Health data stays encrypted on your device.", darkTheme = darkTheme, onDismiss = {})
        AlpineTile(darkTheme = darkTheme) {
            AlpineText("DefaultTile", com.dolomitebyte.alpine.components.theme.AlpineTypography.Default.titleMedium, color = colors.textPrimary)
        }
        AlpineEmptyChart("Noch keine Daten", darkTheme = darkTheme)
        AlpineListView(
            items = listOf(
                AlpineListViewItem("1", "Build a web app", "15.12. Upwork", monogram = "Up", trailing = "offen"),
                AlpineListViewItem("2", "Fullstack Dev", "15.12. freelancemap", monogram = "Fm", trailing = "offen"),
            ),
            darkTheme = darkTheme,
            stagger = false,
        )
        AlpineChart(
            title = "Seitenaufrufe 30 Tage",
            value = "118.420",
            supportingText = "+18,4 %",
            points = listOf(
                AlpineChartPoint("16.11.", 40f),
                AlpineChartPoint("01.12.", 70f),
                AlpineChartPoint("15.12.", 90f),
            ),
            range = AlpineChartRange.Days30,
            onRangeChange = {},
            darkTheme = darkTheme,
        )
    }
}

@Composable
private fun OverlaySheet(darkTheme: Boolean, modifier: Modifier = Modifier) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier.background(colors.canvas).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineBottomSheetContainer(title = "Dokument-Aktionen", darkTheme = darkTheme) {
            AlpineListRow("Als PDF teilen", onClick = {}, darkTheme = darkTheme, showChevron = false)
            AlpineListRow("In Ordner verschieben", onClick = {}, darkTheme = darkTheme, showChevron = false)
        }
        AlpineFilterSheetContainer(
            title = "Zeitraum",
            options = listOf("7T", "30T", "90T", "Jahr"),
            selectedIndex = 1,
            onSelected = {},
            darkTheme = darkTheme,
        )
        AlpineCollapsingAppBar(title = "Metriken", collapseProgress = 0f, darkTheme = darkTheme)
        AlpineLargeTitleBlock(
            title = "Metriken",
            subtitle = "Heute",
            statusDot = colors.positive,
            darkTheme = darkTheme,
        )
        AlpineNavigationDrawer(
            items = listOf(
                AlpineDrawerItem("home", "Start", icon = { AlpinePlusIcon(it) }, subtitle = "Übersicht"),
                AlpineDrawerItem("stats", "Statistik", icon = { AlpineSearchIcon(it) }, badge = "3"),
            ),
            selectedId = "home",
            onItemSelected = {},
            modifier = Modifier.height(420.dp),
            darkTheme = darkTheme,
            header = {
                AlpineDrawerHeader(
                    brandMark = { AlpineDolomiteByteMark(size = 32.dp, darkTheme = darkTheme) },
                    title = "Pubdash",
                    onClose = {},
                    darkTheme = darkTheme,
                )
            },
            footer = {
                AlpineDrawerFooter(
                    versionLabel = "v2.0.0-alpha",
                    darkTheme = darkTheme,
                    moreAppsLabel = if (darkTheme) "More apps" else "Weitere Apps",
                    onMoreAppsClick = {},
                    promoContent = {
                        AlpineText(
                            "Upgrade to Pro",
                            AlpineTypography.Default.titleMedium,
                            color = alpineColors(darkTheme).textPrimary,
                        )
                    },
                )
            },
        )
        AlpinePaywall(
            title = "Alpine Pro",
            subtitle = "Unbegrenzte Verläufe und Cloud Sync",
            benefits = listOf("Keine Werbung", "PDF Export"),
            plans = listOf(
                AlpinePlan("year", "Jährlich", "49,99 €", "pro Jahr", badge = "Beliebt", savings = "Spare 30 %"),
                AlpinePlan("month", "Monatlich", "5,99 €", "pro Monat"),
            ),
            selectedPlanId = "year",
            onPlanSelected = {},
            ctaText = "Weiter",
            onCta = {},
            onRestore = {},
            darkTheme = darkTheme,
        )
        AlpineAlertDialogContainer(
            title = "Eintrag löschen?",
            primaryActionText = "Löschen",
            onPrimaryAction = {},
            onClose = {},
            secondaryActionText = "Abbrechen",
            onSecondaryAction = {},
            darkTheme = darkTheme,
            destructive = true,
        ) {
            AlpineAlertDialogText("Datei wird dauerhaft entfernt.")
        }
        AlpineToast("Eintrag gelöscht", actionText = "Rückgängig", onAction = {}, darkTheme = darkTheme)
        AlpineDocumentTile("Rechnung_2026_12.pdf", "Everscan  2 Seiten  Lokal", darkTheme = darkTheme)
        AlpineAdSlot(darkTheme = darkTheme)
        AlpineProStrip("Wechsel zu PRO", "Unbegrenzte Verläufe und Cloud Sync", "Upgrade", onClick = {}, darkTheme = darkTheme)
        AlpineDateStrip(
            days = listOf(
                AlpineDateStripDay("Fr", "20"),
                AlpineDateStripDay("Sa", "21"),
                AlpineDateStripDay("So", "22"),
                AlpineDateStripDay("Mo", "23"),
            ),
            selectedId = "21",
            onSelect = {},
            darkTheme = darkTheme,
        )
        AlpineMoodScale(selected = 5, onSelect = {}, darkTheme = darkTheme)
        AlpineStepper(step = 3, total = 4, onBack = {}, onNext = {}, darkTheme = darkTheme)
        AlpineProgress(0.75f, label = "Schritt 3 von 4", darkTheme = darkTheme)
    }
}
