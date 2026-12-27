<img src="docs/icon.png" width="128" height="128" alt="Episode-IPTV-Symbol">

# Episode IPTV Player: IPTV-Player für Android, Mac, Windows und Linux

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![Platform: Windows 10/11 x64](https://img.shields.io/badge/Platform-Windows_10%2F11_x64-0078D6)
![Platform: Linux x86-64](https://img.shields.io/badge/Platform-Linux_x86--64-FCC624)
![Version: v1.4](https://img.shields.io/badge/Version-v1.4-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player ist ein kostenloser Open-Source-IPTV-Player für Android-TV-Boxen, Smartphones und Tablets, für den Mac, für Windows und für Linux.** Er spielt Ihre eigenen M3U- und M3U8-Playlists ab, mit einem TV-Programm und einem Catch-up-Archiv (vergangene Sendungen ansehen). Ein Kamerafenster zeigt neben dem Kanal Überwachungskameras und Rekorder über RTSP. Die App ist auf allen vier Plattformen Episode IPTV. Die Oberfläche gibt es in sieben Sprachen. Die App enthält **keine Kanäle und keine Playlists**: Sie fügen Ihre eigene Playlist von Ihrem Anbieter hinzu.

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · **Deutsch** · [Français](README.fr.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

[Seitenkarte](https://episode-lab.github.io/etv.html) · Teil von [Episode Lab](https://episode-lab.github.io)

> **Haftungsausschluss.** Dies ist ein Experiment, veröffentlicht zur Information und zur persönlichen, nicht kommerziellen Nutzung. Es wird ohne Gewähr bereitgestellt, wie es ist. Sie sind allein verantwortlich für die Inhalte, die Sie abspielen, und für die Einhaltung der Regeln Ihres Anbieters und Ihres Landes. Lesen Sie [DISCLAIMER.de.md](DISCLAIMER.de.md). Datenschutz: [PRIVACY.de.md](PRIVACY.de.md).

## Download

| Datei | Für | Was es ist |
|---|---|---|
| `Episode-IPTV-cam.apk` | Android 7.0 oder neuer, ARM 32/64 Bit | Episode IPTV für Android-TV-Boxen, Smartphones und Tablets, mit dem Kamerafenster. Die Datei behält ihren alten Namen, damit sich Version 1.2 mit Kamera selbst aktualisieren kann. |
| `Episode-IPTV-for-Mac-1.4.0.dmg` | macOS 13 oder neuer, Intel und Apple Silicon | Episode IPTV for Mac. Siehe [`mac/README.de.md`](mac/README.de.md). |
| `episode-iptv-1.4.0-x64.msi` | Windows 10 und 11, 64 Bit | Episode IPTV für Windows. Enthält Komponenten des VLC media player von VideoLAN, lizenziert unter LGPL/GPL; Quelle: videolan.org. |
| `episode-iptv_1.4.0-1_amd64.deb` | Linux x86-64 (Ubuntu, Debian) | Episode IPTV für Linux. apt installiert libvlc5, vlc-plugin-base und ffmpeg mit. |

Alle Dateien finden Sie auf der Seite des [neuesten Releases](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).

> **Die Android-App ohne Kamera wird nicht mehr aktualisiert.** Für Version 1.2 von `Episode-IPTV.apk` (Paket `dev.tv.app`) erscheinen keine neuen Versionen. Installieren Sie Episode IPTV 1.4 (`Episode-IPTV-cam.apk`) und fügen Sie Ihre Playlist erneut hinzu. Playlists aus der App ohne Kamera werden nicht übernommen. Die beiden Apps können zusammen auf dem Gerät bleiben.

> **Die Installationsdateien sind nicht codesigniert.** Windows SmartScreen und macOS zeigen eine Warnung wegen eines nicht identifizierten Entwicklers. Laden Sie die Dateien nur von der Releases-Seite dieses Projekts herunter. Die Schritte stehen unter [Installation](#installation).

<p align="center">
  <img src="docs/screenshots/etv13-mac-player.jpg" alt="Episode IPTV auf dem Mac: ein Kanal läuft, die Steuerleiste ist geöffnet" width="760">
</p>

## Was ist neu in 1.4

- Handy-Fernbedienung: Steuern Sie den Player über den Browser Ihres Handys im selben Heimnetz. Sie müssen keine App installieren. Auf Android, Mac, Windows und Linux. Siehe [Handy-Fernbedienung](#handy-fernbedienung).
- Das Kamerafenster ist immer deckend: Der Kanal scheint nicht mehr durch das Kamerabild, unabhängig von der Panel-Transparenz.
- Kameraeinstellungen: neues Feld RTSP-Port (meist 554). Das Adressfeld nimmt nur die IP-Adresse oder den Hostnamen des Rekorders an; ein Web-Port oder `http://` darin wird ignoriert.
- Android: Auf dem Startbildschirm bittet Zurück darum, die Taste noch einmal zu drücken, bevor die App sich schließt.
- Android: Das Testbild der Kamera in den Einstellungen startet richtig, wenn Sie es direkt nach dem Schließen des Kamerafensters öffnen.

## Was war neu in 1.3

- Versionen für Windows und Linux (Ubuntu): derselbe Player wie auf Android, mit Maus und Tastatur.
- 7 Sprachen der Oberfläche: Englisch, Russisch, Ukrainisch, Deutsch, Französisch, Türkisch, Spanisch. Der erste Start ist immer auf Englisch; die Sprache ändern Sie in den Einstellungen.
- Bevorzugte Audiosprache: Original oder eine der 7 Sprachen. Der Player wählt die Tonspur in dieser Sprache, wenn der Stream eine hat.
- Kamerafenster auf allen Plattformen: eine IP-Kamera (Hikvision, Dahua oder ein eigener `rtsp://`-Link) in einem kleinen Fenster über dem Kanal oder umgekehrt. Die Kamera lässt sich in den Einstellungen ausschalten.
- Android: eine App für TV-Boxen und Smartphones, mit eingebauter Kamera.
- Größe der Seitenpanels und Panel-Transparenz.
- Zurück zum vorherigen Kanal.
- Bildformat für jeden Kanal.
- Häufigkeit der Update-Prüfung: beim Start, täglich, wöchentlich oder aus. Standard ist täglich.
- Fehlerbehebungen (Android): kein Bildschirmflackern mehr nach dem Schließen des Kamerafensters, wenn Kamera und Kanal vertauscht waren; der Wechsel zwischen Kameras ist schneller.

## Welche Geräte werden unterstützt

| Gerät | Datei | Hinweise |
|---|---|---|
| Android-TV-Box oder Android TV, Android 7.0 oder neuer | `Episode-IPTV-cam.apk` | Für Fernbedienung oder Air-Maus gemacht. Frühere Versionen wurden auf Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) und Allwinner H6 (Android 9) geprüft. Version 1.4 wurde auf der H618-Box geprüft. |
| Android-Smartphone oder -Tablet, Android 7.0 oder neuer | `Episode-IPTV-cam.apk` | Die Bildschirme sind für ein TV-Gerät gestaltet. Sie funktionieren auch mit Touch. Die App läuft immer im Querformat. |
| Mac mit Intel oder Apple Silicon, macOS 13 Ventura oder neuer | `Episode-IPTV-for-Mac-1.4.0.dmg` | Universal-Build. macOS 12 und älter werden **nicht unterstützt**. |
| PC mit Windows 10 oder 11, 64 Bit | `episode-iptv-1.4.0-x64.msi` | VLC ist im Installer enthalten. Es gibt keinen Build für Windows auf ARM. |
| PC mit Linux x86-64 | `episode-iptv_1.4.0-1_amd64.deb` | Nur unter Ubuntu 26.04 geprüft. Es gibt keinen ARM64-Build. |

## Was die App kann

### Playlists

| Funktion | Details |
|---|---|
| Wege zum Hinzufügen | **Aus Datei** und **Per Link** auf allen Plattformen. **Vom Handy** nur unter Android: Scannen Sie den QR-Code auf dem TV und fügen Sie dann einen Link ein oder senden Sie eine Datei aus dem Browser des Smartphones. Auf Mac, Windows und Linux können Sie auch eine Datei auf das Fenster ziehen. |
| Links | Kurzlinks (zum Beispiel bit.ly) funktionieren. Die App folgt Weiterleitungen und einfachen Zwischenseiten. Seitenlinks von Google Drive, GitHub, Dropbox und Pastebin werden in direkte Dateilinks umgewandelt. Sie können `http://` weglassen. |
| Formate | M3U und M3U8, auch mit gzip komprimiert. Alte Playlists in Windows-1251 werden richtig gelesen. Dateien bis 80 MB. |
| Mehrere Playlists | Behalten Sie mehrere Playlists und wechseln Sie zwischen ihnen. Eine Playlist von einem Link wird beim Start der App aktualisiert, wenn sie älter als 24 Stunden ist, oder mit der Schaltfläche **Aktualisieren**. |
| Dateien ab Android 11 | Die eingebaute Dateiliste zeigt USB-Sticks und Speicher. Wenn Android dort eine Datei verbirgt, drücken Sie **Systemdateiauswahl**. Manche TV-Boxen haben keine System-Dateiauswahl; verwenden Sie dann **Per Link** oder **Vom Handy**. |

### Kanäle

| Funktion | Details |
|---|---|
| Gruppen und Listen | Gruppen aus der Playlist, **Alle Kanäle**, **Favoriten** und **Zuletzt**. |
| Suche | Suche nach Kanälen über den Namen und nach Sendungen im TV-Programm. |
| Umschalten | Auf und Ab, Channel +/− und die Zifferntasten. **Vorheriger Kanal** führt zum Kanal zurück, den Sie vorher gesehen haben (Android: die Schaltfläche in der Player-Leiste, die Taste LAST oder eine einzelne 0; Mac, Windows und Linux: Rücktaste). |
| Gruppen ab 18 | Standardmäßig verborgen. Sie können sie in den Einstellungen anzeigen. |

### TV-Programm und Archiv

| Funktion | Details |
|---|---|
| TV-Programm | XMLTV-Programm vom Playlist-Link oder von Ihrem eigenen Link (auch `.xml.gz`). |
| Archiv (Catch-up) | Vergangene Sendungen ansehen, wenn der Anbieter sie bereitstellt. Unterstützte Catch-up-Typen: `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| Archiv eines Zwillingskanals | Hat ein Kanal kein Archiv, aber ein Kanal mit demselben Namen hat eines, bietet die App dieses Archiv an. |

### Player

| Funktion | Details |
|---|---|
| Engines | Android: Media3 (ExoPlayer) und VLC; **Auto** wechselt zu VLC, wenn Media3 ein Format nicht abspielen kann. Mac, Windows und Linux: VLC. |
| Spuren | Tonspur, Untertitel. Auflösungswahl unter Android und auf dem Mac (siehe [Bekannte Einschränkungen](#bekannte-einschränkungen)). |
| Bevorzugte Audiosprache | **Wie im Stream** oder eine der 7 Sprachen. Der Player wählt die Tonspur in dieser Sprache, wenn der Stream eine hat. Der Ton wird nicht übersetzt. |
| Bildformat | Einpassen, Strecken, Zoomen und zuschneiden, 16:9, 4:3. Das Format wird für jeden Kanal getrennt gespeichert. |
| Steuerung | Pause, Rück- und Vorlauf, Schaltfläche „Live“. |
| Lautstärkeangleichung | Optional. Die Lautstärke bleibt auf allen Kanälen gleich. |
| Stopp-Timer | Beendet die Wiedergabe nach einer eingestellten Zeit ohne Aktivität (standardmäßig an, 180 Minuten). Eine Minute vorher fragt er „Sehen Sie noch zu?“. |

### Aussehen und Sprachen

| Funktion | Details |
|---|---|
| Startbildschirm | Vier Layouts: Menü mit Vorschau, Raster, Kacheln, Video zuerst. |
| Panels | **Größe der Seitenpanels**: Groß, Standard oder Klein. **Panel-Transparenz**: Deckend, 25%, 50% oder Transparent (standardmäßig Deckend). |
| Sprachen | Englisch, Russisch, Ukrainisch, Deutsch, Französisch, Türkisch und Spanisch, auf allen vier Plattformen. Der erste Start ist immer auf Englisch; die Sprache ändern Sie unter **Einstellungen → Aussehen**. Ein Teil der Übersetzungen wurde von einem KI-Modell erstellt und nicht von Muttersprachlern geprüft. |
| Farben | Fünf Akzentfarben. |

### Updates

| Funktion | Details |
|---|---|
| Update-Prüfung | **Einstellungen → Updates**: installierte Version, Schaltfläche **Nach Updates suchen**, Prüfhäufigkeit: **Beim Start**, **Täglich**, **Wöchentlich** oder **Aus**. Standard ist **Täglich**. |
| Android | Ein Fenster zeigt die neue Version, kurze Versionshinweise und die Dateigröße. **Update herunterladen** übergibt die Datei an den Android-Download-Manager; die Datei landet in **Downloads**. Danach prüft die App die Datei: Größe, SHA-256 aus dem Release, Paketname, Version und Signaturschlüssel. Sie tippen die Datei an, um sie zu installieren; die App installiert nichts selbst. Playlists, Favoriten und Einstellungen bleiben erhalten. |
| Mac, Windows, Linux | Windows und Linux: Ein Fenster bietet **Release-Seite öffnen** oder **Später erinnern** an. Mac: **Release-Seite öffnen** oder **Später**. Die neue Datei laden und installieren Sie selbst. |

## Kamerafenster

Das Kamerafenster ist auf allen vier Plattformen in der App. Es ist **standardmäßig an**. Zum Ausschalten verwenden Sie den Schalter **Überwachungskamera** unter **Einstellungen → Kameras**. Wenn es aus ist, wird die Schaltfläche **Kamera** in der Player-Leiste verborgen.

<p align="center">
  <img src="docs/screenshots/etv13-mac-camera.png" alt="Episode IPTV auf dem Mac: das Kamerafenster über einem Kanal (Testbild)" width="760">
</p>

| Funktion | Details |
|---|---|
| Kamerafenster | Die Schaltfläche **Kamera** in der Player-Leiste öffnet ein kleines Fenster über dem Kanal. Der Kanal wird weiter abgespielt. |
| Tauschen | Tauschen Sie Kamera und Kanal: Die Kamera geht in den Vollbildmodus, der Kanal ins kleine Fenster. |
| Fensterschaltflächen | Vorherige / nächste Kamera, Tauschen, Fenstergröße (drei Größen), Fensterposition (vier Ecken), Schließen. |
| Geräte | **Hikvision**- und **Dahua**-Rekorder und -Kameras oder **Eigener Link** (`rtsp://…`). |
| Rekorderadresse | IP-Adresse oder Hostname des Rekorders, zum Beispiel `192.0.2.10`. Der RTSP-Port ist ein eigenes Feld (meist 554). |
| Hauptstream / Substream | Das kleine Fenster verwendet den Substream. **Scharfes Bild im Vollbild** (standardmäßig aus) verwendet den Hauptstream, wenn die Kamera im Vollbild ist. |
| Verbindung | RTSP über TCP. **Ohne Ton**: Das Kamerafenster spielt keinen Ton ab. |
| Anmeldung | Ein Benutzername und ein Passwort, die Sie selbst eingeben. Sie werden auf dem Gerät gespeichert und sind **nicht verschlüsselt**. |
| Eingabe vom Computer oder Smartphone (nur Android) | **Adresse anzeigen** startet auf der Box eine kleine Webseite, nur in Ihrem lokalen Netzwerk. Sie verwendet in Ihrem Netzwerk einfaches HTTP und endet, wenn Sie sie schließen, nach 20 Minuten oder wenn die App in den Hintergrund geht. Auf Mac, Windows und Linux geben Sie die Felder in den Einstellungen ein. |

## Handy-Fernbedienung

<p align="center"><img src="docs/screenshots/etv14-remote.jpg" alt="Episode IPTV mit der Web-Fernbedienung auf dem Handy" width="760"></p>

Steuern Sie Episode IPTV über den Browser auf Ihrem Handy. Sie brauchen keine App. Handy und Player müssen im selben Heimnetz sein (ein Router oder WLAN). Die Fernbedienung funktioniert nur in Ihrem Heimnetz: Der Player sendet nichts ins Internet.

**Öffnen Sie das Fernbedienungsfenster im Player**

- Android-TV-Box, Smartphone oder Tablet, Windows, Linux: Drücken Sie die Handy-Taste unten im Seitenmenü, oder öffnen Sie **Einstellungen → Handy-Fernbedienung**. Im Player enthält das Menü auch **Fernbedienung verbinden**.
- Mac: Wählen Sie **Fernbedienung verbinden** im Menü des Startbildschirms oder im Player-Menü, oder öffnen Sie **Einstellungen → Handy-Fernbedienung**.

Das Fenster zeigt einen QR-Code, die Adresse des Players und einen Code. Der Code gilt 5 Minuten, dann erscheint ein neuer.

**Verbinden Sie das Handy**

1. Öffnen Sie das Fernbedienungsfenster im Player.
2. Richten Sie die Handykamera auf den QR-Code und öffnen Sie den Link.
3. Die Fernbedienung öffnet sich im Browser: auf Android in Chrome, auf dem iPhone in Safari.
4. Optional: Legen Sie ein Symbol auf den Startbildschirm. Chrome auf Android: Menü **⋮ → Zum Startbildschirm hinzufügen**. Safari auf dem iPhone: **Teilen → Zum Home-Bildschirm**.

**Was die Fernbedienung kann**: Pfeiltasten und OK, Zurück, Menü, Kanal auf und ab, Kanalnummer, Lautstärke und Stummschalten, Pause, 30 s zurückspulen, Live, Kanalliste, TV-Programm, Archiv, Favorit, Kamera, Einstellungen.

**Ausschalten**: **Einstellungen → Handy-Fernbedienung → Steuerung per Handy**: **Aus**. Um ein einzelnes Handy zu trennen, verwenden Sie die Liste **Verbundene Handys** auf demselben Bildschirm.

Bis zu 8 Handys können verbunden sein. Zeigt die Fernbedienung **Nicht verbunden**, öffnen Sie das Fernbedienungsfenster im Player und scannen Sie den neuen QR-Code.

## Installation

### Android

1. Laden Sie `Episode-IPTV-cam.apk` vom [neuesten Release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) herunter.
2. Kopieren Sie die Datei auf einen USB-Stick oder laden Sie sie direkt auf dem Gerät herunter.
3. Erlauben Sie Installationen aus **unbekannten Quellen** für Ihren Dateimanager oder Browser. Ab Android 8 fragt Android danach, wenn Sie die Datei öffnen.
4. Öffnen Sie die Datei mit einem Dateimanager und drücken Sie **Installieren**.
5. **Google Play Protect** kann für Apps, die außerhalb des Stores installiert werden, eine Warnung anzeigen. Erscheint sie für Ihre eigene Datei von dieser Release-Seite, drücken Sie **Weitere Details** und dann **Trotzdem installieren**. Schalten Sie Play Protect nicht aus.
6. Öffnen Sie **Episode IPTV**. Wählen Sie auf dem ersten Bildschirm **Playlist hinzufügen**: **Aus Datei**, **Per Link** oder **Vom Handy** (scannen Sie den QR-Code).
7. Wählen Sie einen Kanal und drücken Sie **OK**. Drücken Sie erneut **OK** für den Vollbildmodus.

**Update von 1.2.** Version 1.2 mit Kamera (`Episode IPTV cam`, Paket `dev.tv.app.cam`) wird an Ort und Stelle aktualisiert: Verwenden Sie **Einstellungen → Updates** oder installieren Sie `Episode-IPTV-cam.apk` über die alte App. Ihre Daten bleiben erhalten. Nach dem Update heißt die App auf dem Bildschirm „Episode IPTV“. Die App ohne Kamera (`dev.tv.app`) ist eine eigene App: Siehe den Hinweis unter [Download](#download).

**Signierung.** Die APK ist mit einem Debug-Schlüssel signiert, demselben Schlüssel wie bei den früheren Versionen. Sie ist für Ihr eigenes Gerät gemacht, nicht für einen App-Store.

Installation mit einem Computer (ADB):

```
adb connect <box-address>:5555
adb install -r Episode-IPTV-cam.apk
```

### Mac

1. Laden Sie `Episode-IPTV-for-Mac-1.4.0.dmg` vom [neuesten Release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) herunter und öffnen Sie sie.
2. Ziehen Sie **Episode IPTV** in den Ordner **Programme**. Wenn Sie die ältere App „Episode IPTV for Mac“ haben, können Sie sie danach löschen; Ihre Einstellungen bleiben erhalten.
3. Beim ersten Start warnt macOS vor einem nicht identifizierten Entwickler. Klicken Sie mit der rechten Maustaste auf die App und wählen Sie **Öffnen**, oder öffnen Sie **Systemeinstellungen → Datenschutz & Sicherheit** und wählen Sie **Trotzdem öffnen**.
4. Fügen Sie Ihre Playlist aus einer Datei oder über einen Link hinzu.

Mehr: [`mac/README.de.md`](mac/README.de.md).

### Windows

1. Laden Sie `episode-iptv-1.4.0-x64.msi` vom [neuesten Release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) herunter und öffnen Sie die Datei. Sie müssen VLC nicht installieren: Es ist im Installer enthalten.
2. Wenn SmartScreen „Der Computer wurde durch Windows geschützt“ anzeigt, wählen Sie **Weitere Informationen** und dann **Trotzdem ausführen**.
3. Öffnen Sie Episode IPTV über **Start → Episode Lab → Episode IPTV** oder über die Verknüpfung auf dem Desktop und fügen Sie Ihre Playlist hinzu.

### Linux

1. Laden Sie `episode-iptv_1.4.0-1_amd64.deb` vom [neuesten Release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) herunter.
2. Installieren Sie die Datei mit apt: `sudo apt install ./episode-iptv_1.4.0-1_amd64.deb`. apt installiert auch libvlc5, vlc-plugin-base und ffmpeg.
3. Öffnen Sie Episode IPTV über das App-Menü und fügen Sie Ihre Playlist hinzu.

## Voraussetzungen

| Plattform | Voraussetzungen |
|---|---|
| Android | Android 7.0 oder neuer (API 24); die App zielt auf Android 15 (API 35). ARM-Prozessor: 32 Bit (`armeabi-v7a`) oder 64 Bit (`arm64-v8a`), beide in einer APK. Sie lässt sich auf x86-Geräten **nicht** installieren. |
| Mac | macOS 13 Ventura oder neuer. Intel oder Apple Silicon. |
| Windows | Windows 10 oder 11, 64 Bit (x64). Enthält Komponenten des VLC media player von VideoLAN, lizenziert unter LGPL/GPL; Quelle: videolan.org. |
| Linux | x86-64, ein Debian-basiertes System mit apt (Ubuntu, Debian). Pakete libvlc5, vlc-plugin-base und ffmpeg. Nur unter Ubuntu 26.04 geprüft. |

## Unterschiede der Plattformen

Die vier Apps teilen sich die Bildschirme und die meisten Funktionen. Dies sind die Unterschiede:

| Funktion | Android | Mac | Windows | Linux |
|---|---|---|---|---|
| Engines | Media3 und VLC | VLC | VLC | VLC |
| Playlist vom Smartphone (QR-Code) | ja | nein | nein | nein |
| Kamera-Einrichtung vom Smartphone oder Computer (Webseite) | ja | nein | nein | nein |
| Auflösungswahl im Player | ja | ja | nein (siehe Bekannte Einschränkungen) | nein (siehe Bekannte Einschränkungen) |
| Wahl Hardware- / Software-Dekodierung | ja | ja | ja | nein (Software-Dekodierung) |
| Audioausgang (Standard / direkt an den Receiver), TV-Anzeigemodus | ja | nein | nein | nein |
| Update | lädt die APK herunter; Sie installieren sie | öffnet die Release-Seite | öffnet die Release-Seite | öffnet die Release-Seite |
| Bedienung | Fernbedienung, Air-Maus, Touch | Tastatur und Maus, Menüleiste | Tastatur und Maus | Tastatur und Maus |

## Bekannte Einschränkungen

- Endgültige Dateien: Das MSI wurde unter Windows 10 in einer virtuellen Maschine ohne System-VLC installiert und gestartet (das VLC aus dem Installer wurde verwendet); Video wurde in einem Test-Build aus demselben Code geprüft. Das deb wurde ohne Installation gestartet; Video unter Linux wurde in einem Test-Build aus demselben Code geprüft. Das DMG wurde im Demo-Modus gestartet; das APK lief in einem Android-14-Emulator, nicht auf einer TV-Box.
- Das Update von 1.2 innerhalb der App wurde auf keiner Plattform ausgeführt.
- Windows: Ton, Hardware-Dekodierung und Start mit Windows wurden nicht geprüft. Unter Windows wurde nur die englische Oberfläche geprüft.
- Windows und Linux: Die Auflösungswahl ist noch nicht verfügbar.
- Linux: nur unter Ubuntu 26.04 geprüft.
- Das Archiv (Catch-up) wurde auf Mac, Windows und Linux nicht mit echten Kanälen geprüft.
- Das Kamerafenster hat keinen Ton.
- Die Übersetzungen der Oberfläche wurden nur teilweise auf dem Bildschirm geprüft.

## Sie brauchen eine Playlist?

Die App hat keine eigenen Playlists. Sie wurde mit einem Playlist-Anbieter getestet, der einen kostenlosen Testzeitraum anbietet. Partnerlink: https://episode-lab.github.io/go/iptv/

## Screenshots

Die App zeigt keine eigenen Kanäle. Die Screenshots verwenden öffentliche Test-Streams.

<p align="center">
  <img src="docs/screenshots/etv13-android-player.jpg" alt="Episode IPTV auf Android: ein Kanal läuft" width="760">
</p>
<p align="center">Android: ein Kanal läuft.</p>

| Mac: Einstellungen, Aussehen | Linux (Ubuntu) | Windows 10 |
|---|---|---|
| ![Episode IPTV auf dem Mac: Einstellungen, Aussehen: Sprache, Startbildschirm, Größe und Transparenz der Panels](docs/screenshots/etv13-mac-settings-language.jpg) | ![Episode IPTV unter Linux (Ubuntu): ein Kanal läuft](docs/screenshots/etv13-linux-player.png) | ![Episode IPTV unter Windows 10: ein Kanal läuft](docs/screenshots/etv13-windows-player.jpg) |

Einstellungsbereiche unter Android (frühere Version):

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Einstellungen von Episode IPTV auf einer Android-TV-Box: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

Demo-Video in den Screenshots: Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Aus dem Quellcode bauen

**Android.** Sie benötigen JDK 17 und das Android SDK (platform 35).

```
./gradlew test                  # unit tests
./gradlew assembleV1cRelease    # Episode IPTV (Episode-IPTV-cam.apk)
```

Die APK-Dateien erscheinen in `app/build/outputs/apk/`. Wenn `gradlew` nach dem Download nicht ausführbar ist, führen Sie zuerst `chmod +x gradlew` aus. Der Build `v1` (Paket `dev.tv.app`, ohne Kamera) ist noch im Code, wird aber nicht mehr veröffentlicht.

| Build | Paket | Name im Launcher |
|---|---|---|
| `v1c` | `dev.tv.app.cam` | Episode IPTV |
| `v1` (nicht veröffentlicht) | `dev.tv.app` | Episode IPTV |

**Windows und Linux.** Der Code liegt in `desktop/` (Kotlin, Compose Multiplatform, vlcj). Sie benötigen JDK 17. Bauen Sie auf dem Zielsystem:

```
cd desktop
./gradlew packageReleaseDeb     # Linux: .deb (needs dpkg-deb)
gradlew.bat packageReleaseMsi   # Windows: .msi
```

**Mac.** Siehe [`mac/README.de.md`](mac/README.de.md).

## Datenschutz

Kein Konto, keine Analyse, kein Server des Entwicklers. Die App verbindet sich mit den Adressen von Playlist, Programm, Logos und Kameras, die Sie hinzufügen, und mit `api.github.com` für die Update-Prüfung. Details: [PRIVACY.de.md](PRIVACY.de.md).

## Lizenz

[Mozilla Public License 2.0](LICENSE). Wenn Sie Dateien dieses Projekts ändern, bleiben die geänderten Dateien unter MPL 2.0, und Sie behalten die Urheberrechtshinweise bei. © 2026 Episode Lab.

Komponenten von Drittanbietern und ihre Lizenzen: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) (auf Englisch).

> **Zur Übersetzung.** Diese Seite wurde von einem KI-Modell übersetzt und kann Fehler enthalten. Wenn Sie einen Fehler finden, schreiben Sie an epiai.lab [at] gmail.com oder [eröffnen Sie ein Issue auf GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) und geben Sie die Stelle an.
>
> Wenn diese Übersetzung und der englische Text voneinander abweichen, gilt der englische Text.
