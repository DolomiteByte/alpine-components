package com.dolomitebyte.alpine.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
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
class AlpineAlertTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cardMatchesSpecWidthAndButtonHeight() {
        composeRule.setContent {
            AlpineTheme(darkTheme = true) {
                AlpineAlertCard(
                    title = "Zusätzliche Quelle freischalten",
                    body = "Sieh dir eine Prämienanzeige an.",
                    primaryLabel = "Bestätigen",
                    onPrimary = {},
                    secondaryLabel = "Abbrechen",
                    onSecondary = {},
                    actions = AlpineAlertActions.Two,
                    darkTheme = true,
                )
            }
        }
        val title = composeRule.onNodeWithText("Zusätzliche Quelle freischalten").getUnclippedBoundsInRoot()
        val primary = composeRule.onNodeWithText("Bestätigen").getUnclippedBoundsInRoot()
        val secondary = composeRule.onNodeWithText("Abbrechen").getUnclippedBoundsInRoot()
        assertTrue(primary.height >= 48.dp)
        assertTrue(secondary.height >= 48.dp)
        assertTrue(title.width <= 312.dp)
    }

    @Test
    fun closeButtonIsOptionalAndMeetsTouchTarget() {
        composeRule.setContent {
            AlpineTheme(darkTheme = false) {
                AlpineAlertCard(
                    title = "Darstellung wählen",
                    body = "Wähle Hell oder Dunkel.",
                    primaryLabel = "Schließen",
                    onPrimary = {},
                    close = true,
                    onClose = {},
                    darkTheme = false,
                )
            }
        }
        composeRule.onNodeWithText("Darstellung wählen").assertIsDisplayed()
        val close = composeRule.onNodeWithContentDescription("Close dialog").getUnclippedBoundsInRoot()
        assertTrue(close.height >= 48.dp)
        assertTrue(close.width >= 48.dp)
    }
}
