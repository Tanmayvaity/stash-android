package io.github.tanmayvaity.stash.feature.categories.data

import io.github.tanmayvaity.stash.core.data.database.dao.SiteRuleDao
import io.github.tanmayvaity.stash.core.data.database.entity.SiteRuleEntity
import io.github.tanmayvaity.stash.core.data.database.entity.SiteRuleWithCategory
import io.github.tanmayvaity.stash.core.data.database.toModel
import io.github.tanmayvaity.stash.core.domain.model.SiteRule
import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SiteRuleRepositoryImpl @Inject constructor(private val dao: SiteRuleDao) : SiteRuleRepository {
    override fun observeRules(): Flow<List<SiteRule>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override suspend fun getRules(): List<SiteRule> = observeRules().first()

    override suspend fun addRule(domain: String, categoryId: Long) {
        dao.upsert(SiteRuleEntity(domain = domain, categoryId = categoryId))
    }

    override suspend fun deleteRule(id: Long) = dao.deleteById(id)

    private fun SiteRuleWithCategory.toModel() = SiteRule(rule.id, rule.domain, category.toModel())
}
