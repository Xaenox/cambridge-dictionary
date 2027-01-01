package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import dev.xaenox.uilib.foundation.rememberQPressed
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.foundation.rememberQRowPressProgress
import dev.xaenox.uilib.foundation.rowPressScale
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.utils.thenIfNotNull
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * A list row for settings-style screens: a [title] (with optional [subtitle]) on the left,
 * an optional right-aligned [value] or [trailing] slot, and a chevron when the row is
 * actionable. The chevron leans toward its destination on press, mirroring [QWordCard].
 *
 * Pass [onClick] for a tappable row; [showChevron] defaults to whether the row is clickable.
 */
@Composable
fun QSettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    subtitle: String? = null,
    value: String? = null,
    showChevron: Boolean = onClick != null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by rememberQPressed(interactionSource)
    val motion = Quire.motion
    val nudge by rememberQRowPressProgress(interactionSource)
    val chevronTint by animateColorAsState(
        targetValue = if (pressed) Quire.colors.inkSecondary else Quire.colors.inkMuted,
        animationSpec = motion.stateColorSpec,
        label = "qSettingsRowChevron",
    )

    val chevronTravel = Quire.dimensions.rowChevronTravel
    Row(
        modifier = modifier
            .fillMaxWidth()
            .rowPressScale(nudge)
            .thenIfNotNull(onClick) { click ->
                qClickable(
                    onClick = click,
                    haptic = QHapticType.Tap,
                    clickFeedbackMillis = motion.rowClickFeedbackMillis,
                    interactionSource = interactionSource,
                )
            }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = Quire.typography.bodyL,
                color = Quire.colors.ink,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = Quire.typography.body,
                    color = Quire.colors.inkMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (value != null) {
            Text(
                text = value,
                style = Quire.typography.bodyL,
                color = Quire.colors.inkSecondary,
            )
        }
        if (trailing != null) trailing()
        if (showChevron) {
            Icon(
                imageVector = QIcons.ArrowRight,
                contentDescription = null,
                tint = chevronTint,
                modifier = Modifier
                    .size(14.dp)
                    .graphicsLayer { translationX = nudge * chevronTravel.toPx() },
            )
        }
    }
}

@Preview
@Composable
internal fun QSettingsRowPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Rows") {
            Column {
                QSettingsRow("Manage account", onClick = {})
                QSettingsRow("Quire Catalog", subtitle = "Design system reference", onClick = {})
                QSettingsRow("Current plan", value = "Premium")
                QSettingsRow(
                    "English",
                    onClick = {},
                    showChevron = false,
                    trailing = {
                        Icon(
                            imageVector = QIcons.Check,
                            contentDescription = null,
                            tint = Quire.colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
        }
    }
}

@Preview
@Composable
internal fun QSettingsRowPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Rows") {
            Column {
                QSettingsRow("Manage account", onClick = {})
                QSettingsRow("Current plan", value = "Free")
            }
        }
    }
}
