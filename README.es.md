<img src="docs/icon.png" width="128" height="128" alt="Icono de Episode IPTV">

# Episode IPTV Player: reproductor IPTV para Android, Mac, Windows y Linux

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![Platform: Windows 10/11 x64](https://img.shields.io/badge/Platform-Windows_10%2F11_x64-0078D6)
![Platform: Linux x86-64](https://img.shields.io/badge/Platform-Linux_x86--64-FCC624)
![Version: v1.4](https://img.shields.io/badge/Version-v1.4-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player es un reproductor IPTV gratuito y de código abierto para Android TV box, teléfonos y tabletas, para Mac, para Windows y para Linux.** Reproduce sus propias listas M3U y M3U8, con guía de TV y un archivo de reproducción diferida (para ver programas pasados). Una ventana de cámaras muestra cámaras de videovigilancia y grabadores por RTSP junto al canal. La aplicación es Episode IPTV en las cuatro plataformas. La interfaz está en siete idiomas. La aplicación **no contiene canales ni listas**: usted añade su propia lista de su proveedor.

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Türkçe](README.tr.md) · **Español**

[Ficha del sitio](https://episode-lab.github.io/etv.html) · Parte de [Episode Lab](https://episode-lab.github.io)

> **Descargo de responsabilidad.** Esto es un experimento, publicado con fines informativos y para uso personal y no comercial. Se ofrece tal cual, sin garantía. Usted es el único responsable del contenido que reproduce y de cumplir las normas de su proveedor y de su país. Lea [DISCLAIMER.es.md](DISCLAIMER.es.md). Privacidad: [PRIVACY.es.md](PRIVACY.es.md).

## Descarga

| Archivo | Para | Qué es |
|---|---|---|
| `Episode-IPTV-cam.apk` | Android 7.0 o posterior, ARM de 32/64 bits | Episode IPTV para Android TV box, teléfonos y tabletas, con la ventana de cámaras. El archivo conserva su nombre anterior para que la versión 1.2 con cámara pueda actualizarse sola. |
| `Episode-IPTV-for-Mac-1.4.0.dmg` | macOS 13 o posterior, Intel y Apple Silicon | Episode IPTV para Mac. Consulte [`mac/README.es.md`](mac/README.es.md). |
| `episode-iptv-1.4.0-x64.msi` | Windows 10 y 11, 64 bits | Episode IPTV para Windows. Incluye componentes de VLC media player de VideoLAN, con licencia LGPL/GPL; código fuente: videolan.org. |
| `episode-iptv_1.4.0-1_amd64.deb` | Linux x86-64 (Ubuntu, Debian) | Episode IPTV para Linux. apt instala libvlc5, vlc-plugin-base y ffmpeg junto con el paquete. |

Todos los archivos están en la página de la [última versión](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).

> **La aplicación Android sin cámara ya no se actualiza.** La versión 1.2 de `Episode-IPTV.apk` (paquete `dev.tv.app`) no recibirá versiones nuevas. Instale Episode IPTV 1.4 (`Episode-IPTV-cam.apk`) y añada su lista de nuevo. Las listas de la aplicación sin cámara no se trasladan. Las dos aplicaciones pueden estar juntas en el dispositivo.

> **Los instaladores no tienen firma de código.** Windows SmartScreen y macOS muestran una advertencia sobre un desarrollador no identificado. Descargue los archivos solo desde la página Releases de este proyecto. Los pasos están en [Instalación](#instalación).

<p align="center">
  <img src="docs/screenshots/etv13-mac-player.jpg" alt="Episode IPTV en Mac: se reproduce un canal, la barra de control está abierta" width="760">
</p>

## Novedades de la versión 1.4

- Mando en el móvil: controle el reproductor desde el navegador de su teléfono en la misma red doméstica. No hay que instalar ninguna aplicación. En Android, Mac, Windows y Linux. Consulte [Mando en el móvil](#mando-en-el-móvil).
- La ventana de cámaras es siempre opaca: el canal ya no se ve a través de la imagen de la cámara, sea cual sea la transparencia de los paneles.
- Ajustes de la cámara: nuevo campo Puerto RTSP (normalmente 554). El campo de dirección acepta solo la dirección IP o el nombre de host del grabador; un puerto web o `http://` en él se ignora.
- Android: en la pantalla de inicio, Atrás le pide pulsarlo otra vez antes de que se cierre la aplicación.
- Android: la imagen de prueba de la cámara en Ajustes se inicia correctamente si la abre justo después de cerrar la ventana de cámaras.

## Lo que trajo la versión 1.3

- Versiones para Windows y Linux (Ubuntu): el mismo reproductor que en Android, con ratón y teclado.
- 7 idiomas de interfaz: inglés, ruso, ucraniano, alemán, francés, turco y español. El primer inicio es siempre en inglés; cambie el idioma en Ajustes.
- Idioma de audio preferido: original o uno de los 7 idiomas. El reproductor elige la pista de audio en ese idioma si la emisión la tiene.
- Ventana de cámara en todas las plataformas: una cámara IP (Hikvision, Dahua o su propio enlace `rtsp://`) en una ventana pequeña sobre el canal, o al revés. La cámara se puede desactivar en Ajustes.
- Android: una sola aplicación para TV box y teléfonos, con la cámara integrada.
- Tamaño de los paneles laterales y transparencia de los paneles.
- Volver al canal anterior.
- Formato de imagen para cada canal.
- Frecuencia de comprobación de actualizaciones: al iniciar, a diario, semanalmente o nunca. Por defecto: a diario.
- Correcciones (Android): ya no parpadea la pantalla al cerrar la ventana de cámara cuando la cámara y el canal estaban intercambiados; el cambio entre cámaras es más rápido.

## Qué dispositivos son compatibles

| Dispositivo | Archivo | Notas |
|---|---|---|
| Android TV box o Android TV, Android 7.0 o posterior | `Episode-IPTV-cam.apk` | Hecho para un mando o un ratón aéreo. Las versiones anteriores se probaron en Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) y Allwinner H6 (Android 9). La versión 1.4 se probó en el box H618. |
| Teléfono o tableta Android, Android 7.0 o posterior | `Episode-IPTV-cam.apk` | Las pantallas están diseñadas para una TV. También funcionan con el tacto. La aplicación siempre funciona en horizontal. |
| Mac con Intel o Apple Silicon, macOS 13 Ventura o posterior | `Episode-IPTV-for-Mac-1.4.0.dmg` | Versión universal. macOS 12 y anteriores **no son compatibles**. |
| PC con Windows 10 u 11, 64 bits | `episode-iptv-1.4.0-x64.msi` | VLC viene dentro del instalador. No hay versión para Windows en ARM. |
| PC con Linux x86-64 | `episode-iptv_1.4.0-1_amd64.deb` | Probado solo en Ubuntu 26.04. No hay versión ARM64. |

## Qué hace

### Listas de reproducción

| Función | Detalles |
|---|---|
| Formas de añadir | **Desde un archivo** y **Desde un enlace** en todas las plataformas. **Desde un teléfono** solo en Android: escanee el código QR en la TV y luego pegue un enlace o envíe un archivo desde el navegador del teléfono. En Mac, Windows y Linux también puede arrastrar un archivo a la ventana. |
| Enlaces | Los enlaces cortos (por ejemplo bit.ly) funcionan. La aplicación sigue las redirecciones y las páginas intermedias sencillas. Los enlaces de página de Google Drive, GitHub, Dropbox y Pastebin se convierten en enlaces directos al archivo. Puede omitir `http://`. |
| Formatos | M3U y M3U8, también comprimidos con gzip. Las listas antiguas en Windows-1251 se leen correctamente. Archivos de hasta 80 MB. |
| Varias listas | Guarde varias listas y cambie entre ellas. Una lista procedente de un enlace se actualiza al iniciar la aplicación cuando tiene más de 24 horas, o con el botón **Actualizar**. |
| Archivos en Android 11 y posterior | La lista de archivos integrada muestra las memorias USB y el almacenamiento. Si Android oculta allí un archivo, pulse **Selector de archivos del sistema**. Algunos TV box no tienen selector de archivos del sistema; entonces use **Desde un enlace** o **Desde un teléfono**. |

### Canales

| Función | Detalles |
|---|---|
| Grupos y listas | Grupos de la lista, **Todos los canales**, **Favoritos** y **Recientes**. |
| Búsqueda | Busque canales por nombre y programas en la guía de TV. |
| Cambio de canal | Arriba y Abajo, Channel +/− y las teclas numéricas. **Canal anterior** vuelve al canal que veía antes (Android: el botón de la barra del reproductor, la tecla LAST o un solo 0; Mac, Windows y Linux: Retroceso). |
| Grupos 18+ | Ocultos por defecto. Puede mostrarlos en los ajustes. |

### Guía de TV y archivo

| Función | Detalles |
|---|---|
| Guía de TV | Guía XMLTV desde el enlace de la lista, o desde su propio enlace (también `.xml.gz`). |
| Archivo (catch-up) | Vea programas pasados cuando el proveedor los ofrece. Tipos de catch-up compatibles: `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| Archivo de un canal gemelo | Si un canal no tiene archivo pero un canal con el mismo nombre sí lo tiene, la aplicación ofrece ese archivo. |

### Reproductor

| Función | Detalles |
|---|---|
| Motores | Android: Media3 (ExoPlayer) y VLC; **Auto** cambia a VLC cuando Media3 no puede reproducir un formato. Mac, Windows y Linux: VLC. |
| Pistas | Pista de audio, subtítulos. Elección de resolución en Android y Mac (consulte [Límites conocidos](#límites-conocidos)). |
| Idioma de audio preferido | **Como en la transmisión** o uno de los 7 idiomas. El reproductor elige la pista de audio en ese idioma si la emisión la tiene. El sonido no se traduce. |
| Formato de imagen | Ajustar, Estirar, Ampliar y recortar, 16:9, 4:3. El formato se guarda por separado para cada canal. |
| Controles | Pausa, retroceso y avance, botón «En vivo». |
| Nivelación de volumen | Opcional. El volumen se mantiene igual en todos los canales. |
| Temporizador de parada | Detiene la reproducción tras un tiempo definido sin actividad (activado por defecto, 180 minutos). Un minuto antes pregunta «¿Sigues viendo?». |

### Aspecto e idiomas

| Función | Detalles |
|---|---|
| Pantalla de inicio | Cuatro diseños: menú con vista previa, cuadrícula, mosaicos, vídeo primero. |
| Paneles | **Tamaño de los paneles laterales**: Grande, Estándar o Pequeño. **Transparencia de paneles**: Opaco, 25 %, 50 % o Transparente (Opaco por defecto). |
| Idiomas | Inglés, ruso, ucraniano, alemán, francés, turco y español, en las cuatro plataformas. El primer inicio es siempre en inglés; cambie el idioma en **Ajustes → Apariencia**. Algunas de las traducciones las hizo un modelo de IA y no las revisaron hablantes nativos. |
| Colores | Cinco colores de énfasis. |

### Actualizaciones

| Función | Detalles |
|---|---|
| Comprobación de actualizaciones | **Ajustes → Actualizaciones**: versión instalada, botón **Buscar actualizaciones**, frecuencia de comprobación: **Al iniciar**, **A diario**, **Cada semana** o **Apagado**. Por defecto: **A diario**. |
| Android | Una ventana muestra la nueva versión, breves notas de la versión y el tamaño del archivo. **Descargar actualización** entrega el archivo al gestor de descargas de Android; el archivo va a **Descargas**. Después la aplicación comprueba el archivo: tamaño, SHA-256 de la versión, nombre del paquete, versión y clave de firma. Usted toca el archivo para instalarlo; la aplicación no instala nada por sí misma. Se conservan las listas, los favoritos y los ajustes. |
| Mac, Windows, Linux | Windows y Linux: una ventana ofrece **Abrir página de la versión** o **Recordar más tarde**. Mac: **Abrir página de la versión** o **Más tarde**. Usted descarga e instala el archivo nuevo. |

## Ventana de cámaras

La ventana de cámaras está en la aplicación en las cuatro plataformas. Está **activada por defecto**. Para desactivarla, use el interruptor **Cámara de seguridad** en **Ajustes → Cámaras**. Cuando está desactivada, el botón **Cámara** se oculta en la barra del reproductor.

<p align="center">
  <img src="docs/screenshots/etv13-mac-camera.png" alt="Episode IPTV en Mac: la ventana de cámara sobre un canal (imagen de prueba)" width="760">
</p>

| Función | Detalles |
|---|---|
| Ventana de cámara | El botón **Cámara** de la barra del reproductor abre una ventana pequeña sobre el canal. El canal sigue reproduciéndose. |
| Intercambio | Intercambie la cámara y el canal: la cámara pasa a pantalla completa y el canal pasa a la ventana pequeña. |
| Botones de la ventana | Cámara anterior / siguiente, intercambio, tamaño de la ventana (tres tamaños), posición de la ventana (cuatro esquinas), cerrar. |
| Dispositivos | Grabadores y cámaras **Hikvision** y **Dahua**, o **Enlace propio** (`rtsp://…`). |
| Dirección del grabador | Dirección IP o nombre de host del grabador, por ejemplo `192.0.2.10`. El puerto RTSP es un campo aparte (normalmente 554). |
| Flujo principal / subflujo | La ventana pequeña usa el subflujo. **Imagen nítida en pantalla completa** (desactivado por defecto) usa el flujo principal cuando la cámara está en pantalla completa. |
| Conexión | RTSP sobre TCP. **Sin sonido**: la ventana de cámara no reproduce audio. |
| Inicio de sesión | Un usuario y una contraseña que usted mismo introduce. Se guardan en el dispositivo y **no están cifrados**. |
| Introducir desde un ordenador o teléfono (solo Android) | **Mostrar dirección** inicia en el box una pequeña página web, solo en su red local. Usa HTTP sin cifrar dentro de su red y se detiene cuando la cierra, a los 20 minutos, o cuando la aplicación pasa a segundo plano. En Mac, Windows y Linux usted escribe los campos en Ajustes. |

## Mando en el móvil

<p align="center"><img src="docs/screenshots/etv14-remote.jpg" alt="Episode IPTV con el mando web en el teléfono" width="760"></p>

Controle Episode IPTV desde el navegador de su teléfono. No necesita ninguna aplicación. El teléfono y el reproductor deben estar en la misma red doméstica (un router o Wi-Fi). El mando funciona solo dentro de su red doméstica: el reproductor no envía nada a internet.

**Abra el panel del mando en el reproductor**

- Android TV box, teléfono o tableta, Windows, Linux: pulse el botón del teléfono en la parte inferior del menú lateral, o abra **Ajustes → Mando en el móvil**. En el reproductor, el menú también tiene **Conectar mando**.
- Mac: elija **Conectar mando** en el menú de la pantalla de inicio o en el menú del reproductor, o abra **Ajustes → Mando en el móvil**.

El panel muestra un código QR, la dirección del reproductor y un código. El código vale 5 minutos; después aparece uno nuevo.

**Conecte el teléfono**

1. Abra el panel del mando en el reproductor.
2. Apunte la cámara del teléfono al código QR y abra el enlace.
3. El mando se abre en el navegador: en Android, en Chrome; en iPhone, en Safari.
4. Opcional: añada un icono a la pantalla de inicio. Chrome en Android: menú **⋮ → Añadir a pantalla de inicio**. Safari en iPhone: **Compartir → Añadir a pantalla de inicio**.

**Qué hace el mando**: flechas y OK, Atrás, Menú, canal arriba y abajo, número de canal, volumen y silencio, pausa, retroceso de 30 s, directo, lista de canales, guía de TV, grabaciones, favorito, cámara, ajustes.

**Desactivar**: **Ajustes → Mando en el móvil → Control desde el móvil**: **Apagado**. Para desconectar un solo teléfono, use la lista **Móviles conectados** en la misma pantalla.

Se pueden conectar hasta 8 teléfonos. Si el mando muestra **Sin conexión**, abra el panel del mando en el reproductor y escanee el nuevo código QR.

## Instalación

### Android

1. Descargue `Episode-IPTV-cam.apk` de la [última versión](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Copie el archivo a una memoria USB, o descárguelo directamente en el dispositivo.
3. Permita las instalaciones desde **orígenes desconocidos** para su administrador de archivos o su navegador. En Android 8 y posterior, Android lo pide cuando abre el archivo.
4. Abra el archivo con un administrador de archivos y pulse **Instalar**.
5. **Google Play Protect** puede mostrar una advertencia para las aplicaciones que se instalan fuera de la tienda. Si aparece para su propio archivo de esta página de versiones, pulse **Más detalles** y luego **Instalar de todos modos**. No desactive Play Protect.
6. Abra **Episode IPTV**. En la primera pantalla elija **Agregar playlist**: **Desde un archivo**, **Desde un enlace** o **Desde un teléfono** (escanee el código QR).
7. Elija un canal y pulse **OK**. Pulse **OK** otra vez para la pantalla completa.

**Actualización desde 1.2.** La versión 1.2 con cámara (`Episode IPTV cam`, paquete `dev.tv.app.cam`) se actualiza sobre la existente: use **Ajustes → Actualizaciones**, o instale `Episode-IPTV-cam.apk` encima. Sus datos se conservan. Después de la actualización el nombre en pantalla es «Episode IPTV». La aplicación sin cámara (`dev.tv.app`) es una aplicación aparte: consulte la nota bajo [Descarga](#descarga).

**Firma.** El APK está firmado con una clave de depuración, la misma clave que las versiones anteriores. Está hecho para su propio dispositivo, no para una tienda de aplicaciones.

Instalar con un ordenador (ADB):

```
adb connect <box-address>:5555
adb install -r Episode-IPTV-cam.apk
```

### Mac

1. Descargue `Episode-IPTV-for-Mac-1.4.0.dmg` de la [última versión](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) y ábralo.
2. Arrastre **Episode IPTV** a **Aplicaciones**. Si tiene la aplicación anterior «Episode IPTV for Mac», puede eliminarla después; sus ajustes se conservan.
3. En el primer inicio, macOS avisa de un desarrollador no identificado. Haga clic derecho en la aplicación y elija **Abrir**, o abra **Ajustes del Sistema → Privacidad y seguridad** y elija **Abrir de todos modos**.
4. Añada su lista desde un archivo o un enlace.

Más información: [`mac/README.es.md`](mac/README.es.md).

### Windows

1. Descargue `episode-iptv-1.4.0-x64.msi` de la [última versión](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) y ábralo. No necesita instalar VLC: viene dentro del instalador.
2. Si SmartScreen muestra «Windows protegió su PC», elija **Más información** y luego **Ejecutar de todas formas**.
3. Abra Episode IPTV desde **Inicio → Episode Lab → Episode IPTV** o desde el acceso directo del escritorio, y añada su lista.

### Linux

1. Descargue `episode-iptv_1.4.0-1_amd64.deb` de la [última versión](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Instálelo con apt: `sudo apt install ./episode-iptv_1.4.0-1_amd64.deb`. apt también instala libvlc5, vlc-plugin-base y ffmpeg.
3. Abra Episode IPTV desde el menú de aplicaciones y añada su lista.

## Requisitos

| Plataforma | Requisitos |
|---|---|
| Android | Android 7.0 o posterior (API 24); la aplicación apunta a Android 15 (API 35). Procesador ARM: de 32 bits (`armeabi-v7a`) o de 64 bits (`arm64-v8a`), ambos en un solo APK. **No** se instala en dispositivos x86. |
| Mac | macOS 13 Ventura o posterior. Intel o Apple Silicon. |
| Windows | Windows 10 u 11, 64 bits (x64). Incluye componentes de VLC media player de VideoLAN, con licencia LGPL/GPL; código fuente: videolan.org. |
| Linux | x86-64, un sistema basado en Debian con apt (Ubuntu, Debian). Paquetes libvlc5, vlc-plugin-base y ffmpeg. Probado solo en Ubuntu 26.04. |

## Diferencias entre plataformas

Las cuatro aplicaciones comparten las pantallas y la mayoría de las funciones. Estas son las diferencias:

| Función | Android | Mac | Windows | Linux |
|---|---|---|---|---|
| Motores | Media3 y VLC | VLC | VLC | VLC |
| Lista desde un teléfono (código QR) | sí | no | no | no |
| Configuración de la cámara desde un teléfono u ordenador (página web) | sí | no | no | no |
| Elección de resolución en el reproductor | sí | sí | no (consulte Límites conocidos) | no (consulte Límites conocidos) |
| Elección de decodificación por hardware / software | sí | sí | sí | no (decodificación por software) |
| Salida de audio (estándar / directa al receptor), modo de pantalla de la TV | sí | no | no | no |
| Actualización | descarga el APK; usted lo instala | abre la página de la versión | abre la página de la versión | abre la página de la versión |
| Control | mando, ratón aéreo, tacto | teclado y ratón, barra de menús | teclado y ratón | teclado y ratón |

## Límites conocidos

- Archivos finales: el MSI se instaló y se inició en Windows 10 en una máquina virtual sin VLC del sistema (se usó el VLC del instalador); el vídeo se comprobó en una versión de prueba del mismo código. El deb se inició sin instalarlo; el vídeo en Linux se comprobó en una versión de prueba del mismo código. El DMG se inició en modo demo; el APK se ejecutó en un emulador de Android 14, no en un TV box.
- La actualización desde 1.2 dentro de la aplicación no se ejecutó en ninguna plataforma.
- Windows: no se comprobaron el sonido, la decodificación por hardware ni el inicio con Windows. En Windows solo se comprobó la interfaz en inglés.
- Windows y Linux: la elección de resolución aún no está disponible.
- Linux: probado solo en Ubuntu 26.04.
- El archivo (catch-up) no se probó con canales reales en Mac, Windows y Linux.
- La ventana de cámara no tiene sonido.
- Las traducciones de la interfaz se comprobaron en pantalla solo en parte.

## ¿Necesita una lista?

La aplicación no tiene listas propias. Se probó con un proveedor de listas que ofrece un período de prueba gratuito. Enlace de socio: https://episode-lab.github.io/go/iptv/

## Capturas de pantalla

La aplicación no muestra canales propios. Las capturas de pantalla usan flujos de prueba públicos.

<p align="center">
  <img src="docs/screenshots/etv13-android-player.jpg" alt="Episode IPTV en Android: se reproduce un canal" width="760">
</p>
<p align="center">Android: se reproduce un canal.</p>

| Mac: Ajustes, Apariencia | Linux (Ubuntu) | Windows 10 |
|---|---|---|
| ![Episode IPTV en Mac: Ajustes, Apariencia: idioma, pantalla de inicio, tamaño y transparencia de los paneles](docs/screenshots/etv13-mac-settings-language.jpg) | ![Episode IPTV en Linux (Ubuntu): se reproduce un canal](docs/screenshots/etv13-linux-player.png) | ![Episode IPTV en Windows 10: se reproduce un canal](docs/screenshots/etv13-windows-player.jpg) |

Secciones de ajustes de Android (versión anterior):

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Ajustes de Episode IPTV en un Android TV box: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

Vídeo de demostración en las capturas: Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Compilar desde el código fuente

**Android.** Necesita JDK 17 y el SDK de Android (platform 35).

```
./gradlew test                  # unit tests
./gradlew assembleV1cRelease    # Episode IPTV (Episode-IPTV-cam.apk)
```

Los archivos APK aparecen en `app/build/outputs/apk/`. Si `gradlew` no es ejecutable después de la descarga, ejecute primero `chmod +x gradlew`. La compilación `v1` (paquete `dev.tv.app`, sin cámara) sigue en el código, pero ya no se publica.

| Compilación | Paquete | Nombre en el lanzador |
|---|---|---|
| `v1c` | `dev.tv.app.cam` | Episode IPTV |
| `v1` (no publicada) | `dev.tv.app` | Episode IPTV |

**Windows y Linux.** El código está en `desktop/` (Kotlin, Compose Multiplatform, vlcj). Necesita JDK 17. Compile en el sistema de destino:

```
cd desktop
./gradlew packageReleaseDeb     # Linux: .deb (needs dpkg-deb)
gradlew.bat packageReleaseMsi   # Windows: .msi
```

**Mac.** Consulte [`mac/README.es.md`](mac/README.es.md).

## Privacidad

Sin cuenta, sin analíticas, sin servidor del desarrollador. La aplicación se conecta a las direcciones de lista, guía, logotipos y cámaras que usted añade, y a `api.github.com` para la comprobación de actualizaciones. Detalles: [PRIVACY.es.md](PRIVACY.es.md).

## Licencia

[Mozilla Public License 2.0](LICENSE). Si modifica archivos de este proyecto, los archivos modificados siguen bajo MPL 2.0 y usted conserva los avisos de derechos de autor. © 2026 Episode Lab.

Componentes de terceros y sus licencias: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) (en inglés).

> **Sobre la traducción.** Esta página fue traducida por un modelo de IA y puede contener errores. Si encuentra un error, escriba a epiai.lab [at] gmail.com o [abra una incidencia en GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) e indique dónde está.
>
> Si esta traducción y el texto en inglés difieren, prevalece el texto en inglés.
