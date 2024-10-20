package components.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.EvenOdd
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

public val HomeSelected: ImageVector
    get() {
        if (_homeSelected != null) {
            return _homeSelected!!
        }
        _homeSelected = Builder(name = "HomeSelected", defaultWidth = 18.0.dp, defaultHeight =
                19.0.dp, viewportWidth = 18.0f, viewportHeight = 19.0f).apply {
            path(fill = SolidColor(Color(0xFF121217)), stroke = null, strokeLineWidth = 0.0f,
                    strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                    pathFillType = EvenOdd) {
                moveTo(18.0f, 8.8328f)
                verticalLineTo(17.5f)
                curveTo(18.0f, 18.3284f, 17.3284f, 19.0f, 16.5f, 19.0f)
                horizontalLineTo(12.75f)
                curveTo(11.9216f, 19.0f, 11.25f, 18.3284f, 11.25f, 17.5f)
                verticalLineTo(13.75f)
                curveTo(11.25f, 13.3358f, 10.9142f, 13.0f, 10.5f, 13.0f)
                horizontalLineTo(7.5f)
                curveTo(7.0858f, 13.0f, 6.75f, 13.3358f, 6.75f, 13.75f)
                verticalLineTo(17.5f)
                curveTo(6.75f, 18.3284f, 6.0784f, 19.0f, 5.25f, 19.0f)
                horizontalLineTo(1.5f)
                curveTo(0.6716f, 19.0f, 0.0f, 18.3284f, 0.0f, 17.5f)
                verticalLineTo(8.8328f)
                curveTo(-1.0E-4f, 8.4131f, 0.1757f, 8.0125f, 0.4847f, 7.7284f)
                lineTo(7.9847f, 0.6522f)
                lineTo(7.995f, 0.6419f)
                curveTo(8.5672f, 0.1215f, 9.4412f, 0.1215f, 10.0134f, 0.6419f)
                curveTo(10.0166f, 0.6455f, 10.0201f, 0.649f, 10.0238f, 0.6522f)
                lineTo(17.5238f, 7.7284f)
                curveTo(17.8296f, 8.014f, 18.0022f, 8.4144f, 18.0f, 8.8328f)
                close()
            }
        }
        .build()
        return _homeSelected!!
    }

private var _homeSelected: ImageVector? = null
