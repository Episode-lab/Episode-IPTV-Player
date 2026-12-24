<img src="docs/icon.png" width="128" height="128" alt="Episode-IPTV-Symbol">

# Episode IPTV Player: IPTV-Player für Android-TV-Box und Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: ARM 32 and 64-bit](https://img.shields.io/badge/CPU-armeabi--v7a_%7C_arm64--v8a-blue)
![Version: v1.2](https://img.shields.io/badge/Version-v1.2-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player ist ein kostenloser Open-Source-IPTV-Player für Android-TV-Boxen und für den Mac.** Er spielt Ihre eigenen M3U- und M3U8-Playlists ab, mit einem TV-Programm und einem Catch-up-Archiv (vergangene Sendungen ansehen). Die Cam-Version fügt ein Kamerafenster hinzu: Es zeigt neben dem Kanal Überwachungskameras und Rekorder über RTSP. Der Player ist für eine TV-Fernbedienung und eine Air-Maus gemacht. Die App enthält **keine Kanäle und keine Playlists**: Sie fügen Ihre eigene Playlist von Ihrem Anbieter hinzu.

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · **Deutsch** · [Français](README.fr.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

[Seitenkarte](https://episode-lab.github.io/etv.html) · Teil von [Episode Lab](https://episode-lab.github.io)

> **Haftungsausschluss.** Dies ist ein Experiment, veröffentlicht zur Information und zur persönlichen, nicht kommerziellen Nutzung. Es wird ohne Gewähr bereitgestellt, wie es ist. Sie sind allein verantwortlich für die Inhalte, die Sie abspielen, und für die Einhaltung der Regeln Ihres Anbieters und Ihres Landes. Lesen Sie [DISCLAIMER.md](DISCLAIMER.de.md).

## Download

| Datei | Für | Was es ist |
|---|---|---|
| `Episode-IPTV.apk` | Android 7.0 oder neuer | Der Player. |
| `Episode-IPTV-cam.apk` | Android 7.0 oder neuer | Derselbe Player und ein Fenster für IP-Kameras und Rekorder. |
| `Episode-IPTV-for-Mac-1.2.0.dmg` | macOS 13 oder neuer | Der Player für den Mac (Intel und Apple Silicon). Siehe [`mac/README.md`](mac/README.md). |

Alle Dateien finden Sie auf der Seite des [neuesten Releases](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest). Die Releases v1.0 und v1.1 verwendeten die alten Namen `ETV.apk`, `ETV-cam.apk` und `ETV-for-Mac-…`.

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Einstellungen von Episode IPTV Player auf einer Android-TV-Box: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

## Welche Geräte werden unterstützt

| Gerät | App | Hinweise |
|---|---|---|
| Android-TV-Box oder Android TV, Android 7.0 oder neuer | Episode IPTV, Episode IPTV cam | Für Fernbedienung oder Air-Maus gemacht. Getestet auf Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) und Allwinner H6 (Android 9). |
| Android-Smartphone oder -Tablet, Android 7.0 oder neuer | Episode IPTV, Episode IPTV cam | Die Bildschirme sind für ein TV-Gerät gestaltet. Sie funktionieren auch mit Touch. Die App läuft immer im Querformat. |
| Mac mit Intel oder Apple Silicon, macOS 13 Ventura oder neuer | Episode IPTV for Mac | Universal-Build. macOS 12 und älter werden **nicht unterstützt**. |

## Was es kann

### Playlists

| Funktion | Details |
|---|---|
| Drei Wege zum Hinzufügen | **From a file** (USB-Stick oder Speicher), **From a link** oder **From a phone**: Scannen Sie den QR-Code auf dem TV und fügen Sie dann einen Link ein oder senden Sie eine Datei aus dem Browser des Smartphones. |
| Links | Kurzlinks (zum Beispiel bit.ly) funktionieren. Die App folgt Weiterleitungen und einfachen Zwischenseiten. Seitenlinks von Google Drive, GitHub, Dropbox und Pastebin werden in direkte Dateilinks umgewandelt. Sie können `http://` weglassen. |
| Formate | M3U und M3U8, auch mit gzip komprimiert. Alte Playlists in Windows-1251 werden richtig gelesen. Dateien bis 80 MB. |
| Mehrere Playlists | Behalten Sie mehrere Playlists und wechseln Sie zwischen ihnen. Eine Playlist von einem Link wird einmal am Tag im Hintergrund aktualisiert oder mit der Schaltfläche **Refresh**. |
| Dateien ab Android 11 | Die eingebaute Dateiliste zeigt USB-Sticks und Speicher. Wenn Android dort eine Datei verbirgt, drücken Sie **System file picker**. Manche TV-Boxen haben keine System-Dateiauswahl; verwenden Sie dann **From a link** oder **From a phone**. |

### Kanäle

| Funktion | Details |
|---|---|
| Gruppen und Listen | Gruppen aus der Playlist, **All channels**, **Favourites** (halten Sie OK auf einem Kanal) und **Recent** (die letzten 40 Kanäle). |
| Suche | Suche nach Kanälen über den Namen und nach Sendungen im TV-Programm (8 Tage zurück, 2 Tage voraus). |
| Umschalten | Auf und Ab, Channel +/− und die Zifferntasten der Fernbedienung. |
| Gruppen ab 18 | Standardmäßig verborgen. Sie können sie in den Einstellungen anzeigen. |

### TV-Programm und Archiv

| Funktion | Details |
|---|---|
| TV-Programm | XMLTV-Programm vom Playlist-Link oder von Ihrem eigenen Link (auch `.xml.gz`). Es wird alle 12 Stunden aktualisiert. |
| Archiv (Catch-up) | Vergangene Sendungen ansehen, wenn der Anbieter sie bereitstellt. Unterstützte Catch-up-Typen: `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| Archiv eines Zwillingskanals | Hat ein Kanal kein Archiv, aber ein Kanal mit demselben Namen hat eines, bietet die App dieses Archiv an. |

### Player

| Funktion | Details |
|---|---|
| Zwei Engines | Media3 (ExoPlayer) und VLC. **Auto** wechselt zu VLC, wenn Media3 ein Format nicht abspielen kann. |
| Spuren | Tonspur, bevorzugte Tonsprache, Untertitel, Auflösung. Die Auflösung **Auto** folgt der Verbindungsgeschwindigkeit. |
| Steuerung | Pause, Rück- und Vorlauf mit einer Sprungweite von 10 s, 30 s, 1 min oder 5 min, Schaltfläche "Live". Links und Rechts ändern die Lautstärke, solange die Leiste verborgen ist. |
| Puffer | Ein größerer Puffer für langsames Internet: Der Kanal startet langsamer, hängt aber seltener. |
| Stopp-Timer | Beendet die Wiedergabe nach einer eingestellten Zeit ohne Aktivität von Fernbedienung oder Maus. Eine Minute vorher fragt er "Are you still watching?". |

### Bild und Ton

| Funktion | Details |
|---|---|
| TV-Modus | Die Box kann den TV für 4K-Kanäle auf 4K umschalten und auch die Bildrate anpassen. Das funktioniert nur, wenn die Box mehrere Anzeigemodi meldet. |
| Video-Decoder | Hardware (Standard) oder Software, für Kanäle mit Blockbildung oder schwarzem Bild. |
| Bildformat | Fit, Stretch, Zoom and crop, 16:9, 4:3. |
| Audioausgang | **Standard**: Die Box dekodiert den Ton und mischt 5.1 und 7.1 auf Stereo herunter. **Direct**: Dolby und DTS gehen unverändert an den Receiver. |
| Lautstärkeangleichung | Optional. Die Lautstärke bleibt auf allen Kanälen gleich. |

### Aussehen und Start

| Funktion | Details |
|---|---|
| Startbildschirm | Vier Layouts: Menü mit Vorschau, Raster (6 bis 10 Kanäle pro Zeile), Kacheln, Video zuerst. |
| Farben und Sprachen | Fünf Akzentfarben. Englisch, Russisch und Ukrainisch. |
| Start | Beim Start den letzten Kanal abspielen. **Start with the box**: Die App öffnet sich, nachdem die Box eingeschaltet wurde. Dafür fragen Android 10 und neuer nach der Erlaubnis für "Display over other apps". |

### Updates

| Funktion | Details |
|---|---|
| Update-Prüfung | Einstellungsbereich **Updates**: installierte Version, Schaltfläche **Check for updates**, Schalter **Check at start**. |
| Prüfung beim Start | Standardmäßig eingeschaltet. Die App prüft GitHub beim Start, höchstens einmal am Tag. Sie können das abschalten. |
| Neue Version | Ein Fenster über allen Bildschirmen zeigt die neue Version, kurze Versionshinweise und die Dateigröße. **Download update** übergibt die Datei an den Android-Download-Manager. Die Datei landet im Ordner **Downloads** (Android 7–9: der App-Ordner im Gerätespeicher), mit einer Download-Benachrichtigung. Danach prüft die App die Datei: Größe, SHA-256 aus dem Release, Paketname, Version und Signaturschlüssel. Schlägt die Prüfung fehl, löscht die App die Datei und zeigt den Fehler an. **Remind later** blendet das Fenster für 24 Stunden aus. **Open release page** öffnet das Release im Browser. |
| Installation | Die App lädt die Datei herunter; Sie tippen sie an, um sie zu installieren. Öffnen Sie die Download-Benachrichtigung oder die App **Downloads** und tippen Sie die Datei an. Die App installiert nichts und öffnet das Installationsprogramm nicht selbst. Android kann Sie einmal bitten, Installationen aus der App zu erlauben, die die Datei öffnet (zum Beispiel Files oder Downloads). Öffnen Sie die Datei auf einer TV-Box ohne App Downloads in einem Dateimanager. |
| Ihre Daten | Playlists, Favoriten, zuletzt gesehene Kanäle, Einstellungen und Kameraeinstellungen bleiben erhalten. Das funktioniert, weil Paketname und Signaturschlüssel gleich bleiben. |

### Kameras (Episode IPTV cam)

Siehe [Kamerafenster](#kamerafenster-episode-iptv-cam) weiter unten.

### Mac

Episode IPTV for Mac ist ein einfacherer Player: Playlists aus einer Datei oder von einem Link, Gruppen, Suche, Favoriten, XMLTV-Programm, Tonspuren, Vollbild und Tastatursteuerung. Er hat kein Archiv und kein Kamerafenster. Details: [`mac/README.md`](mac/README.md).

## Kamerafenster (Episode IPTV cam)

Die Version `Episode IPTV cam` fügt ein Fenster für IP-Kameras und Videorekorder hinzu. Die normale Version `Episode IPTV` enthält keinen Kameracode.

| Funktion | Details |
|---|---|
| Kamerafenster | Die Schaltfläche **Camera** in der Player-Leiste öffnet ein kleines Fenster über dem Kanal. Der Kanal wird weiter abgespielt. |
| Tauschen | Klicken Sie auf das Fenster oder halten Sie die Schaltfläche **Camera**: Die Kamera geht in den Vollbildmodus, der Kanal ins kleine Fenster. **Back** bringt den Kanal zurück in den Vollbildmodus. |
| Fensterschaltflächen | Vorherige / nächste Kamera, Tauschen, Fenstergröße (klein, mittel, groß), Fensterposition (vier Ecken), Schließen. |
| Geräte | **Hikvision**- und **Dahua**-Rekorder und -Kameras oder **Own link**. |
| Rekorderadresse | Adresse und Port des Rekorders, zum Beispiel `192.0.2.10`. Ohne Port verwendet die App 554. |
| Kameranummern | Ein Textfeld, zum Beispiel `1-4` oder `1,2,5`. Leer bedeutet `1-4`. Nummern von 1 bis 64. |
| Stream-Pfade | Hikvision: `/Streaming/Channels/N01` (Hauptstream) und `/Streaming/Channels/N02` (Substream). Dahua: `/cam/realmonitor?channel=N&subtype=0` (Haupt) und `subtype=1` (Sub). |
| Eigene Links | Links `rtsp://…`, einer pro Kamera, getrennt durch Leerzeichen, Zeilenumbrüche oder Kommas. |
| Anmeldung | Ein Benutzername und ein Passwort für alle Kameras des Rekorders. Sie geben sie selbst ein. |
| Hauptstream / Substream | Das kleine Fenster verwendet den leichten Substream mit Software-Dekodierung, damit der Hardware-Decoder beim Kanal bleibt. **Sharp picture in full screen** (standardmäßig aus) verwendet den Hauptstream, wenn die Kamera im Vollbild ist. |
| Verbindung | RTSP über TCP durch LibVLC, ohne Ton. Antwortet die Kamera nicht, versucht die App es alle 5 Sekunden erneut. Der Stream endet, wenn das Fenster geschlossen wird oder die App in den Hintergrund geht. |
| Test | **Test** unter **Settings → Cameras** speichert die Felder und zeigt die erste Kamera in einer Vorschau. |
| Eingabe vom Computer oder Smartphone | **Show address** startet auf der Box eine kleine Webseite, nur in Ihrem lokalen Netzwerk. Öffnen Sie die Adresse in einem Browser im selben Netzwerk und füllen Sie dort die Felder aus. Die Adresse enthält einen Zufallscode. Die Seite zeigt nie das gespeicherte Passwort. Sie endet, wenn Sie **Close** drücken, nach 20 Minuten oder wenn die App in den Hintergrund geht. Die Seite verwendet in Ihrem Netzwerk einfaches HTTP. |
| Wo das Passwort liegt | In den privaten Einstellungen der App auf der Box. Es ist **nicht verschlüsselt**. Das Android-Backup ist für diese App ausgeschaltet, deshalb gelangt das Passwort nicht in ein Cloud-Backup. |

## APK installieren

1. Laden Sie `Episode-IPTV.apk` (oder `Episode-IPTV-cam.apk`) vom [neuesten Release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) herunter.
2. Kopieren Sie die Datei auf einen USB-Stick oder laden Sie sie direkt auf dem Gerät herunter.
3. Erlauben Sie Installationen aus **unknown sources** für Ihren Dateimanager oder Browser. Ab Android 8 fragt Android danach, wenn Sie die Datei öffnen. Der Name dieses Schalters unterscheidet sich je nach Gerät.
4. Öffnen Sie die Datei mit einem Dateimanager und drücken Sie **Install**.
5. **Google Play Protect** kann für Apps, die außerhalb des Stores installiert werden, eine Warnung anzeigen. Lesen Sie die Warnung. Erscheint sie weiterhin und die Datei ist Ihre eigene, vertrauenswürdige Datei von dieser Release-Seite, drücken Sie **More details** und dann **Install anyway**. Schalten Sie Play Protect nicht aus.
6. Öffnen Sie **Episode IPTV**. Wählen Sie auf dem ersten Bildschirm **Add playlist**.
7. Fügen Sie Ihre Playlist hinzu: **From a file**, **From a link** oder **From a phone** (scannen Sie den QR-Code mit der Smartphone-Kamera).
8. Wählen Sie einen Kanal und drücken Sie **OK**. Drücken Sie erneut **OK** für den Vollbildmodus.

**Aktualisieren.** Verwenden Sie **Settings → Updates** in der App oder installieren Sie die neue APK über die alte. Installieren Sie dieselbe Version: `Episode-IPTV.apk` über `Episode IPTV` (oder das alte `ETV`), `Episode-IPTV-cam.apk` über `Episode IPTV cam` (oder das alte `ETV cam`). Ihre Daten bleiben erhalten. Die beiden Versionen sind getrennte Apps mit getrennten Daten: Sie teilen weder Playlists noch Einstellungen.

**Signierung.** Die APK ist mit einem Debug-Schlüssel signiert, demselben Schlüssel wie v1.0 und v1.1. Sie ist für Ihr eigenes Gerät gemacht, nicht für einen App-Store. Da der Schlüssel derselbe ist, wird die neue Version über die alte installiert und behält Ihre Daten.

### Mit einem Computer installieren (ADB)

```
adb connect <box-address>:5555
adb install -r Episode-IPTV.apk
```

## Voraussetzungen

- **Android 7.0 oder neuer** (API 24). Die App zielt auf Android 15 (API 35).
- **ARM-Prozessor**: 32 Bit (`armeabi-v7a`) oder 64 Bit (`arm64-v8a`). Eine APK enthält beide. Sie lässt sich auf x86-Geräten **nicht** installieren.
- Getestet auf TV-Boxen: Amlogic S905W2 (Android 11), Allwinner H618 (Android 12), Allwinner H6 (Android 9).
- Mac: macOS 13 Ventura oder neuer, siehe [`mac/README.md`](mac/README.md).

## Sie brauchen eine Playlist?

Die App hat keine eigenen Playlists. Sie wurde mit einem Playlist-Anbieter getestet, der einen kostenlosen Testzeitraum anbietet. Partnerlink: https://episode-lab.github.io/go/iptv/

## Screenshots

Die App zeigt keine eigenen Kanäle. Die Screenshots zeigen Version 1.1 (alter Name ETV).

<p align="center">
  <img src="docs/screenshots/etv-menu.png" alt="Hauptmenü von Episode IPTV Player: Channels, Favourites, Recent, TV guide, Archive, Search, Playlists, Settings" width="260">
</p>
<p align="center">
  <img src="docs/screenshots/etv-player-bar.png" alt="Leiste von Episode IPTV Player: Liste, Live, Archiv, TV-Programm, zurück, Rücklauf, Pause, Vorlauf, weiter, Favorit, Kamera, Einstellungen, Stopp" width="760">
</p>

## Aus dem Quellcode bauen

Sie benötigen JDK 17 und das Android SDK (platform 35).

```
./gradlew test                  # unit tests
./gradlew assembleV1Release     # Episode IPTV
./gradlew assembleV1cRelease    # Episode IPTV cam
```

Die APK-Dateien erscheinen in `app/build/outputs/apk/`. Wenn `gradlew` nach dem Download nicht ausführbar ist, führen Sie zuerst `chmod +x gradlew` aus.

| Build | Paket | Name im Launcher |
|---|---|---|
| `v1` | `dev.tv.app` | Episode IPTV |
| `v1c` | `dev.tv.app.cam` | Episode IPTV cam |

## Datenschutz

- Kein Konto, keine Analyse, kein Server des Entwicklers.
- Die App verbindet sich mit den Adressen von Playlist, Programm und Logos, die Sie hinzufügen, und (Cam-Version) mit den Kameraadressen, die Sie eingeben.
- **Updates:** Die App verbindet sich mit `api.github.com`, wenn sie nach Updates sucht. Diese Prüfung ist beim Start **standardmäßig eingeschaltet** (höchstens einmal am Tag), und Sie können sie unter **Settings → Updates** abschalten. Wenn Sie **Download update** drücken, speichert der Android-Download-Manager die Datei von `github.com` und dessen Dateiserver in **Downloads**. Die App liest die Datei nur, um sie zu prüfen, und installiert sie nicht. Die App sendet keine Kennungen. Sie sendet nur den Header `User-Agent` mit der App-Version, zum Beispiel `EpisodeIPTV/v1.2`. GitHub sieht Ihre IP-Adresse, wie jeder Webserver.
- **From a phone** und **Enter from a computer or phone** starten eine kleine Webseite nur in Ihrem lokalen Netzwerk, solange dieser Bildschirm geöffnet ist.
- Playlists, Favoriten und Einstellungen bleiben auf Ihrem Gerät.

## Lizenz

[Mozilla Public License 2.0](LICENSE). Wenn Sie Dateien dieses Projekts ändern, bleiben die geänderten Dateien unter MPL 2.0, und Sie behalten die Urheberrechtshinweise bei. © 2026 Episode Lab.

> **Zur Übersetzung.** Diese Seite wurde von einem KI-Modell übersetzt und kann Fehler enthalten. Wenn Sie einen Fehler finden, schreiben Sie an epiai.lab@gmail.com oder [eröffnen Sie ein Issue auf GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) und geben Sie die Stelle an.
