package io.github.tanmayvaity.stash.feature.links.domain.model

import io.github.tanmayvaity.stash.core.domain.model.Link

/** Date buckets the home screen groups links into, in display order. */
enum class DateGroup { Today, Yesterday, ThisWeek, Earlier }

data class LinkGroup(val group: DateGroup, val links: List<Link>)
