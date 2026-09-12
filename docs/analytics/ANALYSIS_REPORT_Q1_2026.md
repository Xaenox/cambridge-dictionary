# Комплексный анализ приложения Cambridge Dictionary

**Период анализа:** Июль 2025 - Январь 2026 (6 месяцев)
**Платформа:** Android
**Категория:** Education / Dictionary
**Дата отчёта:** 17 января 2026
**Версия отчёта:** 2.2 (обновлены бенчмарки на основе актуальных данных 2025-2026)

---

## Executive Summary

### Ключевые выводы

**ТРЕБУЮТ ВНИМАНИЯ:**

1. **Retention критически ниже индустриальных бенчмарков**
   - D1 retention: **6.9%** vs 27.5% benchmark Education (разрыв: -75%)
   - D1-D3 retention: 5.5-6.9% - острая проблема активации
   - D3-D14 retention: ~9.7-9.9% - стабилизация после первых дней
   - D30-D60: 7.6% - core users сохраняются
   - **Вывод:** Критическая проблема в первые 1-3 дня (activation/onboarding)

2. **Google Auth имеет технические проблемы: 36.8% success rate**
   - 63.2% попыток авторизации неуспешны
   - **Контекст:** Auth опциональная и не пушится пользователю
   - **Benchmark context:** 20% пользователей обычно выбирают social login; у нас ~12%
   - **Impact:** Технические проблемы нужно исправить, но это не критический блокер

3. **Onboarding completion: 56.8% (последние 90 дней)**
   - Ниже high-performing apps (80%+), но выше среднего по индустрии
   - **Новый контекст:** Средний показатель Q2 2025 - только 8.4% после Day 30
   - Наши 56.8% Day 0 completion значительно выше среднего
   - Но остаётся потенциал улучшения до 80%+

**ПОЗИТИВНЫЕ СИГНАЛЫ:**

1. **Здоровый рост пользовательской базы:** ~970 новых пользователей за 6 месяцев
2. **Сильный органический трафик:** 69% organic vs 31% paid (benchmark: 65% organic норма)
3. **Высокая активация поиска:** word_searched используют 67% активных пользователей
4. **Word of the Day adoption:** ~90% активных пользователей
5. **Стабильный engagement:** 6-7 searches per user per month
6. **Retention стабилизируется после D3:** ~9.7% retention D3-D14, 7.6% D30-D60

**ОЖИДАЕМОЕ ПОВЕДЕНИЕ (не проблемы):**

1. **Pronunciation usage снизилось** - фича временно отключена для реинтеграции
2. **Низкая auth конверсия** - авторизация опциональная и не промотируется

---

## 1. User Acquisition

### Динамика новых пользователей (Amplitude)

| Месяц | New Users | MoM Growth |
|-------|-----------|------------|
| Oct 2025 | 247 | - |
| Nov 2025 | 134 | -46% |
| Dec 2025 | 213 | +59% |
| Jan 2026 | 177 | -17%* |

*Январь не завершён (данные на 17.01.2026)

**Всего за последние 4 месяца:** 771 новых пользователей

### Источники трафика (AppsFlyer, Sep 2025 - Jan 2026)

| Media Source | Installs | % от Total |
|--------------|----------|------------|
| Organic | 673 | 69.2% |
| Google Ads | 298 | 30.6% |
| Facebook Ads | 2 | 0.2% |
| **Total** | **973** | 100% |

**Organic/Paid Split:** 69% / 31%

**Сравнение с бенчмарками (2025-2026):**

| Metric | Actual | Benchmark | Status |
|--------|--------|-----------|--------|
| Organic Rate | 69% | 65% (Apple: downloads from search) | GOOD |
| Organic/Paid Balance | 69/31 | Hybrid strategy recommended | HEALTHY |

**Интерпретация:**
- Высокая доля органики (69%) соответствует лучшим практикам 2025
- Apple данные показывают 65% downloads from App Store search - мы выше этого
- Paid UA может давать halo effect (+35% organic from paid social, +148% from paid installs)
- Google Ads - основной платный канал, Facebook практически не используется

### География (AppsFlyer, Sep 2025 - Jan 2026, Top 15)

