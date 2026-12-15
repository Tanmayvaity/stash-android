package io.github.tanmayvaity.stash.feature.save.domain.model

/** A cleaned-up link and its display domain (host without "www."). */
data class ParsedLink(val url: String, val domain: String)
