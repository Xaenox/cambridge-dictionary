package dev.xaenox.uilib.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class QuireShapes(
    val xs: CornerBasedShape = RoundedCornerShape(4),
    val sm: CornerBasedShape = RoundedCornerShape(6),
    val md: CornerBasedShape = RoundedCornerShape(10),
    val lg: CornerBasedShape = RoundedCornerShape(14),
    val xlg: CornerBasedShape = RoundedCornerShape(24),
    val pill: CornerBasedShape = RoundedCornerShape(50),
)

val LocalQuireShapes = staticCompositionLocalOf { QuireShapes() }
