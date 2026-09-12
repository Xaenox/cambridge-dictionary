package dev.xaenox.uilib.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.xaenox.uilib.theme.Quire

/**
 * Quire screen skeleton — a thin alias over Material 3 [Scaffold] that bakes in the
 * design-system defaults so screens never reach for Material directly.
 *
 * Differences from the Material default:
 * - [containerColor] / [contentColor] come from the Quire palette, not the M3 colour scheme.
 * - [contentWindowInsets] is zero. The app draws edge to edge and every screen applies its
 *   own insets, so inheriting the Material default would double them.
 */
@Composable
fun QScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = Quire.colors.bg,
    contentColor: Color = Quire.colors.ink,
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        containerColor = containerColor,
        contentColor = contentColor,
        contentWindowInsets = contentWindowInsets,
        content = content,
    )
}