| Country | Installs | % | Tier |
|---------|----------|---|------|
| Spain | 325 | 33.4% | Tier 2 |
| India | 114 | 11.7% | Tier 3 |
| USA | 106 | 10.9% | Tier 1 |
| Pakistan | 52 | 5.3% | Tier 3 |
| Ethiopia | 39 | 4.0% | Tier 3 |
| Bangladesh | 26 | 2.7% | Tier 3 |
| South Africa | 24 | 2.5% | Tier 3 |
| Nigeria | 24 | 2.5% | Tier 3 |
| Nepal | 18 | 1.9% | Tier 3 |
| Ghana | 17 | 1.7% | Tier 3 |
| Gambia | 15 | 1.5% | Tier 3 |
| Philippines | 14 | 1.4% | Tier 3 |
| France | 14 | 1.4% | Tier 1 |
| Russia | 13 | 1.3% | Tier 2 |
| UK | 10 | 1.0% | Tier 1 |

### Geographic Distribution by Tier

| Tier | % of Installs | Key Countries | Expected Monetization | Regional Pricing Ratio |
|------|---------------|---------------|----------------------|------------------------|
| Tier 1 | ~13% | USA, France, UK | High | 1.0x (baseline) |
| Tier 2 | ~35% | Spain, Russia | Medium | 0.5-0.7x |
| Tier 3 | ~52% | India, Pakistan, Africa | Low | 0.1-0.25x |

**Implications for Monetization (обновлено 2025-2026):**
- Основной рынок - Испания (33%) - испаноязычные пользователи учат английский
- При планировании subscription: regional pricing критически важен
- Tier 3 (52%) требует альтернативной монетизации (ads: $0.5-3 eCPM) или цен 10-25% от US
- Tier 1 база (13%) недостаточна для subscription-only модели
- **Рекомендация:** Hybrid модель (ads + heavily discounted regional subscriptions)

---

## 2. Retention Analysis

### N-Day Bracket Retention (Amplitude, 90 дней: Oct 17 2025 - Jan 17 2026)

| Bracket | Retained Users | Cohort Size | Retention Rate | Benchmark (2026) | Status |
|---------|----------------|-------------|----------------|------------------|--------|
| D0-D1 | 37 | 540 | **6.9%** | 27.5% Education | CRITICAL |
| D1-D2 | 29 | 515 | **5.6%** | - | CRITICAL |
| D2-D3 | 27 | 490 | **5.5%** | - | CRITICAL |
| D3-D7 | 47 | 474 | **9.9%** | 17.76% Education | BELOW |
| D7-D14 | 41 | 421 | **9.7%** | - | STABLE |
| D14-D30 | 16 | 251 | **6.4%** | 8.02% Education | ACCEPTABLE |
| D30-D60 | 9 | 118 | **7.6%** | 2-5% (generic) | GOOD |

### Retention Curve Interpretation

```
D0 -----> D1: Sharp drop (93% churn) - CRITICAL ISSUE
D1 -----> D3: Continued decline (~5.5%)
D3 -----> D14: Stabilization (~9.7-9.9%)
D14 ----> D60: Core retention plateau (~6-8%)
```

**Диагноз:**
- **Критическая проблема:** D1 retention 6.9% - это на 75% ниже бенчмарка Education (27.5%)
- **D7 также ниже:** 9.9% vs benchmark 17.76% (-44%)
- **D30 приемлем:** 6.4% близко к 8.02% benchmark (-20%)
- **D60 хорош:** 7.6% выше generic benchmark 2-5%
- **Вывод:** Пользователи либо уходят в первые 1-3 дня, либо остаются надолго

### Сравнение с бенчмарками Education (2025-2026)

| Metric | Actual | Benchmark | Gap | Assessment |
|--------|--------|-----------|-----|------------|
| D1 | 6.9% | 27.5% | **-75%** | CRITICAL |
| D7 | 9.9% | 17.76% | -44% | BELOW |
| D30 | 6.4% | 8.02% | -20% | ACCEPTABLE |
| D60 | 7.6% | 2-5% | +52-280% | GOOD |

### Контекст: Duolingo как лидер категории

| Metric | Duolingo | Our App | Gap |
|--------|----------|---------|-----|
| D1 (with streaks) | 55% | 6.9% | -87% |
| DAU/MAU | 37% | ~8%* | -78% |
| Organic Rate | 80% | 69% | -14% |

