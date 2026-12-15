package io.github.tanmayvaity.stash.feature.links.presentation

import io.github.tanmayvaity.stash.testing.TestData.clock
import io.github.tanmayvaity.stash.testing.TestData.now
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class TimeLabelTest {
    private fun label(t: java.time.ZonedDateTime) = timeLabel(t.toInstant(), clock, Locale.US)

    @Test
    fun today() {
        assertEquals("Just now", label(now.minusSeconds(20)))
        assertEquals("12m ago", label(now.minusMinutes(12)))
        assertEquals("2h ago", label(now.minusHours(2)))
    }

    @Test
    fun `yesterday shows the time`() = assertEquals("9:40 pm", label(now.minusDays(1).withHour(21).withMinute(40)))

    @Test
    fun `this week shows the weekday`() = assertEquals("Mon", label(now.minusDays(2)))

    @Test
    fun `older shows the date`() {
        assertEquals("Dec 2", label(now.withDayOfMonth(2)))
        assertEquals("Nov 28, 2025", label(now.withYear(2025).withMonth(11).withDayOfMonth(28)))
    }
}
