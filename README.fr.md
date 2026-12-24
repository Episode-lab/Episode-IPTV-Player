<img src="docs/icon.png" width="128" height="128" alt="Icône Episode IPTV">

# Episode IPTV Player : lecteur IPTV pour box Android TV et Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: ARM 32 and 64-bit](https://img.shields.io/badge/CPU-armeabi--v7a_%7C_arm64--v8a-blue)
![Version: v1.2](https://img.shields.io/badge/Version-v1.2-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player est un lecteur IPTV gratuit et open source pour les box Android TV et pour Mac.** Il lit vos propres playlists M3U et M3U8, avec un guide TV et une archive de rattrapage (pour regarder des programmes passés). La version cam ajoute une fenêtre caméra : elle affiche des caméras de vidéosurveillance et des enregistreurs via RTSP à côté de la chaîne. Il est conçu pour une télécommande TV et une souris aérienne. L'application ne contient **aucune chaîne et aucune playlist** : vous ajoutez votre propre playlist, fournie par votre opérateur.

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · **Français** · [Türkçe](README.tr.md) · [Español](README.es.md)

[Fiche du site](https://episode-lab.github.io/etv.html) · Fait partie d'[Episode Lab](https://episode-lab.github.io)

> **Avertissement.** Ceci est une expérience, publiée à titre d'information et pour un usage personnel et non commercial. Elle est fournie en l'état, sans garantie. Vous êtes entièrement responsable du contenu que vous lisez et du respect des règles de votre opérateur et de votre pays. Lisez [DISCLAIMER.md](DISCLAIMER.fr.md).

## Téléchargement

| Fichier | Pour | Ce que c'est |
|---|---|---|
| `Episode-IPTV.apk` | Android 7.0 ou plus récent | Le lecteur. |
| `Episode-IPTV-cam.apk` | Android 7.0 ou plus récent | Le même lecteur et une fenêtre pour caméras IP et enregistreurs. |
| `Episode-IPTV-for-Mac-1.2.0.dmg` | macOS 13 ou plus récent | Le lecteur pour Mac (Intel et Apple Silicon). Voir [`mac/README.md`](mac/README.md). |

Tous les fichiers se trouvent sur la page de la [dernière version](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest). Les versions v1.0 et v1.1 utilisaient les anciens noms `ETV.apk`, `ETV-cam.apk` et `ETV-for-Mac-…`.

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Réglages d'Episode IPTV Player sur une box Android TV : Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

## Appareils pris en charge

| Appareil | Application | Remarques |
|---|---|---|
| Box Android TV ou Android TV, Android 7.0 ou plus récent | Episode IPTV, Episode IPTV cam | Conçu pour une télécommande ou une souris aérienne. Testé sur Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) et Allwinner H6 (Android 9). |
| Téléphone ou tablette Android, Android 7.0 ou plus récent | Episode IPTV, Episode IPTV cam | Les écrans sont conçus pour un téléviseur. Ils fonctionnent aussi au toucher. L'application fonctionne toujours en mode paysage. |
| Mac avec Intel ou Apple Silicon, macOS 13 Ventura ou plus récent | Episode IPTV for Mac | Version universelle. macOS 12 et les versions antérieures ne sont **pas prises en charge**. |

## Ce qu'il fait

### Playlists

| Fonction | Détails |
|---|---|
| Trois façons d'ajouter | **From a file** (clé USB ou stockage), **From a link**, ou **From a phone** : scannez le code QR sur le téléviseur, puis collez un lien ou envoyez un fichier depuis le navigateur du téléphone. |
| Liens | Les liens courts (par exemple bit.ly) fonctionnent. L'application suit les redirections et les pages intermédiaires simples. Les liens de pages de Google Drive, GitHub, Dropbox et Pastebin sont transformés en liens directs vers le fichier. Vous pouvez omettre `http://`. |
| Formats | M3U et M3U8, y compris compressés en gzip. Les anciennes playlists en Windows-1251 sont lues correctement. Fichiers jusqu'à 80 Mo. |
| Plusieurs playlists | Conservez plusieurs playlists et passez de l'une à l'autre. Une playlist issue d'un lien est actualisée une fois par jour en arrière-plan, ou avec le bouton **Refresh**. |
| Fichiers sous Android 11 et plus récent | La liste de fichiers intégrée affiche les clés USB et le stockage. Si Android y masque un fichier, appuyez sur **System file picker**. Certaines box n'ont pas de sélecteur de fichiers système ; utilisez alors **From a link** ou **From a phone**. |

### Chaînes

| Fonction | Détails |
|---|---|
| Groupes et listes | Groupes de la playlist, **All channels**, **Favourites** (maintenez OK sur une chaîne) et **Recent** (les 40 dernières chaînes). |
| Recherche | Recherche de chaînes par nom et de programmes dans le guide TV (8 jours en arrière, 2 jours en avant). |
| Changement de chaîne | Haut et Bas, Channel +/− et les touches numériques de la télécommande. |
| Groupes 18+ | Masqués par défaut. Vous pouvez les afficher dans les réglages. |

### Guide TV et archive

| Fonction | Détails |
|---|---|
| Guide TV | Guide XMLTV à partir du lien de la playlist, ou de votre propre lien (aussi `.xml.gz`). Il est actualisé toutes les 12 heures. |
| Archive (catch-up) | Regardez des programmes passés lorsque l'opérateur les fournit. Types de catch-up pris en charge : `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| Archive d'une chaîne jumelle | Si une chaîne n'a pas d'archive mais qu'une chaîne de même nom en a une, l'application propose cette archive. |

### Lecteur

| Fonction | Détails |
|---|---|
| Deux moteurs | Media3 (ExoPlayer) et VLC. **Auto** bascule sur VLC lorsque Media3 ne peut pas lire un format. |
| Pistes | Piste audio, langue audio préférée, sous-titres, résolution. La résolution **Auto** suit la vitesse de la connexion. |
| Commandes | Pause, retour et avance rapides avec un pas de 10 s, 30 s, 1 min ou 5 min, bouton "Live". Gauche et Droite changent le volume lorsque la barre est masquée. |
| Tampon | Un tampon plus grand pour un Internet lent : la chaîne démarre plus lentement mais se fige moins souvent. |
| Minuterie d'arrêt | Arrête la lecture après une durée définie sans activité de la télécommande ou de la souris. Une minute avant, elle demande "Are you still watching?". |

### Image et son

| Fonction | Détails |
|---|---|
| Mode TV | La box peut faire passer le téléviseur en 4K pour les chaînes 4K, et aussi s'adapter à la fréquence d'images. Cela ne fonctionne que si la box signale plusieurs modes d'affichage. |
| Décodeur vidéo | Matériel (par défaut) ou logiciel, pour les chaînes avec des blocs ou une image noire. |
| Format d'image | Fit, Stretch, Zoom and crop, 16:9, 4:3. |
| Sortie audio | **Standard** : la box décode le son et mixe le 5.1 et le 7.1 en stéréo. **Direct** : le Dolby et le DTS vont au récepteur tels quels. |
| Égalisation du volume | Facultative. Le volume reste le même sur toutes les chaînes. |

### Apparence et démarrage

| Fonction | Détails |
|---|---|
| Écran d'accueil | Quatre dispositions : menu avec aperçu, grille (6 à 10 chaînes par ligne), vignettes, vidéo en premier. |
| Couleurs et langues | Cinq couleurs d'accent. Anglais, russe et ukrainien. |
| Démarrage | Lire la dernière chaîne au démarrage. **Start with the box** : l'application s'ouvre après l'allumage de la box. Pour cela, Android 10 et plus récent demandent d'autoriser "Display over other apps". |

### Mises à jour

| Fonction | Détails |
|---|---|
| Vérification des mises à jour | Section de réglages **Updates** : version installée, bouton **Check for updates**, interrupteur **Check at start**. |
| Vérification au démarrage | Activée par défaut. L'application vérifie GitHub au démarrage, au plus une fois par jour. Vous pouvez la désactiver. |
| Nouvelle version | Une fenêtre au-dessus de tous les écrans affiche la nouvelle version, de brèves notes de version et la taille du fichier. **Download update** confie le fichier au gestionnaire de téléchargements d'Android. Le fichier va dans le dossier **Downloads** (Android 7–9 : le dossier de l'application sur le stockage de l'appareil), avec une notification de téléchargement. Ensuite, l'application vérifie le fichier : taille, SHA-256 de la version, nom du paquet, version et clé de signature. Si la vérification échoue, l'application supprime le fichier et affiche l'erreur. **Remind later** masque la fenêtre pendant 24 heures. **Open release page** ouvre la version dans le navigateur. |
| Installation | L'application télécharge le fichier ; vous le touchez pour l'installer. Ouvrez la notification de téléchargement ou l'application **Downloads** et touchez le fichier. L'application n'installe rien et n'ouvre pas elle-même le programme d'installation. Android peut vous demander une fois d'autoriser les installations depuis l'application qui ouvre le fichier (par exemple Files ou Downloads). Sur une box sans application Downloads, ouvrez le fichier dans un gestionnaire de fichiers. |
| Vos données | Les playlists, les favoris, les chaînes récentes, les réglages et les réglages des caméras sont conservés. Cela fonctionne parce que le nom du paquet et la clé de signature restent les mêmes. |

### Caméras (Episode IPTV cam)

Voir [Fenêtre caméra](#fenêtre-caméra-episode-iptv-cam) ci-dessous.

### Mac

Episode IPTV for Mac est un lecteur plus simple : playlists depuis un fichier ou un lien, groupes, recherche, favoris, guide XMLTV, pistes audio, plein écran et commande au clavier. Il n'a ni archive ni fenêtre caméra. Détails : [`mac/README.md`](mac/README.md).

## Fenêtre caméra (Episode IPTV cam)

La version `Episode IPTV cam` ajoute une fenêtre pour les caméras IP et les enregistreurs vidéo. La version normale `Episode IPTV` ne contient aucun code pour les caméras.

| Fonction | Détails |
|---|---|
| Fenêtre caméra | Le bouton **Camera** de la barre du lecteur ouvre une petite fenêtre au-dessus de la chaîne. La chaîne continue d'être lue. |
| Échange | Cliquez sur la fenêtre, ou maintenez le bouton **Camera** : la caméra passe en plein écran et la chaîne passe dans la petite fenêtre. **Back** remet la chaîne en plein écran. |
| Boutons de la fenêtre | Caméra précédente / suivante, échange, taille de la fenêtre (petite, moyenne, grande), position de la fenêtre (quatre coins), fermer. |
| Appareils | Enregistreurs et caméras **Hikvision** et **Dahua**, ou **Own link**. |
| Adresse de l'enregistreur | Adresse et port de l'enregistreur, par exemple `192.0.2.10`. Sans port, l'application utilise 554. |
| Numéros de caméras | Un champ de texte, par exemple `1-4` ou `1,2,5`. Vide signifie `1-4`. Numéros de 1 à 64. |
| Chemins des flux | Hikvision : `/Streaming/Channels/N01` (flux principal) et `/Streaming/Channels/N02` (sous-flux). Dahua : `/cam/realmonitor?channel=N&subtype=0` (principal) et `subtype=1` (sous-flux). |
| Liens personnels | Liens `rtsp://…`, un par caméra, séparés par des espaces, des retours à la ligne ou des virgules. |
| Identifiant | Un identifiant et un mot de passe pour toutes les caméras de l'enregistreur. Vous les saisissez vous-même. |
| Flux principal / sous-flux | La petite fenêtre utilise le sous-flux léger avec décodage logiciel, de sorte que le décodeur matériel reste à la chaîne. **Sharp picture in full screen** (désactivé par défaut) utilise le flux principal lorsque la caméra est en plein écran. |
| Connexion | RTSP sur TCP via LibVLC, sans son. Si la caméra ne répond pas, l'application réessaie toutes les 5 secondes. Le flux s'arrête lorsque la fenêtre se ferme ou que l'application passe en arrière-plan. |
| Test | **Test** dans **Settings → Cameras** enregistre les champs et affiche la première caméra dans un aperçu. |
| Saisie depuis un ordinateur ou un téléphone | **Show address** démarre sur la box une petite page web, uniquement dans votre réseau local. Ouvrez l'adresse dans un navigateur du même réseau et remplissez-y les champs. L'adresse contient un code aléatoire. La page n'affiche jamais le mot de passe enregistré. Elle s'arrête lorsque vous appuyez sur **Close**, après 20 minutes, ou lorsque l'application passe en arrière-plan. La page utilise du HTTP simple à l'intérieur de votre réseau. |
| Où se trouve le mot de passe | Dans les réglages privés de l'application sur la box. Il n'est **pas chiffré**. La sauvegarde Android est désactivée pour cette application, donc le mot de passe ne va pas dans une sauvegarde dans le cloud. |

## Installer l'APK

1. Téléchargez `Episode-IPTV.apk` (ou `Episode-IPTV-cam.apk`) depuis la [dernière version](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Copiez le fichier sur une clé USB, ou téléchargez-le directement sur l'appareil.
3. Autorisez les installations depuis des **unknown sources** pour votre gestionnaire de fichiers ou votre navigateur. Sous Android 8 et plus récent, Android le demande lorsque vous ouvrez le fichier. Le nom de cet interrupteur varie selon les appareils.
4. Ouvrez le fichier avec un gestionnaire de fichiers et appuyez sur **Install**.
5. **Google Play Protect** peut afficher un avertissement pour les applications installées en dehors du store. Lisez l'avertissement. S'il apparaît encore et que le fichier est votre propre fichier de confiance issu de cette page de version, appuyez sur **More details**, puis sur **Install anyway**. Ne désactivez pas Play Protect.
6. Ouvrez **Episode IPTV**. Sur le premier écran, choisissez **Add playlist**.
7. Ajoutez votre playlist : **From a file**, **From a link** ou **From a phone** (scannez le code QR avec l'appareil photo du téléphone).
8. Choisissez une chaîne et appuyez sur **OK**. Appuyez de nouveau sur **OK** pour le plein écran.

**Mise à jour.** Utilisez **Settings → Updates** dans l'application, ou installez le nouvel APK par-dessus l'ancien. Installez la même version : `Episode-IPTV.apk` par-dessus `Episode IPTV` (ou l'ancien `ETV`), `Episode-IPTV-cam.apk` par-dessus `Episode IPTV cam` (ou l'ancien `ETV cam`). Vos données sont conservées. Les deux versions sont des applications distinctes avec des données distinctes : elles ne partagent ni playlists ni réglages.

**Signature.** L'APK est signé avec une clé de débogage, la même clé que v1.0 et v1.1. Il est conçu pour votre propre appareil, pas pour une boutique d'applications. Comme la clé est la même, la nouvelle version s'installe par-dessus l'ancienne et conserve vos données.

### Installer avec un ordinateur (ADB)

```
adb connect <box-address>:5555
adb install -r Episode-IPTV.apk
```

## Configuration requise

- **Android 7.0 ou plus récent** (API 24). L'application cible Android 15 (API 35).
- **Processeur ARM** : 32 bits (`armeabi-v7a`) ou 64 bits (`arm64-v8a`). Un seul APK contient les deux. Il ne s'installe **pas** sur les appareils x86.
- Testé sur des box TV : Amlogic S905W2 (Android 11), Allwinner H618 (Android 12), Allwinner H6 (Android 9).
- Mac : macOS 13 Ventura ou plus récent, voir [`mac/README.md`](mac/README.md).

## Besoin d'une playlist ?

L'application n'a pas de playlists propres. Elle a été testée avec un fournisseur de playlists qui propose une période d'essai gratuite. Lien partenaire : https://episode-lab.github.io/go/iptv/

## Captures d'écran

L'application n'affiche aucune chaîne propre. Les captures d'écran montrent la version 1.1 (ancien nom ETV).

<p align="center">
  <img src="docs/screenshots/etv-menu.png" alt="Menu principal d'Episode IPTV Player : Channels, Favourites, Recent, TV guide, Archive, Search, Playlists, Settings" width="260">
</p>
<p align="center">
  <img src="docs/screenshots/etv-player-bar.png" alt="Barre d'Episode IPTV Player : liste, direct, archive, guide TV, précédent, retour rapide, pause, avance rapide, suivant, favori, caméra, réglages, arrêt" width="760">
</p>

## Compiler depuis les sources

Il vous faut JDK 17 et le SDK Android (platform 35).

```
./gradlew test                  # unit tests
./gradlew assembleV1Release     # Episode IPTV
./gradlew assembleV1cRelease    # Episode IPTV cam
```

Les fichiers APK apparaissent dans `app/build/outputs/apk/`. Si `gradlew` n'est pas exécutable après le téléchargement, exécutez d'abord `chmod +x gradlew`.

| Version | Paquet | Nom dans le lanceur |
|---|---|---|
| `v1` | `dev.tv.app` | Episode IPTV |
| `v1c` | `dev.tv.app.cam` | Episode IPTV cam |

## Confidentialité

- Pas de compte, pas d'analyse, pas de serveur du développeur.
- L'application se connecte aux adresses de playlist, de guide et de logos que vous ajoutez, et (version cam) aux adresses de caméras que vous saisissez.
- **Mises à jour :** l'application se connecte à `api.github.com` lorsqu'elle vérifie les mises à jour. Cette vérification est **activée par défaut** au démarrage (au plus une fois par jour), et vous pouvez la désactiver dans **Settings → Updates**. Lorsque vous appuyez sur **Download update**, le gestionnaire de téléchargements d'Android enregistre le fichier depuis `github.com` et son serveur de fichiers dans **Downloads**. L'application lit le fichier uniquement pour le vérifier et ne l'installe pas. L'application n'envoie aucun identifiant. Elle envoie seulement l'en-tête `User-Agent` avec la version de l'application, par exemple `EpisodeIPTV/v1.2`. GitHub voit votre adresse IP, comme n'importe quel serveur web.
- **From a phone** et **Enter from a computer or phone** démarrent une petite page web uniquement dans votre réseau local, tant que cet écran est ouvert.
- Les playlists, les favoris et les réglages restent sur votre appareil.

## Licence

[Mozilla Public License 2.0](LICENSE). Si vous modifiez des fichiers de ce projet, les fichiers modifiés restent sous MPL 2.0 et vous conservez les mentions de droit d'auteur. © 2026 Episode Lab.

> **À propos de la traduction.** Cette page a été traduite par un modèle d'IA et peut contenir des erreurs. Si vous remarquez une erreur, écrivez à epiai.lab@gmail.com ou [ouvrez un ticket sur GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) en indiquant l'endroit concerné.
