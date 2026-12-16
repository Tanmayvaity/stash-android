package io.github.tanmayvaity.stash.core.data.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Builds an older database straight from the exported schema (app/schemas), then lets Room
 * open it at the current version: Room runs the auto-migrations and checks the result against
 * the current schema, failing the test on any mismatch.
 */
@RunWith(AndroidJUnit4::class)
class StashDatabaseMigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun version1CategoriesKeepTheirPaletteColourAndGetNoPickedColour() = runTest {
        val file = context.getDatabasePath(DB).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            createFromSchema(db, version = 1)
            db.execSQL(
                "INSERT INTO categories (name, color_index, icon_key, position, created_at) VALUES ('Dev', 0, 'code', 0, 0)",
            )
        }

        val room = Room.databaseBuilder(context, StashDatabase::class.java, DB)
            .openHelperFactory(FrameworkSQLiteOpenHelperFactory())
            .allowMainThreadQueries()
            .build()
        try {
            val dev = room.categoryDao().getAll().single()
            assertEquals("Dev", dev.name)
            assertEquals(0, dev.colorIndex)
            assertNull(dev.colorArgb)
            assertEquals(4, room.openHelper.readableDatabase.version)
        } finally {
            room.close()
        }
    }

    @Test
    fun version2PinsTheFirstFourCategoriesToHome() = runTest {
        val file = context.getDatabasePath(DB).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            createFromSchema(db, version = 2)
            listOf("Dev", "AI", "Design", "Videos", "Reading").forEachIndexed { i, name ->
                // Positions out of id order, to check pinning follows the user's order.
                db.execSQL(
                    "INSERT INTO categories (name, color_index, icon_key, position, created_at) VALUES (?, 0, 'folder', ?, 0)",
                    arrayOf<Any>(name, 4 - i),
                )
            }
        }

        val room = Room.databaseBuilder(context, StashDatabase::class.java, DB)
            .openHelperFactory(FrameworkSQLiteOpenHelperFactory())
            .allowMainThreadQueries()
            .build()
        try {
            val pinned = room.categoryDao().getAll().filter { it.pinned }.map { it.name }
            assertEquals(listOf("Reading", "Videos", "Design", "AI"), pinned)
        } finally {
            room.close()
        }
    }

    @Test
    fun version3LinksHaveNoPictureAndAreLeftToCheck() = runTest {
        val file = context.getDatabasePath(DB).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            createFromSchema(db, version = 3)
            db.execSQL(
                "INSERT INTO links (url, title, description, domain, category_id, auto_sorted, tags, created_at) " +
                    "VALUES ('https://a.dev/', 'A', NULL, 'a.dev', NULL, 0, '[]', 0)",
            )
        }

        val room = Room.databaseBuilder(context, StashDatabase::class.java, DB)
            .openHelperFactory(FrameworkSQLiteOpenHelperFactory())
            .allowMainThreadQueries()
            .build()
        try {
            val link = room.linkDao().getAll().single()
            assertEquals("https://a.dev/", link.url)
            assertNull(link.imageUrl)
            assertNull(link.imageCheckedAt)
        } finally {
            room.close()
        }
    }

    private fun createFromSchema(db: SQLiteDatabase, version: Int) {
        val schema = File("schemas/${StashDatabase::class.java.name}/$version.json")
        val database = JSONObject(schema.readText()).getJSONObject("database")
        val entities = database.getJSONArray("entities")
        for (i in 0 until entities.length()) {
            val entity = entities.getJSONObject(i)
            val table = entity.getString("tableName")
            db.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
            val indices = entity.optJSONArray("indices") ?: continue
            for (j in 0 until indices.length()) {
                db.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
            }
        }
        val setup = database.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) db.execSQL(setup.getString(i))
        db.version = version
    }

    private companion object {
        const val DB = "migration-test.db"
    }
}
