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

private var _IconBack: ImageVector? = null

val IconBack: ImageVector
    get() {
        if (_IconBack != null) {
            return _IconBack!!
        }
        _IconBack = ImageVector.Builder(
            name = "IconBack",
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
        return _IconBack!!
    }

