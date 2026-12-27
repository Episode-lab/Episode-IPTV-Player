[English](PRIVACY.md) · [Русский](PRIVACY.ru.md) · [Українська](PRIVACY.uk.md) · [Deutsch](PRIVACY.de.md) · **Français** · [Türkçe](PRIVACY.tr.md) · [Español](PRIVACY.es.md)

# Confidentialité

Cette page concerne Episode IPTV 1.3 pour Android, Mac, Windows et Linux.

## Ce que l'application ne fait pas

- Pas de compte, pas d'analyse, pas de publicité.
- Le développeur n'a pas de serveur pour cette application. L'application n'envoie rien au développeur.

## Adresses auxquelles l'application se connecte

- **Vos propres adresses.** L'application se connecte aux adresses de playlist, de guide TV, de logos et de flux contenues dans les playlists que vous ajoutez, ainsi qu'aux adresses de caméras ou d'enregistreurs que vous saisissez. Ces serveurs appartiennent à votre opérateur, à vous ou à d'autres tiers. Ils voient votre adresse IP. Lorsque l'application charge une playlist ou un guide, elle envoie un en-tête `User-Agent` fixe, semblable à celui d'un navigateur.
- **Vérification des mises à jour : `api.github.com`.** L'application demande à GitHub la dernière version de ce projet (`/repos/Episode-lab/Episode-IPTV-Player/releases/latest`). La requête contient seulement deux en-têtes : `User-Agent` avec la version de l'application (par exemple `EpisodeIPTV/v1.3` ou `EpisodeIPTVMac/1.3.0`) et `Accept`. Elle ne contient aucun identifiant. GitHub voit votre adresse IP, comme n'importe quel serveur web.
  - Fréquence : **Au démarrage**, **Chaque jour**, **Chaque semaine** ou **Désactivé**, dans **Paramètres → Mises à jour**. Par défaut : **Chaque jour**. Le bouton **Rechercher des mises à jour** lance la vérification tout de suite.
  - Android : lorsque vous appuyez sur **Télécharger la mise à jour**, le gestionnaire de téléchargements d'Android enregistre le fichier depuis `github.com` et son serveur de fichiers dans **Téléchargements**. L'application lit le fichier uniquement pour le vérifier et ne l'installe pas.
  - Mac, Windows et Linux : l'application ouvre la page de la version dans votre navigateur. Elle ne télécharge rien.

## Page web locale (Android uniquement)

**Depuis un téléphone** (ajout d'une playlist) et **Saisir depuis un ordinateur ou un téléphone** (réglage des caméras) démarrent une petite page web sur l'appareil, uniquement dans votre réseau local, tant que cet écran est ouvert. La page utilise du HTTP simple à l'intérieur de votre réseau. L'adresse contient un code aléatoire. La page des caméras n'affiche jamais le mot de passe enregistré.

## Ce qui est enregistré sur votre appareil

- Les playlists, les favoris, les chaînes récentes et les réglages restent sur votre appareil.
- Les réglages des caméras, y compris l'identifiant et le mot de passe que vous saisissez, sont enregistrés sur l'appareil et **ne sont pas chiffrés**. Android : dans les réglages privés de l'application ; la sauvegarde Android est désactivée pour cette application. Mac : dans les réglages de l'application. Windows et Linux : dans le fichier `camera.properties` du dossier de données de l'application (Windows : `%APPDATA%\Episode IPTV` ; Linux : `~/.local/share/episode-iptv`).
- La fenêtre caméra peut être désactivée dans **Paramètres → Caméras** (interrupteur **Caméra de surveillance**).

Pour toute question, écrivez à epiai.lab [at] gmail.com.

> **À propos de la traduction.** Cette page a été traduite par un modèle d'IA et peut contenir des erreurs. Si vous remarquez une erreur, écrivez à epiai.lab [at] gmail.com ou [ouvrez un ticket sur GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) en indiquant l'endroit concerné.
>
> En cas de divergence entre cette traduction et le texte anglais, le texte anglais prévaut.
