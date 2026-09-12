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

private var _IconDropdown: ImageVector? = null

val IconDropdown: ImageVector
    get() {
        if (_IconDropdown != null) {
            return _IconDropdown!!
        }
        _IconDropdown = ImageVector.Builder(
            name = "IconDropdown",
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
                    moveTo(20.0306f, 9.53063f)
                    lineTo(12.5306f, 17.0306f)
                    curveTo(12.3899f, 17.1715f, 12.1991f, 17.2506f, 12f, 17.2506f)
                    curveTo(11.8009f, 17.2506f, 11.6101f, 17.1715f, 11.4694f, 17.0306f)
                    lineTo(3.96937f, 9.53063f)
                    curveTo(3.6763f, 9.2376f, 3.6763f, 8.7624f, 3.9694f, 8.4694f)
                    curveTo(4.2624f, 8.1763f, 4.7376f, 8.1763f, 5.0306f, 8.4694f)
                    lineTo(12f, 15.4397f)
                    lineTo(18.9694f, 8.46937f)
                    curveTo(19.2624f, 8.1763f, 19.7376f, 8.1763f, 20.0306f, 8.4694f)
                    curveTo(20.3237f, 8.7624f, 20.3237f, 9.2376f, 20.0306f, 9.5306f)
                    close()
                }
            }
        }.build()
        return _IconDropdown!!
    }

