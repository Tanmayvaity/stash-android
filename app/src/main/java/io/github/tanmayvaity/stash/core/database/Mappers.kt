package io.github.tanmayvaity.stash.core.database

import io.github.tanmayvaity.stash.core.database.entity.CategoryEntity
import io.github.tanmayvaity.stash.core.database.entity.LinkWithCategory
import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.core.model.Link
import java.time.Instant

fun CategoryEntity.toModel() = Category(id = id, name = name, colorIndex = colorIndex, iconKey = iconKey, colorArgb = colorArgb)

fun LinkWithCategory.toModel() = Link(
    id = link.id,
    url = link.url,
    title = link.title,
    description = link.description,
    domain = link.domain,
    category = category?.toModel(),
    autoSorted = link.autoSorted,
    tags = link.tags,
    savedAt = Instant.ofEpochMilli(link.createdAt),
)
