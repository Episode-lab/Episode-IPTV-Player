[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · **Français** · [Türkçe](README.tr.md) · [Español](README.es.md)

# Episode IPTV : lecteur IPTV pour Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](../LICENSE)
![Platform: macOS](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: Intel and Apple Silicon](https://img.shields.io/badge/CPU-Intel_%7C_Apple_Silicon-blue)
![Engine: VLCKit](https://img.shields.io/badge/Engine-VLCKit_(LGPL_2.1)-orange)
![Version: 1.4.0](https://img.shields.io/badge/Version-1.4.0-orange)

**Episode IPTV est un lecteur IPTV gratuit pour macOS.** Il lit les playlists M3U que vous ajoutez vous-même. L'application ne contient **aucune chaîne et aucune playlist**. La même application existe aussi pour Android, Windows et Linux : voir le [README principal](../README.fr.md). Elle fonctionne sur les Mac Intel et sur les Mac Apple Silicon avec macOS 13 Ventura ou plus récent. macOS 12 et les versions antérieures ne sont pas pris en charge.

[Episode IPTV pour Android, Windows et Linux](../README.fr.md) · Fait partie d'[Episode Lab](https://episode-lab.github.io)

> **Avertissement.** Ceci est une expérience, publiée à titre d'information et pour un usage personnel et non commercial. Elle est fournie en l'état, sans garantie. Vous êtes entièrement responsable du contenu que vous lisez et du respect des règles de votre opérateur et de votre pays. Lisez [DISCLAIMER.fr.md](../DISCLAIMER.fr.md). Confidentialité : [PRIVACY.fr.md](../PRIVACY.fr.md).

![Episode IPTV sur Mac : une chaîne est en lecture, la barre de commandes est ouverte](../docs/screenshots/etv13-mac-player.jpg)

## Fonctions

| Fonction | Détails |
|---|---|
| Apparence | Les mêmes écrans que l'application Android : quatre dispositions d'accueil (menu avec aperçu, grille, vignettes, vidéo en premier), cinq couleurs d'accent, thème sombre. **Taille des panneaux latéraux** (Grand, Standard, Petit) et **Transparence des panneaux** (Opaque, 25 %, 50 %, Transparent). La fenêtre se redimensionne et passe en plein écran. |
| Playlists | Plusieurs playlists : fichier M3U / M3U8, lien complet ou court, liens de fichiers Google Drive, Dropbox et GitHub. Déposez un fichier sur la fenêtre pour l'ajouter. Les groupes avec du contenu 18+ peuvent être masqués. |
| Chaînes | Groupes, favoris, chaînes récentes, recherche par chaîne ou par programme, numéros de chaînes (tapez les chiffres), retour à la chaîne précédente. |
| Guide des programmes | XMLTV issu de la playlist ou de votre propre lien, progression du programme dans la liste, vue du jour avec 7 jours en arrière et 3 jours en avant. |
| Archive | Catch-up pour les chaînes qui en ont : regarder un programme passé, reprendre le programme en cours depuis le début, mettre la TV en direct en pause et continuer plus tard. Non vérifiée avec de vraies chaînes dans la version 1.3. |
| Lecteur | Barre de commandes avec ligne de défilement, résolution, format d'image (conservé pour chaque chaîne), pistes audio et de sous-titres, taille du tampon, égalisation du volume, décodage logiciel, arrêt après une période sans activité. |
| Fenêtre caméra | Une caméra IP (Hikvision, Dahua ou votre propre lien `rtsp://`) dans une petite fenêtre au-dessus de la chaîne ; vous pouvez les intervertir. Sans son. Activée par défaut ; désactivez-la avec l'interrupteur **Caméra de surveillance** dans les Paramètres. L'identifiant et le mot de passe sont enregistrés dans les réglages de l'application, **sans chiffrement**. |
| Télécommande mobile | Pilotez le lecteur depuis le navigateur de votre téléphone, sur le même réseau domestique. Aucune application à installer. Choisissez **Connecter la télécommande** dans le menu de l'écran d'accueil ou dans le menu du lecteur, ou ouvrez **Paramètres → Télécommande mobile**. Voir [Télécommande mobile](#télécommande-mobile). |
| Langues | Anglais, russe, ukrainien, allemand, français, turc et espagnol. Le premier lancement est en anglais ; changez la langue dans les Paramètres. **Langue audio préférée** : comme dans le flux ou l'une des 7 langues. Une partie des traductions a été faite par un modèle d'IA. |
| Mises à jour | **Rechercher des mises à jour…** dans le menu de l'application et dans les Paramètres. Fréquence de vérification : Au démarrage, Chaque jour, Chaque semaine ou Désactivé (par défaut : Chaque jour). Lorsqu'une version plus récente existe, l'application propose : **Ouvrir la page de la version** ou **Plus tard**. Elle ne télécharge ni n'installe rien d'elle-même. |
| Confidentialité | Pas de compte, pas d'analyse. L'application contacte les adresses que vous ajoutez, et `api.github.com` pour la vérification des mises à jour. La vérification envoie seulement l'en-tête `User-Agent` avec la version de l'application et un en-tête `Accept`. |

![Episode IPTV sur Mac : la fenêtre caméra par-dessus une chaîne (image de test)](../docs/screenshots/etv13-mac-camera.png)

## Installer

1. Ouvrez la [dernière version](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) et téléchargez `Episode-IPTV-for-Mac-1.4.0.dmg`.
2. Double-cliquez sur le fichier dmg. Une fenêtre s'ouvre.
3. Faites glisser `Episode IPTV` sur le dossier `Applications` dans cette fenêtre. Vos playlists, vos favoris et vos réglages d'une version précédente sont conservés, car l'identifiant de l'application n'a pas changé. Si vous avez l'ancienne application « Episode IPTV for Mac » (version 1.2 et antérieures), vous pouvez la supprimer ensuite.
4. **Au premier lancement uniquement :** l'application n'est pas signée, et macOS avertit d'un développeur non identifié. Faites un clic droit sur l'application, choisissez **Ouvrir**, puis cliquez de nouveau sur **Ouvrir**. Ou ouvrez **Réglages Système → Confidentialité et sécurité** et choisissez **Ouvrir quand même**.
5. Si macOS indique que l'application est endommagée, ouvrez Terminal et exécutez : `xattr -dr com.apple.quarantine "/Applications/Episode IPTV.app"`
6. Cliquez sur **Depuis un lien** et collez le lien de la playlist de votre opérateur. Ou cliquez sur **Depuis un fichier**.

![Episode IPTV sur Mac : Paramètres, Apparence : langue, écran d'accueil, taille et transparence des panneaux](../docs/screenshots/etv13-mac-settings-language.jpg)

Vidéo de démonstration sur les captures : Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Télécommande mobile

Pilotez Episode IPTV depuis le navigateur de votre téléphone. Aucune application n'est nécessaire. Le téléphone et le Mac doivent être sur le même réseau domestique (un routeur ou Wi-Fi). La télécommande fonctionne uniquement dans votre réseau domestique : le lecteur n'envoie rien sur Internet.

1. Choisissez **Connecter la télécommande** dans le menu de l'écran d'accueil ou dans le menu du lecteur, ou ouvrez **Paramètres → Télécommande mobile**. Le panneau affiche un code QR, l'adresse du lecteur et un code. Le code est valable 5 minutes.
2. Pointez l'appareil photo du téléphone vers le code QR et ouvrez le lien.
3. La télécommande s'ouvre dans le navigateur : dans Chrome sur Android, dans Safari sur iPhone.
4. Pour désactiver la télécommande, ouvrez **Paramètres → Télécommande mobile** et réglez **Contrôle depuis le téléphone** sur **Désactivé**.

Jusqu'à 8 téléphones peuvent être connectés. Pour déconnecter un seul téléphone, utilisez la liste **Téléphones connectés** dans la même section.

## Touches

| Touche | Action |
|---|---|
| ↑ / ↓ | Lecteur : chaîne suivante / précédente. Écran d'accueil : se déplacer dans la liste |
| ← / → | Lecteur : reculer / avancer. Écran d'accueil : groupe précédent / suivant |
| Retour chariot | Lecteur : afficher la barre de commandes. Écran d'accueil : lire la chaîne |
| Chiffres | Aller à la chaîne portant ce numéro |
| Retour arrière ou un seul 0 | Chaîne précédente |
| Espace | Pause / reprise |
| F ou double-clic | Plein écran |
| M | Couper le son |
| ⌥↑ / ⌥↓ ou + / − | Volume |
| L | Liste des chaînes |
| G | Guide des programmes |
| Échap | Retour |
| ⌘D | Ajouter aux favoris |
| ⌘F | Recherche |
| ⌘1 … ⌘4 | Disposition de l'écran d'accueil |
| ⌘, | Paramètres |

Toutes les commandes se trouvent aussi dans la barre des menus : **Fichier**, **Présentation** et **Chaîne**.

## Configuration requise

macOS 13 Ventura ou plus récent. Intel et Apple Silicon (version universelle).

## Compiler depuis les sources

1. Installez les Xcode Command Line Tools : `xcode-select --install`.
2. Téléchargez VLCKit (VideoLAN) et placez `VLCKit.framework` dans `mac/Vendor/`. Le fichier est trop volumineux pour ce dépôt.
3. Exécutez `bash build.sh` dans le dossier `mac`. L'application apparaît dans `build/`.

`TEST=1 bash build.sh` produit une version de test avec son propre nom, son propre identifiant, ses propres réglages et son propre dossier de données. Définissez `IPTV_DEMO=1` pour lancer l'application avec un dossier de données séparé (utile pour les captures d'écran). En mode démo, `IPTV_SILENT=1` coupe le son, et l'application accepte des commandes via la notification distribuée `local.iptvplayer.demo.command`, par exemple `go settings` ou `shot 01-home`. Les images vont dans le dossier indiqué par `IPTV_SHOT_DIR`. Une capture de fenêtre ne contient pas la vidéo : la commande `frame` enregistre l'image vidéo courante.

## Licence

[MPL-2.0](../LICENSE). Le moteur de lecture VLCKit est sous licence LGPL 2.1 ; le texte se trouve dans `Vendor/VLCKit-LICENSE.txt` et dans l'application.

> **À propos de la traduction.** Cette page a été traduite par un modèle d'IA et peut contenir des erreurs. Si vous remarquez une erreur, écrivez à epiai.lab [at] gmail.com ou [ouvrez un ticket sur GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) en indiquant l'endroit concerné.
>
> En cas de divergence entre cette traduction et le texte anglais, le texte anglais prévaut.
