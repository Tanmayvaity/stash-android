package io.github.tanmayvaity.stash.core.presentation.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Line icons used across the app, drawn on a 24x24 grid with a 2dp round stroke to match
 * the mockup. Tint them with `Icon(tint = ...)`.
 */
object StashIcons {
    val Search by lazy { icon("Search", circle(11f, 11f, 8f), "m21 21-4.3-4.3") }
    val User by lazy { icon("User", "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2", circle(12f, 7f, 4f)) }
    val AutoSort by lazy {
        icon(
            "AutoSort",
            "M15 4V2", "M15 16v-2", "M8 9h2", "M20 9h2", "M17.8 11.8 19 13", "M17.8 6.2 19 5",
            "m3 21 9-9", "M12.2 6.2 11 5",
        )
    }
    val Copy by lazy {
        icon("Copy", rect(8f, 8f, 14f, 14f, 2f), "M4 16c-1.1 0-2-.9-2-2V4c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2")
    }
    val Share by lazy { icon("Share", "M4 12v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8", "m16 6-4-4-4 4", "M12 2v13") }
    val Plus by lazy { icon("Plus", "M5 12h14", "M12 5v14") }
    val Link by lazy {
        icon(
            "Link",
            "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71",
            "M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71",
        )
    }
    val Categories by lazy {
        icon(
            "Categories",
            rect(3f, 3f, 7f, 7f, 1f), rect(14f, 3f, 7f, 7f, 1f),
            rect(14f, 14f, 7f, 7f, 1f), rect(3f, 14f, 7f, 7f, 1f),
        )
    }
    val Settings by lazy {
        icon("Settings", "M20 7h-9", "M14 17H5", circle(17f, 17f, 3f), circle(7f, 7f, 3f))
    }
    val Check by lazy { icon("Check", "M20 6 9 17l-5-5") }
    val Sun by lazy {
        icon(
            "Sun",
            circle(12f, 12f, 4f),
            "M12 2v2", "M12 20v2", "m4.93 4.93 1.41 1.41", "m17.66 17.66 1.41 1.41",
            "M2 12h2", "M20 12h2", "m6.34 17.66-1.41 1.41", "m19.07 4.93-1.41 1.41",
        )
    }
    val Moon by lazy { icon("Moon", "M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z") }
    val Smartphone by lazy { icon("Smartphone", rect(5f, 2f, 14f, 20f, 2f), "M12 18h.01") }
    val ArrowBack by lazy { icon("ArrowBack", "M19 12H5", "m12 19-7-7 7-7") }
    val ArrowForward by lazy { icon("ArrowForward", "M5 12h14", "m12 5 7 7-7 7") }
    val ChevronRight by lazy { icon("ChevronRight", "m9 18 6-6-6-6") }
    val Clipboard by lazy {
        icon(
            "Clipboard",
            rect(8f, 2f, 8f, 4f, 1f),
            "M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2",
        )
    }
    val Braces by lazy {
        icon(
            "Braces",
            "M8 3H7a2 2 0 0 0-2 2v5a2 2 0 0 1-2 2 2 2 0 0 1 2 2v5c0 1.1.9 2 2 2h1",
            "M16 21h1a2 2 0 0 0 2-2v-5c0-1.1.9-2 2-2a2 2 0 0 1-2-2V5a2 2 0 0 0-2-2h-1",
        )
    }
    val Table by lazy { icon("Table", rect(3f, 3f, 18f, 18f, 2f), "M3 9h18", "M3 15h18", "M12 3v18") }
    val Globe by lazy {
        icon("Globe", circle(12f, 12f, 10f), "M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20", "M2 12h20")
    }
    val Download by lazy {
        icon("Download", "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4", "m7 10 5 5 5-5", "M12 15V3")
    }
    val Trash by lazy {
        icon(
            "Trash",
            "M3 6h18",
            "M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6",
            "M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2",
        )
    }
    val ViewCards by lazy { icon("ViewCards", rect(3f, 3f, 18f, 8f, 2f), rect(3f, 13f, 18f, 8f, 2f)) }
    val ViewImages by lazy {
        icon("ViewImages", rect(3f, 3f, 18f, 18f, 2f), circle(9f, 9f, 2f), "m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21")
    }
    val ViewList by lazy {
        icon("ViewList", "M8 6h13", "M8 12h13", "M8 18h13", "M3 6h.01", "M3 12h.01", "M3 18h.01")
    }
    val Pin by lazy {
        icon(
            "Pin",
            "M12 17v5",
            "M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z",
        )
    }
    val Close by lazy { icon("Close", "M18 6 6 18", "m6 6 12 12") }
    val MoveTo by lazy { icon("MoveTo", "M2 9V5a2 2 0 0 1 2-2h3.9a2 2 0 0 1 1.69.9l.81 1.2a2 2 0 0 0 1.67.9H20a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2v-1", "M2 13h10", "m9 16 3-3-3-3") }
    val Inbox by lazy { icon("Inbox", "M22 12h-6l-2 3h-4l-2-3H2", "M5.45 5.11 2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z") }
    val OpenExternal by lazy { icon("OpenExternal", "M15 3h6v6", "M10 14 21 3", "M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6") }
    val Bookmark by lazy { icon("Bookmark", "M19 21l-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16z") }
    val More by lazy { icon("More", circle(12f, 12f, 1f), circle(19f, 12f, 1f), circle(5f, 12f, 1f)) }
    val Message by lazy { icon("Message", "M7.9 20A9 9 0 1 0 4 16.1L2 22Z") }
    val Markdown by lazy { icon("Markdown", "M16 3h3v18h-3", "M8 21H5V3h3") }
    val MarkdownFile by lazy {
        icon("MarkdownFile", rect(2f, 5f, 20f, 14f, 2f), "M6 15V9l3 3 3-3v6", "M17 9v6", "m14.5 12.5 2.5 2.5 2.5-2.5")
    }
    val Lock by lazy { icon("Lock", rect(3f, 11f, 18f, 11f, 2f), "M7 11V7a5 5 0 0 1 10 0v4") }

