---
name: writing-code
description: Baseline engineering rules every code change must follow — architecture (module boundaries, layering, dependency inversion, files under 300 lines), code quality (naming, no magic numbers, ~20-line functions, no dead code), testing (TDD, test pyramid, 80% coverage floor, should-X-when-Y naming, manual verification), git (conventional commits, branches, PRs, hooks, tags/releases), documentation (public-API docs, ADRs, README), changelog (Keep a Changelog, [Unreleased]), structured logging and observability (levels, boundaries, correlation_id, no PII in logs, crash reporting), and non-UI performance (no N+1, indexes, no SELECT *, caching TTLs, resource cleanup). Invoke ALWAYS at the start of any implementation, before writing code. Triggers whenever you are about to write, edit, or refactor production or test code. Does NOT trigger for pure discussion, planning-only, or read-only tasks.
metadata:
  origin: Xaenox/Agent-template
  upstream: https://github.com/Xaenox/Agent-template/tree/main/skills/writing-code
  local_changes: adjusted for cambridge-dictionary — `install.sh --force` would overwrite these edits
---

# Writing Code

Baseline rules for every code change. Invoke this at the start of any implementation, before the first line of code. The sections below are the project's mandatory engineering rules.

# Architecture Rules

## Module Boundaries

Each module has one clear responsibility. If you can't describe what a module
does in one sentence without using "and", it needs to be split.

## Layering

Organise code in layers with strict dependency direction:

```
transport / controllers  →  service / use-cases  →  repository / adapters
```

- Upper layers depend on lower layers, never the reverse
- Business logic (service layer) must not import framework-specific code
- Repository interfaces are defined in the service layer; implementations live in adapters

## Dependencies

- Dependencies point inward: core business logic has zero external dependencies
- Use dependency injection — never instantiate dependencies inside a class or function
- No circular dependencies between modules

## Error Handling

- Service layer functions return `Result<T, E>` — never throw for expected domain failures
- Only programming errors (invariant violations, infrastructure failures) propagate as exceptions
- Infrastructure layer catches external errors (DB, HTTP) and converts them to typed domain errors before reaching the service layer
- Transport layer (controller/handler) maps `Result` errors to HTTP status codes or UI states — never exposes raw exceptions to callers

Stack-specific implementations:
- Kotlin: sealed class `Success`/`Failure` or `kotlin.Result<T>`
- TypeScript: `neverthrow` — `Result<T, E>` and `ResultAsync<T, E>`
- Python: typed exception hierarchy defined in the `domain` layer; service layer wraps infrastructure exceptions

## File Size

- A file longer than 300 lines is a signal that it is doing too much
- Split by responsibility, not by technical layer
- Files that change together should live together


# Code Quality Rules

## Naming

- Names describe what, not how: `getUserById` not `queryDbForUser`
- Boolean names start with `is`, `has`, `can`, `should`
- Functions are verbs; classes and types are nouns
- No abbreviations unless universally known (`id`, `url`, `db`)

## Constants

No magic numbers or strings in code:

```
// Bad
if status == 3:
    ...

// Good
STATUS_ACTIVE = 3
if status == STATUS_ACTIVE:
    ...
```

## Functions

- A function does one thing
- If you need an inline comment to explain what a block does — extract it into a named function
- Maximum ~20 lines; if longer, look for extraction opportunities
- No side effects in functions named as queries (`getX` must not modify state)

## Dead Code

- No commented-out code in the repository — use git history instead
- No unused variables, imports, or exports
- No TODO/FIXME left in code longer than one sprint — create a task in the tracker, or add to `docs/discovered-work.md` if no tracker is available

## Complexity

- If a function can't be understood in 30 seconds — simplify it
- Prefer early returns over deeply nested conditions
- Avoid boolean parameters that change function behaviour — use separate functions or an options object


# Testing Rules

## Approach

- TDD for business logic: write a failing test first, then implement
- For non-business code (UI, config, docs, build scripts): use appropriate verification — tests where practical, manual or tool-assisted verification otherwise
- Tests are first-class code — same quality standards as production code
- Tests document behaviour; reading them should explain what the system does
- Test file placement (colocated with source vs mirrored `tests/` directory) is stack-specific — see the relevant stack file; the choice must be consistent within a project

