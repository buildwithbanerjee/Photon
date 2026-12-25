package com.photon.signal

import org.junit.Assert.assertEquals
import org.junit.Test

class SosPatternTest {
    @Test fun sosContainsThreeDotsThreeDashesThreeDots() {
        val symbols = "... --- ...".replace(" ", "")
        assertEquals(".........", symbols.filter { it == '.' })
        assertEquals(3, "... --- ...".count { it == '-' })
        assertEquals(9, symbols.length)
    }
}
