# AGENTS.md

Kotlin Multiplatform dictionary app over the Cambridge Dictionary API, shipping on Android and iOS. Three modules: `composeApp` (the app), `uiLib` (Quire design system), `feedback` (in-app feedback). Shared code in `commonMain`, platform code in `androidMain` / `iosMain`.

## Rules

**UI comes from Quire.** Build screens from the `Q*` components and tokens in `uiLib`. A raw Material 3 component, a hardcoded colour, dp or duration is out of the system. → the `rules-quire-ui` skill

**Every `catch` acts on what it caught** — report it, map it to a UI state, retry — reaching for `ErrorHandler` to do so.

**Analytics changes travel with their spec.** Adding or changing an event or property also updates `composeApp/src/commonMain/kotlin/analytics/README.md` and `SPECS.md`.

**Screens are a pair**: `*Component.kt` holds state and logic, `*Content.kt` renders it. Logic that lands in `*Content.kt` belongs in the component.

**Sync after touching dependencies.** Edit `gradle/libs.versions.toml` or a `build.gradle.kts`, then sync Gradle before writing code against the new dependency.

## Where to look

- **Building or verifying a change** — the fast check scripts, the pre-commit hook, Gradle and iOS builds: `docs/agents/checks.md`
- **Touching navigation, DI, analytics, networking or auth** — module layout, Decompose pairs, Koin wiring, the analytics facade, `expect`/`actual`: `docs/agents/architecture.md`
- **Filing or reading issues** — GitHub Issues on `Xaenox/cambridge-dictionary` via the `gh` CLI; external PRs are not a request surface: `docs/agents/issue-tracker.md`
- **Triaging** — the five canonical labels, used verbatim: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`: `docs/agents/triage-labels.md`
- **Naming a domain concept, or recording a decision** — single-context: `CONTEXT.md` at the root, ADRs in `docs/adr/`, both created lazily: `docs/agents/domain.md`

Secrets live in `local.properties` (start from `local.properties.template`) and `google-services.json`; neither is in git.

## Stack rules

Baseline conventions live in `.claude/skills/`, invoked at implementation start: `writing-code` on every change, `rules-android-kotlin` and `rules-kmp-compose` for this stack, `rules-quire-ui` for the design system.

They came from the `skills-library` registry and were then adjusted where they described a different repo: module layout, DataStore instead of SQLDelight, ADR numbering, merge strategy. Two things are deliberately left at the registry's reference — the test stack (JUnit5, MockK, Turbine, 80% coverage) and the linters (detekt + ktlint). Neither is wired up yet; both are the bar to grow into, not a description of today.

When a convention changes, edit the skill rather than this file. `install.sh --force` would overwrite those edits.

## Subagents

`mobile-analytics`, `mobile-product-manager` and `ux-researcher` are defined in `.claude/agents/` and picked up automatically. Each loads `project-context.yaml` plus its own protocol under `docs/agents/`.
