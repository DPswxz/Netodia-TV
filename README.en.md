# Netodia TV

[简体中文](README.md)

Netodia TV is an Android TV music player with a native Android interface and the Rust networking and core libraries from [Netodia](https://github.com/HELPMEEADICE/Netodia).

Download the APK and SHA-256 file from [Releases](https://github.com/DPswxz/Netodia-TV/releases). Check the hash before sideloading on Android 8.0 or later with ARMv7 support. The preview signing key is public, so obtain the APK directly from this repository.

From 0.5.47-tv onward, open **Settings → About → Check for updates** to download new builds, including previews. Starting with 0.5.48-tv, updates use dpswxz.com first and fall back to GitHub Releases. Sideload once if upgrading from an older build. If prompted, allow installs from Netodia TV, then return and select **Continue install**.

Choose **Settings → Interface → Language** (设置 → 界面 → 选择首选语言) to switch between English, Simplified Chinese, Japanese and the system default. Chinese and Japanese locales use their respective languages. Other locales use English. Song titles, lyrics and service content retain their original language.

## Changes since the fork

- The TV layout fits six or seven songs per page and uses large playlist covers on compact screens.
- Use the D-pad to move, OK to select and Back to return. Hold OK on a song for playback and queue options.
- Lyrics follow playback. After manual scrolling, tracking resumes after five seconds.
- Android MediaPlayer, a foreground service and a media session handle playback and background controls.
- The desktop remote tool mirrors the TV and forwards mouse and keyboard input.

See the [build guide](android-tv/README.md) and [remote tool instructions in Chinese](android-tv/tools/tv-remote/README.md). Desktop GitHub Actions builds are disabled in this fork.

## Credits and copyright

Android TV port modified on 2026-10-28. See [NOTICE](NOTICE).

- [Kenan Salar, Tunebirch (formerly Melodia)](https://github.com/KenanSalar/Tunebirch) wrote the original player and core.
- [HELPMEEADICE and contributors, Netodia](https://github.com/HELPMEEADICE/Netodia) adapted the player for NetEase Cloud Music.
- [DPswxz, Netodia TV](https://github.com/DPswxz/Netodia-TV) developed the Android TV port.

```text
Copyright (C) 2026 Kenan Salar (Melodia, now Tunebirch)
Copyright (C) 2026 HELPMEEADICE and contributors (Netodia)
Copyright (C) 2026 DPswxz (Netodia TV)
```

Netodia TV is free software under the [GNU Affero General Public License](LICENSE), version 3 or any later version, and is distributed WITHOUT ANY WARRANTY. See [NOTICE](NOTICE) and [third-party licenses](licenses/).
