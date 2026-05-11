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

public val IconApple: ImageVector
    get() {
        if (_apple != null) {
            return _apple!!
        }
        _apple = Builder(name = "Apple", defaultWidth = 21.0.dp, defaultHeight = 20.0.dp,
                viewportWidth = 21.0f, viewportHeight = 20.0f).apply {
            group {
                path(fill = SolidColor(Color(0xFF0D141C)), stroke = null, strokeLineWidth = 0.0f,
                        strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                        pathFillType = EvenOdd) {
                    moveTo(17.9453f, 13.2492f)
                    curveTo(17.8984f, 13.1421f, 17.8227f, 13.0501f, 17.7266f, 12.9836f)
                    curveTo(16.4008f, 12.0727f, 16.125f, 10.5188f, 16.125f, 9.375f)
                    curveTo(16.125f, 7.9945f, 17.1773f, 6.7922f, 17.8047f, 6.1977f)
                    curveTo(17.9294f, 6.0796f, 18.0f, 5.9155f, 18.0f, 5.7438f)
                    curveTo(18.0f, 5.572f, 17.9294f, 5.4079f, 17.8047f, 5.2898f)
                    curveTo(16.8141f, 4.3547f, 15.1734f, 3.75f, 13.625f, 3.75f)
                    curveTo(12.5127f, 3.7508f, 11.4254f, 4.0806f, 10.5f, 4.6977f)
                    curveTo(8.2731f, 3.2044f, 5.2996f, 3.5024f, 3.4133f, 5.4078f)
                    curveTo(2.3087f, 6.5354f, 1.7086f, 8.0627f, 1.75f, 9.6406f)
                    curveTo(1.8125f, 12.3034f, 2.9425f, 14.8294f, 4.8859f, 16.6508f)
                    curveTo(5.4655f, 17.1983f, 6.2332f, 17.5023f, 7.0305f, 17.5f)
                    horizontalLineTo(13.8805f)
                    curveTo(14.742f, 17.5016f, 15.5657f, 17.1461f, 16.1555f, 16.518f)
                    curveTo(16.6959f, 15.9363f, 17.1634f, 15.2909f, 17.5477f, 14.5961f)
                    curveTo(18.0961f, 13.5938f, 18.0258f, 13.4375f, 17.9453f, 13.2492f)
                    close()
                    moveTo(15.2398f, 15.6664f)
                    curveTo(14.8872f, 16.0409f, 14.3949f, 16.2522f, 13.8805f, 16.25f)
                    horizontalLineTo(7.0305f)
                    curveTo(6.5529f, 16.2515f, 6.0931f, 16.0694f, 5.7461f, 15.7414f)
                    curveTo(4.0449f, 14.1487f, 3.0554f, 11.9391f, 3.0f, 9.6094f)
                    curveTo(2.9655f, 8.3713f, 3.4349f, 7.1723f, 4.3008f, 6.2867f)
                    curveTo(5.1097f, 5.4603f, 6.2186f, 4.9962f, 7.375f, 5.0f)
                    horizontalLineTo(7.4359f)
                    curveTo(8.4096f, 5.0103f, 9.3514f, 5.3482f, 10.1094f, 5.9594f)
                    curveTo(10.3377f, 6.1422f, 10.6623f, 6.1422f, 10.8906f, 5.9594f)
                    curveTo(11.6649f, 5.3351f, 12.6304f, 4.9964f, 13.625f, 5.0f)
                    curveTo(14.6182f, 5.0115f, 15.5898f, 5.2909f, 16.4375f, 5.8086f)
                    curveTo(15.4219f, 6.943f, 14.875f, 8.1891f, 14.875f, 9.375f)
                    curveTo(14.875f, 11.232f, 15.4719f, 12.7133f, 16.6078f, 13.6953f)
                    curveTo(16.2501f, 14.4154f, 15.7893f, 15.0794f, 15.2398f, 15.6664f)
                    close()
                    moveTo(10.518f, 2.3438f)
                    curveTo(10.8745f, 0.9629f, 12.1207f, -0.0014f, 13.5469f, 0.0f)
                    horizontalLineTo(13.625f)
                    curveTo(13.9702f, 0.0f, 14.25f, 0.2798f, 14.25f, 0.625f)
                    curveTo(14.25f, 0.9702f, 13.9702f, 1.25f, 13.625f, 1.25f)
                    horizontalLineTo(13.5469f)
                    curveTo(12.6918f, 1.2499f, 11.945f, 1.8283f, 11.7312f, 2.6563f)
                    curveTo(11.645f, 2.9906f, 11.3039f, 3.1918f, 10.9695f, 3.1055f)
                    curveTo(10.6351f, 3.0192f, 10.434f, 2.6781f, 10.5203f, 2.3438f)
                    horizontalLineTo(10.518f)
                    close()
                }
            }
        }
        .build()
        return _apple!!
    }

private var _apple: ImageVector? = null
