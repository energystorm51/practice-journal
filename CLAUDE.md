# CLAUDE.md

功课本 (practice-journal) is a personal, offline Android app for tracking daily recitation and practice goals. It has one user and one phone (a Redmi with Android 16 and HyperOS).

The source of truth for behaviour is [`docs/superpowers/specs/2026-12-07-practice-journal-design.md`](docs/superpowers/specs/2026-12-07-practice-journal-design.md). Read the relevant section before changing behaviour. If a request conflicts with the spec, ask the user first, then update the spec in the same change.

## Commands

```bash
./gradlew test             # all unit tests (run before every commit)
./gradlew lint             # Android Lint, including the translation checks (must pass)
./gradlew assembleRelease  # signed arm64 release APK
./gradlew :core:test       # core tests only (fast)
```

## Stack

- Kotlin, Jetpack Compose (Material 3), Room, DataStore, AlarmManager, Navigation Compose
- `minSdk` 33, target SDK 36, compile SDK 37.2, arm64 only, R8 code shrinking. Package `dev.practicejournal`.
- **Keep the APK small (about 3–5 MB).** The allowed libraries are listed in spec §5.1. Ask the user before adding any other library. No AppCompat.
- No dependency-injection framework. Wiring goes in a hand-written `AppContainer`.
- No network access, and no `INTERNET` permission.

## Architecture rules

There are two Gradle modules: `app/` (`:app`) depends on `core/` (`:core`), never the other way round. **Both are organised by feature** (spec §5.2–5.4). In `app` a feature is a screen; in `core` it's an area of data, because screens share data.

```
core/…/core/
  goals/ days/ weeks/ reasons/ settings/ reminders/ lunar/
    <Feature>Repository.kt   the public "server" the screens call
    model/                   plain data classes and codes (public)
    rules/                   pure Kotlin business rules (internal)
    data/                    Room entities and DAOs, DataStore (internal)
  backup/       export/import, Stage 3 (internal)
  database/     the one Room database and its migrations (internal), opened by app through PracticeDatabase
  Today.kt      today: Flow<LocalDate>, built on java.time.Clock
app/…/
  calendar/ day/ weekly/ goals/ settings/ catchup/ wisdom/   one folder per screen: Screen, ViewModel, its own components
  notify/       alarms, receivers, notifications
  navigation/   tabs and routes
  components/   components used by two or more features
  theme/        the design system
  AppContainer.kt
```

- **Flow:** Screen → ViewModel → repository → `data/` + `rules/`.
- **A feature folder has only the layer folders it needs.** Features in `core` may use each other's rules, models and DAOs; `rules/` never reaches into `data/`. A component used by one screen lives in that screen's folder, and moves to `components/` when a second one needs it.
- **`app` may use only the repositories and `model/`.** `rules/` and `data/` are `internal`. Don't make them public to work around this; add to a repository or `model/` instead.
- **`rules/` has no Android imports, ever.** It uses `java.time` and Kotlin only. Today comes from a `java.time.Clock`.
- **`core` carries codes and numbers, never display text.** For example, `PracticeType.NIANJING` and lunar (month, day, leap) are turned into text in `app`.
- **Each screen has one ViewModel** next to it (`day/DayScreen.kt` and `day/DayViewModel.kt`). The ViewModel exposes one immutable UI-state object, and the screen only draws that state and calls the ViewModel's functions.
- **Store facts, derive status.** Only counts are stored. Ticks, lotus status, streaks, weekly summaries and reminder times are always calculated in `rules/`.
- **Never lose data.** Room schemas are exported to `core/schemas/`. No destructive migrations. Every schema change ships with a migration and a migration test.

## Design system rules (no hardcoded colours)

- **The theme is 暖金 · 金莲**, defined in spec §4.7. Change the spec first, then `theme/`.
- **Two colour layers.** Primitives (`cream/50`, `gold/500` and so on) live only in `theme/Palette.kt` and are `private`. Everything else uses **role tokens**, which are named by job (`background`, `accentText`, `lotusPetal`), through `AppTheme.colors` or `MaterialTheme.colorScheme`.
- **No hex values, `Color(0x…)` or primitives outside `theme/`.** The same applies to type and shapes: use `AppTheme` text styles and shape tokens, not raw `sp` or `dp` corner values.
- **Never use gold for text.** Gold-coloured text uses `accentText`, and text on a gold fill uses `onAccent`. Material colours some text with `primary` (gold), so `TextButton` and `OutlinedTextField` take `textButtonColors()` and `outlinedFieldColors()` from `theme/`.
- **A new role token** is added to the spec's §4.7 table in the same change, with both its light and dark values.

## Translation rules (no hardcoded UI text)

- **No string literals in the UI.** Every user-visible string comes from `stringResource`, `pluralStringResource` or `getString`. This includes notifications, dialogs, default seed data and date formats.
- **Files:**
  - UI text: `app/src/main/res/values/strings_<feature>.xml`
  - Content (quotes, special-date labels): `app/src/main/res/values/content_*.xml`
