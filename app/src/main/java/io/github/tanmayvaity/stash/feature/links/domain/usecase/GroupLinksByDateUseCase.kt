package io.github.tanmayvaity.stash.feature.links.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.links.domain.model.DateGroup
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkGroup
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/**
 * Buckets links into Today, Yesterday, This week (the 5 days before yesterday) and Earlier,
 * using the device's calendar days. Empty groups are dropped; links keep their order.
 */
class GroupLinksByDateUseCase @Inject constructor(private val clock: Clock) {
    operator fun invoke(links: List<Link>): List<LinkGroup> {
        val today = LocalDate.now(clock)
        val zone = clock.zone
        return links
            .groupBy { link ->
                val day = link.savedAt.atZone(zone).toLocalDate()
                when {
                    !day.isBefore(today) -> DateGroup.Today
                    day == today.minusDays(1) -> DateGroup.Yesterday
                    day.isAfter(today.minusDays(7)) -> DateGroup.ThisWeek
                    else -> DateGroup.Earlier
                }
            }
            .toSortedMap()
            .map { (group, items) -> LinkGroup(group, items) }
    }
}
