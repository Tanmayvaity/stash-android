package io.github.tanmayvaity.stash.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import io.github.tanmayvaity.stash.core.data.database.entity.LinkEntity
import io.github.tanmayvaity.stash.core.data.database.entity.LinkWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface LinkDao {
    @Transaction
    @Query("SELECT * FROM links ORDER BY created_at DESC")
    fun observeAll(): Flow<List<LinkWithCategory>>

    @Transaction
    @Query("SELECT * FROM links WHERE id = :id")
    suspend fun getById(id: Long): LinkWithCategory?

    @Query("SELECT * FROM links WHERE url = :url LIMIT 1")
    suspend fun getByUrl(url: String): LinkEntity?

    @Query("SELECT * FROM links ORDER BY created_at DESC")
    suspend fun getAll(): List<LinkEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(link: LinkEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnoringDuplicates(links: List<LinkEntity>): List<Long>

    @Update
    suspend fun update(link: LinkEntity)

    @Transaction
    @Query("SELECT * FROM links WHERE id IN (:ids)")
    suspend fun getByIds(ids: Collection<Long>): List<LinkWithCategory>

    @Query("DELETE FROM links WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: Collection<Long>)

    /** Sets the category only while the link is still Unsorted; returns the rows changed. */
    @Query("UPDATE links SET category_id = :categoryId, auto_sorted = :autoSorted WHERE id = :id AND category_id IS NULL")
    suspend fun setCategoryIfUnsorted(id: Long, categoryId: Long, autoSorted: Boolean): Int

    /** Moves links by hand: they're no longer auto-sorted. Null is Unsorted. */
    @Query("UPDATE links SET category_id = :categoryId, auto_sorted = 0 WHERE id IN (:ids)")
    suspend fun moveAll(ids: Collection<Long>, categoryId: Long?)

    @Query("UPDATE links SET category_id = :categoryId, auto_sorted = :autoSorted WHERE id = :id")
    suspend fun setCategory(id: Long, categoryId: Long?, autoSorted: Boolean)

    @Query("DELETE FROM links WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM links")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM links")
    fun observeCount(): Flow<Int>

    /** Links never checked for a page picture, newest first. */
    @Query("SELECT * FROM links WHERE image_url IS NULL AND image_checked_at IS NULL ORDER BY created_at DESC LIMIT :limit")
    suspend fun getUncheckedForPicture(limit: Int): List<LinkEntity>

    @Query("UPDATE links SET image_url = :imageUrl, image_checked_at = :checkedAt WHERE id = :id")
    suspend fun setPicture(id: Long, imageUrl: String?, checkedAt: Long)
}
