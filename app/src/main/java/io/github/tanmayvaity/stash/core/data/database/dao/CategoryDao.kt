package io.github.tanmayvaity.stash.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import io.github.tanmayvaity.stash.core.data.database.entity.CategoryEntity
import io.github.tanmayvaity.stash.core.data.database.entity.CategoryWithCount
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY position, id")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT categories.*, COUNT(links.id) AS link_count
        FROM categories LEFT JOIN links ON links.category_id = categories.id
        GROUP BY categories.id
        ORDER BY categories.position, categories.id
        """,
    )
    fun observeWithCounts(): Flow<List<CategoryWithCount>>

    @Query("SELECT COUNT(*) FROM links WHERE category_id IS NULL")
    fun observeUnsortedCount(): Flow<Int>

    @Query("SELECT * FROM categories ORDER BY position, id")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun getByName(name: String): CategoryEntity?

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM categories")
    suspend fun nextPosition(): Int

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    /** Pins exactly the categories in [ids] and unpins the rest. */
    @Query("UPDATE categories SET pinned = (id IN (:ids))")
    suspend fun pinOnly(ids: Collection<Long>)

    @Query("UPDATE categories SET pinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)
}
