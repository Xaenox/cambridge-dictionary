# Quire Design System в uiLib — design spec

**Дата:** 2026-05-17
**Скоуп:** uiLib + каталог-экран в composeApp. Миграция app-экранов (Home/Search/Result/Settings) — отдельной итерацией.
**Источник дизайна:** Quire DS v0.1 (handoff из Claude Design, см. `/tmp/anthropic-design/dictionary/project/design-system/`).
**M3-наработки из исходного бандла (`material3.html`/`material3.css`) НЕ используются** — мы делаем собственную адаптацию.

## Цель

Заменить текущую тему и компоненты uiLib на дизайн-систему Quire, адаптированную под Material 3. Quire — это editorial DS для словарного приложения: paper-палитры, типографика на Fraunces/Inter/JetBrains Mono, hairline-разделители вместо карточек.

## Принципы Quire (из `index.html` / `patterns.html`)

1. **Editorial, not decorative.** Иерархия — типографикой. Бордеры/коробки/elevation только когда заслуживают.
2. **One divider, many sections.** Каждый экран использует один small-caps + hairline для разделителей. Ритм этих разделителей — каркас страницы.
3. **Paper as theme.** Все цвета палитры построены вокруг цвета бумаги; accent живёт внутри её температуры.
4. Один primary action на экран. Сестринские действия — icon-only.
5. Один открытый sense за раз в accordion. Закрытые — italic descriptor.

## Архитектурный подход: гибрид Quire поверх M3

`QuireTheme(palette, content)` оборачивает `MaterialTheme`. Выставляет четыре `CompositionLocal` со всем набором Quire-токенов. M3 получает sensible mapping — стандартные `Material3*` компоненты (Snackbar, Dialog, DropdownMenu) продолжают работать и выглядеть согласно палитре.

### M3 mapping

| M3 ColorScheme role | Quire token |
|---|---|
| `background`, `surface` | `bg` |
| `onBackground`, `onSurface` | `ink` |
| `primary` | `accent` |
| `onPrimary` | `bg` |
| `secondary` | `accentMuted` (accent-2) |
| `onSecondary` | `bg` |
| `outline` | `edge` |
| `outlineVariant` | `rule` |
| `surfaceVariant` | `ruleSoft` |
| `onSurfaceVariant` | `inkSecondary` |
| `surfaceContainerHighest` | `ruleSoft` |
| `surfaceContainer`, `surfaceContainerHigh` | `ruleSoft` |
| `surfaceContainerLow`, `surfaceContainerLowest` | `bg` |
| `inverseSurface` | `ink` |
| `inverseOnSurface` | `bg` |
| `error` | `#B0681F` (warn из docs chrome) |
| `onError` | `bg` |

M3 `Typography` собирается из тех же `FontFamily.Quire*`:
- `displayLarge/Medium/Small` → Quire `display` (Fraunces 600 56sp)
- `headlineLarge/Medium/Small` → Quire `headword` (Fraunces 600 40sp)
- `titleLarge` → Quire `titleL` (Fraunces 600 32sp)
- `titleMedium` → Quire `titleM` (Fraunces 600 22sp)
- `titleSmall` → Quire `titleS` (Fraunces 600 18sp)
- `bodyLarge` → Quire `bodyL` (Fraunces 400 16sp)
- `bodyMedium` → Quire `body` (Inter 400 14sp)
- `bodySmall` → Quire `label` (Inter 500 13sp)
- `labelLarge/Medium/Small` → Inter 500 13/12/11 (M3 button label)

## Токены

### Колор-роли (9 на палитру)

| Property | Roль | Контраст-таргет |
|---|---|---|
| `bg` | поверхность (цвет бумаги) | — |
| `ink` | основной текст, headword, definition | ≥ 11:1 к `bg` |
| `inkSecondary` | вторичный текст, POS, examples | ≥ 6:1 к `bg` |
| `inkMuted` | caption, placeholder, inline separator | ≥ 3:1 к `bg` |
| `ruleSoft` | hairline между однородными рядами | — |
| `rule` | section dividers, default borders | — |
| `edge` | edge компонентов (chip/badge/audio/input) | — |
| `accent` | filled affordances (primary button, active, audio play) | ≥ 4.5:1 как текст на `bg` |
| `accentMuted` | hover/focus accent, em-dash префикс | — |

