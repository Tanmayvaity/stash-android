package io.github.tanmayvaity.stash.testing

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import io.github.tanmayvaity.stash.core.domain.model.SiteRule
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class FakeLinkRepository(initial: List<Link> = emptyList()) : LinkRepository {
    val links = MutableStateFlow(initial)

    override fun observeLinks(): Flow<List<Link>> = links.map { list -> list.sortedByDescending { it.savedAt } }
    override fun observeLinkCount(): Flow<Int> = links.map { it.size }
    override suspend fun getLink(id: Long): Link? = links.value.find { it.id == id }
    override suspend fun deleteLink(id: Long) { links.value = links.value.filterNot { it.id == id } }
    override suspend fun deleteAllLinks() { links.value = emptyList() }
    override suspend fun deleteLinks(ids: Set<Long>): List<Link> {
        val deleted = links.value.filter { it.id in ids }
        links.value = links.value.filterNot { it.id in ids }
        return deleted
    }
    override suspend fun restoreLinks(links: List<Link>) { this.links.value = this.links.value + links }

    /** Categories to look up by id when moving; tests add theirs. */
    var knownCategories: List<io.github.tanmayvaity.stash.core.domain.model.Category> = listOf(TestData.dev, TestData.ai, TestData.videos)

    override suspend fun moveLinks(ids: Set<Long>, categoryId: Long?): List<Link> {
        val before = links.value.filter { it.id in ids }
        val target = categoryId?.let { id -> knownCategories.first { it.id == id } }
        links.value = links.value.map { if (it.id in ids) it.copy(category = target, autoSorted = false) else it }
        return before
    }

    override suspend fun restoreCategories(links: List<Link>) {
        val byId = links.associateBy { it.id }
        this.links.value = this.links.value.map { l -> byId[l.id]?.let { l.copy(category = it.category, autoSorted = it.autoSorted) } ?: l }
    }

    /** Ids whose page has been checked for a picture. */
    val pictureChecked = mutableSetOf<Long>()
    override suspend fun linksNeedingPicture(limit: Int): List<Link> =
        links.value.filter { it.imageUrl == null && it.id !in pictureChecked }.sortedByDescending { it.savedAt }.take(limit)
    override suspend fun setPicture(id: Long, imageUrl: String?) {
        pictureChecked += id
        links.value = links.value.map { if (it.id == id) it.copy(imageUrl = imageUrl) else it }
    }
}

class FakeCategoryRepository(initial: List<Category> = listOf(TestData.dev, TestData.ai)) : CategoryRepository {
    val categories = MutableStateFlow(initial)

    override fun observeCategories(): Flow<List<Category>> = categories

    override suspend fun findByName(name: String): Category? =
        categories.value.find { it.name.equals(name.trim(), ignoreCase = true) }

    val counts = MutableStateFlow<Map<Long, Int>>(emptyMap())

    override fun observeCategoriesWithCounts(): Flow<List<CategoryWithCount>> =
        combine(categories, counts) { list, c -> list.map { CategoryWithCount(it, c[it.id] ?: 0) } }

    val unsortedCount = MutableStateFlow(0)

    override fun observeUnsortedCount(): Flow<Int> = unsortedCount

    override suspend fun renameCategory(id: Long, name: String) {
        categories.value = categories.value.map { if (it.id == id) it.copy(name = name) else it }
    }

    override suspend fun setCategoryColor(id: Long, colorIndex: Int, colorArgb: Int?) {
        categories.value = categories.value.map { if (it.id == id) it.copy(colorIndex = colorIndex, colorArgb = colorArgb) else it }
    }

    override suspend fun setPinnedCategories(ids: Set<Long>) {
        categories.value = categories.value.map { it.copy(pinned = it.id in ids) }
    }

    override suspend fun setPinned(id: Long, pinned: Boolean) {
        categories.value = categories.value.map { if (it.id == id) it.copy(pinned = pinned) else it }
    }

    override suspend fun deleteCategory(id: Long) {
        categories.value = categories.value.filterNot { it.id == id }
    }

    override suspend fun createCategory(name: String, colorIndex: Int, iconKey: String, colorArgb: Int?): Category {
        val created = Category((categories.value.maxOfOrNull { it.id } ?: 0) + 1, name, colorIndex, iconKey, colorArgb)
        categories.value = categories.value + created
        return created
    }
}

class FakeSiteRuleRepository(initial: List<SiteRule> = emptyList()) : SiteRuleRepository {
    val rules = MutableStateFlow(initial)

    override fun observeRules(): Flow<List<SiteRule>> = rules
    override suspend fun getRules(): List<SiteRule> = rules.value

    override suspend fun addRule(domain: String, categoryId: Long) {
        val category = TestData.categories.first { it.id == categoryId }
        rules.value = rules.value.filterNot { it.domain == domain } +
            SiteRule((rules.value.maxOfOrNull { it.id } ?: 0) + 1, domain, category)
    }

    override suspend fun deleteRule(id: Long) {
        rules.value = rules.value.filterNot { it.id == id }
    }
}

class FakeSettingsRepository(initial: UserSettings = UserSettings()) : SettingsRepository {
    val state = MutableStateFlow(initial)

    override val settings: Flow<UserSettings> = state

    override suspend fun setToggle(toggle: Toggle, on: Boolean) {
        state.value = when (toggle) {
            Toggle.AutoSort -> state.value.copy(autoSort = on)
            Toggle.SuggestCategory -> state.value.copy(suggestCategory = on)
            Toggle.PinUnsorted -> state.value.copy(pinUnsorted = on)
            Toggle.UseOnDeviceAi -> state.value.copy(useOnDeviceAi = on)
            Toggle.OfferClipboardLinks -> state.value.copy(offerClipboardLinks = on)
            Toggle.FetchPreviews -> state.value.copy(fetchPreviews = on)
            Toggle.RemoveTracking -> state.value.copy(removeTracking = on)
            Toggle.WarnDuplicates -> state.value.copy(warnDuplicates = on)
            Toggle.IncludeCategory -> state.value.copy(includeCategory = on)
        }
    }

    override suspend fun setCopyFormat(format: CopyFormat) {
        state.value = state.value.copy(copyFormat = format)
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.value = state.value.copy(themeMode = mode)
    }

    override suspend fun setColorStyle(style: ColorStyle) {
        state.value = state.value.copy(colorStyle = style)
    }

    override suspend fun setLinkLayout(layout: io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout) {
        state.value = state.value.copy(linkLayout = layout)
    }

    override suspend fun setOpenLinksIn(where: io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn) {
        state.value = state.value.copy(openLinksIn = where)
    }
}

class FakeInAppBrowserSupport(override var isSupported: Boolean = true) :
    io.github.tanmayvaity.stash.feature.browser.domain.InAppBrowserSupport
