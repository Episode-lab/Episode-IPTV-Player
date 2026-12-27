# Third-party software

The source code of Episode IPTV is licensed under the Mozilla Public License 2.0 ([LICENSE](LICENSE)). The released app files also contain third-party components under their own licences. They are listed below.

## Components that make the app files GPL-3.0

- **vlcj** and **vlcj-natives** (Caprica Software), GPL-3.0. Used in the Windows and Linux app.
- **Jellyfin Media3 FFmpeg decoder** (`org.jellyfin.media3:media3-ffmpeg-decoder`), GPL-3.0, with FFmpeg. Used in the Android app.

MPL-2.0 allows its files to be combined with GPL code (MPL-2.0, section 3.3). Because of these components, the Windows, Linux and Android app files as a whole are distributed under the terms of GPL-3.0. The complete source code of each release is this repository at the release tag. The files of this repository stay under MPL-2.0. Text: [LICENSES/GPL-3.0.txt](LICENSES/GPL-3.0.txt).

## Other components

| Component | Used in | Licence |
|---|---|---|
| VLC media player 3.0.23 components by VideoLAN (libvlc, libvlccore, plugins) | Windows installer | LGPL/GPL; source: videolan.org. COPYING.txt, AUTHORS.txt and README.txt of VLC are copied into the installer. |
| LibVLC for Android (`org.videolan.android:libvlc-all`) | Android app | LGPL-2.1 ([LICENSES/LGPL-2.1.txt](LICENSES/LGPL-2.1.txt)) |
| VLCKit (VideoLAN) | Mac app | LGPL-2.1 ([mac/Vendor/VLCKit-LICENSE.txt](mac/Vendor/VLCKit-LICENSE.txt)) |
| JNA (`jna-jpms`, `jna-platform-jpms`) | Windows and Linux app | LGPL-2.1-or-later or Apache-2.0 ([LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt)) |
| AndroidX Media3, Jetpack Compose, AndroidX Activity and ProfileInstaller | Android app | Apache-2.0 ([LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt)) |
| Compose Multiplatform, Skiko, kotlinx.coroutines | Windows and Linux app | Apache-2.0 ([LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt)) |
| Coil | Android app | Apache-2.0 ([LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt)) |
| ZXing core | Android, Windows and Linux app | Apache-2.0 ([LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt)) |
| sqlite-jdbc (xerial) | Windows and Linux app | Apache-2.0 ([LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt)) |
| JSON in Java (`org.json`) | Windows and Linux app | Public domain |
| Java runtime added by jpackage: Eclipse Temurin 17 (Windows package), OpenJDK 17 from Ubuntu (Linux package) | Windows and Linux packages | GPL-2.0 with Classpath Exception |
| Manrope font, © 2019 The Manrope Project Authors | all apps | SIL Open Font License 1.1 ([LICENSES/OFL-1.1.txt](LICENSES/OFL-1.1.txt)) |

On Linux, VLC and FFmpeg are not inside the package. apt installs them from the system repositories (libvlc5, vlc-plugin-base, ffmpeg) under their own licences.

Names of components belong to their owners.