### Палитры (две: Navy light + Ink dark)

**Navy** (default light, ref):
```
bg          #F7F8FA
ink         #0A0E1A
inkSecondary #14233D
inkMuted    #54627A
rule        #C9D0DB
ruleSoft    #E2E6EC
edge        #BAC2CE
accent      #0F2547
accentMuted #1C3963
```

**Ink** (dark):
```
bg          #1A1814
ink         #F2EFE5
inkSecondary #B5AC95
inkMuted    #7A7264
rule        #3A3528
ruleSoft    #2A261C
edge        #3A3528
accent      #D6A370
accentMuted #E8BC8A
```

Остальные 6 палитр (cream/linen/moss/plum/news/indigo) — за бортом этой итерации, но `QuirePalette` enum проектируется расширяемым.

### Типографика (11 ролей)

| Role | Font/weight | Size/line-height | Tracking | Used for |
|---|---|---|---|---|
| `display` | Fraunces 600 | 56sp / 1.02 | -1.6 | hero |
| `headword` | Fraunces 600 | 40sp / 1.05 | -1.1 | заголовок словарной статьи |
| `titleL` | Fraunces 600 | 32sp / 1.1 | -0.6 | section title |
| `titleM` | Fraunces 600 | 22sp / 1.15 | -0.3 | subsection |
| `titleS` | Fraunces 600 | 18sp / 1.25 | -0.2 | card title |
| `bodyL` | Fraunces 400 | 16sp / 1.55 | 0 | definitions |
| `body` | Inter 400 | 14sp / 1.55 | 0 | UI prose |
| `bodyItalic` | Fraunces italic 400 | 14.5sp / 1.5 | 0 | examples (em-dash префикс) |
| `label` | Inter 500 | 13sp / 1.2 | 0 | buttons, nav |
| `caps` | Fraunces 500 small-caps | 11.5sp / 1.0 | 2.5 | section labels |
| `mono` | JetBrains Mono 400 | 12.5sp / 1.4 | 0 | IPA, tokens |

Compose small-caps реализуем через `fontFeatureSettings = "smcp"` (Fraunces поддерживает), tracking — через `letterSpacing`.

### Shapes (5 радиусов)

```kotlin
xs   = 4.dp   // badges
sm   = 6.dp   // code blocks
md   = 10.dp  // buttons (default)
lg   = 14.dp  // sheets
pill = 999.dp // chips
```

Мапятся в M3 `Shapes`:
- `extraSmall` → `xs`
- `small` → `sm`
- `medium` → `md`
- `large` → `lg`
- `extraLarge` → `lg` (M3 не имеет pill — отдельным токеном)

### Spacing (10 шагов)

```
s0=2, s1=4, s2=8, s3=12, s4=16, s5=20, s6=24, s7=32, s8=48, s9=64 (dp)
```

## Компоненты

Все в `dev.xaenox.uilib.components`. Все принимают `Modifier` первым параметром после обязательных.

### `QButton`
```kotlin
@Composable
fun QButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: QButtonVariant = QButtonVariant.Secondary,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    content: @Composable RowScope.() -> Unit,
)

enum class QButtonVariant { Primary, Secondary, Ghost, Icon }
```
Высота 38dp (38dp авто от padding 10/16 + line-height label), радиус `md` (10dp), border 0.5dp `edge` (Secondary) / `accent` (Primary) / transparent (Ghost). States:
- default / pressed (Primary: bg=ink; Secondary/Ghost: bg=rule) / focus (2dp accent outline, offset 2dp) / disabled (bg=rule, fg=inkMuted)
- **Hover** в Compose Multiplatform реагирует на desktop/web-цели; на Android/iOS state не возникает. На hover bg → ruleSoft (Secondary/Ghost) / accentMuted (Primary). Реализация — через `InteractionSource.collectIsHoveredAsState()`.
- icon variant — 36×36dp, padding 0
- gap между иконкой и текстом — 6dp

