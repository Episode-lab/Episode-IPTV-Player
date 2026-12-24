# Episode IPTV for Mac: IPTV player for Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](../LICENSE)
![Platform: macOS](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: Intel and Apple Silicon](https://img.shields.io/badge/CPU-Intel_%7C_Apple_Silicon-blue)
![Engine: VLCKit](https://img.shields.io/badge/Engine-VLCKit_(LGPL_2.1)-orange)
![Version: 1.2](https://img.shields.io/badge/Version-1.2-orange)

**Episode IPTV for Mac is a free IPTV player for macOS.** It plays the M3U playlists that you add yourself. The app contains **no channels and no playlists**. It is part of [Episode IPTV Player](../README.md) (repository Episode-IPTV-Player). It runs on Intel Macs and on Apple Silicon Macs with macOS 13 Ventura or newer. This covers older Intel Macs that can run macOS 13 and new Macs. macOS 12 and older are not supported.

[Русская версия](README.ru.md) · [Episode IPTV for Android](../README.md) · Part of [Episode Lab](https://episode-lab.github.io)

> **Disclaimer.** This is an experiment, published for information and for personal, non-commercial use. It is provided as is, without warranty. You are fully responsible for the content that you play and for following the rules of your provider and your country. Read [DISCLAIMER.md](../DISCLAIMER.md).

![Episode IPTV for Mac: channel list, video and program guide](docs/img/04-playing.png)

## Features

| Feature | Details |
|---|---|
| Look | The same screens as the Android app: four home layouts (menu with preview, grid, tiles, video first), five accent colours, dark theme. The window resizes and goes full screen. |
| Playlists | Several playlists: M3U / M3U8 file, normal or short link, Google Drive, Dropbox and GitHub file links. Links refresh once a day in the background. Drop a file onto the window to add it. Groups with 18+ content can be hidden. |
| Channels | Groups, favourites, recent channels, search by channel or programme, channel numbers (type the digits). |
| Program guide | XMLTV from the playlist or from your own link, programme progress in the list, the day view with 7 days back and 3 days ahead. |
| Archive | Catch-up for channels that have it: watch a past programme, start the current one from the beginning, pause live TV and continue later. |
| Player | Control bar with seek line, resolution, aspect (fit, fill, zoom), audio and subtitle tracks, buffer size, volume levelling, software decoding, stop after a period without activity. |
| Languages | English and Russian. The language follows the system or is chosen in Settings. |
| Updates | **Check for Updates…** in the app menu and in Settings. At launch the app checks GitHub, at most once a day (on by default, you can turn it off in Settings). When a newer version exists, it asks: **Open Release Page** or **Later**. It does not download or install anything by itself. |
| Privacy | No account, no analytics. The app talks to the addresses that you add, and to `api.github.com` for the update check. The check sends only the `User-Agent` header with the app version. |

## Install

1. Open the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) and download `Episode-IPTV-for-Mac-1.2.0.dmg`. Version 1.1 had the name `ETV-for-Mac-1.1.0.dmg`.
2. Double-click the dmg file. A window opens.
3. Drag `Episode IPTV for Mac` onto the `Applications` folder in that window. If you have the old app `IPTV Player`, you can delete it after that: your playlist, favourites and settings stay, because the app identifier did not change.
4. **First start only:** right-click the app, choose **Open**, then click **Open** again. The app is not from the App Store, so macOS asks once.
5. If macOS says that the app is damaged, open Terminal and run: `xattr -dr com.apple.quarantine "/Applications/Episode IPTV for Mac.app"`
6. Click **From link** and paste the playlist link from your provider. Or click **From file**.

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
| ↑ / ↓ | Player: next / previous channel. Home screen: move in the list |
| ← / → | Player: seek back / forward. Home screen: previous / next group |
| Return | Player: show the control bar. Home screen: play the channel |
| Digits | Go to the channel with that number |
| Space | Pause / resume |
| F or double-click | Full screen |
| M | Mute |
| ⌥↑ / ⌥↓ or + / − | Volume |
| L | Channel list |
| G | Program guide |
| Esc | Back |
| ⌘D | Add to favourites |
| ⌘F | Search |
| ⌘1 … ⌘4 | Home screen layout |
| ⌘, | Settings |

All commands are also in the menu bar: **File**, **View** and **Channel**.

## Requirements

macOS 13 Ventura or newer. Intel and Apple Silicon (universal build).

## Build from source

1. Install Xcode Command Line Tools: `xcode-select --install`.
2. Download VLCKit (VideoLAN) and put `VLCKit.framework` into `mac/Vendor/`. The file is too large for this repository.
3. Run `bash build.sh` inside the `mac` folder. The app appears in `build/`.

Set `IPTV_DEMO=1` to run with a separate data folder (useful for screenshots). In demo mode, `IPTV_SILENT=1` turns the sound off, and the app accepts commands through the distributed notification `local.iptvplayer.demo.command`, for example `go settings` or `shot 01-home`. Pictures go to the folder in `IPTV_SHOT_DIR`. A window picture does not contain the video: the command `frame` saves the current video frame.

## License

[MPL-2.0](../LICENSE). The playback engine VLCKit is licensed under LGPL 2.1; the text is in `Vendor/VLCKit-LICENSE.txt` and inside the app.
