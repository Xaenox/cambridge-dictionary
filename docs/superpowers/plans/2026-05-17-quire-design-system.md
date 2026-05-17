# Quire Design System Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build Quire editorial design system (Navy + Ink palettes, 12 components, 3 bundled fonts, catalog screen) inside `uiLib` and `composeApp`, per `docs/superpowers/specs/2026-05-17-quire-design-system-design.md`.

**Architecture:** `QuireTheme(palette, content)` composable wraps `MaterialTheme`. Four `CompositionLocal`s expose the full Quire token set (9 colors, 11 typography roles, 5 shapes, 10 spacings). M3 ColorScheme/Typography/Shapes get a sensible mapping so stock Material components keep working. Components live in `dev.xaenox.uilib.components` with a `Q` prefix and use Quire tokens directly. A standalone catalog screen in `composeApp` showcases everything.

**Tech Stack:** Kotlin Multiplatform 2.1.21, Compose Multiplatform 1.7.0 (compose-runtime/foundation/material3/ui/components.resources), Decompose, Koin. KMP targets: Android + iosX64/iosArm64/iosSimulatorArm64.

---

## Verification model

Because the existing uiLib has zero composable tests and this work is primarily visual, the loop is:

1. Implement.
2. Add the component to the catalog screen's Components tab (or a temporary preview block in the catalog) so it renders on-device.
3. Run `./gradlew uiLib:compileDebugKotlinAndroid` to verify compile (fast).
4. For visual verification: `./gradlew composeApp:assembleDebug` and open the catalog screen on an Android emulator or iOS simulator. Confirm the component matches the design files in `/tmp/anthropic-design/dictionary/project/design-system/components.html` and `patterns.html`.
5. Commit.

Pure data tasks (Tasks 2–5, palette colors, spacings) get tiny `kotlin-test` assertions in `commonTest` since their correctness is easy to lock down. Composable tasks rely on the catalog for verification.

**If `/tmp/anthropic-design/` is no longer available** (because `/tmp` got cleaned), re-fetch with:
```bash
curl -sL "https://api.anthropic.com/v1/design/h/X9zE9I4V_SEEWgytDgeohQ?open_file=design-system%2Findex.html" -o /tmp/design.tar.gz
mkdir -p /tmp/anthropic-design && tar -xzf /tmp/design.tar.gz -C /tmp/anthropic-design
```

---

## Task 1: Bundle Quire fonts in uiLib

**Files:**
- Create: `uiLib/src/commonMain/composeResources/font/fraunces_var.ttf`
- Create: `uiLib/src/commonMain/composeResources/font/fraunces_italic_var.ttf`
- Create: `uiLib/src/commonMain/composeResources/font/inter_var.ttf`
- Create: `uiLib/src/commonMain/composeResources/font/jetbrains_mono_var.ttf`

- [ ] **Step 1: Create the resources directory**

```bash
mkdir -p uiLib/src/commonMain/composeResources/font
```

- [ ] **Step 2: Download the four variable fonts (all OFL-licensed)**

```bash
cd uiLib/src/commonMain/composeResources/font

# Fraunces — variable upright (SOFT,WONK,opsz,wght axes)
# NOTE: upstream moved variable fonts from fonts/variable/ to fonts/ and default branch is master not main
curl -L -o fraunces_var.ttf "https://github.com/googlefonts/fraunces/raw/refs/heads/master/fonts/Fraunces%5BSOFT%2CWONK%2Copsz%2Cwght%5D.ttf"

# Fraunces — variable italic
curl -L -o fraunces_italic_var.ttf "https://github.com/googlefonts/fraunces/raw/refs/heads/master/fonts/Fraunces-Italic%5BSOFT%2CWONK%2Copsz%2Cwght%5D.ttf"

# Inter — variable (opsz,wght)
curl -L -o inter_var.ttf "https://github.com/rsms/inter/raw/refs/heads/master/docs/font-files/InterVariable.ttf"

# JetBrains Mono — variable (wght)
curl -L -o jetbrains_mono_var.ttf "https://github.com/JetBrains/JetBrainsMono/raw/refs/heads/master/fonts/variable/JetBrainsMono%5Bwght%5D.ttf"
```

- [ ] **Step 3: Verify the fonts were downloaded**

Run:
```bash
ls -la uiLib/src/commonMain/composeResources/font/
file uiLib/src/commonMain/composeResources/font/*.ttf
```

Expected: each file is non-zero, identified as `TrueType Font data`.

- [ ] **Step 4: Generate resources by running a Gradle sync / build**

Run:
```bash
./gradlew uiLib:generateResourceAccessorsForCommonMain
```

Expected: build succeeds. After this, `uilib.generated.resources.Res.font.fraunces_var` and friends will exist (auto-generated under `uiLib/build/generated/compose/resourceGenerator/...`).

- [ ] **Step 5: Commit**

```bash
git add uiLib/src/commonMain/composeResources/font/
git commit -m "feat(uiLib): bundle Fraunces/Inter/JetBrains Mono variable fonts for Quire DS"
```

---

