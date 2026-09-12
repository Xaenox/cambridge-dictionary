# Retention & Conversion Improvement Plan

**Дата создания:** 19 января 2026
**Статус:** В работе

---

## Executive Summary

Анализ данных из Amplitude и AppsFlyer выявил ключевые проблемы:
1. **Низкий D1 retention (8%)** при бенчмарке 20-30% для Education
2. **29% пользователей не делают ни одного поиска** — проблема активации
3. **22.8% поисков неуспешные** — UX проблемы и ограничения API
4. Приложение работает как "use once and forget" утилита

**Важно:** Проблемы с онбордингом были техническими (баги трекинга), а не реальными отвалами пользователей. Онбординг completion rate 59.5% — приемлемо для Education.

---

## Current Metrics vs Benchmarks

| Metric | Current | Benchmark | Gap | Priority |
|--------|---------|-----------|-----|----------|
| D1 Retention | 8% | 20-30% | CRITICAL | P0 |
| D7 Retention | 6.6% | 10-18% | HIGH | P1 |
| D30 Retention | 2.3% | 5-10% | HIGH | P1 |
| Install → Search | 70.9% | >80% | MEDIUM | P2 |
| Search Success Rate | 77.2% | >90% | MEDIUM | P2 |
| DAU/MAU (Stickiness) | 8% | 10-15% | MEDIUM | P2 |
| Pronunciation Usage | -72% trend | — | HIGH | P1 |

---

## Improvement Plan

### Phase 1: Quick Wins (Week 1) — Activation & UX Fixes

#### 1.1 Block Empty Search Queries ✅ DONE
**Priority:** HIGH
**Effort:** 1 day
**Impact:** Search success rate +5-10%

**Problem:** 56 пустых поисковых запросов за месяц — пользователи нажимают поиск без ввода текста.

**Solution:**
- ~~Disable search button when input is empty~~
- ~~Show placeholder hint: "Type a word to search..."~~
- ✅ Add input validation before API call — implemented in `SearchComponent.onSearchQueryChanged()`

**Implementation:**
- Added `query.isBlank()` check at the start of `onSearchQueryChanged`
- Empty queries immediately clear results and return without API call or analytics

**Success Metric:** Empty search events → 0

---

#### 1.2 First Search Success Celebration
**Priority:** MEDIUM
**Effort:** 1 day
**Impact:** D1 +2-3%

**Problem:** Нет эмоциональной связи после первого успешного действия.

**Solution:**
- Confetti/animation after first word searched
- Message: "Great! You've started learning!"
- Subtle, non-intrusive celebration

**Success Metric:** D1 retention for users who see celebration vs control

---

#### 1.3 Make Pronunciation More Visible
**Priority:** HIGH
**Effort:** 1-2 days
**Impact:** Pronunciation usage back to baseline

**Problem:** Pronunciation events dropped 72% (Nov: 125 → Jan: 35). Feature is dying.

**Solution:**
- Auto-play pronunciation on first word view (with setting to disable)
- Larger, more prominent play button
- Visual indication of British vs American pronunciation

**Success Metric:** Pronunciation plays/month > 100

---

### Phase 2: Activation Improvement (Week 2-3)

#### 2.1 Onboarding "Try Search" Step
**Priority:** HIGH
**Effort:** 3-4 days
**Impact:** Install→Search +10%, D1 +3-5%

**Problem:** 29% пользователей никогда не делают поиск. Они не понимают ценность приложения.

**Solution:**
Add interactive step in onboarding:
1. Show search field with prompt: "Try searching for a word"
2. Suggest a simple word (e.g., "hello", "love", "happy")
3. Show result preview
4. Celebrate: "You found your first word!"

**Success Metric:**
- Install → First Search > 85%
- Onboarding completion rate maintained > 55%

---

#### 2.2 Push Notifications for Word of the Day
**Priority:** HIGH
**Effort:** 2-3 days
**Impact:** D1 +5-8%

**Problem:** 30% of DAU already uses Word of the Day, but no trigger to return.

**Solution:**
- Daily push notification at optimal time (8-9 AM local)
- Content: Word of the Day with brief definition
- Deep link directly to word details

**Success Metric:**
- Push open rate > 5%
- D1 retention +5%

---

#### 2.3 Post-Search Engagement Loop
**Priority:** MEDIUM
**Effort:** 1 week
**Impact:** Sessions/DAU > 1.5

**Problem:** Users search one word and leave. No reason to explore more.

**Solution:**
After viewing word details, show:
- "Related words" section
- "You might also like..." suggestions
- "Did you know?" interesting facts about the word

**Success Metric:** Searches per session > 2

---

### Phase 3: Habit Formation (Week 4-5)

