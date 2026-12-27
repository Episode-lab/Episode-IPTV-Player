[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · **Deutsch** · [Français](README.fr.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

# Episode IPTV: IPTV-Player für den Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](../LICENSE)
![Platform: macOS](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: Intel and Apple Silicon](https://img.shields.io/badge/CPU-Intel_%7C_Apple_Silicon-blue)
![Engine: VLCKit](https://img.shields.io/badge/Engine-VLCKit_(LGPL_2.1)-orange)
![Version: 1.4.0](https://img.shields.io/badge/Version-1.4.0-orange)

**Episode IPTV ist ein kostenloser IPTV-Player für macOS.** Er spielt die M3U-Playlists ab, die Sie selbst hinzufügen. Die App enthält **keine Kanäle und keine Playlists**. Dieselbe App läuft auch unter Android, Windows und Linux: Siehe die [Haupt-README](../README.de.md). Sie läuft auf Intel-Macs und auf Macs mit Apple Silicon unter macOS 13 Ventura oder neuer. macOS 12 und älter werden nicht unterstützt.

[Episode IPTV für Android, Windows und Linux](../README.de.md) · Teil von [Episode Lab](https://episode-lab.github.io)

> **Haftungsausschluss.** Dies ist ein Experiment, veröffentlicht zur Information und zur persönlichen, nicht kommerziellen Nutzung. Es wird ohne Gewähr bereitgestellt, wie es ist. Sie sind allein verantwortlich für die Inhalte, die Sie abspielen, und für die Einhaltung der Regeln Ihres Anbieters und Ihres Landes. Lesen Sie [DISCLAIMER.de.md](../DISCLAIMER.de.md). Datenschutz: [PRIVACY.de.md](../PRIVACY.de.md).

![Episode IPTV auf dem Mac: ein Kanal läuft, die Steuerleiste ist geöffnet](../docs/screenshots/etv13-mac-player.jpg)

## Funktionen

| Funktion | Details |
|---|---|
| Aussehen | Dieselben Bildschirme wie in der Android-App: vier Startbildschirm-Layouts (Menü mit Vorschau, Raster, Kacheln, Video zuerst), fünf Akzentfarben, dunkles Design. **Größe der Seitenpanels** (Groß, Standard, Klein) und **Panel-Transparenz** (Deckend, 25%, 50%, Transparent). Das Fenster lässt sich in der Größe ändern und im Vollbildmodus anzeigen. |
| Playlists | Mehrere Playlists: M3U- / M3U8-Datei, normaler oder kurzer Link, Dateilinks von Google Drive, Dropbox und GitHub. Ziehen Sie eine Datei auf das Fenster, um sie hinzuzufügen. Gruppen mit Inhalten ab 18 lassen sich verbergen. |
| Kanäle | Gruppen, Favoriten, zuletzt gesehene Kanäle, Suche nach Kanal oder Sendung, Kanalnummern (Ziffern eintippen), Zurück zum vorherigen Kanal. |
| TV-Programm | XMLTV aus der Playlist oder von Ihrem eigenen Link, Sendungsfortschritt in der Liste, die Tagesansicht mit 7 Tagen zurück und 3 Tagen voraus. |
| Archiv | Catch-up für Kanäle, die es haben: eine vergangene Sendung ansehen, die laufende Sendung von Anfang an starten, das Live-TV anhalten und später fortsetzen. In Version 1.3 nicht mit echten Kanälen geprüft. |
| Player | Steuerleiste mit Suchleiste, Auflösung, Bildformat (für jeden Kanal gespeichert), Ton- und Untertitelspuren, Puffergröße, Lautstärkeangleichung, Software-Dekodierung, Stopp nach einer Zeit ohne Aktivität. |
| Kamerafenster | Eine IP-Kamera (Hikvision, Dahua oder ein eigener `rtsp://`-Link) in einem kleinen Fenster über dem Kanal; Sie können beide tauschen. Ohne Ton. Standardmäßig an; ausschalten mit dem Schalter **Überwachungskamera** in den Einstellungen. Der Benutzername und das Passwort werden in den Einstellungen der App gespeichert, **nicht verschlüsselt**. |
| Handy-Fernbedienung | Steuern Sie den Player über den Browser Ihres Handys im selben Heimnetz. Sie müssen keine App installieren. Wählen Sie **Fernbedienung verbinden** im Menü des Startbildschirms oder im Player-Menü, oder öffnen Sie **Einstellungen → Handy-Fernbedienung**. Siehe [Handy-Fernbedienung](#handy-fernbedienung). |
| Sprachen | Englisch, Russisch, Ukrainisch, Deutsch, Französisch, Türkisch und Spanisch. Der erste Start ist auf Englisch; die Sprache ändern Sie in den Einstellungen. **Bevorzugte Audiosprache**: wie im Stream oder eine der 7 Sprachen. Ein Teil der Übersetzungen wurde von einem KI-Modell erstellt. |
| Updates | **Nach Updates suchen…** im App-Menü und in den Einstellungen. Prüfhäufigkeit: Beim Start, Täglich, Wöchentlich oder Aus (Standard ist Täglich). Gibt es eine neuere Version, fragt die App: **Release-Seite öffnen** oder **Später**. Sie lädt und installiert nichts von selbst. |
| Datenschutz | Kein Konto, keine Analyse. Die App verbindet sich mit den Adressen, die Sie hinzufügen, und mit `api.github.com` für die Update-Prüfung. Die Prüfung sendet nur den Header `User-Agent` mit der App-Version und einen Header `Accept`. |

![Episode IPTV auf dem Mac: das Kamerafenster über einem Kanal (Testbild)](../docs/screenshots/etv13-mac-camera.png)

## Installation

1. Öffnen Sie das [neueste Release](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) und laden Sie `Episode-IPTV-for-Mac-1.4.0.dmg` herunter.
2. Doppelklicken Sie auf die dmg-Datei. Ein Fenster öffnet sich.
3. Ziehen Sie `Episode IPTV` in diesem Fenster auf den Ordner `Programme`. Ihre Playlists, Favoriten und Einstellungen aus einer früheren Version bleiben erhalten, weil sich die Kennung der App nicht geändert hat. Wenn Sie die ältere App „Episode IPTV for Mac“ (Version 1.2 und früher) haben, können Sie sie danach löschen.
4. **Nur beim ersten Start:** Die App ist nicht codesigniert, und macOS warnt vor einem nicht identifizierten Entwickler. Klicken Sie mit der rechten Maustaste auf die App, wählen Sie **Öffnen** und klicken Sie erneut auf **Öffnen**. Oder öffnen Sie **Systemeinstellungen → Datenschutz & Sicherheit** und wählen Sie **Trotzdem öffnen**.
5. Sagt macOS, dass die App beschädigt ist, öffnen Sie das Terminal und führen Sie aus: `xattr -dr com.apple.quarantine "/Applications/Episode IPTV.app"`
6. Klicken Sie auf **Per Link** und fügen Sie den Playlist-Link Ihres Anbieters ein. Oder klicken Sie auf **Aus Datei**.

![Episode IPTV auf dem Mac: Einstellungen, Ansicht: Sprache, Startbildschirm, Größe und Transparenz der Panels](../docs/screenshots/etv13-mac-settings-language.jpg)

Demo-Video in den Screenshots: Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Handy-Fernbedienung

Steuern Sie Episode IPTV über den Browser auf Ihrem Handy. Sie brauchen keine App. Handy und Mac müssen im selben Heimnetz sein (ein Router oder WLAN). Die Fernbedienung funktioniert nur in Ihrem Heimnetz: Der Player sendet nichts ins Internet.

1. Wählen Sie **Fernbedienung verbinden** im Menü des Startbildschirms oder im Player-Menü, oder öffnen Sie **Einstellungen → Handy-Fernbedienung**. Das Fenster zeigt einen QR-Code, die Adresse des Players und einen Code. Der Code gilt 5 Minuten.
2. Richten Sie die Handykamera auf den QR-Code und öffnen Sie den Link.
3. Die Fernbedienung öffnet sich im Browser: auf Android in Chrome, auf dem iPhone in Safari.
4. Zum Ausschalten öffnen Sie **Einstellungen → Handy-Fernbedienung** und stellen **Steuerung per Handy** auf **Aus**.

Bis zu 8 Handys können verbunden sein. Um ein einzelnes Handy zu trennen, verwenden Sie die Liste **Verbundene Handys** im selben Bereich.

## Tasten

| Taste | Aktion |
|---|---|
| ↑ / ↓ | Player: nächster / vorheriger Kanal. Startbildschirm: in der Liste bewegen |
| ← / → | Player: zurück / vor spulen. Startbildschirm: vorherige / nächste Gruppe |
| Return | Player: die Steuerleiste anzeigen. Startbildschirm: den Kanal abspielen |
| Ziffern | Zum Kanal mit dieser Nummer wechseln |
| Rücktaste oder eine einzelne 0 | Vorheriger Kanal |
| Leertaste | Pause / Fortsetzen |
| F oder Doppelklick | Vollbild |
| M | Stummschalten |
| ⌥↑ / ⌥↓ oder + / − | Lautstärke |
| L | Kanalliste |
| G | TV-Programm |
| Esc | Zurück |
| ⌘D | Zu den Favoriten hinzufügen |
| ⌘F | Suche |
| ⌘1 … ⌘4 | Layout des Startbildschirms |
| ⌘, | Einstellungen |

Alle Befehle stehen auch in der Menüleiste: **Ablage**, **Ansicht** und **Kanal**.

## Voraussetzungen

macOS 13 Ventura oder neuer. Intel und Apple Silicon (Universal-Build).

## Aus dem Quellcode bauen

1. Installieren Sie die Xcode Command Line Tools: `xcode-select --install`.
2. Laden Sie VLCKit (VideoLAN) herunter und legen Sie `VLCKit.framework` in `mac/Vendor/`. Die Datei ist zu groß für dieses Repository.
3. Führen Sie `bash build.sh` im Ordner `mac` aus. Die App erscheint in `build/`.

`TEST=1 bash build.sh` erzeugt einen Testbuild mit eigenem Namen, eigener Kennung, eigenen Einstellungen und eigenem Datenordner. Setzen Sie `IPTV_DEMO=1`, um mit einem getrennten Datenordner zu starten (nützlich für Screenshots). Im Demomodus schaltet `IPTV_SILENT=1` den Ton aus, und die App nimmt Befehle über die verteilte Benachrichtigung `local.iptvplayer.demo.command` an, zum Beispiel `go settings` oder `shot 01-home`. Bilder landen im Ordner aus `IPTV_SHOT_DIR`. Ein Fensterbild enthält das Video nicht: Der Befehl `frame` speichert das aktuelle Videobild.

## Lizenz

[MPL-2.0](../LICENSE). Die Wiedergabe-Engine VLCKit steht unter LGPL 2.1; der Text liegt in `Vendor/VLCKit-LICENSE.txt` und in der App.

> **Zur Übersetzung.** Diese Seite wurde von einem KI-Modell übersetzt und kann Fehler enthalten. Wenn Sie einen Fehler finden, schreiben Sie an epiai.lab [at] gmail.com oder [eröffnen Sie ein Issue auf GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) und geben Sie die Stelle an.
>
> Wenn diese Übersetzung und der englische Text voneinander abweichen, gilt der englische Text.