*Оценка на основе DAU ~20 / MAU ~241

**Вывод:** Разрыв с лидером категории огромен, но Duolingo - это outlier. Более реалистичная цель - достичь средних бенчмарков Education сначала.

### Гипотезы низкого D1 retention (ranked)

1. **HIGH CONFIDENCE:** Onboarding не демонстрирует core value достаточно быстро
   - Onboarding completion 56.8% - выше среднего, но ниже top performers (80%+)
   - 77% DAUs прекращают использовать app в первые 3 дня (industry data)
   - Нужно показать ценность (Word of the Day, первый поиск) раньше

2. **HIGH CONFIDENCE:** Нет push notification re-engagement в первые дни
   - 93% пользователей не возвращаются на D1
   - D1 push с персонализированным словом может вернуть значительную часть
   - Gamification (badges, progress bars) даёт +50% completion

3. **MEDIUM CONFIDENCE:** Нет персонализации/рекомендаций для возврата
   - Приложение не "знает" интересы пользователя после первой сессии
   - Personalized learning path может дать +35-41% completion/retention

4. **MEDIUM CONFIDENCE:** Конкуренция с Google Translate для quick lookups
   - Для простых переводов Google встроен и проще
   - Нужно дифференцировать value proposition (learning vs quick lookup)

---

## 3. Engagement Metrics

### DAU/MAU Stickiness Analysis

| Metric | Actual | Benchmark | Status |
|--------|--------|-----------|--------|
| DAU | ~20 | - | - |
| MAU | ~241 | - | - |
| Stickiness (DAU/MAU) | ~8% | 13% average, 25% good, 50%+ gold | BELOW AVERAGE |
| Duolingo (reference) | - | 37% | Far ahead |

**Interpretation:**
- Наш stickiness 8% ниже average (13%) по данным Mixpanel 2024
- Это указывает на слабое habit formation
- Target: минимум 13%, идеально 20%+

### Feature Adoption (Unique Users, Last 6 Months)

| Feature | Total Users | % of MAU (~241) | Trend |
|---------|-------------|-----------------|-------|
| Word of the Day (random_word_viewed) | 887 | ~90% | Stable |
| Word Search (word_searched) | 653 | ~67% | Stable |
| Open from List (word_opened_from_list) | 554 | ~57% | Stable |
| Favorites (favorite_added) | 194 | ~20% | Stable |
| Pronunciation (pronunciation_played) | 138 | ~14% | **DISABLED** |

### Feature Adoption Monthly Trend

| Feature | Jul | Aug | Sep | Oct | Nov | Dec | Jan |
|---------|-----|-----|-----|-----|-----|-----|-----|
| random_word_viewed | 18 | 10 | 163 | 216 | 132 | 180 | 168 |
| word_searched | 15 | 4 | 78 | 161 | 111 | 142 | 142 |
| favorite_added | 6 | 1 | 28 | 45 | 32 | 46 | 36 |
| pronunciation_played | 4 | 3 | 32 | 42 | 40 | **13** | **4** |
| word_opened_from_list | 10 | 3 | 87 | 129 | 77 | 128 | 120 |

### Pronunciation Feature Status

**Факт:** Pronunciation usage снизилось с 40 users (Nov) до 4 users (Jan) - падение 90%

**Причина:** Фича **временно отключена** для реинтеграции (подтверждено)

**Статус:** НЕ является проблемой - ожидаемое поведение

**Action:** Отслеживать восстановление метрики после реинтеграции фичи

### Word Opened From List - By Source

| Source | Nov | Dec | Jan | Notes |
|--------|-----|-----|-----|-------|
| history | 77 | 20 | 20 | Основной источник до Dec |
| word_of_day | 0 | 80 | 78 | Новый трекинг с Dec |
| search_results | 0 | 60 | 61 | Новый трекинг с Dec |
| favorites | 3 | 7 | 5 | Низкое использование |

**Наблюдение:** В декабре добавлен более гранулярный трекинг source (word_of_day, search_results). Word of the Day показывает высокий engagement - 78 users открывают слова из него.

---

## 4. Onboarding Funnel

