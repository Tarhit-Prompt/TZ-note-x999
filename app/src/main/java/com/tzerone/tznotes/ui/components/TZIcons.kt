package com.tzerone.tznotes.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object TZIcons {
    val Search: ImageVector by lazy {
        ImageVector.Builder("Search", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(18f, 11f)
                arcTo(7f, 7f, 0f, true, true, 4f, 11f)
                arcTo(7f, 7f, 0f, true, true, 18f, 11f)
                moveTo(20f, 20f)
                lineTo(16.65f, 16.65f)
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder("Close", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }.build()
    }

    val Back: ImageVector by lazy {
        ImageVector.Builder("Back", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f)
            }
        }.build()
    }

    val Plus: ImageVector by lazy {
        ImageVector.Builder("Plus", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }.build()
    }

    val Sort: ImageVector by lazy {
        ImageVector.Builder("Sort", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 15f); lineTo(7f, 4f)
                moveTo(3f, 8f); lineTo(7f, 4f); lineTo(11f, 8f)
                moveTo(17f, 9f); lineTo(17f, 20f)
                moveTo(13f, 16f); lineTo(17f, 20f); lineTo(21f, 16f)
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder("Settings", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 12f)
                arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                arcTo(3f, 3f, 0f, true, true, 15f, 12f)
                moveTo(19.4f, 15f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.73f, 16.82f)
                lineTo(19.79f, 16.88f)
                arcTo(2f, 2f, 0f, true, true, 16.96f, 19.71f)
                lineTo(16.9f, 19.65f)
                arcTo(1.65f, 1.65f, 0f, false, false, 15.08f, 19.32f)
                arcTo(1.65f, 1.65f, 0f, false, false, 14.08f, 20.83f)
                verticalLineTo(21f)
                arcTo(2f, 2f, 0f, false, true, 10.08f, 21f)
                verticalLineTo(20.91f)
                arcTo(1.65f, 1.65f, 0f, false, false, 9.0f, 19.4f)
                arcTo(1.65f, 1.65f, 0f, false, false, 7.18f, 19.73f)
                lineTo(7.12f, 19.79f)
                arcTo(2f, 2f, 0f, true, true, 4.29f, 16.96f)
                lineTo(4.35f, 16.9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.68f, 15.08f)
                arcTo(1.65f, 1.65f, 0f, false, false, 3.17f, 14.08f)
                horizontalLineTo(3f)
                arcTo(2f, 2f, 0f, false, true, 3f, 10.08f)
                horizontalLineTo(3.09f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.6f, 9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.27f, 7.18f)
                lineTo(4.21f, 7.12f)
                arcTo(2f, 2f, 0f, true, true, 7.04f, 4.29f)
                lineTo(7.1f, 4.35f)
                arcTo(1.65f, 1.65f, 0f, false, false, 8.92f, 4.68f)
                horizontalLineTo(9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 10f, 3.17f)
                verticalLineTo(3f)
                arcTo(2f, 2f, 0f, false, true, 14f, 3f)
                verticalLineTo(3.09f)
                arcTo(1.65f, 1.65f, 0f, false, false, 15f, 4.6f)
                arcTo(1.65f, 1.65f, 0f, false, false, 16.82f, 4.27f)
                lineTo(16.88f, 4.21f)
                arcTo(2f, 2f, 0f, true, true, 19.71f, 7.04f)
                lineTo(19.65f, 7.1f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.32f, 8.92f)
                verticalLineTo(9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 20.83f, 10f)
                horizontalLineTo(21f)
                arcTo(2f, 2f, 0f, false, true, 21f, 14f)
                horizontalLineTo(20.91f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.4f, 15f)
                close()
            }
        }.build()
    }

    val Pin: ImageVector by lazy {
        ImageVector.Builder("Pin", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(16.729f, 4.271f)
                curveTo(16.34f, 3.88f, 15.708f, 3.878f, 15.315f, 4.267f)
                curveTo(15.211f, 4.371f, 15.139f, 4.494f, 15.09f, 4.622f)
                curveTo(14.258f, 6.358f, 13.342f, 7.337f, 12.186f, 7.915f)
                curveTo(10.889f, 8.555f, 9.4f, 9f, 7f, 9f)
                curveTo(6.87f, 9f, 6.74f, 9.025f, 6.618f, 9.076f)
                curveTo(6.373f, 9.178f, 6.179f, 9.373f, 6.077f, 9.617f)
                curveTo(5.976f, 9.861f, 5.976f, 10.137f, 6.077f, 10.381f)
                curveTo(6.128f, 10.504f, 6.201f, 10.615f, 6.294f, 10.707f)
                lineTo(9.537f, 13.95f)
                lineTo(5f, 20f)
                lineTo(11.05f, 15.463f)
                lineTo(14.292f, 18.705f)
                curveTo(14.384f, 18.799f, 14.495f, 18.871f, 14.618f, 18.922f)
                curveTo(14.74f, 18.973f, 14.87f, 19f, 15f, 19f)
                curveTo(15.13f, 19f, 15.26f, 18.973f, 15.382f, 18.922f)
                curveTo(15.627f, 18.82f, 15.822f, 18.627f, 15.923f, 18.381f)
                curveTo(15.974f, 18.26f, 16f, 18.129f, 16f, 18f)
                curveTo(16f, 15.6f, 16.444f, 14.111f, 17.083f, 12.834f)
                curveTo(17.66f, 11.678f, 18.639f, 10.762f, 20.376f, 9.93f)
                curveTo(20.505f, 9.881f, 20.627f, 9.809f, 20.73f, 9.705f)
                curveTo(21.119f, 9.312f, 21.117f, 8.68f, 20.726f, 8.291f)
                lineTo(16.729f, 4.271f)
                close()
            }
        }.build()
    }

    val Home: ImageVector by lazy {
        ImageVector.Builder("Home", 24.dp, 24.dp, 1200f, 1200f).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(600f, 0f)
                lineTo(56.645f, 422.323f)
                verticalLineTo(1200f)
                horizontalLineTo(430.474f)
                verticalLineTo(730.541f)
                horizontalLineTo(769.528f)
                verticalLineTo(1200f)
                horizontalLineTo(1143.356f)
                verticalLineTo(422.323f)
                lineTo(600f, 0f)
                close()
            }
        }.build()
    }

    val Code: ImageVector by lazy {
        ImageVector.Builder("Code", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16f, 18f); lineTo(22f, 12f); lineTo(16f, 6f)
                moveTo(8f, 6f); lineTo(2f, 12f); lineTo(8f, 18f)
            }
        }.build()
    }

    val Archive: ImageVector by lazy {
        ImageVector.Builder("Archive", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.2f, 4f); lineTo(19.8f, 4f)
                arcTo(1.2f, 1.2f, 0f, false, true, 21f, 5.2f)
                lineTo(21f, 7.3f)
                arcTo(1.2f, 1.2f, 0f, false, true, 19.8f, 8.5f)
                lineTo(4.2f, 8.5f)
                arcTo(1.2f, 1.2f, 0f, false, true, 3f, 7.3f)
                lineTo(3f, 5.2f)
                arcTo(1.2f, 1.2f, 0f, false, true, 4.2f, 4f)
                close()
                moveTo(5f, 8.5f); lineTo(5f, 18f)
                arcTo(2f, 2f, 0f, false, false, 7f, 20f)
                lineTo(17f, 20f)
                arcTo(2f, 2f, 0f, false, false, 19f, 18f)
                lineTo(19f, 8.5f)
                moveTo(10f, 13f); lineTo(14f, 13f)
            }
        }.build()
    }

    val Trash: ImageVector by lazy {
        ImageVector.Builder("Trash", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 10.5f, 3f)
                lineTo(13.5f, 3f)
                arcTo(1.5f, 1.5f, 0f, false, true, 15f, 4.5f)
                lineTo(15f, 7f)
                moveTo(6f, 7f); lineTo(6.8f, 19.2f)
                curveTo(6.86f, 20.19f, 7.68f, 21f, 8.68f, 21f)
                lineTo(15.32f, 21f)
                curveTo(16.32f, 21f, 17.14f, 20.19f, 17.2f, 19.2f)
                lineTo(18f, 7f)
            }
        }.build()
    }

    val Restore: ImageVector by lazy {
        ImageVector.Builder("Restore", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 4f); lineTo(4f, 9f); lineTo(9f, 9f)
                moveTo(4.5f, 15f)
                arcTo(8f, 8f, 0f, true, false, 6f, 7.3f)
                lineTo(4f, 9f)
            }
        }.build()
    }

    val Undo: ImageVector by lazy {
        ImageVector.Builder("Undo", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 14f); lineTo(4f, 9f); lineTo(9f, 4f)
                moveTo(4f, 9f); lineTo(14.5f, 9f)
                arcTo(5.5f, 5.5f, 0f, false, true, 14.5f, 20f)
                lineTo(11f, 20f)
            }
        }.build()
    }

    val Redo: ImageVector by lazy {
        ImageVector.Builder("Redo", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 14f); lineTo(20f, 9f); lineTo(15f, 4f)
                moveTo(20f, 9f); lineTo(9.5f, 9f)
                arcTo(5.5f, 5.5f, 0f, false, false, 9.5f, 20f)
                lineTo(13f, 20f)
            }
        }.build()
    }

    val Sparkles: ImageVector by lazy {
        ImageVector.Builder("Sparkles", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f); lineTo(13.9f, 7.6f); lineTo(18.5f, 9.5f)
                lineTo(13.9f, 11.4f); lineTo(12f, 16f); lineTo(10.1f, 11.4f)
                lineTo(5.5f, 9.5f); lineTo(10.1f, 7.6f); close()
                moveTo(5.2f, 16.3f); lineTo(6f, 18.1f); lineTo(7.8f, 18.9f)
                lineTo(6f, 19.7f); lineTo(5.2f, 21.5f); lineTo(4.4f, 19.7f)
                lineTo(2.6f, 18.9f); lineTo(4.4f, 18.1f); close()
            }
        }.build()
    }

    val MoreVert: ImageVector by lazy {
        ImageVector.Builder("MoreVert", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 5f); moveToRelative(-2f, 0f)
                arcTo(2f, 2f, 0f, true, true, 14f, 5f)
                arcTo(2f, 2f, 0f, true, true, 10f, 5f)
                moveTo(12f, 12f); moveToRelative(-2f, 0f)
                arcTo(2f, 2f, 0f, true, true, 14f, 12f)
                arcTo(2f, 2f, 0f, true, true, 10f, 12f)
                moveTo(12f, 19f); moveToRelative(-2f, 0f)
                arcTo(2f, 2f, 0f, true, true, 14f, 19f)
                arcTo(2f, 2f, 0f, true, true, 10f, 19f)
            }
        }.build()
    }

    val Label: ImageVector by lazy {
        ImageVector.Builder("Label", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 13f); lineTo(13f, 20f); lineTo(4f, 11f)
                lineTo(4f, 4f); lineTo(11f, 4f); close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(8f, 8f); moveToRelative(-1.4f, 0f)
                arcTo(1.4f, 1.4f, 0f, true, true, 9.4f, 8f)
                arcTo(1.4f, 1.4f, 0f, true, true, 6.6f, 8f)
            }
        }.build()
    }

    val History: ImageVector by lazy {
        ImageVector.Builder("History", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 12f)
                arcTo(9f, 9f, 0f, true, false, 6f, 5.3f)
                lineTo(3f, 8f)
                moveTo(3f, 3f); lineTo(3f, 8f); lineTo(8f, 8f)
                moveTo(12f, 7f); lineTo(12f, 12f); lineTo(15f, 14f)
            }
        }.build()
    }

    val Download: ImageVector by lazy {
        ImageVector.Builder("Download", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f); lineTo(12f, 15f)
                moveTo(7f, 10f); lineTo(12f, 15f); lineTo(17f, 10f)
                moveTo(4f, 19f); lineTo(20f, 19f)
            }
        }.build()
    }

    val Edit: ImageVector by lazy {
        ImageVector.Builder("Edit", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.White), pathFillType = PathFillType.EvenOdd) {
                moveTo(16.737f, 3.727f)
                arcTo(1.3f, 1.3f, 0f, false, true, 18.576f, 3.727f)
                lineTo(20.273f, 5.424f)
                arcTo(1.3f, 1.3f, 0f, false, true, 20.273f, 7.262f)
                lineTo(8.818f, 18.718f)
                arcTo(0.5f, 0.5f, 0f, false, true, 8.562f, 18.854f)
                lineTo(5.027f, 19.561f)
                arcTo(0.5f, 0.5f, 0f, false, true, 4.438f, 18.973f)
                lineTo(5.146f, 15.438f)
                arcTo(0.5f, 0.5f, 0f, false, true, 5.282f, 15.182f)
                lineTo(16.737f, 3.727f)
                close()
            }
        }.build()
    }

    val Paste: ImageVector by lazy {
        ImageVector.Builder("Paste", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16f, 4f); lineTo(18f, 4f)
                arcTo(2f, 2f, 0f, false, true, 20f, 6f)
                lineTo(20f, 20f)
                arcTo(2f, 2f, 0f, false, true, 18f, 22f)
                lineTo(6f, 22f)
                arcTo(2f, 2f, 0f, false, true, 4f, 20f)
                lineTo(4f, 6f)
                arcTo(2f, 2f, 0f, false, true, 6f, 4f)
                lineTo(8f, 4f)
                moveTo(9f, 2f); lineTo(15f, 2f)
                arcTo(1f, 1f, 0f, false, true, 16f, 3f)
                lineTo(16f, 5f)
                arcTo(1f, 1f, 0f, false, true, 15f, 6f)
                lineTo(9f, 6f)
                arcTo(1f, 1f, 0f, false, true, 8f, 5f)
                lineTo(8f, 3f)
                arcTo(1f, 1f, 0f, false, true, 9f, 2f)
                close()
            }
        }.build()
    }

    val Copy: ImageVector by lazy {
        ImageVector.Builder("Copy", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 16f); lineTo(3f, 4f)
                arcTo(2f, 2f, 0f, false, true, 5f, 2f)
                lineTo(15f, 2f)
                moveTo(9f, 22f); lineTo(18f, 22f)
                arcTo(2f, 2f, 0f, false, false, 20f, 20f)
                lineTo(20f, 8f)
                arcTo(2f, 2f, 0f, false, false, 18f, 6f)
                lineTo(9f, 6f)
                arcTo(2f, 2f, 0f, false, false, 7f, 8f)
                lineTo(7f, 20f)
                arcTo(2f, 2f, 0f, false, false, 9f, 22f)
                close()
            }
        }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder("ChevronRight", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
            }
        }.build()
    }
}
