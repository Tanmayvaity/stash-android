package io.github.tanmayvaity.stash.feature.save.data

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability
import io.github.tanmayvaity.stash.feature.ai.domain.OnDeviceModel
import io.github.tanmayvaity.stash.feature.save.domain.CategoryPrompt
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

/**
 * Sorts with the on-device model when the phone has it, and with rules otherwise:
 * 1. The user's site rules always win, and the model isn't asked.
 * 2. If "Use on-device AI" is on and the model is ready, it picks from the user's categories.
 * 3. If the model is missing, slow, fails, or answers None, the keyword result is used.
 */
class OnDeviceAiLinkClassifier @Inject constructor(
    private val rules: RuleBasedLinkClassifier,
    private val model: OnDeviceModel,
    private val settings: SettingsRepository,
) : LinkClassifier {

    override suspend fun classify(link: LinkToClassify, categories: List<Category>): CategorySuggestion? {
        val byRules = rules.classify(link, categories)
        if (byRules?.fromSiteRule == true || categories.isEmpty()) return byRules
        if (!settings.settings.first().useOnDeviceAi) return byRules
        if (model.availability() != AiAvailability.Available) return byRules

        val picked = try {
            withTimeout(TIMEOUT_MS) {
                val answer = model.generate(CategoryPrompt.build(link, categories), CategoryPrompt.MAX_OUTPUT_TOKENS)
                CategoryPrompt.parse(answer, categories)
            }
        } catch (_: TimeoutCancellationException) {
            null
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        } ?: return byRules

        return CategorySuggestion(
            category = picked,
            strength = MatchStrength.Strong,
            reason = "Picked by ${model.displayName} on this phone.",
        )
    }

    private companion object {
        /** Quick save is waiting on this, so never hold it for long. */
        const val TIMEOUT_MS = 4_000L
    }
}