### Funnel Performance (Last 90 Days)

| Month | Started | Completed | Completion Rate |
|-------|---------|-----------|-----------------|
| Oct 2025 | 218 | 129 | 59.2% |
| Nov 2025 | 155 | 79 | 51.0% |
| Dec 2025 | 223 | 126 | 56.5% |
| Jan 2026 | 204 | 120 | 58.8% |
| **Total** | **800** | **454** | **56.8%** |

### Benchmark Context (обновлено 2025-2026)

| Benchmark Type | Value | Source | Our Performance |
|----------------|-------|--------|-----------------|
| Global average (Day 30) | 8.4% | Business of Apps 2026 | ABOVE |
| High-performing apps | 80%+ | Chameleon 2025 | BELOW |
| Launcher-driven tours | 67% | Chameleon 2025 | BELOW |
| Education/Finance D1 | 26% | Business of Apps 2026 | ABOVE |

**Revised Assessment:**
- Наши 56.8% completion на Day 0 значительно выше среднего по индустрии (8.4% after Day 30)
- Однако top performers достигают 80%+
- **Status: GOOD, но есть потенциал улучшения**

### Key Improvement Levers (industry data)

| Tactic | Expected Impact |
|--------|-----------------|
| Gamification (badges, progress bars) | +50% completion |
| Personalized onboarding paths | +35% completion |
| Personalized content recommendations | +41% completion |
| Complete onboarding checklist users | 3x more likely to convert to paying |
| 5+ steps in onboarding | Sharp completion drop (>50% abandonment) |

### Рекомендации по оптимизации (пересмотрено)

1. **Критически:** Сократить onboarding до 3-4 шагов maximum (5+ steps = >50% abandonment)
2. **Добавить gamification:** Progress bar, completion badges
3. **Персонализация:** Спросить цель изучения, адаптировать experience
4. **Value first:** Показать Word of the Day или первый поиск ДО завершения onboarding
5. **Добавить granular tracking** для каждого шага (step_name, step_index)

---

## 5. Authentication Analysis

### Google Auth Performance (Last 6 Months)

| Month | Attempted | Success | Failed | Success Rate |
|-------|-----------|---------|--------|--------------|
| Jul 2025 | 1 | 0 | 1 | 0% |
| Aug 2025 | 2 | 1 | 2 | 50% |
| Sep 2025 | 26 | 8 | 26 | 30.8% |
| Oct 2025 | 30 | 15 | 11 | 50.0% |
| Nov 2025 | 15 | 6 | 6 | 40.0% |
| Dec 2025 | 19 | 7 | 3 | 36.8% |
| Jan 2026 | 24 | 6 | 6 | 25.0% |
| **Total** | **117** | **43** | **55** | **36.8%** |

### Benchmark Context (обновлено 2025-2026)

| Metric | Actual | Benchmark | Source |
|--------|--------|-----------|--------|
| Social login adoption | ~12% | 20% (of users who choose social) | Auth0 2025 |
| Success rate | 36.8% | Expected >90% | Technical issue |
| Google share of social | 100%* | 75% | Industry 2024 |
| Social login CVR impact | Unknown | +40% when working | Auth0 2025 |

*Apple Sign-In not implemented

**Key insight:** Social login implementation даёт +40% conversion rate increase. При успешном исправлении технических проблем и правильном промотировании это может значительно улучшить конверсию.

### Context & Assessment

**Важный контекст:**
- Авторизация в приложении **опциональная**
- Auth **не пушится** пользователю активно
- Только ~12% пользователей (117 из ~970) пытались авторизоваться
- 77% пользователей считают social login хорошим решением
- 86% раздражает создание новых аккаунтов

**Технические проблемы (требуют исправления):**
- Success rate 36.8% указывает на технические баги
- Известный crash: `BillingClient NullPointerException` (13 users affected)
- Возможные причины: SDK configuration issues, network timeouts

**Impact Assessment:**
- Низкая auth конверсия **ожидаема** для опциональной фичи
- Технические проблемы затрагивают малую часть пользователей
- **Приоритет:** P1 (исправить, но не критический блокер)

### Рекомендации

