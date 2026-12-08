# 功课本 (practice-journal): design spec

- **Date:** 2026-12-07
- **Status:** approved
- **Platform:** Android only, one user, one phone (Redmi Note 15 Pro+ 5G, Android 16 / HyperOS)
- **App name on the phone:** 功课本
- **Repo:** `~/personal/practice-journal`

## 1. Purpose

A personal tool for tracking daily foundation homework (功课) in recitation and practice. It records:

- how many days every daily goal was met, marked on a calendar with a lotus 🪷
- why the goals weren't met on the other days, collected in a weekly report

## 2. Scope

### v1 (MVP)

1. **日历 (Calendar):** the home screen.
2. **Day screen.**
3. **周报 (Weekly report):** a list of weeks and a detail page for each week.
4. **功课 (Goals):** goal management.
5. **设置 (Settings).**
6. **Notifications:**
   - reminders
   - the next-morning catch-up prompt
   - the weekly report
7. **Missed-day catch-up sheet.**
8. **Built-in content:**
   - practice types and their units
   - words of wisdom
   - special dates
9. **A translation layer.** All UI text comes from string resources, and Mandarin is the base language.

### After v1 (stretch goals, do not build in v1)

- A partial-day mark, such as a bud, when some goals were met but not all
- Export all data to a JSON file saved on the phone
- Import from JSON, replacing current data after confirmation
- Sharing the export to other apps (WeChat, Drive and so on)
- Google account backup (Android Auto Backup). The scope is to be explored first.
- An English UI (`values-en/`), with translated quotes and special dates

### Not in scope

- More than one user, accounts or a server
- Any network access: the app has no internet permission
- Google Play distribution. The app is installed by copying the `.apk` to the phone.

## 3. Product rules

### 3.1 Practice types and goals

- Practice types are **fixed in code**, and each type fixes its unit:

  | Type | Unit |
  |---|---|
  | 念经 | 遍 |
  | 小房子 | 张 |
  | 白话佛法 | 篇 |

  Adding a type or unit means a code change.
- A **goal** has:
  - a practice type
  - a free-text **name** (名称) that you type, such as 大悲咒
  - a **daily target** count
- One type can have several goals.
- Every goal applies **every day**.
- Goals are shown **grouped by type**, in the order they were added. There's no manual reordering.
- **A new goal counts from the day it's added.** This can take away today's lotus until the new goal is met too.
- **Changing a target takes effect from today.** Past days keep the target they had at the time.
- **Deleting a goal** removes it from the 功课 list. If today has any count for it (complete or partial), it stays on today and goes from tomorrow; otherwise it goes from today. Past days still show it with its records, and a deleted goal can't be restored.

### 3.2 Recording progress

- Each goal on a day has both a **number box** and a **checkbox**, kept in step:
  - Typing a count that reaches the target ticks the checkbox.
  - Ticking the checkbox sets the count to the target.
  - Unticking asks for the real count, which must be below the target.
- Only the count is stored. The tick is always `count ≥ target`.
- **Any past day can be edited**: counts, ticks, reasons and notes.

### 3.3 Day status

- 🪷 **Lotus:** every goal due that day has `count ≥ target`.
- **In progress:** today, and not yet a lotus.
- **Missed:** a past day that isn't a lotus.
  - A grey dot means a reason has been recorded.
  - A red dot means no reason has been recorded yet.
- **Nothing shown:** no goals were due, for example days before the first goal.
- The day ends at **00:00**.

### 3.4 Streak (连续 N 天 🪷)

- The streak is the number of consecutive lotus days counted back from yesterday, plus 1 if today is already a lotus.
- An unfinished today doesn't break the streak until midnight.
- Editing a past day into a lotus can join two streaks together.

### 3.5 Reasons for missed days

- For a missed day you pick **one or more reasons**, plus an optional **note**.
- **The reason list is editable in the app:** add, rename, remove.
- The app starts with these reasons, copied from string resources the first time it runs:
  - 做义工
  - 工作执着、心不定
  - 刷视频/娱乐分心
  - 生病
  - 其他
