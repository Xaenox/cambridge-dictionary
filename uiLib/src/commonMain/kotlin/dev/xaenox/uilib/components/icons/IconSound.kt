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


private var _IconSound: ImageVector? = null

val IconSound: ImageVector
    get() {
        if (_IconSound != null) {
            return _IconSound!!
        }
        _IconSound = ImageVector.Builder(
            name = "IconSound",
            defaultWidth = 24.dp,
            defaultHeight = 25.dp,
            viewportWidth = 24f,
            viewportHeight = 25f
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
                    moveTo(14.5791f, 2.82594f)
                    curveTo(14.3218f, 2.7005f, 14.0155f, 2.7326f, 13.7897f, 2.9084f)
                    lineTo(7.24219f, 8f)
                    horizontalLineTo(3f)
                    curveTo(2.1716f, 8f, 1.5f, 8.6716f, 1.5f, 9.5f)
                    verticalLineTo(15.5f)
                    curveTo(1.5f, 16.3284f, 2.1716f, 17f, 3f, 17f)
                    horizontalLineTo(7.24219f)
                    lineTo(13.7897f, 22.0916f)
                    curveTo(14.0157f, 22.2673f, 14.3221f, 22.299f, 14.5793f, 22.1733f)
                    curveTo(14.8366f, 22.0475f, 14.9998f, 21.7863f, 15f, 21.5f)
                    verticalLineTo(3.5f)
                    curveTo(15f, 3.2133f, 14.8367f, 2.9517f, 14.5791f, 2.8259f)
                    close()
                    moveTo(3f, 9.5f)
                    horizontalLineTo(6.75f)
                    verticalLineTo(15.5f)
                    horizontalLineTo(3f)
                    verticalLineTo(9.5f)
                    close()
                    moveTo(13.5f, 19.9662f)
                    lineTo(8.25f, 15.8834f)
                    verticalLineTo(9.11656f)
                    lineTo(13.5f, 5.03375f)
                    verticalLineTo(19.9662f)
                    close()
                    moveTo(18.5625f, 10.0212f)
                    curveTo(19.8106f, 11.4381f, 19.8106f, 13.5619f, 18.5625f, 14.9788f)
                    curveTo(18.2868f, 15.2817f, 17.8191f, 15.3074f, 17.5118f, 15.0365f)
                    curveTo(17.2046f, 14.7656f, 17.1715f, 14.2983f, 17.4375f, 13.9869f)
                    curveTo(18.1859f, 13.1369f, 18.1859f, 11.8631f, 17.4375f, 11.0131f)
                    curveTo(17.1715f, 10.7017f, 17.2046f, 10.2344f, 17.5118f, 9.9635f)
                    curveTo(17.8191f, 9.6926f, 18.2868f, 9.7183f, 18.5625f, 10.0212f)
                    close()
                    moveTo(23.25f, 12.5f)
                    curveTo(23.2511f, 14.3452f, 22.5711f, 16.1259f, 21.3403f, 17.5006f)
                    curveTo(21.0623f, 17.8014f, 20.5945f, 17.8236f, 20.2893f, 17.5504f)
                    curveTo(19.9841f, 17.2772f, 19.9545f, 16.8098f, 20.2228f, 16.5003f)
                    curveTo(22.2598f, 14.2228f, 22.2598f, 10.7782f, 20.2228f, 8.5006f)
                    curveTo(20.039f, 8.3018f, 19.9767f, 8.0193f, 20.0598f, 7.7615f)
                    curveTo(20.1428f, 7.5038f, 20.3584f, 7.3108f, 20.6237f, 7.2567f)
                    curveTo(20.889f, 7.2026f, 21.1629f, 7.2957f, 21.3403f, 7.5003f)
                    curveTo(22.5714f, 8.8745f, 23.2515f, 10.655f, 23.25f, 12.5f)
                    close()
                }
            }
        }.build()
        return _IconSound!!
    }