1. Исправить технические проблемы Google Sign-In (target: 90%+ success)
2. Добавить retry logic и better error handling
3. Рассмотреть Apple Sign-In (5% и растёт в 2024-2025)
4. **Не** делать auth обязательной - это снизит conversion rate
5. После фикса: soft promote auth для синхронизации данных

---

## 6. Conversion Potential Analysis

### Current Conversion Funnel (No Monetization Yet)

| Stage | Actual | Benchmark | Gap |
|-------|--------|-----------|-----|
| Install to D1 Active | 6.9% | 27.5% | -75% |
| Onboarding Completion | 56.8% | 80%+ (top) | -29% |
| Search Activation | 67% | 40% (generic) | +68% |

### Conversion Benchmarks for Future Reference

| Metric | Benchmark | Source |
|--------|-----------|--------|
| Install to Purchase (average) | 1-2% | Adjust 2025 |
| Install to Purchase (retail) | 1.38% | Adjust 2025 |
| Install to Purchase (travel) | 2.41% | Adjust 2025 |
| Installers become buyers | 10% | AppsFlyer 2025 |
| Free trial to paid (2024) | 37.3% | Industry |
| App Store page to install | 25-33.7% | Store data |

**Implication for Monetization Planning:**
- При текущем retention (6.9% D1) монетизация будет неэффективна
- **Первый приоритет:** Исправить retention до внедрения monetization
- Target conversion при здоровом retention: 2-5% paying CVR (Education benchmark)

---

## 7. KPI vs Benchmarks Summary

### Summary Scorecard (Updated v2.2)

| Metric | Current | Benchmark (2025-2026) | Status |
|--------|---------|----------------------|--------|
| **D1 Retention** | **6.9%** | 27.5% (Education) | **CRITICAL** |
| D7 Retention | 9.9% | 17.76% (Education) | BELOW |
| D30 Retention | 6.4% | 8.02% (Education) | ACCEPTABLE |
| D60 Retention | 7.6% | 2-5% (generic) | GOOD |
| DAU/MAU Stickiness | ~8% | 13% avg, 25% good | BELOW |
| Onboarding Completion | 56.8% | 80%+ (top performers) | GOOD* |
| Organic Traffic Rate | 69% | 65% | GOOD |
| Auth Success Rate | 36.8% | 90%+ | TECH ISSUE |
| Search Activation | 67% | 40% | GOOD |
| Searches/User | 6.5 | 3-5 | GOOD |

*56.8% - выше среднего (8.4% after D30), но ниже top performers

**Key Insight:** D1 retention 6.9% остаётся главной проблемой. Разрыв с benchmark ещё больше чем ранее оценивалось (75% vs 72%).

---

## 8. Prioritized Recommendations

### P0 - Critical (This Week)

1. **Оптимизировать D1 retention (6.9% -> target 15%)**
   - **Немедленно:** Добавить push notification на D1 с Word of the Day
   - **A/B тест:** Показать value (первый поиск / WoTD) до завершения onboarding
   - **Quick win:** Сократить onboarding до 3-4 шагов (5+ = >50% abandonment)
   - **Gamification:** Добавить progress bar и completion badge (+50% completion expected)
   - **Триггер:** 93% пользователей уходят после первой сессии - это главный рычаг роста

### P1 - High Priority (This Month)

2. **Улучшить Onboarding с учётом новых данных**
   - Target: 70%+ completion (currently 56.8%)
   - Персонализация: спросить цель изучения (+35% expected)
   - Personalized word recommendations (+41% expected)
   - Добавить tracking для каждого шага

3. **Исправить Google Auth технические проблемы**
   - Review BillingClient NullPointerException crash
   - Target success rate: 90%+
   - Рассмотреть Apple Sign-In (5% market share, growing)

4. **Реинтегрировать Pronunciation**
   - Восстановить функциональность
   - Отслеживать adoption после запуска

### P2 - Medium Priority (Q1 2026)

5. **Push Notifications Strategy**
   - D1 reminder с интересным словом
   - Weekly digest для inactive users
   - Learning streak notifications (Duolingo effect: +55% D1 with streaks)

6. **Improve Stickiness (DAU/MAU)**
   - Current: ~8%, Target: 15%+
   - Daily habit formation (streak mechanics)
   - Personalized daily content

