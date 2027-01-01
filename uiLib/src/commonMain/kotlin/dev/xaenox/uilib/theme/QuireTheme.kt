package dev.xaenox.uilib.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.foundation.QPressIndication
import dev.xaenox.uilib.haptics.CmpQHaptics
import dev.xaenox.uilib.haptics.LocalQHaptics
import dev.xaenox.uilib.haptics.QHaptics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuireTheme(
    palette: QuirePalette,
    motion: QuireMotion = QuireMotion(),
    content: @Composable () -> Unit,
) {
    val colors = palette.colors
    val fonts = rememberQuireFonts()
    val typography = remember(fonts) { QuireTypography.default(fonts) }
    val shapes = remember { QuireShapes() }
    val spacing = remember { QuireSpacing() }
    val dimensions = remember { QuireDimensions() }

    // Themed press feedback: a global fade overlay replaces Material ripple for every
    // default clickable; scaling is added per-control via Modifier.pressScale.
    val pressIndication = remember(colors, motion) {
        QPressIndication(
            hoverColor = colors.ruleSoft.copy(alpha = motion.surfaceOverlayAlpha),
            pressedColor = colors.rule.copy(alpha = motion.surfaceOverlayAlpha),
            pressInSpec = motion.pressInSpec,
            releaseSpec = motion.releaseSpec,
        )
    }
    val hapticFeedback = LocalHapticFeedback.current
    val haptics: QHaptics = remember(hapticFeedback) { CmpQHaptics(hapticFeedback) }

    val m3Colors = remember(colors) {
        if (colors.isDark) {
            darkColorScheme(
                primary = colors.accent,
                onPrimary = colors.bg,
                secondary = colors.accentMuted,
                onSecondary = colors.bg,
                background = colors.bg,
                onBackground = colors.ink,
                surface = colors.bg,
                onSurface = colors.ink,
                surfaceVariant = colors.ruleSoft,
                onSurfaceVariant = colors.inkSecondary,
                outline = colors.edge,
                outlineVariant = colors.rule,
                surfaceContainerLowest = colors.bg,
                surfaceContainerLow = colors.bg,
                surfaceContainer = colors.ruleSoft,
                surfaceContainerHigh = colors.ruleSoft,
                surfaceContainerHighest = colors.ruleSoft,
                inverseSurface = colors.ink,
                inverseOnSurface = colors.bg,
                error = colors.danger,
                onError = colors.onDanger,
            )
        } else {
            lightColorScheme(
                primary = colors.accent,
                onPrimary = colors.bg,
                secondary = colors.accentMuted,
                onSecondary = colors.bg,
                background = colors.bg,
                onBackground = colors.ink,
                surface = colors.bg,
                onSurface = colors.ink,
                surfaceVariant = colors.ruleSoft,
                onSurfaceVariant = colors.inkSecondary,
                outline = colors.edge,
                outlineVariant = colors.rule,
                surfaceContainerLowest = colors.bg,
                surfaceContainerLow = colors.bg,
                surfaceContainer = colors.ruleSoft,
                surfaceContainerHigh = colors.ruleSoft,
                surfaceContainerHighest = colors.ruleSoft,
                inverseSurface = colors.ink,
                inverseOnSurface = colors.bg,
                error = colors.danger,
                onError = colors.onDanger,
            )
        }
    }

    val m3Typography = remember(typography) {
        Typography(
            displayLarge = typography.display,
            displayMedium = typography.display,
            displaySmall = typography.display,
            headlineLarge = typography.headword,
            headlineMedium = typography.headword,
            headlineSmall = typography.headword,
            titleLarge = typography.titleL,
            titleMedium = typography.titleM,
            titleSmall = typography.titleS,
            bodyLarge = typography.bodyL,
            bodyMedium = typography.body,
            bodySmall = typography.label,
            labelLarge = typography.label,
            labelMedium = typography.label.copy(fontSize = 12.sp),
            labelSmall = typography.label.copy(fontSize = 11.sp),
        )
    }

    val m3Shapes = remember(shapes) {
        Shapes(
            extraSmall = shapes.xs,
            small = shapes.sm,
            medium = shapes.md,
            large = shapes.lg,
            extraLarge = shapes.lg,
        )
    }

    CompositionLocalProvider(
        LocalQuireColors provides colors,
        LocalQuireTypography provides typography,
        LocalQuireShapes provides shapes,
        LocalQuireSpacing provides spacing,
        LocalQuireDimensions provides dimensions,
        LocalQuireMotion provides motion,
        LocalQHaptics provides haptics,
        LocalIndication provides pressIndication,
        LocalRippleConfiguration provides null,
    ) {
        MaterialTheme(
            colorScheme = m3Colors,
            typography = m3Typography,
            shapes = m3Shapes,
            content = content,
        )
    }
}

/** Top-level accessor for Quire tokens inside a `QuireTheme` scope. */
object Quire {
    val dimensions: QuireDimensions
        @Composable get() = LocalQuireDimensions.current
    val colors: QuireColors
        @Composable get() = LocalQuireColors.current
    val typography: QuireTypography
        @Composable get() = LocalQuireTypography.current
    val shapes: QuireShapes
        @Composable get() = LocalQuireShapes.current
    val spacing: QuireSpacing
        @Composable get() = LocalQuireSpacing.current
    val motion: QuireMotion
        @Composable get() = LocalQuireMotion.current
    val haptics: QHaptics
        @Composable get() = LocalQHaptics.current
}
