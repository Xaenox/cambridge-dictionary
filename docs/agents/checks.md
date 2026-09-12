# Checks and builds

## Verifying a change

Full Gradle compilation is slow; three scripts sit in front of it, fastest first:

| Command | Does |
|---|---|
| `./scripts/quick-check.sh` | LSP hover over modified `.kt` files — no compilation |
| `./scripts/check-modified.sh` | Compiles the modified files |
| `./scripts/check-kotlin-errors.sh` | Same, shaped for use from a Claude Code hook |

All three read `git diff --name-only HEAD`, so they see unstaged work.

## Pre-commit hook

`.githooks/pre-commit` checks staged Kotlin files. It is not active in a fresh clone until you point git at the directory:

```
git config core.hooksPath .githooks
```

## Gradle

- `./gradlew build` — all platforms
- `./gradlew composeApp:assembleDebug` — Android debug APK
- `./gradlew composeApp:assembleRelease` — Android release APK
- `./gradlew allTests` — common tests across targets

iOS builds from `iosApp/iosApp.xcodeproj` (Swift Bridge + SPM, no CocoaPods).

After editing `gradle/libs.versions.toml` or a `build.gradle.kts`, sync so the dependency is downloaded before writing code against it.
