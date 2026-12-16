package io.github.tanmayvaity.stash.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import io.github.tanmayvaity.stash.core.data.database.entity.SiteRuleEntity
import io.github.tanmayvaity.stash.core.data.database.entity.SiteRuleWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface SiteRuleDao {
    @Transaction
    @Query("SELECT * FROM site_rules ORDER BY domain")
    fun observeAll(): Flow<List<SiteRuleWithCategory>>

    @Query("SELECT * FROM site_rules")
    suspend fun getAll(): List<SiteRuleEntity>

    /** Inserts or replaces the rule for the same domain. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: SiteRuleEntity): Long

    @Query("DELETE FROM site_rules WHERE id = :id")
    suspend fun deleteById(id: Long)
}