    // Category icons
    val Code by lazy { icon("Code", "M16 18l6-6-6-6", "M8 6l-6 6 6 6") }
    val Bot by lazy {
        icon(
            "Bot",
            "M12 8V4H8",
            "M6 8h12a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2z",
            "M2 14h2", "M20 14h2", "M15 13v2", "M9 13v2",
        )
    }
    val Pen by lazy {
        icon(
            "Pen",
            "M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z",
            "M15 5l4 4",
        )
    }
    val Play by lazy { icon("Play", "M7 4l12 8-12 8V4z") }
    val Book by lazy {
        icon(
            "Book",
            "M12 7v14",
            "M3 18a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1h5a4 4 0 0 1 4 4 4 4 0 0 1 4-4h5a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1h-6a3 3 0 0 0-3 3 3 3 0 0 0-3-3z",
        )
    }
    val Bag by lazy { icon("Bag", "M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z", "M3 6h18", "M16 10a4 4 0 0 1-8 0") }
    val Folder by lazy {
        icon("Folder", "M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.9a2 2 0 0 1-1.69-.9L9.6 3.9A2 2 0 0 0 7.93 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2Z")
    }
}

private fun circle(cx: Float, cy: Float, r: Float): String =
    "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0"

private fun rect(x: Float, y: Float, w: Float, h: Float, r: Float): String =
    "M${x + r} ${y}h${w - 2 * r}a$r $r 0 0 1 $r ${r}v${h - 2 * r}a$r $r 0 0 1 ${-r} ${r}" +
        "h${-(w - 2 * r)}a$r $r 0 0 1 ${-r} ${-r}v${-(h - 2 * r)}a$r $r 0 0 1 $r ${-r}z"

private fun icon(name: String, vararg paths: String): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    paths.forEach { data ->
        builder.addPath(
            pathData = addPathNodes(data),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}
