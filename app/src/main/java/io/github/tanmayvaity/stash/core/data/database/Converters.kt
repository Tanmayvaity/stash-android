package io.github.tanmayvaity.stash.core.data.database

import androidx.room.TypeConverter

internal class Converters {
    @TypeConverter
    fun tagsToString(tags: List<String>): String = tags.joinToString(SEPARATOR)

    @TypeConverter
    fun stringToTags(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(SEPARATOR)

    private companion object {
        // Unit separator: never typed by users, so tags can contain commas.
        const val SEPARATOR = "\u001F"
    }
}