- **Removing** a reason hides it from the picker, but past days keep showing it.
- **Renaming** a reason doesn't change past days, because each day stores the label it was given at the time. The weekly report groups by that **stored label**, so an old name and a new name count as two causes.
- If a missed day later becomes a lotus, its reasons are **kept but hidden**. They reappear if the day becomes incomplete again.

### 3.6 Notifications

All times below are adjustable in 设置.

| What | When | Content and action |
|---|---|---|
| Reminder | The first reminder time (08:00), then every interval (4 h) until before midnight, **only while today isn't complete** | 今日功课还未完成（已完成 x/y）. Opens today's day screen. |
| Catch-up | The first reminder the next morning, if any missed day still has no reason | Adds 有 N 天未记录原因. Opens the catch-up sheet. |
| Weekly report | Sunday 22:00 | 本周 x/7 天圆满. Opens the current week's detail page. |

- Completing the day cancels its remaining reminders.
- Alarms are re-armed after the phone restarts, after an app update, and whenever settings change.
- Reminders use **exact alarms**. On first run the app asks for:
  - notification permission
  - exact-alarm permission (闹钟和提醒)
- On first run the app also links to the HyperOS settings **自启动** (autostart) and **省电策略：无限制** (battery saver: no restrictions).
- The catch-up sheet also opens when you open the app and any past missed day has no reason.

### 3.7 Week

- Weeks run **Monday to Sunday**.
- The Sunday 22:00 report shows Sunday as 进行中 (in progress) if it isn't complete yet. The report page always shows live data, so it updates if you finish or record reasons later.

### 3.8 Words of wisdom (卢台长开示)

- **When the app opens:** a sheet slides up from the bottom of the calendar page with a **random** quote, chosen fresh on every open.
- **Dismiss:** swipe the sheet away.
- **Reopen:** the **📿 开示** button in the calendar header.
- **More quotes:** the sheet has a **换一句** (another one) button.
- **Content:** supplied by the user, Mandarin first, with translated copies later. Placeholder text ships until then.

### 3.9 Lunar calendar and special dates

- Every calendar cell shows the lunar day under the solar date.
- The first day of a lunar month shows the month name, for example 冬月.
- **初一 and 十五** are shown in red with a tinted cell.
- **Special dates:** a user-supplied list, highlighted the same way, with a label. Placeholder until supplied.
- The calendar footer shows the next 初一.
- Lunar dates come from Android's built-in `android.icu.util.ChineseCalendar`.

## 4. Screens

**Bottom tabs:** 日历 / 周报 / 功课 / 设置 (calendar, weekly report, goals, settings).

**Visual style:**
- Theme **暖金 · 金莲 (warm gold, golden lotus)**: a light cream background, white cards, clear marigold gold accents, and a drawn lotus with pink petals on a green leaf. The full design system is in §4.7.
- A **dark version follows the phone's setting**.
- Full dates are always written with the weekday, for example **12月4日（星期五）**.

### 4.1 日历 (Calendar), the home screen

- A full-screen month grid, Monday first, with ‹ › to change months. It opens on the current month with today outlined.
- Each cell shows:
  - the solar date
  - the lunar label
  - the status mark (🪷, grey dot, red dot, or "x/y" for today)
- The header shows the streak (连续 N 天 🪷) and the 📿 开示 button.
- The footer shows 本月圆满 N 天 and the next 初一.
- Tapping a date opens its day screen. Future dates can't be tapped.

### 4.2 Day screen

- **Title:** ‹ 12月6日（星期日） ›, with the lunar date underneath.
- **Progress ring:** shows "met / total" and turns into 🪷 when complete.
- **Goals:** compact rows grouped by type. Each row has the name, a number box, "/ target unit" and a checkbox.
- **Missed days only:** a summary line showing 未圆满, the reasons and the note, with ✎ to edit through the reason chips and note field.

