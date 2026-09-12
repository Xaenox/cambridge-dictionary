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


private var _IconDelete: ImageVector? = null

val IconDelete: ImageVector
    get() {
        if (_IconDelete != null) {
            return _IconDelete!!
        }
        _IconDelete = ImageVector.Builder(
            name = "IconDelete",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            group {
                // Trash can body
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
                    moveTo(19f, 5f)
                    horizontalLineTo(5f)
                    verticalLineTo(7f)
                    horizontalLineTo(19f)
                    verticalLineTo(5f)
                    close()
                }
                
                // Vertical line 1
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
                    moveTo(10f, 10f)
                    verticalLineTo(18f)
                    horizontalLineTo(11f)
                    verticalLineTo(10f)
                    horizontalLineTo(10f)
                    close()
                }
                
                // Vertical line 2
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
                    moveTo(13f, 10f)
                    verticalLineTo(18f)
                    horizontalLineTo(14f)
                    verticalLineTo(10f)
                    horizontalLineTo(13f)
                    close()
                }
            }
        }.build()
        return _IconDelete!!
    }