## Test Pyramid

```
        e2e (few)
      integration (some)
    unit (many)
```

- Unit tests: fast, isolated, cover all business logic branches
- Integration tests: cover the interaction between layers (e.g. service + real DB)
- E2E tests: cover critical user journeys only

## Coverage

- Minimum 80% line coverage for business logic (service layer)
- 100% coverage of edge cases that are explicitly handled (error paths, boundary values)
- Coverage is a floor, not a goal — 100% coverage with bad tests is worthless

## Test Naming

Pattern: `should <expected behaviour> when <condition>`

```
// Good
"should return null when user does not exist"
"should raise ValidationError when email is missing"

// Bad
"test user lookup"
"works"
```

## Manual Verification

Automated tests are not a substitute for running the code and checking that it actually works.

Before marking a task done or opening a PR:
- Run the application/feature and verify the happy path manually
- Verify the main error paths produce the expected user-facing result
- Check that nothing visually or functionally regressed in adjacent areas you touched

When to go beyond automated tests:
- UI changes — always check rendering in a real environment
- Integration with external services — verify the real call succeeds, not just the mock
- Data migrations — inspect actual data after migration, not just that the script ran

Manual verification steps must be included in the PR description under "How to verify" (see the Git rules below).

### How to perform manual verification

Use available tools in this order:

1. **MCP servers** — if an MCP server exists for the relevant system (browser, DB, API, mobile emulator), use it to verify directly
2. **Skills** — check available skills for testing or verification workflows that apply to the current stack
3. **Other tools** — CLI tools, test runners in integration mode, or any other tool accessible in the current session
4. **Computer Use** — if none of the above options apply, ask the user for permission to use computer use before proceeding
5. **Checklist handoff (last resort)** — if no automated or tool-assisted verification is possible, write a structured manual testing checklist and deliver it to the user with an explicit note:

> "Автоматическая проверка с помощью доступных инструментов невозможна. Пожалуйста, проверьте вручную по следующему списку:"
>
> - [ ] Step 1
> - [ ] Step 2
> - ...

Never skip manual verification silently — always either do it or hand it off explicitly.

## Test Design

- Test behaviour, not implementation: don't assert on private methods or internal state
- One logical assertion per test (multiple `expect` calls are fine if they describe one behaviour)
- Arrange–Act–Assert structure with a blank line between sections
- No logic in tests (no if/for): if you need branching, write two tests
- Tests must be deterministic: no random data, no dependency on time or order
- Use real objects over mocks wherever practical; mock only at system boundaries (external APIs, DB in unit tests)


# Git Rules

## Commits

Use Conventional Commits format:

```
<type>: <short description>

[optional body: what and why, not how]
```

Types: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`

Rules:
- One logical unit per commit — not "everything from today"
- Description in imperative mood: "add user login" not "added user login"
- No commits with `WIP`, `fix fix`, `temp`, or `asdf` in `main`
- Body explains *why*, not *what* (the diff shows what)

## Hooks

Pre-commit, pre-push, and other git hooks exist to catch bad commits before they land. Treat them as part of the commit contract, not an obstacle.

Rules:
- **Never use `--no-verify`** on `git commit` or `git push`. If a hook fails, fix the underlying issue — don't bypass it.
- **Never use `--no-gpg-sign` or `-c commit.gpgsign=false`** to skip signing requirements.
- A failing hook is a signal that something is wrong: a forbidden file is staged, a lint rule was missed, a test broke. Diagnose the failure, fix the root cause, then re-commit.
- Exception: only when the user explicitly asks for `--no-verify` (e.g. recovering from a broken hook script). Document the reason in the commit body.

## Branches

Naming:
- `feature/<task-id>-short-desc`
- `fix/<task-id>-short-desc`
- `refactor/<task-id>-short-desc`
- `chore/<task-id>-short-desc`

When no task ID exists (no tracker, tiny change), use description only: `fix/short-desc`, `refactor/short-desc`, `chore/short-desc`.

Rules:
- Branch lives no longer than the task — merge and delete
- No direct commits to `main`/`master`
- Rebase on `main` before opening a PR (keep history linear)

## Hotfix Workflow

Use when a critical bug must be fixed in production immediately.

```
1. Branch from the last release tag:
   git checkout -b hotfix/<id>-short-desc v1.2.3

