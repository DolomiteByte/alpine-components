package com.dolomitebyte.alpine.components

import org.junit.Assert.assertEquals
import org.junit.Test

class AlpineCountUpTest {
    @Test
    fun countUpKeepsGroupingAndSuffix() {
        assertEquals("0", alpineCountUpDisplay("8,420", 0f))
        assertEquals("4,210", alpineCountUpDisplay("8,420", 0.5f))
        assertEquals("59.210", alpineCountUpDisplay("118.420", 0.5f))
        assertEquals("42%", alpineCountUpDisplay("84%", 0.5f))
        assertEquals("1.041,75 €", alpineCountUpDisplay("2.083,50 €", 0.5f))
        assertEquals("10.406", alpineCountUpDisplay("20.811", 0.5f))
    }
}
