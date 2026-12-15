# Changelog

All notable changes to 功课本 are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the app uses [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Versioning

A release goes out whenever there is something worth having on the phone, and may mix fixes, improvements and new features. Its number follows the biggest change in it:

- **MAJOR** goes up when something that worked stops working or changes meaning: an old export can't be imported, a core rule (lotus, streak, week) changes how past days read, or a feature is removed.
- **MINOR** goes up when the release adds something new to use, such as a new screen, setting or notification, or finishes a stage (spec §10). Existing data and exports keep working.
- **PATCH** goes up when the release only fixes or improves what's already there: bugs, wording, layout, or how an existing screen behaves.

Stages aren't tied to version numbers. Finishing one is a minor release, including Stage 3, which completes v1 (reminders, then export and import) as 0.3.0. The major version goes up only for a breaking change, never just to mark a milestone.

## [Unreleased]

## [0.2.0] - 2026-12-15

### Changed

- The lotus is redrawn: five even, rounded petals in two-tone pink, without the tall centre petal.
- A finished day's lotus on the day screen is now gold.

### Added

- Finishing today's last goal on the day screen plays a short gold sparkle as the ring turns into the lotus.
- Goals in 功课 can be put in any order within their type: drag a goal by the ≡ handle on its right. Each day lists them in the same order.
- 设置 can switch the app between light, dark and the phone's own setting (外观).
- 设置 has the daily reminder: on or off, the first time, and how many hours apart, with the day's times listed underneath.
- A reminder comes at your set times until every goal for the day is done, and tapping it opens today.
- 设置 warns when notifications are off, and links to 自启动 and 省电策略 so HyperOS doesn't stop reminders.
- The first time it opens, the app walks you through allowing reminders.

## [0.1.2] - 2026-12-14

### Changed

- Counts on a day can no longer be changed by a stray tap. Tap ✎ at the top right to edit them, then 保存 to keep the changes or 取消 to drop them. Leaving with unsaved changes asks 放弃修改？ first. Ticking a goal still takes one tap.
- The 实际完成多少？ box, shown when you untick a goal, is now small and centred with "/ 21 遍" beside it, like the boxes on a day. The keyboard's Done key saves.

## [0.1.1] - 2026-12-13

### Fixed

- 日历's date cells are square instead of tall and narrow.
- A day opened from 日历 now has a "‹ 日历" link back to the month, and tapping the 日历 tab again also returns to the month.
- The number box on a day is smaller. Tapping elsewhere or pressing Done lets go of it, and its cursor no longer lingers when you leave the screen.

## [0.1.0] - 2026-12-13

### Added

- Add, edit and delete your daily goals in 功课. A new goal or a new target counts from today, and deleting a goal keeps its past records.
- Record each day's count for every goal, by typing it or ticking the box. The ring fills as goals are met and turns into the lotus when they all are.
- 日历 shows each day's mark: the lotus for a complete day, today's x/y and a dot for a missed day, with your streak (连续 N 天) and 本月圆满 N 天. Tap today or any past day to open it.

## [0.0.1] - 2026-12-12

### Added

- 功课本 installs on the phone and opens, as an empty app.
- The app opens in the 暖金 colours, and switches to dark colours when the phone is in dark mode.
- Four tabs along the bottom: 日历, 周报, 功课 and 设置. Each one is empty for now.
