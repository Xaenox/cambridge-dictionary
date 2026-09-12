package dev.xaenox.uilib.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire

object QBottomSheetDefaults {
    /**
     * Top corners only, in dp. The [dev.xaenox.uilib.theme.QuireShapes] scale is percent
     * based, which would make the radius track the sheet height instead of staying fixed.
     */
    val shape: Shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
}

/**
 * Quire modal bottom sheet — a thin alias over Material 3 [ModalBottomSheet] carrying the
 * design-system surface colour and corner radius, so screens never reach for Material
 * directly.
 *
 * Material's `SheetState` is deliberately kept out of this signature: it is annotated
 * `@ExperimentalMaterial3Api`, and exposing it would force every call site to opt in again,
 * which is exactly what this alias exists to avoid. The one knob screens actually use is
 * [skipPartiallyExpanded]. A screen that genuinely needs to drive the sheet imperatively
 * should get a dedicated Quire state type rather than Material's.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    skipPartiallyExpanded: Boolean = false,
    shape: Shape = QBottomSheetDefaults.shape,
    containerColor: Color = Quire.colors.bg,
    contentColor: Color = Quire.colors.ink,
    dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded),
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        dragHandle = dragHandle,
        content = content,
    )
}