## Task 2: QuireSpacing

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireSpacing.kt`
- Create: `uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireSpacingTest.kt`

- [ ] **Step 1: Write the failing test**

Create `uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireSpacingTest.kt`:
```kotlin
package dev.xaenox.uilib.theme

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class QuireSpacingTest {
    @Test
    fun defaults_match_quire_scale() {
        val s = QuireSpacing()
        assertEquals(2.dp, s.s0)
        assertEquals(4.dp, s.s1)
        assertEquals(8.dp, s.s2)
        assertEquals(12.dp, s.s3)
        assertEquals(16.dp, s.s4)
        assertEquals(20.dp, s.s5)
        assertEquals(24.dp, s.s6)
        assertEquals(32.dp, s.s7)
        assertEquals(48.dp, s.s8)
        assertEquals(64.dp, s.s9)
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew uiLib:compileTestKotlinAndroid`
Expected: FAIL with "unresolved reference: QuireSpacing".

- [ ] **Step 3: Implement `QuireSpacing`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireSpacing.kt`:
```kotlin
package dev.xaenox.uilib.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class QuireSpacing(
    val s0: Dp = 2.dp,
    val s1: Dp = 4.dp,
    val s2: Dp = 8.dp,
    val s3: Dp = 12.dp,
    val s4: Dp = 16.dp,
    val s5: Dp = 20.dp,
    val s6: Dp = 24.dp,
    val s7: Dp = 32.dp,
    val s8: Dp = 48.dp,
    val s9: Dp = 64.dp,
)

val LocalQuireSpacing = staticCompositionLocalOf { QuireSpacing() }
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew uiLib:allTests` (or the Android JVM test target).
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireSpacing.kt \
        uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireSpacingTest.kt
git commit -m "feat(uiLib): add Quire spacing tokens (s0..s9)"
```

---

## Task 3: QuireShapes

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireShapes.kt`
- Create: `uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireShapesTest.kt`

- [ ] **Step 1: Write the failing test**

Create `uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireShapesTest.kt`:
```kotlin
package dev.xaenox.uilib.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.test.Test
import kotlin.test.assertEquals

class QuireShapesTest {
    @Test
    fun default_radii_match_quire_scale() {
        val s = QuireShapes()
        assertEquals(RoundedCornerShape(4), s.xs)
        assertEquals(RoundedCornerShape(6), s.sm)
        assertEquals(RoundedCornerShape(10), s.md)
        assertEquals(RoundedCornerShape(14), s.lg)
        assertEquals(RoundedCornerShape(50), s.pill)
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew uiLib:compileTestKotlinAndroid`
Expected: FAIL with "unresolved reference: QuireShapes".

- [ ] **Step 3: Implement `QuireShapes`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireShapes.kt`:
```kotlin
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
    val pill: CornerBasedShape = RoundedCornerShape(50),
)

val LocalQuireShapes = staticCompositionLocalOf { QuireShapes() }
```

Note: pill uses `RoundedCornerShape(50)` (50% of the smaller side) instead of `999.dp` so it works for any size.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew uiLib:allTests`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireShapes.kt \
        uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireShapesTest.kt
git commit -m "feat(uiLib): add Quire shape tokens (xs/sm/md/lg/pill)"
```

---

## Task 4: QuirePalette enum + QuireColors

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuirePalette.kt`
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireColors.kt`
- Create: `uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireColorsTest.kt`

- [ ] **Step 1: Write the failing test**

Create `uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireColorsTest.kt`:
```kotlin
package dev.xaenox.uilib.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class QuireColorsTest {
    @Test
    fun navy_matches_reference_palette() {
        val c = QuireColors.Navy
        assertEquals(Color(0xFFF7F8FA), c.bg)
        assertEquals(Color(0xFF0A0E1A), c.ink)
        assertEquals(Color(0xFF14233D), c.inkSecondary)
        assertEquals(Color(0xFF54627A), c.inkMuted)
        assertEquals(Color(0xFFC9D0DB), c.rule)
        assertEquals(Color(0xFFE2E6EC), c.ruleSoft)
        assertEquals(Color(0xFFBAC2CE), c.edge)
        assertEquals(Color(0xFF0F2547), c.accent)
        assertEquals(Color(0xFF1C3963), c.accentMuted)
        assertFalse(c.isDark)
    }

    @Test
    fun ink_matches_reference_palette() {
        val c = QuireColors.Ink
        assertEquals(Color(0xFF1A1814), c.bg)
        assertEquals(Color(0xFFF2EFE5), c.ink)
        assertEquals(Color(0xFFB5AC95), c.inkSecondary)
        assertEquals(Color(0xFF7A7264), c.inkMuted)
        assertEquals(Color(0xFF3A3528), c.rule)
        assertEquals(Color(0xFF2A261C), c.ruleSoft)
        assertEquals(Color(0xFF3A3528), c.edge)
        assertEquals(Color(0xFFD6A370), c.accent)
        assertEquals(Color(0xFFE8BC8A), c.accentMuted)
        assert(c.isDark)
    }

    @Test
    fun palette_enum_resolves_to_colors() {
        assertEquals(QuireColors.Navy, QuirePalette.Navy.colors)
        assertEquals(QuireColors.Ink, QuirePalette.Ink.colors)
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew uiLib:compileTestKotlinAndroid`
Expected: FAIL with unresolved references.

- [ ] **Step 3: Implement `QuirePalette`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuirePalette.kt`:
```kotlin
package dev.xaenox.uilib.theme

enum class QuirePalette(val displayName: String, val colors: QuireColors) {
    Navy("Deep navy", QuireColors.Navy),
    Ink("Ink", QuireColors.Ink),
}
```

- [ ] **Step 4: Implement `QuireColors`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireColors.kt`:
```kotlin
package dev.xaenox.uilib.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class QuireColors(
    val bg: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val rule: Color,
    val ruleSoft: Color,
    val edge: Color,
    val accent: Color,
    val accentMuted: Color,
    val isDark: Boolean,
) {
    companion object {
        val Navy = QuireColors(
            bg = Color(0xFFF7F8FA),
            ink = Color(0xFF0A0E1A),
            inkSecondary = Color(0xFF14233D),
            inkMuted = Color(0xFF54627A),
            rule = Color(0xFFC9D0DB),
            ruleSoft = Color(0xFFE2E6EC),
            edge = Color(0xFFBAC2CE),
            accent = Color(0xFF0F2547),
            accentMuted = Color(0xFF1C3963),
            isDark = false,
        )

        val Ink = QuireColors(
            bg = Color(0xFF1A1814),
            ink = Color(0xFFF2EFE5),
            inkSecondary = Color(0xFFB5AC95),
            inkMuted = Color(0xFF7A7264),
            rule = Color(0xFF3A3528),
            ruleSoft = Color(0xFF2A261C),
            edge = Color(0xFF3A3528),
            accent = Color(0xFFD6A370),
            accentMuted = Color(0xFFE8BC8A),
            isDark = true,
        )
    }
}

val LocalQuireColors = staticCompositionLocalOf { QuireColors.Navy }
```

- [ ] **Step 5: Run the test to verify it passes**

Run: `./gradlew uiLib:allTests`
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuirePalette.kt \
        uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireColors.kt \
        uiLib/src/commonTest/kotlin/dev/xaenox/uilib/theme/QuireColorsTest.kt
git commit -m "feat(uiLib): add Quire palette (Navy/Ink) with 9 color tokens"
```

---

## Task 5: Font families + QuireTypography

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/Fonts.kt`
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireTypography.kt`

- [ ] **Step 1: Implement font families**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/Fonts.kt`:
```kotlin
package dev.xaenox.uilib.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import cambridge_dictionary.uilib.generated.resources.Res
import cambridge_dictionary.uilib.generated.resources.fraunces_italic_var
import cambridge_dictionary.uilib.generated.resources.fraunces_var
import cambridge_dictionary.uilib.generated.resources.inter_var
import cambridge_dictionary.uilib.generated.resources.jetbrains_mono_var
import org.jetbrains.compose.resources.Font

@Composable
fun rememberQuireFonts(): QuireFonts {
    val serif = FontFamily(
        Font(Res.font.fraunces_var, weight = FontWeight.Normal),
        Font(Res.font.fraunces_var, weight = FontWeight.Medium),
        Font(Res.font.fraunces_var, weight = FontWeight.SemiBold),
        Font(Res.font.fraunces_var, weight = FontWeight.Bold),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.Normal, style = FontStyle.Italic),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.Medium, style = FontStyle.Italic),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.SemiBold, style = FontStyle.Italic),
    )
    val sans = FontFamily(
        Font(Res.font.inter_var, weight = FontWeight.Normal),
        Font(Res.font.inter_var, weight = FontWeight.Medium),
        Font(Res.font.inter_var, weight = FontWeight.SemiBold),
        Font(Res.font.inter_var, weight = FontWeight.Bold),
    )
    val mono = FontFamily(
        Font(Res.font.jetbrains_mono_var, weight = FontWeight.Normal),
        Font(Res.font.jetbrains_mono_var, weight = FontWeight.Medium),
    )
    return remember { QuireFonts(serif, sans, mono) }
}

@Immutable
data class QuireFonts(
    val serif: FontFamily,
    val sans: FontFamily,
    val mono: FontFamily,
)
```

- [ ] **Step 2: Implement `QuireTypography`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireTypography.kt`:
```kotlin
package dev.xaenox.uilib.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

@Immutable
data class QuireTypography(
    val display: TextStyle,
    val headword: TextStyle,
    val titleL: TextStyle,
    val titleM: TextStyle,
    val titleS: TextStyle,
    val bodyL: TextStyle,
    val body: TextStyle,
    val bodyItalic: TextStyle,
    val label: TextStyle,
    val caps: TextStyle,
    val mono: TextStyle,
) {
    companion object {
        fun default(fonts: QuireFonts): QuireTypography = QuireTypography(
            display = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 56.sp,
                lineHeight = (56 * 1.02f).sp,
                letterSpacing = (-1.6 / 56).em,
            ),
            headword = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 40.sp,
                lineHeight = (40 * 1.05f).sp,
                letterSpacing = (-1.1 / 40).em,
            ),
            titleL = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp,
                lineHeight = (32 * 1.1f).sp,
                letterSpacing = (-0.6 / 32).em,
            ),
            titleM = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = (22 * 1.15f).sp,
                letterSpacing = (-0.3 / 22).em,
            ),
            titleS = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = (18 * 1.25f).sp,
                letterSpacing = (-0.2 / 18).em,
            ),
            bodyL = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = (16 * 1.55f).sp,
            ),
            body = TextStyle(
                fontFamily = fonts.sans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = (14 * 1.55f).sp,
            ),
            bodyItalic = TextStyle(
                fontFamily = fonts.serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                fontSize = 14.5f.sp,
                lineHeight = (14.5f * 1.5f).sp,
            ),
            label = TextStyle(
                fontFamily = fonts.sans,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = (13 * 1.2f).sp,
            ),
            caps = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5f.sp,
                lineHeight = 11.5f.sp,
                letterSpacing = (2.5 / 11.5).em,
                fontFeatureSettings = "smcp",
            ),
            mono = TextStyle(
                fontFamily = fonts.mono,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5f.sp,
                lineHeight = (12.5f * 1.4f).sp,
            ),
        )
    }
}

val LocalQuireTypography = staticCompositionLocalOf<QuireTypography> {
    error("QuireTypography not provided — wrap with QuireTheme")
}
```

- [ ] **Step 3: Verify compile**

Run: `./gradlew uiLib:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/Fonts.kt \
        uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireTypography.kt
git commit -m "feat(uiLib): wire Fraunces/Inter/JetBrains Mono into QuireTypography"
```

---

## Task 6: QuireTheme composable

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireTheme.kt`

- [ ] **Step 1: Implement `QuireTheme`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireTheme.kt`:
```kotlin
package dev.xaenox.uilib.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

@Composable
fun QuireTheme(
    palette: QuirePalette,
    content: @Composable () -> Unit,
) {
    val colors = palette.colors
    val fonts = rememberQuireFonts()
    val typography = remember(fonts) { QuireTypography.default(fonts) }
    val shapes = remember { QuireShapes() }
    val spacing = remember { QuireSpacing() }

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
                error = Color(0xFFB0681F),
                onError = colors.bg,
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
                error = Color(0xFFB0681F),
                onError = colors.bg,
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
    val colors: QuireColors
        @Composable get() = LocalQuireColors.current
    val typography: QuireTypography
        @Composable get() = LocalQuireTypography.current
    val shapes: QuireShapes
        @Composable get() = LocalQuireShapes.current
    val spacing: QuireSpacing
        @Composable get() = LocalQuireSpacing.current
}
```

- [ ] **Step 2: Verify compile**

