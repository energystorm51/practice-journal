# Changelog

All notable changes to 功课本 are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the app uses [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Versioning

A release goes out whenever there is something worth having on the phone, and may mix fixes, improvements and new features. Its number follows the biggest change in it:

- **MAJOR** goes up when something that worked stops working or changes meaning: an old export can't be imported, a core rule (lotus, streak, week) changes how past days read, or a feature is removed.
- **MINOR** goes up when the release adds something new to use, such as a new screen, setting or notification, or finishes a stage (spec §10). Existing data and exports keep working.
- **PATCH** goes up when the release only fixes or improves what's already there: bugs, wording, layout, or how an existing screen behaves.

Each release lists the commits that changed what you see or use in the app, as `Commit message (hash link)`, under Added, Changed, Fixed or Removed. Tests, refactors, docs, build setup and release commits are left out. The list is written when the release is made, from `git log`, because a commit can't link to its own hash.

Stages aren't tied to version numbers. Finishing one is a minor release, including Stage 3, which completes v1 (reminders, then export and import) as 0.3.0. The major version goes up only for a breaking change, never just to mark a milestone.

## [Unreleased]

## [0.2.1] - 2026-12-19

### Added

- Add a gold lotus app icon, with a themed-icon layer ([e4aed43](https://github.com/energystorm51/practice-journal/commit/e4aed43f57abeb589b555f3375a8df96d5303184))
- Double-tap a count on the day screen to edit just that one ([de20d5a](https://github.com/energystorm51/practice-journal/commit/de20d5ad00f9f825477e6ceb0eddf5546470e152))

### Changed

- Apply a goal edit from tomorrow once today's target is met, and keep old names on past days ([9c23c23](https://github.com/energystorm51/practice-journal/commit/9c23c234e66c1f24a1e64085837dfa1c331b72d1))

## [0.2.0] - 2026-12-15

### Added

- Reorder goals by dragging in 功课 ([42b24ff](https://github.com/energystorm51/practice-journal/commit/42b24ff31a897b9e5f7e1a8e3c66d4d5eb64cc16))
- Choose light, dark or the phone's setting in 设置 ([f7b772d](https://github.com/energystorm51/practice-journal/commit/f7b772dbf399ae79c021c49e2fa413168e949511))
- Set the reminder time and interval in 设置 ([af58530](https://github.com/energystorm51/practice-journal/commit/af5853051fb5823087d4089108729a0086ec3040))
- Remind until the day is complete ([72efdd3](https://github.com/energystorm51/practice-journal/commit/72efdd35a3793dba8fa2d830f20cd8f3949b2667))
- Set the reminder again after a restart, an update or a time change ([55d5425](https://github.com/energystorm51/practice-journal/commit/55d5425551bfb7147ed4645b6b9ee9b72e63f59d))
- Move to the new date when the phone's time changes ([75dd176](https://github.com/energystorm51/practice-journal/commit/75dd176a02ea7e09f33050ab873e38941400eb50))
- Show when notifications are off, with shortcuts to fix it ([ce4ae36](https://github.com/energystorm51/practice-journal/commit/ce4ae36efa0270e0ac674be5f779423146bfa755))
- Guide reminders through the first run ([64f0d2f](https://github.com/energystorm51/practice-journal/commit/64f0d2ffd154c77197afadb2f3c37a2891819ff1))
- Celebrate finishing the day with a gold sparkle ([e840b9c](https://github.com/energystorm51/practice-journal/commit/e840b9c72f0a2b5245ae45608bd58bd83e4c097d))

### Changed

- Draw the lotus as an even fan of two-tone petals ([befc087](https://github.com/energystorm51/practice-journal/commit/befc08789321e8dc2f937fc29da19f1ef6be76fc))
- Show a gold lotus on the day screen ([8af489d](https://github.com/energystorm51/practice-journal/commit/8af489d8f6a4c15c281886b5c13148792410a89d))

## [0.1.2] - 2026-12-14

### Changed

- Change counts only in an edit mode ([bbfe345](https://github.com/energystorm51/practice-journal/commit/bbfe34503a5c8e6e6bc8c0614d084d35fdc78de9))
- Use the compact count box in the untick dialog ([72fb638](https://github.com/energystorm51/practice-journal/commit/72fb63837d1c31ab10d735a7999589e86952967c))

## [0.1.1] - 2026-12-13

### Fixed

- Make the calendar's date cells square ([3c08641](https://github.com/energystorm51/practice-journal/commit/3c086418c3b4bd162161483e58868825a1a20fa3))
- Add a way back to the month from a day ([3e5060c](https://github.com/energystorm51/practice-journal/commit/3e5060ccc2e5e2ca7f17b2ed6d53545aa552475b))
- Shrink the number box and let go of it on tap or Done ([8b7c3e5](https://github.com/energystorm51/practice-journal/commit/8b7c3e5d2c352f599445b6f2f3b9fc7e664a6c65))

## [0.1.0] - 2026-12-13

### Added

- Add, edit and delete goals in 功课 ([0ab5b13](https://github.com/energystorm51/practice-journal/commit/0ab5b139ae8313307f039644f1a3fa2bfe136362))
- Record each goal's count on the day screen ([1b1d8e4](https://github.com/energystorm51/practice-journal/commit/1b1d8e4210238798f65e463f50b80203e80d1fed))
- Replace the whole count when typing in the number box ([7e61b56](https://github.com/energystorm51/practice-journal/commit/7e61b5677739d7164d72b5bc7230e93052a27ea6))
- Draw the lotus in the theme's colours ([aaa5d97](https://github.com/energystorm51/practice-journal/commit/aaa5d97f46faffc05768009addf00b2f1971c520))
- Show the month in 日历 ([caf85ce](https://github.com/energystorm51/practice-journal/commit/caf85ce4479d85c114e417e8abf923cc4cc5ac93))

## [0.0.1] - 2026-12-12

### Added

- Set up the Gradle build with an empty app ([c5eb7fd](https://github.com/energystorm51/practice-journal/commit/c5eb7fda7a090b0996945742d839bc0a17d424ff))
- Open the app in the 暖金 theme ([cdf98d9](https://github.com/energystorm51/practice-journal/commit/cdf98d9845afe7464772eab4a1d8daaedc76a9cc))
- Add the four bottom tabs ([1c073a8](https://github.com/energystorm51/practice-journal/commit/1c073a8468d2e88695f2cf2e66db031453a83cb5))
- Keep the selected tab label out of gold ([1324d06](https://github.com/energystorm51/practice-journal/commit/1324d066e1a3a2b8311237346ff70034a79044be))
