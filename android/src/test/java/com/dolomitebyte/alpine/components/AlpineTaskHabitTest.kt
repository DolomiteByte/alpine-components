package com.dolomitebyte.alpine.components

import androidx.activity.ComponentActivity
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
@Config(sdk = [34], qualifiers = "w390dp-h800dp")
class AlpineTaskHabitTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun taskRowMatchesFigmaHeightAndToggles() {
        var checked = false
        compose.setContent {
            AlpineTheme(darkTheme = true) {
                AlpineTaskRow(
                    title = "Wochenplan vorbereiten",
                    subtitle = "Heute · 17:00 · Hohe Priorität",
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
            }
        }
        compose.onNodeWithText("Wochenplan vorbereiten").assertIsDisplayed()
        val bounds = compose.onNodeWithTag("alpine_task_row").getUnclippedBoundsInRoot()
        assertEquals(64.dp, bounds.height)
        compose.onNodeWithTag("alpine_task_row_check").performClick()
        assertTrue(checked)
    }

    @Test
    fun habitTileMatchesFigmaHeightAndCheckTarget() {
        var checked = false
        compose.setContent {
            AlpineTheme(darkTheme = true) {
                AlpineHabitTile(
                    title = "10 Minuten lesen",
                    subtitle = "Täglich · Serie: 12 Tage",
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
            }
        }
        compose.onNodeWithText("10 Minuten lesen").assertIsDisplayed()
        val tile = compose.onNodeWithTag("alpine_habit_tile").getUnclippedBoundsInRoot()
        assertEquals(76.dp, tile.height)
        val check = compose.onNodeWithTag("alpine_habit_tile_check").getUnclippedBoundsInRoot()
        assertEquals(48.dp, check.width)
        assertEquals(48.dp, check.height)
        compose.onNodeWithTag("alpine_habit_tile_check").performClick()
        assertTrue(checked)
    }
}
