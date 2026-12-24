package com.commitpulse.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DigestHourTest {

    @Test
    fun `valid hours are padded to HH-mm`() {
        assertEquals("09:00", normalizeHour("09:00"))
        assertEquals("09:05", normalizeHour(" 9:05 "))
        assertEquals("23:59", normalizeHour("23:59"))
        assertEquals("00:00", normalizeHour("0:00"))
    }

    @Test
    fun `half-typed and impossible hours are rejected`() {
        listOf("", "0", "09", "09:", "09:0", ":00", "24:00", "09:60", "9.30", "09:00:00", "-1:00", "ab:cd")
            .forEach { assertNull(it, normalizeHour(it)) }
    }
}
