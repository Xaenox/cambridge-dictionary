package dev.xaenox.uilib.utils

import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier

inline fun Modifier.thenIf(
    condition: Boolean,
    builder: Modifier.() -> Modifier,
): Modifier = if (condition) builder() else this

inline fun <T : Any> Modifier.thenIfNotNull(
    value: T?,
    builder: Modifier.(T) -> Modifier,
): Modifier = if (value != null) builder(value) else this

fun Modifier.clickableIf(
    enabled: Boolean,
    onClick: () -> Unit,
): Modifier = if (enabled) clickable(onClick = onClick) else this
