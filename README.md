<div align="center">
  <img src="logo.svg" alt="ShareWith logo" width="128" height="128">

  # ShareWith

  Share files and folders from your Android phone over local Wi-Fi. No internet, no cloud, no app needed on the other side.

  [![CI](https://github.com/sudo-py-dev/ShareWith/actions/workflows/ci.yml/badge.svg)](https://github.com/sudo-py-dev/ShareWith/actions/workflows/ci.yml)
  [![Release](https://img.shields.io/github/v/release/sudo-py-dev/ShareWith)](https://github.com/sudo-py-dev/ShareWith/releases/latest)
  [![API](https://img.shields.io/badge/API-26%2B-blue.svg)](https://developer.android.com/tools/releases/platforms)
  [![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
</div>

## What it does

- Pick files or folders and start a small web server on your phone.
- Others open the address or scan the QR code in any browser on the same network.
- They browse folders, search, preview and download files. Folders download as ZIP.
- Works fully offline. Available in English, Hebrew, Spanish, Arabic, French and Russian.

## Access modes

| Mode | Who gets in |
| --- | --- |
| Manual approval (default) | Each device must be approved on your phone |
| Password | Anyone with the password |
| Open | Anyone on the network |

Use manual approval or a password on shared networks. By default the server speaks plain HTTP, so on untrusted Wi-Fi turn on HTTPS in Settings with your own PKCS12 certificate. See [SECURITY.md](SECURITY.md) for what is and is not protected.

## Install

1. Download the APK from the [latest release](https://github.com/sudo-py-dev/ShareWith/releases/latest).
2. Install it on Android 8.0 or newer.
3. Open the app, choose what to share, start the server.

The app asks for all-files access so it can serve any folder you pick.

## Build from source

Requirements: JDK 17 and the Android SDK.

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # debug APK in app/build/outputs/apk/debug
```

Release builds are signed in CI when a `v*` tag is pushed. Locally, set `keystore.password` in `local.properties` and provide `app/release.keystore`.

## Project layout

```
app/src/main/kotlin/com/share/with/
  MainActivity.kt        entry point
  AppState.kt            settings and live state
  SecretStore.kt         Keystore-backed encryption for saved passwords
  ServerManager.kt       Ktor server, auth, downloads
  WebTemplates.kt        HTML pages served to browsers
  FileSharingService.kt  foreground service
  ui/                    Compose screens
app/src/main/assets/     web page templates and CSS
app/src/test/            unit tests
```

## Contributing

Issues and pull requests are welcome. Please run the unit tests before opening a PR and report security problems as described in [SECURITY.md](SECURITY.md).

## License

Apache License 2.0. See [LICENSE](LICENSE).
