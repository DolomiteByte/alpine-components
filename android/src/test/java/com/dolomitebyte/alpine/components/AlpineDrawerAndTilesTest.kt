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
import com.dolomitebyte.alpine.components.theme.AlpineColorScheme
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import org.junit.Assert.assertEquals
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
    fun drawerHeaderShowsBrandTitleSubtitleAndCloses() {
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
        composeRule.onNodeWithText("Publisher dashboard").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Close").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, closed) }
    }

    @Test
    fun drawerFooterShowsBrandVersionAndPromoSlot() {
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
        composeRule.onNodeWithText("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("v2.0.0-alpha").assertIsDisplayed()
        composeRule.onNodeWithText("Upgrade to Pro").assertIsDisplayed()
        composeRule.onNodeWithText("More apps").assertDoesNotExist()
        composeRule.onNodeWithText("Weitere Apps").assertDoesNotExist()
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
        composeRule.onNodeWithText("DolomiteByte").assertIsDisplayed()
    }

    @Test
    fun drawerFooterShowsMoreAppsBelowPromoAndHandlesClick() {
        var opened = 0
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                AlpineDrawerFooter(
                    versionLabel = "v2.0.0-alpha",
                    darkTheme = true,
                    moreAppsLabel = "Weitere Apps",
                    onMoreAppsClick = { opened += 1 },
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
        composeRule.onNodeWithText("Upgrade to Pro").assertIsDisplayed()
        composeRule.onNodeWithText("Weitere Apps").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("DolomiteByte").assertIsDisplayed()
        composeRule.onNodeWithText("v2.0.0-alpha").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(1, opened) }

        val promo = composeRule.onNodeWithText("Upgrade to Pro").getUnclippedBoundsInRoot()
        val moreApps = composeRule.onNodeWithText("Weitere Apps").getUnclippedBoundsInRoot()
        val brand = composeRule.onNodeWithText("DolomiteByte").getUnclippedBoundsInRoot()
        assertTrue("More apps should sit below the promo slot", moreApps.top >= promo.bottom)
        assertTrue("Brand line should sit below More apps", brand.top >= moreApps.bottom)
        assertTrue("More apps row height ${moreApps.height}", moreApps.height >= 48.dp)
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