#### 3.1 Learning Streaks & Progress
**Priority:** MEDIUM
**Effort:** 1 week
**Impact:** D7 +3-5%

**Problem:** No sense of progress or investment.

**Solution:**
- Track daily usage streaks
- Weekly summary: "You learned X new words!"
- Simple gamification without being annoying

**Success Metric:** D7 retention +5%, DAU/MAU > 12%

---

#### 3.2 Favorites Reminder System
**Priority:** MEDIUM
**Effort:** 3-4 days
**Impact:** Favorites adoption +15%

**Problem:** Only 17% users add favorites. Missed opportunity for retention.

**Solution:**
- Prompt to add first favorite during onboarding
- Weekly push: "Review your X saved words"
- Simple flashcard/quiz mode for favorites

**Success Metric:** Favorites adoption > 30%

---

#### 3.3 Improve Search for Edge Cases
**Priority:** LOW
**Effort:** 1 week
**Impact:** Search success +5%

**Problem:** 22.8% searches fail. Common patterns:
- Abbreviations (PLC, ABS)
- Phrases ("word processor", "gear up")
- Misspellings

**Solution:**
- Show "Did you mean..." for similar words
- Better error message: "Try searching for individual words"
- Spelling suggestions

**Success Metric:** Search success rate > 85%

---

### Phase 4: Regional Optimization (Week 6-8)

#### 4.1 Localized Push Times
**Priority:** LOW
**Effort:** 2-3 days
**Impact:** Push engagement +20%

**Problem:** 60% users from Tier 3 markets with different usage patterns.

**Solution:**
- Send notifications at local optimal times
- Consider timezone and typical usage hours

---

#### 4.2 Offline Mode Emphasis
**Priority:** LOW
**Effort:** 2 weeks
**Impact:** D7 in Tier 3 +3%

**Problem:** Users in India, Pakistan, Ethiopia have data cost concerns.

**Solution:**
- Cache viewed words for offline access
- Highlight offline capability in onboarding
- "Download for offline" option for favorites

---

## Implementation Roadmap

| Week | Tasks | Expected Impact |
|------|-------|-----------------|
| **Week 1** | 1.1, 1.2, 1.3 | Search UX improved, Pronunciation revived |
| **Week 2** | 2.1, 2.2 | Install→Search +10%, D1 +5% |
| **Week 3** | 2.3 | Sessions/DAU +0.3 |
| **Week 4** | 3.1, 3.2 | D7 +5%, Favorites +15% |
| **Week 5** | 3.3 | Search success +5% |
| **Week 6-8** | 4.1, 4.2 | Regional improvements |

---

## Success Metrics (90-day targets)

| Metric | Current | 30-Day Target | 90-Day Target |
|--------|---------|---------------|---------------|
| D1 Retention | 8% | 15% | 20% |
| D7 Retention | 6.6% | 10% | 14% |
| D30 Retention | 2.3% | 4% | 6% |
| Install → Search | 70.9% | 85% | 90% |
| Search Success | 77.2% | 85% | 90% |
| DAU/MAU | 8% | 12% | 15% |
| Pronunciation/month | 35 | 100 | 150 |
| Favorites Adoption | 17% | 25% | 35% |

---

## What NOT to Do

1. **DO NOT redesign onboarding** — 59.5% completion is acceptable, problems were tracking bugs
2. **DO NOT focus on acquisition** — retention is the bottleneck, not installs
3. **DO NOT add complex features** — users need simple, repeated value
4. **DO NOT over-gamify** — dictionary users want utility, not games

---

## Analytics Tracking Required

New events to add for measuring success:

| Event | Parameters | Purpose |
|-------|------------|---------|
| `empty_search_blocked` | — | Track how often validation triggers |
| `first_search_celebration_shown` | `word` | Track celebration impact |
| `push_notification_sent` | `type`, `word` | Track push performance |
| `push_notification_opened` | `type`, `word` | Measure push effectiveness |
| `related_word_clicked` | `source_word`, `clicked_word` | Track engagement loop |
| `streak_milestone_reached` | `days` | Track habit formation |

---

## Fixed Issues (for reference)

- [x] Analytics tracking bugs in onboarding flow
- [x] FCM token not saved for unauthenticated users
- [x] ClassNotFoundException on Android < 26 (DeviceIdProvider)
- [x] BillingClient NPE crash
- [x] screen_view for word_details not tracking (reported as fixed)

---

## Open Questions

1. **Push notification infrastructure** — Is FCM fully set up for marketing pushes?
2. **A/B testing capability** — Can we run experiments on onboarding changes?
3. **Offline caching** — What's the technical complexity for word caching?

---

*Last updated: 2026-01-19*
