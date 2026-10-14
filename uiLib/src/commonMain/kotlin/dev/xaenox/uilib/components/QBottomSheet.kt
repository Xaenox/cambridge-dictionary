package dev.xaenox.uilib.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.padding
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import dev.xaenox.uilib.theme.Quire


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
    shape: Shape = Quire.shapes.sheet,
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

@Preview
@Composable
internal fun QBottomSheetPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        QBottomSheet(onDismissRequest = {}, skipPartiallyExpanded = true) {
            androidx.compose.material3.Text(
                "A Quire sheet",
                modifier = Modifier.padding(Quire.spacing.s6),
                style = Quire.typography.titleM,
            )
        }
    }
}

@Preview
@Composable
internal fun QBottomSheetPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        QBottomSheet(onDismissRequest = {}, skipPartiallyExpanded = true) {
            androidx.compose.material3.Text(
                "A Quire sheet",
                modifier = Modifier.padding(Quire.spacing.s6),
                style = Quire.typography.titleM,
            )
        }
    }
}
