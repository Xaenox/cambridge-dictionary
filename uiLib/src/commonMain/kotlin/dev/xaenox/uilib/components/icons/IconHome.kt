package dev.xaenox.uilib.components.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

public val Home: ImageVector
    get() {
        if (_home != null) {
            return _home!!
        }
        _home = Builder(name = "Home", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp,
                viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
            path(fill = SolidColor(Color(0x00000000)), stroke = SolidColor(Color(0xFF637087)),
                    strokeLineWidth = 2.0f, strokeLineCap = Butt, strokeLineJoin = Miter,
                    strokeLineMiter = 4.0f, pathFillType = NonZero) {
                moveTo(21.0f, 19.5f)
                verticalLineTo(10.8328f)
                curveTo(21.0022f, 10.4144f, 20.8296f, 10.014f, 20.5238f, 9.7284f)
                lineTo(13.0238f, 2.6522f)
                curveTo(13.0201f, 2.649f, 13.0166f, 2.6455f, 13.0134f, 2.6419f)
                curveTo(12.4412f, 2.1215f, 11.5672f, 2.1215f, 10.995f, 2.6419f)
                lineTo(10.9847f, 2.6522f)
                lineTo(3.4847f, 9.7284f)
                curveTo(3.1757f, 10.0125f, 2.9999f, 10.4131f, 3.0f, 10.8328f)
                verticalLineTo(19.5f)
                curveTo(3.0f, 20.3284f, 3.6716f, 21.0f, 4.5f, 21.0f)
                horizontalLineTo(8.25f)
                curveTo(9.0784f, 21.0f, 9.75f, 20.3284f, 9.75f, 19.5f)
                verticalLineTo(15.75f)
                curveTo(9.75f, 15.3358f, 10.0858f, 15.0f, 10.5f, 15.0f)
                horizontalLineTo(13.5f)
                curveTo(13.9142f, 15.0f, 14.25f, 15.3358f, 14.25f, 15.75f)
                verticalLineTo(19.5f)
                curveTo(14.25f, 20.3284f, 14.9216f, 21.0f, 15.75f, 21.0f)
                horizontalLineTo(19.5f)
                curveTo(20.3284f, 21.0f, 21.0f, 20.3284f, 21.0f, 19.5f)
                close()
            }
        }
        .build()
        return _home!!
    }

private var _home: ImageVector? = null
