package com.commitpulse.app.work

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class WorkSchedulerTest {

    /** Czwartek, 24 grudnia 2026, 08:00. */
    private val now = LocalDateTime.of(2026, 12, 24, 8, 0)
    private fun hours(isoDay: Int?, hour: String) =
        TimeUnit.MILLISECONDS.toHours(WorkScheduler.initialDelayMillis(isoDay, hour, now))

    @Test
    fun `delay leads to the nearest matching hour and day`() {
        assertEquals(1, hours(null, "09:00"))
        assertEquals(23, hours(null, "07:00"))
        assertEquals(4 * 24 + 1, hours(1, "09:00"))
        assertEquals(7 * 24 - 1, hours(4, "07:00"))
    }

    @Test
    fun `broken hour from storage falls back to the default instead of crashing`() {
        // Regresja: „09” po skasowaniu trzech znaków z „09:00” zamykało aplikację przy każdym starcie.
        listOf("", "0", "09", "09:", "24:00", "09:60", "ab:cd").forEach { broken ->
            assertEquals(broken, 1, hours(null, broken))
        }
    }
}
