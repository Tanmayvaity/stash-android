package io.github.tanmayvaity.stash.feature.links.data

import io.github.tanmayvaity.stash.core.database.dao.LinkDao
import io.github.tanmayvaity.stash.core.database.toModel
import io.github.tanmayvaity.stash.core.model.Link
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LinkRepositoryImpl @Inject constructor(private val dao: LinkDao) : LinkRepository {
    override fun observeLinks(): Flow<List<Link>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override fun observeLinkCount(): Flow<Int> = dao.observeCount()

    override suspend fun getLink(id: Long): Link? = dao.getById(id)?.toModel()

    override suspend fun deleteLink(id: Long) = dao.deleteById(id)

    override suspend fun deleteAllLinks() = dao.deleteAll()
}