### 4.3 周报 (Weekly report)

- **List view** (the tab opens here):
  - the current streak at the top
  - one card per week, newest first, with the date range, a 7-day lotus row, x/7, and the most common reasons with their counts
  - the current week highlighted
- **Detail view:**
  - ← back to the list, and ‹ › between weeks
  - the big **x / 7 天圆满**
  - the 7-day strip, with today shown as 进行中
  - the streak
  - a bar for each reason, with its count
  - a list of each missed day with its reasons and note

### 4.4 功课 (Goals)

- **The list:** goals grouped by type, each with its name and target, plus **+ 添加**.
- **Add or edit sheet:** type (a picker over the fixed types), name, daily target, with the unit shown from the type.
- **Delete:** asks for confirmation (以往记录会保留，但无法恢复此功课, "past records are kept, but this goal can't be restored").

### 4.5 设置 (Settings)

- First reminder time (08:00) and interval in hours (4 h). Reminders repeat at that interval until before midnight.
- Weekly report time (Sunday, 22:00)
- 原因管理 (manage reasons): add, rename, remove (hide)
- 语言 (language): the per-app language. Only Mandarin in v1, but the option is built.
- Shortcuts to the permission and HyperOS battery settings

### 4.6 Missed-days catch-up sheet

- **Opens on app launch** if any missed day has no reason, and from the catch-up notification.
- **Content:** one sheet titled 有 N 天未圆满. Each day has its own row:
  - the date with weekday
  - the 完成 x/y figure
  - its reason chips (pick one or more)
  - a **+备注** link for a note
- **Buttons:** **保存** saves everything. **稍后** closes the sheet, and the unrecorded days keep their red dots.

### 4.7 Design system (暖金 · 金莲)

Colours have **two layers**. Screens and components use only **role tokens**, which are named by their job, not their colour, so the names stay true in dark mode. Role tokens point at **primitives**, which are the only place hex values appear.

**Layer 1: primitives.** These are private to `ui/theme/`. Each is named by hue and step, and a lower number is lighter.

| Family | Steps |
|---|---|
| neutral | white `#FFFFFF` |
| cream | 50 `#FFFBF0` · 100 `#FBF3E3` |
| sand | 200 `#F0E4C8` · 300 `#C2B69E` |
| stone | 500 `#857A66` · 700 `#6B5D45` |
| umber | 800 `#44382A` · 900 `#2A2113` · 950 `#1C1710` |
| gold | 100 `#FCEFC9` · 300 `#F5CD72` · 400 `#F2BE4A` · 500 `#E0A526` · 800 `#8A5A00` · 900 `#4A3A18` |
| lotus | 300 `#F59AB0` · 500 `#E36D8A` |
| leaf | 300 `#7CC48A` · 600 `#4E9A5B` |
| red | 100 `#FDE8E1` · 300 `#F08C76` · 700 `#B8361F` · 900 `#45261F` |

**Layer 2: role tokens.**

| Token | Used for | Light | Dark |
|---|---|---|---|
| `background` | Screen background | cream/50 | umber/950 |
| `surface` | Cards, calendar cells, tab bar, sheets | neutral/white | umber/900 |
| `border` | Card borders, dividers | sand/200 | umber/800 |
| `textPrimary` | Main text | umber/900 | cream/100 |
| `textSecondary` | Lunar labels, units, captions | stone/700 | sand/300 |
| `accent` | Progress ring, today's outline, primary button | gold/500 | gold/400 |
| `onAccent` | Text and ticks on an accent fill | umber/900 | umber/950 |
| `accentText` | Gold-coloured text (streak number, 开示) | gold/800 | gold/300 |
| `accentContainer` | Selected chip, active tab, ring track | gold/100 | gold/900 |
| `lotusPetal` | Lotus petals (day complete) | lotus/500 | lotus/300 |
| `lotusLeaf` | Lotus leaf (day complete) | leaf/600 | leaf/300 |
| `statusRecorded` | Grey dot (reason recorded), empty checkbox | stone/500 | stone/500 |
| `statusMissing` | Red dot (no reason yet) | red/700 | red/300 |
| `specialDate` | 初一, 十五 and special-date text | red/700 | red/300 |
| `specialDateContainer` | 初一, 十五 and special-date cell background | red/100 | red/900 |

