package com.dolomitebyte.alpine.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlpineHelpersTest {
    @Test
    fun dialogActionsStackAt130PercentOrNarrowWidth() {
        assertFalse(alpineDialogActionsStacked(1.0f, 400f))
        assertTrue(alpineDialogActionsStacked(1.3f, 400f))
        assertTrue(alpineDialogActionsStacked(1.0f, 320f))
        assertTrue(alpineDialogActionsStacked(1.5f, 300f))
    }

    @Test
    fun searchBarHidesMissingBlankAndDuplicateLabels() {
        assertFalse(alpineSearchBarShowsLabel(null, "Search services"))
        assertFalse(alpineSearchBarShowsLabel("", "Search services"))
        assertFalse(alpineSearchBarShowsLabel("   ", "Search services"))
        assertFalse(alpineSearchBarShowsLabel("Search services", "Search services"))
        assertFalse(alpineSearchBarShowsLabel(" Search scans ", "Search scans"))
        assertTrue(alpineSearchBarShowsLabel("Find a service", "Search services"))
        assertEquals(null, alpineVisibleInputLabel(null))
        assertEquals(null, alpineVisibleInputLabel("  "))
        assertEquals("Name", alpineVisibleInputLabel(" Name "))
    }

    @Test
    fun numberInputAllowsPartialDecimalsAndLeadingMinus() {
        assertTrue(isValidAlpineNumberInput("12,5", allowDecimal = true, allowNegative = false))
        assertTrue(isValidAlpineNumberInput("-3.2", allowDecimal = true, allowNegative = true))
        assertTrue(isValidAlpineNumberInput("-", allowDecimal = false, allowNegative = true))
        assertFalse(isValidAlpineNumberInput("12,5", allowDecimal = false, allowNegative = false))
        assertFalse(isValidAlpineNumberInput("--1", allowDecimal = false, allowNegative = true))
        assertFalse(isValidAlpineNumberInput("1.2.3", allowDecimal = true, allowNegative = false))
    }

    @Test
    fun scaleProgressAndStepsStayInRange() {
        assertEquals(0, alpineScaleValue(-2))
        assertEquals(10, alpineScaleValue(14))
        assertEquals(4, alpineScaleValue(4))
        assertEquals(0f, alpineProgressFraction(10f, 0f))
        assertEquals(0.5f, alpineProgressFraction(5f, 10f))
        assertEquals(1f, alpineProgressFraction(20f, 10f))
        assertEquals(AlpineStepState.Completed, alpineStepState(0, 2))
        assertEquals(AlpineStepState.Active, alpineStepState(2, 2))
        assertEquals(AlpineStepState.Upcoming, alpineStepState(3, 2))
    }

    @Test
    fun markdownSearchMonthAndZoomHelpers() {
        val blocks = parseAlpineMarkdown("# Title\n\n- Item\nBody")
        assertEquals(3, blocks.size)
        assertEquals(AlpineMarkdownBlockKind.Heading, blocks[0].kind)
        assertEquals(AlpineMarkdownBlockKind.Bullet, blocks[1].kind)
        val (wrapped, _) = alpineMarkdownWrap("Hello", 0, 5, "**")
        assertEquals("**Hello**", wrapped)
        assertEquals(listOf("Calm"), alpineSearchMatches("ca", listOf("Calm", "Focus", "Sleep")))
        assertEquals(29, alpineMonthDayCount(2024, 2))
        assertEquals(28, alpineMonthDayCount(2025, 2))
        assertEquals(31, alpineMonthDayCount(2026, 12))
        assertEquals(1f, alpineZoom(1f, -1f))
        assertEquals(4f, alpineZoom(3.5f, 1f))
        assertEquals(2f, alpineZoom(1.5f, 0.5f))
    }

    @Test
    fun collapseProgressUsesFortyToSeventyDpRange() {
        assertEquals(0f, alpineCollapseProgress(0f, 1f), 0.001f)
        assertEquals(0f, alpineCollapseProgress(40f, 1f), 0.001f)
        assertEquals(0.5f, alpineCollapseProgress(55f, 1f), 0.001f)
        assertEquals(1f, alpineCollapseProgress(70f, 1f), 0.001f)
        assertEquals(1f, alpineCollapseProgress(140f, 2f), 0.001f)
        assertEquals(0f, alpineCollapseProgress(80f, 2f), 0.001f)
    }
}
