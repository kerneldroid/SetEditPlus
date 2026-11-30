# AGENTS.md

Engineering guidance for contributors and coding agents working on SetEditPlus.

## Scope and workflow

- Keep changes focused on the Android settings editor and the requested behavior. Avoid unrelated refactors, dependency upgrades, and formatting churn.
- Use the existing checkout. Keep commits small and describe the result in English. Follow the requested branch and GitHub noreply identity when committing.
- Keep user-facing documentation consistent with actual app behavior. Use the labels shown in the app and distinguish JVM verification from testing on Android.

## Code map

- `:app` is the Kotlin and Jetpack Compose app. Its application ID is `com.seteditplus`. Minimum SDK is 26 and compile and target SDKs are 37.
- `data/SettingsRepository.kt` handles reads, writes, and batch operations through Root and Shizuku. `data/PreferencesRepository.kt` stores tracked changes, favorites, and app preferences and serializes snapshots.
- `domain/SettingAnalyzer.kt` handles value inspection, presets, and validation. `viewmodel/SettingsViewModel.kt` coordinates editor operations and updates screen state.
- `ui/screens/` contains the editor, access selection, and snapshot UI. `receiver/BootReceiver.kt` handles Autostart after boot completion and app updates.

## Editing and recovery

- Identify settings by table and key. The same key can exist in more than one table.
- Route privileged operations through `SettingsRepository`. Preserve shell argument escaping, timeouts, and the ability to distinguish a failed write from a successful one.
- Preserve the value recorded before the first tracked change. Keep an absent entry, an empty value, and a recorded deletion distinct in edits, snapshots, and rollback.
- For snapshot, bulk restore, or Autostart changes, check legacy inputs and partial failures. Ensure the user-visible result reflects what was applied. Keep Autostart opt-in and preserve Bootloop Safe-Guard behavior unless the task changes it.
- Reuse existing Compose components. Put new user-facing labels in `app/src/main/res/values/strings.xml` and keep the editor actions consistent across tabs.

## Build and verify

Use JDK 21, Android SDK Platform 37, and the checked-in Gradle wrapper.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

JVM tests belong in `app/src/test/`. For changes to privileged writes, import, rollback, or Autostart, verify the affected behavior on a spare device or emulator when available. Record the Android version, access method, and outcome. State any device checks you could not run.

Official builds are signed and attested by [the release workflow](.github/workflows/release.yml). Keep signing keys and credentials out of the repository and use the debug build for local verification.
