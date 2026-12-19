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

The app is built and installed in stages, each one a working APK (spec §10). Stages 0, 1 and 2 are done: the daily loop and reminders are in use (0.2.1). Next is Stage 3, export and import, which completes v1 as 0.3.0.

0. Setup · 1. Daily loop · 2. Reminders · 3. Export and import (0.3.0, completes v1: the core) · 4. Long-term goals (discovery first) · 5. Reasons · 6. Weekly report · 7. Lunar and wisdom

Goal reordering went out between Stages 1 and 2, in 0.2.0.

Versions follow [semantic versioning](https://semver.org/). A release can bundle fixes, improvements and new features, and goes out whenever it's worth installing. Its number follows the biggest change in it, and finishing a stage is a minor release. The major version goes up only for a breaking change. What changed in each release is in [`CHANGELOG.md`](CHANGELOG.md).

## One-time Mac setup

```bash
brew install --cask temurin@17            # JDK 17
brew install --cask android-commandlinetools
export ANDROID_HOME="$HOME/Library/Android/sdk"   # add to ~/.zshrc
sdkmanager --sdk_root="$ANDROID_HOME" "platform-tools" "platforms;android-37.2" "build-tools;36.0.0"
```

## Build

```bash
./gradlew test             # unit tests
./gradlew lint             # Android Lint, including the translation checks
./gradlew assembleRelease  # signed APK → app/build/outputs/apk/release/
```

Release signing needs a keystore, created once, outside the repo:

```bash
mkdir -p ~/keys && keytool -genkeypair -v -keystore ~/keys/practice-journal.jks \
  -alias practice-journal -keyalg RSA -keysize 4096 -validity 36500
```

The build reads its settings from `~/.gradle/gradle.properties`, which is never committed. Without them, debug builds, tests and lint still work, and `assembleRelease` stops and names what's missing:

```properties
PJ_KEYSTORE=/Users/<you>/keys/practice-journal.jks
PJ_KEYSTORE_PASSWORD=…
PJ_KEY_ALIAS=practice-journal
PJ_KEY_PASSWORD=…
```

Keep the keystore safe. A new version of the app installs over the old one only if it's signed with the same key. If the key is lost, the old app has to be uninstalled before the new one can be installed, and uninstalling deletes all data on the phone.

## Try it on the Mac first (emulator)

The Android Emulator runs Android 16 (arm64, like the Redmi) in a virtual machine on the Mac. Docker can't do this on macOS. One-time setup:

```bash
sdkmanager --sdk_root="$ANDROID_HOME" "emulator" "cmdline-tools;latest" "system-images;android-36;google_apis;arm64-v8a"
echo no | "$ANDROID_HOME/cmdline-tools/latest/bin/avdmanager" create avd \
  -n practice-journal -k "system-images;android-36;google_apis;arm64-v8a" -d pixel_9_pro
```

Each time:

```bash
"$ANDROID_HOME/emulator/emulator" -avd practice-journal &   # opens a phone window
./gradlew installDebug                                       # build and install the app on it
adb shell cmd uimode night yes                               # dark mode (no to switch back)
```

The app is then in the emulator's app drawer as 功课本. The debug build is only for the emulator: the phone gets the signed release APK, and a debug build signed with a different key couldn't update it anyway. For the same reason, if the emulator has a release build on it, `adb uninstall dev.practicejournal` first (this deletes the emulator's app data), then `installDebug`. HyperOS's notification and battery limits can only be tested on the Redmi.

## Install on the phone

1. Copy the `.apk` to the phone, for example through Google Drive, email or a USB cable.
2. Tap the file to install it. If asked, allow the app you opened it from to "install unknown apps".

## One-time phone setup (Redmi / HyperOS)

HyperOS closes background apps aggressively. Without these settings, reminders may never arrive.

1. **Notifications:** allow them when the app asks on first run.
2. **自启动 (autostart):** Settings → Apps → 功课本 → turn **自启动** on.
3. **省电策略 (battery saver):** Settings → Apps → 功课本 → 省电策略 → **无限制** (no restrictions).
4. Optionally, lock the app in the recent-apps view (long-press its card → 🔒).

设置 inside the app has shortcuts to these pages.

## Adding content

| What | Where |
|---|---|
| Words of wisdom | `app/src/main/res/values/content_wisdom.xml` (Mandarin) |
| Special dates (labels) | `app/src/main/res/values/content_special_dates.xml`; the dates themselves go in `core/.../lunar/data/` |
| UI text | `app/src/main/res/values/strings_<feature>.xml` |
| Another language | Copy the files into `values-<lang>/` (for example `values-en/`) and translate them |

## Data and backup

All data is stored only on the phone. Uninstalling the app or resetting the phone erases it. Stage 3 adds export to a JSON file (save it to Downloads or Google Drive) and import from one.

## Working on this with Claude

See [`CLAUDE.md`](CLAUDE.md) for the project rules Claude follows.
