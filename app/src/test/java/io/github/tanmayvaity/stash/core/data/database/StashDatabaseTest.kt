package io.github.tanmayvaity.stash.core.data.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.data.database.entity.CategoryEntity
import io.github.tanmayvaity.stash.core.data.database.entity.LinkEntity
import io.github.tanmayvaity.stash.core.data.database.entity.SiteRuleEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StashDatabaseTest {
    private lateinit var db: StashDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), StashDatabase::class.java)
            .addCallback(SeedCallback)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() = db.close()

    private fun link(url: String, categoryId: Long?, createdAt: Long = 0, tags: List<String> = emptyList()) =
        LinkEntity(
            url = url,
            title = url,
            description = null,
            domain = "example.com",
            categoryId = categoryId,
            autoSorted = false,
            tags = tags,
            createdAt = createdAt,
        )

    @Test
    fun seedsMockupCategoriesAndRules() = runTest {
        val names = db.categoryDao().getAll().map { it.name }
        assertEquals(listOf("Dev", "AI", "Design", "Videos", "Reading", "Shopping"), names)

        val rules = db.siteRuleDao().observeAll().first().associate { it.rule.domain to it.category.name }
        assertEquals(mapOf("amazon.in" to "Shopping", "arxiv.org" to "AI", "youtube.com" to "Videos"), rules)
    }

    @Test
    fun linksAreNewestFirstWithTheirCategory() = runTest {
        val dev = db.categoryDao().getByName("dev")!!
        db.linkDao().insert(link("https://a.dev", dev.id, createdAt = 1))
        db.linkDao().insert(link("https://b.dev", null, createdAt = 2, tags = listOf("rust", "a,b")))

        val all = db.linkDao().observeAll().first()
        assertEquals(listOf("https://b.dev", "https://a.dev"), all.map { it.link.url })
        assertNull(all[0].category)
        assertEquals(listOf("rust", "a,b"), all[0].link.tags)
        assertEquals("Dev", all[1].category?.name)
    }

    @Test
    fun countsLinksPerCategory() = runTest {
        val ai = db.categoryDao().getByName("AI")!!
        db.linkDao().insert(link("https://1", ai.id))
        db.linkDao().insert(link("https://2", ai.id))

        val counts = db.categoryDao().observeWithCounts().first().associate { it.category.name to it.linkCount }
        assertEquals(2, counts["AI"])
        assertEquals(0, counts["Dev"])
    }

    @Test
    fun deletingACategoryUnsortsItsLinksAndDropsItsRules() = runTest {
        val id = db.categoryDao().insert(
            CategoryEntity(name = "Temp", colorIndex = 0, iconKey = "folder", position = 99, createdAt = 0),
        )
        val linkId = db.linkDao().insert(link("https://temp", id))
        db.siteRuleDao().upsert(SiteRuleEntity(domain = "temp.dev", categoryId = id))

        db.categoryDao().deleteById(id)

        assertNull(db.linkDao().getById(linkId)!!.link.categoryId)
        assertEquals(3, db.siteRuleDao().getAll().size)
    }

    @Test
    fun duplicateUrlsAreIgnoredOnBulkInsert() = runTest {
        db.linkDao().insert(link("https://same", null))
        val ids = db.linkDao().insertAllIgnoringDuplicates(listOf(link("https://same", null), link("https://new", null)))
        assertEquals(-1L, ids[0])
        assertEquals(2, db.linkDao().getAll().size)
    }
}
