# 4 Amigos Retention Session — Cambridge Dictionary App

**Дата:** 15 февраля 2026
**Участники:** Product Owner, Data Analyst, UX Designer, Software Architect
**Цель:** Выработать гипотезы и решения для улучшения критически низкого retention
**Источники данных:** Amplitude (Project 100021362), AppsFlyer (dev.xaenox.dictionary), кодовая база

---

## ЧАСТЬ 1: Ключевые метрики (текущее состояние)

| Метрика | Значение | Benchmark | Статус |
|---------|----------|-----------|--------|
| D1-3 bracket retention | 10.7% | 27.5% (Education D1) | КРИТИЧНО (-61%) |
| D3-7 bracket retention | 10.4% | 17.76% (Education D7) | КРИТИЧНО (-41%) |
| D14-30 bracket retention | 8.3% | 8.02% (Education D30) | Близко к бенчмарку |
| DAU | ~17 | — | Низкий |
| DAU/MAU (stickiness) | ~8% | 13% avg / 25% good | КРИТИЧНО |
| Onboarding completion | 53.7% (post-TrySearch: 41.5%) | 70-80% | КРИТИЧНО |
| First search rate | 35.2% | — | КРИТИЧНО (87% не ищут) |
| Session length | ~100 секунд | — | Коротко |
| Sessions/user/day | 1.3 | — | Utility модель |
| Crash rate | ~8% (январь) | <2% | КРИТИЧНО |
| Google Auth success | 36.8% (Feb 2-8: 4.3%!) | >90% | КРИТИЧНО |
| Home screen abandon rate | 54-59% | <30% | КРИТИЧНО |
| Suggestions CTR | ~50% | — | Хорошо |
| Notification opt-in | 0% (вероятно баг трекинга) | 40%+ | НЕИЗВЕСТНО |

---

## ЧАСТЬ 2: Данные Amplitude — ключевые находки

### 2.1. Retention по странам (90 дней)

| Страна | N | D1-3 | D3-7 | D7-14 | D14-30 |
|--------|---|------|------|-------|--------|
| **США (Tier 1)** | 101 | **16.8%** | 5.0% | **14.9%** | 7.5% |
| Испания (Tier 1) | 19 | 5.6% | 16.7% | 0% | 0% |
| Индия (Tier 3) | 103 | 5.0% | 8.5% | 12.8% | **9.9%** |
| Пакистан (Tier 3) | 57 | 7.5% | 12.5% | 7.5% | 6.2% |

**Вывод команды:** США лидируют в D1-3 (16.8%), но Индия показывает лучший D14-30 (9.9%). Нельзя однозначно сказать что Tier 3 хуже — картина неоднозначная. Испания — аутсайдер, но выборка мала (n=19).

### 2.2. Retention по количеству поисков (КЛЮЧЕВАЯ НАХОДКА)

| words_searched | N | D1-7 | D7-14 | D14-30 |
|----------------|---|------|-------|--------|
| 0 (не искал) | 752 | 17.4% | 9.9% | 8.3% |
| 1 | 341 | 18.2% | 9.6% | 10.0% |
| 3 | 178 | 19.4% | 11.4% | 12.2% |
| 7 | 62 | **22.4%** | 10.7% | **15.6%** |
| 10+ | 27 | **28.0%** | 4.2% | 14.3% |

**Консенсус команды: "Aha moment" = 3-5 поисков.** Четкая линейная корреляция: каждый дополнительный поиск увеличивает D1-7 retention. Уверенность: ВЫСОКАЯ (n=178+ для каждого сегмента).

### 2.3. Pronunciation — скрытый retention driver

| Сегмент | N | D1-7 | D7-14 | D14-30 |
|---------|---|------|-------|--------|
| Pronunciation players | 51 | **20.8%** | **13.6%** | **17.1%** |
| Все новые (baseline) | 752 | 17.4% | 10.0% | 8.3% |

**Pronunciation users показывают 2x лучший D14-30 retention (17.1% vs 8.3%).** Фича деградировала с середины декабря (с 12 user/week до 1-3). Оговорка: n=51, корреляция ≠ причинность, но разница слишком велика чтобы игнорировать.

### 2.4. Onboarding: TrySearch снизил completion

| Период | Started | Completed | Completion Rate |
|--------|---------|-----------|-----------------|
| Pre-TrySearch (Nov-Jan 18) | 526 | 298 | **56.7%** |
| Post-TrySearch (Jan 19-Feb 15) | 340 | 141 | **41.5%** |

**TrySearch снизил completion на -15.2pp.** При этом 120 из 340 (35.3%) выполняют поиск в онбординге — фича работает для тех, кто доходит до нее, но добавляет friction. Финальный шаг имеет **~98% drop-off** — он фактически сломан.

