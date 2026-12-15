package io.github.tanmayvaity.stash.feature.links.presentation

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * Short "when" label for a link card, as in the mockup:
 * today "Just now" / "12m ago" / "5h ago", yesterday "9:40 pm", this week "Tue", older "Dec 2"
 * (with the year when it is not this year).
 */
fun timeLabel(savedAt: Instant, clock: Clock, locale: Locale = Locale.getDefault()): String {
    val zone = clock.zone
    val now = clock.instant()
    val today = LocalDate.now(clock)
    val saved = savedAt.atZone(zone)
    val day = saved.toLocalDate()
    return when {
        !day.isBefore(today) -> {
            val age = Duration.between(savedAt, now).coerceAtLeast(Duration.ZERO)
            when {
                age.toMinutes() < 1 -> "Just now"
                age.toHours() < 1 -> "${age.toMinutes()}m ago"
                else -> "${age.toHours()}h ago"
            }
        }
        day == today.minusDays(1) ->
            DateTimeFormatter.ofPattern("h:mm a", locale).format(saved).lowercase(locale)
        day.isAfter(today.minusDays(7)) -> day.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
        day.year == today.year -> DateTimeFormatter.ofPattern("MMM d", locale).format(saved)
        else -> DateTimeFormatter.ofPattern("MMM d, yyyy", locale).format(saved)
    }
}
