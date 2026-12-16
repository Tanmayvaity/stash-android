package io.github.tanmayvaity.stash.feature.save.data

import io.github.tanmayvaity.stash.core.domain.model.SiteRule
import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
import io.github.tanmayvaity.stash.testing.FakeOnDeviceModel
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.testing.FakeSiteRuleRepository
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.categories
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.github.tanmayvaity.stash.testing.TestData.videos
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class OnDeviceAiLinkClassifierTest {
    private val model = FakeOnDeviceModel()
    private val settings = FakeSettingsRepository()
    private val siteRules = FakeSiteRuleRepository()
    private val classifier = OnDeviceAiLinkClassifier(RuleBasedLinkClassifier(siteRules), model, settings)

    // Keywords alone point to Dev; the tests check when the model's answer replaces that.
    private val link = LinkToClassify("https://blog.example/post", "blog.example", "Kotlin coroutines deep dive", null)

    @Test
    fun modelAnswerIsUsedWhenAvailable() = runTest {
        model.answer = "AI"
        val result = classifier.classify(link, categories)!!
        assertEquals(ai, result.category)
        assertEquals(MatchStrength.Strong, result.strength)
        assertEquals("Picked by Gemini Nano on this phone.", result.reason)
        assertTrue(model.prompts.single().contains("Kotlin coroutines deep dive"))
    }

    @Test
    fun siteRulesWinWithoutAskingTheModel() = runTest {
        siteRules.rules.value = listOf(SiteRule(1, "blog.example", videos))
        model.answer = "AI"
        val result = classifier.classify(link, categories)!!
        assertEquals(videos, result.category)
        assertTrue(result.fromSiteRule)
        assertTrue(model.prompts.isEmpty())
    }

    @Test
    fun rulesAreUsedWhenTheModelIsMissingOrTurnedOff() = runTest {
        model.answer = "AI"
        model.availability = AiAvailability.Unavailable
        assertEquals(dev, classifier.classify(link, categories)?.category)

        model.availability = AiAvailability.Available
        settings.state.value = UserSettings(useOnDeviceAi = false)
        assertEquals(dev, classifier.classify(link, categories)?.category)
        assertTrue(model.prompts.isEmpty())
    }

    @Test
    fun rulesAreUsedWhenTheModelSaysNoneFailsOrIsSlow() = runTest {
        model.answer = "None"
        assertEquals(dev, classifier.classify(link, categories)?.category)

        model.error = IOException("AICore busy")
        assertEquals(dev, classifier.classify(link, categories)?.category)

        model.error = null
        model.answer = "AI"
        model.delayMs = 10_000
        assertEquals(dev, classifier.classify(link, categories)?.category)
    }
}
