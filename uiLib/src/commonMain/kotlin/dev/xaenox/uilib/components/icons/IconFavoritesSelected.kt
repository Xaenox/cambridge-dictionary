package dev.xaenox.uilib.components.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.EvenOdd
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

public val FavoritesSelected: ImageVector
    get() {
        if (_favoritesSelected != null) {
            return _favoritesSelected!!
        }
        _favoritesSelected = Builder(name = "FavoritesSelected", defaultWidth = 24.0.dp,
                defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
            path(fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                    strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                    pathFillType = NonZero) {
                moveTo(17.25f, 4.5f)
                verticalLineTo(15.1472f)
                lineTo(12.3966f, 12.1144f)
                curveTo(12.1534f, 11.9624f, 11.8448f, 11.9624f, 11.6016f, 12.1144f)
                lineTo(6.75f, 15.1462f)
                verticalLineTo(4.5f)
                horizontalLineTo(17.25f)
                close()
            }
            path(fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                    strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                    pathFillType = EvenOdd) {
                moveTo(17.25f, 3.0f)
                horizontalLineTo(6.75f)
                curveTo(5.9216f, 3.0f, 5.25f, 3.6716f, 5.25f, 4.5f)
                verticalLineTo(21.0f)
                curveTo(5.2501f, 21.2726f, 5.3981f, 21.5236f, 5.6366f, 21.6557f)
                curveTo(5.875f, 21.7878f, 6.1664f, 21.7801f, 6.3975f, 21.6356f)
                lineTo(12.0f, 18.1341f)
                lineTo(17.6034f, 21.6356f)
                curveTo(17.8345f, 21.7796f, 18.1255f, 21.787f, 18.3636f, 21.655f)
                curveTo(18.6018f, 21.523f, 18.7497f, 21.2723f, 18.75f, 21.0f)
                verticalLineTo(4.5f)
                curveTo(18.75f, 3.6716f, 18.0784f, 3.0f, 17.25f, 3.0f)
                close()
                moveTo(17.25f, 15.1472f)
                verticalLineTo(4.5f)
                horizontalLineTo(6.75f)
                verticalLineTo(15.1462f)
                lineTo(11.6016f, 12.1144f)
                curveTo(11.8448f, 11.9624f, 12.1534f, 11.9624f, 12.3966f, 12.1144f)
                lineTo(17.25f, 15.1472f)
                close()
                moveTo(11.6016f, 16.6144f)
                curveTo(11.8448f, 16.4624f, 12.1534f, 16.4624f, 12.3966f, 16.6144f)
                lineTo(17.25f, 19.6472f)
                verticalLineTo(16.9153f)
                lineTo(12.0f, 13.6341f)
                lineTo(6.75f, 16.9153f)
                verticalLineTo(19.6472f)
                lineTo(11.6016f, 16.6144f)
                close()
            }
        }
        .build()
        return _favoritesSelected!!
    }

private var _favoritesSelected: ImageVector? = null