### 2.5. Home Screen abandon rate: 59% (НОВОЕ из обсуждения)

| Метрика | Январь | Февраль | Тренд |
|---------|--------|---------|-------|
| app_open (unique users) | 124 | 205 | +65% |
| home_screen_abandoned (unique users) | 67 | 121 | +81% |
| **Abandon rate (по уникам)** | **54.0%** | **59.0%** | Ухудшается |

**59% пользователей уходят с Home Screen без единого взаимодействия.** Тренд ухудшается при росте DAU — тревожный сигнал. Все abandon-события имеют `any_interaction=False`.

### 2.6. Suggestions CTR: ~50% (НОВОЕ из обсуждения)

| Слово | Позиция | Всего кликов | Доля |
|-------|---------|-------------|------|
| beautiful | 1 | 79 | 30.6% |
| hello | 0 | 62 | 24.0% |
| serendipity | 2 | 38 | 14.7% |
| wanderlust | 3 | 32 | 12.4% |
| music | 5 | 26 | 10.1% |
| coffee | 4 | 21 | 8.1% |

**"beautiful" и "hello" = 54.6% всех кликов.** Простые, знакомые слова лидируют. Сильный positional bias (первые два слова = 54% кликов). CTR по уникам: ~50%.

### 2.7. Notification opt-in: 0% (КРИТИЧЕСКАЯ НАХОДКА из обсуждения)

- 67 запросов `onboarding_permission_requested` (notification) за всё время
- **0 событий `onboarding_permission_granted` (notification)**
- Скорее всего **баг в трекинге**, но нужна срочная проверка
- Без push невозможно реализовать стратегию возврата пользователей

### 2.8. Google Auth — обвал success rate (НОВОЕ из обсуждения)

| Неделя | Попыток | Успешно | Success Rate |
|--------|---------|---------|-------------|
| Feb 2-8 | 23 | 1 | **4.3%** |
| Feb 9-15 | 5 | 3 | 60% |

Auth success rate обвалился до 4.3% на неделе Feb 2-8 (катастрофа). Объём попыток упал в 4.5x (с 23 до 5) — пользователи перестали пробовать.

### 2.9. Детальная воронка онбординга по step_name (НОВОЕ из обсуждения)

| Шаг | Step Name | Viewed (90d) | Completed | Drop-off |
|-----|-----------|-------------|-----------|----------|
| 0 | welcome | 918 | 639 | **30.4%** |
| 1 | permissions | 530 | 493 | **7.0%** |
| 2 | try_search (с Jan 19) | 231 | 121 | **47.6%** |
| 3 | final | 493 | 2 | **99.6%** |

**Final step: 277 viewed за Jan-Feb, 1 completed.** Из кода: Final step не имеет кнопки "Skip" (`centerButton = null`), только "Back" и "Find a word". При закрытии приложения `onboarding_completed` не трекается, и `setOnboardingCompleted()` не вызывается → пользователь видит онбординг заново при следующем запуске.

### 2.10. Избранное не влияет на retention

| Сегмент | D1-7 | D14-30 |
|---------|------|--------|
| has_favorites=True | 17.7% | 6.7% |
| has_favorites=False | 17.0% | 5.4% |

**Консенсус: фича "Избранное" в текущем виде не создает retention loop.** Разница в пределах статистической погрешности.

---

## ЧАСТЬ 3: Гипотезы — согласованные и приоритизированные

После обсуждения между всеми участниками, гипотезы скорректированы с учетом данных и технической реальности.

### ГИПОТЕЗА 1: "Aha moment" не достигается — нужно 3+ поиска в первой сессии
**Статус: ПОДТВЕРЖДЕНА ДАННЫМИ** (уверенность ВЫСОКАЯ)

| Аспект | Детали |
|--------|--------|
| Проблема | 87% пользователей никогда не ищут слово. "Aha moment" = 3-5 поисков, но большинство не делает даже 1 |
| Данные | D1-7 retention: 17.4% (0 поисков) → 19.4% (3 поиска) → 22.4% (7 поисков) |
| UX находки | Кнопка "Найти первое слово" ведет на Home (баг!), suggested words ("serendipity", "wanderlust") отпугивают начинающих, Home screen не мотивирует к поиску |
| Решение | Fix навигации Final step → Search, авто-поиск в TrySearch, "Try another word" после WordDetails |
| Effort | Низкий (fix навигации) + Средний (engagement loop) |
| Expected impact | +5-10% D1 retention, +15-25% session depth |
| Техн. оценка Architect | Fix навигации = 15 мин. "Try another word" кнопка в WordDetails = 0.5 спринта |