- **Keys** are prefixed with their feature (`calendar_streak`, `day_missed`, `common_save`).
- **Placeholders** are positional (`%1$d`). Plural forms use `<plurals>`.
- **`values/` is Mandarin (zh-CN), the base and fallback language.** Other languages go in `values-<lang>/` and must have exactly the same keys. Lint (`MissingTranslation`, `ExtraTranslation`) enforces this.
- **Full dates** are always written with the weekday through `common_date_with_weekday`, for example 12月4日（星期五）.
- **When you add a key**, add it to every existing `values-*` folder in the same change.

## Product rules that are easy to get wrong

- **Lotus** means every goal due that day has `count ≥ target`. Ticking a goal sets the count to the target, and unticking asks for the real count.
- **Every goal applies every day.** A goal is due on date d if `startDate ≤ d < deletedDate`.
- **A new goal, or a changed target, takes effect from today.** Past days keep their target through `goal_target` history.
- **Deleting a goal** sets `deletedDate` to tomorrow if today's count for it is above 0 (complete or partial), so today keeps it; otherwise to today. Past records are kept. Deleted goals can't be restored.
- **Any past day can be edited.**
- **Streak:** the consecutive lotus days back from yesterday, plus today if it's already a lotus.
- **Weeks run Monday to Sunday.** The day ends at 00:00.
- **Reasons** are stored per day as `{reasonId, label}` label snapshots. The weekly report groups by the stored label, so a renamed reason counts as a separate cause. A hidden reason disappears from the picker only. A missed day that becomes a lotus keeps its reasons, but they're hidden.
- **Reminders:** the first time and the interval in hours come from settings (default 08:00, every 4 h). They repeat until before midnight, and only while today is incomplete. The catch-up prompt rides on the first reminder. Exact alarms use `USE_EXACT_ALARM` (no prompt, no fallback). Re-arm the alarms after a reboot, an app update, a time or timezone change, any settings change and an import.

## Testing

- **Every rule in `rules/` gets JVM unit tests.** Write the test first.
- **Repositories** are tested against an in-memory Room database through Robolectric, with a fixed clock.
- **Export/import** gets a round-trip test (Stage 3). **Migrations** get a test each.
- **UI** tests are reserved for the count↔checkbox sync, the catch-up sheet and the progress ring.
- **`./gradlew test lint` must pass before any commit.**

## Release stages

The app is built in stages (spec §10). Each stage ends with a signed APK that installs over the last one. Build only the current stage.

0. Setup · 1. Daily loop · 2. Reminders · 3. Export and import (0.3.0, completes v1: the core) · 4. Long-term goals (discovery first: its own spec, written right after v1; don't build it before then) · 5. Reasons · 6. Weekly report · 7. Lunar and wisdom

Goal reordering goes out between Stages 1 and 2, and the theme choice is part of Stage 2's 设置. Stage 3 also adds the app icon and a security review.

## Versions and the changelog

- **Semantic versioning** (`MAJOR.MINOR.PATCH`), with the rules at the top of [`CHANGELOG.md`](CHANGELOG.md). **Release when there's something worth having on the phone.** A release can mix fixes, improvements and new features; don't hold a finished change back to fit a version or a stage. The number follows the biggest change in the release:
  - **PATCH:** fixes and improvements to what's already there, such as layout, wording or how an existing screen behaves.
  - **MINOR:** something new to use, such as a new screen, setting or notification, or a finished stage. Existing data and exports keep working.
  - **MAJOR:** an old export can't be imported, a core rule changes how past days read, or a feature is removed. Ask the user before making a change that needs a major bump.
  - Stages aren't tied to version numbers. Finishing a stage is a **minor** release, Stage 3 (v1) included (0.3.0). **Only a breaking change bumps the major version**, never a milestone.
- **The changelog lists commits**, one bullet each: `- Commit message ([abc1234](https://github.com/energystorm51/practice-journal/commit/<full hash>))`, under `Added`, `Changed`, `Fixed` or `Removed`. Only commits that change what the user sees or uses are listed; tests, refactors, docs, build setup and release commits are left out. So write the subject of a user-visible commit for the user, since it becomes the changelog line.
- **`## [Unreleased]` stays empty while working.** A commit can't link to its own hash, so the lines are written at release time from `git log <last tag>..HEAD`.
- **To release:**
  1. Under a new `## [x.y.z] - YYYY-MM-DD` below the empty `[Unreleased]`, list the user-visible commits since the last tag in the format above.
  2. Set `versionName` to `x.y.z` and `versionCode` to `MAJOR×10000 + MINOR×100 + PATCH` in `app/build.gradle.kts`. `versionCode` must always go up, or the APK won't install over the last one.
  3. Commit as `Release x.y.z`, then tag it `vx.y.z`.

Not planned (do not build unless the user asks):

- The partial-day mark (bud)
- Google backup
- An English or other second-language UI. Keep the translation layer ready, but add no `values-en/`.

## Content still to come from the user

- **Words of wisdom:** Mandarin first. The app ships with placeholders until then.
- **Special dates:** the app ships with an empty list until then.

Don't invent quotes or special dates attributed to 卢台长 (Master Lu).

## Git

- **Branch:** `main`.
- **Commits:** small and focused, with imperative messages.
- **Never commit:** keystores, `local.properties`, `.superpowers/`.
