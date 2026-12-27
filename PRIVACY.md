**English** · [Русский](PRIVACY.ru.md) · [Українська](PRIVACY.uk.md) · [Deutsch](PRIVACY.de.md) · [Français](PRIVACY.fr.md) · [Türkçe](PRIVACY.tr.md) · [Español](PRIVACY.es.md)

# Privacy

This page is about Episode IPTV 1.3 for Android, Mac, Windows and Linux.

## What the app does not do

- No account, no analytics, no advertising.
- The developer has no server for this app. The app sends nothing to the developer.

## Which addresses the app connects to

- **Your own addresses.** The app connects to the playlist, TV guide, logo and stream addresses in the playlists that you add, and to the camera or recorder addresses that you enter. These servers belong to your provider, to you or to other third parties. They see your IP address. When the app loads a playlist or a guide, it sends a fixed browser-like `User-Agent` header.
- **Update check: `api.github.com`.** The app asks GitHub for the latest release of this project (`/repos/Episode-lab/Episode-IPTV-Player/releases/latest`). The request has only two headers: `User-Agent` with the app version (for example `EpisodeIPTV/v1.3` or `EpisodeIPTVMac/1.3.0`) and `Accept`. It contains no identifiers. GitHub sees your IP address, as any web server does.
  - How often: **At start**, **Daily**, **Weekly** or **Off**, in **Settings → Updates**. The default is **Daily**. The **Check for updates** button checks at once.
  - Android: when you press **Download update**, the Android download manager saves the file from `github.com` and its file server to **Downloads**. The app reads the file only to check it and does not install it.
  - Mac, Windows and Linux: the app opens the release page in your browser. It downloads nothing.

## Local web page (Android only)

**From a phone** (add a playlist) and **Enter from a computer or phone** (camera setup) start a small web page on the device, in your local network only, while that screen is open. The page uses plain HTTP inside your network. The address has a random code. The camera page never shows the saved password.

## What is stored on your device

- Playlists, favourites, recent channels and settings stay on your device.
- Camera settings, including the login and the password that you enter, are stored on the device and are **not encrypted**. Android: in the private settings of the app; Android backup is off for this app. Mac: in the app settings. Windows and Linux: in the file `camera.properties` in the app data folder (Windows: `%APPDATA%\Episode IPTV`; Linux: `~/.local/share/episode-iptv`).
- The camera window can be turned off in **Settings → Cameras** (switch **Security camera**).

If you have questions, write to epiai.lab [at] gmail.com.