Run: `./gradlew uiLib:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 3: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/theme/QuireTheme.kt
git commit -m "feat(uiLib): add QuireTheme composable bridging Material 3"
```

---

## Task 7: QFlatIndication (no-ripple flat hover/press)

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/foundation/QFlatIndication.kt`

- [ ] **Step 1: Implement the indication**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/foundation/QFlatIndication.kt`:
```kotlin
package dev.xaenox.uilib.foundation

import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.Modifier
import kotlinx.coroutines.launch

/**
 * Flat indication for Quire components — fills the background with the given color
 * on hover (lighter) or press (darker). No ripple, no scale, no animation.
 */
class QFlatIndication(
    private val hoverColor: Color,
    private val pressedColor: Color,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        QFlatIndicationNode(interactionSource, hoverColor, pressedColor)

    override fun equals(other: Any?): Boolean =
        other is QFlatIndication &&
            other.hoverColor == hoverColor &&
            other.pressedColor == pressedColor

    override fun hashCode(): Int = 31 * hoverColor.hashCode() + pressedColor.hashCode()
}

private class QFlatIndicationNode(
    private val interactionSource: InteractionSource,
    private val hoverColor: Color,
    private val pressedColor: Color,
) : Modifier.Node(), DrawModifierNode {

    private var isHovered = false
    private var isPressed = false

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is HoverInteraction.Enter -> { isHovered = true; invalidateDraw() }
                    is HoverInteraction.Exit -> { isHovered = false; invalidateDraw() }
                    is PressInteraction.Press -> { isPressed = true; invalidateDraw() }
                    is PressInteraction.Release -> { isPressed = false; invalidateDraw() }
                    is PressInteraction.Cancel -> { isPressed = false; invalidateDraw() }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val overlay = when {
            isPressed -> pressedColor
            isHovered -> hoverColor
            else -> Color.Transparent
        }
        if (overlay != Color.Transparent) drawRect(overlay)
        drawContent()
    }
}
```

- [ ] **Step 2: Verify compile**

Run: `./gradlew uiLib:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 3: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/foundation/QFlatIndication.kt
git commit -m "feat(uiLib): add QFlatIndication for editorial hover/press effects"
```

---

## Task 8: QIcons object (additional Quire icons)

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/icons/QIcons.kt`

The catalog needs icons not yet in `uiLib/.../components/icons/`. Add: `Star`, `StarFilled`, `Speaker`, `ChevDown`, `Clock`, `Book`, `More`, `Plus`, `Share`, `Check`. (More can be added later as needed; this set covers the catalog Components/Patterns tabs.)

Use stroke 1.75dp, viewBox 24×24, lucide-derived paths from `foundations.html § icons`.

- [ ] **Step 1: Implement the icons object**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/icons/QIcons.kt`:
```kotlin
package dev.xaenox.uilib.icons

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object QIcons {
    private val DefaultViewport = 24f

    private fun strokeIcon(name: String, build: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = DefaultViewport,
            viewportHeight = DefaultViewport,
        ).apply(build).build()

    private fun ImageVector.Builder.strokePath(pathData: String) {
        path(
            stroke = SolidColor(androidx.compose.ui.graphics.Color.Black),
            strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = { _parsePath(pathData, this) },
        )
    }

    val Speaker: ImageVector = strokeIcon("QIcons.Speaker") {
        strokePath("M11 5 L6 9 H2 V15 H6 L11 19 Z")
        strokePath("M15.54 8.46 a5 5 0 0 1 0 7.07")
        strokePath("M19.07 4.93 a10 10 0 0 1 0 14.14")
    }

    val ChevDown: ImageVector = strokeIcon("QIcons.ChevDown") {
        strokePath("M6 9 L12 15 L18 9")
    }

    val Star: ImageVector = strokeIcon("QIcons.Star") {
        strokePath(
            "M12 2.0 L14.81 7.69 L21.09 8.61 L16.55 13.04 L17.62 19.29 L12 16.34 L6.38 19.29 L7.45 13.04 L2.91 8.61 L9.19 7.69 Z"
        )
    }

    val StarFilled: ImageVector = ImageVector.Builder(
        name = "QIcons.StarFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = DefaultViewport,
        viewportHeight = DefaultViewport,
    ).apply {
        path(
            fill = SolidColor(androidx.compose.ui.graphics.Color.Black),
            pathFillType = PathFillType.NonZero,
            pathBuilder = {
                _parsePath(
                    "M12 2.0 L14.81 7.69 L21.09 8.61 L16.55 13.04 L17.62 19.29 L12 16.34 L6.38 19.29 L7.45 13.04 L2.91 8.61 L9.19 7.69 Z",
                    this,
                )
            },
        )
    }.build()

    val Clock: ImageVector = strokeIcon("QIcons.Clock") {
        strokePath("M12 2 A10 10 0 0 0 12 22 A10 10 0 0 0 12 2 Z")
        strokePath("M12 6 V12 L16 14")
    }

    val Book: ImageVector = strokeIcon("QIcons.Book") {
        strokePath("M4 19.5 A2.5 2.5 0 0 1 6.5 17 H20")
        strokePath("M6.5 2 H20 V22 H6.5 A2.5 2.5 0 0 1 4 19.5 V4.5 A2.5 2.5 0 0 1 6.5 2 Z")
    }

    val More: ImageVector = strokeIcon("QIcons.More") {
        strokePath("M12 11 A1 1 0 0 0 12 13 A1 1 0 0 0 12 11 Z")
        strokePath("M19 11 A1 1 0 0 0 19 13 A1 1 0 0 0 19 11 Z")
        strokePath("M5 11 A1 1 0 0 0 5 13 A1 1 0 0 0 5 11 Z")
    }

    val Plus: ImageVector = strokeIcon("QIcons.Plus") {
        strokePath("M12 5 V19")
        strokePath("M5 12 H19")
    }

    val Share: ImageVector = strokeIcon("QIcons.Share") {
        strokePath("M12 2 V15")
        strokePath("M7 7 L12 2 L17 7")
        strokePath("M20 15 V19 A2 2 0 0 1 18 21 H6 A2 2 0 0 1 4 19 V15")
    }

    val Check: ImageVector = strokeIcon("QIcons.Check") {
        strokePath("M20 6 L9 17 L4 12")
    }
}
```

NOTE: `_parsePath` does not exist in Compose's public API. The correct way to build paths in `ImageVector` is to use `moveTo`/`lineTo`/etc. inside `path { ... }`. Replace the helper above with direct usage:

```kotlin
private fun ImageVector.Builder.strokePath(builder: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
    path(
        stroke = SolidColor(androidx.compose.ui.graphics.Color.Black),
        strokeLineWidth = 1.75f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathFillType = PathFillType.NonZero,
        pathBuilder = builder,
    )
}

val ChevDown: ImageVector = strokeIcon("QIcons.ChevDown") {
    strokePath {
        moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f)
    }
}
```

The implementing agent should pattern-match the existing icons (`uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/icons/IconBack.kt` and friends) — they use the same `path { moveTo ... }` builder pattern — and port each glyph from `foundations.html § icons` (`<svg class="ico" viewBox="0 0 24 24">…</svg>`).

- [ ] **Step 2: Pattern-match existing icons and rewrite QIcons.kt using moveTo/lineTo/curveTo/arcToRelative builders**

Read `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/icons/IconSearch.kt` and follow its pattern. Each icon defined in `foundations.html § icons` SVG should map to a single `path { ... }` block.

- [ ] **Step 3: Verify compile**

Run: `./gradlew uiLib:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/icons/QIcons.kt
git commit -m "feat(uiLib): add QIcons (Star/Speaker/ChevDown/Clock/Book/More/Plus/Share/Check)"
```

---

## Task 9: Catalog scaffold + palette switcher

**Files:**
- Create: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`
- Create: `composeApp/src/commonMain/kotlin/catalog/CatalogPaletteSwitch.kt`

The catalog is a standalone composable. We wire it into Settings in Task 25. For now, it's reachable only via direct composable usage in previews / tests.

- [ ] **Step 1: Implement palette switcher**

Create `composeApp/src/commonMain/kotlin/catalog/CatalogPaletteSwitch.kt`:
```kotlin
package catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette

@Composable
fun CatalogPaletteSwitch(
    selected: QuirePalette,
    onSelect: (QuirePalette) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(Quire.colors.bg)
            .padding(horizontal = Quire.spacing.s5, vertical = Quire.spacing.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "PALETTE",
            style = Quire.typography.caps,
            color = Quire.colors.inkMuted,
        )
        Row(modifier = Modifier.padding(start = Quire.spacing.s3)) {
            QuirePalette.entries.forEach { p ->
                val isOn = p == selected
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(p.colors.bg)
                        .border(
                            width = if (isOn) 1.dp else 0.dp,
                            color = if (isOn) Quire.colors.ink else Color.Transparent,
                            shape = CircleShape,
                        )
                        .clickable { onSelect(p) },
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(2.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(p.colors.accent)
                            .border(1.2.dp, p.colors.bg, CircleShape),
                    )
                }
            }
        }
    }
}
```

- [ ] **Step 2: Implement catalog screen scaffold**

Create `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`:
```kotlin
package catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme

