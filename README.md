<h1><img src="docs/assets/seteditplus-icon.svg" width="48" height="48" align="absmiddle" alt=""> SetEditPlus</h1>

SetEditPlus is an Android app for viewing and editing entries in the `System`, `Secure`, and `Global` settings tables. It uses Shizuku or root for access.

[Download APK](https://github.com/kerneldroid/SetEditPlus/releases/latest) · [User Wiki](https://github.com/kerneldroid/SetEditPlus/wiki) · [Nightzuku setup guide](https://github.com/kerneldroid/Nightzuku/wiki/Getting-Started)

## Get started

1. Install the release APK on a device running Android 8.0 (API 26) or later.
2. Open SetEditPlus and choose an access method.
   - **Shizuku**: Start the Shizuku service, then grant SetEditPlus access when prompted.
   - **Root**: On an already rooted device, approve the superuser request.
3. Open a settings table and select an entry to view or edit its value.

## Features

- Add, edit, or delete entries. Pin frequently used entries and filter by favorites or changes.
- Inspect detected value types and use presets for supported settings, such as animation scales and screen timeouts.
- Review recorded changes and restore original values. Double-tap the **SetEdit+** title to open **Snapshots & Tools** for JSON import, JSON export, and shell script export.
- Export recorded changes as a shell script or use **Autostart** to reapply them after boot when the selected access method is available.

## Build from source

Use JDK 21 and Android SDK Platform 37. The Gradle wrapper runs the debug build and JVM unit tests.

```sh
git clone https://github.com/kerneldroid/SetEditPlus.git
cd SetEditPlus
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

See [Release verification](docs/releases.md) for APK checksums and build provenance.

## Contributing

- Use [Issues](https://github.com/kerneldroid/SetEditPlus/issues/new/choose) to report a reproducible bug or suggest a focused improvement.
- For [pull requests](https://github.com/kerneldroid/SetEditPlus/pulls), keep the change focused and describe how you verified it. See the [PR checklist](.github/PULL_REQUEST_TEMPLATE.md).

## License

[MIT](LICENSE)
