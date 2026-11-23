package com.ratjatji.marky.core.designsystem.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Marky's custom line icons (`designs/marky/app.js` ICONS): a 24dp grid, 1.8 stroke, round caps
 * and joins. Generated from the design's SVG paths (circles and rects converted to path data).
 *
 * Use them with `Icon(imageVector = MarkyIcons.Search, ...)`. `Icon` tints every path with
 * `LocalContentColor` (SrcIn), so the colour always comes from the surface's content token; the
 * black used below is only a mask. Per-path opacity from the SVG is kept as path alpha.
 */
object MarkyIcons {
    /** `search` */
    val Search: ImageVector by lazy {
        markyIcon("Search") {
            line("M4 11a7 7 0 1 0 14 0a7 7 0 1 0 -14 0Z")
            line("m20 20-3.5-3.5")
        }
    }

    /** `compose` */
    val Compose: ImageVector by lazy {
        markyIcon("Compose") {
            line("M11 4H6a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-5")
            line("M17.6 3.4a2 2 0 0 1 2.9 2.9L12 14.8l-3.6.8.8-3.6z")
        }
    }

    /** `edit` */
    val Edit: ImageVector by lazy {
        markyIcon("Edit") {
            line("M4 20h4L19 9l-4-4L4 16z")
            line("m13.5 6.5 4 4")
        }
    }

    /** `back` */
    val Back: ImageVector by lazy {
        markyIcon("Back") {
            line("M15 5l-7 7 7 7")
        }
    }

    /** `arrowBack` */
    val ArrowBack: ImageVector by lazy {
        markyIcon("ArrowBack") {
            line("M20 12H5M11 6l-6 6 6 6")
        }
    }

    /** `more` */
    val More: ImageVector by lazy {
        markyIcon("More") {
            solid("M10.8 5a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", stroked = true)
            solid("M10.8 12a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", stroked = true)
            solid("M10.8 19a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", stroked = true)
        }
    }

    /** `moreH` */
    val MoreH: ImageVector by lazy {
        markyIcon("MoreH") {
            solid("M3.8 12a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", stroked = true)
            solid("M10.8 12a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", stroked = true)
            solid("M17.8 12a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", stroked = true)
        }
    }

    /** `moreCircle` */
    val MoreCircle: ImageVector by lazy {
        markyIcon("MoreCircle") {
            line("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z")
            solid("M7.2 12a0.8 0.8 0 1 0 1.6 0a0.8 0.8 0 1 0 -1.6 0Z", stroked = true)
            solid("M11.2 12a0.8 0.8 0 1 0 1.6 0a0.8 0.8 0 1 0 -1.6 0Z", stroked = true)
            solid("M15.2 12a0.8 0.8 0 1 0 1.6 0a0.8 0.8 0 1 0 -1.6 0Z", stroked = true)
        }
    }

    /** `share` */
    val Share: ImageVector by lazy {
        markyIcon("Share") {
            line("M12 3v12M7.5 7.5 12 3l4.5 4.5")
            line("M8 11H6a1 1 0 0 0-1 1v8a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-8a1 1 0 0 0-1-1h-2")
        }
    }

    /** `undo` */
    val Undo: ImageVector by lazy {
        markyIcon("Undo") {
            line("M9 14 4 9l5-5")
            line("M4 9h11a5 5 0 0 1 0 10h-3")
        }
    }

    /** `redo` */
    val Redo: ImageVector by lazy {
        markyIcon("Redo") {
            line("m15 14 5-5-5-5")
            line("M20 9H9a5 5 0 0 0 0 10h3")
        }
    }

    /** `comment` */
    val Comment: ImageVector by lazy {
        markyIcon("Comment") {
            line("M5 4h14a1 1 0 0 1 1 1v10a1 1 0 0 1-1 1h-9l-5 4v-4a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z")
        }
    }

    /** `link` */
    val Link: ImageVector by lazy {
        markyIcon("Link") {
            line("M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1")
            line("M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1")
        }
    }

    /** `list` */
    val List: ImageVector by lazy {
        markyIcon("List") {
            line("M9 6h11M9 12h11M9 18h11")
            solid("M3.5 6a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", stroked = true)
            solid("M3.5 12a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", stroked = true)
            solid("M3.5 18a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", stroked = true)
        }
    }