### `QAudioButton`
```kotlin
@Composable
fun QAudioButton(
    playing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: QAudioVariant = QAudioVariant.Secondary,
    enabled: Boolean = true,
)

enum class QAudioVariant { Primary, Secondary }
```
28dp circle. Primary: bg=accent, fg=bg. Secondary: outline 0.75dp edge. Playing: bg=accent + pulse-анимация (1.4s, box-shadow → используется `drawBehind` с `scale` cycle через `InfiniteTransition`).

### `QChip`
```kotlin
@Composable
fun QChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
)
```
Pill (radius `pill`), padding 5/11dp, font Fraunces italic 13.5sp. Selected: bg=accent, fg=bg. Disabled: fg=inkMuted, border=ruleSoft.

### `QSearchField`
```kotlin
@Composable
fun QSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClear: (() -> Unit)? = null,
    leadingIcon: ImageVector = QIcons.Search,
)
```
Состояния:
- empty (фокуса нет, текст пуст): bg=ruleSoft, border=transparent, fg=inkMuted (placeholder)
- focused: bg=bg, border=0.5dp accent, fg=ink
- filled: bg=bg, border=0.5dp edge, fg=ink, clear button
- disabled: opacity 0.6, fg=inkMuted

Радиус `md`, padding 10/14dp. Leading icon 16dp. Clear button — 18dp circle bg=rule, fg=bg, иконка cross 10dp.

### `QCefrBadge`
```kotlin
@Composable
fun QCefrBadge(level: String, modifier: Modifier = Modifier)
```
Outlined small-caps (Fraunces 500 sc 11sp tracking 1.5). Padding 2/8dp, radius 3dp, border 0.5dp edge, color accent.

### `QPosTag` / `QContentTag`
```kotlin
@Composable fun QPosTag(text: String, modifier: Modifier = Modifier)
@Composable fun QContentTag(text: String, modifier: Modifier = Modifier)
```
POS: Fraunces italic 14sp, color inkSecondary.
Content tag: Fraunces 500 small-caps 10.5sp tracking 1.4, color accent.

### `QSectionDivider`
```kotlin
@Composable
fun QSectionDivider(
    label: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    action: String? = null,
    onActionClick: (() -> Unit)? = null,
)
```
Подпись (caps style, accent color) + 0.5dp hairline до правого края. Опционально count (Fraunces italic 12sp inkMuted) и trailing action (label style, accent). Top margin s7 (32), bottom margin s3 (12dp) — задаются вызывающим, не внутри.

### `QWordCard`
```kotlin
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
)
```
Row: body (word [Fraunces 600 19sp tracking -0.3] + pos + cefr badge + 1-line gloss [Fraunces 400 14sp, ellipsis]) + optional trailing slot + chevron arrow (inkMuted, 14dp). Padding 14/4dp. Hairline divider 0.5dp ruleSoft top (кроме первой — управляется через `QWordCardList`). Hover bg=ruleSoft.

### `QFormsRow` / `QFormsList`
```kotlin
@Composable
fun QFormsList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit)

@Composable
fun ColumnScope.QFormsRow(label: String, value: String)
```
Label-value row: italic label (Fraunces italic 13sp inkSecondary, min-width 110dp) + value (Fraunces 500 16sp ink). Hairline ruleSoft top кроме первой строки. Padding 10/0dp, gap 12dp.

### `QRelatedItem`
```kotlin
@Composable
fun QRelatedItem(
    word: String,
    pos: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
)
```
Row: word (Fraunces 600 18sp tracking -0.2) + pos (Fraunces italic 13sp inkSecondary) + chevron right (inkMuted 14dp, margin-left auto). Padding 12/0dp, hairline ruleSoft top. Hover bg=ruleSoft.

### `QSenseAccordion`
```kotlin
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
)
```
Single-open accordion: `openIndex == null` означает «все закрыты»; при клике по открытой строке вызываем `onToggle(index)`, вызывающий код решает — закрыть (`null`) или ничего не делать. По Quire-принципу «один открытый sense за раз» — multi-open не предусмотрен. Каждая item — row на hairline ruleSoft (кроме первой). Слева — number circle 28×28dp (Fraunces 700 15sp). В closed: outline rule. В open: filled accent, fg=bg. Body: meta (POS abbr + content tag) + либо `short` (italic 14.5sp inkSecondary) если closed, либо `full` (Fraunces 400 16sp ink) если open. Chevron right (inkMuted 14dp), rotated 90° когда open. Expand section: examples с em-dash префиксом (accentMuted color), Fraunces italic 14.5sp.