- `statusMissing` and `specialDate` share a value today but are separate tokens, so either can change alone.
- **Gold is never used for text.** `accent` on `background` is under 3:1, so gold-coloured text uses `accentText`. Text on an `accent` fill uses `onAccent`, not white.
- **Contrast:** body text reaches at least 4.5:1, and marks and control borders at least 3:1, in both light and dark.
- **Material 3 mapping:** `background`, `surface`, `textPrimary` → `onBackground` and `onSurface`, `accent` → `primary`, `onAccent` → `onPrimary`, `accentContainer` → `primaryContainer`, `border` → `outline`, and `specialDate` → `error`. Built-in buttons, checkboxes and sheets then follow the theme without extra styling. The other tokens are reached through `AppTheme.colors`.

**Type.** No fonts are bundled, to keep the APK small. Headings use `FontFamily.Serif`, which is Noto Serif CJK on Android, and the rest uses the system sans.

| Token | Used for | Size / weight |
|---|---|---|
| `displayMonth` | Month title (2026年12月) | 24 sp · bold |
| `titleDate` | Day screen date title | 21 sp · bold |
| `body` | Goal names, counts, sheet text | 16 sp · regular |
| `label` | Footers, chips, group headings | 13 sp · medium |
| `lunar` | Lunar label in calendar cells | 10 sp · medium |

**Shape and spacing.**
- Shape tokens: `card` (14 dp, also used for sheets), `cell` (10 dp, calendar cells and the number box) and `pill` (chips and buttons).
- Spacing uses a 4 dp grid: 4, 8, 12, 16, 24, 32. Screens have 16 dp side padding.
- Every touch target is at least 48 dp.

## 5. Architecture

**Stack:**
- Kotlin, Jetpack Compose with Material 3
- Room for the database, DataStore for settings
- AlarmManager for exact alarms
- **Minimum Android version:** API 31 (Android 12). **Target:** the latest stable SDK.
- **APK:** arm64 only, R8 code shrinking. The target size is about 3–5 MB.

### 5.1 Modules: frontend and backend

There are two Gradle modules:

```
practice-journal/
  frontend/  (:app)   everything you see
  backend/   (:core)  everything behind the screen
```

- `frontend` depends on `backend`, and never the other way round.
- The frontend may only use the backend's `api/` package. Every other backend package is `internal`, so the compiler enforces the boundary.

### 5.2 Backend: DDD layering

```
backend/src/main/kotlin/…/
  api/              PUBLIC facade: GoalsApi, DaysApi, WeeklyApi, ReasonsApi, SettingsApi, ContentApi
                    + plain models: Goal, DayView, WeekSummary, Reason, Settings, Quote, SpecialDate
                    Contains no display text: it uses codes and IDs.
  application/      use cases implementing api/, orchestrating domain + ports
                    e.g. RecordCount, ToggleGoalDone, RecordMissedReasons, BuildWeekSummary
  domain/           PURE Kotlin: no Android imports
    practice/       Goal, PracticeType (+ unit), DailyTarget, target history rules
    journal/        DayRecord, GoalEntry, DayStatus, Streak
    reflection/     Reason, DayReflection, WeekSummary
    calendar/       LunarDate, SpecialDate, Week (Mon–Sun), date rules
    wisdom/         Quote, random selection
    ports/          GoalStore, DayRecordStore, ReasonStore, SettingsStore,
                    LunarCalendar, ReminderScheduler, Clock, ContentSource
  infrastructure/   Android implementations of the ports
    room/           entities, DAOs, the database → stores
    settings/       DataStore → SettingsStore
    lunar/          android.icu ChineseCalendar → LunarCalendar
    alarms/         AlarmManager, receivers, notifications → ReminderScheduler
    content/        quotes + special dates from resources → ContentSource
backend/src/main/res/values/
    content_wisdom.xml          quotes (string-array), Mandarin
    content_special_dates.xml   special-date labels, Mandarin
```

