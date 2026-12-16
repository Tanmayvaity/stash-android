package io.github.tanmayvaity.stash.feature.backup.data

import android.content.Context
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.tanmayvaity.stash.core.domain.coroutines.IoDispatcher
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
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

    override suspend fun read(uri: String): String = withContext(io) {
        val stream = context.contentResolver.openInputStream(uri.toUri()) ?: throw IOException("Can't read $uri")
        stream.bufferedReader().use { it.readText() }
    }
}
