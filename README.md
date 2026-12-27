# Imposter

A pass-and-play party game for one phone. Everyone gets the secret word —
except the imposter. Ask questions, spot who is bluffing, and vote them out
before they guess the word.

Made with ♥ by Shahbaz

## Features

- **3–24 players** on a single device, pass-and-play
- **Scratch-to-reveal** role cards, so nobody sees your word by accident
- **Normal and Mr. White modes** — in Mr. White mode the imposter gets no
  word at all (an optional hint can be turned on)
- **Topic packs** with built-in word lists
- **Optional round timer** for questioning and voting
- **Drawing mode** — draw your clue instead of saying it
- **Customisable accent colour and launcher icon**, with light/dark themes
- **Fully offline** — no accounts, no tracking, no ads
- **One permission only:** `VIBRATE`, for haptics. No internet permission.

## Screenshots

<!-- TODO: add screenshots to screenshots/ and link them here. -->
_Screenshots coming soon._

## How it works

The whole game is a single self-contained web page
(`app/assets/index.html`, no external requests) wrapped in a small native
Android activity (`MainActivity.java`) that provides haptics, edge-to-edge
system bars, back-gesture handling, and launcher-icon switching.

```
app/
  AndroidManifest.xml
  assets/index.html                          the entire game UI + logic
  res/                                       launcher icons (per accent)
  src/com/shahbaz/imposter/MainActivity.java native WebView wrapper
build.sh                                     Gradle-free build script
```

Package name: `com.shahbaz.imposter` · minSdk 24 · targetSdk 34

## Building

Requirements:

- JDK 17
- Android SDK with **build-tools 34.0.0** and **platform android-34**
- `python3` (used to add the dex file to the APK)

```bash
export ANDROID_SDK_ROOT="$HOME/Android/Sdk"   # your SDK location
bash build.sh
```

That produces a debug-signed `build/imposter.apk` you can install with
`adb install build/imposter.apk` or copy to your phone.

The script uses `aapt2`, `javac`, `d8`, `zipalign`, and `apksigner` directly —
no Gradle needed. To sign a release build with your own keystore instead of
the auto-generated debug key:

```bash
KEYSTORE=/path/to/release.keystore \
KEYSTORE_PASS=... KEY_ALIAS=... KEY_PASS=... \
bash build.sh
```

Never commit a keystore; `*.keystore` and `*.jks` are gitignored.

## License

MIT — see [LICENSE](LICENSE). Copyright (c) 2026 Shahbaz Shaikh.
