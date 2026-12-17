package io.github.tanmayvaity.stash.feature.browser.presentation

import android.graphics.Bitmap
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.LocalSnackbarHostState
import io.github.tanmayvaity.stash.core.presentation.platform.ExternalActions
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.copyText
import kotlinx.coroutines.launch

/** What the browser's top bar and menu can do. */
data class BrowserActions(
    val onClose: () -> Unit = {},
    val onOpenInBrowser: () -> Unit = {},
    val onCopyLink: () -> Unit = {},
    val onShare: () -> Unit = {},
)

/**
 * Stash's in-app browser. The page is drawn by the classic android.webkit [WebView] inside an
 * [AndroidView], until androidx.web's Compose WebSurface works on released WebViews. The page's
 * history is saved with the screen's state, so it survives rotation and process death. Back goes
 * back through the page's history first, then closes the screen.
 */
@Composable
fun BrowserRoute(url: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val snackbars = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()

    var state by remember(url) { mutableStateOf(BrowserUiState(url)) }
    val holder = rememberSaveable(url, saver = WebViewHolder.Saver) { WebViewHolder() }

    BackHandler(enabled = state.canGoBack) { holder.webView?.goBack() }

    BrowserScreen(
        state = state,
        actions = BrowserActions(
            onClose = onClose,
            onOpenInBrowser = {
                if (!ExternalActions.openUrl(context, state.url)) {
                    scope.launch { snackbars.showSnackbar("No app can open this link") }
                }
            },
            onCopyLink = {
                scope.launch {
                    clipboard.copyText(state.url)
                    snackbars.showSnackbar("Link copied")
                }
            },
            onShare = { ExternalActions.shareText(context, state.url, state.title) },
        ),
        modifier = modifier,
    ) { pageModifier ->
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    @Suppress("SetJavaScriptEnabled")
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView, pageUrl: String, favicon: Bitmap?) {
                            state = state.copy(url = pageUrl, progress = state.progress.coerceAtMost(10), canGoBack = view.canGoBack())
                        }

                        override fun doUpdateVisitedHistory(view: WebView, pageUrl: String, isReload: Boolean) {
                            state = state.copy(url = pageUrl, canGoBack = view.canGoBack())
                        }

                        override fun onPageFinished(view: WebView, pageUrl: String) {
                            state = state.copy(url = pageUrl, title = view.title, progress = 100, canGoBack = view.canGoBack())
                        }

                        // Web pages stay here; other schemes (mailto:, intent:, app links' custom
                        // schemes) go to the app that handles them.
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val scheme = request.url.scheme?.lowercase()
                            if (scheme == "http" || scheme == "https") return false
                            ExternalActions.openUrl(view.context, request.url.toString())
                            return true
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView, newProgress: Int) {
                            state = state.copy(progress = newProgress)
                        }

                        override fun onReceivedTitle(view: WebView, title: String?) {
                            state = state.copy(title = title)
                        }
                    }
                    val restored = holder.savedState?.let { restoreState(it) } != null
                    holder.savedState = null
                    if (!restored) loadUrl(url)
                    holder.webView = this
                }
            },
            onRelease = { webView ->
                if (holder.webView === webView) holder.webView = null
                webView.stopLoading()
                webView.destroy()
            },
            modifier = pageModifier,
        )
    }
}

/**
 * Keeps the screen's [WebView] and, across rotation or process death, its back/forward history.
 * The history is read from the WebView only when the screen's state is saved.
 */
private class WebViewHolder(var savedState: Bundle? = null) {
    var webView: WebView? = null

    companion object {
        val Saver: Saver<WebViewHolder, Bundle> = Saver(
            save = { holder ->
                holder.webView?.let { view -> Bundle().also { view.saveState(it) } } ?: holder.savedState
            },
            restore = { WebViewHolder(savedState = it) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    state: BrowserUiState,
    actions: BrowserActions,
    modifier: Modifier = Modifier,
    page: @Composable (Modifier) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Scaffold(
        modifier = modifier,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = actions.onClose) { Icon(StashIcons.Close, contentDescription = "Close") }
                    },
                    title = {
                        Column {
                            Text(
                                state.heading,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (state.heading != state.domain) {
                                Text(
                                    state.domain,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    },
                    actions = { BrowserMenu(actions) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surfaceContainer),
                )
                Box(Modifier.fillMaxWidth().height(3.dp)) {
                    if (state.loading) {
                        LinearProgressIndicator(
                            progress = { state.progress / 100f },
                            modifier = Modifier.fillMaxWidth().height(3.dp).testTag("browser_progress"),
                            color = colors.primary,
                            trackColor = colors.surfaceContainer,
                            gapSize = 0.dp,
                            drawStopIndicator = {},
                        )
                    }
                }
            }
        },
    ) { padding ->
        page(Modifier.fillMaxSize().padding(padding))
    }
}

@Composable
private fun BrowserMenu(actions: BrowserActions) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { Icon(StashIcons.More, contentDescription = "More options") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text("Open in browser") },
                leadingIcon = { Icon(StashIcons.OpenExternal, contentDescription = null) },
                onClick = { open = false; actions.onOpenInBrowser() },
            )
            DropdownMenuItem(
                text = { Text("Copy link") },
                leadingIcon = { Icon(StashIcons.Copy, contentDescription = null) },
                onClick = { open = false; actions.onCopyLink() },
            )
            DropdownMenuItem(
                text = { Text("Share") },
                leadingIcon = { Icon(StashIcons.Share, contentDescription = null) },
                onClick = { open = false; actions.onShare() },
            )
        }
    }
}