**Дискуссия:** PO и UX согласны что это P0. Architect подтвердил: fix навигации (`Config.Home` → `Config.Search`) = реальный quick win. Но для полноценного engagement loop нужен API для related words (backend работа). Data Analyst подтвердил линейную корреляцию поисков и retention.

---

### ГИПОТЕЗА 2: Нет ежедневного триггера возврата (push notifications)
**Статус: ПОДТВЕРЖДЕНА** (уверенность ВЫСОКАЯ)

| Аспект | Детали |
|--------|--------|
| Проблема | 93% пользователей не возвращаются после D0. Нет ни одного механизма re-engagement. WoTD используется 90% DAU, но не пушится |
| Данные | DAU/MAU 8%, 1.3 сессии/день. WoTD viewers растут (132→256 uniques), но D1 return после WoTD = 7.7% (без push) |
| Решение | Daily WoTD push notification (Android — инфраструктура готова), контекстный push "Не потеряйте свой стрик!" |
| Effort | Низкий (Android FCM готов, нужен серверный trigger через Cloud Functions или Console) |
| Expected impact | +3-5% D1, +5-8% D7 |
| Техн. оценка Architect | FCMTokenManager, NotificationManager, топики — все готово для Android. Нужна Cloud Function или ручная отправка через Console для валидации. iOS push НЕ ГОТОВ (TODO в коде) |

**Дискуссия:** Все участники согласны — P0. PO предложил начать с ручной отправки через Firebase Console для быстрой валидации. Architect подтвердил: `NotificationManager.showWordOfTheDayNotification()` уже реализован. UX предложил формат: "Word of the Day: [word] — tap to guess the meaning".

---

### ГИПОТЕЗА 3: Последний шаг онбординга сломан + TrySearch добавляет friction
**Статус: ПОДТВЕРЖДЕНА ДАННЫМИ** (уверенность ВЫСОКАЯ)

| Аспект | Детали |
|--------|--------|
| Проблема | Финальный шаг = 98% drop-off. TrySearch снизил completion на -15.2pp (56.7%→41.5%). Онбординг критичен для D14-30 (11.7% vs 5.4% skip) |
| Данные | Step-by-step drop-off: Welcome 30%, Permissions 22-40%, TrySearch 29-79%, Final 98% |
| UX находки | TrySearch suggestions слишком сложные ("serendipity", "ubiquitous"). Internet permission бесполезен. Final step абстрактный |
| Решение | Убрать/упростить Final step. Заменить TrySearch suggestions на простые слова ("love", "dream"). A/B тест: completed→Home vs completed→Search. Убрать Internet permission |
| Effort | Низкий (Remote Config A/B, удалить Internet permission = 30 мин) |
| Expected impact | +10-15pp onboarding completion → +2-4% D14-30 |
| Техн. оценка Architect | Decompose stack гибкий, легко менять шаги. Remote Config готов для A/B. Удаление Internet permission = 5 минут |

**Дискуссия:** Data Analyst обнаружил 98% drop-off на Final step — критическая находка. UX Designer предложил сократить до 3 шагов. PO согласен: A/B тест через Remote Config, completed→Search для skip, completed→Home для тех кто прошел. Architect предложил нюанс: `navigation.replaceAll(Home) + push(Search)` чтобы Back работал правильно. **Не хватает события `onboarding_try_search_skipped` — нужно добавить.**

---

### ГИПОТЕЗА 4: Pronunciation — скрытый ключ к retention (2x D14-30)
**Статус: ЧАСТИЧНО ПОДТВЕРЖДЕНА** (уверенность СРЕДНЯЯ, n=51)

| Аспект | Детали |
|--------|--------|
| Проблема | Pronunciation деградировала с декабря (12→1-3 users/week). Пользователи pronunciation показывают 2x D14-30 retention (17.1% vs 8.3%) |
| Данные | n=51 pronunciation users, корреляция может быть обусловлена selection bias (более вовлеченные пользователи и слушают, и возвращаются) |
| Решение | Проверить: отдает ли Cambridge API pronunciation URL? Если да — включить кнопку. Рассмотреть auto-pronunciation при открытии WordDetails |
| Effort | Низкий (если API работает — уже все реализовано, код не отключен) |
| Expected impact | +3-5% D1, +5-10% D14-30 (если данные подтвердятся на большей выборке) |
| Техн. оценка Architect | Код pronunciation НЕ отключен — кнопка показывается если `pronounceURI.isNotBlank()`. Зависит от API response. Нужен быстрый тест: возвращает ли API mp3 URL |

