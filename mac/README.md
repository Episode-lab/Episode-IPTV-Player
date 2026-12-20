# ETV for Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](../LICENSE)
![Platform: macOS](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: Intel and Apple Silicon](https://img.shields.io/badge/CPU-Intel_%7C_Apple_Silicon-blue)
![Engine: VLCKit](https://img.shields.io/badge/Engine-VLCKit_(LGPL_2.1)-orange)

**ETV for Mac is a free IPTV player for macOS.** It plays the M3U playlists that you add yourself. The app contains **no channels and no playlists**. It is part of the [IPTV Player Toolkit](../README.md). It runs on Intel Macs and on Apple Silicon Macs with macOS 13 Ventura or newer. This covers older Intel Macs that can run macOS 13 and new Macs. macOS 12 and older are not supported.

*Keywords: IPTV player for Mac, M3U player for macOS, M3U8, Apple Silicon, Intel Mac, universal build, EPG, XMLTV, VLCKit, Swift.*

[Русская версия](README.ru.md) · [ETV for Android](../README.md) · Part of [Episode Lab](https://episode-lab.github.io)

> **Disclaimer.** This is an experiment, published for information and for personal, non-commercial use. It is provided as is, without warranty. You are fully responsible for the content that you play and for following the rules of your provider and your country. Read [DISCLAIMER.md](../DISCLAIMER.md).

![ETV for Mac: channel list, video and program guide](docs/img/04-playing.png)

## Features

| Feature | Details |
|---|---|
| Playlists | Add an M3U / M3U8 file, or paste a link. The link is saved and refreshes at every launch. |
| Channels | Groups, search and favourites. |
| Program guide | XMLTV guide from the playlist or from your own link. |
| Player | Audio track choice, full screen, volume, keyboard control. |
| Languages | English, Russian (follows the system language). |
| Privacy | No account, no analytics. The app talks only to the addresses that you add. |

## Install

1. Open the [latest release](https://github.com/Episode-lab/IPTV-Player-Toolkit/releases/latest) and download `ETV-for-Mac-1.1.0.dmg`.
2. Double-click the dmg file. A window opens.
3. Drag `IPTV Player` onto the `Applications` folder in that window.
4. **First start only:** right-click the app, choose **Open**, then click **Open** again. The app is not from the App Store, so macOS asks once.
5. If macOS says that the app is damaged, open Terminal and run: `xattr -dr com.apple.quarantine "/Applications/IPTV Player.app"`
6. Click **Paste URL…** and paste the playlist link from your provider. Or click **Open File…**.

| Step | Screenshot |
|---|---|
| Welcome screen | ![Welcome](docs/img/01-welcome.png) |
| Paste the playlist link | ![URL dialog](docs/img/02-url-sheet.png) |
| Channel list | ![Channels](docs/img/03-list.png) |
| Settings and program guide | ![Settings](docs/img/05-settings.png) |

The screenshots use public test streams only.

## Keys

| Key | Action |
|---|---|
| Space | Pause / resume |
| F or double-click | Full screen |
| M | Mute |
| ⌘↓ / ⌘↑ | Next / previous channel |
| ⌘D | Add to favourites |
| ⌘, | Settings |

## Requirements

macOS 13 Ventura or newer. Intel and Apple Silicon (universal build).

## Build from source

1. Install Xcode Command Line Tools: `xcode-select --install`.
2. Download VLCKit (VideoLAN) and put `VLCKit.framework` into `mac/Vendor/`. The file is too large for this repository.
3. Run `bash build.sh` inside the `mac` folder. The app appears in `build/`.

Set `IPTV_DEMO=1` to run with a separate data folder (useful for screenshots).

## License

[MPL-2.0](../LICENSE). The playback engine VLCKit is licensed under LGPL 2.1; the text is in `Vendor/VLCKit-LICENSE.txt` and inside the app.
