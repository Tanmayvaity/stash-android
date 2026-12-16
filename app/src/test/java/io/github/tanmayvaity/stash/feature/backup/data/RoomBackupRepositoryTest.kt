package io.github.tanmayvaity.stash.feature.backup.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.data.database.SeedCallback
import io.github.tanmayvaity.stash.core.data.database.StashDatabase
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@RunWith(AndroidJUnit4::class)
class RoomBackupRepositoryTest {
    private lateinit var db: StashDatabase
    private lateinit var repo: RoomBackupRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), StashDatabase::class.java)
            .addCallback(SeedCallback)
            .allowMainThreadQueries()
            .build()
        repo = RoomBackupRepository(db, Clock.fixed(Instant.parse("2026-12-16T04:30:00Z"), ZoneOffset.UTC))
    }

    @After
    fun tearDown() = db.close()

    private val links = listOf(
        PortableLink("https://www.youtube.com/watch?v=1", "Talk", category = "videos", tags = listOf("talk")),
        PortableLink("https://cooking.example/pie", "Pie", category = "Recipes"),
        PortableLink("https://plain.example/", "Plain"),
    )

    @Test
    fun importCreatesMissingCategoriesAndSkipsDuplicates() = runTest {
        assertEquals(Triple(3, 0, 1), repo.importLinks(links, createCategories = true))
        assertEquals(Triple(0, 3, 0), repo.importLinks(links, createCategories = true))

        val saved = repo.exportLinks().associateBy { it.url }
        assertEquals("Videos", saved.getValue("https://www.youtube.com/watch?v=1").category)
        assertEquals("Recipes", saved.getValue("https://cooking.example/pie").category)
        assertNull(saved.getValue("https://plain.example/").category)
        assertEquals(listOf("talk"), saved.getValue("https://www.youtube.com/watch?v=1").tags)
        assertEquals("youtube.com", db.linkDao().observeAll().first().first { it.link.title == "Talk" }.link.domain)
    }

    @Test
    fun browserFoldersOnlyMapToExistingCategories() = runTest {
        assertEquals(Triple(3, 0, 0), repo.importLinks(links, createCategories = false))
        val saved = repo.exportLinks().associateBy { it.url }
        assertEquals("Videos", saved.getValue("https://www.youtube.com/watch?v=1").category)
        assertNull(saved.getValue("https://cooking.example/pie").category)
    }
}