@Composable
fun QuireCatalogScreen(modifier: Modifier = Modifier) {
    var palette by rememberSaveable { mutableStateOf(QuirePalette.Navy) }

    QuireTheme(palette) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Quire.colors.bg),
        ) {
            CatalogPaletteSwitch(
                selected = palette,
                onSelect = { palette = it },
            )

            var tab by rememberSaveable { mutableStateOf(0) }
            TabRow(selectedTabIndex = tab) {
                listOf("Foundations", "Components", "Patterns").forEachIndexed { i, label ->
                    Tab(
                        selected = tab == i,
                        onClick = { tab = i },
                        text = { Text(label) },
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Quire.spacing.s5),
            ) {
                when (tab) {
                    0 -> CatalogFoundationsTab()
                    1 -> CatalogComponentsTab()
                    2 -> CatalogPatternsTab()
                }
            }
        }
    }
}

// Stubs — filled in by Tasks 21–23.
@Composable internal fun CatalogFoundationsTab() {
    Text("Foundations — pending", style = Quire.typography.body, color = Quire.colors.ink)
}
@Composable internal fun CatalogComponentsTab() {
    Text("Components — pending", style = Quire.typography.body, color = Quire.colors.ink)
}
@Composable internal fun CatalogPatternsTab() {
    Text("Patterns — pending", style = Quire.typography.body, color = Quire.colors.ink)
}
```

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/catalog/
git commit -m "feat(catalog): scaffold Quire catalog screen with palette switcher and tabs"
```

---

## Task 10: QCefrBadge

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QCefrBadge.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt` (move component preview into Components tab)

- [ ] **Step 1: Implement `QCefrBadge`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QCefrBadge.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QCefrBadge(level: String, modifier: Modifier = Modifier) {
    Text(
        text = level,
        color = Quire.colors.accent,
        style = Quire.typography.caps.copy(
            fontSize = 11.sp,
            letterSpacing = (1.5 / 11).em,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .border(0.5.dp, Quire.colors.edge, RoundedCornerShape(3.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}
```

- [ ] **Step 2: Wire into the Components tab**

In `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`, replace the `CatalogComponentsTab` stub with:
```kotlin
@Composable internal fun CatalogComponentsTab() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s6)) {
        SectionHeader("CEFR badge")
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
            listOf("A1","A2","B1","B2","C1","C2").forEach { QCefrBadge(it) }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        style = Quire.typography.caps,
        color = Quire.colors.accent,
    )
}
```
Add the new imports:
```kotlin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import dev.xaenox.uilib.components.QCefrBadge
```

- [ ] **Step 3: Verify compile + open the catalog on Android**

Run: `./gradlew composeApp:assembleDebug`
Expected: BUILD SUCCESSFUL.

Install on emulator and (after Task 25 lands) navigate to the catalog. Until Task 25, manually call `QuireCatalogScreen()` from a debug entry point or just rely on the next-task compile checks.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QCefrBadge.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QCefrBadge component"
```

---

## Task 11: QPosTag + QContentTag

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QPosTag.kt`
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QContentTag.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement both tags**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QPosTag.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QPosTag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Quire.colors.inkSecondary,
        style = Quire.typography.bodyL.copy(
            fontSize = 14.sp,
            fontStyle = FontStyle.Italic,
        ),
    )
}
```

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QContentTag.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QContentTag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Quire.colors.accent,
        style = Quire.typography.caps.copy(
            fontSize = 10.5f.sp,
            letterSpacing = (1.4 / 10.5).em,
        ),
    )
}
```

- [ ] **Step 2: Add to catalog Components tab**

Append to `CatalogComponentsTab` (after the CEFR section):
```kotlin
SectionHeader("POS & content tags")
Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
    QPosTag("adjective"); QPosTag("noun"); QPosTag("verb")
}
Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
    QContentTag("literary"); QContentTag("biology"); QContentTag("archaic")
}
```
Add imports for `QPosTag` and `QContentTag`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QPosTag.kt \
        uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QContentTag.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QPosTag and QContentTag components"
```

---

## Task 12: QSectionDivider

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSectionDivider.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement `QSectionDivider`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSectionDivider.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QSectionDivider(
    label: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    action: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label.uppercase(),
            color = Quire.colors.accent,
            style = Quire.typography.caps.copy(
                fontSize = 11.5f.sp,
                letterSpacing = (2.5 / 11.5).em,
            ),
        )
        if (count != null) {
            Text(
                text = " · $count",
                color = Quire.colors.inkMuted,
                style = Quire.typography.bodyItalic.copy(fontSize = 12.sp),
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .weight(1f)
                .height(1.dp)
                .drawBehind {
                    drawLine(
                        color = Quire.colors.rule,
                        start = Offset(0f, size.height / 2),
                        end = Offset(size.width, size.height / 2),
                        strokeWidth = 0.5.dp.toPx(),
                    )
                },
        )
        if (action != null && onActionClick != null) {
            Text(
                text = action,
                color = Quire.colors.accent,
                style = Quire.typography.label.copy(fontSize = 12.sp),
                modifier = Modifier
                    .clickable(onClick = onActionClick)
                    .padding(start = 6.dp),
            )
        }
    }
}
```

NOTE on `Modifier.weight(1f)`: `weight` is only available inside a `RowScope`. The above code is inside `Row { ... }` so it works. But `drawBehind` plus weight together can be flaky on some Compose versions; if the rule does not render at the expected width, replace the `Box` with a thin `androidx.compose.material3.HorizontalDivider` inside a weighted box. Keep the line at 0.5dp.

- [ ] **Step 2: Add to catalog**

Append to `CatalogComponentsTab`:
```kotlin
SectionHeader("Section divider")
QSectionDivider("Senses")
QSectionDivider("Senses", count = 4)
QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
```
Add `import dev.xaenox.uilib.components.QSectionDivider`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSectionDivider.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QSectionDivider (label + hairline + optional count/action)"
```

---

## Task 13: QChip

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QChip.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement `QChip`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QChip.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.foundation.QFlatIndication
import dev.xaenox.uilib.theme.Quire

@Composable
fun QChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg = when {
        selected -> Quire.colors.accent
        else -> Color.Transparent
    }
    val fg = when {
        !enabled -> Quire.colors.inkMuted
        selected -> Quire.colors.bg
        else -> Quire.colors.ink
    }
    val border = when {
        !enabled -> Quire.colors.ruleSoft
        selected -> Quire.colors.accent
        else -> Quire.colors.edge
    }

    Text(
        text = text,
        color = fg,
        style = Quire.typography.bodyItalic.copy(
            fontSize = 13.5f.sp,
            fontStyle = FontStyle.Italic,
        ),
        modifier = modifier
            .clip(Quire.shapes.pill)
            .background(bg)
            .border(0.5.dp, border, Quire.shapes.pill)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = QFlatIndication(
                    hoverColor = Quire.colors.ruleSoft.copy(alpha = 0.6f),
                    pressedColor = Quire.colors.rule.copy(alpha = 0.6f),
                ),
                onClick = onClick,
            )
            .padding(horizontal = 11.dp, vertical = 5.dp),
    )
}
```

- [ ] **Step 2: Add to catalog**

Append to `CatalogComponentsTab`:
```kotlin
SectionHeader("Chips")
Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    QChip("transient", onClick = {}, selected = true)
    QChip("fleeting", onClick = {})
    QChip("momentary", onClick = {})
    QChip("disabled", onClick = {}, enabled = false)
}
```

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QChip.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QChip (default/selected/disabled, pill, italic serif)"
```

---

## Task 14: QButton

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QButton.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement `QButton`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QButton.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire

enum class QButtonVariant { Primary, Secondary, Ghost, Icon }

@Composable
fun QButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: QButtonVariant = QButtonVariant.Secondary,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val colors = quireButtonColors(variant, enabled, pressed)

    val shape = Quire.shapes.md
    val base = modifier
        .clip(shape)
        .background(colors.bg)
        .border(0.5.dp, colors.border, shape)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )

    if (variant == QButtonVariant.Icon) {
        Box(modifier = base.size(36.dp), contentAlignment = Alignment.Center) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = colors.fg,
                    modifier = Modifier.size(16.dp),
                )
            } else {
                Row(content = content)
            }
        }
    } else {
        Row(
            modifier = base.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = colors.fg,
                    modifier = Modifier.size(16.dp),
                )
            }
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides colors.fg,
            ) {
                content()
            }
        }
    }
}

private data class QButtonColors(val bg: Color, val fg: Color, val border: Color)

@Composable
private fun quireButtonColors(
    variant: QButtonVariant,
    enabled: Boolean,
    pressed: Boolean,
): QButtonColors {
    val c = Quire.colors
    if (!enabled) {
        return when (variant) {
            QButtonVariant.Primary -> QButtonColors(c.rule, c.inkMuted, c.rule)
            else -> QButtonColors(Color.Transparent, c.inkMuted, c.ruleSoft)
        }
    }
    return when (variant) {
        QButtonVariant.Primary -> if (pressed) {
            QButtonColors(c.ink, c.bg, c.ink)
        } else {
            QButtonColors(c.accent, c.bg, c.accent)
        }
        QButtonVariant.Secondary -> if (pressed) {
            QButtonColors(c.rule, c.ink, c.edge)
        } else {
            QButtonColors(Color.Transparent, c.ink, c.edge)
        }
        QButtonVariant.Ghost -> if (pressed) {
            QButtonColors(c.rule, c.ink, Color.Transparent)
        } else {
            QButtonColors(Color.Transparent, c.ink, Color.Transparent)
        }
        QButtonVariant.Icon -> if (pressed) {
            QButtonColors(c.rule, c.ink, c.edge)
        } else {
            QButtonColors(Color.Transparent, c.ink, c.edge)
        }
    }
}
```

