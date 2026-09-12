package dev.xaenox.uilib.components.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private var _IconArrowRight: ImageVector? = null

val IconArrowRight: ImageVector
    get() {
        if (_IconArrowRight != null) {
            return _IconArrowRight!!
        }
        _IconArrowRight = ImageVector.Builder(
            name = "IconArrowRight",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            group {
                path(
                    fill = SolidColor(Color(0xFF121217)),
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
        return _IconArrowRight!!
    }