    /** `olist` */
    val Olist: ImageVector by lazy {
        markyIcon("Olist") {
            line("M10 6h10M10 12h10M10 18h10")
            line("M4 4.5h1.5V9M4 9h3M4 14h3l-3 4h3", strokeWidth = 1.4f)
        }
    }

    /** `task` */
    val Task: ImageVector by lazy {
        markyIcon("Task") {
            line("M7.5 3.5H16.5a4 4 0 0 1 4 4V16.5a4 4 0 0 1 -4 4H7.5a4 4 0 0 1 -4 -4V7.5a4 4 0 0 1 4 -4Z")
            line("m8 12 3 3 5-6")
        }
    }

    /** `quote` */
    val Quote: ImageVector by lazy {
        markyIcon("Quote") {
            line("M5 18v-5a6 6 0 0 1 4-6M5 13h4v5H5zM14 18v-5a6 6 0 0 1 4-6M14 13h4v5h-4z")
        }
    }

    /** `code` */
    val Code: ImageVector by lazy {
        markyIcon("Code") {
            line("m8 7-5 5 5 5M16 7l5 5-5 5")
        }
    }

    /** `codeBlock` */
    val CodeBlock: ImageVector by lazy {
        markyIcon("CodeBlock") {
            line("M6 4H18a3 3 0 0 1 3 3V17a3 3 0 0 1 -3 3H6a3 3 0 0 1 -3 -3V7a3 3 0 0 1 3 -3Z")
            line("m10 10-2 2 2 2M14 10l2 2-2 2")
        }
    }

    /** `image` */
    val Image: ImageVector by lazy {
        markyIcon("Image") {
            line("M5 5H19a2 2 0 0 1 2 2V17a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V7a2 2 0 0 1 2 -2Z")
            line("M7.5 10a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0 -3 0Z")
            line("m21 16-5-5-9 8")
        }
    }

    /** `table` */
    val Table: ImageVector by lazy {
        markyIcon("Table") {
            line("M5 5H19a2 2 0 0 1 2 2V17a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V7a2 2 0 0 1 2 -2Z")
            line("M3 10h18M3 15h18M10 5v14")
        }
    }

    /** `hr` */
    val Hr: ImageVector by lazy {
        markyIcon("Hr") {
            line("M3 12h18")
            line("M8 7h8M8 17h8", alpha = 0.35f)
        }
    }

    /** `pin` */
    val Pin: ImageVector by lazy {
        markyIcon("Pin") {
            line("M15 3 21 9l-3 1-3.5 3.5L14 18l-2 2-8-8 2-2 4.5-.5L14 6z")
            line("M8 16l-4 4")
        }
    }

    /** `trash` */
    val Trash: ImageVector by lazy {
        markyIcon("Trash") {
            line("M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3")
        }
    }

    /** `x` */
    val X: ImageVector by lazy {
        markyIcon("X") {
            line("M6 6l12 12M18 6 6 18")
        }
    }

    /** `xCircle` */
    val XCircle: ImageVector by lazy {
        markyIcon("XCircle") {
            solid("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z", alpha = 0.3f, stroked = false)
            line("m9.2 9.2 5.6 5.6M14.8 9.2l-5.6 5.6")
        }
    }

    /** `clock` */
    val Clock: ImageVector by lazy {
        markyIcon("Clock") {
            line("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z")
            line("M12 7v5l3 2")
        }
    }

    /** `cloud` */
    val Cloud: ImageVector by lazy {
        markyIcon("Cloud") {
            line("M7 18a4.5 4.5 0 0 1-.6-9A6 6 0 0 1 18 9.5a4.3 4.3 0 0 1-.5 8.5z")
        }
    }

    /** `cloudOff` */
    val CloudOff: ImageVector by lazy {
        markyIcon("CloudOff") {
            line("M3 3l18 18")
            line("M8.5 6.6A6 6 0 0 1 18 9.5a4.3 4.3 0 0 1 2 7.4M17 18H7a4.5 4.5 0 0 1-1.6-8.7")
        }
    }

