package io.github.tanmayvaity.stash.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackStackActionsTest {
    private val stack = mutableListOf<NavKey>(LinksRoute)

    @Test
    fun `tabs sit directly on top of links`() {
        stack.selectTopLevel(TopLevelDestination.Categories)
        assertEquals(listOf(LinksRoute, CategoriesRoute()), stack)

        stack.selectTopLevel(TopLevelDestination.Settings)
        assertEquals(listOf(LinksRoute, SettingsRoute), stack)

        stack.selectTopLevel(TopLevelDestination.Links)
        assertEquals(listOf<NavKey>(LinksRoute), stack)
    }

    @Test
    fun `selecting a tab clears pushed screens`() {
        stack.push(SaveRoute("https://a.dev"))
        stack.selectTopLevel(TopLevelDestination.Settings)
        assertEquals(listOf(LinksRoute, SettingsRoute), stack)
    }

    @Test
    fun `push ignores the screen already on top`() {
        stack.push(SaveRoute())
        stack.push(SaveRoute())
        assertEquals(2, stack.size)
    }

    @Test
    fun `pop never removes the start destination`() {
        stack.push(SaveRoute())
        assertTrue(stack.pop())
        assertFalse(stack.pop())
        assertEquals(listOf<NavKey>(LinksRoute), stack)
    }

    @Test
    fun `bottom bar is hidden on pushed screens`() {
        assertEquals(TopLevelDestination.Links, stack.currentTopLevel())
        stack.push(SaveRoute())
        assertNull(stack.currentTopLevel())
    }

    @Test
    fun `settings opens categories scrolled to site rules, and the tab stays highlighted`() {
        stack.push(SettingsRoute)
        stack.openSiteRules()
        assertEquals(listOf(LinksRoute, CategoriesRoute(scrollToSiteRules = true)), stack)
        assertEquals(TopLevelDestination.Categories, stack.currentTopLevel())

        stack.selectTopLevel(TopLevelDestination.Categories)
        assertEquals(listOf(LinksRoute, CategoriesRoute(scrollToSiteRules = false)), stack)
    }
}
