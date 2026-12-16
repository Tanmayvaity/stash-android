package io.github.tanmayvaity.stash.core.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Relation

/** A link together with its category (null when Unsorted). */
data class LinkWithCategory(
    @Embedded val link: LinkEntity,
    @Relation(parentColumn = "category_id", entityColumn = "id")
    val category: CategoryEntity?,
)

/** A category with the number of links saved in it. */
data class CategoryWithCount(
    @Embedded val category: CategoryEntity,
    @ColumnInfo(name = "link_count") val linkCount: Int,
)

/** A site rule together with the category it points to. */
data class SiteRuleWithCategory(
    @Embedded val rule: SiteRuleEntity,
    @Relation(parentColumn = "category_id", entityColumn = "id")
    val category: CategoryEntity,
)
