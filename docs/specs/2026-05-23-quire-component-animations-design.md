# Quire Component Animations & Interaction Polish — Design

Date: 2026-05-23
Branch: `feat/press-indication-haptics`

## Goal

Walk every new Quire design-system component and add motion + interaction
polish: animate state transitions that currently snap, animate elements that
appear/disappear, and add tasteful (opt-in) entrances for static display
components. Each component is handled and committed separately.

## Foundation (already in place)

The press-indication + haptics + motion foundation is committed as the
baseline (`QuireMotion`, `QPressIndication`, `QClickable`, `QHaptics`, wired
through `QuireTheme`). Every interactive component already has press scale +
fade overlay + haptics. This work layers *state* and *content* motion on top.

## Shared additions — `QuireMotion`

Add themeable tokens so component motion stays centralised:

- `stateSpec: AnimationSpec<Color>`-friendly tween (~150ms, FastOutSlowIn) for
  colour / tint / border transitions.
- `emphasisSpec`: spring (medium-low bounce) for rotation + selection "pop".
- `revealSpec`: spec for appearing/disappearing content (clear button,
  accordion examples).
- `enterSpec` + `enterDurationMillis`: opt-in entrance for display components.

All gated by the existing `enabled` flag (reduce-motion hook).

## Per-component plan

| Component | Change |
|-----------|--------|
| QButton | `animateColorAsState` on bg/border/fg; fade the focus ring colour. |
| QChip | Animate selection colours; subtle scale "pop" + `Confirm` haptic on select. |
| QCefrBadge | Opt-in `animateEntrance` (fade + scale-in), default off. |
| QContentTag | Opt-in fade-in, default off. |
| QPosTag | No change (pure text label). |
| QRelatedItem | Chevron nudge-right on press; word colour settle. |
| QSearchField | Animate bg/border/icon tint; clear button via `AnimatedVisibility`; placeholder fade. |
| QSectionDivider | Rule line draws in (width sweep) on first show; action arrow nudge on press. |
| QSenseAccordion | Animate chevron rotation; animate numeral-circle colours; crossfade short↔full body; fade-in examples. |
| QWordCard | Chevron nudge-right on press (consistent with QRelatedItem). |
| QAudioButton | Animate bg/border/tint playing↔idle; gentle icon scale-settle on toggle. |
| QFormsList | Opt-in staggered row entrance (fade + slight slide), default off. |

## Constraints

- Entrance animations on display components (CefrBadge, ContentTag, FormsList)
  are opt-in via a flag defaulting to `false` — existing call sites and list
  performance are unaffected.
- All new motion reads from `QuireMotion`; nothing hard-codes durations except
  where a one-off infinite animation already exists (audio pulse).
- Compile-check (`:uiLib:compileCommonMainKotlinMetadata`) after each component;
  one focused commit per component.

## Out of scope

- Shared-element / navigation transitions between screens.
- Skeleton/shimmer loading states.
- iOS-specific richer haptics (the CMP haptic backend is sufficient for v1).

## Уточнения после проверки на устройстве — 2026-10-14

- Лёгкое вдавливание строк: масштаб 0.985; кнопки сохраняют 0.96.
- Завершённый короткий тап удерживает pressed минимум 90 мс, пока элемент существует. Действие не задерживается; отменённые жесты не вызывают действие или haptic.
- Haptic выполняется по завершённому клику. Обычные Tap/Press используют лёгкий системный TextHandleMove; Confirm остаётся отдельным сигналом.
- Loading кнопки сохраняет нормальные цвета и подпись со спиннером; отключает повторный клик. Это отдельное состояние от disabled.
- Дополнительные примеры раскрываются только по заголовку блока. Высота/прозрачность — 180 мс по токенам.
- Finite motion specs вычисляются из enabled (включая copy); disabled даёт snap. Это пока ручной параметр темы, без подключения системной reduce-motion.

## Повторная приёмка на OPPO — 2026-10-14

Эти уточнения заменяют прежнее решение «никогда не задерживать действие» для строк:
- QSettingsRow, QRelatedItem, QWordCard и строки избранного: подтверждённый клик показывает фазу press 120 мс перед callback. Повторный клик во время ожидания не запускает второй callback. При удалении из композиции/disable ожидание отменяется, при motion=false новое действие немедленно.
- Для строк масштабирование имеет pivot у trailing-края; стрелка и масштаб используют один progress. Вход 90 мс, выход 150 мс, без overshoot; ход стрелки 3 dp.
- Прозрачные фоны QButton сохраняют RGB соответствующей заливки при alpha=0, чтобы Oklab-интерполяция не давала тёмной вспышки. Loading сохраняет прежний контракт подписи/спиннера.
