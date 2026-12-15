package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository
import javax.inject.Inject

sealed interface AddSiteRuleResult {
    data class Added(val domain: String) : AddSiteRuleResult
    data object InvalidSite : AddSiteRuleResult
}

/**
 * Adds "links from this site always go to this category". Accepts a domain or a full URL
 * ("https://www.youtube.com/watch?v=1" becomes "youtube.com").
 */
class AddSiteRuleUseCase @Inject constructor(private val repository: SiteRuleRepository) {
    suspend operator fun invoke(site: String, categoryId: Long): AddSiteRuleResult {
        val domain = normalize(site) ?: return AddSiteRuleResult.InvalidSite
        repository.addRule(domain, categoryId)
        return AddSiteRuleResult.Added(domain)
    }

    internal fun normalize(site: String): String? {
        val host = site.trim().lowercase()
            .substringAfter("://")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringAfter('@')
            .substringBefore(':')
            .removePrefix("www.")
            .trimEnd('.')
        return host.takeIf { DOMAIN.matches(it) }
    }

    private companion object {
        val DOMAIN = Regex("^(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z]{2,}$")
    }
}
