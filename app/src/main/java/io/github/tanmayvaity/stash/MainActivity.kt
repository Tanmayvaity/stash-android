package io.github.tanmayvaity.stash

import io.github.tanmayvaity.stash.feature.links.data.PagePictureBackfill
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.ObserveAppearanceUseCase
import io.github.tanmayvaity.stash.feature.settings.presentation.setThemedContent
import io.github.tanmayvaity.stash.navigation.StashApp
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var observeAppearance: ObserveAppearanceUseCase
    @Inject lateinit var pagePictureBackfill: PagePictureBackfill

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pagePictureBackfill.start()
        // Only a fresh start reads the intent; after recreation the back stack is restored.
        if (savedInstanceState == null) pendingSaveUrl = intent.saveUrl()
        setThemedContent(observeAppearance()) {
            StashApp(
                pendingSaveUrl = pendingSaveUrl,
                onPendingSaveUrlHandled = { pendingSaveUrl = null },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.saveUrl()?.let { pendingSaveUrl = it }
    }

    /** A link to open on the Save screen, waiting for StashApp to push it. */
    private var pendingSaveUrl by mutableStateOf<String?>(null)

    private fun Intent.saveUrl(): String? = getStringExtra(EXTRA_SAVE_URL)?.takeIf { it.isNotBlank() }

    companion object {
        /** URL to open on the Save a link screen, prefilled. */
        const val EXTRA_SAVE_URL = "io.github.tanmayvaity.stash.extra.SAVE_URL"

        /**
         * Brings Stash to the front, reusing the running screen when there is one, and opens the
         * Save screen with [saveUrl] when it is given.
         */
        fun intent(context: Context, saveUrl: String? = null): Intent =
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .apply { if (saveUrl != null) putExtra(EXTRA_SAVE_URL, saveUrl) }
    }
}
