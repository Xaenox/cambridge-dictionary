# Analytics Specification for Cambridge Dictionary Mobile App

## Purpose

Implement basic product analytics in the Cambridge Dictionary mobile application (Android) using **AnalyticsFacade**. The goal is to collect data that will help understand user behavior and prioritize further product development.

## Requirements

### 1. Events to Track

| Event Name              | Parameters                                      | When to Trigger                                                 |
|-------------------------|--------------------------------------------------|------------------------------------------------------------------|
| `word_searched`         | `word: String`, `result_found: Boolean`          | When a user performs a word search                              |
| `word_opened_from_list` | `word: String`, `source: String` (`favorites` or `history`) | When a user opens a word from a saved list                      |
| `favorite_added`        | `word: String`                                   | When a user adds a word to favorites                            |
| `favorite_removed`      | `word: String`                                   | When a user removes a word from favorites                       |
| `pronunciation_played`  | `word: String`                                   | When a user taps the pronunciation button                       |
| `random_word_viewed`    | `word: String`                                   | When the "word of the day" is viewed                            |
| `app_open`              | —                                                | Automatically tracked when the app launches                     |
| `screen_view`           | `screen_name: String`                            | When a user opens any major screen                              |

---

### 2. User Properties

| Property Name           | Type     | Description                                      |
|-------------------------|----------|--------------------------------------------------|
| `has_favorites`         | Boolean  | Whether the user has any words in favorites      |
| `words_searched_count`  | Integer  | Total number of words searched by the user       |
| `app_version`           | String   | Set automatically by Firebase                    |

---

### 3. Implementation Guidelines

- Follow `snake_case` naming conventions for all event names and parameters.
- Avoid duplicating analytics logic across the codebase.
---

### 4. Deliverables

- Provide a short README or doc file explaining:
    - Where each event is triggered in the app
    - Any assumptions or edge cases handled

---

### Optional

- If time permits, track session duration or implement retention tracking via cohort analysis.