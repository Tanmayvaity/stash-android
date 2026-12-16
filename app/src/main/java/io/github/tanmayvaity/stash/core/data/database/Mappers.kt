package io.github.tanmayvaity.stash.core.data.database

import io.github.tanmayvaity.stash.core.data.database.entity.CategoryEntity
import io.github.tanmayvaity.stash.core.data.database.entity.LinkWithCategory
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.domain.model.Link
import java.time.Instant

fun CategoryEntity.toModel() = Category(id = id, name = name, colorIndex = colorIndex, iconKey = iconKey, colorArgb = colorArgb, pinned = pinned)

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
    imageUrl = link.imageUrl,
)