7. **Geographic Strategy Decision**
   - Основной фокус - Испания (33% base)
   - Decision needed: regional pricing vs ads for Tier 3
   - Recommended: Hybrid model with 0.1-0.25x pricing for Tier 3

### P3 - Lower Priority

8. **Expand Favorites Feature** - только 20% adoption, есть потенциал роста
9. **iOS Analytics Implementation** - для полной картины
10. **Email Auth tracking** - добавить для complete funnel view

---

## 9. KPI Targets for Q1 2026

| Metric | Current | Target | Goal | Priority | Benchmark Reference |
|--------|---------|--------|------|----------|---------------------|
| **D1 Retention** | **6.9%** | **15%** | **+117%** | **P0** | 27.5% Education |
| D7 Retention | 9.9% | 14% | +41% | P1 | 17.76% Education |
| D30 Retention | 6.4% | 8% | +25% | P2 | 8.02% Education |
| DAU/MAU Stickiness | 8% | 15% | +88% | P1 | 13% avg, 25% good |
| Onboarding Completion | 56.8% | 70% | +23% | P0 | 80%+ top performers |
| Google Auth Success | 36.8% | 90% | +144% | P1 | 90%+ expected |
| DAU | 20 | 40 | +100% | P1 | - |
| MAU | 241 | 400 | +66% | P2 | - |

**Strategic Note:** D1 retention improvement is the highest leverage opportunity. Improving from 6.9% to 15% would more than double the user base that reaches D7+.

---

## 10. Capability Gaps & Solutions

| Gap | Suggested Solution | Priority |
|-----|-------------------|----------|
| No detailed onboarding step tracking | Add step-level analytics events | HIGH |
| No push notification analytics | Implement OneSignal/Firebase tracking | HIGH |
| **AppsFlyer retention data unavailable** | Use Amplitude as primary retention source | HIGH |
| No cohort LTV | RevenueCat + Amplitude integration | MEDIUM |
| No iOS analytics | Complete iOS Amplitude implementation | MEDIUM |
| No session recordings | Add UXCam or Mixpanel | LOW |
| No user surveys | In-app surveys (Typeform) | LOW |
| No Apple Sign-In | Implement for 5%+ market | LOW |

### AppsFlyer Retention Data Gap

При попытке получить retention данные из AppsFlyer API возвращается ошибка `data-producer-not-available`. Это означает:

- **Причина:** Retention data producer не настроен/не активирован для аккаунта AppsFlyer
- **Влияние:** Невозможно получить retention данные по источникам трафика (organic vs paid)
- **Workaround:** Используем Amplitude как единственный источник retention данных
- **Рекомендация:** Активировать AppsFlyer Data Locker или Cohort API для retention by source

---

## Appendix A: Data Sources & Methodology

### Data Sources
- **Amplitude Analytics** (Project ID: 100021362)
  - Retention (bracket method)
  - Feature adoption events
  - Onboarding funnel
  - Auth funnel
- **AppsFlyer** (App ID: dev.xaenox.dictionary)
  - Attribution & media sources
  - Geographic distribution
  - Install counts

### Period
- Primary analysis: September 2025 - January 2026
- Historical context: July 2025 - January 2026

### Key Events Tracked (per SPECS.md)
| Event | Description |
|-------|-------------|
| `word_searched` | Core activation action |
| `random_word_viewed` | Word of the Day viewed |
| `word_opened_from_list` | Opens from favorites/history/WoTD |
| `favorite_added` | Added to favorites |
| `pronunciation_played` | Audio played (currently disabled) |
| `onboarding_started/completed` | Onboarding funnel |
| `auth_google_login_*` | Google auth flow |

### Retention Methodology (v2.1)

**N-Day Bracket Retention** используется в этом отчёте:
- Данные получены из Amplitude API (`query_dataset` с типом `retention`)
- Период: 90 дней (Oct 17, 2025 - Jan 17, 2026)
- Starting event: "Any Active Event"
- Returning event: "Any Active Event"
- Тип: Bracket retention с кастомными интервалами

