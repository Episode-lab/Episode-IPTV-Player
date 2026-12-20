# IPTV Player Toolkit

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![CPU: ARM 32-bit](https://img.shields.io/badge/CPU-armeabi--v7a-blue)

**IPTV Player Toolkit is a set of free IPTV players for M3U and M3U8 playlists.** It has **ETV** for Android TV and Android TV boxes, **ETV cam** (the same player with a camera window) and **ETV for Mac** for macOS, on Intel and Apple Silicon. The apps contain **no channels and no playlists**. You add your own playlist.

[Русская версия](README.ru.md) · Part of [Episode Lab](https://episode-lab.github.io)

> **Important.** This is an experiment, published for information and for personal, non-commercial use. It is provided as is, without warranty. You are fully responsible for the content that you play and for following the rules of your provider and your country. Read [DISCLAIMER.md](DISCLAIMER.md).

*Keywords: IPTV player, M3U player, M3U8 player, IPTV for Android TV, Android TV box IPTV, IPTV player for Mac, macOS IPTV player, Apple Silicon, Intel Mac, EPG, XMLTV, catch-up archive, Media3, ExoPlayer, VLC, VLCKit, Jetpack Compose, Kotlin, Swift.*

## Which device is supported

| Device | App | Notes |
|---|---|---|
| Android TV and Android TV box, Android 7.0 or newer | ETV, ETV cam | Made for a remote or an air mouse. Tested on Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) and Allwinner H6 (Android 9). |
| Android phone or tablet, Android 7.0 or newer | ETV | Phones are **not tested**. The app is designed for a TV remote. A phone without 32-bit ARM support cannot install it. |
| Mac with Intel or Apple Silicon, macOS 13 Ventura or newer | ETV for Mac | Universal build. It covers older Intel Macs that run macOS 13 and new Apple Silicon Macs. macOS 12 and older are **not supported**. |

Details: [Requirements](#requirements) for Android and [`mac/README.md`](mac/README.md) for Mac.

## Features

- **Three ways to add a playlist.** From a file (USB stick or storage), from a link (short links work too), or from a phone by scanning a QR code.
- **Channels.** Groups, search, favourites (hold OK) and a list of recent channels.
- **TV guide and archive.** Programme information and playback of past programmes, when your provider supplies them.
- **Player.** Pause and resume, audio track, subtitles, resolution and picture format. Two engines: Media3 (ExoPlayer) and VLC. A stop timer asks "Are you still watching?".
- **Resolution by connection speed.** If a stream offers several resolutions, the Auto mode picks the one that fits your connection. When the connection is weak, the resolution goes down by itself. You can also choose a resolution by hand.
- **Made for a remote.** Works with a normal remote and with an air mouse. Up and down switch channels while a channel plays.
- **Sound on weak boxes.** The normal mode mixes 5.1 and 7.1 sound down to stereo. This removes crackling on some boxes.
- **Volume leveling.** An optional setting. The loudness stays the same on all channels, so you do not turn the volume up and down when you switch channels.
- **Looks.** Four home screens (menu with preview, grid, tiles, video first) and five accent colours.
- **Languages.** English, Russian, Ukrainian.

## Two builds

| Build | What it is |
|---|---|
| `v1` (ETV) | The player with playlists, archive, TV guide and all settings. |
| `v1c` (ETV cam) | The same player and a camera window. A recorder or an IP camera appears in a small window over the channel. You can swap the camera and the channel. Hikvision, Dahua and custom addresses. You enter the login and password yourself. |

## ETV for Mac

A macOS version of the player lives in [`mac/`](mac/README.md). It is a simpler player: it has no catch-up archive. Download `ETV-for-Mac-1.1.0.dmg` from the [latest release](https://github.com/Episode-lab/IPTV-Player-Toolkit/releases/latest).

## Need a playlist?

ETV has no playlists of its own. It was tested with a playlist provider that offers a free trial period. Partner link: https://episode-lab.github.io/go/iptv/

## Screenshots

Main menu, player bar and settings. The app shows no channels of its own.

<p align="center">
  <img src="docs/screenshots/etv-menu.png" alt="ETV main menu: Channels, Favourites, Recent, TV guide, Archive, Search, Playlists, Settings" width="260">
</p>
<p align="center">
  <img src="docs/screenshots/etv-player-bar.png" alt="ETV player bar: list, live, archive, TV guide, previous, rewind 30 seconds, pause, forward 30 seconds, next, favourite, camera, settings, stop" width="760">
</p>
<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="ETV settings: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

## Requirements

- **Android 7.0 or newer** (API 24).
- **32-bit ARM processor support** (`armeabi-v7a`). The APK has only 32-bit ARM libraries. Most Android TV boxes with Amlogic, Allwinner and Rockchip chips run it, also on 64-bit chips. It does **not** install on x86 devices.
- Tested on: Amlogic S905W2 (Android 11), Allwinner H618 (Android 12), Allwinner H6 (Android 9).
- Designed for a TV box with a remote. Phones are not tested.

## Install the APK

1. Download `ETV.apk` (or `ETV-cam.apk`) from the **Releases** page of this repository.
2. Copy the file to a USB stick, or download it directly on the box.
3. On the box open **Settings → Security** and allow installing apps from **unknown sources** for your file manager or browser. The name of this switch differs between boxes.
4. Open the file with a file manager and press **Install**.
5. Open **ETV**. On the first screen choose **Add playlist**.
6. Add your playlist: **From a file** (M3U or M3U8), **From a link**, or **From a phone** (scan the QR code on the screen with the phone camera).
7. Choose a channel and press **OK**. Press **OK** again for full screen.

The APK is signed with a debug key. It is made for your own box, not for an app store. To update, install the new APK over the old one with the same build.

### Install with a computer (ADB)

```
adb connect <box-address>:5555
adb install -r ETV.apk
```

## Build from source

You need JDK 17 and the Android SDK (platform 35).

```
./gradlew assembleV1Release     # ETV
./gradlew assembleV1cRelease    # ETV cam
```

The APK files appear in `app/build/outputs/apk/`.

If `gradlew` is not executable after download, run `chmod +x gradlew` first.

## Privacy

ETV has no server of its own and sends nothing to the developer. It connects only to the playlist and guide addresses that you enter. Playlists and settings stay on your device.

## License

[Mozilla Public License 2.0](LICENSE). If you change files of this project, the changed files stay under MPL 2.0 and you keep the copyright notices. © 2026 Episode Lab.
