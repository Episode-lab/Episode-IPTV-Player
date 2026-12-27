<img src="docs/icon.png" width="128" height="128" alt="Episode IPTV icon">

# Episode IPTV Player: IPTV player for Android, Mac, Windows and Linux

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![Platform: Windows 10/11 x64](https://img.shields.io/badge/Platform-Windows_10%2F11_x64-0078D6)
![Platform: Linux x86-64](https://img.shields.io/badge/Platform-Linux_x86--64-FCC624)
![Version: v1.4](https://img.shields.io/badge/Version-v1.4-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player is a free, open-source IPTV player for Android TV boxes, phones and tablets, for Mac, for Windows and for Linux.** It plays your own M3U and M3U8 playlists, with a TV guide and a catch-up archive (watch past programmes). A camera window shows CCTV cameras and recorders over RTSP next to the channel. The app is Episode IPTV on all four platforms. The interface has seven languages. The app contains **no channels and no playlists**: you add your own playlist from your provider.

**English** · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

[Site card](https://episode-lab.github.io/etv.html) · Part of [Episode Lab](https://episode-lab.github.io)

> **Disclaimer.** This is an experiment, published for information and for personal, non-commercial use. It is provided as is, without warranty. You are fully responsible for the content that you play and for following the rules of your provider and your country. Read [DISCLAIMER.md](DISCLAIMER.md). Privacy: [PRIVACY.md](PRIVACY.md).

## Download

| File | For | What it is |
|---|---|---|
| `Episode-IPTV-cam.apk` | Android 7.0 or newer, ARM 32/64-bit | Episode IPTV for Android TV boxes, phones and tablets, with the camera window. The file keeps its old name so that version 1.2 with camera can update itself. |
| `Episode-IPTV-for-Mac-1.4.0.dmg` | macOS 13 or newer, Intel and Apple Silicon | Episode IPTV for Mac. See [`mac/README.md`](mac/README.md). |
| `episode-iptv-1.4.0-x64.msi` | Windows 10 and 11, 64-bit | Episode IPTV for Windows. Includes VLC media player components by VideoLAN, licensed under LGPL/GPL; source: videolan.org. |
| `episode-iptv_1.4.0-1_amd64.deb` | Linux x86-64 (Ubuntu, Debian) | Episode IPTV for Linux. apt installs libvlc5, vlc-plugin-base and ffmpeg with it. |

All files are on the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) page.

> **The Android app without camera is no longer updated.** Version 1.2 of `Episode-IPTV.apk` (package `dev.tv.app`) gets no new versions. Install Episode IPTV 1.4 (`Episode-IPTV-cam.apk`) and add your playlist again. Playlists from the app without camera are not moved. The two apps can stay on the device together.

> **The installers are not code-signed.** Windows SmartScreen and macOS show a warning about an unidentified developer. Download the files only from the Releases page of this project. The steps are in [Install](#install).

<p align="center">
  <img src="docs/screenshots/etv13-mac-player.jpg" alt="Episode IPTV on Mac: a channel plays, the control bar is open" width="760">
</p>

## What is new in 1.4

- Phone remote: control the player from your phone's browser on the same home network. No app to install. On Android, Mac, Windows and Linux. See [Phone remote](#phone-remote).
- The camera window is always opaque: the channel no longer shows through the camera picture, whatever the panel transparency.
- Camera settings: new RTSP port field (usually 554). The address field takes only the recorder's IP address or host name; a web port or `http://` in it is ignored.
- Android: on the home screen, Back asks you to press it again before the app closes.
- Android: the camera test picture in Settings starts correctly when you open it right after closing the camera window.

## What was new in 1.3

- Windows and Linux (Ubuntu) versions: the same player as on Android, with mouse and keyboard.
- 7 interface languages: English, Russian, Ukrainian, German, French, Turkish, Spanish. The first launch is always in English; change the language in Settings.
- Preferred audio language: original or one of the 7 languages. The player picks the audio track in that language if the stream has one.
- Camera window on all platforms: watch an IP camera (Hikvision, Dahua or your own `rtsp://` link) in a small window over a channel, or swap them. The camera can be turned off in Settings.
- Android: one app for TV boxes and phones, with the camera built in.
- Side panel size and panel transparency.
- Return to the previous channel.
- Picture format for each channel.
- Update check frequency: at start, daily, weekly or off. The default is daily.
- Fixes (Android): no screen flicker after closing the camera window when the camera and the channel were swapped; switching between cameras is faster.

## Which device is supported

| Device | File | Notes |
|---|---|---|
| Android TV box or Android TV, Android 7.0 or newer | `Episode-IPTV-cam.apk` | Made for a remote or an air mouse. Earlier versions were checked on Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) and Allwinner H6 (Android 9). Version 1.4 was checked on the H618 box. |
| Android phone or tablet, Android 7.0 or newer | `Episode-IPTV-cam.apk` | The screens are laid out for a TV. They also work with touch. The app always runs in landscape. |
| Mac with Intel or Apple Silicon, macOS 13 Ventura or newer | `Episode-IPTV-for-Mac-1.4.0.dmg` | Universal build. macOS 12 and older are **not supported**. |
| PC with Windows 10 or 11, 64-bit | `episode-iptv-1.4.0-x64.msi` | VLC is inside the installer. No build for Windows on ARM. |
| PC with Linux x86-64 | `episode-iptv_1.4.0-1_amd64.deb` | Checked only on Ubuntu 26.04. No ARM64 build. |

## What it does

### Playlists

| Feature | Details |
|---|---|
| Ways to add | **From a file** and **From a link** on all platforms. **From a phone** on Android only: scan the QR code on the TV, then paste a link or send a file from the phone browser. On Mac, Windows and Linux you can also drop a file onto the window. |
| Links | Short links (for example bit.ly) work. The app follows redirects and simple intermediate pages. Page links of Google Drive, GitHub, Dropbox and Pastebin are changed to direct file links. You can leave out `http://`. |
| Formats | M3U and M3U8, also gzip-compressed. Old playlists in Windows-1251 are read correctly. Files up to 80 MB. |
| Several playlists | Keep several playlists and switch between them. A playlist from a link refreshes at app start when it is older than 24 hours, or by the **Refresh** button. |
| Files on Android 11 and newer | The built-in file list shows USB sticks and storage. If Android hides a file there, press **System file picker**. Some TV boxes have no system file picker; then use **From a link** or **From a phone**. |

### Channels

| Feature | Details |
|---|---|
| Groups and lists | Groups from the playlist, **All channels**, **Favourites** and **Recent**. |
| Search | Search channels by name and programmes in the TV guide. |
| Switching | Up and Down, Channel +/− and number keys. **Previous channel** returns to the channel you watched before (Android: the button on the player bar, the LAST key or a single 0; Mac, Windows and Linux: Backspace). |
| 18+ groups | Hidden by default. You can show them in the settings. |

### TV guide and archive

| Feature | Details |
|---|---|
| TV guide | XMLTV guide from the playlist link, or from your own link (also `.xml.gz`). |
| Archive (catch-up) | Watch past programmes when the provider supplies them. Supported catch-up types: `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| Archive of a twin channel | If a channel has no archive but a channel with the same name has one, the app offers that archive. |

### Player

| Feature | Details |
|---|---|
| Engines | Android: Media3 (ExoPlayer) and VLC; **Auto** switches to VLC when Media3 cannot play a format. Mac, Windows and Linux: VLC. |
| Tracks | Audio track, subtitles. Resolution choice on Android and Mac (see [Known limits](#known-limits)). |
| Preferred audio language | **As in the stream** or one of the 7 languages. The player picks the audio track in that language if the stream has one. The sound is not translated. |
| Picture format | Fit, Stretch, Zoom and crop, 16:9, 4:3. The format is kept separately for each channel. |
| Controls | Pause, rewind and forward, "Live" button. |
| Volume leveling | Optional. The loudness stays the same on all channels. |
| Stop timer | Stops playback after a set time without activity (on by default, 180 minutes). One minute before, it asks "Are you still watching?". |

### Look and languages

| Feature | Details |
|---|---|
| Home screen | Four layouts: menu with preview, grid, tiles, video first. |
| Panels | **Side panel size**: Large, Standard or Small. **Panel transparency**: Opaque, 25%, 50% or Transparent (Opaque by default). |
| Languages | English, Russian, Ukrainian, German, French, Turkish and Spanish, on all four platforms. The first start is always in English; change the language in **Settings → Look**. Some of the translations were made by an AI model and were not checked by native speakers. |
| Colours | Five accent colours. |

### Updates

| Feature | Details |
|---|---|
| Check for updates | **Settings → Updates**: installed version, **Check for updates** button, check frequency: **At start**, **Daily**, **Weekly** or **Off**. The default is **Daily**. |
| Android | A window shows the new version, short release notes and the file size. **Download update** gives the file to the Android download manager; the file goes to **Downloads**. Then the app checks the file: size, SHA-256 from the release, package name, version and signing key. You tap the file to install it; the app does not install anything itself. Playlists, favourites and settings are kept. |
| Mac, Windows, Linux | Windows and Linux: a window offers **Open release page** or **Remind later**. Mac: **Open Release Page** or **Later**. You download and install the new file yourself. |

## Camera window

The camera window is in the app on all four platforms. It is **on by default**. To turn it off, use the **Security camera** switch in **Settings → Cameras**. When it is off, the **Camera** button is hidden in the player bar.

<p align="center">
  <img src="docs/screenshots/etv13-mac-camera.png" alt="Episode IPTV on Mac: the camera window over a channel (test picture)" width="760">
</p>

| Feature | Details |
|---|---|
| Camera window | The **Camera** button in the player bar opens a small window over the channel. The channel keeps playing. |
| Swap | Swap the camera and the channel: the camera goes to full screen, and the channel goes to the small window. |
| Window buttons | Previous / next camera, swap, window size (three sizes), window position (four corners), close. |
| Devices | **Hikvision** and **Dahua** recorders and cameras, or **Own link** (`rtsp://…`). |
| Recorder address | IP address or host name of the recorder, for example `192.0.2.10`. The RTSP port is a separate field (usually 554). |
| Main stream / sub-stream | The small window uses the sub-stream. **Sharp picture in full screen** (off by default) uses the main stream when the camera is in full screen. |
| Connection | RTSP over TCP. **No sound**: the camera window plays no audio. |
| Login | One login and one password that you enter yourself. They are stored on the device and are **not encrypted**. |
| Enter from a computer or phone (Android only) | **Show address** starts a small web page on the box, in your local network only. It uses plain HTTP inside your network and stops when you close it, after 20 minutes, or when the app goes to the background. On Mac, Windows and Linux you type the fields in Settings. |

## Phone remote

<p align="center"><img src="docs/screenshots/etv14-remote.jpg" alt="Episode IPTV with the phone web remote" width="760"></p>

Control Episode IPTV from the browser on your phone. No app is needed. The phone and the player must be on the same home network (one router or Wi-Fi). The remote works only inside your home network: the player does not send anything to the internet.

**Open the remote panel in the player**

- Android TV box, phone or tablet, Windows, Linux: press the phone button at the bottom of the side menu, or open **Settings → Phone remote**. In the player, the menu also has **Connect remote**.
- Mac: choose **Connect remote** in the home menu or in the player menu, or open **Settings → Phone remote**.

The panel shows a QR code, the player's address and a code. The code works for 5 minutes, then a new one appears.

**Connect the phone**

1. Open the remote panel in the player.
2. Point the phone camera at the QR code and open the link.
3. The remote opens in the browser: on Android in Chrome, on iPhone in Safari.
4. Optional: add an icon to the home screen. Chrome on Android: menu **⋮ → Add to Home screen**. Safari on iPhone: **Share → Add to Home Screen**.

**What the remote does**: arrows and OK, Back, Menu, channel up and down, channel number, volume and mute, pause, rewind 30 s, live, channel list, TV guide, archive, favourite, camera, settings.

**Turn it off**: **Settings → Phone remote → Phone control**: **Off**. To disconnect one phone, use the **Connected phones** list on the same screen.

Up to 8 phones can be connected. If the remote shows **Not connected**, open the remote panel in the player and scan the new QR code.

## Install

### Android

1. Download `Episode-IPTV-cam.apk` from the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Copy the file to a USB stick, or download it directly on the device.
3. Allow installs from **unknown sources** for your file manager or browser. On Android 8 and newer Android asks for this when you open the file.
4. Open the file with a file manager and press **Install**.
5. **Google Play Protect** can show a warning for apps that are installed outside the store. If it appears for your own file from this release page, press **More details**, then **Install anyway**. Do not turn off Play Protect.
6. Open **Episode IPTV**. On the first screen choose **Add playlist**: **From a file**, **From a link**, or **From a phone** (scan the QR code).
7. Choose a channel and press **OK**. Press **OK** again for full screen.

**Update from 1.2.** Version 1.2 with camera (`Episode IPTV cam`, package `dev.tv.app.cam`) updates in place: use **Settings → Updates**, or install `Episode-IPTV-cam.apk` over it. Your data is kept. After the update the name on the screen is "Episode IPTV". The app without camera (`dev.tv.app`) is a separate app: see the note under [Download](#download).

**Signing.** The APK is signed with a debug key, the same key as the earlier versions. It is made for your own device, not for an app store.

Install with a computer (ADB):

```
adb connect <box-address>:5555
adb install -r Episode-IPTV-cam.apk
```

### Mac

1. Download `Episode-IPTV-for-Mac-1.4.0.dmg` from the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) and open it.
2. Drag **Episode IPTV** to **Applications**. If you have the older app "Episode IPTV for Mac", you can delete it after that; your settings stay.
3. At the first start macOS warns about an unidentified developer. Right-click the app and choose **Open**, or open **System Settings → Privacy & Security** and choose **Open Anyway**.
4. Add your playlist from a file or a link.

More: [`mac/README.md`](mac/README.md).

### Windows

1. Download `episode-iptv-1.4.0-x64.msi` from the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) and open it. You do not need to install VLC: it is inside the installer.
2. If SmartScreen shows "Windows protected your PC", choose **More info**, then **Run anyway**.
3. Open Episode IPTV from **Start → Episode Lab → Episode IPTV** or from the desktop shortcut, and add your playlist.

### Linux

1. Download `episode-iptv_1.4.0-1_amd64.deb` from the [latest release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Install it with apt: `sudo apt install ./episode-iptv_1.4.0-1_amd64.deb`. apt also installs libvlc5, vlc-plugin-base and ffmpeg.
3. Open Episode IPTV from the app menu and add your playlist.

## Requirements

| Platform | Requirements |
|---|---|
| Android | Android 7.0 or newer (API 24); the app targets Android 15 (API 35). ARM processor: 32-bit (`armeabi-v7a`) or 64-bit (`arm64-v8a`), both in one APK. It does **not** install on x86 devices. |
| Mac | macOS 13 Ventura or newer. Intel or Apple Silicon. |
| Windows | Windows 10 or 11, 64-bit (x64). Includes VLC media player components by VideoLAN, licensed under LGPL/GPL; source: videolan.org. |
| Linux | x86-64, a Debian-based system with apt (Ubuntu, Debian). Packages libvlc5, vlc-plugin-base and ffmpeg. Checked only on Ubuntu 26.04. |

## Platform differences

The four apps share the screens and most functions. These are the differences:

| Function | Android | Mac | Windows | Linux |
|---|---|---|---|---|
| Engines | Media3 and VLC | VLC | VLC | VLC |
| Playlist from a phone (QR code) | yes | no | no | no |
| Camera setup from a phone or computer (web page) | yes | no | no | no |
| Resolution choice in the player | yes | yes | no (see Known limits) | no (see Known limits) |
| Hardware / software decoding choice | yes | yes | yes | no (software decoding) |
| Audio output (standard / direct to receiver), TV display mode | yes | no | no | no |
| Update | downloads the APK; you install it | opens the release page | opens the release page | opens the release page |
| Control | remote, air mouse, touch | keyboard and mouse, menu bar | keyboard and mouse | keyboard and mouse |

## Known limits

- Final files: the MSI was installed and started on Windows 10 in a virtual machine without a system VLC (the VLC inside the installer was used); video was checked in a trial build from the same code. The deb was started without installing it; video on Linux was checked in a trial build from the same code. The DMG was started in demo mode; the APK was run on an Android 14 emulator, not on a TV box.
- The update from 1.2 inside the app was not run on any platform.
- Windows: sound, hardware decoding and start with Windows were not checked. Only the English interface was checked on Windows.
- Windows and Linux: resolution choice is not available yet.
- Linux: checked only on Ubuntu 26.04.
- The archive (catch-up) was not checked with real channels on Mac, Windows and Linux.
- The camera window has no sound.
- The interface translations were checked on screen only in part.

## Need a playlist?

The app has no playlists of its own. It was tested with a playlist provider that offers a free trial period. Partner link: https://episode-lab.github.io/go/iptv/

## Screenshots

The app shows no channels of its own. The screenshots use public test streams.

<p align="center">
  <img src="docs/screenshots/etv13-android-player.jpg" alt="Episode IPTV on Android: a channel plays" width="760">
</p>
<p align="center">Android: a channel plays.</p>

| Mac: Settings, Look | Linux (Ubuntu) | Windows 10 |
|---|---|---|
| ![Episode IPTV on Mac: Settings, Look: language, home screen, panel size and transparency](docs/screenshots/etv13-mac-settings-language.jpg) | ![Episode IPTV on Linux (Ubuntu): a channel plays](docs/screenshots/etv13-linux-player.png) | ![Episode IPTV on Windows 10: a channel plays](docs/screenshots/etv13-windows-player.jpg) |

Android settings sections (earlier version):

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Episode IPTV settings on an Android TV box: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

Demo video in the screenshots: Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Build from source

**Android.** You need JDK 17 and the Android SDK (platform 35).

```
./gradlew test                  # unit tests
./gradlew assembleV1cRelease    # Episode IPTV (Episode-IPTV-cam.apk)
```

The APK files appear in `app/build/outputs/apk/`. If `gradlew` is not executable after download, run `chmod +x gradlew` first. The build `v1` (package `dev.tv.app`, without camera) is still in the code, but it is no longer released.

| Build | Package | Launcher name |
|---|---|---|
| `v1c` | `dev.tv.app.cam` | Episode IPTV |
| `v1` (not released) | `dev.tv.app` | Episode IPTV |

**Windows and Linux.** The code is in `desktop/` (Kotlin, Compose Multiplatform, vlcj). You need JDK 17. Build on the target system:

```
cd desktop
./gradlew packageReleaseDeb     # Linux: .deb (needs dpkg-deb)
gradlew.bat packageReleaseMsi   # Windows: .msi
```

**Mac.** See [`mac/README.md`](mac/README.md).

## Privacy

No account, no analytics, no server of the developer. The app connects to the playlist, guide, logo and camera addresses that you add, and to `api.github.com` for the update check. Details: [PRIVACY.md](PRIVACY.md).

## License

[Mozilla Public License 2.0](LICENSE). If you change files of this project, the changed files stay under MPL 2.0 and you keep the copyright notices. © 2026 Episode Lab.

Third-party components and their licences: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).
