[English](PRIVACY.md) · [Русский](PRIVACY.ru.md) · [Українська](PRIVACY.uk.md) · **Deutsch** · [Français](PRIVACY.fr.md) · [Türkçe](PRIVACY.tr.md) · [Español](PRIVACY.es.md)

# Datenschutz

Diese Seite betrifft Episode IPTV 1.3 für Android, Mac, Windows und Linux.

## Was die App nicht tut

- Kein Konto, keine Analyse, keine Werbung.
- Der Entwickler hat für diese App keinen Server. Die App sendet nichts an den Entwickler.

## Mit welchen Adressen sich die App verbindet

- **Ihre eigenen Adressen.** Die App verbindet sich mit den Adressen von Playlist, TV-Programm, Logos und Streams in den Playlists, die Sie hinzufügen, und mit den Adressen von Kamera oder Rekorder, die Sie eingeben. Diese Server gehören Ihrem Anbieter, Ihnen oder anderen Dritten. Sie sehen Ihre IP-Adresse. Wenn die App eine Playlist oder ein Programm lädt, sendet sie einen festen, browserähnlichen `User-Agent`-Header.
- **Update-Prüfung: `api.github.com`.** Die App fragt GitHub nach dem neuesten Release dieses Projekts (`/repos/Episode-lab/Episode-IPTV-Player/releases/latest`). Die Anfrage hat nur zwei Header: `User-Agent` mit der App-Version (zum Beispiel `EpisodeIPTV/v1.3` oder `EpisodeIPTVMac/1.3.0`) und `Accept`. Sie enthält keine Kennungen. GitHub sieht Ihre IP-Adresse, wie jeder Webserver.
  - Wie oft: **Beim Start**, **Täglich**, **Wöchentlich** oder **Aus**, unter **Einstellungen → Updates**. Standard ist **Täglich**. Die Schaltfläche **Nach Updates suchen** prüft sofort.
  - Android: Wenn Sie **Update herunterladen** drücken, speichert der Android-Download-Manager die Datei von `github.com` und dessen Dateiserver in **Downloads**. Die App liest die Datei nur, um sie zu prüfen, und installiert sie nicht.
  - Mac, Windows und Linux: Die App öffnet die Release-Seite in Ihrem Browser. Sie lädt nichts herunter.

## Lokale Webseite (nur Android)

**Vom Handy** (Playlist hinzufügen) und **Adresse anzeigen** (Kamera-Einrichtung, Eingabe vom Computer oder Smartphone) starten auf dem Gerät eine kleine Webseite, nur in Ihrem lokalen Netzwerk, solange dieser Bildschirm geöffnet ist. Die Seite verwendet in Ihrem Netzwerk einfaches HTTP. Die Adresse enthält einen Zufallscode. Die Kameraseite zeigt nie das gespeicherte Passwort.

## Was auf Ihrem Gerät gespeichert wird

- Playlists, Favoriten, zuletzt gesehene Kanäle und Einstellungen bleiben auf Ihrem Gerät.
- Die Kameraeinstellungen, einschließlich des Benutzernamens und des Passworts, die Sie eingeben, werden auf dem Gerät gespeichert und sind **nicht verschlüsselt**. Android: in den privaten Einstellungen der App; das Android-Backup ist für diese App ausgeschaltet. Mac: in den Einstellungen der App. Windows und Linux: in der Datei `camera.properties` im Datenordner der App (Windows: `%APPDATA%\Episode IPTV`; Linux: `~/.local/share/episode-iptv`).
- Das Kamerafenster lässt sich unter **Einstellungen → Kameras** ausschalten (Schalter **Überwachungskamera**).

Wenn Sie Fragen haben, schreiben Sie an epiai.lab [at] gmail.com.

> **Zur Übersetzung.** Diese Seite wurde von einem KI-Modell übersetzt und kann Fehler enthalten. Wenn Sie einen Fehler finden, schreiben Sie an epiai.lab [at] gmail.com oder [eröffnen Sie ein Issue auf GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) und geben Sie die Stelle an.
>
> Wenn diese Übersetzung und der englische Text voneinander abweichen, gilt der englische Text.
