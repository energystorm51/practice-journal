# 功课本 · practice-journal

功课本 is a personal Android app for tracking daily recitation and practice homework (功课). It shows the days when every goal was met, and it records the reasons for the days that weren't.

- **Goals:** set daily goals by practice type, for example 念经 → 大悲咒 21 遍, 小房子 3 张, 白话佛法 1 篇.
- **Logging:** log counts each day. Each goal has a number box and a checkbox, kept in step.
- **Calendar:** a 🪷 lotus marks every day on which all goals were met. The calendar also shows lunar dates, with 初一, 十五 and special dates highlighted.
- **Missed days:** the app asks why. Pick one or more reasons, plus an optional note.
- **Reminders:** from 08:00, every 4 hours until before midnight (both adjustable), until the day's goals are done.
- **Weekly report:** every Sunday at 22:00, with lotus days out of 7, the reasons for missed days, and your streak.
- **Words of wisdom:** a random quote (卢台长开示) each time you open the app.

The app runs offline on a single phone, with no account and no network access. The UI is in Mandarin, and every string comes from translatable resource files.

The full design is in [`docs/superpowers/specs/2026-12-07-practice-journal-design.md`](docs/superpowers/specs/2026-12-07-practice-journal-design.md).

## Status

The design is approved, and the app hasn't been built yet. The build commands below will work once the Gradle project exists.

## One-time Mac setup

```bash
brew install --cask temurin@17            # JDK 17
brew install --cask android-commandlinetools
export ANDROID_HOME="$HOME/Library/Android/sdk"   # add to ~/.zshrc
sdkmanager --sdk_root="$ANDROID_HOME" "platform-tools" "platforms;android-36" "build-tools;36.0.0"
```

## Build

```bash
./gradlew test             # unit tests
./gradlew lint             # Android Lint, including the translation checks
./gradlew assembleRelease  # signed APK → frontend/build/outputs/apk/release/
```

Release signing reads its keystore settings from `~/.gradle/gradle.properties`, which is never committed:

```properties
PJ_KEYSTORE=/Users/<you>/keys/practice-journal.jks
PJ_KEYSTORE_PASSWORD=…
PJ_KEY_ALIAS=practice-journal
PJ_KEY_PASSWORD=…
```

Keep the keystore safe. A new version of the app installs over the old one only if it's signed with the same key. If the key is lost, the old app has to be uninstalled before the new one can be installed, and uninstalling deletes all data on the phone.

## Install on the phone

1. Copy the `.apk` to the phone, for example through Google Drive, email or a USB cable.
2. Tap the file to install it. If asked, allow the app you opened it from to "install unknown apps".

## One-time phone setup (Redmi / HyperOS)

HyperOS closes background apps aggressively. Without these settings, reminders may never arrive.

1. **Notifications:** allow them when the app asks on first run.
2. **闹钟和提醒 (alarms and reminders):** allow it when the app asks on first run. This makes reminders arrive on time.
3. **自启动 (autostart):** Settings → Apps → 功课本 → turn **自启动** on.
4. **省电策略 (battery saver):** Settings → Apps → 功课本 → 省电策略 → **无限制** (no restrictions).
5. Optionally, lock the app in the recent-apps view (long-press its card → 🔒).

设置 inside the app has shortcuts to these pages.

## Adding content

| What | Where |
|---|---|
| Words of wisdom | `backend/src/main/res/values/content_wisdom.xml` (Mandarin) |
| Special dates (labels) | `backend/src/main/res/values/content_special_dates.xml`; the dates themselves go in `backend/.../infrastructure/content/` |
| UI text | `frontend/src/main/res/values/strings_<feature>.xml` |
| Another language | Copy the files into `values-<lang>/` (for example `values-en/`) and translate them |

## Data and backup

All data is stored only on the phone. Uninstalling the app or resetting the phone erases it. Export and import to JSON, and Google account backup, are planned for after v1.

## Working on this with Claude

See [`CLAUDE.md`](CLAUDE.md) for the project rules Claude follows.