- **The dependency rule:** `infrastructure → domain ← application → api`. Nothing depends on infrastructure except the dependency wiring.
- **Wiring:** a small hand-written `AppContainer`. There's no dependency-injection framework, to keep the app small and simple.

### 5.3 Frontend

```
frontend/src/main/kotlin/…/
  MainActivity.kt
  ui/
    theme/        Palette.kt (private primitives), Color.kt (AppColors role tokens, light + dark),
                  Type.kt, Shape.kt, AppTheme (see §4.7)
    components/   LotusIcon, ProgressRing, CountRow, ReasonChips, DateTitle, LunarLabel
    calendar/     CalendarScreen + CalendarViewModel
    day/          DayScreen + DayViewModel
    weekly/       WeeklyListScreen, WeeklyDetailScreen + ViewModels
    goals/        GoalsScreen, GoalEditSheet + GoalsViewModel
    settings/     SettingsScreen, ReasonsEditScreen + ViewModels
    sheets/       WisdomSheet, MissedDaysSheet
    navigation/   bottom tabs + routes
frontend/src/main/res/
  values/         Mandarin (base language): strings_*.xml per feature
  values-night/   dark window and splash background only (screen colours come from AppColors)
  drawable/       lotus and other icons
```

- **Theme tokens:** screens and components read colours, type and shapes only through `AppTheme` (`AppTheme.colors.lotusPetal`, `MaterialTheme.colorScheme.primary`). No hex values and no primitives outside `ui/theme/`. Dark mode swaps the `AppColors` instance by `isSystemInDarkTheme()`.
- **The flow for each screen:** Screen → ViewModel → `api.*Api` → `application` use case → `domain` and ports.
- The ViewModel exposes one immutable UI-state object, and the screen only draws that state and calls the ViewModel's action functions.

### 5.4 Translation layer

This follows the `self-serve-pipeline` pattern of one text file per feature, adapted to Android string resources.

- **No hardcoded UI text.** Every user-visible string comes from `stringResource(R.string.…)`, `pluralStringResource` or `Context.getString`. That includes notifications and default seed data.
- **One file per feature:**
  - `strings_common.xml`
  - `strings_calendar.xml`
  - `strings_day.xml`
  - `strings_weekly.xml`
  - `strings_goals.xml`
  - `strings_settings.xml`
  - `strings_notifications.xml`
  - `strings_practice.xml`
- **Keys are prefixed with their feature,** for example `calendar_streak` or `day_missed`.
- **Placeholders** are positional (`%1$d`).
- **Plurals** use `<plurals>`.
- **`values/` is Mandarin** and is the fallback. Other languages are added as `values-<lang>/` copies.
- **Language switching** uses Android's per-app language API (`AppCompatDelegate.setApplicationLocales` with `locales_config.xml`), from 设置 → 语言 and from the system's App languages page.
- **Dates and lunar labels** are formatted from string patterns, for example `common_date_with_weekday` = `%1$d月%2$d日（%3$s）`, so they follow the language too.
- **The domain and API carry codes, not text.** The frontend maps them to strings:
  - `PracticeType.NIANJING` → `practice_type_nianjing` / `practice_unit_nianjing`
- **Seed reasons** are read from string resources on first run and then stored as user data.
- **Guards:**
  - Android Lint `MissingTranslation` and `ExtraTranslation` are set to *error*.
  - A lint check fails the build on string literals in Compose `Text(...)` calls.
  - A unit test checks that every `values-*` folder has the same keys as `values/`.