### Иконки

`dev.xaenox.uilib.icons.QIcons` — object с `ImageVector`. Минимум для каталога и для существующих экранов:

Новые: `Star`, `StarFilled`, `Speaker`, `ChevDown`, `ChevUp`, `ArrowLeft`, `Clock`, `Book`, `Flame`, `Sparkles`, `Folder`, `Filter`, `Mic`, `Check`, `Menu`, `Share`, `More`, `Bell`, `Plus`, `User`, `Home` (новый, отличается от текущего).

Текущие (Search, Cross, ChevR/Back, Clipboard, FavoritesSelected, HomeSelected, Settings, SettingsSelected, Google, Apple, Sound, Delete, Dropdown, ArrowRight) — оставляем, но проверяем что stroke-width=1.75dp, viewBox 24×24, linecap/linejoin=round.

### Ripple

Quire не использует Material ripple — у него flat hover (bg ruleSoft) и press (bg rule). Реализуем через свой `Indication` в `foundation/QFlatIndication.kt`. M3-компоненты, использующиеся через `MaterialTheme`, могут оставить дефолтный ripple — это приемлемый компромисс.

## Шрифты

Бандлим в `uiLib/src/commonMain/composeResources/font/`:
- **Fraunces** — variable font (opsz, wght, SOFT, WONK), отдельно variable italic. OFL licence. Источник: Google Fonts. Используем веса 400/500/600/700.
- **Inter** — variable (opsz, wght). OFL. Веса 400/500/600/700.
- **JetBrains Mono** — variable (wght). OFL. Веса 400/500.

`Fonts.kt`:
```kotlin
val FontFamily.Companion.QuireSerif: FontFamily by lazy {
    FontFamily(
        Font(Res.font.fraunces_var, weight = FontWeight.Normal),
        Font(Res.font.fraunces_var, weight = FontWeight.Medium),
        Font(Res.font.fraunces_var, weight = FontWeight.SemiBold),
        Font(Res.font.fraunces_var, weight = FontWeight.Bold),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.Normal, style = FontStyle.Italic),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.Medium, style = FontStyle.Italic),
    )
}
// аналогично QuireSans (Inter), QuireMono (JetBrains Mono)
```

Прирост размера: ~1.5-2 MB к bundle. Acceptable.

## Файловая структура (новая)

```
uiLib/src/commonMain/
  composeResources/font/                       (новая директория, ~6 файлов TTF)
    fraunces_var.ttf
    fraunces_italic_var.ttf
    inter_var.ttf
    jetbrains_mono_var.ttf
  kotlin/dev/xaenox/uilib/
    theme/
      QuireTheme.kt          (composable + LocalQuireColors/Typography/Shapes/Spacing)
      QuireColors.kt         (class + Navy/Ink defaults + lerp)
      QuireTypography.kt     (class + 11 textStyle properties)
      QuireShapes.kt
      QuireSpacing.kt
      QuirePalette.kt        (enum: Navy, Ink — расширяем потом)
      Fonts.kt
    components/              (Q* компоненты — см. список выше)
      QButton.kt
      QAudioButton.kt
      QChip.kt
      QSearchField.kt
      QCefrBadge.kt
      QPosTag.kt
      QContentTag.kt
      QSectionDivider.kt
      QWordCard.kt
      QFormsList.kt
      QRelatedItem.kt
      QSenseAccordion.kt
    icons/
      QIcons.kt              (object с ImageVector)
    foundation/
      QFlatIndication.kt     (no-ripple Indication для bg-change hover)
    Platform.kt              (existing)
```

Текущие файлы:
- `PrimaryButton.kt`, `SearchTextField.kt`, `SearchTextFieldWithBackButton.kt` — помечаем `@Deprecated("Use QButton/QSearchField from Quire DS")`, не удаляем
- `RippleEffects.kt` — оставляем (может пригодиться composeApp до миграции)
- `icons/*` — оставляем, переезжаем в `QIcons` object в следующей итерации
- `utils/ModifierExtensions.kt` — оставляем