The text inside the `content` slot picks up `LocalContentColor`, so callers can simply pass `{ Text("Save") }` — the `Text` will inherit the right color. They can also override with an explicit `color = ...` if needed. Inside Text, callers should use `Quire.typography.label` to match the design.

- [ ] **Step 2: Add to catalog**

Append to `CatalogComponentsTab`:
```kotlin
SectionHeader("Button")
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    QButton(onClick = {}, variant = QButtonVariant.Primary) {
        Text("Save", style = Quire.typography.label)
    }
    QButton(onClick = {}) {
        Text("Collection", style = Quire.typography.label)
    }
    QButton(onClick = {}, variant = QButtonVariant.Ghost) {
        Text("Share", style = Quire.typography.label)
    }
    QButton(onClick = {}, variant = QButtonVariant.Icon, leadingIcon = QIcons.More) {}
}
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    QButton(onClick = {}, variant = QButtonVariant.Primary, enabled = false) {
        Text("Disabled", style = Quire.typography.label)
    }
}
```
Add imports for `QButton`, `QButtonVariant`, `dev.xaenox.uilib.icons.QIcons`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QButton.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QButton (Primary/Secondary/Ghost/Icon variants)"
```

---

## Task 15: QAudioButton

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QAudioButton.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement `QAudioButton`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QAudioButton.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire

enum class QAudioVariant { Primary, Secondary }

@Composable
fun QAudioButton(
    playing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: QAudioVariant = QAudioVariant.Secondary,
    enabled: Boolean = true,
) {
    val c = Quire.colors
    val bg = if (variant == QAudioVariant.Primary || playing) c.accent else Color.Transparent
    val borderColor = if (variant == QAudioVariant.Primary || playing) c.accent else c.edge
    val iconTint = when {
        !enabled -> c.inkMuted
        variant == QAudioVariant.Primary || playing -> c.bg
        else -> c.inkSecondary
    }

    val infinite = rememberInfiniteTransition(label = "audio-pulse")
    val pulseRadius by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (playing && enabled) 10f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = if (playing && enabled) 0.4f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse-alpha",
    )

    Box(
        modifier = modifier
            .size((28 + 20).dp)            // hit area + room for pulse halo
            .drawBehind {
                if (playing && enabled) {
                    drawCircle(
                        color = c.accent.copy(alpha = pulseAlpha),
                        radius = (14.dp.toPx()) + pulseRadius * density,
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(bg)
                .border(if (variant == QAudioVariant.Primary || playing) 0.dp else 0.75.dp, borderColor, CircleShape)
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = QIcons.Speaker,
                contentDescription = if (playing) "pause" else "play",
                tint = iconTint,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
```

- [ ] **Step 2: Add to catalog**

Append to `CatalogComponentsTab`:
```kotlin
SectionHeader("Audio button")
Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
    QAudioButton(playing = false, onClick = {}, variant = QAudioVariant.Primary)
    QAudioButton(playing = true, onClick = {}, variant = QAudioVariant.Primary)
    QAudioButton(playing = false, onClick = {})
    QAudioButton(playing = false, onClick = {}, enabled = false)
}
```
Add imports `QAudioButton`, `QAudioVariant`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QAudioButton.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QAudioButton with pulse animation when playing"
```

---

## Task 16: QSearchField

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSearchField.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement `QSearchField`**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSearchField.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconCross
import dev.xaenox.uilib.components.icons.IconSearch
import dev.xaenox.uilib.theme.Quire

@Composable
fun QSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClear: (() -> Unit)? = null,
    leadingIcon: ImageVector = IconSearch,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val filled = value.isNotEmpty()
    val c = Quire.colors

    val bg = when {
        !enabled -> c.ruleSoft
        focused || filled -> c.bg
        else -> c.ruleSoft
    }
    val borderColor = when {
        !enabled -> Color.Transparent
        focused -> c.accent
        filled -> c.edge
        else -> Color.Transparent
    }
    val textColor = if (enabled) c.ink else c.inkMuted

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Quire.shapes.md)
            .background(bg)
            .border(0.5.dp, borderColor, Quire.shapes.md)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .alpha(if (enabled) 1f else 0.6f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = if (focused || filled) textColor else c.inkMuted,
            modifier = Modifier.size(16.dp),
        )

        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                interactionSource = interactionSource,
                singleLine = true,
                cursorBrush = SolidColor(c.accent),
                textStyle = LocalTextStyle.current.copy(
                    color = textColor,
                    fontSize = 15.sp,
                    fontFamily = Quire.typography.body.fontFamily,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            if (!filled) {
                Text(
                    text = placeholder,
                    color = c.inkMuted,
                    style = Quire.typography.body.copy(fontSize = 15.sp),
                )
            }
        }

        if (filled && onClear != null) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(c.rule)
                    .clickable(onClick = onClear),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = IconCross,
                    contentDescription = "clear",
                    tint = c.bg,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
    }
}
```

NOTE: this re-uses the existing `IconSearch`/`IconCross` from `dev.xaenox.uilib.components.icons` rather than `QIcons` — those already match the design (search circle + handle, cross). Verify that they have stroke 1.75dp; if not, update them in this task.

- [ ] **Step 2: Add to catalog**

Append to `CatalogComponentsTab`:
```kotlin
SectionHeader("Search field")
var q1 by rememberSaveable { mutableStateOf("") }
var q2 by rememberSaveable { mutableStateOf("ephemeral") }
QSearchField(q1, { q1 = it }, placeholder = "Find a word")
QSearchField(q2, { q2 = it }, placeholder = "Find a word", onClear = { q2 = "" })
QSearchField("", {}, placeholder = "Search disabled", enabled = false)
```
Add imports: `import dev.xaenox.uilib.components.QSearchField`, `import androidx.compose.runtime.*`, `import androidx.compose.runtime.saveable.rememberSaveable`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSearchField.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QSearchField with empty/focused/filled/disabled states"
```

---

## Task 17: QFormsList + QFormsRow

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QFormsList.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QFormsList.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QFormsList(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth(), content = content)
}

@Composable
fun ColumnScope.QFormsRow(label: String, value: String) {
    val rule = Quire.colors.ruleSoft
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                // Top hairline (skipped for the first row via spacing below — the row
                // before us drew nothing on top, but its bottom is our top; this is
                // acceptable as long as the first row has no rule drawn above).
                drawLine(
                    color = rule,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 0.5.dp.toPx(),
                )
            }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            color = Quire.colors.inkSecondary,
            style = Quire.typography.bodyL.copy(
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
            ),
            modifier = Modifier.width(110.dp),
        )
        Text(
            text = value,
            color = Quire.colors.ink,
            style = Quire.typography.bodyL.copy(
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            ),
        )
    }
}
```

NOTE: the "first row has no top divider" rule is enforced by callers wrapping their first row in `QFormsList` — the list does not need to draw the top line itself. The first row's drawBehind still draws one line at y=0, which is fine because there's no preceding row.

Actually that's wrong — it does draw a line at the top of the first row. To fix it cleanly, drop the `drawBehind` from `QFormsRow` and instead let `QFormsList` interleave rows with a thin `HorizontalDivider`:

Rewrite the bottom half of the file:
```kotlin
@Composable
fun QFormsList(
    items: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, (label, value) ->
            if (index > 0) {
                androidx.compose.material3.HorizontalDivider(
                    thickness = 0.5.dp,
                    color = Quire.colors.ruleSoft,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = label,
                    color = Quire.colors.inkSecondary,
                    style = Quire.typography.bodyL.copy(
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                    ),
                    modifier = Modifier.width(110.dp),
                )
                Text(
                    text = value,
                    color = Quire.colors.ink,
                    style = Quire.typography.bodyL.copy(
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    ),
                )
            }
        }
    }
}
```

Drop the `QFormsRow` scoped extension; the list-takes-pairs API is simpler and avoids the hairline-on-first-row bug. The agent should implement only this final form.

- [ ] **Step 2: Add to catalog**