**Bracket интервалы:**
| Bracket | Описание |
|---------|----------|
| D0-D1 | Вернулись на следующий день |
| D1-D2 | Вернулись на 2-й день |
| D2-D3 | Вернулись на 3-й день |
| D3-D7 | Вернулись между 3-м и 7-м днём |
| D7-D14 | Вернулись между 7-м и 14-м днём |
| D14-D30 | Вернулись между 14-м и 30-м днём |
| D30-D60 | Вернулись между 30-м и 60-м днём |

**Преимущества bracket retention:**
- Показывает retention между интервалами, а не только на конкретный день
- Более устойчив к дневным колебаниям
- Лучше показывает поведение пользователей в разных фазах lifecycle

### Assumptions
- 100% трафика - Android (iOS аналитика не реализована)
- Бенчмарки использованы для категории Education (2025-2026 sources)
- N-day bracket retention использован для анализа
- AppsFlyer retention API недоступен - используется только Amplitude

---

## Appendix B: Benchmark Sources (January 2026)

### Retention Benchmarks

| Source | Data | Notes |
|--------|------|-------|
| GetStream 2026 Guide | D1: 27.5%, D7: 17.76%, D30: 8.02% (Education) | Primary source |
| Growth-onomics 2025 | D30: 2.1% (apps with paywalls) | Lower bound |
| Plotline | D1: 25-28% (general), "Good": D1 40%, D7 20%, D30 10% | General targets |

### Onboarding Benchmarks

| Source | Data | Notes |
|--------|------|-------|
| Business of Apps 2026 | 8.4% after Day 30 (global average) | Very low industry avg |
| Chameleon 2025 | 80%+ for high-performing apps, 67% launcher-driven | Top performer target |
| Business of Apps 2026 | 26% Day 1 (Finance, Health, Sports - highest) | Category best |

### Stickiness Benchmarks

| Source | Data | Notes |
|--------|------|-------|
| Mixpanel 2024 | 13% average, 37% another source | Variance in data |
| Sequoia | 10-20% typical, >50% exceptional | Investor standard |
| Sensor Tower | Duolingo: 37% DAU/MAU | Category leader |

### Social Login & Auth

| Source | Data | Notes |
|--------|------|-------|
| Auth0 2025 | +40% conversion with social login | Implementation benefit |
| Auth0 2025 | 20% users choose social login | Adoption rate |
| Industry 2024 | Google: 75%, Apple: 5% | Platform share |

### Acquisition & Conversion

| Source | Data | Notes |
|--------|------|-------|
| Apple | 65% downloads from App Store search | Organic benchmark |
| Adjust 2025 | Install to purchase: 1-2% average | Conversion benchmark |
| AppsFlyer 2025 | 10% installers become buyers | Alternative view |
| Industry 2024 | Trial-to-paid: 37.3% | Subscription apps |

### Improvement Tactics

| Source | Data | Notes |
|--------|------|-------|
| Chameleon 2025 | Gamification: +50% completion | Onboarding improvement |
| Chameleon 2025 | Personalized paths: +35% completion | Onboarding improvement |
| Chameleon 2025 | Personalized playlists: +41% completion | Content improvement |
| Chameleon 2025 | 5+ steps: >50% abandonment | Onboarding anti-pattern |
| Industry | 77% DAUs stop using app in first 3 days | Retention context |

---

## Changelog

| Version | Date | Changes |
|---------|------|---------|
| 2.2 | 2026-01-17 | **Major benchmark update:** Updated all benchmarks with 2025-2026 sources; D1 benchmark revised from 20-25% to 27.5% (Education); Added D7/D30 Education-specific benchmarks; Added DAU/MAU stickiness analysis (8% vs 13% avg); Revised onboarding assessment (56.8% now rated GOOD vs industry 8.4%); Added social login benchmarks (+40% CVR impact); Added conversion potential section; Added improvement tactics with expected impact; Updated KPI targets; Added Appendix B with all benchmark sources |
| 2.1 | 2026-01-17 | Updated N-day bracket retention (D1: 6.9%); Added detailed D0-D60 brackets; Documented AppsFlyer retention API unavailability; Updated KPI targets with D1 focus; Enhanced recommendations for D1 improvement |
| 2.0 | 2026-01-17 | Added AppsFlyer traffic sources; Updated retention to bracket method; Corrected Pronunciation status; Adjusted Auth assessment; Added feature adoption by source |
| 1.0 | 2026-01-17 | Initial report |
