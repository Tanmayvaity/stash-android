package io.github.tanmayvaity.stash.core.presentation.designsystem.icon

import androidx.compose.ui.graphics.vector.ImageVector

/** Icons a category can use, keyed by the value stored in the database. */
object CategoryIcons {
    val keys = listOf("code", "bot", "pen", "play", "book", "bag", "folder", "link", "bookmark")

    fun forKey(key: String): ImageVector = when (key) {
        "code" -> StashIcons.Code
        "inbox" -> StashIcons.Inbox
        "bot" -> StashIcons.Bot
        "pen" -> StashIcons.Pen
        "play" -> StashIcons.Play
        "book" -> StashIcons.Book
        "bag" -> StashIcons.Bag
        "link" -> StashIcons.Link
        "bookmark" -> StashIcons.Bookmark
        else -> StashIcons.Folder
    }
}