Append to `CatalogPatternsTab`:
```kotlin
SectionHeader("Word forms")
QFormsList(
    items = listOf(
        "comparative" to "more ephemeral",
        "superlative" to "most ephemeral",
        "noun" to "ephemerality",
        "adverb" to "ephemerally",
    ),
)
```
Add `import dev.xaenox.uilib.components.QFormsList`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QFormsList.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QFormsList for label-value tables"
```

---

## Task 18: QRelatedItem

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QRelatedItem.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QRelatedItem.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconArrowRight
import dev.xaenox.uilib.foundation.QFlatIndication
import dev.xaenox.uilib.theme.Quire

@Composable
fun QRelatedItem(
    word: String,
    pos: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = QFlatIndication(
                    hoverColor = Quire.colors.ruleSoft,
                    pressedColor = Quire.colors.rule,
                ),
                onClick = onClick,
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = word,
            color = Quire.colors.ink,
            style = Quire.typography.titleS.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2 / 18).em,
            ),
        )
        Text(
            text = pos,
            color = Quire.colors.inkSecondary,
            style = Quire.typography.bodyL.copy(
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
            ),
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = IconArrowRight,
            contentDescription = null,
            tint = Quire.colors.inkMuted,
            modifier = Modifier.size(14.dp),
        )
    }
}
```

NOTE: a list of `QRelatedItem` rows needs hairline dividers between rows. Either wrap each in `HorizontalDivider`, or follow the same pattern as `QFormsList` (in this case, the caller is responsible — most callers will inline a list inside the patterns tab). The component itself does not draw a divider.

- [ ] **Step 2: Add to catalog**

Append to `CatalogPatternsTab`:
```kotlin
SectionHeader("Related words")
QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
val related = listOf("transient", "fleeting", "evanescent", "ethereal")
related.forEachIndexed { idx, w ->
    if (idx > 0) HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
    QRelatedItem(word = w, pos = "adj.", onClick = {})
}
```
Add imports: `import androidx.compose.material3.HorizontalDivider`, `import dev.xaenox.uilib.components.QRelatedItem`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QRelatedItem.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QRelatedItem (word + pos + arrow row)"
```

---

## Task 19: QWordCard

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QWordCard.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QWordCard.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconArrowRight
import dev.xaenox.uilib.foundation.QFlatIndication
import dev.xaenox.uilib.theme.Quire

@Composable
fun QWordCard(
    word: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pos: String? = null,
    cefr: String? = null,
    gloss: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    showChevron: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = QFlatIndication(
                    hoverColor = Quire.colors.ruleSoft,
                    pressedColor = Quire.colors.rule,
                ),
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = word,
                    color = Quire.colors.ink,
                    style = Quire.typography.titleS.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3 / 19).em,
                    ),
                )
                if (pos != null) {
                    Text(
                        text = pos,
                        color = Quire.colors.inkSecondary,
                        style = Quire.typography.bodyL.copy(
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                        ),
                    )
                }
                if (cefr != null) {
                    QCefrBadge(level = cefr)
                }
            }
            if (gloss != null) {
                Text(
                    text = gloss,
                    color = Quire.colors.inkSecondary,
                    style = Quire.typography.bodyL.copy(fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (trailing != null) trailing()
        if (showChevron) {
            Icon(
                imageVector = IconArrowRight,
                contentDescription = null,
                tint = Quire.colors.inkMuted,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
```

- [ ] **Step 2: Add to catalog**

Append to `CatalogComponentsTab`:
```kotlin
SectionHeader("Word card")
Column {
    QWordCard("ephemeral", pos = "adj.", cefr = "C1",
        gloss = "Lasting for a very short time; transitory.", onClick = {})
    HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
    QWordCard("transient", pos = "adj.", cefr = "B2",
        gloss = "Lasting only for a short time; impermanent.", onClick = {})
    HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
    QWordCard("evanescent", pos = "adj.", cefr = "C2",
        gloss = "Soon passing out of sight, memory, or existence.", onClick = {})
}
```
Add `import dev.xaenox.uilib.components.QWordCard`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QWordCard.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QWordCard (word + pos + cefr + gloss + chevron)"
```

---

## Task 20: QSenseAccordion

**Files:**
- Create: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSenseAccordion.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Implement**

Create `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSenseAccordion.kt`:
```kotlin
package dev.xaenox.uilib.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconArrowRight
import dev.xaenox.uilib.theme.Quire

data class QSense(
    val pos: String,
    val tag: String? = null,
    val short: String,
    val full: String,
    val examples: List<String> = emptyList(),
)

@Composable
fun QSenseAccordion(
    senses: List<QSense>,
    openIndex: Int?,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().animateContentSize()) {
        senses.forEachIndexed { index, sense ->
            if (index > 0) {
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
            }
            QSenseRow(
                number = index + 1,
                sense = sense,
                open = openIndex == index,
                onClick = { onToggle(index) },
            )
        }
    }
}

