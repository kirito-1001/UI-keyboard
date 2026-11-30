/*
 * Copyright (C) 2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.patrickgold.florisboard.ime.uikb

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom drawn icons of the UI keyboard.
 */
object UiIcons {
    /**
     * A single sheet of paper torn in two halves along a jagged line. Used for the paste key.
     */
    val PasteTornSheet: ImageVector by lazy {
        ImageVector.Builder(
            name = "PasteTornSheet",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Upper half, jagged lower edge
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 10.5f)
                lineTo(5f, 3f)
                lineTo(19f, 3f)
                lineTo(19f, 10.5f)
                lineTo(16.5f, 8.7f)
                lineTo(14f, 10.5f)
                lineTo(11.5f, 8.7f)
                lineTo(9f, 10.5f)
                lineTo(6.5f, 8.7f)
                close()
            }
            // Lower half, jagged upper edge, slightly moved down so the tear is visible
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 13.5f)
                lineTo(6.5f, 15.3f)
                lineTo(9f, 13.5f)
                lineTo(11.5f, 15.3f)
                lineTo(14f, 13.5f)
                lineTo(16.5f, 15.3f)
                lineTo(19f, 13.5f)
                lineTo(19f, 21f)
                lineTo(5f, 21f)
                close()
            }
        }.build()
    }

    /**
     * A circle with an X inside, used for the "cancel selection" key.
     */
    val CircleX: ImageVector by lazy {
        ImageVector.Builder(
            name = "CircleX",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Circle drawn with four arcs
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 12f, 21f)
                arcTo(9f, 9f, 0f, true, true, 12f, 3f)
                close()
                // The X
                moveTo(8.5f, 8.5f)
                lineTo(15.5f, 15.5f)
                moveTo(15.5f, 8.5f)
                lineTo(8.5f, 15.5f)
            }
        }.build()
    }

    /**
     * The "edit text" icon: a rounded box outline (open around the cursor), a filled block (selected text) inside it and
     * a text cursor (I-beam with flat serifs). Drawn in a 380 x 380 viewport.
     */
    val EditText: ImageVector by lazy {
        ImageVector.Builder(
            name = "EditText",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 380f,
            viewportHeight = 380f,
        ).apply {
            // Left part of the box outline
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 17f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(214f, 118.5f)
                lineTo(82f, 118.5f)
                arcTo(21.5f, 21.5f, 0f, false, false, 60.5f, 140f)
                lineTo(60.5f, 233f)
                arcTo(21.5f, 21.5f, 0f, false, false, 82f, 254.5f)
                lineTo(214f, 254.5f)
                // Right bracket
                moveTo(250f, 118.5f)
                lineTo(273f, 118.5f)
                arcTo(21.5f, 21.5f, 0f, false, true, 294.5f, 140f)
                lineTo(294.5f, 233f)
                arcTo(21.5f, 21.5f, 0f, false, true, 273f, 254.5f)
                lineTo(250f, 254.5f)
            }
            // Selected-text block, stem and serifs of the cursor
            path(fill = SolidColor(Color.Black)) {
                moveTo(92f, 148f)
                lineTo(182f, 148f)
                lineTo(182f, 226f)
                lineTo(92f, 226f)
                close()
                moveTo(211f, 76f)
                lineTo(232f, 76f)
                lineTo(232f, 300f)
                lineTo(211f, 300f)
                close()
                moveTo(199f, 76f)
                lineTo(244f, 76f)
                lineTo(244f, 93f)
                lineTo(199f, 93f)
                close()
                moveTo(199f, 283f)
                lineTo(244f, 283f)
                lineTo(244f, 300f)
                lineTo(199f, 300f)
                close()
            }
        }.build()
    }

    /**
     * The microphone icon: a filled capsule, a U-shaped holder and a short stem (no base line).
     */
    val Mic: ImageVector by lazy {
        ImageVector.Builder(
            name = "Mic",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8.6f, 6.9f)
                arcTo(3.4f, 3.4f, 0f, false, true, 15.4f, 6.9f)
                lineTo(15.4f, 12.1f)
                arcTo(3.4f, 3.4f, 0f, false, true, 8.6f, 12.1f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Holder
                moveTo(5.6f, 11.5f)
                arcTo(6.4f, 6.4f, 0f, false, false, 18.4f, 11.5f)
                // Short stem
                moveTo(12f, 17.7f)
                lineTo(12f, 19.5f)
            }
        }.build()
    }

    /**
     * The emoji icon: only a ring (3dp thick at the normal 28dp icon size), the two eyes and the mouth are drawn, the
     * rest is empty. Drawn in a 24 x 24 viewport (3dp of 28dp = 2.571 units).
     */
    val EmojiOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "EmojiOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Ring
            addPath(
                pathData = addPathNodes(
                    "M1.286,12 a10.714,10.714 0 1,0 21.428,0 a10.714,10.714 0 1,0 -21.428,0 Z",
                ),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.571f,
            )
            // Eyes
            addPath(
                pathData = addPathNodes(
                    "M7.35,9.4 a1.45,1.45 0 1,0 2.9,0 a1.45,1.45 0 1,0 -2.9,0 Z " +
                        "M13.75,9.4 a1.45,1.45 0 1,0 2.9,0 a1.45,1.45 0 1,0 -2.9,0 Z",
                ),
                fill = SolidColor(Color.Black),
            )
            // Mouth
            addPath(
                pathData = addPathNodes("M7.65,14.63 A4.8,4.8 0 0 0 16.35,14.63"),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
            )
        }.build()
    }

    /** The gear used for "Settings" everywhere. Drawn in a 24 x 24 viewport. */
    val Gear: ImageVector by lazy {
        ImageVector.Builder(
            name = "Gear",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes(
                    "M13.43,21.76 L10.31,21.76 L9.76,21.38 L9.40,20.95 L9.13,20.29 L8.96,19.29 L8.72,18.86 L8.33,18.47 L7.90,18.22 L7.24,18.09 L6.62,18.17 L5.86,18.50 L5.52,18.57 L4.86,18.55 L4.33,18.37 L3.90,18.10 L3.50,17.67 L2.71,16.33 L2.50,15.76 L2.50,14.86 L2.71,14.33 L3.10,13.87 L3.99,13.14 L4.21,12.81 L4.41,12.19 L4.38,11.67 L4.16,11.10 L3.80,10.67 L2.94,9.95 L2.71,9.62 L2.52,9.12 L2.48,8.57 L2.55,8.10 L3.30,6.67 L3.66,6.14 L4.00,5.83 L4.38,5.60 L4.95,5.43 L5.67,5.44 L6.67,5.82 L7.10,5.91 L7.52,5.88 L8.14,5.67 L8.62,5.29 L8.95,4.79 L9.11,3.71 L9.42,3.00 L9.81,2.57 L10.37,2.19 L13.42,2.19 L14.10,2.70 L14.49,3.24 L14.67,3.76 L14.78,4.71 L15.02,5.14 L15.38,5.51 L15.76,5.74 L16.48,5.91 L16.95,5.86 L18.29,5.41 L18.80,5.43 L19.41,5.62 L19.90,5.95 L20.26,6.38 L21.02,7.67 L21.26,8.29 L21.25,9.05 L21.05,9.62 L20.67,10.11 L19.76,10.86 L19.43,11.50 L19.35,11.95 L19.39,12.43 L19.62,12.94 L19.95,13.35 L20.81,14.02 L21.21,14.67 L21.28,15.00 L21.27,15.67 L21.02,16.38 L20.04,17.90 L19.49,18.33 L19.05,18.52 L18.62,18.58 L18.10,18.55 L17.19,18.19 L16.57,18.09 L15.86,18.22 L15.48,18.43 L15.04,18.86 L14.81,19.26 L14.64,20.24 L14.36,20.95 L13.98,21.38 Z M12.24,14.76 L13.00,14.57 L13.38,14.37 L14.12,13.71 L14.56,12.95 L14.70,12.29 L14.71,11.71 L14.55,11.00 L14.34,10.57 L13.71,9.85 L12.90,9.38 L12.24,9.22 L11.62,9.21 L10.71,9.44 L10.11,9.81 L9.67,10.24 L9.21,11.00 L9.06,11.67 L9.05,12.24 L9.20,12.95 L9.41,13.38 L10.08,14.14 L10.68,14.52 L11.19,14.69 L11.62,14.77 Z"
                ),
                pathFillType = PathFillType.EvenOdd,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /**
     * The "font" settings icon: a rounded square with a transparent (cut out) letter A. Drawn in a 24 x 24 viewport.
     */
    val FontSquare: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontSquare",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes(
                    "M6,2 H18 A4,4 0 0 1 22,6 V18 A4,4 0 0 1 18,22 H6 A4,4 0 0 1 2,18 V6 A4,4 0 0 1 6,2 Z " +
                        "M6.2,18 L10.3,6 H13.7 L17.8,18 H15 L14.2,15.5 H9.8 L9,18 Z " +
                        "M10.5,13.2 L12,8.6 L13.5,13.2 Z"
                ),
                pathFillType = PathFillType.EvenOdd,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /**
     * The mono app logo shown in the toolbar (keyboard outline with the "U" shield). Drawn in a 200 x 200 viewport.
     */
    val Logo: ImageVector by lazy {
        ImageVector.Builder(
            name = "Logo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 200f,
            viewportHeight = 200f,
        ).apply {
            val paths = listOf(
                "M62,70 H42 A20,20 0 0 0 22,90 V154 A20,20 0 0 0 42,174 H158 A20,20 0 0 0 178,154 V90 A20,20 0 0 0 158,70 H138",
                "M62,18 H138 V76 C138,98 118,114 100,124 C82,114 62,98 62,76 Z",
                "M82,42 V76 C82,87 90,93 100,93 C110,93 118,87 118,76 V42",
            )
            for (data in paths) {
                addPath(
                    pathData = addPathNodes(data),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 9f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
            // The five key dots
            for (cx in listOf(52f, 76f, 100f, 124f, 148f)) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(cx - 5f, 148f)
                    arcTo(5f, 5f, 0f, true, false, cx + 5f, 148f)
                    arcTo(5f, 5f, 0f, true, false, cx - 5f, 148f)
                    close()
                }
            }
        }.build()
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Icon set (2026-11-30): thick, round-ended, soft-cornered icons drawn in a 24 x 24 viewport.
    // ---------------------------------------------------------------------------------------------------------------

    private fun icon(name: String, autoMirror: Boolean = false, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = autoMirror,
        ).apply(block).build()
    }

    private fun ImageVector.Builder.strokePath(data: String) {
        addPath(
            pathData = addPathNodes(data),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.4f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }

    private fun ImageVector.Builder.fillPath(data: String, evenOdd: Boolean = false) {
        addPath(
            pathData = addPathNodes(data),
            pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            fill = SolidColor(Color.Black),
        )
    }

    /** Path data of a rounded rectangle. */
    private fun rr(x: Float, y: Float, w: Float, h: Float, r: Float): String {
        return "M${x + r},$y H${x + w - r} A$r,$r 0 0 1 ${x + w},${y + r} V${y + h - r} " +
            "A$r,$r 0 0 1 ${x + w - r},${y + h} H${x + r} A$r,$r 0 0 1 $x,${y + h - r} V${y + r} " +
            "A$r,$r 0 0 1 ${x + r},$y Z"
    }

    /** Copy: two rounded squares, one behind the other. */
    val Copy: ImageVector by lazy {
        icon("Copy") {
            // Back square (an L shape, cut around the front square)
            fillPath(
                "M13,2 H18 A4,4 0 0 1 22,6 V11 A4,4 0 0 1 18,15 H16.8 V13 " +
                    "A5.8,5.8 0 0 0 11,7.2 H9 V6 A4,4 0 0 1 13,2 Z"
            )
            // Front square
            fillPath(
                "M6,9 H11 A4,4 0 0 1 15,13 V18 A4,4 0 0 1 11,22 H6 A4,4 0 0 1 2,18 V13 A4,4 0 0 1 6,9 Z"
            )
        }
    }

    /** Search: a magnifier whose ring is open at the top right, with two short lines inside. */
    val SearchLines: ImageVector by lazy {
        icon("SearchLines") {
            strokePath("M19,12 A7,7 0 1 1 16,6.3")
            strokePath("M11,10 H17 M11,13.5 H15")
            strokePath("M16.5,16.5 L20.5,20.5")
        }
    }

    /** Eraser: a tilted eraser in two halves with a line under it. */
    val Eraser: ImageVector by lazy {
        icon("Eraser") {
            group(rotate = -40f, pivotX = 12f, pivotY = 12f) {
                fillPath(rr(3f, 8.5f, 8.2f, 8f, 2.5f))
                fillPath(rr(12.8f, 8.5f, 8.2f, 8f, 2.5f))
            }
            strokePath("M13,21 H21")
        }
    }

    /** Cancel: a filled circle with an X cut out of it. */
    val CancelCircle: ImageVector by lazy {
        icon("CancelCircle") {
            fillPath(
                "M12,2 A10,10 0 1 1 12,22 A10,10 0 1 1 12,2 Z " +
                    "M8.2,9.7 L9.7,8.2 L12,10.5 L14.3,8.2 L15.8,9.7 L13.5,12 L15.8,14.3 L14.3,15.8 " +
                    "L12,13.5 L9.7,15.8 L8.2,14.3 L10.5,12 Z",
                evenOdd = true,
            )
        }
    }

    /** Paste: a sheet with wavy top and bottom edges and two lines cut out of it. */
    val PasteWavy: ImageVector by lazy {
        icon("PasteWavy") {
            fillPath(
                "M5,4.5 C7,6.1 9,2.9 12,4.5 C15,6.1 17,6.1 19,4.5 V19.5 C17,21.1 15,17.9 12,19.5 " +
                    "C9,21.1 7,21.1 5,19.5 Z " +
                    "M9,9.6 H15 V11.2 H9 Z M9,13 H15 V14.6 H9 Z",
                evenOdd = true,
            )
        }
    }

    /** Cut: scissors. */
    val Cut: ImageVector by lazy {
        icon("Cut") {
            strokePath("M6,3 L18,16 M18,3 L6,16")
            strokePath("M9.5,18 A3,3 0 1 1 3.5,18 A3,3 0 1 1 9.5,18")
            strokePath("M20.5,18 A3,3 0 1 1 14.5,18 A3,3 0 1 1 20.5,18")
        }
    }

    /** Select all: a frame made of four soft corners with a filled square in the middle. */
    val SelectAllFrame: ImageVector by lazy {
        icon("SelectAllFrame") {
            strokePath("M3,10 V8 A5,5 0 0 1 8,3 H10")
            strokePath("M14,3 H16 A5,5 0 0 1 21,8 V10")
            strokePath("M21,14 V16 A5,5 0 0 1 16,21 H14")
            strokePath("M10,21 H8 A5,5 0 0 1 3,16 V14")
            fillPath(rr(8f, 8f, 8f, 8f, 2.5f))
        }
    }

    val ChevronUp: ImageVector by lazy { icon("ChevronUp") { strokePath("M6,15 L12,9 L18,15") } }
    val ChevronDown: ImageVector by lazy { icon("ChevronDown") { strokePath("M6,9 L12,15 L18,9") } }
    val ChevronLeft: ImageVector by lazy { icon("ChevronLeft", autoMirror = true) { strokePath("M15,6 L9,12 L15,18") } }
    val ChevronRight: ImageVector by lazy { icon("ChevronRight", autoMirror = true) { strokePath("M9,6 L15,12 L9,18") } }

    /** Undo: a filled rounded square with a curved arrow (pointing left) cut out of it. */
    val Undo: ImageVector by lazy {
        icon("Undo", autoMirror = true) {
            fillPath(
                rr(3f, 3f, 18f, 18f, 6f) + " " +
                    "M9.75,9 H13.75 A4,4 0 0 1 13.75,17 H8.75 V15 H13.75 A2,2 0 0 0 13.75,11 H9.75 Z " +
                    "M9.75,7 L6.25,10 L9.75,13 Z",
                evenOdd = true,
            )
        }
    }

    /** Redo: the mirror image of [Undo]. */
    val Redo: ImageVector by lazy {
        icon("Redo", autoMirror = true) {
            group(scaleX = -1f, pivotX = 12f, pivotY = 12f) {
                fillPath(
                    rr(3f, 3f, 18f, 18f, 6f) + " " +
                        "M9.75,9 H13.75 A4,4 0 0 1 13.75,17 H8.75 V15 H13.75 A2,2 0 0 0 13.75,11 H9.75 Z " +
                        "M9.75,7 L6.25,10 L9.75,13 Z",
                    evenOdd = true,
                )
            }
        }
    }

    /** Cards: a filled bank card split in two, with two dashes cut out of the lower half. */
    val Cards: ImageVector by lazy {
        icon("Cards") {
            fillPath("M3,9.5 V9 A4,4 0 0 1 7,5 H17 A4,4 0 0 1 21,9 V9.5 Z")
            fillPath(
                "M3,11.5 H21 V15 A4,4 0 0 1 17,19 H7 A4,4 0 0 1 3,15 Z " +
                    "M6,14.3 H10 V15.8 H6 Z M11.5,14.3 H14.5 V15.8 H11.5 Z",
                evenOdd = true,
            )
        }
    }

    /** Clear clipboard: a bin with a wide lid and two dashes cut out of its body. */
    val ClearClipboard: ImageVector by lazy {
        icon("ClearClipboard") {
            fillPath(rr(2.5f, 5.5f, 19f, 2.6f, 1.3f))
            fillPath(rr(9f, 2.5f, 6f, 3.4f, 1.5f))
            fillPath(
                "M5.5,10 H18.5 V18 A3.5,3.5 0 0 1 15,21.5 H9 A3.5,3.5 0 0 1 5.5,18 Z " +
                    "M9,13 H15 V14.6 H9 Z M10,16.4 H14 V18 H10 Z",
                evenOdd = true,
            )
        }
    }
}
