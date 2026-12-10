<div align="center">
  <img src="logo.svg" alt="ShareWith Logo" width="128" height="128">

  # ShareWith 🚀
  
  **A powerful, secure, and fully offline Android file sharing application.**

  [![CI](https://github.com/sudo-py-dev/ShareWith/actions/workflows/ci.yml/badge.svg)](https://github.com/sudo-py-dev/ShareWith/actions/workflows/ci.yml)
  [![Download APK](https://img.shields.io/badge/Download%20APK-Latest-green.svg)](https://github.com/sudo-py-dev/ShareWith/releases/latest)
  [![API](https://img.shields.io/badge/API-26%2B-blue.svg?style=flat)](https://android-arsenal.com/api?level=26)
  [![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
  [![Kotlin](https://img.shields.io/badge/kotlin-2.4.0-blue.svg?logo=kotlin)](http://kotlinlang.org)
  [![Website](https://img.shields.io/badge/website-sudopydev.vercel.app-f08a3c)](https://sudopydev.vercel.app/tool/sharewith)
</div>

---

**ShareWith** turns your Android device into a robust, localized file server in seconds. Easily share files and entire folders over your local Wi-Fi network with anyone nearby, no cables, no internet access, and no cloud services required!

## ✨ What does it do?

* **📱 Share Instantly**: Simply select the files or folders you want to share from your Android device.
* **📸 Quick Connect via QR**: Anyone nearby can instantly access your files by scanning a QR code with their phone, tablet, or laptop. No app installation needed on their end!
* **📂 Browse Before Downloading**: Don't want to download a massive ZIP file? Your friends can dynamically browse the shared folders on their web browser and download only the specific files they need.
* **📡 100% Offline**: Works completely offline over your local network. Your files never touch the internet, ensuring maximum privacy and no data usage.
* **🌍 Fully Localized**: Available in Hebrew, Spanish, Arabic, French, Russian, and English.

## 🔒 Security Options

You have full control over who can access your files. ShareWith offers three distinct security modes depending on your environment:

1. **🛡️ Manual Approval (Recommended)**: The safest option. When someone tries to connect to your shared files, you will get a prompt on your Android device. You must manually approve their device before they can see or download anything.
2. **🔑 Password Protected**: Secure your files with a custom password. Only people with the password can access the server.
3. **🔓 Open Network**: Anyone connected to your local Wi-Fi can view and download the shared files immediately. *(Use with caution on public networks!)*

> The server uses plain HTTP by default, so passwords and cookies are readable on untrusted Wi-Fi. Turn on HTTPS in Settings with your own PKCS12 certificate. See [SECURITY.md](SECURITY.md).

## 🚀 How to Install

1. Download the latest APK from the [Releases](https://github.com/sudo-py-dev/ShareWith/releases/latest) page.
2. Install it on your Android device (Android 8.0 or newer).
3. Open the app, select what you want to share, and start sharing!

## 🛠️ Build from source

Requirements: JDK 17 and the Android SDK.

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # debug APK in app/build/outputs/apk/debug
```

Release builds are signed in CI when a `v*` tag is pushed.

## 🗂️ Project layout

```
app/src/main/kotlin/com/share/with/
  MainActivity.kt        entry point
  GlobalExceptionHandler.kt  crash handling
  server/                Ktor routes, templates and foreground service
  state/                 settings, live state, models and secret storage
  ui/                    app shell, crash screen, tabs and components
    theme/               palette, typography and design tokens
app/src/main/assets/     web page templates and CSS
app/src/test/            unit tests
```

## 🤝 Contributing

Contributions, issues, and feature requests are welcome! Check the [issues page](https://github.com/sudo-py-dev/ShareWith/issues), run the unit tests before opening a PR, and report security problems as described in [SECURITY.md](SECURITY.md).

## 📜 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.