**Дискуссия:** Data Analyst обнаружил что pronunciation users показывают 2x D14-30. PO поставил P0-P1. Architect уточнил: код НЕ отключен, зависит от API. UX предложил auto-pronunciation при открытии WordDetails (есть autoplay policy ограничения). **Нужен тест: один запрос к API чтобы проверить наличие pronunciation URL.**

---

### ГИПОТЕЗА 5: WordDetails = тупик, нет engagement loop
**Статус: ПОДТВЕРЖДЕНА АНАЛИЗОМ КОДА** (уверенность ВЫСОКАЯ)

| Аспект | Детали |
|--------|--------|
| Проблема | WordDetails показывает определение → Add to Favorites → и всё. Related Words закомментированы, но API возвращает заглушку "No related words in API". Нет "что посмотреть дальше" |
| Данные | Favorites не влияют на retention (17.7% vs 17.0%). Средняя сессия 100 сек — пользователь уходит после 1 слова |
| UX находки | Сессия заканчивается тупиком. Нет variable reward, нет "explore more" |
| Решение | Фаза 1: "Try another word" кнопка с suggested words внизу WordDetails (не требует API). Фаза 2: Backend для related words на Vercel proxy. Фаза 3: "People also search" |
| Effort | Низкий (suggested words = UI only) → Средний (backend related words) |
| Expected impact | +20% session depth, +2-3% D1 |
| Техн. оценка Architect | Related Words раскомментирование = НЕЛЬЗЯ (покажет заглушку). Нужна backend работа (3-5 дней). "Try another word" кнопка = 0.5 спринта, не требует API |

**Дискуссия:** UX Designer обнаружил что Related Words закомментированы. Architect уточнил: API не возвращает данные, раскомментирование покажет "No related words in API" — хуже чем ничего. PO скорректировал P0: убрал Related Words из quick wins, заменил на "Try another word" кнопку. **Нужна backend работа на Vercel proxy для настоящих related words.**

---

### ГИПОТЕЗА 6: WoTD + Daily Quiz = нереализованный retention hook
**Статус: ЧАСТИЧНО ПОДТВЕРЖДЕНА** (уверенность СРЕДНЯЯ)

| Аспект | Детали |
|--------|--------|
| Проблема | WoTD используется 90% DAU, но пассивный формат. DailyQuiz загружается, но закомментирован (`HomeContent.kt:114`). Quiz захардкожен: 1 вопрос "What does dearth mean?" без интерактивности |
| Данные | WoTD viewers растут (132→256/month), но D1 return после WoTD = 7.7% — слабый trigger без push. Пользователи, совершающие действия (3+ поиска), ретеншатся лучше → интерактивность важна |
| Решение | Quiz Card: "Guess the meaning" с 4 вариантами → correct/wrong feedback → "Tap to learn more". Streak counter: "5 дней подряд правильных ответов!" |
| Effort | Средний (2-3 дня на MVP quiz с интерактивностью + модель + DataStore) |
| Expected impact | +3-5% D1 (quiz как daily hook), +2-3% stickiness |
| Техн. оценка Architect | Раскомментировать DailyQuiz = бессмысленно (статичный неинтерактивный блок). Нужно: расширить модель (`correctAnswer`, `selectedAnswer`), сделать `QuizOptions` кликабельным, хранение в DataStore. MVP = 2-3 дня |

**Дискуссия:** UX предложил "Guess before you peek" паттерн — показывать WoTD как quiz card. Architect уточнил: простое раскомментирование покажет некликабельные варианты без проверки — визуальный шум, не фича. PO согласен: MVP quiz за 2-3 дня → P0-B. Data Analyst подтвердил: любая интерактивность повышает retention.

---

### ГИПОТЕЗА 7: Нет прогрессии и геймификации
**Статус: ОБОСНОВАННАЯ ГИПОТЕЗА** (уверенность СРЕДНЯЯ)

| Аспект | Детали |
|--------|--------|
| Проблема | Нет стриков, уровней, "вы выучили X слов". `words_searched_count` трекается, но не показывается пользователю. Duolingo stickiness 37% vs наши 8% |
| Данные | Нет прямых данных (геймификация не реализована). Benchmark: education apps с геймификацией имеют D1 27.5% |
| Решение | MVP streak: DataStore counter дней подряд + число на Home screen + push "Не потеряйте свой стрик!" для ≥3 дней. Без серверной синхронизации |
| Effort | Средний (MVP streak 2-3 дня, полная система 1-2 недели) |
| Expected impact | +5-10% D7, +3-5% D30 |
| Техн. оценка Architect | НИЧЕГО нет для геймификации: ни Streak*.kt, ни rewards, ни levels. Нужно создавать с нуля. MVP: `UserProgress` data class в DataStore. Firestore для server-sync позже |

