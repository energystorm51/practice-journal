# 功课本 (practice-journal): design spec

- **Date:** 2026-12-07, revised 2026-12-09 (simpler two-module architecture, release stages, import/export, long-term goals placeholder); 2026-12-10 (compile SDK 37.2); 2026-12-12 (light-mode gold contrast exception, post-v1 backlog, feature folders); 2026-12-14 (v1 is the core: reminders and export; stages reordered); 2026-12-15 (v1 is a minor release, 0.3.0, not 1.0.0)
- **Status:** approved
- **Platform:** Android only, one user, one phone (Redmi Note 15 Pro+ 5G, Android 16 / HyperOS)
- **App name on the phone:** 功课本
- **Repo:** `~/personal/practice-journal`

## 1. Purpose

A personal tool for tracking daily foundation homework (功课) in recitation and practice. It records:

- how many days every daily goal was met, marked on a calendar with a lotus 🪷
- why the goals weren't met on the other days, collected in a weekly report

## 2. Scope

### v1 (MVP): the core

Agreed with the user on 2026-12-14: v1 is what the app can't do without, recording the day, being reminded, and keeping the records safe off the phone.

1. **日历 (Calendar):** the home screen.
2. **Day screen.**
3. **功课 (Goals):** goal management, including reordering within each type.
4. **设置 (Settings)**, including the theme choice: light, dark, or follow the phone.
5. **Reminders** during the day (§3.6).
6. **Export and import** (§3.10).
7. **Built-in content:** the practice types and their units.
8. **A translation layer.** All UI text comes from string resources, and Mandarin is the base language.
9. **An app icon** in the 暖金 · 金莲 style, as an adaptive icon with a monochrome layer for themed icons.
10. **A security review** of the whole app: the manifest and exported components, backup rules (`allowBackup`), the file handling for export and import, and the release signing setup.

v1 is built and installed in stages; see §10.

### After v1 (planned, see §10)

These make the app nicer to use. The core doesn't depend on them.

- **Stage 4:** long-term goals (§3.11). Starts with discovery: its own spec, written first after v1. That spec decides when it's built.
- **Stage 5:** reasons for missed days (§3.5), the red and grey dots, the catch-up sheet (§4.6) and the catch-up prompt on the morning reminder.
- **Stage 6:** the weekly report (§4.3) and its Sunday notification.
- **Stage 7:** the lunar calendar and special dates (§3.9), and words of wisdom (§3.8).

### Later ideas (do not build unless the user asks)

- A partial-day mark, such as a bud, when some goals were met but not all
- Google account backup (Android Auto Backup). The scope is to be explored first. Until then, the manifest keeps `android:allowBackup="true"` as a free safety net, but nothing relies on it: export (Stage 3) is the planned backup.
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
- Goals are shown **grouped by type**. The types keep a fixed order; within a type, goals are in the order you set in 功课 (newest last), and every day, past ones included, shows them in that order.
- **A new goal counts from the day it's added.** This can take away today's lotus until the new goal is met too.
- **Editing a goal's name or target** (agreed 2026-12-19) takes effect **from today**, or **from tomorrow if this goal's count today has already reached today's target**, so a finished goal keeps reading as it was finished. Past days keep the name and target they had at the time. Changing a value twice before it takes effect keeps only the last one.
  - 功课 and the edit sheet show **today's** name and target, so an edit waiting for tomorrow doesn't show until then.
  - Saving the sheet changes only the fields that differ from today's. A changed field replaces any change of it already waiting for tomorrow; an unchanged field leaves that change in place.
- **Deleting a goal** removes it from the 功课 list. If today has any count for it (complete or partial), it stays on today and goes from tomorrow; otherwise it goes from today. Past days still show it with its records, and a deleted goal can't be restored.

### 3.2 Recording progress

- Each goal on a day shows its **count** ("7 / 21 遍") and a **checkbox**, kept in step:
  - Ticking the checkbox sets the count to the target.
  - Unticking sets the count to 0 straight away, with no dialog (changed 2026-12-22). A partial count is entered with quick edit or ✎.
- **Changing counts is an edit mode**, so a stray tap can't change a number. ✎ at the top right of the day turns every count into a number box, and the top bar shows 取消 and 保存.
  - While editing, each checkbox follows its box (a count that reaches the target shows ticked) and the ring shows the new values, but nothing is saved until 保存. The checkboxes and ‹ › can't be used.
  - 取消, Back or another tab leaves edit mode. If anything has changed, it first asks 放弃修改？, with 放弃 (drop the changes and go) or 继续编辑 (stay).
  - The number box takes whole numbers from 0 to 99,999. Clearing it means 0, and anything else is ignored, so the box keeps its last good value. Tapping the box selects its number, so typing replaces it. Tapping anywhere else on the screen, or the keyboard's Done key, lets go of the box: the cursor goes and the keyboard closes.
