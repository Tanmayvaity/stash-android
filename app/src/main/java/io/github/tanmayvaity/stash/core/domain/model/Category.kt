package io.github.tanmayvaity.stash.core.domain.model

/**
 * A category links can be sorted into. [colorIndex] points into the design system palette and
 * picks the badge shape; [colorArgb], when set, is a colour picked on the colour wheel and
 * replaces the palette colour. [pinned] categories appear as filters on the home screen.
 */
data class Category(
    val id: Long,
    val name: String,
    val colorIndex: Int,
    val iconKey: String,
    val colorArgb: Int? = null,
    /** Shown as a filter on the home screen; every category is on the Categories tab either way. */
    val pinned: Boolean = false,
) {
    /** Unsorted: where links without a category live. It can't be renamed, recoloured or deleted. */
    val isUnsorted: Boolean get() = id == UNSORTED_ID

    companion object {
        /**
         * Unsorted's id in lists and filters. It has no row: a link in Unsorted is stored with no
         * category, so a link can never point at a category that's gone.
         */
        const val UNSORTED_ID = -1L
        const val UNSORTED_NAME = "Unsorted"

        fun unsorted(pinned: Boolean = false) =
            Category(UNSORTED_ID, UNSORTED_NAME, colorIndex = -1, iconKey = "inbox", pinned = pinned)

        /** Whether [name] is Unsorted's, which no other category may take. */
        fun isUnsortedName(name: String) = name.trim().equals(UNSORTED_NAME, ignoreCase = true)
    }
}

/** The stored category id for a category id from a list: Unsorted is stored as none. */
fun Long.toStoredCategoryId(): Long? = takeUnless { it == Category.UNSORTED_ID }

/** The category id a list uses for a stored one: none is Unsorted. */
fun Long?.orUnsortedId(): Long = this ?: Category.UNSORTED_ID
