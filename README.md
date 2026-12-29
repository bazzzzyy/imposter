<div align="center">

<img src="docs/icon.png" width="96" alt="Imposter app icon">

# Imposter

**One phone. One secret word. One imposter among you.**

A pass-and-play party game for Android — everyone gets the secret word
except the imposter. Ask questions, spot who is bluffing, and vote them
out before they guess the word.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
![Platform: Android](https://img.shields.io/badge/Platform-Android-3DDC84)
![Plays offline](https://img.shields.io/badge/Plays-offline-blue)
![No tracking](https://img.shields.io/badge/Tracking-none-lightgrey)
![No ads](https://img.shields.io/badge/Ads-none-lightgrey)

</div>

## Why I made this

I play this game a lot with my friends, but the other Imposter apps just aren't as good — and they lock half the features behind a paywall. So I made my own: the version I actually wanted to play. It's free, plays fully offline, no ads, no paywalls. Everything's unlocked for everyone.

— Shahbaz

## Screenshots

| Setup | Players | Imposters |
|---|---|---|
| <img src="docs/screenshots/setup-v481.jpg" width="200" alt="Setup screen, sections collapsed"> | <img src="docs/screenshots/players-v481.jpg" width="200" alt="Players expanded with names"> | <img src="docs/screenshots/imposters-v481.jpg" width="200" alt="Imposters expanded"> |

| Topic (1,100 words) | Tap your name | Appearance preview |
|---|---|---|
| <img src="docs/screenshots/topic-v481.jpg" width="200" alt="Topic picker grid"> | <img src="docs/screenshots/reveal-v481.jpg" width="200" alt="Tap your name to see your card"> | <img src="docs/screenshots/appearance-v481.jpg" width="200" alt="Appearance settings with live mini preview"> |

| Discuss & rotation | Voting | Game settings |
|---|---|---|
| <img src="docs/screenshots/discuss-v481.jpg" width="200" alt="Discuss screen, clockwise rotation"> | <img src="docs/screenshots/voting-v481.jpg" width="200" alt="Tap your name to vote, any order"> | <img src="docs/screenshots/settings-v481.jpg" width="200" alt="Voting and rotation settings"> |

## Features

| | |
|---|---|
| **3–24 players** | One device, pass-and-play — no accounts, no joining codes |
| **Tap-your-name cards** | Tap your name in any order, then scratch your role open — misclicked? Go back before scratching |
| **Normal & Mr. White modes** | In Mr. White mode the imposter gets no word at all (optional hint) |
| **Topic packs** | 1,100 words — 100 per pack across 11 topics, plus Mixed |
| **Voting & rotation** | Group or tap-your-name pass-and-play voting in any order (ties re-vote, who-voted-who reveal), 3-2-1 suspense countdown, clockwise/anticlockwise rotation alternating each game |
| **Round timer** | Optional timer for questioning and voting |
| **Drawing mode** | Draw your clue instead of saying it |
| **Accent colour & icon picker** | Live Appearance preview, accent colour with custom wheel — separate from the launcher icon's own colour and background, light/dark themes |
| **Haptics & sound** | Native vibration feedback, toggleable in settings |
| **In-app updates** | Checks GitHub on launch, shows What's new, Update or Later — or check manually in Settings |

## Install

### F-Droid (recommended — auto-updates)

Add my F-Droid repository, then install **Imposter** from it:

1. In F-Droid, go to **Settings → Repositories → +**
2. Paste this URL (or scan the QR code below with F-Droid):

   ```
   https://bazzzzyy.github.io/imposter/fdroid/repo?fingerprint=482308D96019F179DC6244026B9100653BBC3698555C90CEDEF9E2C519E94916
   ```

   <img src="docs/fdroid-qr.png" width="180" alt="QR code to add the Imposter F-Droid repository">

3. Search for **Imposter** and install. Updates arrive through F-Droid.

### Direct APK

Download the APK from the
[Releases page](https://github.com/bazzzzyy/imposter/releases)
and sideload it, or build it yourself (below).

> Requires Android 7.0 (API 24) or newer.

## Build from source

Requirements:

- JDK 17
- Android SDK with **build-tools 34.0.0** and **platform android-34**
- `python3`

```bash
git clone https://github.com/bazzzzyy/imposter.git
cd imposter
export ANDROID_SDK_ROOT="$HOME/Android/Sdk"   # your SDK location
bash build.sh
```

That produces a debug-signed `build/imposter.apk`:

```bash
adb install build/imposter.apk
```

No Gradle — `build.sh` drives `aapt2`, `javac`, `d8`, `zipalign`, and
`apksigner` directly. To sign with your own release keystore:

```bash
KEYSTORE=/path/to/release.keystore \
KEYSTORE_PASS=... KEY_ALIAS=... KEY_PASS=... \
bash build.sh
```

Never commit a keystore; `*.keystore` and `*.jks` are gitignored.

## How it works

The whole game is one self-contained page
([`app/assets/index.html`](app/assets/index.html), zero external requests)
wrapped in a small native activity
([`MainActivity.java`](app/src/com/shahbaz/imposter/MainActivity.java))
that provides haptics, edge-to-edge system bars, back-gesture handling,
launcher-icon switching, and in-app updates.

```
app/
  AndroidManifest.xml
  assets/index.html                          the entire game UI + logic
  res/                                       launcher icons (per accent)
  src/com/shahbaz/imposter/MainActivity.java native WebView wrapper
docs/                                        GitHub Pages site + screenshots
build.sh                                     Gradle-free build script
```

Package: `com.shahbaz.imposter` · minSdk 24 · targetSdk 34

## Privacy

- **Gameplay is fully offline.** Internet is used only to check GitHub
  for app updates and download an update you approve.
- **No tracking, no analytics, no ads, no accounts.**
- **Permissions:** `VIBRATE` for haptics, `INTERNET` and
  `ACCESS_NETWORK_STATE` for update checks, and
  `REQUEST_INSTALL_PACKAGES` to install an approved update.
- Player names and settings never leave your phone.

## Support

Imposter is free, with no ads and no paywalls — and it stays that way.
If you enjoy playing it with your friends and want to say thanks, you can
leave a tip:

[![Support on Ko-fi](https://img.shields.io/badge/Ko--fi-Support%20on%20Ko--fi-FF5E5B?logo=ko-fi&logoColor=white)](https://ko-fi.com/bazzzzyy)
[![Support on Liberapay](https://img.shields.io/badge/Liberapay-Support%20on%20Liberapay-F6C915?logo=liberapay&logoColor=black)](https://liberapay.com/bazzzzyy/)

- **Ko-fi** (one-time tip): https://ko-fi.com/bazzzzyy
- **Liberapay** (recurring): https://liberapay.com/bazzzzyy/

## License

[MIT](LICENSE) © 2026 Shahbaz Shaikh

<div align="center">

Made with ♥ by Shahbaz

</div>
