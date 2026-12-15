package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository
import javax.inject.Inject

class DeleteSiteRuleUseCase @Inject constructor(private val repository: SiteRuleRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteRule(id)
}