- **Quick edit** (agreed 2026-12-19) changes one count without edit mode. **Double-tapping** a count turns just that row's count into a number box, with its number selected and the keyboard open; a single tap still does nothing. The row takes a faint `background` tint, and its checkbox gives way to **↶ and the old count** (↶ 7), in `textSecondary`, then a **✓** in `accentText`.
  - **✓ or the keyboard's 完成 saves** and closes the box. **↶ or Back** puts the old count back and closes it, saving nothing. Back first closes the keyboard, as always.
  - **Tapping anywhere else**, or another tab, keeps the box and, if the count has changed, raises a light banner at the bottom: 有未保存的修改, the change (大悲咒 7 → 30 遍), **放弃** and **保存**. Nothing else on the screen works until one is chosen; after a tab tap, the choice then goes to that tab. Typing in the box again puts the banner away. With no change, the box just closes.
  - While the box is open, ‹ ›, ✎, 日历 and the other rows' checkboxes and counts can't be used, and the ring shows the typed value. The box follows the number-box rules below. It works on any day; finishing today plays the gold sparkle (§4.2).
  - TalkBack uses double-tap to activate, so each count also offers 编辑完成数 as an accessibility action.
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
- A day with no goals due isn't a lotus, so it ends the streak.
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
| Reminder | The first reminder time (08:00), then every interval (4 h) until before midnight, **only while today isn't complete** | 今日功课还未完成（已完成 x/y）, where x/y counts goals met out of goals due. Opens today's day screen. |
| Catch-up | The first reminder the next morning, if any missed day still has no reason | Adds 有 N 天未记录原因. Opens the catch-up sheet. |
| Weekly report | Sunday 22:00. The day is always Sunday; only the time is adjustable. | 本周 x/7 天圆满. Opens the current week's detail page. |

