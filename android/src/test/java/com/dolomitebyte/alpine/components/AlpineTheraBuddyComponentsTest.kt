package com.dolomitebyte.alpine.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.dolomitebyte.alpine.components.theme.AlpineTheme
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
@Config(sdk = [34], qualifiers = "w390dp-h844dp")
class AlpineTheraBuddyComponentsTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun bannerSlotKeepsHairlineAndFortyEightDpAction() {
        var opened = 0
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                AlpineAdBannerSlot(
                    label = "Werbung",
                    actionLabel = "Werbefrei mit DolomiteByte Pro",
                    onAction = { opened += 1 },
                    darkTheme = true,
                ) {
                    Column(Modifier.fillMaxWidth().height(50.dp)) {}
                }
            }
        }
        composeRule.onNodeWithText("Werbung").assertIsDisplayed()
        composeRule.onNodeWithText("Werbefrei mit DolomiteByte Pro").assertIsDisplayed().performClick()
        val action = composeRule.onNodeWithTag("alpine_ad_banner_action").getUnclippedBoundsInRoot()
        assertTrue(action.height >= 48.dp)
        composeRule.onNodeWithTag("alpine_ad_banner_hairline", useUnmergedTree = true).assertExists()
        composeRule.runOnIdle { assertEquals(1, opened) }
    }

    @Test
    fun segmentedProgressAndMoodScaleStaySelectable() {
        var chosen = 0
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                Column {
                    AlpineSegmentedProgress(filled = 1, darkTheme = false)
                    AlpineMoodScalePicker(selected = 4, onSelect = { chosen = it }, darkTheme = false)
                }
            }
        }
        val progress = composeRule.onNodeWithTag("alpine_segmented_progress").getUnclippedBoundsInRoot()
        assertEquals(4.dp, progress.height)
        composeRule.onNodeWithTag("alpine_mood_scale_2").performClick()
        composeRule.runOnIdle { assertEquals(2, chosen) }
    }

    @Test
    fun dueNowTileShowsVectorConfirmAndSecondaryActions() {
        var confirmed = 0
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                DueNowTile(
                    title = "Jetzt fällig",
                    countLabel = "4",
                    medicationLine = "Desloratadin 5 mg, 1 Tablette",
                    statusLine = "Jetzt fällig · 08:00",
                    confirmLabel = "Genommen",
                    snoozeLabel = "30 Min. später",
                    skipLabel = "Überspringen",
                    onConfirm = { confirmed += 1 },
                    onSnooze = {},
                    onSkip = {},
                    darkTheme = true,
                )
            }
        }
        composeRule.onNodeWithText("Desloratadin 5 mg, 1 Tablette").assertIsDisplayed()
        composeRule.onNodeWithTag("inline_confirm_dose").performClick()
        composeRule.onNodeWithTag("inline_snooze_dose").assertIsDisplayed()
        composeRule.onNodeWithTag("inline_skip_dose").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(1, confirmed) }
    }
}
