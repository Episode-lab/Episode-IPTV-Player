<img src="docs/icon.png" width="128" height="128" alt="Icône Episode IPTV">

# Episode IPTV Player : lecteur IPTV pour Android, Mac, Windows et Linux

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![Platform: Windows 10/11 x64](https://img.shields.io/badge/Platform-Windows_10%2F11_x64-0078D6)
![Platform: Linux x86-64](https://img.shields.io/badge/Platform-Linux_x86--64-FCC624)
![Version: v1.4](https://img.shields.io/badge/Version-v1.4-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player est un lecteur IPTV gratuit et open source pour les box Android TV, les téléphones et les tablettes Android, pour Mac, pour Windows et pour Linux.** Il lit vos propres playlists M3U et M3U8, avec un guide TV et une archive de rattrapage (pour regarder des programmes passés). Une fenêtre caméra affiche des caméras de vidéosurveillance et des enregistreurs via RTSP à côté de la chaîne. L'application s'appelle Episode IPTV sur les quatre plateformes. L'interface existe en sept langues. L'application ne contient **aucune chaîne et aucune playlist** : vous ajoutez votre propre playlist, fournie par votre opérateur.

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · **Français** · [Türkçe](README.tr.md) · [Español](README.es.md)

[Fiche du site](https://episode-lab.github.io/etv.html) · Fait partie d'[Episode Lab](https://episode-lab.github.io)

> **Avertissement.** Ceci est une expérience, publiée à titre d'information et pour un usage personnel et non commercial. Elle est fournie en l'état, sans garantie. Vous êtes entièrement responsable du contenu que vous lisez et du respect des règles de votre opérateur et de votre pays. Lisez [DISCLAIMER.fr.md](DISCLAIMER.fr.md). Confidentialité : [PRIVACY.fr.md](PRIVACY.fr.md).

## Téléchargement

| Fichier | Pour | Ce que c'est |
|---|---|---|
| `Episode-IPTV-cam.apk` | Android 7.0 ou plus récent, ARM 32/64 bits | Episode IPTV pour les box Android TV, les téléphones et les tablettes, avec la fenêtre caméra. Le fichier garde son ancien nom afin que la version 1.2 avec caméra puisse se mettre à jour d'elle-même. |
| `Episode-IPTV-for-Mac-1.4.0.dmg` | macOS 13 ou plus récent, Intel et Apple Silicon | Episode IPTV for Mac. Voir [`mac/README.fr.md`](mac/README.fr.md). |
| `episode-iptv-1.4.0-x64.msi` | Windows 10 et 11, 64 bits | Episode IPTV pour Windows. Inclut des composants de VLC media player par VideoLAN, sous licence LGPL/GPL ; source : videolan.org. |
| `episode-iptv_1.4.0-1_amd64.deb` | Linux x86-64 (Ubuntu, Debian) | Episode IPTV pour Linux. apt installe avec lui libvlc5, vlc-plugin-base et ffmpeg. |

Tous les fichiers se trouvent sur la page de la [dernière version](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).

> **L'application Android sans caméra n'est plus mise à jour.** La version 1.2 de `Episode-IPTV.apk` (paquet `dev.tv.app`) ne recevra pas de nouvelles versions. Installez Episode IPTV 1.4 (`Episode-IPTV-cam.apk`) et ajoutez de nouveau votre playlist. Les playlists de l'application sans caméra ne sont pas transférées. Les deux applications peuvent rester ensemble sur l'appareil.

> **Les installateurs ne sont pas signés.** Windows SmartScreen et macOS affichent un avertissement à propos d'un développeur non identifié. Téléchargez les fichiers uniquement depuis la page Releases de ce projet. Les étapes sont décrites dans [Installer](#installer).

<p align="center">
  <img src="docs/screenshots/etv13-mac-player.jpg" alt="Episode IPTV sur Mac : une chaîne est en lecture, la barre de commandes est ouverte" width="760">
</p>

## Nouveautés de la version 1.4

- Télécommande mobile : pilotez le lecteur depuis le navigateur de votre téléphone, sur le même réseau domestique. Aucune application à installer. Sur Android, Mac, Windows et Linux. Voir [Télécommande mobile](#télécommande-mobile).
- La fenêtre caméra est toujours opaque : la chaîne ne transparaît plus à travers l'image de la caméra, quelle que soit la transparence des panneaux.
- Paramètres de la caméra : nouveau champ Port RTSP (souvent 554). Le champ d'adresse n'accepte que l'adresse IP ou le nom d'hôte de l'enregistreur ; un port web ou `http://` y est ignoré.
- Android : sur l'écran d'accueil, Retour vous demande d'appuyer une deuxième fois avant que l'application se ferme.
- Android : l'image de test de la caméra dans les Paramètres démarre correctement si vous l'ouvrez juste après avoir fermé la fenêtre caméra.

## Ce qui était nouveau dans la version 1.3

- Versions pour Windows et Linux (Ubuntu) : le même lecteur que sur Android, à la souris et au clavier.
- 7 langues d'interface : anglais, russe, ukrainien, allemand, français, turc, espagnol. Le premier lancement est toujours en anglais ; changez la langue dans les Paramètres.
- Langue audio préférée : version originale ou l'une des 7 langues. Le lecteur choisit la piste audio dans cette langue si le flux en propose une.
- Fenêtre caméra sur toutes les plateformes : une caméra IP (Hikvision, Dahua ou votre propre lien `rtsp://`) dans une petite fenêtre au-dessus de la chaîne, ou l'inverse. La caméra peut être désactivée dans les Paramètres.
- Android : une seule application pour les box TV et les téléphones, caméra intégrée.
- Taille des panneaux latéraux et transparence des panneaux.
- Retour à la chaîne précédente.
- Format d'image pour chaque chaîne.
- Fréquence de vérification des mises à jour : au démarrage, chaque jour, chaque semaine ou désactivée. Par défaut : chaque jour.
- Corrections (Android) : plus de scintillement de l'écran après la fermeture de la fenêtre caméra lorsque la caméra et la chaîne étaient inversées ; le passage d'une caméra à l'autre est plus rapide.

## Appareils pris en charge

| Appareil | Fichier | Remarques |
|---|---|---|
| Box Android TV ou Android TV, Android 7.0 ou plus récent | `Episode-IPTV-cam.apk` | Conçu pour une télécommande ou une air mouse. Les versions précédentes ont été vérifiées sur Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) et Allwinner H6 (Android 9). La version 1.4 a été vérifiée sur la box H618. |
| Téléphone ou tablette Android, Android 7.0 ou plus récent | `Episode-IPTV-cam.apk` | Les écrans sont conçus pour un téléviseur. Ils fonctionnent aussi au toucher. L'application fonctionne toujours en mode paysage. |
| Mac avec Intel ou Apple Silicon, macOS 13 Ventura ou plus récent | `Episode-IPTV-for-Mac-1.4.0.dmg` | Version universelle. macOS 12 et les versions antérieures ne sont **pas prises en charge**. |
| PC avec Windows 10 ou 11, 64 bits | `episode-iptv-1.4.0-x64.msi` | VLC est inclus dans l'installateur. Pas de version pour Windows sur ARM. |
| PC avec Linux x86-64 | `episode-iptv_1.4.0-1_amd64.deb` | Vérifié uniquement sur Ubuntu 26.04. Pas de version ARM64. |

## Ce qu'il fait

### Playlists

| Fonction | Détails |
|---|---|
| Façons d'ajouter | **Depuis un fichier** et **Depuis un lien** sur toutes les plateformes. **Depuis un téléphone** sur Android uniquement : scannez le code QR sur le téléviseur, puis collez un lien ou envoyez un fichier depuis le navigateur du téléphone. Sur Mac, Windows et Linux, vous pouvez aussi déposer un fichier sur la fenêtre. |
| Liens | Les liens courts (par exemple bit.ly) fonctionnent. L'application suit les redirections et les pages intermédiaires simples. Les liens de pages de Google Drive, GitHub, Dropbox et Pastebin sont transformés en liens directs vers le fichier. Vous pouvez omettre `http://`. |
| Formats | M3U et M3U8, y compris compressés en gzip. Les anciennes playlists en Windows-1251 sont lues correctement. Fichiers jusqu'à 80 Mo. |
| Plusieurs playlists | Conservez plusieurs playlists et passez de l'une à l'autre. Une playlist issue d'un lien est actualisée au démarrage de l'application lorsqu'elle date de plus de 24 heures, ou avec le bouton **Actualiser**. |
| Fichiers sous Android 11 et plus récent | La liste de fichiers intégrée affiche les clés USB et le stockage. Si Android y masque un fichier, appuyez sur **Sélecteur de fichiers système**. Certaines box n'ont pas de sélecteur de fichiers système ; utilisez alors **Depuis un lien** ou **Depuis un téléphone**. |

### Chaînes

| Fonction | Détails |
|---|---|
| Groupes et listes | Groupes de la playlist, **Toutes les chaînes**, **Favoris** et **Récents**. |
| Recherche | Recherche de chaînes par nom et de programmes dans le guide TV. |
| Changement de chaîne | Haut et Bas, Channel +/− et les touches numériques. **Chaîne précédente** ramène à la chaîne regardée juste avant (Android : le bouton de la barre du lecteur, la touche LAST ou un seul 0 ; Mac, Windows et Linux : Retour arrière). |
| Groupes 18+ | Masqués par défaut. Vous pouvez les afficher dans les réglages. |

### Guide TV et archive

| Fonction | Détails |
|---|---|
| Guide TV | Guide XMLTV à partir du lien de la playlist, ou de votre propre lien (aussi `.xml.gz`). |
| Archive (catch-up) | Regardez des programmes passés lorsque l'opérateur les fournit. Types de catch-up pris en charge : `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| Archive d'une chaîne jumelle | Si une chaîne n'a pas d'archive mais qu'une chaîne de même nom en a une, l'application propose cette archive. |

### Lecteur

| Fonction | Détails |
|---|---|
| Moteurs | Android : Media3 (ExoPlayer) et VLC ; **Auto** bascule sur VLC lorsque Media3 ne peut pas lire un format. Mac, Windows et Linux : VLC. |
| Pistes | Piste audio, sous-titres. Choix de la résolution sur Android et Mac (voir [Limites connues](#limites-connues)). |
| Langue audio préférée | **Comme dans le flux** ou l'une des 7 langues. Le lecteur choisit la piste audio dans cette langue si le flux en propose une. Le son n'est pas traduit. |
| Format d'image | Ajuster, Étirer, Zoomer et rogner, 16:9, 4:3. Le format est conservé séparément pour chaque chaîne. |
| Commandes | Pause, retour et avance rapides, bouton « Direct ». |
| Égalisation du volume | Facultative. Le volume reste le même sur toutes les chaînes. |
| Minuterie d'arrêt | Arrête la lecture après une durée définie sans activité (activée par défaut, 180 minutes). Une minute avant, elle demande « Vous regardez toujours ? ». |

### Apparence et langues

| Fonction | Détails |
|---|---|
| Écran d'accueil | Quatre dispositions : menu avec aperçu, grille, vignettes, vidéo en premier. |
| Panneaux | **Taille des panneaux latéraux** : Grand, Standard ou Petit. **Transparence des panneaux** : Opaque, 25 %, 50 % ou Transparent (Opaque par défaut). |
| Langues | Anglais, russe, ukrainien, allemand, français, turc et espagnol, sur les quatre plateformes. Le premier lancement est toujours en anglais ; changez la langue dans **Paramètres → Apparence**. Une partie des traductions a été faite par un modèle d'IA et n'a pas été vérifiée par des locuteurs natifs. |
| Couleurs | Cinq couleurs d'accent. |

### Mises à jour

| Fonction | Détails |
|---|---|
| Vérification des mises à jour | **Paramètres → Mises à jour** : version installée, bouton **Rechercher des mises à jour**, fréquence de vérification : **Au démarrage**, **Chaque jour**, **Chaque semaine** ou **Désactivé**. Par défaut : **Chaque jour**. |
| Android | Une fenêtre affiche la nouvelle version, de brèves notes de version et la taille du fichier. **Télécharger la mise à jour** confie le fichier au gestionnaire de téléchargements d'Android ; le fichier va dans **Téléchargements**. Ensuite, l'application vérifie le fichier : taille, SHA-256 de la version, nom du paquet, version et clé de signature. Vous touchez le fichier pour l'installer ; l'application n'installe rien elle-même. Les playlists, les favoris et les réglages sont conservés. |
| Mac, Windows, Linux | Windows et Linux : une fenêtre propose **Ouvrir la page de la version** ou **Me le rappeler plus tard**. Mac : **Ouvrir la page de la version** ou **Plus tard**. Vous téléchargez et installez vous-même le nouveau fichier. |

## Fenêtre caméra

La fenêtre caméra fait partie de l'application sur les quatre plateformes. Elle est **activée par défaut**. Pour la désactiver, utilisez l'interrupteur **Caméra de surveillance** dans **Paramètres → Caméras**. Lorsqu'elle est désactivée, le bouton **Caméra** est masqué dans la barre du lecteur.

<p align="center">
  <img src="docs/screenshots/etv13-mac-camera.png" alt="Episode IPTV sur Mac : la fenêtre caméra par-dessus une chaîne (image de test)" width="760">
</p>

| Fonction | Détails |
|---|---|
| Fenêtre caméra | Le bouton **Caméra** de la barre du lecteur ouvre une petite fenêtre au-dessus de la chaîne. La chaîne continue d'être lue. |
| Échange | Échangez la caméra et la chaîne : la caméra passe en plein écran et la chaîne passe dans la petite fenêtre. |
| Boutons de la fenêtre | Caméra précédente / suivante, échange, taille de la fenêtre (trois tailles), position de la fenêtre (quatre coins), fermer. |
| Appareils | Enregistreurs et caméras **Hikvision** et **Dahua**, ou **Lien personnalisé** (`rtsp://…`). |
| Adresse de l'enregistreur | Adresse IP ou nom d'hôte de l'enregistreur, par exemple `192.0.2.10`. Le port RTSP est un champ séparé (souvent 554). |
| Flux principal / sous-flux | La petite fenêtre utilise le sous-flux. **Image nette en plein écran** (désactivé par défaut) utilise le flux principal lorsque la caméra est en plein écran. |
| Connexion | RTSP sur TCP. **Sans son** : la fenêtre caméra ne lit aucun son. |
| Identifiant | Un identifiant et un mot de passe que vous saisissez vous-même. Ils sont enregistrés sur l'appareil et **ne sont pas chiffrés**. |
| Saisie depuis un ordinateur ou un téléphone (Android uniquement) | **Afficher l'adresse** démarre sur la box une petite page web, uniquement dans votre réseau local. Elle utilise du HTTP simple à l'intérieur de votre réseau et s'arrête lorsque vous la fermez, après 20 minutes, ou lorsque l'application passe en arrière-plan. Sur Mac, Windows et Linux, vous saisissez les champs dans les Paramètres. |

## Télécommande mobile

<p align="center"><img src="docs/screenshots/etv14-remote.jpg" alt="Episode IPTV avec la télécommande web sur le téléphone" width="760"></p>

Pilotez Episode IPTV depuis le navigateur de votre téléphone. Aucune application n'est nécessaire. Le téléphone et le lecteur doivent être sur le même réseau domestique (un routeur ou Wi-Fi). La télécommande fonctionne uniquement dans votre réseau domestique : le lecteur n'envoie rien sur Internet.

**Ouvrez le panneau de la télécommande dans le lecteur**

- Box Android TV, téléphone ou tablette, Windows, Linux : appuyez sur le bouton téléphone en bas du menu latéral, ou ouvrez **Paramètres → Télécommande mobile**. Dans le lecteur, le menu propose aussi **Connecter la télécommande**.
- Mac : choisissez **Connecter la télécommande** dans le menu de l'écran d'accueil ou dans le menu du lecteur, ou ouvrez **Paramètres → Télécommande mobile**.

Le panneau affiche un code QR, l'adresse du lecteur et un code. Le code est valable 5 minutes, puis un nouveau code apparaît.

**Connectez le téléphone**

1. Ouvrez le panneau de la télécommande dans le lecteur.
2. Pointez l'appareil photo du téléphone vers le code QR et ouvrez le lien.
3. La télécommande s'ouvre dans le navigateur : dans Chrome sur Android, dans Safari sur iPhone.
4. Facultatif : ajoutez une icône sur l'écran d'accueil. Chrome sur Android : menu **⋮ → Ajouter à l'écran d'accueil**. Safari sur iPhone : **Partager → Sur l'écran d'accueil**.

**Ce que fait la télécommande** : flèches et OK, Retour, Menu, chaîne suivante et précédente, numéro de chaîne, volume et coupure du son, pause, retour de 30 s, direct, liste des chaînes, guide TV, archives, favori, caméra, paramètres.

**Désactiver** : **Paramètres → Télécommande mobile → Contrôle depuis le téléphone** : **Désactivé**. Pour déconnecter un seul téléphone, utilisez la liste **Téléphones connectés** sur le même écran.

Jusqu'à 8 téléphones peuvent être connectés. Si la télécommande affiche **Non connecté**, ouvrez le panneau de la télécommande dans le lecteur et scannez le nouveau code QR.

## Installer

### Android

1. Téléchargez `Episode-IPTV-cam.apk` depuis la [dernière version](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Copiez le fichier sur une clé USB, ou téléchargez-le directement sur l'appareil.
3. Autorisez les installations depuis des **sources inconnues** pour votre gestionnaire de fichiers ou votre navigateur. Sous Android 8 et plus récent, Android le demande lorsque vous ouvrez le fichier.
4. Ouvrez le fichier avec un gestionnaire de fichiers et appuyez sur **Installer**.
5. **Google Play Protect** peut afficher un avertissement pour les applications installées en dehors du store. S'il apparaît pour votre propre fichier issu de cette page de version, appuyez sur **Plus de détails**, puis sur **Installer quand même**. Ne désactivez pas Play Protect.
6. Ouvrez **Episode IPTV**. Sur le premier écran, choisissez **Ajouter une playlist** : **Depuis un fichier**, **Depuis un lien** ou **Depuis un téléphone** (scannez le code QR).
7. Choisissez une chaîne et appuyez sur **OK**. Appuyez de nouveau sur **OK** pour le plein écran.

**Mise à jour depuis la version 1.2.** La version 1.2 avec caméra (`Episode IPTV cam`, paquet `dev.tv.app.cam`) se met à jour sur place : utilisez **Paramètres → Mises à jour**, ou installez `Episode-IPTV-cam.apk` par-dessus. Vos données sont conservées. Après la mise à jour, le nom affiché à l'écran est « Episode IPTV ». L'application sans caméra (`dev.tv.app`) est une application distincte : voir la remarque sous [Téléchargement](#téléchargement).

**Signature.** L'APK est signé avec une clé de débogage, la même clé que les versions précédentes. Il est conçu pour votre propre appareil, pas pour une boutique d'applications.

Installer depuis un ordinateur (ADB) :

```
adb connect <box-address>:5555
adb install -r Episode-IPTV-cam.apk
```

### Mac

1. Téléchargez `Episode-IPTV-for-Mac-1.4.0.dmg` depuis la [dernière version](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) et ouvrez-le.
2. Faites glisser **Episode IPTV** dans **Applications**. Si vous avez l'ancienne application « Episode IPTV for Mac », vous pouvez la supprimer ensuite ; vos réglages sont conservés.
3. Au premier lancement, macOS avertit d'un développeur non identifié. Faites un clic droit sur l'application et choisissez **Ouvrir**, ou ouvrez **Réglages Système → Confidentialité et sécurité** et choisissez **Ouvrir quand même**.
4. Ajoutez votre playlist depuis un fichier ou un lien.

Détails : [`mac/README.fr.md`](mac/README.fr.md).

### Windows

1. Téléchargez `episode-iptv-1.4.0-x64.msi` depuis la [dernière version](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) et ouvrez-le. Vous n'avez pas besoin d'installer VLC : il est inclus dans l'installateur.
2. Si SmartScreen affiche « Windows a protégé votre ordinateur », choisissez **Informations complémentaires**, puis **Exécuter quand même**.
3. Ouvrez Episode IPTV via **Démarrer → Episode Lab → Episode IPTV** ou via le raccourci du bureau, et ajoutez votre playlist.

### Linux

1. Téléchargez `episode-iptv_1.4.0-1_amd64.deb` depuis la [dernière version](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Installez-le avec apt : `sudo apt install ./episode-iptv_1.4.0-1_amd64.deb`. apt installe aussi libvlc5, vlc-plugin-base et ffmpeg.
3. Ouvrez Episode IPTV depuis le menu des applications et ajoutez votre playlist.

## Configuration requise

| Plateforme | Configuration requise |
|---|---|
| Android | Android 7.0 ou plus récent (API 24) ; l'application cible Android 15 (API 35). Processeur ARM : 32 bits (`armeabi-v7a`) ou 64 bits (`arm64-v8a`), les deux dans un seul APK. Il ne s'installe **pas** sur les appareils x86. |
| Mac | macOS 13 Ventura ou plus récent. Intel ou Apple Silicon. |
| Windows | Windows 10 ou 11, 64 bits (x64). Inclut des composants de VLC media player par VideoLAN, sous licence LGPL/GPL ; source : videolan.org. |
| Linux | x86-64, un système basé sur Debian avec apt (Ubuntu, Debian). Paquets libvlc5, vlc-plugin-base et ffmpeg. Vérifié uniquement sur Ubuntu 26.04. |

## Différences entre les plateformes

Les quatre applications partagent les écrans et la plupart des fonctions. Voici les différences :

| Fonction | Android | Mac | Windows | Linux |
|---|---|---|---|---|
| Moteurs | Media3 et VLC | VLC | VLC | VLC |
| Playlist depuis un téléphone (code QR) | oui | non | non | non |
| Réglage des caméras depuis un téléphone ou un ordinateur (page web) | oui | non | non | non |
| Choix de la résolution dans le lecteur | oui | oui | non (voir Limites connues) | non (voir Limites connues) |
| Choix du décodage matériel / logiciel | oui | oui | oui | non (décodage logiciel) |
| Sortie audio (standard / directe vers le récepteur), mode d'affichage TV | oui | non | non | non |
| Mise à jour | télécharge l'APK ; vous l'installez | ouvre la page de la version | ouvre la page de la version | ouvre la page de la version |
| Commande | télécommande, air mouse, toucher | clavier et souris, barre des menus | clavier et souris | clavier et souris |

## Limites connues

- Fichiers finaux : le MSI a été installé et lancé sous Windows 10 dans une machine virtuelle sans VLC système (le VLC de l'installateur a été utilisé) ; la vidéo a été vérifiée dans une version d'essai issue du même code. Le deb a été lancé sans être installé ; la vidéo sous Linux a été vérifiée dans une version d'essai issue du même code. Le DMG a été lancé en mode démo ; l'APK a tourné dans un émulateur Android 14, pas sur un boîtier TV.
- La mise à jour depuis la version 1.2 dans l'application n'a été lancée sur aucune plateforme.
- Windows : le son, le décodage matériel et le démarrage avec Windows n'ont pas été vérifiés. Seule l'interface en anglais a été vérifiée sous Windows.
- Windows et Linux : le choix de la résolution n'est pas encore disponible.
- Linux : vérifié uniquement sur Ubuntu 26.04.
- L'archive (catch-up) n'a pas été vérifiée avec de vraies chaînes sur Mac, Windows et Linux.
- La fenêtre caméra n'a pas de son.
- Les traductions de l'interface n'ont été vérifiées à l'écran qu'en partie.

## Besoin d'une playlist ?

L'application n'a pas de playlists propres. Elle a été testée avec un fournisseur de playlists qui propose une période d'essai gratuite. Lien partenaire : https://episode-lab.github.io/go/iptv/

## Captures d'écran

L'application n'affiche aucune chaîne propre. Les captures d'écran utilisent des flux de test publics.

<p align="center">
  <img src="docs/screenshots/etv13-android-player.jpg" alt="Episode IPTV sur Android : une chaîne est en lecture" width="760">
</p>
<p align="center">Android : une chaîne est en lecture.</p>

| Mac : Paramètres, Apparence | Linux (Ubuntu) | Windows 10 |
|---|---|---|
| ![Episode IPTV sur Mac : Paramètres, Apparence : langue, écran d'accueil, taille et transparence des panneaux](docs/screenshots/etv13-mac-settings-language.jpg) | ![Episode IPTV sous Linux (Ubuntu) : une chaîne est en lecture](docs/screenshots/etv13-linux-player.png) | ![Episode IPTV sous Windows 10 : une chaîne est en lecture](docs/screenshots/etv13-windows-player.jpg) |

Sections des réglages Android (version précédente) :

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Réglages d'Episode IPTV sur une box Android TV : Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

Vidéo de démonstration sur les captures : Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Compiler depuis les sources

**Android.** Il vous faut JDK 17 et le SDK Android (platform 35).

```
./gradlew test                  # unit tests
./gradlew assembleV1cRelease    # Episode IPTV (Episode-IPTV-cam.apk)
```

Les fichiers APK apparaissent dans `app/build/outputs/apk/`. Si `gradlew` n'est pas exécutable après le téléchargement, exécutez d'abord `chmod +x gradlew`. La version `v1` (paquet `dev.tv.app`, sans caméra) est toujours dans le code, mais elle n'est plus publiée.

| Version | Paquet | Nom dans le lanceur |
|---|---|---|
| `v1c` | `dev.tv.app.cam` | Episode IPTV |
| `v1` (non publiée) | `dev.tv.app` | Episode IPTV |

**Windows et Linux.** Le code se trouve dans `desktop/` (Kotlin, Compose Multiplatform, vlcj). Il vous faut JDK 17. Compilez sur le système cible :

```
cd desktop
./gradlew packageReleaseDeb     # Linux: .deb (needs dpkg-deb)
gradlew.bat packageReleaseMsi   # Windows: .msi
```

**Mac.** Voir [`mac/README.fr.md`](mac/README.fr.md).

## Confidentialité

Pas de compte, pas d'analyse, pas de serveur du développeur. L'application se connecte aux adresses de playlist, de guide, de logos et de caméras que vous ajoutez, et à `api.github.com` pour la vérification des mises à jour. Détails : [PRIVACY.fr.md](PRIVACY.fr.md).

## Licence

[Mozilla Public License 2.0](LICENSE). Si vous modifiez des fichiers de ce projet, les fichiers modifiés restent sous MPL 2.0 et vous conservez les mentions de droit d'auteur. © 2026 Episode Lab.

Composants tiers et leurs licences : [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) (en anglais).

> **À propos de la traduction.** Cette page a été traduite par un modèle d'IA et peut contenir des erreurs. Si vous remarquez une erreur, écrivez à epiai.lab [at] gmail.com ou [ouvrez un ticket sur GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) en indiquant l'endroit concerné.
>
> En cas de divergence entre cette traduction et le texte anglais, le texte anglais prévaut.