    /** `alert` */
    val Alert: ImageVector by lazy {
        markyIcon("Alert") {
            line("M12 3.5 2.5 20h19z")
            line("M12 10v4.5M12 17.2v.3")
        }
    }

    /** `checkmark` */
    val Checkmark: ImageVector by lazy {
        markyIcon("Checkmark") {
            line("m5 12.5 4.5 4.5L19 7")
        }
    }

    /** `download` */
    val Download: ImageVector by lazy {
        markyIcon("Download") {
            line("M12 4v11M7 10l5 5 5-5M5 20h14")
        }
    }

    /** `file` */
    val File: ImageVector by lazy {
        markyIcon("File") {
            line("M14 3H6.5a1 1 0 0 0-1 1v16a1 1 0 0 0 1 1h11a1 1 0 0 0 1-1V7.5z")
            line("M14 3v4.5h4.5M9 13h6M9 17h4")
        }
    }

    /** `globe` */
    val Globe: ImageVector by lazy {
        markyIcon("Globe") {
            line("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z")
            line("M3 12h18M12 3c3 3.2 3 14.8 0 18M12 3c-3 3.2-3 14.8 0 18")
        }
    }

    /** `refresh` */
    val Refresh: ImageVector by lazy {
        markyIcon("Refresh") {
            line("M20 11a8 8 0 1 0-2.3 5.7")
            line("M20 4v7h-7")
        }
    }

    /** `user` */
    val User: ImageVector by lazy {
        markyIcon("User") {
            line("M8 8a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z")
            line("M4 21c1-4 4-6 8-6s7 2 8 6")
        }
    }

    /** `notebook` */
    val Notebook: ImageVector by lazy {
        markyIcon("Notebook") {
            line("M7 3H17a2 2 0 0 1 2 2V19a2 2 0 0 1 -2 2H7a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2Z")
            line("M9 3v18M12.5 8h3M12.5 12h3")
        }
    }

    /** `eye` */
    val Eye: ImageVector by lazy {
        markyIcon("Eye") {
            line("M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12z")
            line("M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z")
        }
    }

    /** `split` */
    val Split: ImageVector by lazy {
        markyIcon("Split") {
            line("M6 3H18a2 2 0 0 1 2 2V19a2 2 0 0 1 -2 2H6a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2Z")
            line("M4 12h16")
        }
    }

    /** `sun` */
    val Sun: ImageVector by lazy {
        markyIcon("Sun") {
            line("M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z")
            line("M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4")
        }
    }

    /** `moon` */
    val Moon: ImageVector by lazy {
        markyIcon("Moon") {
            line("M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z")
        }
    }

    /** `import` */
    val Import: ImageVector by lazy {
        markyIcon("Import") {
            line("M12 4v10M8 10l4 4 4-4")
            line("M4 15v3a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-3")
        }
    }

    /** `settings` */
    val Settings: ImageVector by lazy {
        markyIcon("Settings") {
            line("M4 7h9M17 7h3M4 17h3M11 17h9")
            line("M13 7a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z")
            line("M7 17a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z")
        }
    }

    /** `contrast` */
    val Contrast: ImageVector by lazy {
        markyIcon("Contrast") {
            line("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z")
            solid("M12 3a9 9 0 0 1 0 18z", stroked = true)
        }
    }


}

private const val STROKE = 1.8f
private val Mask = SolidColor(Color.Black)

private inline fun markyIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = "MarkyIcons.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

/** An outlined path: SVG default `stroke="currentColor" fill="none"`. */
private fun ImageVector.Builder.line(d: String, strokeWidth: Float = STROKE, alpha: Float = 1f) {
    addPath(
        pathData = addPathNodes(d),
        stroke = Mask,
        strokeAlpha = alpha,
        strokeLineWidth = strokeWidth,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}

/** A `fill="currentColor"` path; still stroked unless the SVG sets `stroke="none"`. */
private fun ImageVector.Builder.solid(d: String, alpha: Float = 1f, stroked: Boolean = true) {
    addPath(
        pathData = addPathNodes(d),
        fill = Mask,
        fillAlpha = alpha,
        stroke = if (stroked) Mask else null,
        strokeAlpha = alpha,
        strokeLineWidth = if (stroked) STROKE else 0f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}
