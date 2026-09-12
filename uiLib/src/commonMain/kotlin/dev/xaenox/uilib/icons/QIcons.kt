package dev.xaenox.uilib.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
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

    // Cross — close / dismiss (X)
    // SVG: M18 6 L6 18 + M6 6 L18 18
    val Cross: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Cross",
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
                moveTo(18f, 6f)
                lineTo(6f, 18f)
                moveTo(6f, 6f)
                lineTo(18f, 18f)
            }
        }.build()
    }

    // ChevLeft — chevron pointing left
    // SVG: M15 18 L9 12 L15 6
    val ChevLeft: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.ChevLeft",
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
                moveTo(15f, 18f)
                lineTo(9f, 12f)
                lineTo(15f, 6f)
            }
        }.build()
    }

    // ChevRight — chevron pointing right
    // SVG: M9 18 L15 12 L9 6
    val ChevRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.ChevRight",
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
                moveTo(9f, 18f)
                lineTo(15f, 12f)
                lineTo(9f, 6f)
            }
        }.build()
    }

    // User — person / account
    // SVG: shoulders path + head circle
    val User: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.User",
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
                // shoulders: M19 21 V19 A4 4 0 0 0 15 15 H9 A4 4 0 0 0 5 19 V21
                moveTo(19f, 21f)
                verticalLineTo(19f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 15f, y1 = 15f)
                horizontalLineTo(9f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 5f, y1 = 19f)
                verticalLineTo(21f)
                // head circle cx=12 cy=7 r=4: two semi-arcs
                moveTo(16f, 7f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 8f, y1 = 7f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 16f, y1 = 7f)
                close()
            }
        }.build()
    }

    // Bell — notifications
    // SVG: clapper arc + body path
    val Bell: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Bell",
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
                // clapper: M10.268 21 a2 2 0 0 0 3.464 0
                moveTo(10.268f, 21f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 3.464f, 0f)
                // body: M3.262 15.326 A1 1 0 0 0 4 17 H20 A1 1 0 0 0 20.74 15.327 C19.41 13.956 18 12.499 18 8 A6 6 0 0 0 6 8 C6 12.499 4.589 13.956 3.262 15.326
                moveTo(3.262f, 15.326f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 4f, y1 = 17f)
                horizontalLineTo(20f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 20.74f, y1 = 15.327f)
                curveTo(19.41f, 13.956f, 18f, 12.499f, 18f, 8f)
                arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 6f, y1 = 8f)
                curveTo(6f, 12.499f, 4.589f, 13.956f, 3.262f, 15.326f)
            }
        }.build()
    }

    // Flame — streak / trending
    // SVG: single closed path
    val Flame: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Flame",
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
                // M8.5 14.5 A2.5 2.5 0 0 0 11 12 C11 10.62 10.5 10 10 9 C8.928 6.857 9.776 4.946 12 3
                // C12.5 5.5 14 7.9 16 9.5 C18 11.1 19 13 19 15 A7 7 0 1 1 5 15
                // C5 13.847 5.433 12.706 6 12 A2.5 2.5 0 0 0 8.5 14.5 Z
                moveTo(8.5f, 14.5f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 11f, y1 = 12f)
                curveTo(11f, 10.62f, 10.5f, 10f, 10f, 9f)
                curveTo(8.928f, 6.857f, 9.776f, 4.946f, 12f, 3f)
                curveTo(12.5f, 5.5f, 14f, 7.9f, 16f, 9.5f)
                curveTo(18f, 11.1f, 19f, 13f, 19f, 15f)
                arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 5f, y1 = 15f)
                curveTo(5f, 13.847f, 5.433f, 12.706f, 6f, 12f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 8.5f, y1 = 14.5f)
                close()
            }
        }.build()
    }

    // Folder — collections / saved lists
    // SVG: M20 20 A2 2 0 0 0 22 18 V8 A2 2 0 0 0 20 6 H12.1 A2 2 0 0 1 10.41 5.1 L9.6 3.9 A2 2 0 0 0 7.93 3 H4 A2 2 0 0 0 2 5 V18 A2 2 0 0 0 4 20 Z
    val Folder: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Folder",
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
                moveTo(20f, 20f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 22f, y1 = 18f)
                verticalLineTo(8f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 20f, y1 = 6f)
                horizontalLineTo(12.1f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 10.41f, y1 = 5.1f)
                lineTo(9.6f, 3.9f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 7.93f, y1 = 3f)
                horizontalLineTo(4f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 2f, y1 = 5f)
                verticalLineTo(18f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 4f, y1 = 20f)
                close()
            }
        }.build()
    }

    // Filter — sort / filter list
    // SVG: M3 6 H21 + M7 12 H17 + M10 18 H14
    val Filter: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Filter",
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
                moveTo(3f, 6f)
                horizontalLineTo(21f)
                moveTo(7f, 12f)
                horizontalLineTo(17f)
                moveTo(10f, 18f)
                horizontalLineTo(14f)
            }
        }.build()
    }

    // Mic — microphone / voice input
    // SVG: capsule body + lower bow arc + stem
    val Mic: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Mic",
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
                // capsule: rounded rect rx=3 approximated as two half-circles top+bottom
                // M12 2 A3 3 0 0 0 9 5 V11 A3 3 0 0 0 15 11 V5 A3 3 0 0 0 12 2 Z
                moveTo(12f, 2f)
                arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 9f, y1 = 5f)
                verticalLineTo(11f)
                arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 15f, y1 = 11f)
                verticalLineTo(5f)
                arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 12f, y1 = 2f)
                close()
                // lower bow: M5 10 A7 7 0 0 0 19 10
                moveTo(5f, 10f)
                arcTo(7f, 7f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 19f, y1 = 10f)
                // stem: M12 18 V22
                moveTo(12f, 18f)
                verticalLineTo(22f)
            }
        }.build()
    }

    // Menu — hamburger / navigation drawer
    // SVG: M4 6 H20 + M4 12 H20 + M4 18 H20
    val Menu: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Menu",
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
                moveTo(4f, 6f)
                horizontalLineTo(20f)
                moveTo(4f, 12f)
                horizontalLineTo(20f)
                moveTo(4f, 18f)
                horizontalLineTo(20f)
            }
        }.build()
    }

    // Home — root / start screen
    // SVG: door rect + roof+walls polygon with arcs
    val Home: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Home",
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
                // door: M15 21 V13 A1 1 0 0 0 14 12 H10 A1 1 0 0 0 9 13 V21
                moveTo(15f, 21f)
                verticalLineTo(13f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 14f, y1 = 12f)
                horizontalLineTo(10f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 9f, y1 = 13f)
                verticalLineTo(21f)
                // roof+walls: M3 10 A2 2 0 0 1 3.709 8.472 L10.709 2.473 A2 2 0 0 1 13.291 2.473 L20.291 8.472 A2 2 0 0 1 21 10 V19 A2 2 0 0 1 19 21 H5 A2 2 0 0 1 3 19 Z
                moveTo(3f, 10f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 3.709f, y1 = 8.472f)
                lineTo(10.709f, 2.473f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 13.291f, y1 = 2.473f)
                lineTo(20.291f, 8.472f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 21f, y1 = 10f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 19f, y1 = 21f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 3f, y1 = 19f)
                close()
            }
        }.build()
    }

    // Sparkles — AI / magic / highlight
    // SVG: main star polygon with arcs + two small cross decorations
    val Sparkles: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Sparkles",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // main star shape
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                // M9.937 15.5 A2 2 0 0 0 8.5 14.063 L2.365 12.481 A0.5 0.5 0 0 1 2.365 11.519
                // L8.5 9.936 A2 2 0 0 0 9.937 8.5 L11.519 2.365 A0.5 0.5 0 0 1 12.482 2.365
                // L14.063 8.5 A2 2 0 0 0 15.5 9.937 L21.635 11.518 A0.5 0.5 0 0 1 21.635 12.482
                // L15.5 14.063 A2 2 0 0 0 14.063 15.5 L12.481 21.635 A0.5 0.5 0 0 1 11.518 21.635 Z
                moveTo(9.937f, 15.5f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 8.5f, y1 = 14.063f)
                lineTo(2.365f, 12.481f)
                arcTo(0.5f, 0.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 2.365f, y1 = 11.519f)
                lineTo(8.5f, 9.936f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 9.937f, y1 = 8.5f)
                lineTo(11.519f, 2.365f)
                arcTo(0.5f, 0.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12.482f, y1 = 2.365f)
                lineTo(14.063f, 8.5f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 15.5f, y1 = 9.937f)
                lineTo(21.635f, 11.518f)
                arcTo(0.5f, 0.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 21.635f, y1 = 12.482f)
                lineTo(15.5f, 14.063f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 14.063f, y1 = 15.5f)
                lineTo(12.481f, 21.635f)
                arcTo(0.5f, 0.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 11.518f, y1 = 21.635f)
                close()
            }
            // top-right small plus: M20 3 V7 + M22 5 H18
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                moveTo(20f, 3f)
                verticalLineTo(7f)
                moveTo(22f, 5f)
                horizontalLineTo(18f)
            }
            // bottom-left small plus: M4 17 V19 + M5 18 H3
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
            ) {
                moveTo(4f, 17f)
                verticalLineTo(19f)
                moveTo(5f, 18f)
                horizontalLineTo(3f)
            }
        }.build()
    }

    // Clipboard — copy / paste / notes
    // SVG: tab rect + body rect with arc corners
    val Clipboard: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Clipboard",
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
                // tab with rounded corners rx=1:
                // M9 2 H15 A1 1 0 0 1 16 3 V5 A1 1 0 0 1 15 6 H9 A1 1 0 0 1 8 5 V3 A1 1 0 0 1 9 2 Z
                moveTo(9f, 2f)
                horizontalLineTo(15f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 16f, y1 = 3f)
                verticalLineTo(5f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 15f, y1 = 6f)
                horizontalLineTo(9f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 8f, y1 = 5f)
                verticalLineTo(3f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 9f, y1 = 2f)
                close()
                // body: M16 4 H18 A2 2 0 0 1 20 6 V20 A2 2 0 0 1 18 22 H6 A2 2 0 0 1 4 20 V6 A2 2 0 0 1 6 4 H8
                moveTo(16f, 4f)
                horizontalLineTo(18f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 20f, y1 = 6f)
                verticalLineTo(20f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 18f, y1 = 22f)
                horizontalLineTo(6f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 4f, y1 = 20f)
                verticalLineTo(6f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 6f, y1 = 4f)
                horizontalLineTo(8f)
            }
        }.build()
    }

    // Mail — envelope, outline
    // SVG: rounded rect 2,4 → 22,20 + flap polyline 22,6 → 12,13 → 2,6
    val Mail: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Mail",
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
                // envelope body
                moveTo(4f, 4f)
                horizontalLineTo(20f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineTo(18f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(4f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(6f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                close()
                // flap
                moveTo(22f, 6f)
                lineTo(12f, 13f)
                lineTo(2f, 6f)
            }
        }.build()
    }

    // Settings — gear, filled silhouette with a cut-out hub (EvenOdd).
    // Pairs with SettingsSelected in the bottom bar.
    val Settings: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Settings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                stroke = null,
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(12.0f, 7.5f)
                curveTo(9.5147f, 7.5f, 7.5f, 9.5147f, 7.5f, 12.0f)
                curveTo(7.5f, 14.4853f, 9.5147f, 16.5f, 12.0f, 16.5f)
                curveTo(14.4853f, 16.5f, 16.5f, 14.4853f, 16.5f, 12.0f)
                curveTo(16.4974f, 9.5158f, 14.4842f, 7.5026f, 12.0f, 7.5f)
                close()
                moveTo(12.0f, 15.0f)
                curveTo(10.3431f, 15.0f, 9.0f, 13.6569f, 9.0f, 12.0f)
                curveTo(9.0f, 10.3431f, 10.3431f, 9.0f, 12.0f, 9.0f)
                curveTo(13.6569f, 9.0f, 15.0f, 10.3431f, 15.0f, 12.0f)
                curveTo(15.0f, 13.6569f, 13.6569f, 15.0f, 12.0f, 15.0f)
                close()
                moveTo(20.25f, 12.2025f)
                curveTo(20.2537f, 12.0675f, 20.2537f, 11.9325f, 20.25f, 11.7975f)
                lineTo(21.6488f, 10.05f)
                curveTo(21.7975f, 9.8639f, 21.849f, 9.6183f, 21.7875f, 9.3881f)
                curveTo(21.5582f, 8.5262f, 21.2152f, 7.6986f, 20.7675f, 6.9272f)
                curveTo(20.6486f, 6.7225f, 20.4401f, 6.5859f, 20.205f, 6.5588f)
                lineTo(17.9813f, 6.3113f)
                curveTo(17.8888f, 6.2137f, 17.795f, 6.12f, 17.7f, 6.03f)
                lineTo(17.4375f, 3.8006f)
                curveTo(17.4101f, 3.5653f, 17.2732f, 3.3568f, 17.0681f, 3.2381f)
                curveTo(16.2964f, 2.7913f, 15.4689f, 2.4486f, 14.6072f, 2.2191f)
                curveTo(14.3769f, 2.1578f, 14.1312f, 2.2097f, 13.9453f, 2.3588f)
                lineTo(12.2025f, 3.75f)
                curveTo(12.0675f, 3.75f, 11.9325f, 3.75f, 11.7975f, 3.75f)
                lineTo(10.05f, 2.3541f)
                curveTo(9.8639f, 2.2053f, 9.6183f, 2.1538f, 9.3881f, 2.2153f)
                curveTo(8.5263f, 2.445f, 7.6988f, 2.788f, 6.9272f, 3.2353f)
                curveTo(6.7225f, 3.3542f, 6.5859f, 3.5627f, 6.5588f, 3.7978f)
                lineTo(6.3113f, 6.0253f)
                curveTo(6.2137f, 6.1184f, 6.12f, 6.2122f, 6.03f, 6.3066f)
                lineTo(3.8006f, 6.5625f)
                curveTo(3.5653f, 6.5899f, 3.3568f, 6.7268f, 3.2381f, 6.9319f)
                curveTo(2.7913f, 7.7036f, 2.4486f, 8.5311f, 2.2191f, 9.3928f)
                curveTo(2.1578f, 9.6231f, 2.2097f, 9.8688f, 2.3588f, 10.0547f)
                lineTo(3.75f, 11.7975f)
                curveTo(3.75f, 11.9325f, 3.75f, 12.0675f, 3.75f, 12.2025f)
                lineTo(2.3541f, 13.95f)
                curveTo(2.2053f, 14.1361f, 2.1538f, 14.3817f, 2.2153f, 14.6119f)
                curveTo(2.4446f, 15.4738f, 2.7876f, 16.3014f, 3.2353f, 17.0728f)
                curveTo(3.3542f, 17.2775f, 3.5627f, 17.4141f, 3.7978f, 17.4412f)
                lineTo(6.0216f, 17.6887f)
                curveTo(6.1147f, 17.7862f, 6.2084f, 17.88f, 6.3028f, 17.97f)
                lineTo(6.5625f, 20.1994f)
                curveTo(6.5899f, 20.4347f, 6.7268f, 20.6432f, 6.9319f, 20.7619f)
                curveTo(7.7036f, 21.2087f, 8.5311f, 21.5514f, 9.3928f, 21.7809f)
                curveTo(9.6231f, 21.8422f, 9.8688f, 21.7903f, 10.0547f, 21.6413f)
                lineTo(11.7975f, 20.25f)
                curveTo(11.9325f, 20.2537f, 12.0675f, 20.2537f, 12.2025f, 20.25f)
                lineTo(13.95f, 21.6488f)
                curveTo(14.1361f, 21.7975f, 14.3817f, 21.849f, 14.6119f, 21.7875f)
                curveTo(15.4738f, 21.5582f, 16.3014f, 21.2152f, 17.0728f, 20.7675f)
                curveTo(17.2775f, 20.6486f, 17.4141f, 20.4401f, 17.4412f, 20.205f)
                lineTo(17.6887f, 17.9813f)
                curveTo(17.7862f, 17.8888f, 17.88f, 17.795f, 17.97f, 17.7f)
                lineTo(20.1994f, 17.4375f)
                curveTo(20.4347f, 17.4101f, 20.6432f, 17.2732f, 20.7619f, 17.0681f)
                curveTo(21.2087f, 16.2964f, 21.5514f, 15.4689f, 21.7809f, 14.6072f)
                curveTo(21.8422f, 14.3769f, 21.7903f, 14.1312f, 21.6413f, 13.9453f)
                lineTo(20.25f, 12.2025f)
                close()
                moveTo(18.7406f, 11.5931f)
                curveTo(18.7566f, 11.8641f, 18.7566f, 12.1359f, 18.7406f, 12.4069f)
                curveTo(18.7295f, 12.5924f, 18.7876f, 12.7755f, 18.9037f, 12.9206f)
                lineTo(20.2341f, 14.5828f)
                curveTo(20.0814f, 15.0679f, 19.886f, 15.5385f, 19.65f, 15.9891f)
                lineTo(17.5312f, 16.2291f)
                curveTo(17.3467f, 16.2495f, 17.1764f, 16.3377f, 17.0531f, 16.4766f)
                curveTo(16.8727f, 16.6795f, 16.6805f, 16.8717f, 16.4775f, 17.0522f)
                curveTo(16.3387f, 17.1754f, 16.2505f, 17.3458f, 16.23f, 17.5303f)
                lineTo(15.9947f, 19.6472f)
                curveTo(15.5442f, 19.8833f, 15.0736f, 20.0787f, 14.5884f, 20.2313f)
                lineTo(12.9253f, 18.9009f)
                curveTo(12.7922f, 18.7946f, 12.6269f, 18.7367f, 12.4566f, 18.7369f)
                horizontalLineTo(12.4116f)
                curveTo(12.1405f, 18.7528f, 11.8688f, 18.7528f, 11.5978f, 18.7369f)
                curveTo(11.4123f, 18.7257f, 11.2292f, 18.7838f, 11.0841f, 18.9f)
                lineTo(9.4172f, 20.2313f)
                curveTo(8.9321f, 20.0786f, 8.4615f, 19.8831f, 8.0109f, 19.6472f)
                lineTo(7.7709f, 17.5312f)
                curveTo(7.7505f, 17.3467f, 7.6623f, 17.1764f, 7.5234f, 17.0531f)
                curveTo(7.3205f, 16.8727f, 7.1283f, 16.6805f, 6.9478f, 16.4775f)
                curveTo(6.8246f, 16.3387f, 6.6542f, 16.2505f, 6.4697f, 16.23f)
                lineTo(4.3528f, 15.9937f)
                curveTo(4.1167f, 15.5433f, 3.9213f, 15.0727f, 3.7687f, 14.5875f)
                lineTo(5.0991f, 12.9244f)
                curveTo(5.2152f, 12.7793f, 5.2734f, 12.5962f, 5.2622f, 12.4106f)
                curveTo(5.2463f, 12.1396f, 5.2463f, 11.8679f, 5.2622f, 11.5969f)
                curveTo(5.2734f, 11.4113f, 5.2152f, 11.2282f, 5.0991f, 11.0831f)
                lineTo(3.7687f, 9.4172f)
                curveTo(3.9214f, 8.9321f, 4.1168f, 8.4615f, 4.3528f, 8.0109f)
                lineTo(6.4688f, 7.7709f)
                curveTo(6.6533f, 7.7505f, 6.8236f, 7.6623f, 6.9469f, 7.5234f)
                curveTo(7.1273f, 7.3205f, 7.3195f, 7.1283f, 7.5225f, 6.9478f)
                curveTo(7.6619f, 6.8245f, 7.7504f, 6.6537f, 7.7709f, 6.4688f)
                lineTo(8.0063f, 4.3528f)
                curveTo(8.4567f, 4.1167f, 8.9273f, 3.9213f, 9.4125f, 3.7687f)
                lineTo(11.0756f, 5.0991f)
                curveTo(11.2207f, 5.2152f, 11.4038f, 5.2734f, 11.5894f, 5.2622f)
                curveTo(11.8604f, 5.2463f, 12.1321f, 5.2463f, 12.4031f, 5.2622f)
                curveTo(12.5887f, 5.2734f, 12.7718f, 5.2152f, 12.9169f, 5.0991f)
                lineTo(14.5828f, 3.7687f)
                curveTo(15.0679f, 3.9214f, 15.5385f, 4.1168f, 15.9891f, 4.3528f)
                lineTo(16.2291f, 6.4688f)
                curveTo(16.2495f, 6.6533f, 16.3377f, 6.8236f, 16.4766f, 6.9469f)
                curveTo(16.6795f, 7.1273f, 16.8717f, 7.3195f, 17.0522f, 7.5225f)
                curveTo(17.1754f, 7.6613f, 17.3458f, 7.7495f, 17.5303f, 7.77f)
                lineTo(19.6472f, 8.0053f)
                curveTo(19.8833f, 8.4558f, 20.0787f, 8.9264f, 20.2313f, 9.4116f)
                lineTo(18.9009f, 11.0747f)
                curveTo(18.7837f, 11.221f, 18.7255f, 11.406f, 18.7378f, 11.5931f)
                horizontalLineTo(18.7406f)
                close()
            }
        }.build()
    }

    // Back — filled left arrow. Heavier than the outline ChevLeft; used as a screen back affordance.
    val Back: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Back",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            group {
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1.0f,
                    stroke = null,
                    strokeAlpha = 1.0f,
                    strokeLineWidth = 1.0f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Miter,
                    strokeLineMiter = 1.0f,
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(21f, 12f)
                    curveTo(21f, 12.4142f, 20.6642f, 12.75f, 20.25f, 12.75f)
                    horizontalLineTo(5.56031f)
                    lineTo(11.0306f, 18.2194f)
                    curveTo(11.3237f, 18.5124f, 11.3237f, 18.9876f, 11.0306f, 19.2806f)
                    curveTo(10.7376f, 19.5737f, 10.2624f, 19.5737f, 9.9694f, 19.2806f)
                    lineTo(3.21937f, 12.5306f)
                    curveTo(3.0785f, 12.3899f, 2.9994f, 12.1991f, 2.9994f, 12f)
                    curveTo(2.9994f, 11.8009f, 3.0785f, 11.6101f, 3.2194f, 11.4694f)
                    lineTo(9.96937f, 4.71938f)
                    curveTo(10.2624f, 4.4263f, 10.7376f, 4.4263f, 11.0306f, 4.7194f)
                    curveTo(11.3237f, 5.0124f, 11.3237f, 5.4876f, 11.0306f, 5.7806f)
                    lineTo(5.56031f, 11.25f)
                    horizontalLineTo(20.25f)
                    curveTo(20.6642f, 11.25f, 21f, 11.5858f, 21f, 12f)
                    close()
                }
            }
        }.build()
    }

    // Arrow right — filled. Heavier than ChevRight; used as a row affordance.
    val ArrowRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.ArrowRight",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            group {
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1.0f,
                    stroke = null,
                    strokeAlpha = 1.0f,
                    strokeLineWidth = 1.0f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Miter,
                    strokeLineMiter = 1.0f,
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(20.7806f, 12.5306f)
                    lineTo(14.0306f, 19.2806f)
                    curveTo(13.7376f, 19.5737f, 13.2624f, 19.5737f, 12.9694f, 19.2806f)
                    curveTo(12.6763f, 18.9876f, 12.6763f, 18.5124f, 12.9694f, 18.2194f)
                    lineTo(18.4397f, 12.75f)
                    horizontalLineTo(3.75f)
                    curveTo(3.3358f, 12.75f, 3f, 12.4142f, 3f, 12f)
                    curveTo(3f, 11.5858f, 3.3358f, 11.25f, 3.75f, 11.25f)
                    horizontalLineTo(18.4397f)
                    lineTo(12.9694f, 5.78062f)
                    curveTo(12.6763f, 5.4876f, 12.6763f, 5.0124f, 12.9694f, 4.7194f)
                    curveTo(13.2624f, 4.4263f, 13.7376f, 4.4263f, 14.0306f, 4.7194f)
                    lineTo(20.7806f, 11.4694f)
                    curveTo(20.9215f, 11.6101f, 21.0006f, 11.8009f, 21.0006f, 12f)
                    curveTo(21.0006f, 12.1991f, 20.9215f, 12.3899f, 20.7806f, 12.5306f)
                    close()
                }
            }
        }.build()
    }

    // Delete — trash can.
    val Delete: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Delete",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            group {
                // Trash can body
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1.0f,
                    stroke = null,
                    strokeAlpha = 1.0f,
                    strokeLineWidth = 1.0f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Miter,
                    strokeLineMiter = 1.0f,
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(6f, 19f)
                    curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f)
                    horizontalLineTo(16f)
                    curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f)
                    verticalLineTo(7f)
                    horizontalLineTo(6f)
                    verticalLineTo(19f)
                    close()
                    moveTo(8f, 9f)
                    horizontalLineTo(16f)
                    verticalLineTo(19f)
                    horizontalLineTo(8f)
                    verticalLineTo(9f)
                    close()
                }
                
                // Trash can lid
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1.0f,
                    stroke = null,
                    strokeAlpha = 1.0f,
                    strokeLineWidth = 1.0f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Miter,
                    strokeLineMiter = 1.0f,
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(15f, 3f)
                    horizontalLineTo(9f)
                    curveTo(8.45f, 3f, 8f, 3.45f, 8f, 4f)
                    verticalLineTo(5f)
                    horizontalLineTo(16f)
                    verticalLineTo(4f)
                    curveTo(16f, 3.45f, 15.55f, 3f, 15f, 3f)
                    close()
                }
                
                // Delete lines
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1.0f,
                    stroke = null,
                    strokeAlpha = 1.0f,
                    strokeLineWidth = 1.0f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Miter,
                    strokeLineMiter = 1.0f,
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(19f, 5f)
                    horizontalLineTo(5f)
                    verticalLineTo(7f)
                    horizontalLineTo(19f)
                    verticalLineTo(5f)
                    close()
                }
                
                // Vertical line 1
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1.0f,
                    stroke = null,
                    strokeAlpha = 1.0f,
                    strokeLineWidth = 1.0f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Miter,
                    strokeLineMiter = 1.0f,
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(10f, 10f)
                    verticalLineTo(18f)
                    horizontalLineTo(11f)
                    verticalLineTo(10f)
                    horizontalLineTo(10f)
                    close()
                }
                
                // Vertical line 2
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1.0f,
                    stroke = null,
                    strokeAlpha = 1.0f,
                    strokeLineWidth = 1.0f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Miter,
                    strokeLineMiter = 1.0f,
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(13f, 10f)
                    verticalLineTo(18f)
                    horizontalLineTo(14f)
                    verticalLineTo(10f)
                    horizontalLineTo(13f)
                    close()
                }
            }
        }.build()
    }

    // Cross, filled — the search-field clear affordance. See also the outline Cross.
    val CrossFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.CrossFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            group {
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1.0f,
                    stroke = null,
                    strokeAlpha = 1.0f,
                    strokeLineWidth = 1.0f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Miter,
                    strokeLineMiter = 1.0f,
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(15.5306f, 9.53063f)
                    lineTo(13.0603f, 12f)
                    lineTo(15.5306f, 14.4694f)
                    curveTo(15.8237f, 14.7624f, 15.8237f, 15.2376f, 15.5306f, 15.5306f)
                    curveTo(15.2376f, 15.8237f, 14.7624f, 15.8237f, 14.4694f, 15.5306f)
                    lineTo(12f, 13.0603f)
                    lineTo(9.53063f, 15.5306f)
                    curveTo(9.2376f, 15.8237f, 8.7624f, 15.8237f, 8.4694f, 15.5306f)
                    curveTo(8.1763f, 15.2376f, 8.1763f, 14.7624f, 8.4694f, 14.4694f)
                    lineTo(10.9397f, 12f)
                    lineTo(8.46937f, 9.53063f)
                    curveTo(8.1763f, 9.2376f, 8.1763f, 8.7624f, 8.4694f, 8.4694f)
                    curveTo(8.7624f, 8.1763f, 9.2376f, 8.1763f, 9.5306f, 8.4694f)
                    lineTo(12f, 10.9397f)
                    lineTo(14.4694f, 8.46937f)
                    curveTo(14.7624f, 8.1763f, 15.2376f, 8.1763f, 15.5306f, 8.4694f)
                    curveTo(15.8237f, 8.7624f, 15.8237f, 9.2376f, 15.5306f, 9.5306f)
                    close()
                    moveTo(21.75f, 12f)
                    curveTo(21.75f, 17.3848f, 17.3848f, 21.75f, 12f, 21.75f)
                    curveTo(6.6152f, 21.75f, 2.25f, 17.3848f, 2.25f, 12f)
                    curveTo(2.25f, 6.6152f, 6.6152f, 2.25f, 12f, 2.25f)
                    curveTo(17.3824f, 2.2557f, 21.7443f, 6.6176f, 21.75f, 12f)
                    close()
                    moveTo(20.25f, 12f)
                    curveTo(20.25f, 7.4436f, 16.5563f, 3.75f, 12f, 3.75f)
                    curveTo(7.4436f, 3.75f, 3.75f, 7.4436f, 3.75f, 12f)
                    curveTo(3.75f, 16.5563f, 7.4436f, 20.25f, 12f, 20.25f)
                    curveTo(16.5542f, 20.2448f, 20.2448f, 16.5542f, 20.25f, 12f)
                    close()
                }
            }
        }.build()
    }

    // Favorites — bottom-bar glyph, unselected.
    val Favorites: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.Favorites",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            group {
                path(fill = SolidColor(Color.Black), stroke = null, strokeLineWidth = 0.0f,
                        strokeLineCap = StrokeCap.Butt, strokeLineJoin = StrokeJoin.Miter, strokeLineMiter = 4.0f,
                        pathFillType = PathFillType.EvenOdd) {
                    moveTo(17.25f, 3.0f)
                    horizontalLineTo(6.75f)
                    curveTo(5.9216f, 3.0f, 5.25f, 3.6716f, 5.25f, 4.5f)
                    verticalLineTo(21.0f)
                    curveTo(5.2501f, 21.2726f, 5.3981f, 21.5236f, 5.6366f, 21.6557f)
                    curveTo(5.875f, 21.7878f, 6.1664f, 21.7801f, 6.3975f, 21.6356f)
                    lineTo(12.0f, 18.1341f)
                    lineTo(17.6034f, 21.6356f)
                    curveTo(17.8345f, 21.7796f, 18.1255f, 21.787f, 18.3636f, 21.655f)
                    curveTo(18.6018f, 21.523f, 18.7497f, 21.2723f, 18.75f, 21.0f)
                    verticalLineTo(4.5f)
                    curveTo(18.75f, 3.6716f, 18.0784f, 3.0f, 17.25f, 3.0f)
                    close()
                    moveTo(17.25f, 4.5f)
                    verticalLineTo(15.1472f)
                    lineTo(12.3966f, 12.1144f)
                    curveTo(12.1534f, 11.9624f, 11.8448f, 11.9624f, 11.6016f, 12.1144f)
                    lineTo(6.75f, 15.1462f)
                    verticalLineTo(4.5f)
                    horizontalLineTo(17.25f)
                    close()
                    moveTo(12.3966f, 16.6144f)
                    curveTo(12.1534f, 16.4624f, 11.8448f, 16.4624f, 11.6016f, 16.6144f)
                    lineTo(6.75f, 19.6472f)
                    verticalLineTo(16.9153f)
                    lineTo(12.0f, 13.6341f)
                    lineTo(17.25f, 16.9153f)
                    verticalLineTo(19.6472f)
                    lineTo(12.3966f, 16.6144f)
                    close()
                }
            }
        }.build()
    }

    // Favorites — bottom-bar glyph, selected.
    val FavoritesSelected: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.FavoritesSelected",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black), stroke = null, strokeLineWidth = 0.0f,
                    strokeLineCap = StrokeCap.Butt, strokeLineJoin = StrokeJoin.Miter, strokeLineMiter = 4.0f,
                    pathFillType = PathFillType.NonZero) {
                moveTo(17.25f, 4.5f)
                verticalLineTo(15.1472f)
                lineTo(12.3966f, 12.1144f)
                curveTo(12.1534f, 11.9624f, 11.8448f, 11.9624f, 11.6016f, 12.1144f)
                lineTo(6.75f, 15.1462f)
                verticalLineTo(4.5f)
                horizontalLineTo(17.25f)
                close()
            }
            path(fill = SolidColor(Color.Black), stroke = null, strokeLineWidth = 0.0f,
                    strokeLineCap = StrokeCap.Butt, strokeLineJoin = StrokeJoin.Miter, strokeLineMiter = 4.0f,
                    pathFillType = PathFillType.EvenOdd) {
                moveTo(17.25f, 3.0f)
                horizontalLineTo(6.75f)
                curveTo(5.9216f, 3.0f, 5.25f, 3.6716f, 5.25f, 4.5f)
                verticalLineTo(21.0f)
                curveTo(5.2501f, 21.2726f, 5.3981f, 21.5236f, 5.6366f, 21.6557f)
                curveTo(5.875f, 21.7878f, 6.1664f, 21.7801f, 6.3975f, 21.6356f)
                lineTo(12.0f, 18.1341f)
                lineTo(17.6034f, 21.6356f)
                curveTo(17.8345f, 21.7796f, 18.1255f, 21.787f, 18.3636f, 21.655f)
                curveTo(18.6018f, 21.523f, 18.7497f, 21.2723f, 18.75f, 21.0f)
                verticalLineTo(4.5f)
                curveTo(18.75f, 3.6716f, 18.0784f, 3.0f, 17.25f, 3.0f)
                close()
                moveTo(17.25f, 15.1472f)
                verticalLineTo(4.5f)
                horizontalLineTo(6.75f)
                verticalLineTo(15.1462f)
                lineTo(11.6016f, 12.1144f)
                curveTo(11.8448f, 11.9624f, 12.1534f, 11.9624f, 12.3966f, 12.1144f)
                lineTo(17.25f, 15.1472f)
                close()
                moveTo(11.6016f, 16.6144f)
                curveTo(11.8448f, 16.4624f, 12.1534f, 16.4624f, 12.3966f, 16.6144f)
                lineTo(17.25f, 19.6472f)
                verticalLineTo(16.9153f)
                lineTo(12.0f, 13.6341f)
                lineTo(6.75f, 16.9153f)
                verticalLineTo(19.6472f)
                lineTo(11.6016f, 16.6144f)
                close()
            }
        }.build()
    }

    // Home — bottom-bar glyph, selected. Pairs with the outline Home.
    val HomeSelected: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.HomeSelected",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            group {
                path(fill = SolidColor(Color.Black), stroke = null, strokeLineWidth = 0.0f,
                    strokeLineCap = StrokeCap.Butt, strokeLineJoin = StrokeJoin.Miter, strokeLineMiter = 4.0f,
                    pathFillType = PathFillType.EvenOdd) {
                    moveTo(21.0f, 10.8328f)
                    verticalLineTo(19.5f)
                    curveTo(21.0f, 20.3284f, 20.3284f, 21.0f, 19.5f, 21.0f)
                    horizontalLineTo(15.75f)
                    curveTo(14.9216f, 21.0f, 14.25f, 20.3284f, 14.25f, 19.5f)
                    verticalLineTo(15.75f)
                    curveTo(14.25f, 15.3358f, 13.9142f, 15.0f, 13.5f, 15.0f)
                    horizontalLineTo(10.5f)
                    curveTo(10.0858f, 15.0f, 9.75f, 15.3358f, 9.75f, 15.75f)
                    verticalLineTo(19.5f)
                    curveTo(9.75f, 20.3284f, 9.0784f, 21.0f, 8.25f, 21.0f)
                    horizontalLineTo(4.5f)
                    curveTo(3.6716f, 21.0f, 3.0f, 20.3284f, 3.0f, 19.5f)
                    verticalLineTo(10.8328f)
                    curveTo(2.9999f, 10.4131f, 3.1757f, 10.0125f, 3.4847f, 9.7284f)
                    lineTo(10.9847f, 2.6522f)
                    lineTo(10.995f, 2.6419f)
                    curveTo(11.5672f, 2.1215f, 12.4412f, 2.1215f, 13.0134f, 2.6419f)
                    curveTo(13.0166f, 2.6455f, 13.0201f, 2.649f, 13.0238f, 2.6522f)
                    lineTo(20.5238f, 9.7284f)
                    curveTo(20.8296f, 10.014f, 21.0022f, 10.4144f, 21.0f, 10.8328f)
                    close()
                }
            }
        }.build()
    }

    // Settings — bottom-bar glyph, selected. Pairs with Settings.
    val SettingsSelected: ImageVector by lazy {
        ImageVector.Builder(
            name = "QIcons.SettingsSelected",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black), stroke = null, strokeLineWidth = 0.0f,
                    strokeLineCap = StrokeCap.Butt, strokeLineJoin = StrokeJoin.Miter, strokeLineMiter = 4.0f,
                    pathFillType = PathFillType.EvenOdd) {
                moveTo(12.0f, 7.5f)
                curveTo(9.5147f, 7.5f, 7.5f, 9.5147f, 7.5f, 12.0f)
                curveTo(7.5f, 14.4853f, 9.5147f, 16.5f, 12.0f, 16.5f)
                curveTo(14.4853f, 16.5f, 16.5f, 14.4853f, 16.5f, 12.0f)
                curveTo(16.4974f, 9.5158f, 14.4842f, 7.5026f, 12.0f, 7.5f)
                close()
                moveTo(12.0f, 15.0f)
                curveTo(10.3431f, 15.0f, 9.0f, 13.6568f, 9.0f, 12.0f)
                curveTo(9.0f, 10.3431f, 10.3431f, 9.0f, 12.0f, 9.0f)
                curveTo(13.6568f, 9.0f, 15.0f, 10.3431f, 15.0f, 12.0f)
                curveTo(15.0f, 13.6568f, 13.6568f, 15.0f, 12.0f, 15.0f)
                close()
                moveTo(20.25f, 12.2025f)
                curveTo(20.2537f, 12.0675f, 20.2537f, 11.9325f, 20.25f, 11.7975f)
                lineTo(21.6487f, 10.05f)
                curveTo(21.7975f, 9.8639f, 21.849f, 9.6183f, 21.7875f, 9.3881f)
                curveTo(21.5582f, 8.5262f, 21.2152f, 7.6986f, 20.7675f, 6.9272f)
                curveTo(20.6486f, 6.7225f, 20.4401f, 6.5859f, 20.205f, 6.5587f)
                lineTo(17.9812f, 6.3112f)
                curveTo(17.8887f, 6.2137f, 17.795f, 6.12f, 17.7f, 6.03f)
                lineTo(17.4375f, 3.8006f)
                curveTo(17.4101f, 3.5653f, 17.2732f, 3.3568f, 17.0681f, 3.2381f)
                curveTo(16.2964f, 2.7912f, 15.4689f, 2.4486f, 14.6072f, 2.219f)
                curveTo(14.3769f, 2.1578f, 14.1312f, 2.2097f, 13.9453f, 2.3587f)
                lineTo(12.2025f, 3.75f)
                curveTo(12.0675f, 3.75f, 11.9325f, 3.75f, 11.7975f, 3.75f)
                lineTo(10.05f, 2.354f)
                curveTo(9.8639f, 2.2053f, 9.6183f, 2.1538f, 9.3881f, 2.2153f)
                curveTo(8.5263f, 2.445f, 7.6988f, 2.788f, 6.9272f, 3.2353f)
                curveTo(6.7225f, 3.3542f, 6.5859f, 3.5627f, 6.5587f, 3.7978f)
                lineTo(6.3112f, 6.0253f)
                curveTo(6.2137f, 6.1184f, 6.12f, 6.2122f, 6.03f, 6.3066f)
                lineTo(3.8006f, 6.5625f)
                curveTo(3.5653f, 6.5899f, 3.3568f, 6.7268f, 3.2381f, 6.9319f)
                curveTo(2.7912f, 7.7036f, 2.4486f, 8.5311f, 2.219f, 9.3928f)
                curveTo(2.1578f, 9.6231f, 2.2097f, 9.8688f, 2.3587f, 10.0547f)
                lineTo(3.75f, 11.7975f)
                curveTo(3.75f, 11.9325f, 3.75f, 12.0675f, 3.75f, 12.2025f)
                lineTo(2.354f, 13.95f)
                curveTo(2.2053f, 14.1361f, 2.1538f, 14.3817f, 2.2153f, 14.6119f)
                curveTo(2.4446f, 15.4738f, 2.7876f, 16.3014f, 3.2353f, 17.0728f)
                curveTo(3.3542f, 17.2775f, 3.5627f, 17.4141f, 3.7978f, 17.4412f)
                lineTo(6.0216f, 17.6887f)
                curveTo(6.1147f, 17.7862f, 6.2084f, 17.88f, 6.3028f, 17.97f)
                lineTo(6.5625f, 20.1994f)
                curveTo(6.5899f, 20.4347f, 6.7268f, 20.6432f, 6.9319f, 20.7619f)
                curveTo(7.7036f, 21.2087f, 8.5311f, 21.5514f, 9.3928f, 21.7809f)
                curveTo(9.6231f, 21.8422f, 9.8688f, 21.7903f, 10.0547f, 21.6412f)
                lineTo(11.7975f, 20.25f)
                curveTo(11.9325f, 20.2537f, 12.0675f, 20.2537f, 12.2025f, 20.25f)
                lineTo(13.95f, 21.6487f)
                curveTo(14.1361f, 21.7975f, 14.3817f, 21.849f, 14.6119f, 21.7875f)
                curveTo(15.4738f, 21.5582f, 16.3014f, 21.2152f, 17.0728f, 20.7675f)
                curveTo(17.2775f, 20.6486f, 17.4141f, 20.4401f, 17.4412f, 20.205f)
                lineTo(17.6887f, 17.9812f)
                curveTo(17.7862f, 17.8887f, 17.88f, 17.795f, 17.97f, 17.7f)
                lineTo(20.1994f, 17.4375f)
                curveTo(20.4347f, 17.4101f, 20.6432f, 17.2732f, 20.7619f, 17.0681f)
                curveTo(21.2087f, 16.2964f, 21.5514f, 15.4689f, 21.7809f, 14.6072f)
                curveTo(21.8422f, 14.3769f, 21.7903f, 14.1312f, 21.6412f, 13.9453f)
                lineTo(20.25f, 12.2025f)
                close()
                moveTo(18.7406f, 11.5931f)
                curveTo(18.7566f, 11.8641f, 18.7566f, 12.1358f, 18.7406f, 12.4069f)
                curveTo(18.7294f, 12.5924f, 18.7876f, 12.7755f, 18.9037f, 12.9206f)
                lineTo(20.2341f, 14.5828f)
                curveTo(20.0814f, 15.0679f, 19.8859f, 15.5385f, 19.65f, 15.9891f)
                lineTo(17.5312f, 16.2291f)
                curveTo(17.3467f, 16.2495f, 17.1764f, 16.3377f, 17.0531f, 16.4766f)
                curveTo(16.8727f, 16.6795f, 16.6805f, 16.8717f, 16.4775f, 17.0522f)
                curveTo(16.3387f, 17.1754f, 16.2505f, 17.3458f, 16.23f, 17.5303f)
                lineTo(15.9947f, 19.6472f)
                curveTo(15.5442f, 19.8832f, 15.0736f, 20.0787f, 14.5884f, 20.2312f)
                lineTo(12.9253f, 18.9009f)
                curveTo(12.7922f, 18.7946f, 12.6269f, 18.7367f, 12.4566f, 18.7369f)
                horizontalLineTo(12.4116f)
                curveTo(12.1405f, 18.7528f, 11.8688f, 18.7528f, 11.5978f, 18.7369f)
                curveTo(11.4123f, 18.7257f, 11.2292f, 18.7838f, 11.0841f, 18.9f)
                lineTo(9.4172f, 20.2312f)
                curveTo(8.932f, 20.0786f, 8.4614f, 19.8831f, 8.0109f, 19.6472f)
                lineTo(7.7709f, 17.5312f)
                curveTo(7.7505f, 17.3467f, 7.6623f, 17.1764f, 7.5234f, 17.0531f)
                curveTo(7.3205f, 16.8727f, 7.1283f, 16.6805f, 6.9478f, 16.4775f)
                curveTo(6.8246f, 16.3387f, 6.6542f, 16.2505f, 6.4697f, 16.23f)
                lineTo(4.3528f, 15.9937f)
                curveTo(4.1167f, 15.5433f, 3.9213f, 15.0727f, 3.7687f, 14.5875f)
                lineTo(5.0991f, 12.9244f)
                curveTo(5.2152f, 12.7792f, 5.2733f, 12.5962f, 5.2622f, 12.4106f)
                curveTo(5.2462f, 12.1396f, 5.2462f, 11.8679f, 5.2622f, 11.5969f)
                curveTo(5.2733f, 11.4113f, 5.2152f, 11.2282f, 5.0991f, 11.0831f)
                lineTo(3.7687f, 9.4172f)
                curveTo(3.9214f, 8.932f, 4.1168f, 8.4614f, 4.3528f, 8.0109f)
                lineTo(6.4687f, 7.7709f)
                curveTo(6.6533f, 7.7505f, 6.8236f, 7.6623f, 6.9469f, 7.5234f)
                curveTo(7.1273f, 7.3205f, 7.3195f, 7.1283f, 7.5225f, 6.9478f)
                curveTo(7.6619f, 6.8245f, 7.7504f, 6.6537f, 7.7709f, 6.4687f)
                lineTo(8.0062f, 4.3528f)
                curveTo(8.4567f, 4.1167f, 8.9273f, 3.9213f, 9.4125f, 3.7687f)
                lineTo(11.0756f, 5.0991f)
                curveTo(11.2207f, 5.2152f, 11.4038f, 5.2733f, 11.5894f, 5.2622f)
                curveTo(11.8604f, 5.2462f, 12.1321f, 5.2462f, 12.4031f, 5.2622f)
                curveTo(12.5887f, 5.2733f, 12.7717f, 5.2152f, 12.9169f, 5.0991f)
                lineTo(14.5828f, 3.7687f)
                curveTo(15.0679f, 3.9214f, 15.5385f, 4.1168f, 15.9891f, 4.3528f)
                lineTo(16.2291f, 6.4687f)
                curveTo(16.2495f, 6.6533f, 16.3377f, 6.8236f, 16.4766f, 6.9469f)
                curveTo(16.6795f, 7.1273f, 16.8717f, 7.3195f, 17.0522f, 7.5225f)
                curveTo(17.1754f, 7.6613f, 17.3458f, 7.7495f, 17.5303f, 7.77f)
                lineTo(19.6472f, 8.0053f)
                curveTo(19.8832f, 8.4558f, 20.0787f, 8.9264f, 20.2312f, 9.4115f)
                lineTo(18.9009f, 11.0747f)
                curveTo(18.7836f, 11.221f, 18.7254f, 11.406f, 18.7378f, 11.5931f)
                horizontalLineTo(18.7406f)
                close()
            }
            path(fill = SolidColor(Color.Black), stroke = null, strokeLineWidth = 0.0f,
                    strokeLineCap = StrokeCap.Butt, strokeLineJoin = StrokeJoin.Miter, strokeLineMiter = 4.0f,
                    pathFillType = PathFillType.EvenOdd) {
                moveTo(18.7406f, 11.5931f)
                curveTo(18.7566f, 11.8641f, 18.7566f, 12.1358f, 18.7406f, 12.4069f)
                curveTo(18.7294f, 12.5924f, 18.7876f, 12.7755f, 18.9037f, 12.9206f)
                lineTo(20.2341f, 14.5828f)
                curveTo(20.0814f, 15.0679f, 19.8859f, 15.5385f, 19.65f, 15.9891f)
                lineTo(17.5312f, 16.2291f)
                curveTo(17.3467f, 16.2495f, 17.1764f, 16.3377f, 17.0531f, 16.4766f)
                curveTo(16.8727f, 16.6795f, 16.6805f, 16.8717f, 16.4775f, 17.0522f)
                curveTo(16.3387f, 17.1754f, 16.2505f, 17.3458f, 16.23f, 17.5303f)
                lineTo(15.9947f, 19.6472f)
                curveTo(15.5442f, 19.8832f, 15.0736f, 20.0787f, 14.5884f, 20.2312f)
                lineTo(12.9253f, 18.9009f)
                curveTo(12.7922f, 18.7946f, 12.6269f, 18.7367f, 12.4566f, 18.7369f)
                horizontalLineTo(12.4116f)
                curveTo(12.1405f, 18.7528f, 11.8688f, 18.7528f, 11.5978f, 18.7369f)
                curveTo(11.4123f, 18.7257f, 11.2292f, 18.7838f, 11.0841f, 18.9f)
                lineTo(9.4172f, 20.2312f)
                curveTo(8.932f, 20.0786f, 8.4614f, 19.8831f, 8.0109f, 19.6472f)
                lineTo(7.7709f, 17.5312f)
                curveTo(7.7505f, 17.3467f, 7.6623f, 17.1764f, 7.5234f, 17.0531f)
                curveTo(7.3205f, 16.8727f, 7.1283f, 16.6805f, 6.9478f, 16.4775f)
                curveTo(6.8246f, 16.3387f, 6.6542f, 16.2505f, 6.4697f, 16.23f)
                lineTo(4.3528f, 15.9937f)
                curveTo(4.1167f, 15.5433f, 3.9213f, 15.0727f, 3.7687f, 14.5875f)
                lineTo(5.0991f, 12.9244f)
                curveTo(5.2152f, 12.7792f, 5.2733f, 12.5962f, 5.2622f, 12.4106f)
                curveTo(5.2462f, 12.1396f, 5.2462f, 11.8679f, 5.2622f, 11.5969f)
                curveTo(5.2733f, 11.4113f, 5.2152f, 11.2282f, 5.0991f, 11.0831f)
                lineTo(3.7687f, 9.4172f)
                curveTo(3.9214f, 8.932f, 4.1168f, 8.4614f, 4.3528f, 8.0109f)
                lineTo(6.4687f, 7.7709f)
                curveTo(6.6533f, 7.7505f, 6.8236f, 7.6623f, 6.9469f, 7.5234f)
                curveTo(7.1273f, 7.3205f, 7.3195f, 7.1283f, 7.5225f, 6.9478f)
                curveTo(7.6619f, 6.8245f, 7.7504f, 6.6537f, 7.7709f, 6.4687f)
                lineTo(8.0062f, 4.3528f)
                curveTo(8.4567f, 4.1167f, 8.9273f, 3.9213f, 9.4125f, 3.7687f)
                lineTo(11.0756f, 5.0991f)
                curveTo(11.2207f, 5.2152f, 11.4038f, 5.2733f, 11.5894f, 5.2622f)
                curveTo(11.8604f, 5.2462f, 12.1321f, 5.2462f, 12.4031f, 5.2622f)
                curveTo(12.5887f, 5.2733f, 12.7717f, 5.2152f, 12.9169f, 5.0991f)
                lineTo(14.5828f, 3.7687f)
                curveTo(15.0679f, 3.9214f, 15.5385f, 4.1168f, 15.9891f, 4.3528f)
                lineTo(16.2291f, 6.4687f)
                curveTo(16.2495f, 6.6533f, 16.3377f, 6.8236f, 16.4766f, 6.9469f)
                curveTo(16.6795f, 7.1273f, 16.8717f, 7.3195f, 17.0522f, 7.5225f)
                curveTo(17.1754f, 7.6613f, 17.3458f, 7.7495f, 17.5303f, 7.77f)
                lineTo(19.6472f, 8.0053f)
                curveTo(19.8832f, 8.4558f, 20.0787f, 8.9264f, 20.2312f, 9.4115f)
                lineTo(18.9009f, 11.0747f)
                curveTo(18.7836f, 11.221f, 18.7254f, 11.406f, 18.7378f, 11.5931f)
                horizontalLineTo(18.7406f)
                close()
                moveTo(7.5f, 12.0f)
                curveTo(7.5f, 9.5147f, 9.5147f, 7.5f, 12.0f, 7.5f)
                curveTo(14.4842f, 7.5026f, 16.4974f, 9.5158f, 16.5f, 12.0f)
                curveTo(16.5f, 14.4853f, 14.4853f, 16.5f, 12.0f, 16.5f)
                curveTo(9.5147f, 16.5f, 7.5f, 14.4853f, 7.5f, 12.0f)
                close()
            }
        }.build()
    }
}