2. Fix, commit, open PR → main

3. After merge, tag the new patch release from main:
   git tag v1.2.4

4. Cherry-pick the fix into any active long-running branches if needed
```

Rules:
- Hotfix branch naming: `hotfix/<id>-short-desc`
- Must have a linked issue or task
- CI must be green before merge — no exceptions even in emergencies
- At least one code review approval required
- Delete the hotfix branch after merge

If the repository ships more than one independently versioned product, give each
product its own tag prefix (`<product>-v<semver>`) and branch prefix
(`<product>-hotfix/...`). A defect spanning several products lands as a single
PR, tagged in every affected family from the merge commit and recorded in each
product's CHANGELOG.

## Pull Requests

A PR must include:
- **What changed** — summary of changes
- **Why** — motivation, link to task/issue
- **How to verify** — steps to test the change manually

Rules:
- PR is atomic: one task — one PR
- Before merge: all CI checks green, at least one approval
- Merge with a merge commit — `main` keeps the branch commits plus a `Merge pull request` marker
- Delete the branch after merge

## Code Review

Reviewer responsibilities:
- Check logic correctness
- Check readability and naming
- Verify tests cover the change
- Verify the project's rule-skills are followed

Comment etiquette:
- Be specific: point to the line, explain why it's a problem, suggest a fix
- Prefix nitpicks with `nit:` — they are suggestions, not blockers
- Blocking comments must be resolved before merge; nits may be left for follow-up

## Tags and Releases

Rules:
- Tags follow SemVer and are created only from `main` after all checks pass
- Patch: bug fix with no API change
- Minor: new feature, backwards-compatible
- Major: breaking change

**Example — cutting a release:**

```
# from main, after all checks pass
git tag v1.2.0
git push origin v1.2.0
```

**Repositories shipping several products.** When one repository releases more
than one artifact on independent cadences, each gets its own tag prefix
(`<product>-v<major>.<minor>.<patch>`) and its own CHANGELOG. Tag families are
bumped independently — a bump in one never implies a bump in another. Never
create bare `v0.1.0` tags in such a repository: they are ambiguous between
products.


# Documentation Rules

## What to Document

Document:
- Public API surface: every exported function, class, and type
- Non-obvious decisions: why a particular approach was chosen
- Architecture Decision Records (ADRs) for significant choices
- README: what the project does, how to run it, how to test it

Do NOT document:
- Obvious code: `// increment counter` above `count++`
- Private implementation details that are likely to change
- How the code works when the code itself is clear enough

## Comment Quality

Comments must explain **why**, not **how**. The code shows how — the comment explains intent, constraints, and reasoning.

Remove:
- Comments on obvious code (`// increment counter` above `count++`)
- Comments that repeat the function name (`// get user` above `getUser()`)
- Comments explaining mechanics when the code is self-evident

Rewrite "how" to "why":
- Before: `// loop through items and check each one`
- After: `// process in insertion order to preserve event sequence`

## README (required in every project)

Minimum sections:
1. **What it is** — one paragraph
2. **Prerequisites** — what needs to be installed
3. **Getting started** — exact commands to run the project
4. **Running tests** — exact commands
5. **Environment variables** — list of required vars with descriptions

## Architecture Decision Records (ADR)

Create an ADR only when all three are true:
- **Hard to reverse** — changing your mind later costs something
- **Surprising without context** — a future reader will wonder "why on earth did they do it this way?"
- **The result of a real trade-off** — there were genuine alternatives and one was picked for specific reasons

If any of the three is missing, skip it.

Save ADRs to `docs/adr/NNNN-<slug>.md` with sequential numbering: scan the directory for the highest number and increment. Create `docs/adr/` lazily, on the first ADR.

Minimal ADR structure:
```markdown
# <Short title of the decision>

<1-3 sentences: what the context was, what was decided, and why.>
```

