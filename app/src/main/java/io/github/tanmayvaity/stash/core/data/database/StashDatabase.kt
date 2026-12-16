package io.github.tanmayvaity.stash.core.data.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.tanmayvaity.stash.core.data.database.dao.CategoryDao
import io.github.tanmayvaity.stash.core.data.database.dao.LinkDao
import io.github.tanmayvaity.stash.core.data.database.dao.SiteRuleDao
import io.github.tanmayvaity.stash.core.data.database.entity.CategoryEntity
import io.github.tanmayvaity.stash.core.data.database.entity.LinkEntity
import io.github.tanmayvaity.stash.core.data.database.entity.SiteRuleEntity

@Database(
    entities = [LinkEntity::class, CategoryEntity::class, SiteRuleEntity::class],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = PinFirstCategories::class),
        AutoMigration(from = 3, to = 4),
    ],
)
@TypeConverters(Converters::class)
abstract class StashDatabase : RoomDatabase() {
    abstract fun linkDao(): LinkDao
    abstract fun categoryDao(): CategoryDao
    abstract fun siteRuleDao(): SiteRuleDao

    companion object {
        const val NAME = "stash.db"
    }
}

/** Version 3 adds pinning; existing users get their first four categories on the home screen. */
class PinFirstCategories : AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) {
        db.execSQL(PIN_FIRST_CATEGORIES)
    }
}

/** How many categories start out pinned to the home screen. */
internal const val STARTER_PINNED = 4

private const val PIN_FIRST_CATEGORIES =
    "UPDATE categories SET pinned = 1 WHERE id IN (SELECT id FROM categories ORDER BY position, id LIMIT $STARTER_PINNED)"

/** Starter categories and site rules from the mockup, inserted when the database is created. */
internal object SeedData {
    data class Category(val name: String, val colorIndex: Int, val iconKey: String)

    val categories = listOf(
        Category("Dev", 0, "code"),
        Category("AI", 1, "bot"),
        Category("Design", 2, "pen"),
        Category("Videos", 3, "play"),
        Category("Reading", 4, "book"),
        Category("Shopping", 5, "bag"),
    )

    val siteRules = listOf(
        "youtube.com" to "Videos",
        "arxiv.org" to "AI",
        "amazon.in" to "Shopping",
    )

    fun insert(db: SupportSQLiteDatabase, now: Long = System.currentTimeMillis()) {
        categories.forEachIndexed { position, c ->
            db.execSQL(
                "INSERT INTO categories (name, color_index, icon_key, position, created_at, pinned) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(c.name, c.colorIndex, c.iconKey, position, now, if (position < STARTER_PINNED) 1 else 0),
            )
        }
        siteRules.forEach { (domain, category) ->
            db.execSQL(
                "INSERT INTO site_rules (domain, category_id) SELECT ?, id FROM categories WHERE name = ?",
                arrayOf<Any>(domain, category),
            )
        }
    }
}

internal object SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        SeedData.insert(db)
    }
}
