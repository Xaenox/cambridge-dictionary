---
name: rules-quire-ui
description: Quire design system conventions for cambridge-dictionary — build UI from the uiLib Q* components and QuireSpacing/QuireShapes/QuireColors/QuireTypography/QuireMotion tokens instead of raw Material 3, hardcoded colours, dp or durations; QuireTheme palettes, colocated previews, catalog registration, superseded components. EXTENDS rules-kmp-compose — invoke /rules-kmp-compose and /rules-android-kotlin as well. Invoke ALWAYS at implementation start when writing or editing Compose UI in this repository. Triggers on editing @Composable functions, files under composeApp/ or uiLib/, theming, spacing or colour work, and on adding a component. Does NOT trigger for non-UI Kotlin work such as repositories, Koin wiring or analytics.
---

> **Extends [rules-kmp-compose].** All KMP and Android/Kotlin rules apply on top of these — invoke `/rules-kmp-compose` and `/rules-android-kotlin` as well. This skill is the design-system delta for this repository.

# Quire design system (`uiLib`)

All UI is built from Quire. `composeApp` is fully migrated onto it; reaching for a raw Material 3 component or a hardcoded colour, dp or duration puts the screen out of the system.

## Theme

`QuireTheme(palette, content)` wraps the app in `composeApp/src/commonMain/kotlin/App.kt` and bridges Material 3, so `MaterialTheme.*` still resolves inside. Two palettes: `QuirePalette.Navy` (shipping) and `QuirePalette.Ink`. Previews and the catalog switch between them.

## Tokens

Reach through the composition locals, never through literals.

| Token | Values |
|---|---|
| `QuireSpacing` | `s0`…`s9` |
| `QuireShapes` | `xs`, `sm`, `md`, `lg`, `xlg`, `pill` |
| `QuireColors` | `bg`, `ink`, `inkSecondary`, `inkMuted`, `accent`, `accentMuted`, `rule`, `ruleSoft`, `edge`, `danger`, `onDanger`, `isDark` |
| `QuireTypography` | Fraunces (display/serif), Inter (text), JetBrains Mono (code) |
| `QuireMotion` | `pressInSpec`, `releaseSpec`, `pressedScale`, `stateColorSpec`, `stateFloatSpec`, `emphasisSpec`, `revealSpec`, `staggerMillis`, `enterDurationMillis` |

## Components

`QButton` · `QChip` · `QSearchField` · `QTextField` · `QWordCard` · `QRelatedItem` · `QSenseAccordion` · `QFormsList` · `QAudioButton` · `QCefrBadge` · `QPosTag` · `QContentTag` · `QSectionDivider` · `QBottomBar` · `QTabRow` · `QSettingsRow` · `QSwitch` · `QProgressBar` · `QLoadingIndicator` · `QScaffold` · `QBottomSheet` · `QDivider` · `QIcons`

`QScaffold`, `QBottomSheet` and `QDivider` are thin aliases over the Material `Scaffold`, `ModalBottomSheet` and `HorizontalDivider` — they exist so a screen never imports Material for structure. All three default to the Quire palette. `QBottomSheet` deliberately takes `skipPartiallyExpanded: Boolean` rather than Material’s `SheetState`, which is experimental and would push the opt-in back onto every call site.

`QIcons` is the single icon set — one object, every glyph 24×24, drawn in black and tinted at the call site. The bottom bar uses the `X` / `XSelected` pairs (`Home`, `Favorites`, `Settings`). There is no second icon package; if a glyph is missing, add it to `QIcons`.

Interaction and motion helpers: `QPressIndication` (flat editorial hover/press), `QHaptics`, `QClickable`, `QEntrance` (opt-in staggered entrance).

The only Material imports a screen may still carry are `Text` and `Icon` — Quire has no text or icon primitive, and both are styled from `Quire.typography` / `Quire.colors` at the call site. Everything else Material is a gap in the system: fill it with a `Q*` component rather than reaching past it.

## Adding a component

1. Put it in `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/`, named `Q<Name>.kt`.
2. Build it from tokens only.
3. Colocate `@Preview` functions in the same file, light and dark.
4. Register it in the catalog so it stays visible: `composeApp/src/commonMain/kotlin/catalog/` — the screen is reachable from Settings.

`uiLib` is built as a classic `com.android.library` rather than a KMP library, so Android Studio can render those previews. Keep it that way.

## Design specs

- `docs/specs/2026-05-17-quire-design-system-design.md` — palette, type scale, component inventory
- `docs/specs/2026-05-23-quire-component-animations-design.md` — motion tokens and per-component animation behaviour
