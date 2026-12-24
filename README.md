<img src="docs/icon.png" width="128" height="128" alt="Episode IPTV icon">

# Episode IPTV Player: IPTV player for Android TV box and Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: ARM 32 and 64-bit](https://img.shields.io/badge/CPU-armeabi--v7a_%7C_arm64--v8a-blue)
![Version: v1.2](https://img.shields.io/badge/Version-v1.2-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player is a free, open-source IPTV player for Android TV boxes and for Mac.** It plays your own M3U and M3U8 playlists, with a TV guide and a catch-up archive (watch past programmes). The cam build adds a camera window: it shows CCTV cameras and recorders over RTSP next to the channel. It is made for a TV remote and an air mouse. The app contains **no channels and no playlists**: you add your own playlist from your provider.

**English** · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

[Site card](https://episode-lab.github.io/etv.html) · Part of [Episode Lab](https://episode-lab.github.io)

> **Disclaimer.** This is an experiment, published for information and for personal, non-commercial use. It is provided as is, without warranty. You are fully responsible for the content that you play and for following the rules of your provider and your country. Read [DISCLAIMER.md](DISCLAIMER.md).

## Download

| File | For | What it is |
|---|---|---|
| `Episode-IPTV.apk` | Android 7.0 or newer | The player. |
| `Episode-IPTV-cam.apk` | Android 7.0 or newer | The same player and a window for IP cameras and recorders. |
| `Episode-IPTV-for-Mac-1.2.0.dmg` | macOS 13 or newer | The player for Mac (Intel and Apple Silicon). See [`mac/README.md`](mac/README.md). |

All files are on the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) page. Releases v1.0 and v1.1 used the old names `ETV.apk`, `ETV-cam.apk` and `ETV-for-Mac-…`.

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Episode IPTV Player settings on an Android TV box: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

## Which device is supported

| Device | App | Notes |
|---|---|---|
| Android TV box or Android TV, Android 7.0 or newer | Episode IPTV, Episode IPTV cam | Made for a remote or an air mouse. Tested on Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) and Allwinner H6 (Android 9). |
| Android phone or tablet, Android 7.0 or newer | Episode IPTV, Episode IPTV cam | The screens are laid out for a TV. They also work with touch. The app always runs in landscape. |
| Mac with Intel or Apple Silicon, macOS 13 Ventura or newer | Episode IPTV for Mac | Universal build. macOS 12 and older are **not supported**. |

## What it does

### Playlists

| Feature | Details |
|---|---|
| Three ways to add | **From a file** (USB stick or storage), **From a link**, or **From a phone**: scan the QR code on the TV, then paste a link or send a file from the phone browser. |
| Links | Short links (for example bit.ly) work. The app follows redirects and simple intermediate pages. Page links of Google Drive, GitHub, Dropbox and Pastebin are changed to direct file links. You can leave out `http://`. |
| Formats | M3U and M3U8, also gzip-compressed. Old playlists in Windows-1251 are read correctly. Files up to 80 MB. |
| Several playlists | Keep several playlists and switch between them. A playlist from a link refreshes once a day in the background, or by the **Refresh** button. |
| Files on Android 11 and newer | The built-in file list shows USB sticks and storage. If Android hides a file there, press **System file picker**. Some TV boxes have no system file picker; then use **From a link** or **From a phone**. |

### Channels

| Feature | Details |
|---|---|
| Groups and lists | Groups from the playlist, **All channels**, **Favourites** (hold OK on a channel) and **Recent** (last 40 channels). |
| Search | Search channels by name and programmes in the TV guide (8 days back, 2 days ahead). |
| Switching | Up and Down, Channel +/− and the number keys of the remote. |
| 18+ groups | Hidden by default. You can show them in the settings. |

### TV guide and archive

