package io.github.tanmayvaity.stash.app

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityIntentTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun carriesTheLinkAndReusesTheRunningScreen() {
        val intent = MainActivity.intent(context, saveUrl = "https://example.com/a")
        assertEquals(MainActivity::class.java.name, intent.component?.className)
        assertEquals("https://example.com/a", intent.getStringExtra(MainActivity.EXTRA_SAVE_URL))
        val flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        assertEquals(flags, intent.flags and flags)
    }

    @Test
    fun noLinkMeansNoExtra() {
        val intent = MainActivity.intent(context)
        assertFalse(intent.hasExtra(MainActivity.EXTRA_SAVE_URL))
        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_SINGLE_TOP != 0)
    }
}
