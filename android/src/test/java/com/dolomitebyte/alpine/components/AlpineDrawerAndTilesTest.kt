package com.dolomitebyte.alpine.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.dolomitebyte.alpine.components.theme.AlpineColorScheme
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class AlpineDrawerAndTilesTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun drawerDefaultsUseStandardWidthAndCanvasBackground() {
        assertEquals(304.dp, AlpineDrawerDefaults.Width)
        assertEquals(Color(0xFF0B0C0E), AlpineColorScheme.dark().bg)
        assertEquals(Color(0xFFFFFFFF), AlpineColorScheme.light().bg)

        var darkContainer: Color? = null
        var lightContainer: Color? = null
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                darkContainer = AlpineDrawerDefaults.containerColor(darkTheme = true)
                lightContainer = AlpineDrawerDefaults.containerColor(darkTheme = false)
                AlpineNavigationDrawer(
                    items = listOf(
                        AlpineDrawerItem("home", "Start", icon = { AlpinePlusIcon(it) }),
                    ),
                    selectedId = "home",
                    onItemSelected = {},
                    darkTheme = true,
                    modifier = Modifier
                        .height(240.dp)
                        .testTag("drawer"),
                )
            }
        }
        composeRule.runOnIdle {
            assertEquals(Color(0xFF0B0C0E), darkContainer)
            assertEquals(Color(0xFFFFFFFF), lightContainer)
        }
        val drawer = composeRule.onNodeWithTag("drawer").getUnclippedBoundsInRoot()
        assertEquals(304.dp, drawer.width)
        assertInteriorPixel("drawer", AlpineColorScheme.dark().bg)
    }

    @Test
    fun drawerHeaderShowsBrandTitleAndClosesWithoutSubtitle() {
        var closed = 0
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                AlpineDrawerHeader(
                    brandMark = { AlpineDolomiteByteMark(size = 32.dp) },
                    title = "Pubdash",
                    subtitle = "Publisher dashboard",
                    onClose = { closed += 1 },
                    closeContentDescription = "Close",
                    darkTheme = false,
                )
            }
        }
        composeRule.onNodeWithText("Pubdash").assertIsDisplayed()
        composeRule.onNodeWithText("Publisher dashboard").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Close").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, closed) }
    }

    @Test
    fun signedOutAccountHeaderDrawsFullWidthTopHairlineUnderTheAppRow() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                Column(
                    Modifier
                        .width(AlpineDrawerDefaults.Width)
                        .background(AlpineDrawerDefaults.containerColor(darkTheme = true))
                        .testTag("signed_out_drawer"),
                ) {
                    AlpineDrawerHeader(
                        brandMark = { AlpineDolomiteByteMark(size = 32.dp) },
                        title = "Pubdash",
                        onClose = {},
                        darkTheme = true,
                    )
                    AlpineDrawerAccountHeader(darkTheme = true) {
                        AlpineText(
                            "DolomiteByte Konto",
                            AlpineTypography.Default.titleMedium,
                            color = AlpineColorScheme.dark().textPrimary,
                        )
                    }
                }
            }
        }
        val header = composeRule.onNodeWithTag("alpine_drawer_account_header").getUnclippedBoundsInRoot()
        val hairline = composeRule.onNodeWithTag("alpine_drawer_account_top_hairline", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val appRow = composeRule.onNodeWithText("Pubdash").getUnclippedBoundsInRoot()
        assertEquals(304.dp, header.width)
        assertEquals(304.dp, hairline.width)
        assertEquals(1.dp, hairline.height)
        assertTrue(hairline.top >= appRow.bottom)
        assertTopHairline("alpine_drawer_account_header", Color(0xFF24272C))
        composeRule.onNodeWithTag("alpine_drawer_account_bottom_hairline", useUnmergedTree = true).assertExists()
    }

    @Test
    fun signedOutAccountHeaderUsesLightHairline() {
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                Column(
                    Modifier
                        .width(AlpineDrawerDefaults.Width)
                        .background(AlpineDrawerDefaults.containerColor(darkTheme = false)),
                ) {
                    AlpineDrawerAccountHeader(darkTheme = false) {
                        AlpineText(
                            "DolomiteByte Konto",
                            AlpineTypography.Default.titleMedium,
                            color = AlpineColorScheme.light().textPrimary,
                        )
                    }
                }
            }
        }
        val hairline = composeRule.onNodeWithTag("alpine_drawer_account_top_hairline", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertEquals(304.dp, hairline.width)
        assertEquals(1.dp, hairline.height)
        assertTopHairline("alpine_drawer_account_header", Color(0xFFE6E8EB))
    }

    @Test
    fun drawerItemsRenderPubdashIconTitleSubtitleAndBadge() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                AlpineNavigationDrawer(
                    items = listOf(
                        AlpineDrawerItem(
                            id = "home",
                            label = "Start",
                            icon = { AlpinePlusIcon(it) },
                            subtitle = "Übersicht",
                        ),
                        AlpineDrawerItem(
                            id = "stats",
                            label = "Statistik",
                            icon = { AlpineSearchIcon(it) },
                            badge = "3",
                            subtitle = "Letzte 30 Tage",
                        ),
                    ),
                    selectedId = "home",
                    onItemSelected = {},
                    darkTheme = true,
                    modifier = Modifier.height(320.dp),
                )
            }
        }
        composeRule.onNodeWithText("Start").assertIsDisplayed()
        composeRule.onNodeWithText("Übersicht").assertIsDisplayed()
        composeRule.onNodeWithText("Statistik").assertIsDisplayed()
        composeRule.onNodeWithText("Letzte 30 Tage").assertIsDisplayed()
        composeRule.onNodeWithText("3").assertIsDisplayed()
    }

    @Test
    fun drawerFooterShowsBrandVersionAndIgnoresDeprecatedPromoSlot() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                AlpineDrawerFooter(
                    versionLabel = "v2.0.0-alpha",
                    darkTheme = true,
                    promoContent = {
                        AlpineText(
                            "Upgrade to Pro",
                            AlpineTypography.Default.titleMedium,
                            color = alpineColors(true).textPrimary,
                        )
                    },
                )
            }
        }
        composeRule.onNodeWithContentDescription("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("v2.0.0-alpha").assertIsDisplayed()
        composeRule.onNodeWithText("Upgrade to Pro").assertDoesNotExist()
        composeRule.onNodeWithText("More apps").assertDoesNotExist()
        composeRule.onNodeWithText("Weitere Apps").assertDoesNotExist()
    }

    @Test
    fun drawerHeaderIs74DpWithA48DpCloseTarget() {
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                AlpineDrawerHeader(
                    brandMark = { AlpineDolomiteByteMark(size = 36.dp) },
                    title = "Pubdash",
                    subtitle = "Lokal zuerst",
                    onClose = {},
                    closeContentDescription = "Close",
                    darkTheme = false,
                    modifier = Modifier.testTag("drawer-header"),
                )
            }
        }
        composeRule.onNodeWithText("Lokal zuerst").assertDoesNotExist()
        val header = composeRule.onNodeWithTag("drawer-header").getUnclippedBoundsInRoot()
        val close = composeRule.onNodeWithTag("alpine_drawer_close").getUnclippedBoundsInRoot()
        assertEquals(74.dp, header.height)
        assertEquals(48.dp, close.width)
        assertEquals(48.dp, close.height)
    }

    @Test
    fun drawerFooterBrandRowMatchesPubdashInDarkTheme() {
        assertDrawerFooterBrandRow(darkTheme = true)
    }

    @Test
    fun drawerFooterBrandRowMatchesPubdashInLightTheme() {
        assertDrawerFooterBrandRow(darkTheme = false)
    }

    @Test
    @Config(sdk = [34], qualifiers = "w240dp-h400dp")
    fun drawerFooterKeepsBrandAndVersionApartOnNarrowWidth() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                Column(
                    Modifier
                        .width(240.dp)
                        .background(alpineColors(true).bg),
                ) {
                    AlpineDrawerFooter(
                        versionLabel = "v2.0.0-alpha",
                        brand = "DolomiteByte",
                        darkTheme = true,
                    )
                }
            }
        }
        val logo = composeRule.onNodeWithContentDescription("DolomiteByte").getUnclippedBoundsInRoot()
        val brand = composeRule.onNodeWithText("DolomiteByte").getUnclippedBoundsInRoot()
        val version = composeRule.onNodeWithText("v2.0.0-alpha").getUnclippedBoundsInRoot()
        assertEquals(20.dp, logo.width)
        assertEquals(20.dp, logo.height)
        assertTrue("Brand should sit to the right of the logo", brand.left >= logo.right)
        assertTrue(
            "Brand and version should keep an 8 dp gap, brand.right=${brand.right} version.left=${version.left}",
            version.left >= brand.right + 8.dp,
        )
        assertTrue("Version should stay on the far right of the brand", version.left > brand.left)
    }

    @Test
    fun drawerFooterHidesMoreAppsUntilClickHandlerIsProvided() {
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                AlpineDrawerFooter(
                    versionLabel = "v2.0.0-alpha",
                    darkTheme = false,
                    moreAppsLabel = "Weitere Apps",
                )
            }
        }
        composeRule.onNodeWithText("Weitere Apps").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("DolomiteByte").assertIsDisplayed()
    }

    @Test
    fun drawerFooterShowsMoreAppsAndHandlesClick() {
        var opened = 0
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                Column(Modifier.background(alpineColors(true).bg)) {
                    AlpineDrawerFooter(
                        versionLabel = "v2.0.0-alpha",
                        darkTheme = true,
                        moreAppsLabel = "Weitere Apps",
                        onMoreAppsClick = { opened += 1 },
                    )
                }
            }
        }
        composeRule.onNodeWithText("Weitere Apps").assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("v2.0.0-alpha").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(1, opened) }

        val moreApps = composeRule.onNodeWithTag("alpine_drawer_more_apps").getUnclippedBoundsInRoot()
        val brand = composeRule.onNodeWithTag("alpine_drawer_brand_row").getUnclippedBoundsInRoot()
        assertTrue("Brand line should sit below More apps", brand.top >= moreApps.bottom)
        assertEquals(48.dp, moreApps.height)
        assertEquals(56.dp, brand.height)
    }

    @Test
    fun drawerFooterKeepsSingleDividerAboveMoreAppsWithoutPromo() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                Column(Modifier.background(alpineColors(true).bg)) {
                    AlpineDrawerFooter(
                        versionLabel = "v2.0.0-alpha",
                        darkTheme = true,
                        moreAppsLabel = "Weitere Apps",
                        onMoreAppsClick = {},
                        modifier = Modifier.testTag("drawer-footer"),
                    )
                }
            }
        }
        composeRule.onNodeWithText("Weitere Apps").assertIsDisplayed()
        val footer = composeRule.onNodeWithTag("drawer-footer").getUnclippedBoundsInRoot()
        val moreApps = composeRule.onNodeWithText("Weitere Apps").getUnclippedBoundsInRoot()
        val gap = moreApps.top - footer.top
        assertTrue("More apps should sit just below one hairline, gap=$gap", gap <= 2.dp)
        assertHairlineAt(footer.top, footer.left, AlpineColorScheme.dark().hairline)
        assertNoHairlineJustBelow(footer.top, footer.left, AlpineColorScheme.dark().hairline)
    }

    @Test
    @Config(sdk = [34], qualifiers = "en-w411dp-h891dp")
    fun drawerFooterUsesEnglishMoreAppsLabelByDefault() {
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                AlpineDrawerFooter(
                    versionLabel = "v2.0.0-alpha",
                    darkTheme = false,
                    onMoreAppsClick = {},
                )
            }
        }
        composeRule.onNodeWithText("More apps").assertIsDisplayed()
        val bounds = composeRule.onNodeWithText("More apps").getUnclippedBoundsInRoot()
        assertTrue("More apps row height ${bounds.height}", bounds.height >= 48.dp)
    }

    @Test
    @Config(sdk = [34], qualifiers = "de-w411dp-h891dp")
    fun drawerFooterUsesGermanMoreAppsLabelByDefault() {
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                AlpineDrawerFooter(
                    versionLabel = "v2.0.0-alpha",
                    darkTheme = false,
                    moreAppsLabel = "  ",
                    onMoreAppsClick = {},
                )
            }
        }
        composeRule.onNodeWithText("Weitere Apps").assertIsDisplayed()
        val bounds = composeRule.onNodeWithText("Weitere Apps").getUnclippedBoundsInRoot()
        assertTrue("More apps row height ${bounds.height}", bounds.height >= 48.dp)
    }

    @Test
    fun tileGridAndStatStripDrawTopHairline() {
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                Column(Modifier.background(Color.Magenta)) {
                    AlpineTileGrid(
                        tiles = listOf(
                            AlpineTileGridItem("Saldo", "12.480 €", "Einnahmen"),
                            AlpineTileGridItem("Offen", "24", "Postfächer"),
                        ),
                        darkTheme = false,
                        modifier = Modifier
                            .width(320.dp)
                            .testTag("tile-grid"),
                    )
                    AlpineStatStrip(
                        items = listOf("Proposals" to "12", "Connects" to "41"),
                        darkTheme = false,
                        modifier = Modifier
                            .width(320.dp)
                            .testTag("stat-strip"),
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .testTag("flat-tile"),
                    ) {
                        AlpineTile(darkTheme = false) {
                            AlpineText(
                                "Kachel",
                                AlpineTypography.Default.titleMedium,
                                color = alpineColors(false).textPrimary,
                            )
                        }
                    }
                }
            }
        }

        val hairline = AlpineColorScheme.light().hairline
        assertTopHairline("tile-grid", hairline)
        assertTopHairline("stat-strip", hairline)
        assertTopHairline("flat-tile", hairline)
        composeRule.onNodeWithText("Saldo").assertIsDisplayed()
        composeRule.onNodeWithText("Proposals").assertIsDisplayed()
        composeRule.onNodeWithText("Kachel").assertIsDisplayed()
    }

    private fun assertDrawerFooterBrandRow(darkTheme: Boolean) {
        composeRule.setContent {
            AlpineTheme(darkTheme = darkTheme) {
                Column(
                    Modifier
                        .width(304.dp)
                        .background(alpineColors(darkTheme).bg)
                        .testTag("drawer-footer"),
                ) {
                    AlpineDrawerFooter(
                        versionLabel = "v2.0.0-alpha",
                        darkTheme = darkTheme,
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("v2.0.0-alpha").assertIsDisplayed()

        val footer = composeRule.onNodeWithTag("drawer-footer").getUnclippedBoundsInRoot()
        val logo = composeRule.onNodeWithContentDescription("DolomiteByte").getUnclippedBoundsInRoot()
        val brand = composeRule.onNodeWithText("DolomiteByte").getUnclippedBoundsInRoot()
        val version = composeRule.onNodeWithText("v2.0.0-alpha").getUnclippedBoundsInRoot()
        assertEquals(20.dp, logo.width)
        assertEquals(20.dp, logo.height)
        assertTrue("Logo should sit on the left of the brand row", logo.left >= footer.left + 16.dp)
        assertTrue("Brand should sit 8 dp after the logo", brand.left >= logo.right + 8.dp)
        assertTrue(
            "Brand and version should keep an 8 dp gap, brand.right=${brand.right} version.left=${version.left}",
            version.left >= brand.right + 8.dp,
        )
        assertTrue(
            "Version should sit on the far right, version.right=${version.right} footer.right=${footer.right}",
            footer.right - version.right <= 17.dp,
        )
        assertLogoUsesThemeAsset(logo, darkTheme)
    }

    private fun assertLogoUsesThemeAsset(
        logo: androidx.compose.ui.unit.DpRect,
        darkTheme: Boolean,
    ) {
        composeRule.waitForIdle()
        val bitmap = captureRoot()
        val density = composeRule.activity.resources.displayMetrics.density
        val x = (((logo.left.value + logo.right.value) / 2f) * density).toInt().coerceIn(0, bitmap.width - 1)
        val y = ((logo.top.value + 3f) * density).toInt().coerceIn(0, bitmap.height - 1)
        val pixel = Color(bitmap.getPixel(x, y))
        if (darkTheme) {
            assertTrue(
                "Dark footer logo center $pixel should be the light round mark",
                pixel.red > 0.7f && pixel.green > 0.7f && pixel.blue > 0.7f,
            )
        } else {
            assertTrue(
                "Light footer logo center $pixel should be the dark round mark",
                pixel.red < 0.35f && pixel.green < 0.35f && pixel.blue < 0.35f,
            )
        }
    }

    private fun assertInteriorPixel(tag: String, expected: Color) {
        composeRule.waitForIdle()
        val bounds = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        val bitmap = captureRoot()
        val density = composeRule.activity.resources.displayMetrics.density
        val x = ((bounds.left.value + 24f) * density).toInt().coerceIn(0, bitmap.width - 1)
        val y = ((bounds.bottom.value - 24f) * density).toInt().coerceIn(0, bitmap.height - 1)
        val pixel = Color(bitmap.getPixel(x, y))
        assertTrue(
            "$tag interior pixel $pixel should match $expected",
            colorsClose(pixel, expected),
        )
    }

    private fun assertHairlineBetween(
        top: androidx.compose.ui.unit.Dp,
        bottom: androidx.compose.ui.unit.Dp,
        hairline: Color,
    ) {
        composeRule.waitForIdle()
        val bitmap = captureRoot()
        val density = composeRule.activity.resources.displayMetrics.density
        val y = ((bottom.value - 0.5f) * density).toInt().coerceIn(0, bitmap.height - 1)
        val x = (24f * density).toInt().coerceIn(0, bitmap.width - 1)
        val pixel = Color(bitmap.getPixel(x, y))
        assertTrue(
            "pixel $pixel just above More apps (promo ends at $top) should match hairline $hairline",
            colorsClose(pixel, hairline),
        )
    }

    private fun assertHairlineAt(
        top: androidx.compose.ui.unit.Dp,
        left: androidx.compose.ui.unit.Dp,
        hairline: Color,
    ) {
        composeRule.waitForIdle()
        val bitmap = captureRoot()
        val density = composeRule.activity.resources.displayMetrics.density
        val x = ((left.value + 24f) * density).toInt().coerceIn(0, bitmap.width - 1)
        val y = (top.value * density).toInt().coerceIn(0, bitmap.height - 1)
        val pixel = Color(bitmap.getPixel(x, y))
        assertTrue("pixel $pixel at footer top should match hairline $hairline", colorsClose(pixel, hairline))
    }

    private fun assertNoHairlineJustBelow(
        top: androidx.compose.ui.unit.Dp,
        left: androidx.compose.ui.unit.Dp,
        hairline: Color,
    ) {
        composeRule.waitForIdle()
        val bitmap = captureRoot()
        val density = composeRule.activity.resources.displayMetrics.density
        val x = ((left.value + 24f) * density).toInt().coerceIn(0, bitmap.width - 1)
        val y = ((top.value + 3f) * density).toInt().coerceIn(0, bitmap.height - 1)
        val pixel = Color(bitmap.getPixel(x, y))
        assertFalse(
            "pixel $pixel just below the footer top should not be a second hairline $hairline",
            colorsClose(pixel, hairline),
        )
    }

    private fun captureRoot(): Bitmap {
        return composeRule.runOnUiThread {
            val view = composeRule.activity.window.decorView
            Bitmap.createBitmap(
                view.width.coerceAtLeast(1),
                view.height.coerceAtLeast(1),
                Bitmap.Config.ARGB_8888,
            ).also { output ->
                view.draw(Canvas(output))
            }
        }
    }

    private fun assertTopHairline(tag: String, hairline: Color) {
        composeRule.waitForIdle()
        val bounds = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        val bitmap = composeRule.runOnUiThread {
            val view = composeRule.activity.window.decorView
            Bitmap.createBitmap(
                view.width.coerceAtLeast(1),
                view.height.coerceAtLeast(1),
                Bitmap.Config.ARGB_8888,
            ).also { output ->
                view.draw(Canvas(output))
            }
        }
        val density = composeRule.activity.resources.displayMetrics.density
        val left = (bounds.left.value * density).toInt().coerceIn(0, bitmap.width - 1)
        val top = (bounds.top.value * density).toInt().coerceIn(0, bitmap.height - 1)
        val right = (bounds.right.value * density).toInt().coerceIn(left + 1, bitmap.width)
        val sampleX = (left + ((right - left) / 4)).coerceIn(0, bitmap.width - 1)
        val topColor = Color(bitmap.getPixel(sampleX, top))
        assertTrue(
            "$tag top pixel $topColor should match hairline $hairline",
            colorsClose(topColor, hairline),
        )
        val interiorY = (top + (4 * density).toInt()).coerceAtMost(bitmap.height - 1)
        val interior = Color(bitmap.getPixel(sampleX, interiorY))
        assertTrue(
            "$tag interior pixel $interior should stay off the hairline",
            !colorsClose(interior, hairline),
        )
    }

    private fun colorsClose(actual: Color, expected: Color, tolerance: Float = 0.06f): Boolean {
        return kotlin.math.abs(actual.red - expected.red) <= tolerance &&
            kotlin.math.abs(actual.green - expected.green) <= tolerance &&
            kotlin.math.abs(actual.blue - expected.blue) <= tolerance
    }
}
