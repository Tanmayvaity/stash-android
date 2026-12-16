package io.github.tanmayvaity.stash.testing

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.domain.model.Link
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

object TestData {
    val zone: ZoneId = ZoneId.of("Asia/Kolkata")

    /** Wednesday 16 Dec 2026, 10:00 in [zone]. */
    val now: ZonedDateTime = ZonedDateTime.of(2026, 12, 16, 10, 0, 0, 0, zone)
    val clock: Clock = Clock.fixed(now.toInstant(), zone)

    val dev = Category(1, "Dev", 0, "code", pinned = true)
    val ai = Category(2, "AI", 1, "bot", pinned = true)
    val videos = Category(4, "Videos", 3, "play")
    val categories = listOf(dev, ai, videos)

    fun link(
        id: Long,
        title: String = "Link $id",
        savedAt: Instant = now.toInstant(),
        category: Category? = dev,
        domain: String = "example.com",
        tags: List<String> = emptyList(),
        imageUrl: String? = null,
    ) = Link(
        id = id,
        url = "https://$domain/$id",
        title = title,
        description = null,
        domain = domain,
        category = category,
        autoSorted = true,
        tags = tags,
        savedAt = savedAt,
        imageUrl = imageUrl,
    )
}
