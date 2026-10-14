package dev.xaenox.uilib.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class QuireShapes(
    val xs: CornerBasedShape = RoundedCornerShape(4.dp),
    val sm: CornerBasedShape = RoundedCornerShape(6.dp),
    val md: CornerBasedShape = RoundedCornerShape(10.dp),
    val lg: CornerBasedShape = RoundedCornerShape(14.dp),
    val xlg: CornerBasedShape = RoundedCornerShape(24.dp),
    val sheet: RoundedCornerShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
    val pill: CornerBasedShape = RoundedCornerShape(50),
)

val LocalQuireShapes = staticCompositionLocalOf { QuireShapes() }
