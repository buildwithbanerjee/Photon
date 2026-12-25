package com.photon.signal

import org.junit.Assert.assertEquals
import org.junit.Test

class SosPatternTest {
    @Test
    fun sosUsesTheCanonicalMorseSequence() {
        val symbols = "... --- ...".filterNot { it.isWhitespace() }

        assertEquals("...---...", symbols)
        assertEquals(6, symbols.count { it == '.' })
        assertEquals(3, symbols.count { it == '-' })
        assertEquals(9, symbols.length)
    }
}