- Completing the day cancels its remaining reminders. Unticking so the day is open again brings back the ones still to come.
- A day with no goals due sends no reminders.
- Only one reminder is ever shown: the next replaces it. It disappears by itself when the day becomes a lotus, and at midnight. It uses the channel 每日提醒 at normal importance, so its sound can be changed in Android's notification settings.
- **How it's built:** the app keeps exactly one exact alarm, for the next reminder. When it rings, the app shows the reminder if today is still in progress, then sets the next one. While the app runs, it also re-arms whenever today's completion, a reminder setting or the date changes.
- Alarms are re-armed after the phone restarts, after an app update, after the time or timezone changes, whenever settings change, and after an import.
- Reminders use **exact alarms** through the `USE_EXACT_ALARM` permission. Android grants it at install for a sideloaded app, so there's no permission prompt and no inexact fallback.
- On first run the app shows a **guide** (a sheet, shown once, including for a phone updating from an earlier version) with three steps: allow notifications (Android's own prompt, or its settings page if that prompt has been refused), turn on the HyperOS **自启动** (autostart), and set **省电策略：无限制** (battery saver: no restrictions). Only the first step can be checked, so only it shows a ✓. 完成 or swiping it away closes it for good; the same shortcuts stay in 设置.
- The catch-up sheet also opens when you open the app and any past missed day has no reason.

### 3.7 Week

- Weeks run **Monday to Sunday**.
- The Sunday 22:00 report shows Sunday as 进行中 (in progress) if it isn't complete yet. The report page always shows live data, so it updates if you finish or record reasons later.
- The week list starts at the week of the first goal's start date.

### 3.8 Words of wisdom (卢台长开示)

- **When the app opens** (a cold start, or returning after it was in the background for more than 30 minutes): a sheet slides up from the bottom of the calendar page with a **random** quote. It's never the same quote as the last one shown.
- **Dismiss:** swipe the sheet away.
- **Reopen:** the **📿 开示** button in the calendar header.
- **More quotes:** the sheet has a **换一句** (another one) button.
- **Content:** supplied by the user, Mandarin first, with translated copies later. Placeholder text ships until then.

### 3.9 Lunar calendar and special dates

- Every calendar cell shows the lunar day under the solar date.
- The first day of a lunar month shows the month name, for example 冬月.
- **初一 and 十五** are shown in red with a tinted cell.
- **Special dates:** a user-supplied list, highlighted the same way, with a label. Empty until supplied.
- The calendar footer shows the next 初一.
- Lunar dates come from Android's built-in `android.icu.util.ChineseCalendar`.

### 3.10 Export and import (Stage 3)

- **Export** (设置 → 导出数据) writes one JSON file through Android's "save file" screen (Storage Access Framework). You choose where it goes, for example Downloads, or Google Drive if its app is installed. Our app needs no permission and no network access for this.
- The file holds a `formatVersion`, every table (§6.1) and the settings (§6.2). Reasons and notes are included from the start, even while empty, so the later stages that fill them don't change the format. It's read and written with Android's built-in `org.json`.
- **Import** (设置 → 导入数据): pick a file, see a summary of what's in it (number of goals, number of days with records, the date range), then confirm 将替换当前全部数据 ("this replaces all current data"). Everything is replaced in **one database transaction**, then alarms are re-armed.
- A broken file, or one with a newer `formatVersion` than the app knows, is refused with a message, and nothing changes.

### 3.11 Long-term goals (Stage 4, discovery first after v1)

Recorded here so it isn't lost. It gets its own spec, the first thing written after v1.

- A **long-term goal** has a practice type, a name, a **total** (for example 49 张) and an optional **target date**.
- **Pace:**
  - **Daily:** a fixed amount each day (for example 2 张). With a target date, the app can suggest the amount.
  - **Weekly:** the app works out how many are needed per week from what's left and the weeks remaining, and recalculates as you fall behind or get ahead.
- The day screen gets a second section, **长期功课**, under the daily goals, showing today's or this week's quota and progress toward the total (for example 18 / 49).
- **Open questions for its spec:**
  - Does falling behind take away the day's 🪷?
  - Does an amount logged for a long-term goal also count toward a daily goal of the same type?
  - What happens when the target date passes before the total is reached?
  - Does it show on the calendar and in the weekly report?
- Nothing in Stages 0–3 blocks it. It adds new tables through a tested migration, and a new export `formatVersion`.

## 4. Screens

**Bottom tabs:** 日历 / 周报 / 功课 / 设置 (calendar, weekly report, goals, settings).

**Visual style:**
- Theme **暖金 · 金莲 (warm gold, golden lotus)**: a light cream background, white cards, clear marigold gold accents, and a drawn lotus with two-tone pink petals on a green leaf. The full design system is in §4.7.
- **The lotus is always drawn** (`LotusIcon`), never the 🪷 emoji, which HyperOS draws in its own style and doesn't follow dark mode. 🪷 in this spec means that drawing.
- A **dark version follows the phone's setting** by default. 外观 in 设置 can pin the app to light or dark instead. It's applied through Android's per-app dark mode (`UiModeManager.setApplicationNightMode`), so the window background and splash screen switch with the screens.
- Full dates are always written with the weekday, for example **12月4日（星期五）**.

### 4.1 日历 (Calendar), the home screen

- A month grid of square cells, Monday first, with ‹ › to change months. It opens on the current month with today outlined.
- Each cell shows:
  - the solar date
  - the lunar label
  - the status mark (🪷, grey dot, red dot, or "x/y" for today). Until Stage 5 every missed day has a grey dot; Stage 5 splits it into grey (reason recorded) and red (no reason yet).
- The header shows the streak (连续 N 天 🪷) and the 📿 开示 button.
- The footer shows 本月圆满 N 天 and the next 初一.
- Tapping a date opens its day screen. Future dates can't be tapped.

### 4.2 Day screen

- **Opens inside the 日历 tab**, so the tab bar stays and 日历 stays selected. ‹ › moves one day at a time, never past today. "‹ 日历" at the top left, tapping the 日历 tab again, or Back returns to the month. ✎ at the top right opens edit mode (§3.2).
- **Title:** ‹ 12月6日（星期日） ›, with the lunar date underneath.
- **Progress ring:** shows "met / total" and turns into the gold lotus when complete (§4.7).
- **Finishing today plays a gold sparkle** (agreed 2026-12-14), under a second: the full ring flashes, gold sparks burst out from it, and the gold lotus fades in where it was. It plays only when today goes from in progress to a lotus while the screen is open (the last tick, the last typed count, 保存 in edit mode, or saving a quick edit). Opening a finished day, or completing a past day, shows the lotus without it. No vibration. With Android's "remove animations" setting on, the lotus just appears.
- **Goals:** compact rows grouped by type. Each row has the name, the count "/ target unit" and a checkbox. In edit mode the count is a number box; double-tapping one count opens a box on that row only (quick edit, §3.2).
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
- **Reorder:** drag a goal by its handle (≡, at the right of the row) to move it up or down within its type. It can't move to another type. The new order is saved when you let go. Screen readers get 上移 and 下移 actions on the handle instead.
- **Add or edit sheet:** type (a picker over the fixed types, only when adding), name, daily target, with the unit shown from the type.
  - The name is required, trimmed, and at most 20 characters. Two goals may share a name.
  - The target is a whole number from 1 to 99,999.
- **Delete:** asks for confirmation (以往记录会保留，但无法恢复此功课, "past records are kept, but this goal can't be restored").

### 4.5 设置 (Settings)

- 提醒 (reminders):
  - 每日提醒, an on/off switch (on). Agreed 2026-12-14: without it, the only way to stop reminders would be blocking notifications in Android, which would leave the notifications-off banner showing for good.
  - 第一次提醒, the first reminder time (08:00): any minute of the day, from a clock-face time picker.
  - 间隔, the interval: whole hours from 1 to 12 (4 h), with − and + buttons. A line underneath lists the day's times, for example 今天：08:00 · 12:00 · 16:00 · 20:00. Reminders repeat at that interval until before midnight.
  - The time and interval are greyed out while 每日提醒 is off.
- 外观 (appearance): 跟随系统 / 浅色 / 深色, starting on 跟随系统
- Weekly report time (Sunday, 22:00), from Stage 6
- 原因管理 (manage reasons): add, rename, remove (hide), from Stage 5
- 语言 (language): left out until a second language exists (agreed 2026-12-14). With only Mandarin, Android's *App languages* page would offer a single choice. When a language is added, this becomes a link to that page.
- 让提醒准时到达: shortcuts to the notification settings and the HyperOS 自启动 and 省电策略 pages. The HyperOS pages are opened by name; if one can't be opened, the app's standard Android info page opens instead.
- A banner when 每日提醒 is on but Android is blocking the reminders (the app's notifications or its 每日提醒 channel), with 去开启 to fix it. It's checked again each time 设置 comes back into view.
- 导出数据 and 导入数据 (Stage 3)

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

**Layer 1: primitives.** These are private to `theme/`. Each is named by hue and step, and a lower number is lighter.

| Family | Steps |
|---|---|
| neutral | white `#FFFFFF` |
| cream | 50 `#FFFBF0` · 100 `#FBF3E3` |
| sand | 200 `#F0E4C8` · 300 `#C2B69E` |
| stone | 500 `#857A66` · 700 `#6B5D45` |
| umber | 800 `#44382A` · 900 `#2A2113` · 950 `#1C1710` |
| gold | 100 `#FCEFC9` · 300 `#F5CD72` · 400 `#F2BE4A` · 500 `#E0A526` · 700 `#B57C0C` · 800 `#8A5A00` · 900 `#4A3A18` |
| lotus | 100 `#FBC4D1` · 200 `#F8AEC0` · 300 `#F59AB0` · 400 `#EC7F99` · 500 `#E36D8A` |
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
| `lotusPetal` | Lotus back petals (day complete) | lotus/500 | lotus/300 |
| `lotusPetalMid` | Lotus middle petals | lotus/400 | lotus/200 |
| `lotusPetalFront` | Lotus centre petal | lotus/300 | lotus/100 |
| `goldLotusBase` | The day screen's gold lotus, at the base of each petal | gold/700 | gold/500 |
| `goldLotusTip` | The gold lotus, at each petal's tip | gold/400 | gold/300 |
| `lotusLeaf` | Lotus leaf (day complete) | leaf/600 | leaf/300 |
| `statusRecorded` | Grey dot (reason recorded), empty checkbox | stone/500 | stone/500 |
| `statusMissing` | Red dot (no reason yet) | red/700 | red/300 |
| `specialDate` | 初一, 十五 and special-date text | red/700 | red/300 |
| `specialDateContainer` | 初一, 十五 and special-date cell background | red/100 | red/900 |
| `warning` | Warning text, such as the notifications-off banner in 设置 | red/700 | red/300 |
| `warningContainer` | Warning banner background | red/100 | red/900 |

- **The lotus** (agreed 2026-12-14) is five identical rounded petals fanned from the leaf, none taller than the rest, in three pinks: the back pair deepest, the centre lightest. The back petals meet 3:1 on `surface`; the lighter ones sit in front of them, so they don't need to. The calendar and the streak line use this pink lotus. **The day screen's lotus is gold** (`LotusStyle.GOLD`), as the reward for finishing: each petal shades from `goldLotusBase` at the leaf to `goldLotusTip`; the base meets 3:1. It stays gold whenever a complete day is opened.
- **The app icon** (agreed 2026-12-18, changed 2026-12-19 from gold to pink) is the pink lotus on cream: `LotusIcon`'s pink style, as on the calendar (back petals lotus/500, middle lotus/400, centre lotus/300) with leaf/600, on a cream/50 background. It's an adaptive icon, with the lotus inside the 66 dp safe zone so it survives any mask. Launchers can't read `AppTheme`, so its colours are the light-mode values, fixed in dark mode too. Its **monochrome layer** (for themed icons) is the same lotus as one shape, with the gaps between the petals cut out, since cream outlines would vanish in a single colour.
- `statusMissing`, `specialDate` and `warning` share a value today but are separate tokens, so each can change alone.
- **Gold is never used for text.** `accent` on `background` is under 3:1, so gold-coloured text uses `accentText`. Text on an `accent` fill uses `onAccent`, not white.
- **Contrast:** body text reaches at least 4.5:1, and marks and control borders at least 3:1, in both light and dark. **One accepted exception:** in light mode, `accent` (gold/500) is about 2.2:1 on `surface` and `background`. It is kept for the 暖金 look, because every gold mark comes with something that carries its meaning: the progress ring with its "met / total" figure, today's outline with the x/y figure in the cell, and a ticked checkbox with its `onAccent` tick (7:1). Gold must never be the only sign of a state.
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
- **Minimum Android version:** API 33 (Android 13). **Target SDK:** 36. **Compile SDK:** 37.2, because current AndroidX libraries need 37.1 or later to build. The compile SDK only decides which APIs the code can call; the target SDK decides runtime behaviour.
- **APK:** arm64 only, R8 code shrinking. The target size is about 3–5 MB.
- **Package name:** `dev.practicejournal`

### 5.1 Libraries

This is the full list. Adding any other library needs the user's OK. Versions are pinned in `gradle/libs.versions.toml`.

| Purpose | Library | In the APK? |
|---|---|---|
| UI | Compose BOM, Material 3, `activity-compose` | yes |
| ViewModels | `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` | yes |
| Screen navigation | Navigation Compose | yes |
| Database | Room (with KSP) | yes |
| Settings | DataStore Preferences | yes |
| Tests | JUnit, `kotlinx-coroutines-test`, Robolectric, Compose UI test | no, test only |

JSON for export and import uses Android's built-in `org.json`. There's no AppCompat and no dependency-injection framework.

### 5.2 Modules

Two Gradle modules. Each folder name matches its Gradle path.

```
practice-journal/
  app/   (:app)    everything you see
  core/  (:core)   everything behind the screen: data, rules, repositories
```

- `app` depends on `core`, and never the other way round.
- **Both modules are organised by feature.** In `app` a feature is a screen (calendar, day, goals). In `core` a feature is an area of data (goals, days, reasons), because several screens share the same data.
- **Inside a `core` feature, the layers are folders:** `model/`, `rules/` and `data/`, next to the feature's repository.
- In `core`, only the **repositories** and `model/` are public. `rules/` and `data/` are `internal`, so the compiler stops screens from reaching the database or the rule functions directly. Kotlin's `internal` is per module, which is why the module line stays even though folders are by feature.

### 5.3 Core (`:core`)

```
core/src/main/kotlin/dev/practicejournal/core/
  goals/
    GoalsRepository.kt
    model/         Goal, PracticeType
    rules/         target lookup, deletion date
    data/          goal, goal_name and goal_target entities and DAO
  days/
    DaysRepository.kt
    model/         DayView, MonthView
    rules/         day status, streak, catch-up list
    data/          day and count entities and DAO
  weeks/
    WeeksRepository.kt
    model/         WeekSummary
    rules/         week summary
  reasons/
    ReasonsRepository.kt
    model/         Reason
    data/          reason entities and DAO
  settings/
    SettingsRepository.kt
    model/         Settings
    data/          DataStore settings
  reminders/
    RemindersRepository.kt
    model/         ReminderPlan, Progress
    rules/         reminder times for a day, the next reminder
  lunar/
    model/         LunarDate, SpecialDate
    data/          lunar dates (android.icu), the special-dates list
  backup/          export and import (Stage 3), used by SettingsRepository
  database/        the one Room database and its migrations, shared by every feature;
                   PracticeDatabase is its only public class, which AppContainer opens
  Today.kt         today: Flow<LocalDate>, emits again at 00:00, built on java.time.Clock
```

- **A feature folder holds only what that feature owns.** Features may use each other inside `core`: a rule can call another feature's rule or read its `model/`, and a repository can read another feature's DAO. `rules/` never reaches into `data/`.
- **A folder appears only when it has a file.** `weeks/` has no `data/` because it reads the days and reasons tables.
- **The repositories are the "server".** Each one loads rows from `data/` folders, passes them to `rules/`, and returns `model/` objects. Reads are `Flow`s, so screens update by themselves when data changes.
- **`core` carries codes and numbers, never display text.** `PracticeType.NIANJING`, a lunar date as (month, day, leap), and special dates as codes are all turned into text by `app`.
- **Today's date** comes from a `java.time.Clock` passed into the repositories, so tests can fix it.

| Repository | Reads | Writes |
|---|---|---|
| `GoalsRepository` | active goals, grouped by type in the chosen order | add, edit name and target (from today, or tomorrow once today's target is met), delete (§3.1), reorder within a type |
| `DaysRepository` | `day(date)`: due goals with target, count and done, plus status, reasons and note. `month(yearMonth)`: each day's status, lunar date and special-date code, plus the month's lotus count and the next 初一. The streak. Missed days with no reason (catch-up). | set a count, save several counts at once (edit mode), tick, save a day's reasons and note |
| `WeeksRepository` | the list of weeks, and one week's summary | none |
| `ReasonsRepository` | visible reasons, all reasons | add, rename, hide, seed the defaults on first run (labels passed in from `app`'s strings) |
| `SettingsRepository` | settings | update a setting; export and import (Stage 3) |
| `RemindersRepository` | the plan the next reminder depends on (settings, today, whether today is still open); the next reminder's moment; today's x/y while in progress | none |

### 5.4 App (`:app`)

```
app/src/main/kotlin/dev/practicejournal/
  MainActivity.kt
  AppContainer.kt  creates the database and the repositories, nothing else
  calendar/        CalendarScreen + CalendarViewModel, and the calendar's own components
  day/             DayScreen + DayViewModel, ProgressRing, CountRow
  weekly/          WeeklyListScreen, WeeklyDetailScreen + ViewModels
  goals/           GoalsScreen, GoalEditSheet + GoalsViewModel
  settings/        SettingsScreen, ReasonsEditScreen + ViewModels
  catchup/         MissedDaysSheet + its ViewModel
  wisdom/          WisdomSheet
  notify/          alarm scheduling, boot/update/time-change receivers, notification building
  navigation/      bottom tabs + routes (Navigation Compose)
  components/      components used by two or more features: LotusIcon, ReasonChips, DateTitle, LunarLabel
  theme/           Palette.kt (private primitives), Color.kt (AppColors role tokens, light + dark),
                   Type.kt, Shape.kt, Spacing.kt, AppTheme (see §4.7)
app/src/main/res/
  values/          Mandarin (base language): strings_*.xml per feature, content_*.xml
  values-night/    dark window and splash background only (screen colours come from AppColors)
  drawable/        lotus and other icons
  mipmap-anydpi/   ic_launcher.xml, the adaptive app icon (see §4.7)
  xml/             locales_config.xml
```

- **A component lives in the one feature that uses it.** It moves to `components/` when a second feature needs it.
- **The flow for each screen:** Screen → ViewModel → repository. The ViewModel exposes one immutable UI-state object, and the screen only draws that state and calls the ViewModel's action functions.
- **Notifications:** *when* reminders fire is a rule in `core`'s `reminders/rules/`. `app/notify/` asks the repositories for those times and today's progress, sets the alarms and builds the notifications.
- **Theme tokens:** screens and components read colours, type and shapes only through `AppTheme` (`AppTheme.colors.lotusPetal`, `MaterialTheme.colorScheme.primary`). No hex values and no primitives outside `theme/`. Dark mode swaps the `AppColors` instance by `isSystemInDarkTheme()`.

### 5.5 Translation layer

- **No hardcoded UI text.** Every user-visible string comes from `stringResource(R.string.…)`, `pluralStringResource` or `Context.getString`. That includes notifications and default seed data.
- **One file per feature**, in `app/src/main/res/values/`:
  - `strings_common.xml`
  - `strings_calendar.xml` (including the lunar month and day names as string arrays)
  - `strings_day.xml`
  - `strings_weekly.xml`
  - `strings_goals.xml`
  - `strings_settings.xml`
  - `strings_notifications.xml`
  - `strings_practice.xml`
  - `content_wisdom.xml` (quotes, as a string array)
  - `content_special_dates.xml` (special-date labels, keyed by code: `special_<code>`)
- **Keys are prefixed with their feature,** for example `calendar_streak` or `day_missed`.
- **Placeholders** are positional (`%1$d`).
- **Plurals** use `<plurals>`.
- **`values/` is Mandarin** and is the fallback. Other languages are added as `values-<lang>/` copies.
- **Language switching**, once there's a second language, uses Android's per-app language support: `locales_config.xml` lists the languages, and 设置 → 语言 links to the system's *App languages* page (§4.5).
- **Dates and lunar labels** are formatted from string patterns, for example `common_date_with_weekday` = `%1$d月%2$d日（%3$s）`, so they follow the language too.
- **Seed reasons** are read from string resources on first run, passed to `ReasonsRepository`, and then stored as user data.
- **Guard:** Android Lint `MissingTranslation` and `ExtraTranslation` are set to *error*. "No string literals in the UI" is a review rule.

## 6. Data model

### 6.1 Room tables

Dates are stored as ISO text (`2026-12-09`), which is readable and sorts correctly.

| Table | Columns | Primary key | Notes |
|---|---|---|---|
| `goal` | `id`, `practiceType` (code), `startDate`, `deletedDate?`, `sortOrder` | `id` | A non-null `deletedDate` means the goal is deleted from that date on (§3.1). `sortOrder` places the goal within its type; a new goal goes last. `practiceType` is `nianjing`, `xiaofangzi` or `baihua`; these codes never change, because exports store them. |
| `goal_target` | `goalId`, `effectiveFrom`, `target` | (`goalId`, `effectiveFrom`) | Target history. The target on date d is the latest row with `effectiveFrom ≤ d`. |
| `goal_name` | `goalId`, `effectiveFrom`, `name` | (`goalId`, `effectiveFrom`) | Name history, read like the targets. Added in schema version 3; the migration gave each goal its name from its start date. |
| `goal_count` | `goalId`, `date`, `count` | (`goalId`, `date`) | One row per goal per day, created on first entry. A missing row means 0. |
| `reason` | `id`, `label`, `hidden` | `id` | The editable list. `hidden` removes it from the picker. |
| `day_reason` | `date`, `reasonId`, `label` | (`date`, `reasonId`) | One row per reason picked for a day. The label is a snapshot taken when picked. |
| `day_note` | `date`, `note` | `date` | At most one note per day. |

- **All six tables exist from Stage 1.** The first migration (version 1 → 2) adds the goals' sort order for reordering.
- **The data is never thrown away:** Room exports its schema into the repo (`core/schemas/`), destructive migrations are never allowed, and every schema change ships with a migration and a migration test.

### 6.2 Settings (DataStore)

| Setting | Default |
|---|---|
| `remindersOn` | on (每日提醒) |
| `firstReminder` | 08:00, stored as minutes after midnight |
| `reminderIntervalHours` | 4, whole hours from 1 to 12 |
| `theme` | `system` (or `light`, `dark`); an unknown code reads as `system` |
| `guideSeen` | false, until the first-run reminder guide has been shown |
| `weeklyReportTime` | 22:00 (always Sunday) |
| `seededDefaults` | flag |
| `lastWisdomIndex` | optional, so the same quote isn't shown twice in a row |

### 6.3 Derived values (calculated, never stored)

- **Goals due on date d:** `startDate ≤ d` and (`deletedDate` is null or `d < deletedDate`), each with its name and target from their histories.
- **Goal done:** `count ≥ target`. A missing row means a count of 0.
- **DayStatus, Streak, WeekSummary, catch-up list, reminder times:** worked out in the `rules/` folders of `core` from the above.

## 7. Error handling and edge cases

- **Time and timezone:** dates are `LocalDate` in the phone's timezone. "Today" comes from `Today.kt`, built on a `java.time.Clock`, so tests can fix it.
- **Today crosses midnight while the app is open:** the screens recompute, and the old today becomes a past day.
- **Unticking a goal:** the count goes to 0, even from above the target. Ticking again gives the target, not the old count.
- **Invalid counts:** counts can't be negative. A count above the target is allowed and still counts as done.
- **A day with no due goals:** neutral, with no prompt.
- **Notifications disabled:** show a banner in 设置 with a link to the system settings.
- **Content not yet supplied:** placeholder quotes and an empty special-dates list.
- **Import:** a broken file or a newer `formatVersion` is refused with a message, and nothing changes. A failed import rolls back completely.

## 8. Testing

- **`rules/` in `core`:** JVM unit tests, written test-first, most of the test suite. They cover:
  - day status
  - streaks, including midnight and editing a past day into a lotus
  - target and name history, and the day an edit takes effect
  - the deletion date
  - week boundaries and summaries
  - grouping reasons by label
  - reminder times for a day
  - the count↔tick rules
- **Repositories:** tested against a real in-memory Room database through Robolectric, with a fixed clock. These run in plain `./gradlew test`, with no phone or emulator.
- **Export and import (Stage 3):** a round-trip test checks that importing an export gives back exactly the same data.
- **Migrations:** from the first schema change on, every migration gets a test.
- **Translation:** Lint `MissingTranslation` and `ExtraTranslation` as errors.
- **UI:** a few Compose tests for count↔checkbox sync, the catch-up sheet, and turning the progress ring into a lotus.
- **Manual:** each stage's "done when" (§10) is checked on the Redmi, including notifications with HyperOS restrictions.
- `./gradlew test lint` must pass before every commit.

## 9. Build and distribution

- **Mac setup:**
  - Homebrew JDK 17 and the Android command-line tools (SDK platform 37.2, build-tools)
  - A pinned Gradle wrapper
- **Commands:**
  - `./gradlew test` runs all tests. `./gradlew :core:test` runs only the core tests.
  - `./gradlew lint` runs Android Lint.
  - `./gradlew assembleRelease` builds a signed arm64 APK.
- **Signing:** a local keystore kept outside git, created in Stage 0. Its path and passwords come from `~/.gradle/gradle.properties`.
- **Install:** copy the APK to the phone (USB, Google Drive or similar) and tap to install. Allow "install unknown apps" for the source app. Each new APK installs over the old one and keeps the data.
- **Versions:** semantic versioning, with `versionCode` = MAJOR×10000 + MINOR×100 + PATCH. A release goes out whenever there is something worth having on the phone, and may mix fixes, improvements and new features; its number follows the biggest change in it (rules in `CLAUDE.md`). Stages aren't tied to version numbers; finishing one is a minor release. Agreed 2026-12-15: the major version goes up only for a breaking change, so v1 (Stage 3) is 0.3.0, not 1.0.0. Every release is recorded in `CHANGELOG.md`.

## 10. Release stages

Each stage ends with a signed APK that installs over the previous one, and releases can also go out between stages (§9). The versions shown are the ones already released, plus 0.3.0 for v1, which Stage 3 completes. The order was agreed on 2026-12-14: the core (Stages 2–3) first, then the extras. A stage is finished when its "done when" holds on the Redmi.

| Stage | Version | What it adds | Done when |
|---|---|---|---|
| **0. Setup** | 0.0.1 | Toolchain, Gradle project with `:app` and `:core`, the 暖金 theme, the release keystore, an empty app with the 4 tabs | A signed APK installs on the Redmi and opens. |
| **1. Daily loop** | 0.1.0 | 功课 (add, edit, delete goals); the day screen (number box ↔ checkbox, the untick dialog, the progress ring turning into the drawn lotus); 日历 with 🪷, today's x/y and a plain dot for missed days, plus the streak and 本月圆满 N 天. All six tables (§6.1). | It can replace paper for daily use. |
| *(between 1 and 2)* | 0.2.0 | Reordering goals within each type, by a drag handle in 功课 (§4.4). The day screen uses the same order. | Goals stay in the chosen order after a restart. |
| **2. Reminders** | 0.2.0 | 设置 (first reminder time, interval, the theme choice, notification and HyperOS shortcuts, the notifications-off banner); reminder notifications that stop once the day is complete; the first-run permission and HyperOS guide; re-arming after reboot, update, time change and settings change | Reminders arrive through a full day on the Redmi, including after a restart. |
| **3. Export and import** | 0.3.0 | §3.10; the app icon; the security review; a dark-mode check of every screen | An export from the phone imports back exactly, a broken file is refused, and the review's findings are fixed. v1 is complete. |
| **4. Long-term goals** | — | §3.11. Discovery first: its own spec, which decides when it's built | Defined in that spec. |
| **5. Reasons** | — | Reason chips and note on missed days; red and grey dots; the catch-up sheet (on open and from the morning reminder); 原因管理 | Missed days get their reasons recorded. |
| **6. Weekly report** | — | 周报 list and detail; the Sunday notification and its time setting | The Sunday report arrives and matches the calendar. |
| **7. Lunar and wisdom** | — | Lunar labels, 初一 and 十五 highlights, the next 初一, special-date support (empty list), the 开示 sheet with placeholder quotes, 📿 and 换一句 | Lunar dates match a printed calendar, and 📿 shows a quote. |

## 11. Content to be supplied

| Content | Format | Status |
|---|---|---|
| Words of wisdom (卢台长开示) | A list of quotes, Mandarin first | Placeholders until supplied |
| Special dates | Lunar month/day (or solar date) + label | Empty until supplied |
| Translations of UI, quotes and special dates | `values-<lang>/` copies | Later |
