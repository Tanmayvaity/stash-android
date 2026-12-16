package io.github.tanmayvaity.stash.feature.categories.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.domain.model.SiteRule
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount

data class CategoriesUiState(
    val categories: List<CategoryWithCount> = emptyList(),
    val rules: List<SiteRule> = emptyList(),
    val totalLinks: Int = 0,
    val autoSort: Boolean = true,
) {
    val summary: String
        get() {
            val c = ownCategoryCount
            return "${if (c == 1) "1 category" else "$c categories"} · ${if (totalLinks == 1) "1 link" else "$totalLinks links"}"
        }

    val plainCategories: List<Category> get() = categories.map { it.category }

    /** Categories a site rule can send links to: every one but Unsorted. */
    val ruleCategories: List<Category> get() = plainCategories.filterNot { it.isUnsorted }

    /** The user's own categories, without Unsorted; the next new one takes the next colour. */
    val ownCategoryCount: Int get() = categories.count { !it.category.isUnsorted }
}

fun CategoryWithCount.countLabel(): String = if (linkCount == 1) "1 link" else "$linkCount links"

sealed interface CategoriesEffect {
    data class Message(val text: String) : CategoriesEffect
    /** Open the category's own screen with its links. */
    data class OpenCategory(val id: Long) : CategoriesEffect
}
