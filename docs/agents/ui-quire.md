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
| `QuireColors` | `bg`, `ink`, `inkSecondary`, `inkMuted`, `accent`, `accentMuted`, `rule`, `ruleSoft`, `edge`, `isDark` |
| `QuireTypography` | Fraunces (display/serif), Inter (text), JetBrains Mono (code) |
| `QuireMotion` | `pressInSpec`, `releaseSpec`, `pressedScale`, `stateColorSpec`, `stateFloatSpec`, `emphasisSpec`, `revealSpec`, `staggerMillis`, `enterDurationMillis` |

## Components

`QButton` · `QChip` · `QSearchField` · `QTextField` · `QWordCard` · `QRelatedItem` · `QSenseAccordion` · `QFormsList` · `QAudioButton` · `QCefrBadge` · `QPosTag` · `QContentTag` · `QSectionDivider` · `QBottomBar` · `QTabRow` · `QSettingsRow` · `QSwitch` · `QProgressBar` · `QLoadingIndicator` · `QIcons`

Interaction and motion helpers: `QPressIndication` (flat editorial hover/press), `QHaptics`, `QClickable`, `QEntrance` (opt-in staggered entrance).

Superseded by the above and kept only for un-migrated call sites: `PrimaryButton`, `SearchTextField`, `SearchTextFieldWithBackButton`, `RippleEffects`. Touching one of those call sites is the moment to move it onto the Q\* equivalent.

## Adding a component

1. Put it in `uiLib/src/commonMain/kotlin/dev/xaenox/uilib/components/`, named `Q<Name>.kt`.
2. Build it from tokens only.
3. Colocate `@Preview` functions in the same file, light and dark.
4. Register it in the catalog so it stays visible: `composeApp/src/commonMain/kotlin/catalog/` — the screen is reachable from Settings.

`uiLib` is built as a classic `com.android.library` rather than a KMP library, so Android Studio can render those previews. Keep it that way.

## Design specs

- `docs/superpowers/specs/2026-05-17-quire-design-system-design.md` — palette, type scale, component inventory
- `docs/superpowers/specs/2026-05-23-quire-component-animations-design.md` — motion tokens and per-component animation behaviour
