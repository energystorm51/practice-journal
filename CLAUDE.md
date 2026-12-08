# CLAUDE.md

功课本 (practice-journal) is a personal, offline Android app for tracking daily recitation and practice goals. It has one user and one phone (a Redmi with Android 16 and HyperOS).

The source of truth for behaviour is [`docs/superpowers/specs/2026-12-07-practice-journal-design.md`](docs/superpowers/specs/2026-12-07-practice-journal-design.md). Read the relevant section before changing behaviour. If a request conflicts with the spec, ask the user first, then update the spec in the same change.

## Commands

```bash
./gradlew test             # all unit tests (run before every commit)
./gradlew lint             # Android Lint, including the translation checks (must pass)
./gradlew assembleRelease  # signed arm64 release APK
./gradlew :backend:test    # backend / domain tests only (fast)
```

## Stack

- Kotlin, Jetpack Compose (Material 3), Room, DataStore, AlarmManager
- `minSdk` 31, arm64 only, R8 code shrinking
- **Keep the APK small (about 3–5 MB).** Ask the user before adding any new library.
- No dependency-injection framework. Wiring goes in a hand-written `AppContainer`.
- No network access, and no `INTERNET` permission.

## Architecture rules

There are two Gradle modules: `frontend/` (`:app`) depends on `backend/` (`:core`), never the other way round.

```
backend/…/
  api/             PUBLIC facade + plain models. The ONLY package the frontend may import.
  application/     use cases implementing api/
  domain/          pure Kotlin business rules: practice/, journal/, reflection/, calendar/, wisdom/, ports/
  infrastructure/  Android implementations of domain/ports: room/, settings/, lunar/, alarms/, content/
frontend/…/ui/     theme/, components/, calendar/, day/, weekly/, goals/, settings/, sheets/, navigation/
```

- **Dependency direction:** `infrastructure → domain ← application → api ← frontend`.
- **`domain/` has no Android imports, ever.** It uses `java.time` and Kotlin only. Time comes from the `Clock` port.
- **Every backend package except `api/` is `internal`.** Don't make things public to work around this. Add to `api/` instead.
- **`api/` and `domain/` carry codes and IDs, never display text.** For example, `PracticeType.NIANJING` is mapped to text in the frontend.
- **Each screen has one ViewModel** next to it (`ui/day/DayScreen.kt` and `ui/day/DayViewModel.kt`). The ViewModel exposes one immutable UI-state object, and the screen only draws that state and calls the ViewModel's functions.
- **Store facts, derive status.** Only counts are stored. Ticks, lotus status, streaks and weekly summaries are always calculated in `domain/`.

## Design system rules (no hardcoded colours)

- **The theme is 暖金 · 金莲**, defined in spec §4.7. Change the spec first, then `ui/theme/`.
- **Two colour layers.** Primitives (`cream/50`, `gold/500` and so on) live only in `ui/theme/Palette.kt` and are `private`. Everything else uses **role tokens**, which are named by job (`background`, `accentText`, `lotusPetal`), through `AppTheme.colors` or `MaterialTheme.colorScheme`.
- **No hex values, `Color(0x…)` or primitives outside `ui/theme/`.** The same applies to type and shapes: use `AppTheme` text styles and shape tokens, not raw `sp` or `dp` corner values.
- **Never use gold for text.** Gold-coloured text uses `accentText`, and text on a gold fill uses `onAccent`.
- **A new role token** is added to the spec's §4.7 table in the same change, with both its light and dark values.

## Translation rules (no hardcoded UI text)

- **No string literals in the UI.** Every user-visible string comes from `stringResource`, `pluralStringResource` or `getString`. This includes notifications, dialogs, default seed data and date formats.
- **Files:**
  - UI text: `frontend/src/main/res/values/strings_<feature>.xml`
  - Content (quotes, special-date labels): `backend/src/main/res/values/content_*.xml`
- **Keys** are prefixed with their feature (`calendar_streak`, `day_missed`, `common_save`).
- **Placeholders** are positional (`%1$d`). Plural forms use `<plurals>`.
- **`values/` is Mandarin (zh-CN), the base and fallback language.** Other languages go in `values-<lang>/` and must have exactly the same keys. Lint (`MissingTranslation`) and the key-parity test enforce this.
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
- **Reminders:** the first time and the interval in hours come from settings (default 08:00, every 4 h). They repeat until before midnight, and only while today is incomplete. The catch-up prompt rides on the first reminder. Re-arm the alarms after a reboot, an app update and any settings change.

## Testing

- **Every domain rule gets JVM unit tests.** Write the test first.
- **Use cases** are tested with in-memory fake ports.
- **Room** gets a few database tests.
- **UI** tests are reserved for the count↔checkbox sync, the catch-up sheet and the progress ring.
- **`./gradlew test lint` must pass before any commit.**

## Out of scope for v1 (do not build unless the user asks)

- The partial-day mark (bud)
- JSON export and import
- Sharing the export to other apps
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