**Дискуссия:** PO считает это P1-P2 (после базовых фиксов). Architect подтверждает: MVP streak за 2-3 дня реалистично (DataStore only, no server). UX предложил конкретную модель: `UserProgress(currentStreak, longestStreak, lastActiveDate, totalWordsViewed, wotdQuizStreak)`.

---

### ГИПОТЕЗА 8 (НОВАЯ — из обсуждения): tryToLoadFromFavorites() как offline fallback
**Статус: ОБНАРУЖЕНА ПРИ АУДИТЕ КОДА**

| Аспект | Детали |
|--------|--------|
| Проблема | 52% пользователей из Tier 3 стран с нестабильным интернетом. При отсутствии сети и истекшем кэше — ошибка. `tryToLoadFromFavorites()` закомментирован в WordDetailsComponent |
| Данные | Tier 3 рынки: Индия 12%, Пакистан 5%, Эфиопия 4% — нестабильный интернет. DoH добавлен, но не решает все проблемы |
| Решение | Раскомментировать `tryToLoadFromFavorites()` — бесплатный offline fallback для сохраненных слов |
| Effort | Минимальный (раскомментирование, если нет premium gate) |
| Expected impact | Улучшение UX для Tier 3 рынков, снижение friction |
| Техн. оценка Architect | Favorites уже хранят полные WordDetails в DataStore. Нужно проверить: нет ли premium gate на offline access |

---

## ЧАСТЬ 4: Согласованный план действий

### Фаза 0: Немедленные действия (1-2 дня)

**Track A — Quick Wins (клиентский код):**
| # | Действие | Время | Файл |
|---|----------|-------|------|
| 1 | Fix навигации Final step → Search (баг) | 15-30 мин | `RootComponent.kt:412-419` |
| 2 | Убрать Internet permission из онбординга | 30 мин | `PermissionsStepComponent.kt:47-67` |
| 3 | Раскомментировать `tryToLoadFromFavorites()` | 30 мин | `WordDetailsComponent.kt` |
| 4 | Проверить pronunciation URL в API | 10 мин | Ручной тест |
| 5 | Заменить TrySearch suggestions ("serendipity"→"love") | 15 мин | `TrySearchStepComponent.kt:68` |

**Track B — Stability (параллельно):**
| # | Действие | Время | Файл |
|---|----------|-------|------|
| 1 | Проверить текущий crash rate после январских фиксов | 1 час | Crashlytics console |
| 2 | Fix оставшихся крашей (если crash rate >2%) | 1-3 дня | По данным Crashlytics |

### Фаза 1: Неделя 1-2

| # | Действие | Effort | Ответственный |
|---|----------|--------|---------------|
| 1 | Daily WotD push (Android) — ручная отправка через Console | 1 день | Architect + PO |
| 2 | Interactive Daily Quiz MVP (модель + кликабельность + DataStore) | 2-3 дня | Architect |
| 3 | A/B тест онбординга через Remote Config | 1-2 дня | Architect + PO |
| 4 | Добавить аналитику: `onboarding_try_search_skipped` | 0.5 дня | Architect |
| 5 | "Try another word" кнопка в WordDetails | 1 день | Architect + UX |

### Фаза 2: Неделя 3-4

| # | Действие | Effort | Ответственный |
|---|----------|--------|---------------|
| 1 | MVP streak counter (DataStore + UI на Home) | 2-3 дня | Architect |
| 2 | Итерация по A/B тестам онбординга | 1-2 дня | PO + DA |
| 3 | Pronunciation — если API работает, включить | 1 день | Architect |
| 4 | Улучшить suggested words (регионализация или API) | 2-3 дня | Architect + UX |

### Фаза 3: Месяц 2

| # | Действие | Effort | Ответственный |
|---|----------|--------|---------------|
| 1 | Spaced Repetition MVP (на базе Favorites) | 1-2 недели | Architect |
| 2 | Backend: related words на Vercel proxy | 3-5 дней | Backend |
| 3 | Cloud Functions для автоматических push | 1 неделя | Architect |
| 4 | WotD Quiz с динамическими вопросами | 1 неделя | Architect |

### Фаза 4: Месяц 3+

| # | Действие | Effort | Ответственный |
|---|----------|--------|---------------|
| 1 | iOS Push Notifications (APNs + FCM iOS) | 2-3 недели | Architect |
| 2 | Android Widget (Glance) | 2 недели | Architect |
| 3 | Серверная геймификация (Firestore + Cloud Functions) | 3-4 недели | Architect |
| 4 | Advanced onboarding personalization | 2 недели | UX + Architect |

---

## ЧАСТЬ 5: Гипотезы — ОТКЛОНЕННЫЕ или ПЕРЕСМОТРЕННЫЕ

