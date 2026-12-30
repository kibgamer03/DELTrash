<div align="center">

# 🗑️ DELTrash

**English** · [Русский](README.ru.md)

### Take back your phone. No root required.

Remove ads and bloatware with [Shizuku](https://github.com/RikkaApps/Shizuku), wrapped in a Material You interface.

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Root](https://img.shields.io/badge/Root-not%20required-success)

</div>

---

## ✨ Features

| | |
|---|---|
| 📱 **All your apps** | Search by name or package, filter system and removed apps |
| ⭐ **Recommendations** | Ads, analytics and bloatware from various manufacturers |
| ♻️ **Restore** | Bring back removed system apps |
| 🕘 **History** | See what was removed and when, jump straight to restoring |
| 📖 **Descriptions** | Powered by the [Universal Android Debloater](https://github.com/Universal-Debloater-Alliance/universal-android-debloater-next-generation) database |
| 🛡️ **Protection** | Key system components are blocked from removal |
| 📊 **Overview** | Counters for installed, system, removed and favorite apps |
| 💛 **Favorites and sorting** | Mark favorites; sort by name, APK size or install date |
| 🔎 **App details** | Version, UID, APK size, install date and source, status |
| 🔐 **Your own protection** | Protected apps ask for a second confirmation |
| 🗂️ **Cleanup profiles** | Saved app lists; nothing is removed without confirmation |
| 📤 **History export and import** | JSON files; import never runs any operation |
| 🤖 **DELTrash AI** | Optional Gemini assistant with your own API key |
| 🌍 **22 languages** | English, Russian, Uzbek and 19 more with optional automatic translation (off by default) |

## 🎨 Material You

- Wallpaper colors in four styles, or 12 built-in palettes
- Light, dark and system themes
- Themed icon
- Smooth transitions and predictive back gesture

## 📲 Android support

| Version | What you get |
|---|---|
| **8.0 – 10** | Core features and built-in palettes. Shizuku is started from a computer (ADB) |
| **11** | Shizuku can be started on the phone itself via Wireless debugging |
| **12** | + wallpaper colors |
| **13** | + themed icon |
| **14 and newer** | + back gesture animation that follows your finger |

Some features may depend on the manufacturer's Android skin.

## 🚀 Getting started

1. Install **Shizuku** and start it.
2. Install **DELTrash** and grant it Shizuku access.
3. Select apps and tap **Delete**.

> Shizuku needs to be started again after every reboot.

<details>
<summary><b>How to start Shizuku over Wi‑Fi (Android 11+)</b></summary>

1. Go to Settings → About phone and tap the build number 7 times.
2. In Developer options, enable **USB debugging** and **Wireless debugging**. On Xiaomi, also enable **USB debugging (Security settings)**.
3. In Shizuku, tap **Pairing** and enter the code from the Wireless debugging screen.
4. Tap **Start**.

</details>

## ⚠️ Disclaimer

- Apps are removed for the current user only. **Their data is lost.**
- Only **system** apps can be restored from DELTrash.
- The protection list is not exhaustive: removing system packages may break your device. Use at your own risk.

## 🔒 Internet, privacy and encryption

| What leaves the phone | Where | How to turn it off |
|---|---|---|
| Download of the description database (once) | GitHub | Only by blocking the app's internet access |
| Interface strings and app descriptions | Google Translate or MyMemory | **Off by default** (language settings) |
| App data, permissions and your questions | Google Gemini | **Settings → DELTrash AI**; nothing is sent until you use it |
| Package name, when you tap web search | Your browser and Google | Do not tap the button |

Every service also sees your IP address.

**Encryption:** requests use HTTPS. The Gemini API key is encrypted with Android Keystore. History, favorites, profiles, AI chats and exported JSON files are not separately encrypted. Cached AI answers and app settings may be included in Android system backup; the API key and chat history are excluded.

## 🤖 DELTrash AI (optional)

An assistant that explains installed apps and their permissions using the Google Gemini API.

- You need your own API key. It is encrypted with Android Keystore and excluded from backups.
- It can be turned off in **Settings → DELTrash AI**. It never removes apps or changes permissions.
- Nothing is sent until you tap a button or send a question.
- Sent to Google: the opened app’s name, package, version, APK size, install and update dates, system/removed status, requested permissions and whether they are granted, its Universal Android Debloater description, your question, recent messages about that app and the interface language code.
- Chat history and cached answers are stored on the phone.
- Google’s [Gemini API terms](https://ai.google.dev/gemini-api/terms) apply. On the free tier Google may use submitted data to improve its products, so do not type personal information.
- AI answers can be wrong. Verify before removing anything.

## 🔧 Build

The APK is built with **GitHub Actions**: open the *Actions* tab, pick the latest successful run and download the artifact. Release signing requires the `DELTRASH_KEYSTORE_BASE64`, `DELTRASH_STORE_PASSWORD`, `DELTRASH_KEY_ALIAS` and `DELTRASH_KEY_PASSWORD` secrets.

To publish a new version, upload `DELTrash-app.zip` to the repository root. Successful builds are numbered v2.0, v2.1, v2.2 and so on.
