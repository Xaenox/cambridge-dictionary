import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private var _IconHome: ImageVector? = null

val IconHome: ImageVector
    get() {
        if (_IconHome != null) {
            return _IconHome!!
        }
        _IconHome = ImageVector.Builder(
            name = "IconHome",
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
                    moveTo(21f, 10.8328f)
                    verticalLineTo(19.5f)
                    curveTo(21f, 20.3284f, 20.3284f, 21f, 19.5f, 21f)
                    horizontalLineTo(15.75f)
                    curveTo(14.9216f, 21f, 14.25f, 20.3284f, 14.25f, 19.5f)
                    verticalLineTo(15.75f)
                    curveTo(14.25f, 15.3358f, 13.9142f, 15f, 13.5f, 15f)
                    horizontalLineTo(10.5f)
                    curveTo(10.0858f, 15f, 9.75f, 15.3358f, 9.75f, 15.75f)
                    verticalLineTo(19.5f)
                    curveTo(9.75f, 20.3284f, 9.0784f, 21f, 8.25f, 21f)
                    horizontalLineTo(4.5f)
                    curveTo(3.6716f, 21f, 3f, 20.3284f, 3f, 19.5f)
                    verticalLineTo(10.8328f)
                    curveTo(2.9999f, 10.4131f, 3.1757f, 10.0125f, 3.4847f, 9.7284f)
                    lineTo(10.9847f, 2.65219f)
                    lineTo(10.995f, 2.64188f)
                    curveTo(11.5672f, 2.1215f, 12.4412f, 2.1215f, 13.0134f, 2.6419f)
                    curveTo(13.0166f, 2.6455f, 13.0201f, 2.649f, 13.0238f, 2.6522f)
                    lineTo(20.5238f, 9.72844f)
                    curveTo(20.8296f, 10.014f, 21.0022f, 10.4144f, 21f, 10.8328f)
                    close()
                }
            }
        }.build()
        return _IconHome!!
    }

