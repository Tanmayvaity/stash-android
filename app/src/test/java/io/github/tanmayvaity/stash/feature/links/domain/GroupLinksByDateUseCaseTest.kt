package io.github.tanmayvaity.stash.feature.links.domain

import io.github.tanmayvaity.stash.feature.links.domain.model.DateGroup
import io.github.tanmayvaity.stash.feature.links.domain.usecase.GroupLinksByDateUseCase
import io.github.tanmayvaity.stash.testing.TestData
import io.github.tanmayvaity.stash.testing.TestData.link
import io.github.tanmayvaity.stash.testing.TestData.now
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupLinksByDateUseCaseTest {
    private val group = GroupLinksByDateUseCase(TestData.clock)

    @Test
    fun `buckets links by calendar day`() {
        val links = listOf(
            link(1, savedAt = now.minusHours(2).toInstant()),
            link(2, savedAt = now.withHour(0).withMinute(1).toInstant()),
            link(3, savedAt = now.minusDays(1).withHour(23).toInstant()),
            link(4, savedAt = now.minusDays(2).toInstant()),
            link(5, savedAt = now.minusDays(6).toInstant()),
            link(6, savedAt = now.minusDays(7).toInstant()),
            link(7, savedAt = now.minusDays(30).toInstant()),
        )

        val result = group(links).associate { it.group to it.links.map { l -> l.id } }

        assertEquals(listOf(1L, 2L), result[DateGroup.Today])
        assertEquals(listOf(3L), result[DateGroup.Yesterday])
        assertEquals(listOf(4L, 5L), result[DateGroup.ThisWeek])
        assertEquals(listOf(6L, 7L), result[DateGroup.Earlier])
    }

    @Test
    fun `groups come in display order and empty groups are dropped`() {
        val links = listOf(
            link(1, savedAt = now.minusDays(20).toInstant()),
            link(2, savedAt = now.toInstant()),
        )
        assertEquals(listOf(DateGroup.Today, DateGroup.Earlier), group(links).map { it.group })
    }

    @Test
    fun `links saved after midnight UTC but before local midnight are yesterday`() {
        // 23:30 IST on 15 Dec is 18:00 UTC on 15 Dec; still yesterday locally.
        val lateYesterday = now.minusDays(1).withHour(23).withMinute(30).toInstant()
        assertEquals(DateGroup.Yesterday, group(listOf(link(1, savedAt = lateYesterday))).single().group)
    }
}
