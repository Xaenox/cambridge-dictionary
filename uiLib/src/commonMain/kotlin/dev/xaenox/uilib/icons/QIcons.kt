package dev.xaenox.uilib.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object QIcons {

    // Speaker — volume / audio playback
    // SVG: M11 5 L6 9 H2 V15 H6 L11 19 Z + arcs at 15.54,8.46 and 19.07,4.93
    val Speaker: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Speaker",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                // speaker cone: M11 5 L6 9 H2 V15 H6 L11 19 Z
                moveTo(11f, 5f)
                lineTo(6f, 9f)
                horizontalLineTo(2f)
                verticalLineTo(15f)
                horizontalLineTo(6f)
                lineTo(11f, 19f)
                close()
                // inner arc: M15.54 8.46 a5 5 0 0 1 0 7.07
                moveTo(15.54f, 8.46f)
                arcToRelative(5f, 5f, 0f, false, true, 0f, 7.07f)
                // outer arc: M19.07 4.93 a10 10 0 0 1 0 14.14
                moveTo(19.07f, 4.93f)
                arcToRelative(10f, 10f, 0f, false, true, 0f, 14.14f)
            }
        }.build()
    }

    // More — horizontal ellipsis (three filled dots)
    // SVG: circle cx="12" cy="12" r="1", circle cx="19" cy="12" r="1", circle cx="5" cy="12" r="1"
    // Each circle drawn as two arcs: move to left edge, arc to right edge, arc back, close.
    val More: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.More",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // center dot (cx=12, cy=12, r=1)
            path(
                fill = SolidColor(Color.Black),
                stroke = null,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(11f, 12f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 13f, y1 = 12f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 11f, y1 = 12f)
                close()
            }
            // right dot (cx=19, cy=12, r=1)
            path(
                fill = SolidColor(Color.Black),
                stroke = null,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(18f, 12f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 20f, y1 = 12f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 18f, y1 = 12f)
                close()
            }
            // left dot (cx=5, cy=12, r=1)
            path(
                fill = SolidColor(Color.Black),
                stroke = null,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(4f, 12f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 6f, y1 = 12f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 4f, y1 = 12f)
                close()
            }
        }.build()
    }

    // ChevDown — chevron pointing down
    // SVG: M6 9 L12 15 L18 9
    val ChevDown: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.ChevDown",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }.build()
    }

    // Star — outline star (5-point)
    // SVG path ported from design foundations.html
    val Star: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Star",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                moveTo(11.525f, 2.295f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, 0.95f, 0f)
                lineToRelative(2.31f, 4.679f)
                arcToRelative(2.123f, 2.123f, 0f, false, false, 1.595f, 1.16f)
                lineToRelative(5.166f, 0.756f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, 0.294f, 0.904f)
                lineToRelative(-3.736f, 3.638f)
                arcToRelative(2.123f, 2.123f, 0f, false, false, -0.611f, 1.878f)
                lineToRelative(0.882f, 5.14f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, -0.771f, 0.56f)
                lineToRelative(-4.618f, -2.428f)
                arcToRelative(2.122f, 2.122f, 0f, false, false, -1.973f, 0f)
                lineToRelative(-4.617f, 2.427f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, -0.77f, -0.56f)
                lineToRelative(0.881f, -5.139f)
                arcToRelative(2.122f, 2.122f, 0f, false, false, -0.611f, -1.879f)
                lineToRelative(-3.736f, -3.637f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, 0.294f, -0.906f)
                lineToRelative(5.165f, -0.755f)
                arcToRelative(2.122f, 2.122f, 0f, false, false, 1.597f, -1.16f)
                close()
            }
        }.build()
    }

    // StarFilled — filled star (5-point)
    val StarFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.StarFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                stroke = null,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(11.525f, 2.295f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, 0.95f, 0f)
                lineToRelative(2.31f, 4.679f)
                arcToRelative(2.123f, 2.123f, 0f, false, false, 1.595f, 1.16f)
                lineToRelative(5.166f, 0.756f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, 0.294f, 0.904f)
                lineToRelative(-3.736f, 3.638f)
                arcToRelative(2.123f, 2.123f, 0f, false, false, -0.611f, 1.878f)
                lineToRelative(0.882f, 5.14f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, -0.771f, 0.56f)
                lineToRelative(-4.618f, -2.428f)
                arcToRelative(2.122f, 2.122f, 0f, false, false, -1.973f, 0f)
                lineToRelative(-4.617f, 2.427f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, -0.77f, -0.56f)
                lineToRelative(0.881f, -5.139f)
                arcToRelative(2.122f, 2.122f, 0f, false, false, -0.611f, -1.879f)
                lineToRelative(-3.736f, -3.637f)
                arcToRelative(0.53f, 0.53f, 0f, false, true, 0.294f, -0.906f)
                lineToRelative(5.165f, -0.755f)
                arcToRelative(2.122f, 2.122f, 0f, false, false, 1.597f, -1.16f)
                close()
            }
        }.build()
    }

    // Check — checkmark / confirm
    // SVG: M20 6 L9 17 L4 12
    val Check: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Check",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                moveTo(20f, 6f)
                lineTo(9f, 17f)
                lineTo(4f, 12f)
            }
        }.build()
    }

    // Plus — add / new action
    // SVG: M12 5 V19 + M5 12 H19
    val Plus: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Plus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }.build()
    }

    // Share — upload / share sheet
    // SVG: M12 2 V15 + M7 7 L12 2 L17 7 + M20 15 V19 a2 2 0 0 1 -2 2 H6 a2 2 0 0 1 -2 -2 V15
    val Share: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Share",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                moveTo(12f, 2f)
                verticalLineTo(15f)
                moveTo(7f, 7f)
                lineTo(12f, 2f)
                lineTo(17f, 7f)
                moveTo(20f, 15f)
                verticalLineTo(19f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, 2f)
                horizontalLineTo(6f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, -2f)
                verticalLineTo(15f)
            }
        }.build()
    }

    // Clock — history / time indicator
    // SVG: circle cx="12" cy="12" r="10" + M12 6 V12 L16 14
    val Clock: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Clock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                // outer circle r=10: draw as two semi-circle arcs
                moveTo(2f, 12f)
                arcTo(10f, 10f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 22f, y1 = 12f)
                arcTo(10f, 10f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 2f, y1 = 12f)
                close()
                // clock hands: M12 6 V12 L16 14
                moveTo(12f, 6f)
                verticalLineTo(12f)
                lineTo(16f, 14f)
            }
        }.build()
    }

    // Search — magnifying glass
    // SVG: circle cx="11" cy="11" r="7" + M20 20 L16.5 16.5
    val Search: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Search",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                // circle cx="11" cy="11" r="7": two semi-circle arcs
                moveTo(4f, 11f)
                arcTo(7f, 7f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 18f, y1 = 11f)
                arcTo(7f, 7f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 4f, y1 = 11f)
                close()
                // line: M20 20 L16.5 16.5
                moveTo(20f, 20f)
                lineTo(16.5f, 16.5f)
            }
        }.build()
    }

    // Book — dictionary / reading
    // SVG: M4 19.5 A2.5 2.5 0 0 1 6.5 17 H20 + M6.5 2 H20 V22 H6.5 A2.5 2.5 0 0 1 4 19.5 V4.5 A2.5 2.5 0 0 1 6.5 2 Z
    val Book: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Book",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                // spine divider line at bottom
                moveTo(4f, 19.5f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 6.5f, y1 = 17f)
                horizontalLineTo(20f)
                // cover outline
                moveTo(6.5f, 2f)
                horizontalLineTo(20f)
                verticalLineTo(22f)
                horizontalLineTo(6.5f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 4f, y1 = 19.5f)
                verticalLineTo(4.5f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 6.5f, y1 = 2f)
                close()
            }
        }.build()
    }
}