| Feature | Details |
|---|---|
| TV guide | XMLTV guide from the playlist link, or from your own link (also `.xml.gz`). It refreshes every 12 hours. |
| Archive (catch-up) | Watch past programmes when the provider supplies them. Supported catch-up types: `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| Archive of a twin channel | If a channel has no archive but a channel with the same name has one, the app offers that archive. |

### Player

| Feature | Details |
|---|---|
| Two engines | Media3 (ExoPlayer) and VLC. **Auto** switches to VLC when Media3 cannot play a format. |
| Tracks | Audio track, preferred audio language, subtitles, resolution. **Auto** resolution follows the connection speed. |
| Controls | Pause, rewind and forward with a seek step of 10 s, 30 s, 1 min or 5 min, "Live" button. Left and Right change the volume while the bar is hidden. |
| Buffer | A larger buffer for slow internet: the channel starts slower but freezes less often. |
| Stop timer | Stops playback after a set time without remote or mouse activity. One minute before, it asks "Are you still watching?". |

### Picture and sound

| Feature | Details |
|---|---|
| TV mode | The box can switch the TV to 4K for 4K channels, and also match the frame rate. This works only when the box reports several display modes. |
| Video decoder | Hardware (default) or software, for channels with blocks or a black picture. |
| Picture format | Fit, Stretch, Zoom and crop, 16:9, 4:3. |
| Audio output | **Standard**: the box decodes the sound and mixes 5.1 and 7.1 down to stereo. **Direct**: Dolby and DTS go to the receiver as they are. |
| Volume leveling | Optional. The loudness stays the same on all channels. |

### Look and start-up

| Feature | Details |
|---|---|
| Home screen | Four layouts: menu with preview, grid (6 to 10 channels per row), tiles, video first. |
| Colours and languages | Five accent colours. English, Russian and Ukrainian. |
| Start-up | Play the last channel at start. **Start with the box**: the app opens after the box turns on. For this, Android 10 and newer ask you to allow "Display over other apps". |

### Updates

| Feature | Details |
|---|---|
| Check for updates | Settings section **Updates**: installed version, **Check for updates** button, **Check at start** switch. |
| Check at start | On by default. The app checks GitHub at start, at most once a day. You can turn it off. |
| New version | A window over all screens shows the new version, short release notes and the file size. **Download update** gives the file to the Android download manager. The file goes to the **Downloads** folder (Android 7–9: the app folder on the device storage), with a download notification. Then the app checks the file: size, SHA-256 from the release, package name, version and signing key. If the check fails, the app deletes the file and shows the error. **Remind later** hides the window for 24 hours. **Open release page** opens the release in the browser. |
| Install | The app downloads the file; you tap it to install. Open the download notification or the **Downloads** app and tap the file. The app does not install anything and does not open the installer itself. Android can ask you once to allow installs from the app that opens the file (for example, Files or Downloads). On a TV box without a Downloads app, open the file in a file manager. |
| Your data | Playlists, favourites, recent channels, settings and camera settings are kept. This works because the package name and the signing key stay the same. |

### Cameras (Episode IPTV cam)

See [Camera window](#camera-window-episode-iptv-cam) below.

### Mac

Episode IPTV for Mac is a simpler player: playlists from a file or a link, groups, search, favourites, XMLTV guide, audio tracks, full screen and keyboard control. It has no archive and no camera window. Details: [`mac/README.md`](mac/README.md).

## Camera window (Episode IPTV cam)

The build `Episode IPTV cam` adds a window for IP cameras and video recorders. The normal build `Episode IPTV` has no camera code.

| Feature | Details |
|---|---|
| Camera window | The **Camera** button in the player bar opens a small window over the channel. The channel keeps playing. |
| Swap | Click the window, or hold the **Camera** button: the camera goes to full screen and the channel goes to the small window. **Back** returns the channel to full screen. |
| Window buttons | Previous / next camera, swap, window size (small, medium, large), window position (four corners), close. |
| Devices | **Hikvision** and **Dahua** recorders and cameras, or **Own link**. |
| Recorder address | Address and port of the recorder, for example `192.0.2.10`. Without a port the app uses 554. |
| Camera numbers | A text field, for example `1-4` or `1,2,5`. Empty means `1-4`. Numbers from 1 to 64. |
| Stream paths | Hikvision: `/Streaming/Channels/N01` (main stream) and `/Streaming/Channels/N02` (sub-stream). Dahua: `/cam/realmonitor?channel=N&subtype=0` (main) and `subtype=1` (sub). |
| Own links | `rtsp://…` links, one per camera, separated by spaces, new lines or commas. |
| Login | One login and one password for all cameras of the recorder. You enter them yourself. |
| Main stream / sub-stream | The small window uses the light sub-stream with software decoding, so the hardware decoder stays with the channel. **Sharp picture in full screen** (off by default) uses the main stream when the camera is in full screen. |
| Connection | RTSP over TCP through LibVLC, without sound. If the camera does not answer, the app tries again every 5 seconds. The stream stops when the window closes or the app goes to the background. |
| Test | **Test** in **Settings → Cameras** saves the fields and shows the first camera in a preview. |
| Enter from a computer or phone | **Show address** starts a small web page on the box, in your local network only. Open the address in a browser on the same network and fill in the fields there. The address has a random code. The page never shows the saved password. It stops when you press **Close**, after 20 minutes, or when the app goes to the background. The page uses plain HTTP inside your network. |
| Where the password is | In the private settings of the app on the box. It is **not encrypted**. Android backup is off for this app, so the password does not go to a cloud backup. |

