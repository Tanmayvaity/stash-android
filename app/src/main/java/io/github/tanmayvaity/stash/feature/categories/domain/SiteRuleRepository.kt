package io.github.tanmayvaity.stash.feature.categories.domain

import io.github.tanmayvaity.stash.core.model.SiteRule
import kotlinx.coroutines.flow.Flow

interface SiteRuleRepository {
    fun observeRules(): Flow<List<SiteRule>>

    suspend fun getRules(): List<SiteRule>
}
