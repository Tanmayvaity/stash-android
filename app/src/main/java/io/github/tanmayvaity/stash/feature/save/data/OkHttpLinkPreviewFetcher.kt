package io.github.tanmayvaity.stash.feature.save.data

import io.github.tanmayvaity.stash.core.domain.coroutines.IoDispatcher
import io.github.tanmayvaity.stash.feature.save.domain.LinkPreviewFetcher
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import javax.inject.Inject

class OkHttpLinkPreviewFetcher @Inject constructor(
    private val client: OkHttpClient,
    @param:IoDispatcher private val io: CoroutineDispatcher,
) : LinkPreviewFetcher {

    override suspend fun fetch(url: String): LinkPreview? = withContext(io) {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "text/html,application/xhtml+xml")
            .header("User-Agent", USER_AGENT)
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body
                val type = body.contentType()
                if (!response.isSuccessful || (type != null && type.subtype !in HTML_TYPES)) return@use null
                // Only the head and the start of the page are needed; cap the download.
                val source = body.source()
                source.request(MAX_BYTES)
                val bytes = source.buffer.snapshot().let { snap ->
                    snap.substring(0, minOf(snap.size.toLong(), MAX_BYTES).toInt())
                }
                val charset = type?.charset(Charsets.UTF_8) ?: Charsets.UTF_8
                HtmlPreviewParser.parse(bytes.string(charset), response.request.url.toString())
            }
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private companion object {
        const val MAX_BYTES = 1_000_000L
        val HTML_TYPES = setOf("html", "xhtml+xml")
        const val USER_AGENT = "Mozilla/5.0 (Linux; Android) Stash link preview"
    }
}
