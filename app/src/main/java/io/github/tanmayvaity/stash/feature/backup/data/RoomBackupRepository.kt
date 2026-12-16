package io.github.tanmayvaity.stash.feature.backup.data

import androidx.room.withTransaction
import io.github.tanmayvaity.stash.core.data.database.StashDatabase
import io.github.tanmayvaity.stash.core.data.database.entity.CategoryEntity
import io.github.tanmayvaity.stash.core.data.database.entity.LinkEntity
import io.github.tanmayvaity.stash.feature.backup.domain.BackupRepository
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import kotlinx.coroutines.flow.first
import java.net.URI
import java.time.Clock
import java.time.Instant
import javax.inject.Inject

class RoomBackupRepository @Inject constructor(
    private val db: StashDatabase,
    private val clock: Clock,
) : BackupRepository {

    override suspend fun exportLinks(): List<PortableLink> = db.linkDao().observeAll().first().map { row ->
        PortableLink(
            url = row.link.url,
            title = row.link.title,
            description = row.link.description,
            category = row.category?.name,
            tags = row.link.tags,
            savedAt = Instant.ofEpochMilli(row.link.createdAt),
            autoSorted = row.link.autoSorted,
        )
    }

    override suspend fun importLinks(links: List<PortableLink>, createCategories: Boolean): Triple<Int, Int, Int> =
        db.withTransaction {
            val categoryDao = db.categoryDao()
            val byName = categoryDao.getAll().associateBy { it.name.lowercase() }.toMutableMap()
            var created = 0
            val now = clock.millis()

            fun categoryIdFor(name: String?): Long? = name?.trim()?.takeIf { it.isNotEmpty() }?.let { byName[it.lowercase()]?.id }

            if (createCategories) {
                links.mapNotNull { it.category?.trim()?.takeIf(String::isNotEmpty) }
                    .distinctBy { it.lowercase() }
                    .filter { it.lowercase() !in byName }
                    .forEach { name ->
                        val entity = CategoryEntity(
                            name = name.take(24),
                            colorIndex = byName.size,
                            iconKey = "folder",
                            position = categoryDao.nextPosition(),
                            createdAt = now,
                        )
                        byName[name.lowercase()] = entity.copy(id = categoryDao.insert(entity))
                        created++
                    }
            }

            val entities = links.map { l ->
                LinkEntity(
                    url = l.url,
                    title = l.title.ifBlank { l.url },
                    description = l.description,
                    domain = runCatching { URI(l.url).host?.lowercase()?.removePrefix("www.") }.getOrNull() ?: l.url,
                    categoryId = categoryIdFor(l.category),
                    autoSorted = l.autoSorted,
                    tags = l.tags,
                    createdAt = l.savedAt?.toEpochMilli() ?: now,
                )
            }
            val ids = db.linkDao().insertAllIgnoringDuplicates(entities)
            val imported = ids.count { it != -1L }
            Triple(imported, ids.size - imported, created)
        }
}
