package io.github.tanmayvaity.stash.core.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "links",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["url"], unique = true),
        Index(value = ["category_id"]),
        Index(value = ["created_at"]),
    ],
)
data class LinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val title: String,
    val description: String?,
    val domain: String,
    /** Null means the link is Unsorted. */
    @ColumnInfo(name = "category_id") val categoryId: Long?,
    /** True when the category was picked by auto-sort rather than by the user. */
    @ColumnInfo(name = "auto_sorted") val autoSorted: Boolean,
    val tags: List<String>,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    /** The page's preview picture, when it has one. */
    @ColumnInfo(name = "image_url") val imageUrl: String? = null,
    /** When the page was last checked for a picture; null means never, so it can be filled in. */
    @ColumnInfo(name = "image_checked_at") val imageCheckedAt: Long? = null,
)