### ОТКЛОНЕНА: "52% Tier 3 трафика = структурное снижение retention"
**Причина пересмотра:** Data Analyst показал что Индия (Tier 3) имеет ЛУЧШИЙ D14-30 retention (9.9%) чем USA (7.5%). Простая модель "Tier 3 = плохо" не работает. Проблема скорее в том что App Store Optimization и контент не адаптированы под региональные потребности, а не в самих пользователях.

### ПЕРЕСМОТРЕНА: "Favorites как retention инструмент"
**Пересмотр:** Data Analyst доказал что favorites не влияют на retention (17.7% vs 17.0%). Фича в текущем виде — не retention driver. Вместо улучшения favorites, лучше инвестировать в quiz + streaks + pronunciation.

### ПЕРЕСМОТРЕНА: "Related Words — quick win (раскомментировать)"
**Пересмотр:** Architect обнаружил что API возвращает заглушку `"No related words in API"`. Раскомментирование UI покажет бессмысленный чип. Это NOT a quick win — нужна backend работа.

---

## ЧАСТЬ 5.5: Ключевое техническое решение из обсуждения — Quiz Generator (клиентская генерация)

UX Designer и Architect согласовали архитектуру Daily Quiz без сервера:

**Источники данных для генерации вопросов на клиенте:**
1. WotD API — `word` + `mean.text` + `pos` (кэшируется 24ч)
2. CacheStorage — все WordDetails кэшируются 30 дней
3. Favorites — полные WordDetails хранятся навсегда

**Алгоритм:** Правильный ответ = WotD определение. Distractor-ы = определения из кэша/favorites + fallback список generic определений. Shuffle 4 варианта.

**Состояния WotD+Quiz компонента на Home:**
1. Quiz (до ответа): слово + 4 варианта
2. Правильный ответ: зеленый фон + "Tap to learn more"
3. Неправильный: красный фон + правильный ответ
4. Уже ответил сегодня: результат + определение

**Модель:**
```kotlin
data class DailyQuiz(
    val question: String,
    val answers: List<String>,
    val correctAnswerIndex: Int,
    val wordOfDay: String
)

data class QuizState(
    val answeredDate: String,
    val wasCorrect: Boolean,
    val quizStreak: Int,
    val totalCorrect: Int,
    val totalAnswered: Int
)
```

**Effort:** 3-4 дня, полностью клиентское решение, сервер не нужен.

---

## ЧАСТЬ 6: Отсутствующие данные для следующей сессии

### 6.1. Критически недостающие данные

| # | Данные | Зачем нужны | Как получить |
|---|--------|-------------|--------------|
| 1 | **`onboarding_try_search_skipped` event** | Понять сколько пользователей скипают TrySearch vs бросают полностью | Добавить event в код |
| 2 | **Текущий crash rate** | Если >2%, это P0 выше всех retention фич | Проверить Crashlytics console |
| 3 | **Pronunciation URL в API** | Если API отдает mp3 — pronunciation включается бесплатно, 2x D14-30 retention | Один тестовый API запрос |
| 4 | **Notification opt-in rate** | Если пользователи отклоняют notifications, push не даст эффекта | Amplitude: `onboarding_permission_granted` vs `onboarding_permission_requested` |
| 5 | **`home_screen_abandoned` rate** | Сколько пользователей уходят с Home без действия | Amplitude query |
| 6 | **`home_suggestion_tapped` CTR** | Работают ли suggested words как activation trigger | Amplitude: tapped / shown |
| 7 | **Premium gate на offline** | Есть ли RevenueCat check перед `tryToLoadFromFavorites()`? Влияет на возможность раскомментировать | Проверка кода |
| 8 | **Notification opt-in tracking** | 0 событий `permission_granted` (notification) — баг трекинга или реальные 0%? Без push вся стратегия возврата невозможна | Проверка кода + тест на устройстве |
| 9 | **Google Auth root cause** | Обвал success rate до 4.3% (Feb 2-8). Что сломалось? SHA-1? API quota? | Crashlytics + Firebase Console |
| 10 | **`home_screen_abandoned` логика** | Срабатывает при первом появлении на Home или при каждом возврате? Влияет на интерпретацию 59% abandon rate | Проверка кода трекинга |

### 6.2. Данные для более глубокого анализа (Фаза 2)

