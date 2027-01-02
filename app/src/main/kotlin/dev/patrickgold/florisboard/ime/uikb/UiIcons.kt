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
            fillPath(
                "M3.48,8.98 L2.97,9.52 L2.56,10.25 L2.33,10.95 L2.14,12.29 L2.14,17.62 L2.17,17.65 L2.17,17.97 L2.30,18.57 L2.3" +
                "3,18.95 L2.52,19.56 L2.75,20.03 L3.06,20.51 L3.51,20.95 L3.76,21.14 L4.56,21.52 L4.90,21.59 L5.25,21.71 L6.27," +
                "21.84 L11.83,21.84 L12.84,21.71 L13.19,21.59 L13.54,21.52 L14.05,21.30 L14.59,20.95 L15.16,20.35 L15.57,19.56 " +
                "L15.76,18.95 L15.95,17.65 L15.95,12.32 L15.92,12.29 L15.92,11.94 L15.79,11.33 L15.76,10.95 L15.57,10.35 L15.35" +
                ",9.87 L15.03,9.40 L14.46,8.86 L14.17,8.67 L13.76,8.48 L13.22,8.29 L12.90,8.25 L12.62,8.16 L11.73,8.06 L6.33,8." +
                "06 L6.30,8.10 L5.83,8.10 L5.19,8.25 L4.87,8.29 L4.59,8.41 L4.40,8.44 L3.92,8.67 Z M9.32,3.14 L8.94,3.56 L8.65," +
                "4.00 L8.43,4.48 L8.40,4.67 L8.27,4.95 L8.11,5.87 L8.14,6.16 L8.27,6.44 L8.49,6.67 L8.84,6.83 L9.06,6.86 L12.05" +
                ",6.86 L12.08,6.89 L12.46,6.89 L12.94,7.02 L13.41,7.08 L14.40,7.43 L14.84,7.65 L15.22,7.90 L15.76,8.38 L16.17,8" +
                ".89 L16.40,9.24 L16.78,10.10 L16.84,10.44 L16.94,10.63 L17.16,12.00 L17.16,15.02 L17.22,15.30 L17.38,15.56 L17" +
                ".76,15.84 L18.17,15.87 L18.71,15.81 L19.06,15.68 L19.41,15.62 L19.70,15.46 L19.86,15.43 L20.24,15.21 L20.65,14" +
                ".89 L21.10,14.38 L21.48,13.65 L21.54,13.33 L21.67,13.05 L21.70,12.67 L21.83,12.10 L21.83,11.68 L21.86,11.65 L2" +
                "1.86,6.41 L21.83,6.38 L21.83,6.03 L21.70,5.43 L21.67,5.05 L21.48,4.44 L21.25,3.97 L20.94,3.49 L20.37,2.95 L20." +
                "08,2.76 L19.67,2.57 L19.13,2.38 L18.81,2.35 L18.52,2.25 L17.67,2.16 L12.24,2.16 L12.21,2.19 L11.76,2.19 L11.10" +
                ",2.35 L10.78,2.38 L10.24,2.57 L9.79,2.79 Z",
                evenOdd = true,
            )
        }
    }

    /** Search: a ring open at the top right with a handle and two short lines. */
    val SearchLines: ImageVector by lazy {
        icon("SearchLines") {
            fillPath(
                "M19.41,19.30 L19.16,19.65 L19.13,20.03 L19.25,20.29 L19.48,20.54 L21.44,22.48 L21.70,22.57 L21.98,22.57 L22.27" +
                ",22.44 L22.46,22.25 L22.59,21.97 L22.59,21.71 L22.46,21.43 L20.30,19.27 L20.08,19.14 L19.67,19.14 Z M13.22,7.9" +
                "0 L13.22,8.19 L13.35,8.48 L13.63,8.73 L13.86,8.79 L17.03,8.79 L17.29,8.70 L17.48,8.54 L17.67,8.13 L17.63,7.84 " +
                "L17.51,7.62 L17.13,7.33 L13.76,7.33 L13.41,7.56 Z M13.22,4.95 L13.22,5.24 L13.35,5.52 L13.54,5.71 L13.86,5.84 " +
                "L19.98,5.84 L20.33,5.68 L20.52,5.46 L20.59,5.24 L20.59,4.95 L20.46,4.67 L20.21,4.44 L19.79,4.35 L14.02,4.35 L1" +
                "3.57,4.48 L13.35,4.70 Z M10.33,1.46 L9.95,1.56 L9.38,1.62 L8.90,1.78 L8.65,1.81 L8.30,1.97 L8.08,2.00 L7.79,2." +
                "16 L7.29,2.35 L6.97,2.54 L6.81,2.57 L5.86,3.14 L5.10,3.71 L4.49,4.25 L3.70,5.11 L3.10,5.94 L2.56,6.86 L1.98,8." +
                "13 L1.95,8.32 L1.76,8.79 L1.73,9.08 L1.57,9.59 L1.54,10.10 L1.41,10.86 L1.44,12.48 L1.54,12.95 L1.57,13.43 L1." +
                "73,13.94 L1.76,14.22 L2.14,15.30 L2.75,16.51 L3.16,17.17 L3.73,17.94 L4.40,18.67 L5.22,19.40 L6.02,19.97 L7.00" +
                ",20.54 L7.89,20.95 L8.17,21.02 L8.43,21.14 L8.68,21.17 L8.97,21.30 L9.60,21.40 L9.89,21.49 L10.46,21.56 L11.98" +
                ",21.59 L12.02,21.56 L12.94,21.52 L13.57,21.37 L13.92,21.33 L14.24,21.21 L14.68,21.11 L14.84,21.02 L15.13,20.95" +
                " L15.35,20.83 L15.57,20.76 L16.33,20.38 L17.29,19.78 L17.79,19.40 L18.33,18.92 L19.22,18.00 L19.92,17.08 L19.9" +
                "8,16.92 L20.33,16.41 L20.71,15.68 L21.06,14.83 L21.13,14.51 L21.29,14.13 L21.32,13.78 L21.48,13.24 L21.57,11.9" +
                "4 L21.60,11.90 L21.60,11.46 L21.48,11.11 L21.29,10.92 L21.06,10.79 L20.94,10.76 L20.65,10.79 L20.43,10.92 L20." +
                "24,11.11 L20.11,11.46 L20.02,12.98 L19.86,13.52 L19.79,13.94 L19.44,14.89 L18.84,16.03 L18.02,17.14 L17.19,17." +
                "97 L16.21,18.73 L15.73,18.98 L15.63,19.08 L14.87,19.46 L14.59,19.52 L14.37,19.65 L14.05,19.71 L13.76,19.84 L12" +
                ".65,20.06 L12.33,20.06 L12.30,20.10 L10.37,20.06 L9.25,19.84 L8.65,19.65 L8.49,19.56 L8.21,19.49 L7.06,18.89 L" +
                "5.95,18.10 L4.94,17.08 L4.24,16.13 L3.63,15.02 L3.22,13.94 L3.19,13.65 L3.03,13.17 L3.00,12.67 L2.94,12.44 L2." +
                "87,11.43 L3.03,9.84 L3.19,9.40 L3.25,8.98 L3.38,8.76 L3.44,8.48 L3.76,7.84 L3.83,7.62 L4.21,6.95 L4.81,6.10 L5" +
                ".51,5.33 L6.11,4.79 L6.62,4.41 L7.51,3.87 L8.33,3.49 L8.62,3.43 L8.84,3.30 L9.32,3.21 L9.63,3.08 L10.24,3.02 L" +
                "10.59,2.92 L11.63,2.89 L11.92,2.76 L12.14,2.54 L12.24,2.29 L12.24,2.00 L12.11,1.71 L11.79,1.46 L11.70,1.43 Z",
                evenOdd = true,
            )
        }
    }

    /** Eraser: a tilted eraser in two halves with a line under it. */
    val Eraser: ImageVector by lazy {
        icon("Eraser") {
            fillPath(
                "M13.22,20.92 L13.22,21.14 L13.32,21.43 L13.54,21.65 L13.92,21.78 L20.87,21.78 L21.25,21.62 L21.44,21.40 L21.54" +
                ",21.17 L21.54,20.86 L21.41,20.60 L21.22,20.41 L21.10,20.35 L20.75,20.29 L13.98,20.29 L13.54,20.41 L13.32,20.63" +
                " Z M6.49,10.10 L6.05,10.32 L2.84,13.56 L2.43,14.25 L2.40,14.48 L2.27,14.83 L2.24,15.05 L2.27,15.94 L2.43,16.44" +
                " L2.62,16.83 L2.97,17.30 L6.71,21.05 L7.29,21.43 L7.44,21.46 L7.76,21.62 L8.37,21.71 L8.78,21.71 L9.41,21.62 L" +
                "9.92,21.43 L10.08,21.30 L10.30,21.21 L10.68,20.89 L13.60,17.97 L13.83,17.59 L13.89,17.27 L13.86,17.05 L13.67,1" +
                "6.63 L7.41,10.38 L6.94,10.10 Z M15.54,2.22 L14.65,2.29 L14.08,2.51 L13.54,2.86 L8.33,8.06 L8.14,8.44 L8.14,8.8" +
                "9 L8.33,9.24 L14.62,15.52 L15.00,15.78 L15.29,15.84 L15.73,15.75 L15.98,15.59 L21.03,10.54 L21.35,10.13 L21.57" +
                ",9.71 L21.76,9.05 L21.76,8.16 L21.57,7.46 L21.35,7.05 L20.87,6.48 L17.22,2.86 L16.56,2.44 L16.11,2.29 Z",
                evenOdd = true,
            )
        }
    }

    /** Cancel: a filled circle with an X cut out of it. */
    val CancelCircle: ImageVector by lazy {
        icon("CancelCircle") {
            fillPath(
                "M11.67,2.22 L11.63,2.25 L10.65,2.29 L10.02,2.44 L9.67,2.48 L9.25,2.63 L8.94,2.70 L8.78,2.79 L8.49,2.86 L8.21,3" +
                ".02 L8.05,3.05 L7.29,3.43 L7.19,3.52 L6.43,3.97 L5.76,4.48 L4.71,5.49 L4.14,6.19 L3.79,6.70 L3.41,7.33 L2.81,8" +
                ".63 L2.43,9.90 L2.40,10.32 L2.27,10.89 L2.24,12.79 L2.30,13.30 L2.40,13.65 L2.43,14.06 L2.56,14.41 L2.62,14.79" +
                " L2.75,15.05 L2.78,15.24 L2.94,15.56 L3.00,15.81 L3.41,16.63 L3.95,17.52 L4.46,18.19 L4.94,18.73 L5.60,19.37 L" +
                "6.56,20.10 L6.71,20.16 L7.13,20.44 L8.24,21.02 L8.49,21.08 L8.81,21.24 L9.03,21.27 L9.38,21.43 L9.70,21.46 L10" +
                ".21,21.62 L10.75,21.65 L11.25,21.75 L12.24,21.78 L13.95,21.59 L14.17,21.49 L14.59,21.43 L15.76,21.02 L16.33,20" +
                ".70 L16.49,20.67 L17.67,19.94 L18.43,19.33 L19.35,18.41 L20.05,17.52 L20.27,17.11 L20.43,16.92 L21.00,15.81 L2" +
                "1.06,15.56 L21.16,15.43 L21.25,15.05 L21.35,14.89 L21.44,14.41 L21.57,14.06 L21.60,13.65 L21.73,13.11 L21.76,1" +
                "1.17 L21.70,10.67 L21.60,10.32 L21.57,9.90 L21.41,9.46 L21.38,9.21 L21.03,8.25 L20.59,7.33 L20.21,6.70 L19.63," +
                "5.90 L19.29,5.49 L18.52,4.73 L17.57,3.97 L16.81,3.52 L16.71,3.43 L15.95,3.05 L15.79,3.02 L15.51,2.86 L15.22,2." +
                "79 L15.00,2.67 L14.75,2.63 L14.33,2.48 L13.98,2.44 L13.35,2.29 Z M8.75,8.70 L9.03,8.51 L9.22,8.48 L9.57,8.57 L" +
                "11.95,10.89 L12.11,10.86 L14.43,8.57 L14.75,8.48 L14.97,8.51 L15.32,8.76 L15.51,9.14 L15.51,9.33 L15.35,9.65 L" +
                "13.10,11.94 L13.10,12.06 L15.35,14.32 L15.48,14.54 L15.51,14.83 L15.35,15.17 L15.16,15.37 L14.94,15.46 L14.59," +
                "15.46 L14.37,15.37 L12.05,13.08 L11.95,13.08 L11.86,13.14 L9.63,15.37 L9.41,15.46 L9.06,15.46 L8.84,15.37 L8.6" +
                "5,15.17 L8.49,14.83 L8.52,14.54 L8.65,14.32 L10.90,12.06 L10.90,11.94 L10.84,11.84 L8.59,9.56 L8.49,9.33 L8.52" +
                ",9.02 Z",
                evenOdd = true,
            )
        }
    }

    /** Paste: a sheet with wavy edges and two lines cut out of it. */
    val PasteWavy: ImageVector by lazy {
        icon("PasteWavy") {
            fillPath(
                "M4.41,3.62 L4.22,3.81 L4.06,4.13 L4.03,4.35 L3.87,4.79 L3.84,5.27 L3.75,5.75 L3.71,6.79 L3.68,6.83 L3.68,17.05" +
                " L3.71,17.08 L3.71,17.90 L3.87,19.17 L4.10,19.94 L4.22,20.16 L4.54,20.44 L4.70,20.51 L5.27,20.54 L5.59,20.48 L" +
                "5.97,20.29 L6.32,20.03 L7.14,19.24 L7.59,18.98 L7.90,18.92 L8.60,18.95 L8.83,19.02 L9.14,19.21 L9.59,19.65 L10" +
                ".38,20.73 L10.92,21.33 L11.33,21.62 L11.94,21.78 L12.10,21.78 L12.60,21.65 L13.05,21.37 L13.49,20.89 L14.44,19" +
                ".62 L14.86,19.21 L15.40,18.95 L16.10,18.92 L16.41,18.98 L16.86,19.24 L17.78,20.10 L18.44,20.48 L19.02,20.57 L1" +
                "9.43,20.48 L19.68,20.29 L19.94,19.87 L20.16,19.08 L20.29,17.78 L20.29,16.92 L20.32,16.89 L20.32,7.14 L20.29,7." +
                "11 L20.29,6.19 L20.16,4.89 L20.03,4.54 L19.97,4.19 L19.78,3.81 L19.56,3.59 L19.33,3.46 L18.67,3.43 L18.25,3.59" +
                " L17.87,3.81 L16.86,4.73 L16.57,4.92 L16.06,5.08 L15.46,5.05 L14.98,4.86 L14.54,4.48 L13.49,3.08 L13.11,2.67 L" +
                "12.57,2.32 L12.13,2.22 L11.52,2.29 L11.14,2.48 L10.89,2.67 L10.51,3.08 L9.75,4.13 L9.24,4.70 L8.83,4.95 L8.38," +
                "5.08 L7.94,5.08 L7.37,4.89 L7.14,4.73 L6.35,3.97 L5.94,3.68 L5.33,3.43 L4.76,3.43 Z M7.84,13.59 L7.94,13.37 L8" +
                ".16,13.11 L8.48,12.98 L14.54,12.98 L14.86,13.11 L15.05,13.30 L15.14,13.56 L15.14,13.87 L15.05,14.10 L14.73,14." +
                "38 L14.57,14.44 L8.44,14.44 L8.29,14.38 L8.03,14.19 L7.84,13.81 Z M7.84,10.16 L7.94,9.94 L8.16,9.68 L8.44,9.56" +
                " L8.70,9.52 L8.92,9.56 L9.05,9.52 L9.68,9.56 L9.71,9.52 L16.29,9.52 L16.54,9.56 L16.83,9.68 L16.98,9.84 L17.11" +
                ",10.06 L17.14,10.38 L17.02,10.67 L16.83,10.86 L16.51,11.02 L8.48,11.02 L8.16,10.86 L7.97,10.67 L7.84,10.38 Z",
                evenOdd = true,
            )
        }
    }

    /** Cut: scissors. */
    val Cut: ImageVector by lazy {
        icon("Cut") {
            fillPath(
                "M5.62,3.43 L5.49,3.56 L5.30,3.87 L5.27,4.38 L5.37,4.67 L10.63,10.95 L10.67,11.17 L9.02,13.14 L8.76,13.33 L8.16" +
                ",13.11 L7.78,13.08 L7.59,13.02 L7.02,12.98 L6.13,13.11 L5.59,13.30 L4.95,13.65 L4.51,14.00 L4.16,14.35 L3.78,1" +
                "4.89 L3.40,15.68 L3.21,16.60 L3.24,17.43 L3.40,18.13 L3.65,18.70 L4.06,19.33 L4.41,19.71 L4.83,20.06 L5.40,20." +
                "41 L5.94,20.63 L6.70,20.79 L7.56,20.79 L8.32,20.63 L9.14,20.25 L9.59,19.94 L10.00,19.56 L10.51,18.86 L10.89,18" +
                ".03 L11.02,17.43 L11.05,16.60 L10.92,15.84 L10.79,15.59 L10.73,15.33 L10.38,14.76 L10.38,14.57 L11.94,12.70 L1" +
                "2.06,12.70 L13.65,14.57 L13.65,14.76 L13.52,14.92 L13.30,15.37 L13.11,15.87 L12.98,16.67 L12.98,17.11 L13.11,1" +
                "7.94 L13.30,18.48 L13.71,19.17 L14.19,19.71 L14.89,20.25 L15.24,20.44 L15.40,20.48 L15.71,20.63 L16.48,20.79 L" +
                "17.33,20.79 L18.10,20.63 L18.95,20.22 L19.43,19.87 L20.06,19.17 L20.44,18.54 L20.48,18.38 L20.63,18.06 L20.79," +
                "17.30 L20.79,16.51 L20.63,15.71 L20.41,15.17 L20.06,14.60 L19.56,14.03 L19.08,13.65 L18.44,13.30 L18.19,13.24 " +
                "L18.03,13.14 L17.33,13.02 L16.79,12.98 L15.87,13.11 L15.33,13.33 L15.17,13.30 L13.43,11.27 L13.37,11.14 L13.37" +
                ",11.02 L18.54,4.86 L18.76,4.41 L18.76,4.00 L18.57,3.59 L18.38,3.40 L18.13,3.27 L17.87,3.21 L17.56,3.24 L17.17," +
                "3.43 L12.92,8.44 L12.16,9.40 L12.06,9.46 L11.94,9.46 L7.68,4.38 L6.79,3.40 L6.44,3.24 L6.13,3.21 L5.97,3.24 Z " +
                "M16.54,14.95 L17.27,14.95 L17.81,15.17 L18.10,15.37 L18.41,15.68 L18.57,15.90 L18.79,16.41 L18.83,17.27 L18.79" +
                ",17.43 L18.57,17.87 L18.16,18.38 L17.90,18.57 L17.43,18.79 L16.57,18.83 L16.29,18.76 L15.94,18.60 L15.33,18.06" +
                " L15.14,17.78 L14.95,17.27 L14.95,16.51 L15.24,15.87 L15.68,15.37 L16.03,15.14 Z M6.76,14.95 L7.49,14.95 L8.00" +
                ",15.14 L8.35,15.37 L8.67,15.71 L8.83,15.97 L9.02,16.57 L9.05,16.83 L9.02,17.14 L8.89,17.62 L8.67,18.00 L8.25,1" +
                "8.41 L8.03,18.57 L7.43,18.79 L6.73,18.79 L6.29,18.63 L5.90,18.41 L5.46,17.90 L5.27,17.52 L5.21,17.27 L5.24,16." +
                "35 L5.46,15.90 L5.62,15.68 L5.97,15.33 L6.25,15.14 Z",
                evenOdd = true,
            )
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

    /** Chevron arrows (direction keys), all traced from the same picture. */
    val ChevronUp: ImageVector by lazy {
        icon("ChevronUp") {
            fillPath(
                "M3.54,15.32 L3.57,15.73 L3.83,16.05 L4.24,16.21 L4.46,16.17 L4.71,16.05 L11.32,9.48 L11.73,9.29 L12.14,9.25 L1" +
                "2.46,9.35 L12.68,9.48 L19.19,15.98 L19.54,16.17 L19.73,16.21 L19.92,16.17 L20.17,16.05 L20.43,15.73 L20.46,15." +
                "32 L20.33,15.03 L13.67,8.37 L13.25,8.08 L12.90,7.92 L12.30,7.79 L11.70,7.79 L11.10,7.92 L10.65,8.14 L10.33,8.3" +
                "7 L3.67,15.03 Z",
                evenOdd = true,
            )
        }
    }

    /** Chevron down. */
    val ChevronDown: ImageVector by lazy {
        icon("ChevronDown") {
            fillPath(
                "M20.46,8.68 L20.43,8.27 L20.17,7.95 L19.76,7.79 L19.54,7.83 L19.29,7.95 L12.68,14.52 L12.27,14.71 L11.86,14.75" +
                " L11.54,14.65 L11.32,14.52 L4.81,8.02 L4.46,7.83 L4.27,7.79 L4.08,7.83 L3.83,7.95 L3.57,8.27 L3.54,8.68 L3.67," +
                "8.97 L10.33,15.63 L10.75,15.92 L11.10,16.08 L11.70,16.21 L12.30,16.21 L12.90,16.08 L13.35,15.86 L13.67,15.63 L" +
                "20.33,8.97 Z",
                evenOdd = true,
            )
        }
    }

    /** Chevron left (mirrored in right-to-left layouts). */
    val ChevronLeft: ImageVector by lazy {
        icon("ChevronLeft", autoMirror = true) {
            fillPath(
                "M15.32,20.46 L15.73,20.43 L16.05,20.17 L16.21,19.76 L16.17,19.54 L16.05,19.29 L9.48,12.68 L9.29,12.27 L9.25,11" +
                ".86 L9.35,11.54 L9.48,11.32 L15.98,4.81 L16.17,4.46 L16.21,4.27 L16.17,4.08 L16.05,3.83 L15.73,3.57 L15.32,3.5" +
                "4 L15.03,3.67 L8.37,10.33 L8.08,10.75 L7.92,11.10 L7.79,11.70 L7.79,12.30 L7.92,12.90 L8.14,13.35 L8.37,13.67 " +
                "L15.03,20.33 Z",
                evenOdd = true,
            )
        }
    }

    /** Chevron right (mirrored in right-to-left layouts). */
    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight", autoMirror = true) {
            fillPath(
                "M8.68,3.54 L8.27,3.57 L7.95,3.83 L7.79,4.24 L7.83,4.46 L7.95,4.71 L14.52,11.32 L14.71,11.73 L14.75,12.14 L14.6" +
                "5,12.46 L14.52,12.68 L8.02,19.19 L7.83,19.54 L7.79,19.73 L7.83,19.92 L7.95,20.17 L8.27,20.43 L8.68,20.46 L8.97" +
                ",20.33 L15.63,13.67 L15.92,13.25 L16.08,12.90 L16.21,12.30 L16.21,11.70 L16.08,11.10 L15.86,10.65 L15.63,10.33" +
                " L8.97,3.67 Z",
                evenOdd = true,
            )
        }
    }

    /** Undo: a filled rounded square with a curved arrow (pointing left) cut out of it. */
    val Undo: ImageVector by lazy {
        icon("Undo", autoMirror = true) {
            fillPath(
                "M3.90,3.44 L3.46,3.89 L3.14,4.30 L2.92,4.65 L2.70,5.10 L2.67,5.25 L2.57,5.38 L2.51,5.70 L2.35,6.08 L2.16,7.41 " +
                "L2.16,16.62 L2.19,16.94 L2.32,17.51 L2.35,17.89 L2.51,18.27 L2.57,18.59 L2.67,18.71 L2.73,18.97 L2.92,19.32 L3" +
                ".46,20.08 L4.13,20.71 L4.76,21.13 L5.14,21.32 L5.40,21.38 L5.65,21.51 L6.35,21.70 L7.30,21.83 L7.87,21.83 L7.9" +
                "0,21.86 L15.46,21.86 L15.49,21.83 L16.13,21.86 L16.16,21.83 L16.73,21.83 L17.84,21.67 L18.89,21.32 L19.59,20.9" +
                "4 L20.22,20.43 L20.63,19.98 L20.89,19.63 L21.30,18.90 L21.65,17.92 L21.84,16.75 L21.84,7.16 L21.75,6.75 L21.68" +
                ",6.11 L21.52,5.70 L21.46,5.38 L21.37,5.25 L21.30,5.00 L21.14,4.78 L21.11,4.65 L20.57,3.89 L19.94,3.29 L19.49,2" +
                ".97 L19.02,2.71 L18.10,2.37 L17.78,2.33 L17.37,2.21 L16.73,2.14 L7.37,2.14 L7.33,2.17 L6.89,2.17 L6.25,2.33 L5" +
                ".94,2.37 L5.75,2.46 L5.37,2.56 L4.54,2.97 Z M6.48,9.32 L8.10,7.67 L8.48,7.44 L8.83,7.44 L8.98,7.51 L9.27,7.76 " +
                "L9.37,7.92 L9.40,8.11 L9.37,8.40 L9.30,8.52 L8.98,8.84 L8.98,8.94 L9.05,9.00 L14.19,9.00 L15.05,9.16 L15.49,9." +
                "35 L16.13,9.73 L16.79,10.37 L17.14,10.84 L17.37,11.25 L17.43,11.51 L17.52,11.67 L17.65,12.40 L17.65,13.16 L17." +
                "56,13.79 L17.37,14.30 L16.95,15.00 L16.29,15.70 L15.52,16.21 L14.95,16.43 L14.10,16.56 L9.02,16.56 L8.67,16.43" +
                " L8.41,16.17 L8.35,16.02 L8.35,15.60 L8.41,15.44 L8.63,15.22 L8.95,15.06 L14.16,15.06 L14.44,15.03 L14.98,14.8" +
                "1 L15.24,14.65 L15.59,14.33 L15.97,13.79 L16.16,13.25 L16.19,12.94 L16.16,12.27 L16.00,11.83 L15.78,11.44 L15." +
                "24,10.90 L14.63,10.59 L14.00,10.49 L9.11,10.49 L9.05,10.62 L9.21,10.78 L9.37,11.03 L9.40,11.22 L9.37,11.51 L9." +
                "24,11.70 L9.02,11.89 L8.70,11.98 L8.44,11.95 L8.22,11.86 L8.06,11.73 L6.48,10.11 L6.38,9.86 L6.38,9.54 Z",
                evenOdd = true,
            )
        }
    }

    /** Redo: a filled rounded square with a curved arrow (pointing right) cut out of it. */
    val Redo: ImageVector by lazy {
        icon("Redo", autoMirror = true) {
            fillPath(
                "M3.95,3.52 L3.35,4.16 L2.81,5.02 L2.43,6.06 L2.24,7.17 L2.24,16.79 L2.46,18.03 L2.56,18.19 L2.59,18.41 L2.78,1" +
                "8.79 L2.81,18.95 L3.16,19.56 L3.76,20.29 L4.52,20.89 L5.16,21.24 L5.41,21.30 L5.63,21.43 L6.52,21.65 L7.76,21." +
                "78 L16.27,21.78 L16.30,21.75 L16.75,21.75 L17.22,21.65 L17.67,21.62 L18.02,21.49 L18.37,21.43 L19.25,21.02 L20" +
                ".02,20.48 L20.62,19.84 L21.00,19.27 L21.22,18.83 L21.57,17.81 L21.73,16.86 L21.73,16.41 L21.76,16.38 L21.76,7." +
                "59 L21.73,7.56 L21.73,7.08 L21.60,6.51 L21.57,6.10 L21.41,5.68 L21.38,5.46 L21.25,5.27 L21.19,5.02 L21.06,4.86" +
                " L21.00,4.67 L20.46,3.94 L20.05,3.52 L19.51,3.11 L18.59,2.63 L17.32,2.29 L16.30,2.25 L16.27,2.22 L7.70,2.22 L7" +
                ".67,2.25 L6.68,2.29 L6.14,2.44 L5.86,2.48 L5.60,2.60 L5.41,2.63 L4.59,3.05 Z M17.54,9.43 L17.60,9.59 L17.60,9." +
                "90 L17.44,10.19 L15.79,11.84 L15.57,11.97 L15.13,11.97 L15.00,11.90 L14.75,11.68 L14.62,11.43 L14.62,11.11 L14" +
                ".75,10.86 L14.94,10.63 L14.94,10.54 L14.84,10.48 L10.14,10.48 L10.11,10.51 L9.79,10.51 L9.22,10.67 L8.68,11.02" +
                " L8.33,11.37 L7.98,11.97 L7.86,12.73 L7.92,13.33 L7.98,13.56 L8.14,13.90 L8.43,14.29 L8.94,14.73 L9.38,14.95 L" +
                "9.95,15.05 L14.97,15.05 L15.38,15.21 L15.51,15.33 L15.67,15.75 L15.63,15.97 L15.54,16.19 L15.19,16.48 L14.97,1" +
                "6.54 L10.02,16.54 L9.06,16.38 L8.43,16.13 L7.86,15.75 L7.16,15.05 L6.78,14.48 L6.56,13.94 L6.40,13.17 L6.40,12" +
                ".38 L6.59,11.52 L6.97,10.76 L7.32,10.32 L8.02,9.68 L8.68,9.30 L9.29,9.11 L9.67,9.05 L14.97,9.05 L15.03,9.02 L1" +
                "5.00,8.89 L14.65,8.44 L14.62,8.06 L14.71,7.84 L14.97,7.59 L15.10,7.52 L15.44,7.49 L15.70,7.56 L15.83,7.65 L17." +
                "41,9.24 Z",
                evenOdd = true,
            )
        }
    }

    /** Cards: a filled bank card split in two, with two dashes cut out of the lower half. */
    val Cards: ImageVector by lazy {
        icon("Cards") {
            fillPath(
                "M2.24,11.22 L2.24,16.87 L2.43,17.70 L2.81,18.49 L3.22,19.03 L3.57,19.38 L4.27,19.89 L4.71,20.11 L5.16,20.27 L5" +
                ".98,20.40 L18.02,20.40 L18.52,20.33 L19.29,20.11 L19.73,19.89 L20.27,19.51 L20.62,19.19 L21.00,18.75 L21.38,18" +
                ".14 L21.44,17.92 L21.57,17.70 L21.76,16.87 L21.76,11.22 L21.54,10.75 L21.32,10.52 L20.87,10.30 L3.67,10.30 L3." +
                "57,10.27 L3.54,10.30 L3.13,10.30 L2.78,10.46 L2.46,10.75 Z M9.79,16.27 L9.86,16.11 L10.08,15.83 L10.24,15.73 L" +
                "10.49,15.67 L14.49,15.67 L14.75,15.73 L14.94,15.86 L15.16,16.17 L15.19,16.43 L15.10,16.75 L14.84,17.00 L14.62," +
                "17.13 L10.37,17.13 L9.98,16.87 L9.79,16.52 Z M5.41,16.24 L5.51,16.05 L5.73,15.79 L6.08,15.67 L8.14,15.67 L8.49" +
                ",15.79 L8.68,15.98 L8.81,16.27 L8.81,16.56 L8.68,16.81 L8.40,17.06 L8.24,17.13 L5.98,17.13 L5.70,16.97 L5.44,1" +
                "6.65 Z M2.24,7.13 L2.24,7.92 L2.40,8.27 L2.78,8.65 L3.35,8.84 L20.65,8.84 L21.10,8.71 L21.35,8.56 L21.60,8.27 " +
                "L21.76,7.92 L21.76,7.13 L21.60,6.43 L21.32,5.76 L20.81,5.03 L20.14,4.40 L19.60,4.05 L19.32,3.95 L19.19,3.86 L1" +
                "8.87,3.79 L18.65,3.70 L17.95,3.60 L6.05,3.60 L5.48,3.67 L4.81,3.86 L4.40,4.05 L3.89,4.37 L3.35,4.84 L2.84,5.48" +
                " L2.59,5.92 L2.56,6.08 L2.43,6.30 Z",
                evenOdd = true,
            )
        }
    }

    /** Wallet: a rounded wallet with a slot and a side clasp, traced from the picture Khaled sent (2027-01-02). */
    val Wallet: ImageVector by lazy {
        icon("Wallet") {
            fillPath(
                "M15.86,11.20 L15.77,11.54 L15.77,12.31 L16.15,13.04 L16.49,13.38 L17.07,13.71 L17.46,13.81 L21.42,13.81 L21.66" +
                ",13.71 L21.95,13.38 L22.00,13.23 L22.00,10.43 L21.81,10.09 L21.61,9.95 L21.32,9.85 L17.60,9.85 L16.93,10.04 L1" +
                "6.54,10.29 L16.15,10.67 Z M17.22,11.49 L17.60,11.11 L17.75,11.06 L18.47,11.06 L18.67,11.15 L18.91,11.40 L19.00" +
                ",11.64 L19.00,11.93 L18.86,12.22 L18.47,12.51 L17.75,12.51 L17.46,12.36 L17.22,12.07 L17.17,11.93 Z M3.26,4.63" +
                " L2.82,5.21 L2.53,5.74 L2.24,6.52 L2.05,7.53 L2.05,8.69 L2.00,8.74 L2.00,14.49 L2.05,14.54 L2.05,15.07 L2.00,1" +
                "5.12 L2.00,15.36 L2.05,15.41 L2.10,16.81 L2.43,18.01 L2.87,18.84 L3.16,19.22 L3.79,19.85 L4.27,20.19 L5.04,20." +
                "57 L5.86,20.82 L6.35,20.91 L6.78,20.91 L6.83,20.96 L17.22,20.96 L17.27,20.91 L17.70,20.91 L18.18,20.82 L19.10," +
                "20.53 L20.12,19.95 L20.84,19.27 L21.42,18.40 L21.81,17.39 L21.95,16.66 L21.95,16.37 L22.00,16.32 L22.00,15.50 " +
                "L21.86,15.36 L17.75,15.36 L17.70,15.31 L17.27,15.31 L16.59,15.16 L15.67,14.68 L15.04,14.10 L14.66,13.57 L14.32" +
                ",12.80 L14.27,12.27 L14.22,12.22 L14.27,11.15 L14.56,10.33 L14.95,9.75 L15.48,9.22 L16.11,8.79 L16.20,8.79 L16" +
                ".54,8.59 L17.41,8.40 L21.61,8.40 L21.86,8.35 L22.00,8.21 L22.00,7.68 L21.95,7.63 L21.95,7.34 L21.81,6.61 L21.4" +
                "7,5.70 L20.94,4.83 L20.21,4.10 L19.73,3.76 L19.05,3.43 L18.47,3.23 L17.51,3.04 L6.59,3.04 L6.54,3.09 L6.20,3.0" +
                "9 L5.96,3.18 L5.77,3.18 L5.00,3.43 L3.88,4.05 Z M6.01,7.43 L6.30,7.05 L6.59,6.90 L6.98,6.90 L7.02,6.86 L12.24," +
                "6.86 L12.29,6.90 L12.58,6.90 L12.87,7.05 L13.01,7.19 L13.16,7.48 L13.16,7.77 L13.01,8.06 L12.82,8.26 L12.39,8." +
                "40 L6.83,8.40 L6.59,8.35 L6.20,8.11 L6.01,7.82 Z",
                evenOdd = true,
            )
        }
    }

    /** Clear clipboard: a bin with a wide lid and two dashes cut out of its body. */
    val ClearClipboard: ImageVector by lazy {
        icon("ClearClipboard") {
            fillPath(
                "M4.97,8.19 L4.75,8.48 L4.65,8.73 L4.62,9.43 L4.68,9.90 L4.75,11.81 L4.87,13.11 L4.94,15.05 L5.06,16.32 L5.16,1" +
                "8.67 L5.29,19.84 L5.44,20.35 L5.48,20.60 L5.63,20.92 L5.67,21.11 L5.89,21.56 L6.02,21.71 L6.30,21.97 L6.65,22." +
                "16 L7.03,22.25 L7.22,22.35 L8.21,22.48 L9.13,22.48 L9.16,22.51 L9.38,22.48 L14.81,22.48 L14.84,22.51 L15.83,22" +
                ".48 L16.11,22.41 L16.65,22.38 L16.97,22.25 L17.19,22.22 L17.70,21.97 L17.86,21.84 L18.11,21.56 L18.46,20.76 L1" +
                "8.71,19.84 L18.75,19.33 L18.81,19.05 L18.87,17.75 L18.90,17.71 L18.94,16.32 L18.97,16.29 L18.97,15.87 L19.00,1" +
                "5.84 L19.06,14.54 L19.10,14.51 L19.13,13.11 L19.16,13.08 L19.16,12.67 L19.29,11.37 L19.32,9.90 L19.38,9.46 L19" +
                ".38,8.86 L19.29,8.54 L19.10,8.25 L18.81,8.00 L18.33,7.84 L5.67,7.84 L5.35,7.94 Z M9.63,16.76 L9.83,16.38 L10.2" +
                "1,16.13 L13.79,16.13 L14.17,16.38 L14.33,16.67 L14.37,16.95 L14.24,17.24 L14.08,17.43 L13.70,17.59 L10.30,17.5" +
                "9 L10.02,17.49 L9.83,17.33 L9.67,17.05 Z M8.81,12.95 L8.87,12.67 L9.03,12.48 L9.22,12.32 L9.44,12.25 L14.56,12" +
                ".25 L14.78,12.32 L14.97,12.48 L15.13,12.67 L15.19,12.98 L15.16,13.21 L15.06,13.37 L14.75,13.65 L14.49,13.71 L9" +
                ".51,13.71 L9.25,13.65 L8.94,13.37 L8.84,13.21 Z M2.46,6.10 L2.59,6.51 L2.81,6.73 L3.06,6.83 L4.27,6.76 L5.35,6" +
                ".60 L6.40,6.57 L7.51,6.44 L8.84,6.41 L8.87,6.38 L10.56,6.38 L10.59,6.35 L15.22,6.41 L15.25,6.44 L15.76,6.44 L1" +
                "5.79,6.48 L16.68,6.51 L17.16,6.57 L18.17,6.60 L19.44,6.76 L20.90,6.83 L21.19,6.73 L21.41,6.51 L21.54,6.10 L21." +
                "38,5.68 L21.19,5.49 L20.90,5.37 L19.67,5.30 L18.46,5.14 L17.22,5.11 L16.17,4.98 L16.08,4.86 L16.05,4.41 L15.89" +
                ",3.75 L15.86,3.40 L15.63,2.76 L15.32,2.16 L15.03,1.87 L14.75,1.71 L14.27,1.56 L13.73,1.49 L10.24,1.49 L9.70,1." +
                "56 L9.19,1.71 L8.71,2.06 L8.52,2.35 L8.33,2.76 L8.14,3.30 L8.11,3.62 L7.95,4.25 L7.92,4.76 L7.79,4.95 L7.19,5." +
                "05 L5.44,5.14 L4.24,5.30 L3.10,5.37 L2.81,5.49 L2.62,5.68 Z",
                evenOdd = true,
            )
        }
    }

    /** Key (passkeys): a key with a round head, traced from the picture Khaled sent. */
    val Key: ImageVector by lazy {
        icon("Key") {
            fillPath(
                "M19.52,4.21 L19.02,3.76 L18.35,3.29 L17.08,2.65 L16.41,2.43 L15.30,2.21 L13.81,2.17 L13.08,2.27 L12.25,2.46 L1" +
                "1.52,2.71 L10.86,3.03 L10.10,3.51 L9.68,3.83 L8.76,4.71 L8.03,5.70 L7.62,6.46 L7.27,7.38 L7.08,8.11 L6.95,8.97" +
                " L6.92,9.86 L7.08,11.16 L7.21,11.54 L7.21,11.79 L7.14,11.92 L2.60,16.49 L2.29,17.00 L2.16,17.41 L2.16,17.98 L2" +
                ".29,18.62 L2.32,19.13 L2.48,20.14 L2.70,20.68 L3.08,21.13 L3.30,21.29 L3.84,21.51 L4.06,21.51 L5.17,21.70 L5.6" +
                "8,21.73 L6.13,21.83 L6.41,21.83 L7.02,21.67 L7.37,21.48 L8.32,20.56 L8.48,20.21 L8.35,19.86 L6.38,17.86 L6.25," +
                "17.63 L6.22,17.32 L6.29,17.10 L6.67,16.71 L7.02,16.65 L7.37,16.78 L9.43,18.81 L9.65,18.90 L9.87,18.90 L10.16,1" +
                "8.75 L12.16,16.78 L12.32,16.75 L13.02,16.94 L13.27,16.94 L13.81,17.03 L15.05,17.03 L15.97,16.90 L17.17,16.52 L" +
                "17.90,16.17 L18.86,15.57 L19.81,14.71 L20.29,14.17 L20.67,13.63 L21.27,12.46 L21.62,11.41 L21.78,10.59 L21.84," +
                "9.38 L21.81,9.35 L21.81,8.84 L21.65,7.95 L21.40,7.10 L21.11,6.40 L20.54,5.38 L20.13,4.84 Z M14.25,7.06 L14.63," +
                "7.06 L15.24,7.19 L15.65,7.38 L15.94,7.57 L16.35,7.98 L16.67,8.46 L16.83,8.90 L16.89,9.25 L16.89,9.79 L16.76,10" +
                ".40 L16.54,10.84 L16.35,11.10 L16.00,11.44 L15.68,11.67 L15.17,11.89 L14.67,11.98 L14.25,11.98 L13.71,11.89 L1" +
                "3.21,11.67 L12.86,11.41 L12.41,10.94 L12.19,10.56 L12.03,10.02 L11.97,9.54 L12.00,9.19 L12.13,8.68 L12.35,8.24" +
                " L12.54,7.98 L12.92,7.60 L13.24,7.38 L13.68,7.19 Z",
                evenOdd = true,
            )
        }
    }

    /** Brush inside a rounded square (custom themes), traced from the picture Khaled sent. */
    val Brush: ImageVector by lazy {
        icon("Brush") {
            fillPath(
                "M21.33,2.36 L21.12,2.21 L20.70,2.03 L20.55,2.00 L19.79,2.03 L18.97,2.36 L17.95,2.88 L16.19,3.94 L14.71,4.97 L1" +
                "3.59,5.84 L12.02,7.23 L10.90,8.41 L9.47,10.23 L9.17,10.56 L9.02,10.65 L8.66,10.71 L8.02,10.96 L7.48,11.29 L6.9" +
                "0,11.80 L6.39,12.53 L6.21,12.92 L5.99,13.74 L5.96,14.34 L5.87,14.80 L5.81,15.77 L5.78,15.80 L5.78,16.22 L5.84," +
                "16.61 L6.08,17.16 L6.54,17.70 L6.87,17.95 L7.17,18.10 L7.69,18.25 L8.63,18.25 L9.66,18.10 L10.23,18.07 L11.02," +
                "17.85 L11.47,17.64 L12.14,17.19 L12.59,16.74 L12.92,16.25 L13.16,15.77 L13.32,15.34 L13.38,14.92 L13.44,14.80 " +
                "L13.65,14.59 L14.07,14.28 L15.95,12.74 L17.16,11.53 L18.10,10.44 L19.07,9.20 L19.79,8.17 L20.58,6.93 L21.12,5." +
                "99 L21.55,5.15 L21.85,4.45 L22.00,3.91 L22.00,3.51 L21.88,3.09 L21.70,2.76 Z M10.93,12.35 L11.23,12.59 L11.56," +
                "12.95 L11.95,13.71 L11.95,14.07 L12.02,14.47 L11.98,14.92 L11.71,15.52 L11.50,15.83 L11.14,16.19 L10.71,16.46 " +
                "L10.05,16.67 L8.90,16.77 L8.20,16.89 L7.81,16.86 L7.51,16.67 L7.36,16.52 L7.20,16.28 L7.17,15.62 L7.42,13.68 L" +
                "7.54,13.35 L7.81,12.89 L8.11,12.59 L8.51,12.32 L8.81,12.17 L9.35,12.02 L9.62,11.98 L9.99,12.02 L10.11,12.08 L1" +
                "0.59,12.17 L10.74,12.29 Z M12.23,9.17 L12.59,9.17 L12.95,9.26 L13.38,9.44 L13.74,9.69 L14.19,10.11 L14.41,10.3" +
                "8 L14.68,10.87 L14.83,11.32 L14.86,11.71 L14.77,11.89 L13.44,12.98 L13.32,12.98 L13.23,12.89 L12.92,12.32 L12." +
                "50,11.77 L12.26,11.53 L11.65,11.08 L11.53,11.05 L11.32,10.90 L11.11,10.84 L10.99,10.68 L11.02,10.50 L11.56,9.8" +
                "1 L12.05,9.26 Z M20.40,3.42 L20.58,3.63 L20.58,3.85 L20.49,4.12 L19.97,5.18 L19.28,6.39 L18.55,7.51 L17.25,9.2" +
                "6 L16.22,10.44 L16.13,10.47 L16.04,10.44 L15.92,10.29 L15.68,9.78 L15.28,9.23 L14.80,8.75 L14.53,8.54 L14.04,8" +
                ".23 L13.56,8.02 L13.47,7.90 L13.53,7.75 L14.34,7.02 L15.22,6.33 L17.07,5.03 L18.37,4.24 L19.61,3.60 L20.15,3.3" +
                "9 Z M4.00,3.42 L3.42,4.00 L2.97,4.63 L2.64,5.30 L2.39,5.96 L2.33,6.33 L2.21,6.66 L2.15,7.26 L2.06,7.66 L2.03,8" +
                ".38 L2.00,8.41 L2.00,15.52 L2.03,15.56 L2.06,16.28 L2.18,16.89 L2.21,17.28 L2.57,18.52 L2.94,19.28 L3.48,20.03" +
                " L3.91,20.46 L4.36,20.82 L4.69,21.03 L5.81,21.55 L6.48,21.73 L7.26,21.88 L7.90,21.91 L8.23,21.97 L8.90,21.97 L" +
                "8.93,22.00 L15.07,22.00 L15.10,21.97 L15.77,21.97 L16.10,21.91 L16.74,21.88 L17.64,21.70 L18.64,21.36 L19.31,2" +
                "1.03 L20.09,20.46 L20.73,19.76 L21.03,19.31 L21.33,18.70 L21.67,17.73 L21.88,16.67 L21.91,16.07 L21.97,15.77 L" +
                "21.97,15.13 L22.00,15.10 L22.00,12.89 L21.94,12.65 L21.85,12.50 L21.70,12.35 L21.39,12.23 L21.18,12.23 L20.91," +
                "12.35 L20.70,12.56 L20.61,12.80 L20.58,13.07 L20.61,13.13 L20.61,13.80 L20.58,13.83 L20.61,14.71 L20.58,14.74 " +
                "L20.58,15.62 L20.55,15.65 L20.52,16.43 L20.34,17.37 L20.12,18.04 L19.85,18.58 L19.43,19.16 L18.85,19.67 L18.04" +
                ",20.12 L17.76,20.18 L17.49,20.31 L16.64,20.49 L16.13,20.55 L15.71,20.55 L15.68,20.58 L14.80,20.58 L14.77,20.61" +
                " L14.44,20.61 L14.41,20.58 L9.41,20.58 L9.23,20.61 L9.20,20.58 L7.87,20.55 L7.84,20.52 L7.51,20.52 L6.60,20.34" +
                " L6.11,20.15 L6.02,20.15 L5.51,19.91 L5.09,19.64 L4.48,19.07 L4.12,18.55 L3.72,17.61 L3.54,16.86 L3.39,15.56 L" +
                "3.39,8.41 L3.57,6.93 L3.75,6.24 L4.00,5.63 L4.33,5.09 L4.78,4.57 L5.30,4.18 L6.02,3.82 L6.72,3.60 L8.11,3.39 L" +
                "11.20,3.36 L11.50,3.21 L11.65,3.03 L11.74,2.82 L11.74,2.51 L11.65,2.30 L11.44,2.09 L11.23,2.00 L8.11,2.00 L8.0" +
                "8,2.03 L7.45,2.06 L6.96,2.18 L6.45,2.24 L5.42,2.57 L4.63,2.97 Z",
                evenOdd = true,
            )
        }
    }

    /** NewCircle: traced from the picture Khaled sent. */
    val NewCircle: ImageVector by lazy {
        icon("NewCircle") {
            fillPath(
                "M11.84,7.58 L11.60,7.70 L11.45,7.85 L11.33,8.09 L11.33,11.00 L11.27,11.21 L11.12,11.30 L8.06,11.33 L7.88,11.42" +
                " L7.67,11.66 L7.58,11.90 L7.58,12.07 L7.73,12.40 L7.97,12.61 L8.15,12.67 L11.18,12.70 L11.30,12.82 L11.33,12.9" +
                "4 L11.33,15.88 L11.45,16.12 L11.69,16.33 L11.87,16.39 L12.13,16.39 L12.40,16.27 L12.55,16.12 L12.64,15.97 L12." +
                "70,15.73 L12.73,12.79 L12.88,12.67 L15.85,12.67 L16.06,12.58 L16.27,12.40 L16.42,12.07 L16.42,11.90 L16.33,11." +
                "66 L16.15,11.45 L15.79,11.30 L12.85,11.30 L12.70,11.12 L12.67,8.06 L12.55,7.85 L12.31,7.64 L12.16,7.58 Z M11.2" +
                "1,2.00 L9.95,2.18 L9.11,2.39 L8.21,2.72 L7.46,3.08 L6.59,3.59 L5.72,4.22 L5.24,4.64 L4.37,5.54 L3.86,6.20 L3.2" +
                "9,7.10 L2.87,7.91 L2.57,8.63 L2.36,9.26 L2.30,9.65 L2.15,10.16 L2.00,11.39 L2.00,12.58 L2.15,13.81 L2.30,14.32" +
                " L2.36,14.71 L2.72,15.73 L3.20,16.72 L3.62,17.41 L4.22,18.25 L4.67,18.76 L5.57,19.63 L6.32,20.20 L7.19,20.74 L" +
                "8.09,21.19 L8.93,21.52 L10.43,21.88 L11.90,22.00 L12.70,21.97 L13.57,21.88 L14.56,21.67 L15.64,21.31 L16.81,20" +
                ".74 L17.68,20.20 L18.28,19.75 L18.82,19.27 L19.63,18.43 L20.29,17.56 L20.77,16.78 L21.31,15.67 L21.67,14.62 L2" +
                "1.88,13.63 L22.00,12.58 L22.00,11.36 L21.85,10.13 L21.70,9.62 L21.67,9.35 L21.31,8.30 L20.77,7.19 L20.23,6.32 " +
                "L19.63,5.54 L18.46,4.37 L17.68,3.77 L16.87,3.26 L15.85,2.75 L14.77,2.36 L14.05,2.18 L13.12,2.03 Z M11.15,3.41 " +
                "L12.88,3.41 L13.27,3.50 L13.69,3.53 L14.41,3.71 L15.16,3.98 L16.00,4.37 L16.75,4.82 L17.44,5.33 L18.04,5.87 L1" +
                "8.64,6.53 L19.18,7.25 L19.51,7.79 L19.93,8.63 L20.29,9.62 L20.47,10.34 L20.56,11.06 L20.56,12.91 L20.47,13.63 " +
                "L20.35,13.96 L20.29,14.35 L19.93,15.34 L19.51,16.18 L18.79,17.26 L18.16,17.98 L17.44,18.64 L16.84,19.09 L16.06" +
                ",19.57 L15.31,19.93 L14.59,20.20 L13.93,20.38 L13.12,20.53 L12.13,20.59 L11.21,20.56 L9.92,20.35 L9.23,20.14 L" +
                "8.42,19.81 L7.58,19.36 L6.74,18.79 L6.05,18.19 L5.48,17.59 L4.88,16.81 L4.49,16.18 L4.10,15.40 L3.74,14.44 L3." +
                "53,13.60 L3.44,12.88 L3.41,11.42 L3.53,10.37 L3.74,9.53 L4.10,8.57 L4.49,7.79 L4.88,7.16 L5.33,6.56 L5.81,6.02" +
                " L6.56,5.33 L7.07,4.94 L7.94,4.40 L8.69,4.04 L9.59,3.71 L10.31,3.53 Z",
                evenOdd = true,
            )
        }
    }

    /** ImportTray: traced from the picture Khaled sent. */
    val ImportTray: ImageVector by lazy {
        icon("ImportTray") {
            fillPath(
                "M3.08,11.09 L2.83,11.59 L2.52,12.48 L2.28,13.86 L2.25,16.19 L2.31,16.99 L2.49,17.98 L2.83,18.99 L3.17,19.63 L3" +
                ".57,20.19 L4.30,20.86 L4.67,21.11 L5.29,21.42 L5.99,21.66 L6.61,21.82 L8.11,22.00 L15.86,22.00 L17.39,21.82 L1" +
                "8.22,21.60 L18.71,21.42 L19.33,21.11 L19.82,20.77 L20.56,20.03 L20.89,19.54 L21.20,18.93 L21.54,17.85 L21.69,1" +
                "6.99 L21.75,16.22 L21.72,13.86 L21.51,12.57 L21.11,11.46 L20.80,10.91 L20.49,10.48 L20.06,10.02 L19.70,9.71 L1" +
                "8.80,9.19 L17.85,8.85 L16.62,8.64 L15.92,8.67 L15.64,8.91 L15.55,9.13 L15.58,9.59 L15.70,9.77 L15.89,9.93 L16." +
                "13,10.02 L16.65,10.05 L17.51,10.23 L18.04,10.42 L18.87,10.88 L19.36,11.34 L19.70,11.83 L19.88,12.20 L20.10,12." +
                "81 L20.31,13.98 L20.34,14.38 L20.34,16.16 L20.28,16.78 L20.10,17.73 L19.91,18.28 L19.63,18.84 L19.45,19.11 L19" +
                ".05,19.54 L18.37,20.00 L17.94,20.19 L17.24,20.40 L16.22,20.56 L15.30,20.62 L8.11,20.59 L6.92,20.43 L6.33,20.28" +
                " L5.69,20.03 L5.23,19.76 L4.70,19.30 L4.37,18.84 L4.09,18.28 L3.81,17.30 L3.66,16.16 L3.66,14.38 L3.69,13.98 L" +
                "3.90,12.81 L4.09,12.26 L4.37,11.71 L4.58,11.40 L5.07,10.91 L5.59,10.57 L6.18,10.33 L7.13,10.08 L7.81,10.02 L8." +
                "08,9.90 L8.27,9.71 L8.39,9.47 L8.36,9.10 L8.27,8.91 L8.05,8.70 L7.84,8.61 L6.92,8.67 L5.53,9.04 L4.70,9.43 L4." +
                "06,9.90 L3.41,10.57 Z M11.98,2.00 L11.62,2.12 L11.40,2.34 L11.31,2.55 L11.28,2.86 L11.28,14.01 L11.19,14.10 L1" +
                "1.06,14.10 L9.31,12.35 L8.94,12.17 L8.67,12.17 L8.39,12.29 L8.14,12.60 L8.11,13.00 L8.27,13.34 L11.52,16.59 L1" +
                "1.74,16.72 L12.05,16.78 L12.48,16.59 L15.73,13.34 L15.86,13.12 L15.89,12.72 L15.79,12.48 L15.61,12.29 L15.43,1" +
                "2.20 L15.06,12.17 L14.87,12.23 L14.69,12.35 L12.94,14.10 L12.81,14.10 L12.72,14.01 L12.69,2.55 L12.60,2.34 L12" +
                ".38,2.12 L12.20,2.03 Z",
                evenOdd = true,
            )
        }
    }

    /** KeyGlyph: traced from the picture Khaled sent. */
    val KeyGlyph: ImageVector by lazy {
        icon("KeyGlyph") {
            fillPath(
                "M11.22,2.03 L12.55,2.00 L13.55,2.19 L14.55,2.61 L15.52,3.26 L15.97,3.68 L16.39,4.16 L16.78,4.75 L17.07" +
                ",5.33 L17.40,6.30 L17.53,7.43 L17.53,9.98 L17.43,10.40 L17.17,10.76 L16.85,10.95 L16.39,11.01 L12.84,11.01 L12" +
                ".78,11.08 L12.74,12.86 L12.87,13.02 L16.62,13.02 L16.94,13.11 L17.30,13.41 L17.46,13.70 L17.53,14.02 L17.53,16" +
                ".15 L17.43,17.28 L17.14,18.28 L16.62,19.35 L15.97,20.22 L15.36,20.80 L14.42,21.42 L13.39,21.84 L12.55,22.00 L1" +
                "1.35,22.00 L10.51,21.84 L10.03,21.68 L9.42,21.39 L8.45,20.74 L7.77,20.06 L7.15,19.16 L6.89,18.64 L6.67,17.99 L" +
                "6.51,17.15 L6.47,13.99 L6.64,13.50 L6.89,13.21 L7.38,13.02 L11.10,13.02 L11.19,12.99 L11.26,12.89 L11.26,11.14" +
                " L11.16,11.01 L7.25,10.98 L7.02,10.89 L6.70,10.63 L6.54,10.34 L6.47,10.05 L6.51,7.14 L6.77,6.01 L7.28,4.84 L7." +
                "99,3.84 L8.83,3.07 L9.32,2.74 L10.03,2.39 L10.64,2.16 Z M11.39,13.02 L11.26,13.11 L11.22,13.31 L11.26,16.18 L1" +
                "1.39,16.44 L11.58,16.64 L11.90,16.77 L12.23,16.73 L12.42,16.64 L12.61,16.44 L12.74,16.12 L12.74,13.18 L12.58,1" +
                "3.02 Z M11.87,7.27 L11.61,7.36 L11.39,7.59 L11.26,7.85 L11.26,10.89 L11.32,10.98 L11.42,11.01 L12.55,11.01 L12" +
                ".65,10.98 L12.74,10.85 L12.74,7.88 L12.65,7.62 L12.48,7.43 L12.16,7.27 Z",
                evenOdd = true,
            )
        }
    }

    /** SpaceGlyph: traced from the picture Khaled sent. */
    val SpaceGlyph: ImageVector by lazy {
        icon("SpaceGlyph") {
            fillPath(
                "M4.00,9.80 L4.00,14.20 L4.10,14.45 L4.40,14.75 L4.76,14.90 L19.24,14.90 L19.50,14.80 L19.85,14.45 L19.95,14.20" +
                " L19.95,9.75 L19.60,9.25 L19.24,9.10 L18.79,9.10 L18.59,9.20 L18.18,9.70 L18.13,12.73 L17.78,13.09 L6.22,13.09" +
                " L6.07,13.03 L5.82,12.73 L5.82,9.91 L5.62,9.40 L5.26,9.15 L4.71,9.10 L4.30,9.30 Z",
                evenOdd = true,
            )
        }
    }

    /** EnterGlyph: traced from the picture Khaled sent. */
    val EnterGlyph: ImageVector by lazy {
        icon("EnterGlyph") {
            fillPath(
                "M19.44,4.12 L19.08,4.00 L18.73,4.06 L18.49,4.18 L18.08,4.71 L18.02,11.56 L17.96,11.97 L17.73,12.56 L17.08,13.3" +
                "3 L16.61,13.56 L15.90,13.74 L8.04,13.74 L7.81,13.56 L7.87,13.21 L9.99,11.03 L10.17,10.61 L10.17,10.08 L9.82,9." +
                "61 L9.58,9.49 L8.99,9.49 L8.28,9.96 L4.21,14.10 L4.03,14.39 L4.03,15.04 L4.15,15.28 L8.69,19.82 L9.17,20.00 L9" +
                ".40,20.00 L9.82,19.82 L10.11,19.47 L10.17,18.76 L9.99,18.41 L7.81,16.16 L7.81,15.93 L7.99,15.75 L16.61,15.63 L" +
                "17.49,15.34 L18.02,15.04 L19.08,14.10 L19.56,13.33 L19.79,12.74 L19.97,11.91 L19.97,4.83 L19.85,4.53 Z",
                evenOdd = true,
            )
        }
    }
}
