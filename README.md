# Netodia TV

[简体中文](#简体中文) · [English](#english) · [English only](README.en.md)

## 简体中文

下载 [Android TV 预览版](https://github.com/DPswxz/Netodia-TV/releases)。适用于 Android 8.0 及以上、支持 ARMv7 的设备。预览签名密钥已公开，请从本仓库下载并核对 SHA-256。

从 0.5.47-tv 起，在 **设置 → 关于 → 检查更新** 中可下载新版（含预览版）。0.5.48-tv 起优先从 dpswxz.com 下载，连接失败时使用 GitHub Releases。旧版需先手动覆盖安装一次。首次更新时，按电视提示允许 Netodia TV 安装应用，返回后选择「继续安装」。

在 **设置 → 界面 → 选择首选语言** 中可选择跟随系统、简体中文、English 或日本語。跟随系统时，中文系统显示简体中文，日语系统显示日语，其他系统显示英文。

基于 [Netodia](https://github.com/HELPMEEADICE/Netodia) 的 Android TV 移植版，保留原项目源码与署名，电视端使用原生 Android 界面，复用 Rust 网络和核心模块。

### 相比原版修改了什么

- **电视界面**：适配远距离阅读，调整侧边栏、歌单、收藏、最近播放及设置布局，歌曲列表按可用空间显示六至七首。
- **遥控器操作**：补齐方向键、确定、返回的焦点导航，支持队列多选、翻页、弹出菜单和播放控制。
- **歌词体验**：进入歌词区定位当前句并跟随播放；手动浏览后，空闲五秒恢复跟随。
- **Android 播放与平台适配**：使用 Android 播放器、后台服务和媒体会话；替换桌面相关集成，隐藏电视端不可用的选项。
- **电脑预览工具**：提供通用电视镜像遥控器，支持实时画面、鼠标点击和按键操作。

构建与安装见 [Android TV 说明](android-tv/README.md)，镜像工具见 [电视镜像遥控器说明](android-tv/tools/tv-remote/README.md)。本仓库已停用原桌面版的 GitHub Actions 自动构建。

### 来源与署名

Android TV 移植修改日期为 2026-10-28，详见 [NOTICE](NOTICE)。

- **Netodia 原项目 / 网易云音乐适配**：[HELPMEEADICE / Netodia](https://github.com/HELPMEEADICE/Netodia)
- **原作者及 Rust 核心来源**：[Kenan Salar / Tunebirch（原 Melodia）](https://github.com/KenanSalar/Tunebirch)
- **Android TV 移植与维护**：[DPswxz / Netodia-TV](https://github.com/DPswxz/Netodia-TV)

```text
Copyright (C) 2026 Kenan Salar (Melodia, now Tunebirch)
Copyright (C) 2026 HELPMEEADICE and contributors (Netodia)
Copyright (C) 2026 DPswxz (Netodia TV)
```

本软件按 GNU AGPL 第 3 版或任何后续版本发布，不提供任何担保。详见 [版权声明](NOTICE)。

许可证：[AGPL-3.0-or-later](LICENSE)。第三方组件许可见 [licenses/](licenses/)。

---

## English

Netodia TV is an Android TV music player with a native Android interface and the Rust networking and core libraries from [Netodia](https://github.com/HELPMEEADICE/Netodia).

Download the APK and SHA-256 file from [Releases](https://github.com/DPswxz/Netodia-TV/releases). Check the hash before sideloading on Android 8.0 or later with ARMv7 support. The preview signing key is public, so obtain the APK directly from this repository.

From 0.5.47-tv onward, open **Settings → About → Check for updates** to download new builds, including previews. Starting with 0.5.48-tv, updates use dpswxz.com first and fall back to GitHub Releases. Sideload once if upgrading from an older build. If prompted, allow installs from Netodia TV, then return and select **Continue install**.

Choose **Settings → Interface → Language** (设置 → 界面 → 选择首选语言) to switch between English, Simplified Chinese, Japanese and the system default. Chinese and Japanese locales use their respective languages. Other locales use English. Song titles, lyrics and service content retain their original language.

### Changes since the fork

- The TV layout fits six or seven songs per page and uses large playlist covers on compact screens.
- Use the D-pad to move, OK to select and Back to return. Hold OK on a song for playback and queue options.
- Lyrics follow playback. After manual scrolling, tracking resumes after five seconds.
- Android MediaPlayer, a foreground service and a media session handle playback and background controls.
- The desktop remote tool mirrors the TV and forwards mouse and keyboard input.

See the [build guide](android-tv/README.md) and [remote tool instructions in Chinese](android-tv/tools/tv-remote/README.md). Desktop GitHub Actions builds are disabled in this fork.

### Credits and copyright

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