@Composable
private fun QSenseRow(number: Int, sense: QSense, open: Boolean, onClick: () -> Unit) {
    val c = Quire.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Numeral circle
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (open) c.accent else Color.Transparent)
                    .border(0.5.dp, if (open) c.accent else c.rule, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$number",
                    color = if (open) c.bg else c.inkSecondary,
                    style = Quire.typography.titleS.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = sense.pos,
                        color = c.inkSecondary,
                        style = Quire.typography.bodyL.copy(
                            fontSize = 12.5.sp,
                            fontStyle = FontStyle.Italic,
                        ),
                    )
                    if (sense.tag != null) QContentTag(sense.tag)
                }
                Box(modifier = Modifier.padding(top = 4.dp)) {
                    if (open) {
                        Text(
                            text = sense.full,
                            color = c.ink,
                            style = Quire.typography.bodyL.copy(fontSize = 16.sp),
                        )
                    } else {
                        Text(
                            text = sense.short,
                            color = c.inkSecondary,
                            style = Quire.typography.bodyL.copy(
                                fontSize = 14.5.sp,
                                fontStyle = FontStyle.Italic,
                            ),
                        )
                    }
                }
            }
            Icon(
                imageVector = IconArrowRight,
                contentDescription = null,
                tint = c.inkMuted,
                modifier = Modifier
                    .size(14.dp)
                    .rotate(if (open) 90f else 0f),
            )
        }
        if (open) {
            Column(modifier = Modifier.padding(start = 40.dp, top = 8.dp)) {
                sense.examples.forEach { ex ->
                    Row(modifier = Modifier.padding(top = 7.dp)) {
                        Text(
                            text = "— ",
                            color = c.accentMuted,
                            style = Quire.typography.bodyItalic.copy(
                                fontSize = 14.5.sp,
                                fontStyle = FontStyle.Normal,
                            ),
                        )
                        Text(
                            text = ex,
                            color = c.inkSecondary,
                            style = Quire.typography.bodyItalic.copy(fontSize = 14.5.sp),
                        )
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 2: Add to catalog Patterns tab**

Append to `CatalogPatternsTab`:
```kotlin
SectionHeader("Sense accordion")
QSectionDivider("Senses", count = 4)
var openSense by rememberSaveable { mutableStateOf<Int?>(0) }
val senses = listOf(
    QSense(
        pos = "adj.",
        tag = "literary",
        short = "transitory, fleeting",
        full = "Lasting for a very short time; transitory, fleeting; of short duration in feeling, fame, or fashion.",
        examples = listOf(
            "The beauty of cherry blossoms is ephemeral.",
            "Fame in the internet age is often ephemeral.",
        ),
    ),
    QSense(
        pos = "adj.",
        tag = "biology",
        short = "plant with short life cycle",
        full = "Of a plant: completing its life-cycle in a few weeks.",
        examples = listOf("Desert ephemerals complete their life cycle in six weeks."),
    ),
    QSense(
        pos = "n.",
        tag = "archival",
        short = "of printed matter",
        full = "Printed material not intended to be preserved.",
        examples = listOf("The museum collects ephemera."),
    ),
)
QSenseAccordion(
    senses = senses,
    openIndex = openSense,
    onToggle = { i -> openSense = if (openSense == i) null else i },
)
```
Add imports `QSense`, `QSenseAccordion`.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/QSenseAccordion.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(uiLib): add QSenseAccordion with single-open semantics"
```

---

## Task 21: Catalog Foundations tab

**Files:**
- Create: `composeApp/src/commonMain/kotlin/catalog/CatalogFoundationsTab.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt` (replace the stub `CatalogFoundationsTab`)

- [ ] **Step 1: Build the Foundations tab**

Create `composeApp/src/commonMain/kotlin/catalog/CatalogFoundationsTab.kt`:
```kotlin
package catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.theme.Quire

@Composable
fun CatalogFoundationsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s7)) {
        // Colors
        QSectionDivider("Palette anatomy")
        ColorSwatchGrid()

        // Typography
        QSectionDivider("Typography")
        TypeSpecimens()

        // Spacing
        QSectionDivider("Spacing scale")
        SpacingScale()

        // Radii
        QSectionDivider("Radii")
        RadiiPreview()
    }
}

@Composable
private fun ColorSwatchGrid() {
    val c = Quire.colors
    val swatches = listOf(
        "bg" to c.bg,
        "ruleSoft" to c.ruleSoft,
        "rule" to c.rule,
        "edge" to c.edge,
        "inkMuted" to c.inkMuted,
        "inkSecondary" to c.inkSecondary,
        "ink" to c.ink,
        "accentMuted" to c.accentMuted,
        "accent" to c.accent,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
        swatches.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
                row.forEach { (name, color) ->
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f)
                                .clip(Quire.shapes.sm)
                                .background(color)
                                .border(0.5.dp, Quire.colors.edge, Quire.shapes.sm),
                        )
                        Text(
                            "--q-${name.replace(Regex("[A-Z]")) { "-${it.value.lowercase()}" }}",
                            color = Quire.colors.ink,
                            style = Quire.typography.mono.copy(fontSize = 11.sp),
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                // Pad row to 3 columns
                repeat(3 - row.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TypeSpecimens() {
    val t = Quire.typography
    val rows = listOf<Pair<String, androidx.compose.ui.text.TextStyle>>(
        "display" to t.display,
        "headword" to t.headword,
        "titleL" to t.titleL,
        "titleM" to t.titleM,
        "titleS" to t.titleS,
        "bodyL" to t.bodyL,
        "body" to t.body,
        "bodyItalic" to t.bodyItalic,
        "label" to t.label,
        "caps" to t.caps,
        "mono" to t.mono,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4)) {
        rows.forEach { (name, style) ->
            Column {
                Text(
                    name,
                    color = Quire.colors.inkMuted,
                    style = Quire.typography.mono.copy(fontSize = 10.5.sp),
                )
                Text(
                    text = "Lasting but a day",
                    color = Quire.colors.ink,
                    style = style,
                )
            }
        }
    }
}

@Composable
private fun SpacingScale() {
    val s = Quire.spacing
    val rows = listOf(
        "s0" to s.s0, "s1" to s.s1, "s2" to s.s2, "s3" to s.s3, "s4" to s.s4,
        "s5" to s.s5, "s6" to s.s6, "s7" to s.s7, "s8" to s.s8, "s9" to s.s9,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
        rows.forEach { (name, dp) ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(
                    name,
                    color = Quire.colors.ink,
                    style = Quire.typography.mono.copy(fontSize = 12.sp),
                    modifier = Modifier.width(40.dp),
                )
                Text(
                    "${dp.value.toInt()}dp",
                    color = Quire.colors.inkMuted,
                    style = Quire.typography.mono.copy(fontSize = 12.sp),
                    modifier = Modifier.width(60.dp),
                )
                Box(
                    modifier = Modifier
                        .width(dp)
                        .height(14.dp)
                        .background(Quire.colors.accent, Quire.shapes.xs),
                )
            }
        }
    }
}

@Composable
private fun RadiiPreview() {
    val pairs: List<Pair<String, Dp>> = listOf(
        "xs" to 4.dp, "sm" to 6.dp, "md" to 10.dp, "lg" to 14.dp, "pill" to 999.dp,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
        pairs.forEach { (name, _) ->
            val shape = when (name) {
                "xs" -> Quire.shapes.xs
                "sm" -> Quire.shapes.sm
                "md" -> Quire.shapes.md
                "lg" -> Quire.shapes.lg
                else -> Quire.shapes.pill
            }
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(shape)
                        .background(Quire.colors.accent),
                )
                Text(
                    name,
                    color = Quire.colors.ink,
                    style = Quire.typography.mono.copy(fontSize = 11.sp),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
```

- [ ] **Step 2: Wire it into the catalog**

In `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`, change the `CatalogFoundationsTab` stub to:
```kotlin
@Composable internal fun CatalogFoundationsTab() = CatalogFoundationsTabContent()
```

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/catalog/CatalogFoundationsTab.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(catalog): build Foundations tab (palette/typography/spacing/radii)"
```

---

## Task 22: Extract Components tab into its own file

By now `QuireCatalogScreen.kt` is large. Move the Components and Patterns content into dedicated files so the screen file stays the navigation shell.

**Files:**
- Create: `composeApp/src/commonMain/kotlin/catalog/CatalogComponentsTab.kt`
- Create: `composeApp/src/commonMain/kotlin/catalog/CatalogPatternsTab.kt`
- Modify: `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`

- [ ] **Step 1: Move components content into `CatalogComponentsTab.kt`**

Extract the block currently inside `internal fun CatalogComponentsTab()` (built up over Tasks 10–20). It contains: CEFR badge, POS/content tags, section dividers (move to patterns), chips, button, audio button, search field, word card.

Final file `composeApp/src/commonMain/kotlin/catalog/CatalogComponentsTab.kt` should look like:
```kotlin
package catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QAudioButton
import dev.xaenox.uilib.components.QAudioVariant
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QCefrBadge
import dev.xaenox.uilib.components.QChip
import dev.xaenox.uilib.components.QContentTag
import dev.xaenox.uilib.components.QPosTag
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.components.QWordCard
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire

@Composable
fun CatalogComponentsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s7)) {
        Section("CEFR badge") {
            Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
                listOf("A1","A2","B1","B2","C1","C2").forEach { QCefrBadge(it) }
            }
        }
        Section("POS & content tags") {
            Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
                    QPosTag("adjective"); QPosTag("noun"); QPosTag("verb")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
                    QContentTag("literary"); QContentTag("biology"); QContentTag("archaic")
                }
            }
        }
        Section("Chips") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {}, selected = true)
                QChip("fleeting", onClick = {})
                QChip("disabled", onClick = {}, enabled = false)
            }
        }
        Section("Button") {
            Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QButton(onClick = {}, variant = QButtonVariant.Primary) {
                        Text("Save", style = Quire.typography.label)
                    }
                    QButton(onClick = {}) {
                        Text("Collection", style = Quire.typography.label)
                    }
                    QButton(onClick = {}, variant = QButtonVariant.Ghost) {
                        Text("Share", style = Quire.typography.label)
                    }
                    QButton(onClick = {}, variant = QButtonVariant.Icon, leadingIcon = QIcons.More) {}
                }
                QButton(onClick = {}, variant = QButtonVariant.Primary, enabled = false) {
                    Text("Disabled", style = Quire.typography.label)
                }
            }
        }
        Section("Audio button") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QAudioButton(playing = false, onClick = {}, variant = QAudioVariant.Primary)
                QAudioButton(playing = true, onClick = {}, variant = QAudioVariant.Primary)
                QAudioButton(playing = false, onClick = {})
                QAudioButton(playing = false, onClick = {}, enabled = false)
            }
        }
        Section("Search field") {
            var q1 by rememberSaveable { mutableStateOf("") }
            var q2 by rememberSaveable { mutableStateOf("ephemeral") }
            Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
                QSearchField(q1, { q1 = it }, placeholder = "Find a word")
                QSearchField(q2, { q2 = it }, placeholder = "Find a word", onClear = { q2 = "" })
                QSearchField("", {}, placeholder = "Search disabled", enabled = false)
            }
        }
        Section("Word card") {
            Column {
                QWordCard("ephemeral", pos = "adj.", cefr = "C1",
                    gloss = "Lasting for a very short time; transitory.", onClick = {})
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard("transient", pos = "adj.", cefr = "B2",
                    gloss = "Lasting only for a short time; impermanent.", onClick = {})
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard("evanescent", pos = "adj.", cefr = "C2",
                    gloss = "Soon passing out of sight, memory, or existence.", onClick = {})
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
        Text(
            text = title.uppercase(),
            color = Quire.colors.accent,
            style = Quire.typography.caps,
        )
        content()
    }
}
```

- [ ] **Step 2: Build the Patterns tab in its own file**

Create `composeApp/src/commonMain/kotlin/catalog/CatalogPatternsTab.kt`:
```kotlin
package catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QFormsList
import dev.xaenox.uilib.components.QRelatedItem
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.components.QSense
import dev.xaenox.uilib.components.QSenseAccordion
import dev.xaenox.uilib.theme.Quire

@Composable
fun CatalogPatternsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s7)) {
        Section("Section divider") {
            Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4)) {
                QSectionDivider("Senses")
                QSectionDivider("Senses", count = 4)
                QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
            }
        }
        Section("Word forms") {
            QSectionDivider("Word forms")
            QFormsList(
                items = listOf(
                    "comparative" to "more ephemeral",
                    "superlative" to "most ephemeral",
                    "noun" to "ephemerality",
                    "adverb" to "ephemerally",
                ),
            )
        }
        Section("Related words") {
            QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
            val related = listOf("transient", "fleeting", "evanescent", "ethereal")
            related.forEachIndexed { idx, w ->
                if (idx > 0) HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QRelatedItem(word = w, pos = "adj.", onClick = {})
            }
        }
        Section("Sense accordion") {
            QSectionDivider("Senses", count = 3)
            var openSense by rememberSaveable { mutableStateOf<Int?>(0) }
            val senses = listOf(
                QSense("adj.", "literary", "transitory, fleeting",
                    "Lasting for a very short time; transitory, fleeting.",
                    listOf("The beauty of cherry blossoms is ephemeral.",
                           "Fame in the internet age is often ephemeral.")),
                QSense("adj.", "biology", "plant with short life cycle",
                    "Of a plant: completing its life-cycle in a few weeks.",
                    listOf("Desert ephemerals complete their life cycle in six weeks.")),
                QSense("n.", "archival", "of printed matter",
                    "Printed material not intended to be preserved.",
                    listOf("The museum collects ephemera.")),
            )
            QSenseAccordion(
                senses = senses,
                openIndex = openSense,
                onToggle = { i -> openSense = if (openSense == i) null else i },
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
        Text(
            text = title.uppercase(),
            color = Quire.colors.accent,
            style = Quire.typography.caps,
        )
        content()
    }
}
```

- [ ] **Step 3: Trim the screen file**

In `composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt`, replace the inline tab stubs with:
```kotlin
@Composable internal fun CatalogFoundationsTab() = CatalogFoundationsTabContent()
@Composable internal fun CatalogComponentsTab() = CatalogComponentsTabContent()
@Composable internal fun CatalogPatternsTab() = CatalogPatternsTabContent()
```
Delete now-dead imports.

- [ ] **Step 4: Verify compile**

Run: `./gradlew composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/catalog/
git commit -m "refactor(catalog): extract Components and Patterns tab content into dedicated files"
```

---

## Task 23: Deprecate old uiLib components

**Files:**
- Modify: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/PrimaryButton.kt`
- Modify: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/SearchTextField.kt`
- Modify: `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/SearchTextFieldWithBackButton.kt`

- [ ] **Step 1: Add `@Deprecated` annotations**

For each of the three files above, add the annotation directly above the public composable signature:

```kotlin
@Deprecated(
    message = "Use QButton from Quire DS instead.",
    replaceWith = ReplaceWith(
        "QButton",
        imports = ["dev.xaenox.uilib.components.QButton", "dev.xaenox.uilib.components.QButtonVariant"],
    ),
    level = DeprecationLevel.WARNING,
)
@Composable
fun PrimaryButton(...)
```

For the search components, point to `QSearchField`:
```kotlin
@Deprecated(
    message = "Use QSearchField from Quire DS instead.",
    replaceWith = ReplaceWith(
        "QSearchField",
        imports = ["dev.xaenox.uilib.components.QSearchField"],
    ),
    level = DeprecationLevel.WARNING,
)
```

`SearchTextFieldWithBackButton` should similarly be deprecated, with a comment that the back-button pairing now lives at the caller (use `QButton(variant = QButtonVariant.Icon)` + `QSearchField`).

- [ ] **Step 2: Verify compile (warnings are fine; errors are not)**

Run: `./gradlew uiLib:compileDebugKotlinAndroid composeApp:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL with deprecation warnings on existing call sites.

- [ ] **Step 3: Commit**

```bash
git add uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/PrimaryButton.kt \
        uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/SearchTextField.kt \
        uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/SearchTextFieldWithBackButton.kt
git commit -m "chore(uiLib): deprecate PrimaryButton and SearchTextField* in favor of Quire DS"
```

---

## Task 24: Wire catalog entry into Settings

**Files:**
- Read first: `composeApp/src/commonMain/kotlin/settings/SettingsContent.kt`
- Modify: `composeApp/src/commonMain/kotlin/settings/SettingsContent.kt`

The catalog is reachable from the Settings screen via a new row. To avoid touching Decompose navigation, we render the catalog as a fullscreen overlay controlled by local state.

- [ ] **Step 1: Read `SettingsContent.kt` to find the right place to add the row**

Run: `cat composeApp/src/commonMain/kotlin/settings/SettingsContent.kt`

Find the existing list of settings rows. The new row goes at the bottom of the list (above the footer if any).

- [ ] **Step 2: Add the catalog overlay**

At the top of `SettingsContent.kt`, near other state, add:
```kotlin
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import catalog.QuireCatalogScreen
```

Inside the root composable of `SettingsContent`, wrap the existing layout in a `Box` and append:
```kotlin
var showCatalog by rememberSaveable { mutableStateOf(false) }

Box(modifier = Modifier.fillMaxSize()) {
    // ↓ existing settings layout goes here, unchanged
    YourExistingSettingsLayout()

    if (showCatalog) {
        QuireCatalogScreen(modifier = Modifier.fillMaxSize())
    }
}
```

Add a row that flips the flag — find the existing row style in the file and follow it. Example pattern (adjust to match your existing rows' API):
```kotlin
// somewhere in the settings list, after existing rows:
SettingsRow(
    title = "Quire Catalog",
    subtitle = "Design system reference",
    onClick = { showCatalog = true },
)
```

If `SettingsContent.kt` uses a custom row composable, mirror its signature. If it builds rows inline, add a `Row` / `Column` block with matching styling.

When the catalog is shown, add a back-handler — at the start of `QuireCatalogScreen` use:
```kotlin
// Inside QuireCatalogScreen — modify Task 9's file to accept an onClose callback:
fun QuireCatalogScreen(
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
)
```
And render a small `QButton(variant = QButtonVariant.Icon, leadingIcon = IconBack)` in the top bar that calls `onClose()` when not null.

- [ ] **Step 3: Verify compile**

Run: `./gradlew composeApp:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Install and visual-verify on Android**

Run: `./gradlew composeApp:installDebug`
Launch the app, open Settings, tap "Quire Catalog", confirm the catalog opens, switch palettes (Navy ↔ Ink), navigate through Foundations / Components / Patterns tabs, tap back arrow to return to Settings.

- [ ] **Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/settings/SettingsContent.kt \
        composeApp/src/commonMain/kotlin/catalog/QuireCatalogScreen.kt
git commit -m "feat(catalog): wire Quire Catalog entry into Settings"
```

---

## Task 25: Final build verification on both platforms

- [ ] **Step 1: Clean Android build**

Run: `./gradlew composeApp:clean composeApp:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 2: iOS framework build**

Run: `./gradlew composeApp:linkPodDebugFrameworkIosSimulatorArm64`
Expected: BUILD SUCCESSFUL.
(If the Gradle task name differs in this project, look for `link*FrameworkIos*` in `./gradlew composeApp:tasks --all | grep -i framework`.)

- [ ] **Step 3: Install on iOS simulator and visually verify**

Build/run via Xcode (open `iosApp/iosApp.xcodeproj`) targeting an iPhone simulator. Open Settings → Quire Catalog. Confirm:
- Fraunces renders for headwords and body
- Inter renders for buttons/labels
- JetBrains Mono renders for IPA/token names
- Small-caps work on `caps` style and CEFR badges (if not — see fallback note in spec)
- Palette switch toggles colors instantly
- Audio button pulse animation runs smoothly when `playing = true`
- Sense accordion opens/closes with animation

- [ ] **Step 4: Run uiLib tests**

Run: `./gradlew uiLib:allTests`
Expected: PASS (QuireSpacing/QuireShapes/QuireColors tests from Tasks 2–4).

- [ ] **Step 5: Commit if any fixups landed**

If any cross-platform fix-ups were needed (e.g. swapping `smcp` for uppercase fallback because Skia/iOS rejected the OpenType feature):
```bash
git add <changed files>
git commit -m "fix(uiLib): platform-specific fixups for Quire DS"
```

If no changes needed, skip this step.

---

## Self-review checklist (executed during plan writing)

- **Spec coverage:** all 9 spec sections are covered. Token system → Tasks 2–6. QFlatIndication → Task 7. Icons → Task 8. 12 components → Tasks 10–20. Catalog → Tasks 9 + 21–22 + 24. Deprecation → Task 23. Final verification → Task 25. Fonts setup → Task 1.
- **Placeholder scan:** the only ambiguous step is Task 24 step 2 ("find the existing row style in the file and follow it") — this is intentional because `SettingsContent.kt` has not been read by the planner. The agent must read it before modifying. This is not a placeholder for missing requirements; it is honest pointing at runtime context.
- **Type consistency:** `QuirePalette.Navy/Ink` used consistently; `QuireColors.bg/ink/etc.` consistent; `QButtonVariant.Primary/Secondary/Ghost/Icon` and `QAudioVariant.Primary/Secondary` distinct and consistent; `QSense(pos, tag, short, full, examples)` constructor matches across Tasks 20 and 22.
- **Known caveats baked into tasks:**
  - Task 8 contains a `_parsePath` placeholder and explicitly tells the agent to rewrite it using the existing icon files as a pattern reference.
  - Task 17 walks through a flawed first implementation and then commits to the cleaner `items: List<Pair<String, String>>` API — the agent should only implement the second form.
  - Task 25 platform-specific fallback for OpenType `smcp` is acknowledged; the agent verifies during step 3 and patches in step 5 if needed.
