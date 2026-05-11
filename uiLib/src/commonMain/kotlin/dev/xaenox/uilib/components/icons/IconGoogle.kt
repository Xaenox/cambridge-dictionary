package dev.xaenox.uilib.components.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.EvenOdd
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

public val IconGoogle: ImageVector
    get() {
        if (_google != null) {
            return _google!!
        }
        _google = Builder(name = "Google", defaultWidth = 21.0.dp, defaultHeight = 20.0.dp,
                viewportWidth = 21.0f, viewportHeight = 20.0f).apply {
            group {
                path(fill = SolidColor(Color(0xFF0D141C)), stroke = null, strokeLineWidth = 0.0f,
                        strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                        pathFillType = EvenOdd) {
                    moveTo(18.0f, 10.0f)
                    curveTo(18.0002f, 13.6456f, 15.3788f, 16.7633f, 11.7873f, 17.3891f)
                    curveTo(8.1958f, 18.0148f, 4.6745f, 15.9673f, 3.4418f, 12.5364f)
                    curveTo(2.209f, 9.1056f, 3.622f, 5.2852f, 6.7904f, 3.482f)
                    curveTo(9.9589f, 1.6789f, 13.9651f, 2.4153f, 16.2852f, 5.2273f)
                    curveTo(16.4371f, 5.3983f, 16.4835f, 5.6386f, 16.4062f, 5.8538f)
                    curveTo(16.3289f, 6.0691f, 16.1401f, 6.2249f, 15.9141f, 6.2601f)
                    curveTo(15.6881f, 6.2953f, 15.461f, 6.2042f, 15.3219f, 6.0227f)
                    curveTo(13.4264f, 3.7244f, 10.1723f, 3.0834f, 7.5468f, 4.491f)
                    curveTo(4.9214f, 5.8987f, 3.6543f, 8.9638f, 4.5195f, 11.8145f)
                    curveTo(5.3848f, 14.6651f, 8.1417f, 16.5089f, 11.1067f, 16.2198f)
                    curveTo(14.0717f, 15.9307f, 16.4205f, 13.5891f, 16.7188f, 10.625f)
                    horizontalLineTo(10.5f)
                    curveTo(10.1548f, 10.625f, 9.875f, 10.3452f, 9.875f, 10.0f)
                    curveTo(9.875f, 9.6548f, 10.1548f, 9.375f, 10.5f, 9.375f)
                    horizontalLineTo(17.375f)
                    curveTo(17.7202f, 9.375f, 18.0f, 9.6548f, 18.0f, 10.0f)
                    close()
                }
            }
        }
        .build()
        return _google!!
    }

private var _google: ImageVector? = null
