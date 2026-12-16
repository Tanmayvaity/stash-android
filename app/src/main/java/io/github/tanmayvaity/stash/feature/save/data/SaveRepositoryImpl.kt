package io.github.tanmayvaity.stash.feature.save.data

import io.github.tanmayvaity.stash.core.data.database.dao.LinkDao
import io.github.tanmayvaity.stash.core.data.database.entity.LinkEntity
import io.github.tanmayvaity.stash.core.data.database.toModel
import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository
import io.github.tanmayvaity.stash.feature.save.domain.model.NewLink
import java.time.Clock
import javax.inject.Inject

class SaveRepositoryImpl @Inject constructor(
    private val dao: LinkDao,
    private val clock: Clock,
) : SaveRepository {
    override suspend fun findByUrl(url: String): Link? =
        dao.getByUrl(url)?.let { dao.getById(it.id)?.toModel() }

    override suspend fun save(link: NewLink): Long = dao.insert(
        LinkEntity(
            url = link.url,
            title = link.title,
            description = link.description,
            domain = link.domain,
            categoryId = link.categoryId,
            autoSorted = link.autoSorted,
            tags = link.tags,
            createdAt = clock.millis(),
            imageUrl = link.imageUrl,
            imageCheckedAt = if (link.imageChecked) clock.millis() else null,
        ),
    )

    override suspend fun moveToCategory(linkId: Long, categoryId: Long?) {
        val current = dao.getById(linkId)?.link ?: return
        dao.update(current.copy(categoryId = categoryId, autoSorted = false))
    }
}
