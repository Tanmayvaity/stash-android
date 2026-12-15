package io.github.tanmayvaity.stash.core.model

/** Links from [domain] (and its subdomains) always go to [category]. */
data class SiteRule(val id: Long, val domain: String, val category: Category)