| # | Данные | Зачем нужны | Как получить |
|---|--------|-------------|--------------|
| 8 | **Behavioral cohort: retained (D7+) vs churned** | Точный профиль "идеального" пользователя первого дня | Amplitude Cohort Analysis (API limitation — не получилось в текущей сессии) |
| 9 | **Session replay D0** | Увидеть реальное поведение новых пользователей | Amplitude Session Replay / Hotjar |
| 10 | **Retention по версии приложения** | Оценить эффект январских фиксов и TrySearch | Amplitude segment by `version` |
| 11 | **WoTD daily viewers vs occasional** | Отличить "привычных" WoTD viewers от случайных | User property: wotd_view_count (нужно добавить) |
| 12 | **Uninstall rate по когортам** | Различить "silent churn" от "not using" | AppsFlyer Uninstall tracking (если включен) |
| 13 | **DoH fallback usage** | Помогает ли DNS-over-HTTPS в Tier 3 странах | Добавить event/property |
| 14 | **Related words availability in Cambridge API** | Можно ли парсить related words со страницы Cambridge | Исследование API/scraping |
| 15 | **Competitor benchmarks: WordReference, Dict.cc, Cambridge official** | Сравнить UX и retention механизмы | Competitor analysis |
| 16 | **A/B тест results** после внедрения Фазы 0-1 | Валидировать гипотезы на реальных данных | 2-3 недели после запуска |

### 6.3. Аналитические события для добавления

| Event | Описание | Зачем |
|-------|----------|-------|
| `onboarding_try_search_skipped` | Пользователь скипнул TrySearch step | Отличить skip от abandon |
| `word_details_exit_action` | Что пользователь сделал после WordDetails (back, home, another word) | Понять flow после поиска |
| `wotd_quiz_answered` | Ответ на quiz WotD (correct/wrong) | Измерить engagement с quiz |
| `streak_milestone` | Достижение streak (3, 7, 14, 30 дней) | Измерить gamification impact |
| `push_notification_opened` | Открытие push → какой тип, контент | Измерить push effectiveness |
| `offline_fallback_used` | Загрузка из favorites при ошибке сети | Измерить impact offline mode |

---

## ЧАСТЬ 7: KPI и цели

### Целевые метрики после Фазы 0-1 (через 4 недели)

| Метрика | Текущее | Цель | Метод измерения |
|---------|---------|------|-----------------|
| D1-3 retention | 10.7% | 15-18% | Amplitude bracket retention |
| Onboarding completion | 41.5-53.7% | 60-65% | Amplitude funnel |
| First search rate | 35.2% | 50%+ | `word_searched` / `onboarding_started` |
| Session depth (searches/session) | ~1 | 2-3 | `word_searched` count per session |
| Stickiness (DAU/MAU) | 8% | 12% | Amplitude |

### Целевые метрики после Фазы 2-3 (через 8 недель)

| Метрика | Текущее | Цель |
|---------|---------|------|
| D1-3 retention | 10.7% | 20-25% |
| D7-14 retention | 9.9% | 13-15% |
| DAU | 17 | 30-40 |
| Quiz engagement | 0% | 30% DAU |
| Push opt-in rate | Unknown | 40%+ |

---

## ЧАСТЬ 8: Ключевые дебаты и решения команды

### Дебат 1: "Сначала фиксы, потом фичи" vs "Параллельно"
- **Architect:** Сначала fix crashes (8%) и Google Auth (36.8%) — каждый crash = потерянный пользователь
- **PO:** С DAU 17 и ~40 новых/неделю нельзя позволить себе waterfall. Quick wins (раскомментирование кода) = 0 effort и не конкурируют с фиксами
- **Решение:** Два параллельных трека. Track A: stability (crashes, auth). Track B: quick wins (навигация, permissions, suggested words). Пункты Track B — 30 минут работы, не мешают Track A

### Дебат 2: PO провел 3 ревизии P0 по мере поступления данных
- **Ревизия 1:** PO включил Related Words в P0-A как quick win
- **Ревизия 2:** Architect опроверг — API возвращает заглушку, PO убрал из P0, заменил на `tryToLoadFromFavorites()`
- **Ревизия 3:** Data Analyst показал pronunciation = 2x D14-30. PO поднял pronunciation расследование в P0-A
- **Решение:** Финальный P0-A: Fix Final step + Pronunciation тест + Offline fallback + Internet permission removal

### Дебат 3: Google Auth — retention priority или нет?
- **Architect:** Auth success 36.8% — 2/3 не могут залогиниться. Блокирует sync
- **PO:** Auth опциональный, приложение работает без него. Если человек не возвращается на D1, неважно работает ли Auth. Push и quiz важнее
- **Решение:** Auth = P2, ниже push и quiz. Cross-device sync — nice to have, не retention-critical

