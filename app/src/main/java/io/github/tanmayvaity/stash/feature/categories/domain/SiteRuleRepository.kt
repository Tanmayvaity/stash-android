package io.github.tanmayvaity.stash.feature.categories.domain

import io.github.tanmayvaity.stash.core.domain.model.SiteRule
import kotlinx.coroutines.flow.Flow

interface SiteRuleRepository {
    fun observeRules(): Flow<List<SiteRule>>

    suspend fun getRules(): List<SiteRule>

    /** Adds a rule, replacing any existing rule for the same domain. */
    suspend fun addRule(domain: String, categoryId: Long)

    suspend fun deleteRule(id: Long)
}