An ADR can be a single paragraph — the value is recording *that* a decision was made and *why*. Add `Status` frontmatter, `Considered Options` or `Consequences` only when they earn their place.

## Keeping Docs Current

- Documentation is updated in the same PR as the code it describes
- If code changes and the docs are not updated, the PR is not mergeable
- Outdated docs are bugs — treat them as such

## Documentation Maintenance

Run `/update-docs` after completing any feature or fix. This launches a sub-agent that:
- Updates README if commands, env vars, or prerequisites changed
- Adds CHANGELOG entries for user-facing changes
- Creates ADRs for significant decisions or new dependencies
- Updates docstrings for modified public API
- Normalizes comments left during implementation to match project conventions


# Changelog Rules

## Format

Follow [Keep a Changelog](https://keepachangelog.com/) format. Sections in order:

- `Added` — new features
- `Changed` — changes to existing functionality
- `Deprecated` — features that will be removed in a future release
- `Removed` — features removed in this release
- `Fixed` — bug fixes
- `Security` — security fixes

## Process

A user-facing change updates the `[Unreleased]` section of `CHANGELOG.md` in the
same PR.

Rules:
- `[Unreleased]` section at the top of the changelog — updated in every PR that contains a user-facing change
- Every user-facing change gets a changelog entry; internal refactors and test changes do not
- Entries written from the user's perspective, not the developer's — describe what changed, not how

On release:

1. Rename `[Unreleased]` → `[vX.Y.Z] - YYYY-MM-DD`
2. Add a new empty `[Unreleased]` section above it
3. Tag the release in git

**Repositories shipping several products.** Each product owns its own changelog
and tag family (see "Tags and Releases" above). A change updates the changelog of
the product it belongs to; a change spanning products gets entries in every
affected changelog, cross-referencing each other, and the release procedure is
repeated per product.

## What to Include

Include: new features, behaviour changes, bug fixes, security patches, breaking changes, deprecations

Do NOT include: refactors with no user-visible effect, test additions, documentation updates, dependency bumps (unless they change behaviour)


# Observability Rules

## Structured Logging

- Log format: structured JSON in production, human-readable in development
- Log levels:
  - `ERROR` — requires immediate action; something is broken
  - `WARN` — unexpected but handled; worth investigating
  - `INFO` — normal boundary events (request in, response out)
  - `DEBUG` — development only; must not appear in production
- Log at system boundaries only: request in / response out — not inside business logic
- Every log entry must include: `timestamp`, `level`, `service`, `correlation_id` (request/trace ID)
- Never log: passwords, tokens, full request bodies with PII, credit card numbers, session cookies

## Mobile Crash Reporting

- Integrate Firebase Crashlytics or Sentry for production builds
- Enable crash reporting in release builds only — never in debug builds
- Attach non-PII session context to crash reports: app version, OS version, screen name
- Never attach: user email, name, phone number, or any other PII to crash reports
- Treat non-fatal errors (caught exceptions in unexpected paths) as reported events, not just logs


# Performance Rules

## Measure Before Optimising

- Do not optimise without profiling — premature optimisation is a bug risk
- Establish a performance budget for critical operations before implementation (e.g. "search must return in < 200ms")
- Use real data volumes for benchmarking — not toy datasets

## Database

- N+1 queries are bugs: loading a collection and then querying per-item in a loop is always wrong
  - Solve with JOIN, batch loading, or a dataloader — never with a loop
- Add indexes on columns used in `WHERE`, `ORDER BY`, and `JOIN` conditions
- Index additions are part of the migration that introduces the query — not a follow-up
- Avoid `SELECT *` — select only the columns you need
- Use `EXPLAIN` / `EXPLAIN ANALYZE` to verify query plans for non-trivial queries before merging

## Caching

- Do not cache by default — cache when there is a measured need
- Every cache entry must have an explicit TTL
- Document the invalidation strategy at the point of cache introduction
- Cache reads must degrade gracefully: a cache miss must not crash the application

## Resource Usage

- Close connections, file handles, and streams explicitly — do not rely solely on GC
- Avoid loading entire large datasets into memory — use streaming or pagination
- Background tasks must have timeouts — unbounded jobs can exhaust resources silently

