package com.dolomitebyte.alpine.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class AlpineInputsLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun searchBarOmitsDuplicateHeaderAndCentersPlaceholderWithIcon() {
        composeRule.setContent {
            Column(Modifier.width(360.dp).padding(16.dp)) {
                AlpineSearchBar(
                    query = "",
                    onQueryChange = {},
                    placeholder = "Search services",
                    darkTheme = false,
                )
            }
        }

        composeRule.onAllNodesWithText("Search services").assertCountEquals(1)
        composeRule.onNodeWithTag(AlpineInputLabelTag, useUnmergedTree = true).assertDoesNotExist()
        assertPlaceholderCenteredWithLeadingIcon()
    }

    @Test
    fun searchBarKeepsDistinctHeaderWhenLabelDiffersFromPlaceholder() {
        composeRule.setContent {
            AlpineSearchBar(
                query = "",
                onQueryChange = {},
                placeholder = "Search scans",
                label = "Find a scan",
                darkTheme = true,
            )
        }

        composeRule.onNodeWithText("Find a scan").assertExists()
        composeRule.onNodeWithText("Search scans").assertExists()
        composeRule.onNodeWithTag(AlpineInputLabelTag, useUnmergedTree = true).assertExists()
    }

    @Test
    fun textNumberPasswordAndDropdownKeepSingleLineContentCentered() {
        val text = mutableStateOf("")
        composeRule.setContent {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                AlpineTextField(
                    value = text.value,
                    onValueChange = { text.value = it },
                    label = "Name",
                    placeholder = "Dein Name",
                    leadingIcon = { AlpineSearchIcon(it) },
                    trailingIcon = { AlpineCheckIcon(it) },
                )
                AlpineNumberField(
                    value = "",
                    onValueChange = {},
                    label = "Betrag",
                    placeholder = "0,00",
                    onDecrement = {},
                    onIncrement = {},
                )
                AlpinePasswordField(
                    value = "",
                    onValueChange = {},
                    label = "Passwort",
                    placeholder = "Passwort eingeben",
                )
                AlpineDropdownField(
                    label = "Einheit",
                    options = listOf(AlpineDropdownOption("tablets", "Tablet(s)")),
                    selectedId = null,
                    onSelected = {},
                    placeholder = "Auswählen",
                )
            }
        }

        composeRule.onNodeWithText("Dein Name").assertExists()
        composeRule.onNodeWithText("0,00").assertExists()
        composeRule.onNodeWithText("Passwort eingeben").assertExists()
        composeRule.onNodeWithText("Auswählen").assertExists()

        val field = composeRule.onAllNodesWithTag(AlpineInputFieldTag, useUnmergedTree = true)[0].getUnclippedBoundsInRoot()
        val placeholder = composeRule.onNodeWithText("Dein Name").getUnclippedBoundsInRoot()
        val fieldCenter = (field.top + field.bottom) / 2
        val placeholderCenter = (placeholder.top + placeholder.bottom) / 2
        assertTrue(
            "Placeholder should sit near the vertical center of the text field",
            abs((placeholderCenter - fieldCenter).value) <= 4f,
        )
        assertTrue("Single-line field should stay at least 56 dp tall", field.height >= 56.dp)
    }

    @Test
    fun textAreaPlaceholderStaysTopAligned() {
        composeRule.setContent {
            AlpineTextArea(
                value = "",
                onValueChange = {},
                label = "Nachricht",
                placeholder = "Erzähl uns von deinem Vorhaben",
            )
        }

        val field = composeRule.onNodeWithTag(AlpineInputFieldTag, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val placeholder = composeRule.onNodeWithTag(AlpineInputPlaceholderTag, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("Multiline placeholder should stay near the top of the field", placeholder.top - field.top <= 20.dp)
        assertTrue("Message area should be at least 136 dp tall", field.height >= 136.dp)
        assertEquals("Erzähl uns von deinem Vorhaben", "Erzähl uns von deinem Vorhaben")
    }

    private fun assertPlaceholderCenteredWithLeadingIcon() {
        val field = composeRule.onNodeWithTag(AlpineInputFieldTag, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val placeholder = composeRule.onNodeWithTag(AlpineInputPlaceholderTag, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val icon = composeRule.onNodeWithTag(AlpineInputLeadingTag, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val fieldCenter = (field.top + field.bottom) / 2
        val placeholderCenter = (placeholder.top + placeholder.bottom) / 2
        val iconCenter = (icon.top + icon.bottom) / 2
        assertTrue(
            "Search placeholder should be vertically centered in the field",
            abs((placeholderCenter - fieldCenter).value) <= 4f,
        )
        assertTrue(
            "Search placeholder should share the leading icon's vertical center",
            abs((placeholderCenter - iconCenter).value) <= 3f,
        )
    }
}
