package io.github.tanmayvaity.stash.feature.backup.data

import android.content.Context
import android.provider.OpenableColumns
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.tanmayvaity.stash.core.domain.coroutines.IoDispatcher
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentStore
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentTooLargeException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.inject.Inject

class ContentResolverDocumentStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val io: CoroutineDispatcher,
) : DocumentStore {
    override suspend fun write(uri: String, text: String) = withContext(io) {
        val stream = context.contentResolver.openOutputStream(uri.toUri(), "wt") ?: throw IOException("Can't write $uri")
        stream.bufferedWriter().use { it.write(text) }
    }

    override suspend fun read(uri: String, maxBytes: Long): String = withContext(io) {
        val resolver = context.contentResolver
        val reported = runCatching {
            resolver.query(uri.toUri(), arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst() && !c.isNull(0)) c.getLong(0) else null
            }
        }.getOrNull()
        if (reported != null && reported > maxBytes) throw DocumentTooLargeException(maxBytes)
        val stream = resolver.openInputStream(uri.toUri()) ?: throw IOException("Can't read $uri")
        // Providers don't always report a size, so stop reading once past the limit too.
        val out = ByteArrayOutputStream()
        stream.use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
                if (out.size() > maxBytes) throw DocumentTooLargeException(maxBytes)
            }
        }
        out.toString(Charsets.UTF_8.name())
    }
}