## Install the APK

1. Download `Episode-IPTV.apk` (or `Episode-IPTV-cam.apk`) from the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Copy the file to a USB stick, or download it directly on the device.
3. Allow installs from **unknown sources** for your file manager or browser. On Android 8 and newer Android asks for this when you open the file. The name of this switch differs between devices.
4. Open the file with a file manager and press **Install**.
5. **Google Play Protect** can show a warning for apps that are installed outside the store. Read the warning. If it still appears and the file is your own trusted file from this release page, press **More details**, then **Install anyway**. Do not turn off Play Protect.
6. Open **Episode IPTV**. On the first screen choose **Add playlist**.
7. Add your playlist: **From a file**, **From a link**, or **From a phone** (scan the QR code with the phone camera).
8. Choose a channel and press **OK**. Press **OK** again for full screen.

**Update.** Use **Settings → Updates** in the app, or install the new APK over the old one. Install the same build: `Episode-IPTV.apk` over `Episode IPTV` (or the old `ETV`), `Episode-IPTV-cam.apk` over `Episode IPTV cam` (or the old `ETV cam`). Your data is kept. The two builds are separate apps with separate data: they do not share playlists or settings.

**Signing.** The APK is signed with a debug key, the same key as v1.0 and v1.1. It is made for your own device, not for an app store. Because the key is the same, the new version installs over the old one and keeps your data.

### Install with a computer (ADB)

```
adb connect <box-address>:5555
adb install -r Episode-IPTV.apk
```

## Requirements

- **Android 7.0 or newer** (API 24). The app targets Android 15 (API 35).
- **ARM processor**: 32-bit (`armeabi-v7a`) or 64-bit (`arm64-v8a`). One APK contains both. It does **not** install on x86 devices.
- Tested on TV boxes: Amlogic S905W2 (Android 11), Allwinner H618 (Android 12), Allwinner H6 (Android 9).
- Mac: macOS 13 Ventura or newer, see [`mac/README.md`](mac/README.md).

## Need a playlist?

The app has no playlists of its own. It was tested with a playlist provider that offers a free trial period. Partner link: https://episode-lab.github.io/go/iptv/

## Screenshots

The app shows no channels of its own. The screenshots show version 1.1 (old name ETV).

<p align="center">
  <img src="docs/screenshots/etv-menu.png" alt="Episode IPTV Player main menu: Channels, Favourites, Recent, TV guide, Archive, Search, Playlists, Settings" width="260">
</p>
<p align="center">
  <img src="docs/screenshots/etv-player-bar.png" alt="Episode IPTV Player bar: list, live, archive, TV guide, previous, rewind, pause, forward, next, favourite, camera, settings, stop" width="760">
</p>

## Build from source

You need JDK 17 and the Android SDK (platform 35).

```
./gradlew test                  # unit tests
./gradlew assembleV1Release     # Episode IPTV
./gradlew assembleV1cRelease    # Episode IPTV cam
```

The APK files appear in `app/build/outputs/apk/`. If `gradlew` is not executable after download, run `chmod +x gradlew` first.

| Build | Package | Launcher name |
|---|---|---|
| `v1` | `dev.tv.app` | Episode IPTV |
| `v1c` | `dev.tv.app.cam` | Episode IPTV cam |

## Privacy

- No account, no analytics, no server of the developer.
- The app connects to the playlist, guide and logo addresses that you add, and (cam build) to the camera addresses that you enter.
- **Updates:** the app connects to `api.github.com` when it checks for updates. This check is **on by default** at start (at most once a day), and you can turn it off in **Settings → Updates**. When you press **Download update**, the Android download manager saves the file from `github.com` and its file server to **Downloads**. The app reads the file only to check it and does not install it. The app sends no identifiers. It sends only the `User-Agent` header with the app version, for example `EpisodeIPTV/v1.2`. GitHub sees your IP address, as any web server does.
- **From a phone** and **Enter from a computer or phone** start a small web page in your local network only, while that screen is open.
- Playlists, favourites and settings stay on your device.

## License

[Mozilla Public License 2.0](LICENSE). If you change files of this project, the changed files stay under MPL 2.0 and you keep the copyright notices. © 2026 Episode Lab.
