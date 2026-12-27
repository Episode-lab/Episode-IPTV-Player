**English** · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

# Episode IPTV: IPTV player for Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](../LICENSE)
![Platform: macOS](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: Intel and Apple Silicon](https://img.shields.io/badge/CPU-Intel_%7C_Apple_Silicon-blue)
![Engine: VLCKit](https://img.shields.io/badge/Engine-VLCKit_(LGPL_2.1)-orange)
![Version: 1.4.0](https://img.shields.io/badge/Version-1.4.0-orange)

**Episode IPTV is a free IPTV player for macOS.** It plays the M3U playlists that you add yourself. The app contains **no channels and no playlists**. The same app also runs on Android, Windows and Linux: see the [main README](../README.md). It runs on Intel Macs and on Apple Silicon Macs with macOS 13 Ventura or newer. macOS 12 and older are not supported.

[Episode IPTV for Android, Windows and Linux](../README.md) · Part of [Episode Lab](https://episode-lab.github.io)

> **Disclaimer.** This is an experiment, published for information and for personal, non-commercial use. It is provided as is, without warranty. You are fully responsible for the content that you play and for following the rules of your provider and your country. Read [DISCLAIMER.md](../DISCLAIMER.md). Privacy: [PRIVACY.md](../PRIVACY.md).

![Episode IPTV on Mac: a channel plays, the control bar is open](../docs/screenshots/etv13-mac-player.jpg)

## Features

| Feature | Details |
|---|---|
| Look | The same screens as the Android app: four home layouts (menu with preview, grid, tiles, video first), five accent colours, dark theme. **Side panel size** (Large, Standard, Small) and **Panel transparency** (Opaque, 25%, 50%, Transparent). The window resizes and goes full screen. |
| Playlists | Several playlists: M3U / M3U8 file, normal or short link, Google Drive, Dropbox and GitHub file links. Drop a file onto the window to add it. Groups with 18+ content can be hidden. |
| Channels | Groups, favourites, recent channels, search by channel or programme, channel numbers (type the digits), return to the previous channel. |
| Program guide | XMLTV from the playlist or from your own link, programme progress in the list, the day view with 7 days back and 3 days ahead. |
| Archive | Catch-up for channels that have it: watch a past programme, start the current one from the beginning, pause live TV and continue later. Not checked with real channels in version 1.3. |
| Player | Control bar with seek line, resolution, picture format (kept for each channel), audio and subtitle tracks, buffer size, volume leveling, software decoding, stop after a period without activity. |
| Camera window | An IP camera (Hikvision, Dahua or your own `rtsp://` link) in a small window over the channel; you can swap them. No sound. On by default; turn it off with the **Security camera** switch in Settings. The login and the password are stored in the app settings, **not encrypted**. |
| Phone remote | Control the player from your phone's browser on the same home network. No app to install. Choose **Connect remote** in the home menu or in the player menu, or open **Settings → Phone remote**. See [Phone remote](#phone-remote). |
| Languages | English, Russian, Ukrainian, German, French, Turkish and Spanish. The first start is in English; change the language in Settings. **Preferred audio language**: as in the stream or one of the 7 languages. Some translations were made by an AI model. |
| Updates | **Check for Updates…** in the app menu and in Settings. Check frequency: At start, Daily, Weekly or Off (the default is Daily). When a newer version exists, it asks: **Open Release Page** or **Later**. It does not download or install anything by itself. |
| Privacy | No account, no analytics. The app talks to the addresses that you add, and to `api.github.com` for the update check. The check sends only the `User-Agent` header with the app version and an `Accept` header. |

![Episode IPTV on Mac: the camera window over a channel (test picture)](../docs/screenshots/etv13-mac-camera.png)

## Install

1. Open the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) and download `Episode-IPTV-for-Mac-1.4.0.dmg`.
2. Double-click the dmg file. A window opens.
3. Drag `Episode IPTV` onto the `Applications` folder in that window. Your playlists, favourites and settings from an earlier version stay, because the app identifier did not change. If you have the older app "Episode IPTV for Mac" (version 1.2 and earlier), you can delete it after that.
4. **First start only:** the app is not code-signed, and macOS warns about an unidentified developer. Right-click the app, choose **Open**, then click **Open** again. Or open **System Settings → Privacy & Security** and choose **Open Anyway**.
5. If macOS says that the app is damaged, open Terminal and run: `xattr -dr com.apple.quarantine "/Applications/Episode IPTV.app"`
6. Click **From link** and paste the playlist link from your provider. Or click **From file**.

![Episode IPTV on Mac: Settings, Look: language, home screen, panel size and transparency](../docs/screenshots/etv13-mac-settings-language.jpg)

Demo video in the screenshots: Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Phone remote

Control Episode IPTV from the browser on your phone. No app is needed. The phone and the Mac must be on the same home network (one router or Wi-Fi). The remote works only inside your home network: the player does not send anything to the internet.

1. Choose **Connect remote** in the home menu or in the player menu, or open **Settings → Phone remote**. The panel shows a QR code, the player's address and a code. The code works for 5 minutes.
2. Point the phone camera at the QR code and open the link.
3. The remote opens in the browser: on Android in Chrome, on iPhone in Safari.
4. To turn the remote off, open **Settings → Phone remote** and set **Phone control** to **Off**.

Up to 8 phones can be connected. To disconnect one phone, use the **Connected phones** list in the same section.

## Keys

| Key | Action |
|---|---|
| ↑ / ↓ | Player: next / previous channel. Home screen: move in the list |
| ← / → | Player: seek back / forward. Home screen: previous / next group |
| Return | Player: show the control bar. Home screen: play the channel |
| Digits | Go to the channel with that number |
| Backspace or a single 0 | Previous channel |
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

`TEST=1 bash build.sh` makes a test build with its own name, identifier, settings and data folder. Set `IPTV_DEMO=1` to run with a separate data folder (useful for screenshots). In demo mode, `IPTV_SILENT=1` turns the sound off, and the app accepts commands through the distributed notification `local.iptvplayer.demo.command`, for example `go settings` or `shot 01-home`. Pictures go to the folder in `IPTV_SHOT_DIR`. A window picture does not contain the video: the command `frame` saves the current video frame.

## License

[MPL-2.0](../LICENSE). The playback engine VLCKit is licensed under LGPL 2.1; the text is in `Vendor/VLCKit-LICENSE.txt` and inside the app.
