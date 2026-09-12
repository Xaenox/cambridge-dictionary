package components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt

/**
 * Positions this element at [centerFraction] of its parent's height,
 * then shifts it by [selfHeightOffset] multiples of its own measured height.
 *
 * The element reports the full parent height as its own layout size so that
 * sibling composables (in a Box, for example) are not displaced.
 *
 * @param centerFraction  Fractional vertical anchor in the parent:
 *                        0f = top edge, 0.5f = center (default), 1f = bottom edge.
 * @param selfHeightOffset  Additional shift expressed as multiples of the element's
 *                          own height. Negative moves up, positive moves down.
 *                          -1f = raise by exactly one own height (our "focus" use-case).
 *
 * Usage examples:
 * ```
 * // Exactly centered (equivalent to Alignment.CenterVertically in a Box)
 * Modifier.verticalBias(0.5f)
 *
 * // One own-height above the mathematical center
 * Modifier.verticalBias(0.5f, selfHeightOffset = -1f)
 *
 * // Upper third of the screen
 * Modifier.verticalBias(0.33f)
 * ```
 */
fun Modifier.verticalBias(
    centerFraction: Float = 0.5f,
    selfHeightOffset: Float = 0f,
): Modifier = layout { measurable, constraints ->
    // Measure with unconstrained min-height so the element uses its intrinsic height.
    val placeable = measurable.measure(constraints.copy(minHeight = 0))

    val parentH = constraints.maxHeight

    // Desired center Y = parentH * fraction  +  ownHeight * selfOffset
    // Top Y = center - ownHeight / 2
    val topY = (parentH * centerFraction + placeable.height * selfHeightOffset - placeable.height / 2f)
        .roundToInt()
        .coerceIn(0, (parentH - placeable.height).coerceAtLeast(0))

    // Report full parent size so we don't collapse siblings in stacked layouts.
    layout(constraints.maxWidth, parentH) {
        placeable.placeRelative(0, topY)
    }
}

/**
 * A layout that anchors [content] at a precise vertical position determined by
 * [centerFraction] and [selfHeightOffset], then places an optional [header]
 * flush above it and an optional [footer] filling all remaining space below it.
 *
 * Internally uses [SubcomposeLayout] so every measurement is derived from real
 * pixel sizes — no pre-seeding or `onSizeChanged` hacks required.
 *
 * @param centerFraction    0f = top, 0.5f = center (default), 1f = bottom.
 * @param selfHeightOffset  Shift in multiples of [content]'s own height.
 *                          -1f raises [content] by exactly one own height.
 * @param modifier          Applied to the root layout node.
 * @param header            Optional composable placed directly above [content].
 *                          Receives all available space between the top of the
 *                          container and [content]'s top edge as its max height.
 * @param footer            Optional composable placed directly below [content].
 *                          Receives all remaining space below [content] as its
 *                          max height.
 * @param content           The element whose vertical position is being anchored.
 *
 * Usage example — search field one height above center, with title above and
 * auxiliary content below:
 * ```
 * VerticallyAnchored(
 *     centerFraction  = 0.5f,
 *     selfHeightOffset = -1f,
 *     modifier = Modifier.fillMaxSize(),
 *     header = {
 *         Column(horizontalAlignment = Alignment.CenterHorizontally) {
 *             Text("What are we looking for?")
 *             Spacer(Modifier.height(28.dp))
 *         }
 *     },
 *     footer = {
 *         Box(Modifier.fillMaxSize()) {
 *             PasteCard(Modifier.align(Alignment.TopCenter))
 *             RecentChips(Modifier.align(Alignment.BottomCenter))
 *         }
 *     }
 * ) {
 *     SearchField()
 * }
 * ```
 */
@Composable
fun VerticallyAnchored(
    centerFraction: Float = 0.5f,
    selfHeightOffset: Float = 0f,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    SubcomposeLayout(modifier = modifier) { constraints ->
        val maxW = constraints.maxWidth
        val maxH = constraints.maxHeight

        // ── Step 1: measure the anchored content ─────────────────────────────
        val contentPlaceable = subcompose(AnchorSlot.Content, content)
            .first()
            .measure(constraints.copy(minHeight = 0))

        val contentH = contentPlaceable.height

        // ── Step 2: compute the content's top Y ──────────────────────────────
        //   center = maxH * fraction + contentH * selfOffset
        //   topY   = center - contentH / 2
        val contentTopY = (maxH * centerFraction + contentH * selfHeightOffset - contentH / 2f)
            .roundToInt()
            .coerceIn(0, (maxH - contentH).coerceAtLeast(0))

        // ── Step 3: measure header (space above content) ──────────────────────
        val headerPlaceable = header?.let {
            subcompose(AnchorSlot.Header, it)
                .first()
                .measure(
                    Constraints(
                        minWidth = 0, maxWidth = maxW,
                        minHeight = 0, maxHeight = contentTopY.coerceAtLeast(0),
                    )
                )
        }

        // ── Step 4: measure footer (space below content) ──────────────────────
        val footerTopY = contentTopY + contentH
        val footerPlaceable = footer?.let {
            subcompose(AnchorSlot.Footer, it)
                .first()
                .measure(
                    Constraints(
                        minWidth = 0, maxWidth = maxW,
                        minHeight = 0, maxHeight = (maxH - footerTopY).coerceAtLeast(0),
                    )
                )
        }

        // ── Step 5: place everything ──────────────────────────────────────────
        layout(maxW, maxH) {
            // Header: bottom edge flush with content's top edge
            headerPlaceable?.placeRelative(
                x = 0,
                y = contentTopY - headerPlaceable.height,
            )
            // Anchored content
            contentPlaceable.placeRelative(x = 0, y = contentTopY)
            // Footer: top edge flush with content's bottom edge
            footerPlaceable?.placeRelative(x = 0, y = footerTopY)
        }
    }
}

/** Stable slot keys for [SubcomposeLayout] inside [VerticallyAnchored]. */
private enum class AnchorSlot { Header, Content, Footer }