## Catalog-экран

В `composeApp` (не в uiLib — не хотим тянуть навигацию в библиотеку):

```
composeApp/src/commonMain/kotlin/dev/xaenox/cambridge/dictionary/catalog/
  QuireCatalogScreen.kt        (главный, с табами)
  CatalogFoundationsTab.kt
  CatalogComponentsTab.kt
  CatalogPatternsTab.kt
  CatalogPaletteSwitch.kt      (sticky top bar)
```

Точка входа — кнопка `Open Quire Catalog` в Settings. Виден всегда (не за debug-flag) — каталог одновременно служит документацией для разработчика и допустим как «easter egg» в проде. Если в репозитории уже есть подобный debug-flag, во время реализации обернём вход в него; если нет — не добавляем новой инфраструктуры.

Содержимое табов:

**Foundations:**
- Палитра-anatomy: 9 swatch текущей палитры + token-наименование
- Палитры-обзор: Navy и Ink рядом (по схеме `foundations.html § color-all`)
- Типографика: 11 ролей с примером и метой
- Spacing scale: 10 шагов с визуальным баром
- Radii: 5 радиусов с визуалом

**Components:** каждый компонент со всеми состояниями (default/hover/pressed/focus/disabled, варианты), как в `components.html`. Интерактивные (нажимаются).

**Patterns:** divider (basic / count / trailing action), sense accordion (с открытием), forms list, related list. + assembly — карточка слова целиком.

Сверху каждой страницы — sticky palette switcher (2 swatch: Navy, Ink), остаётся видимым при вертикальном скролле. State хранится в `rememberSaveable` внутри `QuireCatalogScreen` (не пробрасывается в системную тему).

## Что НЕ делаем в этой итерации

- Не мигрируем app-экраны (Home/Search V2/V1, Result, Settings, Favorites, History, Onboarding) — отдельный PR
- Не реализуем остальные 6 палитр (cream/linen/moss/plum/news/indigo) — enum проектируется расширяемым, добавим следом
- Не сохраняем выбор палитры в DataStore — параметр `palette` входной для `QuireTheme`, дефолт по `isSystemInDarkTheme()`
- Не удаляем deprecated `PrimaryButton`/`SearchTextField*` — это сделает PR миграции
- Не покрываем компоненты unit-тестами — визуальная проверка через каталог
- Не используем M3-наработки из исходного бандла (`material3.html`/`material3.css`)

## Верификация

- `./gradlew uiLib:build` — без ошибок компиляции
- `./gradlew composeApp:assembleDebug` — собирает с включённым catalog
- Запуск на Android-эмуляторе и iOS-симуляторе — каталог открывается, все компоненты рендерятся в Navy и Ink, переключение работает
- Визуальная сверка с `index.html`/`components.html`/`patterns.html`/`foundations.html`

## Риски

- **Размер бандла:** +1.5-2 MB от шрифтов. Acceptable для editorial-приложения.
- **Compose font feature settings:** `fontFeatureSettings = "smcp"` для small-caps — поддерживается в Compose 1.5+; нужно убедиться, что текущая версия (CMP 1.7+) рендерит. План B: использовать обычный uppercase с tracking.
- **Variable fonts на iOS:** Compose Multiplatform на iOS использует Skia — variable fonts поддерживаются. Если проблема — fallback на static weights (несколько отдельных TTF на каждый вес).
- **Pulse-анимация audio button:** `InfiniteTransition` на iOS работает корректно; визуальная сверка нужна.

## Уточнения после проверки на устройстве — 2026-10-14

- Крупные CTA: `QButtonSize.Large`, высота видимой поверхности не меньше 52 dp; Regular — 40 dp.
- Типографика статьи: `definition` — 20/30 sp, `example` — 16/25 sp. Источник сохраняет caption, выравнивается по End.
- Избранное в таббаре — Star / StarFilled. Настройки — шестерёнка с одним контуром в обоих состояниях.
- Радиусы xs/sm/md/lg/xlg — 4/6/10/14/24 dp, pill — 50%; sheet имеет только верхние углы 14 dp.
- Размеры экранов вне spacing используют семантический `QuireDimensions`.
