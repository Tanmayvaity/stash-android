package io.github.tanmayvaity.stash.core.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Index into the design system's category palette. */
    @ColumnInfo(name = "color_index") val colorIndex: Int,
    /** A colour the user picked on the colour wheel (ARGB), used instead of the palette colour. */
    @ColumnInfo(name = "color_argb") val colorArgb: Int? = null,
    /** Key of the icon shown on the category card, e.g. "code". */
    @ColumnInfo(name = "icon_key") val iconKey: String,
    /** Sort order on the Categories screen and in filter chips. */
    val position: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    /** Shown as a filter chip on the home screen. */
    @ColumnInfo(defaultValue = "0") val pinned: Boolean = false,
)
