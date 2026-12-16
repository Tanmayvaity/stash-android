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
 * Builds a version 1 database straight from the exported schema (app/schemas), then lets Room
 * open it at the current version: Room runs the auto-migration and checks the result against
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
            assertEquals(2, room.openHelper.readableDatabase.version)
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