## 6. Data model

### 6.1 Room tables

| Table | Columns | Notes |
|---|---|---|
| `goal` | `id`, `practiceType`, `name`, `startDate`, `deletedDate?` | A non-null `deletedDate` means the goal is deleted from that date on. Deleting sets it to tomorrow if today's count is above 0, otherwise to today. |
| `goal_target` | `goalId`, `target`, `effectiveFrom` | Target history. The target on date d is the latest row with `effectiveFrom ≤ d`. |
| `goal_tracked` | `goalId`, `date`, `count` | One row per goal per day, created on first entry. |
| `reason` | `id`, `label`, `hidden` | The editable list. `hidden` removes it from the picker. |
| `day_reflection` | `date` (PK), `reasons` (JSON list of `{reasonId, label}`), `note?` | Labels are snapshots taken when picked. |

### 6.2 Settings (DataStore)

| Setting | Default |
|---|---|
| `firstReminder` | 08:00 |
| `reminderIntervalHours` | 4 |
| `weeklyReportTime` | 22:00 |
| `seededDefaults` | flag |
| `lastWisdomIndex` | optional, to avoid showing the same quote twice in a row |

### 6.3 Derived values (calculated, never stored)

- **Goals due on date d:** `startDate ≤ d` and (`deletedDate` is null or `d < deletedDate`), each with its target from the history.
- **Goal done:** `count ≥ target`. A missing row means a count of 0.
- **DayStatus, Streak, WeekSummary, catch-up list:** worked out in `domain/` from the above.

## 7. Error handling and edge cases

- **Time and timezone:** dates are `LocalDate` in the phone's timezone. "Today" comes from the `Clock` port, so tests can fake it.
- **Today crosses midnight while the app is open:** the screens recompute, and the old today becomes a past day.
- **Unticking a goal:** a dialog asks for the real count. Cancelling keeps the tick.
- **Invalid counts:** counts can't be negative. A count above the target is allowed and still counts as done.
- **A day with no due goals:** neutral, with no prompt.
- **Exact-alarm permission refused:** fall back to inexact alarms, and show a banner in 设置 explaining the trade-off.
- **Notifications disabled:** show a banner in 设置 with a link to the system settings.
- **Content not yet supplied:** placeholder quotes and an empty special-dates list.

## 8. Testing

- **`domain/`:** JVM unit tests, most of the test suite. They cover:
  - day status
  - streaks, including midnight and editing a past day
  - target history
  - deleted goals
  - week boundaries
  - grouping reasons by label
  - the count↔tick rules
- **`application/`:** use-case tests with in-memory fake ports.
- **`infrastructure/room/`:** database tests, including the JSON converter for reasons.
- **Translation:** a key-parity test, plus the lint rules in §5.4.
- **UI:** a few Compose tests for count↔checkbox sync, the catch-up sheet, and turning the progress ring into a lotus.
- **Manual:** check on the Redmi, including notifications with HyperOS restrictions.

## 9. Build and distribution

- **Mac setup:**
  - Homebrew JDK 17 and the Android command-line tools (SDK platform, build-tools)
  - A pinned Gradle wrapper
- **Commands:**
  - `./gradlew test` runs the tests.
  - `./gradlew lint` runs Android Lint.
  - `./gradlew assembleRelease` builds a signed arm64 APK.
- **Signing:** a local keystore kept outside git. Its path and passwords come from `~/.gradle/gradle.properties`.
- **Install:** copy the APK to the phone (USB, Google Drive or similar) and tap to install. Allow "install unknown apps" for the source app.

## 10. Content to be supplied

| Content | Format | Status |
|---|---|---|
| Words of wisdom (卢台长开示) | A list of quotes, Mandarin first | Placeholders until supplied |
| Special dates | Lunar month/day (or solar date) + label | Empty until supplied |
| Translations of UI, quotes and special dates | `values-<lang>/` copies | After v1 |
