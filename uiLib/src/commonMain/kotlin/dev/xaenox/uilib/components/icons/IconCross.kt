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

private var _IconCross: ImageVector? = null

val IconCross: ImageVector
    get() {
        if (_IconCross != null) {
            return _IconCross!!
        }
        _IconCross = ImageVector.Builder(
            name = "IconCross",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            group {
                path(
                    fill = SolidColor(Color(0xFF637087)),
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
        return _IconCross!!
    }

