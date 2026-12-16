package io.github.tanmayvaity.stash.feature.links.data

import java.time.Clock
import android.database.sqlite.SQLiteConstraintException
import io.github.tanmayvaity.stash.core.data.database.dao.LinkDao
import io.github.tanmayvaity.stash.core.data.database.entity.LinkEntity
import io.github.tanmayvaity.stash.core.data.database.toModel
import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LinkRepositoryImpl @Inject constructor(
    private val dao: LinkDao,
    private val clock: Clock,
) : LinkRepository {
    override fun observeLinks(): Flow<List<Link>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override fun observeLinkCount(): Flow<Int> = dao.observeCount()

    override suspend fun getLink(id: Long): Link? = dao.getById(id)?.toModel()

    override suspend fun deleteLink(id: Long) = dao.deleteById(id)

    override suspend fun moveLinks(ids: Set<Long>, categoryId: Long?): List<Link> {
        if (ids.isEmpty()) return emptyList()
        val before = dao.getByIds(ids).map { it.toModel() }
        dao.moveAll(ids, categoryId)
        return before
    }

    override suspend fun restoreCategories(links: List<Link>) {
        links.forEach { dao.setCategory(it.id, it.category?.id, it.autoSorted) }
    }

    override suspend fun deleteLinks(ids: Set<Long>): List<Link> {
        if (ids.isEmpty()) return emptyList()
        val links = dao.getByIds(ids).map { it.toModel() }
        dao.deleteByIds(ids)
        return links
    }

    override suspend fun restoreLinks(links: List<Link>) {
        val entities = links.map { it.toEntity() }
        try {
            dao.insertAllIgnoringDuplicates(entities)
        } catch (_: SQLiteConstraintException) {
            // A category was deleted in the meantime: bring the links back as Unsorted.
            dao.insertAllIgnoringDuplicates(entities.map { it.copy(categoryId = null, autoSorted = false) })
        }
    }

    override suspend fun deleteAllLinks() = dao.deleteAll()

    override suspend fun linksNeedingPicture(limit: Int): List<Link> {
        val ids = dao.getUncheckedForPicture(limit).map { it.id }
        return dao.getByIds(ids).map { it.toModel() }.sortedByDescending { it.savedAt }
    }

    override suspend fun setPicture(id: Long, imageUrl: String?) = dao.setPicture(id, imageUrl, clock.millis())

    private fun Link.toEntity() = LinkEntity(
        id = id,
        url = url,
        title = title,
        description = description,
        domain = domain,
        categoryId = category?.id,
        autoSorted = autoSorted,
        tags = tags,
        createdAt = savedAt.toEpochMilli(),
        imageUrl = imageUrl,
    )
}
