import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp


private var _IconSettings: ImageVector? = null

val IconSettings: ImageVector
    get() {
        if (_IconSettings != null) {
            return _IconSettings!!
        }
        _IconSettings = ImageVector.Builder(
            name = "IconSettings",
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
                    moveTo(12f, 7.5f)
                    curveTo(9.5147f, 7.5f, 7.5f, 9.5147f, 7.5f, 12f)
                    curveTo(7.5f, 14.4853f, 9.5147f, 16.5f, 12f, 16.5f)
                    curveTo(14.4853f, 16.5f, 16.5f, 14.4853f, 16.5f, 12f)
                    curveTo(16.4974f, 9.5158f, 14.4842f, 7.5026f, 12f, 7.5f)
                    close()
                    moveTo(12f, 15f)
                    curveTo(10.3431f, 15f, 9f, 13.6569f, 9f, 12f)
                    curveTo(9f, 10.3431f, 10.3431f, 9f, 12f, 9f)
                    curveTo(13.6569f, 9f, 15f, 10.3431f, 15f, 12f)
                    curveTo(15f, 13.6569f, 13.6569f, 15f, 12f, 15f)
                    close()
                    moveTo(20.25f, 12.2025f)
                    curveTo(20.2537f, 12.0675f, 20.2537f, 11.9325f, 20.25f, 11.7975f)
                    lineTo(21.6488f, 10.05f)
                    curveTo(21.7975f, 9.8639f, 21.849f, 9.6183f, 21.7875f, 9.3881f)
                    curveTo(21.5582f, 8.5262f, 21.2152f, 7.6986f, 20.7675f, 6.9272f)
                    curveTo(20.6486f, 6.7225f, 20.4401f, 6.5859f, 20.205f, 6.5587f)
                    lineTo(17.9813f, 6.31125f)
                    curveTo(17.8888f, 6.2138f, 17.795f, 6.12f, 17.7f, 6.03f)
                    lineTo(17.4375f, 3.80063f)
                    curveTo(17.4101f, 3.5653f, 17.2732f, 3.3568f, 17.0681f, 3.2381f)
                    curveTo(16.2964f, 2.7913f, 15.4689f, 2.4486f, 14.6072f, 2.2191f)
                    curveTo(14.3769f, 2.1578f, 14.1312f, 2.2097f, 13.9453f, 2.3588f)
                    lineTo(12.2025f, 3.75f)
                    curveTo(12.0675f, 3.75f, 11.9325f, 3.75f, 11.7975f, 3.75f)
                    lineTo(10.05f, 2.35406f)
                    curveTo(9.8639f, 2.2053f, 9.6183f, 2.1538f, 9.3881f, 2.2153f)
                    curveTo(8.5263f, 2.445f, 7.6988f, 2.788f, 6.9272f, 3.2353f)
                    curveTo(6.7225f, 3.3542f, 6.5859f, 3.5627f, 6.5587f, 3.7978f)
                    lineTo(6.31125f, 6.02531f)
                    curveTo(6.2138f, 6.1184f, 6.12f, 6.2122f, 6.03f, 6.3066f)
                    lineTo(3.80063f, 6.5625f)
                    curveTo(3.5653f, 6.5899f, 3.3568f, 6.7268f, 3.2381f, 6.9319f)
                    curveTo(2.7913f, 7.7036f, 2.4486f, 8.5311f, 2.2191f, 9.3928f)
                    curveTo(2.1578f, 9.6231f, 2.2097f, 9.8688f, 2.3588f, 10.0547f)
                    lineTo(3.75f, 11.7975f)
                    curveTo(3.75f, 11.9325f, 3.75f, 12.0675f, 3.75f, 12.2025f)
                    lineTo(2.35406f, 13.95f)
                    curveTo(2.2053f, 14.1361f, 2.1538f, 14.3817f, 2.2153f, 14.6119f)
                    curveTo(2.4446f, 15.4738f, 2.7876f, 16.3014f, 3.2353f, 17.0728f)
                    curveTo(3.3542f, 17.2775f, 3.5627f, 17.4141f, 3.7978f, 17.4412f)
                    lineTo(6.02156f, 17.6887f)
                    curveTo(6.1147f, 17.7862f, 6.2084f, 17.88f, 6.3028f, 17.97f)
                    lineTo(6.5625f, 20.1994f)
                    curveTo(6.5899f, 20.4347f, 6.7268f, 20.6432f, 6.9319f, 20.7619f)
                    curveTo(7.7036f, 21.2087f, 8.5311f, 21.5514f, 9.3928f, 21.7809f)
                    curveTo(9.6231f, 21.8422f, 9.8688f, 21.7903f, 10.0547f, 21.6413f)
                    lineTo(11.7975f, 20.25f)
                    curveTo(11.9325f, 20.2537f, 12.0675f, 20.2537f, 12.2025f, 20.25f)
                    lineTo(13.95f, 21.6488f)
                    curveTo(14.1361f, 21.7975f, 14.3817f, 21.849f, 14.6119f, 21.7875f)
                    curveTo(15.4738f, 21.5582f, 16.3014f, 21.2152f, 17.0728f, 20.7675f)
                    curveTo(17.2775f, 20.6486f, 17.4141f, 20.4401f, 17.4412f, 20.205f)
                    lineTo(17.6887f, 17.9813f)
                    curveTo(17.7862f, 17.8888f, 17.88f, 17.795f, 17.97f, 17.7f)
                    lineTo(20.1994f, 17.4375f)
                    curveTo(20.4347f, 17.4101f, 20.6432f, 17.2732f, 20.7619f, 17.0681f)
                    curveTo(21.2087f, 16.2964f, 21.5514f, 15.4689f, 21.7809f, 14.6072f)
                    curveTo(21.8422f, 14.3769f, 21.7903f, 14.1312f, 21.6413f, 13.9453f)
                    lineTo(20.25f, 12.2025f)
                    close()
                    moveTo(18.7406f, 11.5931f)
                    curveTo(18.7566f, 11.8641f, 18.7566f, 12.1359f, 18.7406f, 12.4069f)
                    curveTo(18.7295f, 12.5924f, 18.7876f, 12.7755f, 18.9037f, 12.9206f)
                    lineTo(20.2341f, 14.5828f)
                    curveTo(20.0814f, 15.0679f, 19.886f, 15.5385f, 19.65f, 15.9891f)
                    lineTo(17.5312f, 16.2291f)
                    curveTo(17.3467f, 16.2495f, 17.1764f, 16.3377f, 17.0531f, 16.4766f)
                    curveTo(16.8727f, 16.6795f, 16.6805f, 16.8717f, 16.4775f, 17.0522f)
                    curveTo(16.3387f, 17.1754f, 16.2505f, 17.3458f, 16.23f, 17.5303f)
                    lineTo(15.9947f, 19.6472f)
                    curveTo(15.5442f, 19.8833f, 15.0736f, 20.0787f, 14.5884f, 20.2313f)
                    lineTo(12.9253f, 18.9009f)
                    curveTo(12.7922f, 18.7946f, 12.6269f, 18.7367f, 12.4566f, 18.7369f)
                    horizontalLineTo(12.4116f)
                    curveTo(12.1405f, 18.7528f, 11.8688f, 18.7528f, 11.5978f, 18.7369f)
                    curveTo(11.4123f, 18.7257f, 11.2292f, 18.7838f, 11.0841f, 18.9f)
                    lineTo(9.41719f, 20.2313f)
                    curveTo(8.9321f, 20.0786f, 8.4615f, 19.8831f, 8.0109f, 19.6472f)
                    lineTo(7.77094f, 17.5312f)
                    curveTo(7.7505f, 17.3467f, 7.6623f, 17.1764f, 7.5234f, 17.0531f)
                    curveTo(7.3205f, 16.8727f, 7.1283f, 16.6805f, 6.9478f, 16.4775f)
                    curveTo(6.8246f, 16.3387f, 6.6542f, 16.2505f, 6.4697f, 16.23f)
                    lineTo(4.35281f, 15.9937f)
                    curveTo(4.1167f, 15.5433f, 3.9213f, 15.0727f, 3.7687f, 14.5875f)
                    lineTo(5.09906f, 12.9244f)
                    curveTo(5.2152f, 12.7793f, 5.2734f, 12.5962f, 5.2622f, 12.4106f)
                    curveTo(5.2462f, 12.1396f, 5.2462f, 11.8679f, 5.2622f, 11.5969f)
                    curveTo(5.2734f, 11.4113f, 5.2152f, 11.2282f, 5.0991f, 11.0831f)
                    lineTo(3.76875f, 9.41719f)
                    curveTo(3.9214f, 8.9321f, 4.1169f, 8.4615f, 4.3528f, 8.0109f)
                    lineTo(6.46875f, 7.77094f)
                    curveTo(6.6533f, 7.7505f, 6.8236f, 7.6623f, 6.9469f, 7.5234f)
                    curveTo(7.1273f, 7.3205f, 7.3195f, 7.1283f, 7.5225f, 6.9478f)
                    curveTo(7.6619f, 6.8245f, 7.7504f, 6.6537f, 7.7709f, 6.4688f)
                    lineTo(8.00625f, 4.35281f)
                    curveTo(8.4567f, 4.1167f, 8.9273f, 3.9213f, 9.4125f, 3.7687f)
                    lineTo(11.0756f, 5.09906f)
                    curveTo(11.2207f, 5.2152f, 11.4038f, 5.2734f, 11.5894f, 5.2622f)
                    curveTo(11.8604f, 5.2462f, 12.1321f, 5.2462f, 12.4031f, 5.2622f)
                    curveTo(12.5887f, 5.2734f, 12.7718f, 5.2152f, 12.9169f, 5.0991f)
                    lineTo(14.5828f, 3.76875f)
                    curveTo(15.0679f, 3.9214f, 15.5385f, 4.1169f, 15.9891f, 4.3528f)
                    lineTo(16.2291f, 6.46875f)
                    curveTo(16.2495f, 6.6533f, 16.3377f, 6.8236f, 16.4766f, 6.9469f)
                    curveTo(16.6795f, 7.1273f, 16.8717f, 7.3195f, 17.0522f, 7.5225f)
                    curveTo(17.1754f, 7.6613f, 17.3458f, 7.7495f, 17.5303f, 7.77f)
                    lineTo(19.6472f, 8.00531f)
                    curveTo(19.8833f, 8.4558f, 20.0787f, 8.9264f, 20.2313f, 9.4116f)
                    lineTo(18.9009f, 11.0747f)
                    curveTo(18.7837f, 11.221f, 18.7255f, 11.406f, 18.7378f, 11.5931f)
                    horizontalLineTo(18.7406f)
                    close()
                }
            }
        }.build()
        return _IconSettings!!
    }

