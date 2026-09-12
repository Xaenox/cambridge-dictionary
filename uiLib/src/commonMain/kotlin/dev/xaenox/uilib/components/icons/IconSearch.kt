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


private var _IconSearch: ImageVector? = null

val IconSearch: ImageVector
    get() {
        if (_IconSearch != null) {
            return _IconSearch!!
        }
        _IconSearch = ImageVector.Builder(
            name = "IconSearch",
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
                    moveTo(21.5306f, 20.4694f)
                    lineTo(16.8366f, 15.7762f)
                    curveTo(19.6629f, 12.383f, 19.3204f, 7.3669f, 16.0591f, 4.3894f)
                    curveTo(12.7978f, 1.4118f, 7.7713f, 1.526f, 4.6487f, 4.6487f)
                    curveTo(1.526f, 7.7713f, 1.4118f, 12.7978f, 4.3894f, 16.0591f)
                    curveTo(7.3669f, 19.3204f, 12.383f, 19.6629f, 15.7762f, 16.8366f)
                    lineTo(20.4694f, 21.5306f)
                    curveTo(20.7624f, 21.8237f, 21.2376f, 21.8237f, 21.5306f, 21.5306f)
                    curveTo(21.8237f, 21.2376f, 21.8237f, 20.7624f, 21.5306f, 20.4694f)
                    close()
                    moveTo(3.75f, 10.5f)
                    curveTo(3.75f, 6.7721f, 6.7721f, 3.75f, 10.5f, 3.75f)
                    curveTo(14.2279f, 3.75f, 17.25f, 6.7721f, 17.25f, 10.5f)
                    curveTo(17.25f, 14.2279f, 14.2279f, 17.25f, 10.5f, 17.25f)
                    curveTo(6.7738f, 17.2459f, 3.7541f, 14.2262f, 3.75f, 10.5f)
                    close()
                }
            }
        }.build()
        return _IconSearch!!
    }