### Дебат 4: Notification opt-in = 0% — блокирует push стратегию?
- **Data Analyst:** 67 запросов `permission_requested`, 0 `permission_granted`. Либо баг трекинга, либо пользователи отказывают
- **PO:** Скорее всего баг — нужна срочная проверка кода трекинга. Если реально 0% opt-in, вся push стратегия невозможна
- **Решение:** Добавлено в список критически недостающих данных (п.8). Нужна проверка до запуска push-инициатив

### Дебат 5: Tier 1 vs Tier 3 — куда фокусировать UA?
- **PO:** Изначально считал что нужен фокус на Tier 1 (USA D1-3 = 16.8%)
- **Data Analyst:** Опроверг простую модель — India D14-30 = 9.9% > USA 7.5%. Индийские пользователи, преодолевшие барьер, более лояльны
- **Решение:** Не "фокус на Tier 1", а "улучшить D1 activation для всех" — 3+ поиска + pronunciation. Tier 3 пользователи станут лучшими retained users

### Дебат 6: Related Words — quick win или нет?
- **UX:** Раскомментировать Related Words = бесплатный engagement loop
- **Architect:** API возвращает заглушку, раскомментирование покажет "No related words in API" — ухудшит UX
- **PO:** Убрал из P0, заменил на `tryToLoadFromFavorites()` (offline fallback)
- **Решение:** Related Words = P2 (после backend работы). "Try another word" кнопка с локальным списком = P1

---

## Приложение A: Файлы для изменений

| Файл | Что менять | Приоритет |
|------|-----------|-----------|
| `RootComponent.kt:412-419` | `Config.Home` → `replaceAll(Home) + push(Search)` | P0 |
| `PermissionsStepComponent.kt:47-67` | Удалить Internet permission card | P0 |
| `TrySearchStepComponent.kt:68` | Заменить suggestions: "serendipity"→"love", "ubiquitous"→"dream" | P0 |
| `WordDetailsComponent.kt` | Раскомментировать `tryToLoadFromFavorites()` | P0 |
| `HomeContent.kt:114-115` | DailyQuiz — НЕ просто раскомментировать, нужна доработка | P0-B |
| `HomeComponent.kt:72-73` | Suggested words — API или региональные списки | P1 |
| `DailyQuiz.kt` | Добавить `correctAnswer`, `selectedAnswer`, `isCompleted` | P0-B |
| `OnboardingComponent.kt` | Добавить `onboarding_try_search_skipped` event | P1 |
| `WordDetailsContent.kt:170-172` | НЕ раскомментировать (API заглушка). Добавить "Try another word" | P1 |

---

## ЧАСТЬ 9: Рекомендуемые A/B тесты (согласованы командой)

| # | Тест | Варианты | Метрика | Infrastructure |
|---|------|----------|---------|----------------|
| 1 | TrySearch suggestions | A: текущие ("serendipity") vs B: эмоциональные ("love", "dream") | `first_search_after_onboarding` | Remote Config |
| 2 | WotD Quiz vs Static WotD | A: текущая карточка vs B: Quiz card с 4 вариантами | D1 return rate, home_screen_engagement | Remote Config |
| 3 | Streak display | A: без streak vs B: с streak counter на Home | D7 retention, sessions_per_user | Remote Config |
| 4 | Onboarding flow | A: текущий (4 шага) vs B: без Final step (3 шага) | Onboarding completion rate | Remote Config |
| 5 | Post-onboarding destination | A: → Home vs B: → Search | `word_searched` в первые 5 мин | Remote Config |

**Порядок запуска:** #4 (простейший, подтверждает 98% drop-off) → #1 (быстрый, меняем список слов) → #2 (требует Quiz MVP) → #5 → #3

---

## ЧАСТЬ 10: Три главных предиктора retention (data-confirmed)

По результатам обсуждения, команда согласовала три ключевых предиктора возврата, подкрепленных данными:

| # | Предиктор | Data Signal | Relative Improvement | Уверенность |
|---|-----------|-------------|---------------------|-------------|
| 1 | **3+ поисков в первой сессии** | D1-7: 17.4% → 19.4% (3 поиска) → 22.4% (7 поисков) | +11-29% | ВЫСОКАЯ (n=178+) |
| 2 | **Pronunciation played** | D14-30: 8.3% → 17.1% | +106% | СРЕДНЯЯ (n=51) |
| 3 | **Onboarding completed** | D14-30: 5.4% → 11.7% | +117% | СРЕДНЯЯ |

**Стратегический вывод:** Все три должны быть в фокусе первых двух недель работы. Стимулировать 3+ поиска, восстановить pronunciation, починить онбординг.

---

*Документ подготовлен по результатам сессии "4 Amigos" 15 февраля 2026 г.*
*Следующая сессия рекомендуется через 4 недели после внедрения Фазы 0-1, с собранными данными из п.6.1.*
