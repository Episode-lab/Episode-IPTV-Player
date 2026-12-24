<img src="docs/icon.png" width="128" height="128" alt="Icono de Episode IPTV">

# Episode IPTV Player: reproductor IPTV para Android TV box y Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: ARM 32 and 64-bit](https://img.shields.io/badge/CPU-armeabi--v7a_%7C_arm64--v8a-blue)
![Version: v1.2](https://img.shields.io/badge/Version-v1.2-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player es un reproductor IPTV gratuito y de código abierto para Android TV box y para Mac.** Reproduce sus propias listas M3U y M3U8, con guía de TV y un archivo de reproducción diferida (para ver programas pasados). La versión cam añade una ventana de cámaras: muestra cámaras de videovigilancia y grabadores por RTSP junto al canal. Está hecho para un mando de TV y un ratón aéreo. La aplicación **no contiene canales ni listas**: usted añade su propia lista de su proveedor.

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Türkçe](README.tr.md) · **Español**

[Ficha del sitio](https://episode-lab.github.io/etv.html) · Parte de [Episode Lab](https://episode-lab.github.io)

> **Descargo de responsabilidad.** Esto es un experimento, publicado con fines informativos y para uso personal y no comercial. Se ofrece tal cual, sin garantía. Usted es el único responsable del contenido que reproduce y de cumplir las normas de su proveedor y de su país. Lea [DISCLAIMER.md](DISCLAIMER.es.md).

## Descarga

| Archivo | Para | Qué es |
|---|---|---|
| `Episode-IPTV.apk` | Android 7.0 o posterior | El reproductor. |
| `Episode-IPTV-cam.apk` | Android 7.0 o posterior | El mismo reproductor y una ventana para cámaras IP y grabadores. |
| `Episode-IPTV-for-Mac-1.2.0.dmg` | macOS 13 o posterior | El reproductor para Mac (Intel y Apple Silicon). Consulte [`mac/README.md`](mac/README.md). |

Todos los archivos están en la página de la [última versión](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest). Las versiones v1.0 y v1.1 usaban los nombres antiguos `ETV.apk`, `ETV-cam.apk` y `ETV-for-Mac-…`.

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Ajustes de Episode IPTV Player en un Android TV box: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

## Qué dispositivos son compatibles

| Dispositivo | Aplicación | Notas |
|---|---|---|
| Android TV box o Android TV, Android 7.0 o posterior | Episode IPTV, Episode IPTV cam | Hecho para un mando o un ratón aéreo. Probado en Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) y Allwinner H6 (Android 9). |
| Teléfono o tableta Android, Android 7.0 o posterior | Episode IPTV, Episode IPTV cam | Las pantallas están diseñadas para una TV. También funcionan con el tacto. La aplicación siempre funciona en horizontal. |
| Mac con Intel o Apple Silicon, macOS 13 Ventura o posterior | Episode IPTV for Mac | Versión universal. macOS 12 y anteriores **no son compatibles**. |

## Qué hace

### Listas de reproducción

| Función | Detalles |
|---|---|
| Tres formas de añadir | **From a file** (memoria USB o almacenamiento), **From a link** o **From a phone**: escanee el código QR en la TV y luego pegue un enlace o envíe un archivo desde el navegador del teléfono. |
| Enlaces | Los enlaces cortos (por ejemplo bit.ly) funcionan. La aplicación sigue las redirecciones y las páginas intermedias sencillas. Los enlaces de página de Google Drive, GitHub, Dropbox y Pastebin se convierten en enlaces directos al archivo. Puede omitir `http://`. |
| Formatos | M3U y M3U8, también comprimidos con gzip. Las listas antiguas en Windows-1251 se leen correctamente. Archivos de hasta 80 MB. |
| Varias listas | Guarde varias listas y cambie entre ellas. Una lista procedente de un enlace se actualiza una vez al día en segundo plano, o con el botón **Refresh**. |
| Archivos en Android 11 y posterior | La lista de archivos integrada muestra las memorias USB y el almacenamiento. Si Android oculta allí un archivo, pulse **System file picker**. Algunos TV box no tienen selector de archivos del sistema; entonces use **From a link** o **From a phone**. |

### Canales

| Función | Detalles |
|---|---|
| Grupos y listas | Grupos de la lista, **All channels**, **Favourites** (mantenga pulsado OK en un canal) y **Recent** (los últimos 40 canales). |
| Búsqueda | Busque canales por nombre y programas en la guía de TV (8 días atrás, 2 días adelante). |
| Cambio de canal | Arriba y Abajo, Channel +/− y las teclas numéricas del mando. |
| Grupos 18+ | Ocultos por defecto. Puede mostrarlos en los ajustes. |

### Guía de TV y archivo

| Función | Detalles |
|---|---|
| Guía de TV | Guía XMLTV desde el enlace de la lista, o desde su propio enlace (también `.xml.gz`). Se actualiza cada 12 horas. |
| Archivo (catch-up) | Vea programas pasados cuando el proveedor los ofrece. Tipos de catch-up compatibles: `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| Archivo de un canal gemelo | Si un canal no tiene archivo pero un canal con el mismo nombre sí lo tiene, la aplicación ofrece ese archivo. |

### Reproductor

| Función | Detalles |
|---|---|
| Dos motores | Media3 (ExoPlayer) y VLC. **Auto** cambia a VLC cuando Media3 no puede reproducir un formato. |
| Pistas | Pista de audio, idioma de audio preferido, subtítulos, resolución. La resolución **Auto** sigue la velocidad de la conexión. |
| Controles | Pausa, retroceso y avance con un paso de 10 s, 30 s, 1 min o 5 min, botón "Live". Izquierda y Derecha cambian el volumen mientras la barra está oculta. |
| Búfer | Un búfer mayor para internet lento: el canal arranca más despacio pero se congela con menos frecuencia. |
| Temporizador de parada | Detiene la reproducción tras un tiempo definido sin actividad del mando o del ratón. Un minuto antes pregunta "Are you still watching?". |

### Imagen y sonido

| Función | Detalles |
|---|---|
| Modo TV | El box puede cambiar la TV a 4K para canales 4K, y también ajustar la frecuencia de imagen. Esto solo funciona cuando el box informa de varios modos de pantalla. |
| Decodificador de vídeo | Por hardware (por defecto) o por software, para canales con bloques o imagen negra. |
| Formato de imagen | Fit, Stretch, Zoom and crop, 16:9, 4:3. |
| Salida de audio | **Standard**: el box decodifica el sonido y mezcla 5.1 y 7.1 a estéreo. **Direct**: Dolby y DTS van al receptor tal cual. |
| Nivelación de volumen | Opcional. El volumen se mantiene igual en todos los canales. |

### Aspecto e inicio

| Función | Detalles |
|---|---|
| Pantalla de inicio | Cuatro diseños: menú con vista previa, cuadrícula (de 6 a 10 canales por fila), mosaicos, vídeo primero. |
| Colores e idiomas | Cinco colores de énfasis. Inglés, ruso y ucraniano. |
| Inicio | Reproducir el último canal al iniciar. **Start with the box**: la aplicación se abre después de encender el box. Para ello, Android 10 y posterior piden permitir "Display over other apps". |

### Actualizaciones

| Función | Detalles |
|---|---|
| Comprobación de actualizaciones | Sección de ajustes **Updates**: versión instalada, botón **Check for updates**, interruptor **Check at start**. |
| Comprobación al iniciar | Activada por defecto. La aplicación consulta GitHub al iniciar, como máximo una vez al día. Puede desactivarla. |
| Nueva versión | Una ventana sobre todas las pantallas muestra la nueva versión, breves notas de la versión y el tamaño del archivo. **Download update** entrega el archivo al gestor de descargas de Android. El archivo va a la carpeta **Downloads** (Android 7–9: la carpeta de la aplicación en el almacenamiento del dispositivo), con una notificación de descarga. Después la aplicación comprueba el archivo: tamaño, SHA-256 de la versión, nombre del paquete, versión y clave de firma. Si la comprobación falla, la aplicación borra el archivo y muestra el error. **Remind later** oculta la ventana durante 24 horas. **Open release page** abre la versión en el navegador. |
| Instalación | La aplicación descarga el archivo; usted lo toca para instalarlo. Abra la notificación de descarga o la aplicación **Downloads** y toque el archivo. La aplicación no instala nada y no abre el instalador por sí misma. Android puede pedirle una vez que permita instalaciones desde la aplicación que abre el archivo (por ejemplo, Files o Downloads). En un TV box sin aplicación Downloads, abra el archivo en un administrador de archivos. |
| Sus datos | Se conservan las listas, los favoritos, los canales recientes, los ajustes y los ajustes de las cámaras. Esto funciona porque el nombre del paquete y la clave de firma siguen siendo los mismos. |

### Cámaras (Episode IPTV cam)

Consulte [Ventana de cámaras](#ventana-de-cámaras-episode-iptv-cam) más abajo.

### Mac

Episode IPTV for Mac es un reproductor más sencillo: listas desde un archivo o un enlace, grupos, búsqueda, favoritos, guía XMLTV, pistas de audio, pantalla completa y control por teclado. No tiene archivo ni ventana de cámaras. Detalles: [`mac/README.md`](mac/README.md).

## Ventana de cámaras (Episode IPTV cam)

La versión `Episode IPTV cam` añade una ventana para cámaras IP y grabadores de vídeo. La versión normal `Episode IPTV` no tiene código de cámaras.

| Función | Detalles |
|---|---|
| Ventana de cámara | El botón **Camera** de la barra del reproductor abre una ventana pequeña sobre el canal. El canal sigue reproduciéndose. |
| Intercambio | Haga clic en la ventana, o mantenga pulsado el botón **Camera**: la cámara pasa a pantalla completa y el canal pasa a la ventana pequeña. **Back** devuelve el canal a pantalla completa. |
| Botones de la ventana | Cámara anterior / siguiente, intercambio, tamaño de la ventana (pequeña, mediana, grande), posición de la ventana (cuatro esquinas), cerrar. |
| Dispositivos | Grabadores y cámaras **Hikvision** y **Dahua**, o **Own link**. |
| Dirección del grabador | Dirección y puerto del grabador, por ejemplo `192.0.2.10`. Sin puerto, la aplicación usa 554. |
| Números de cámara | Un campo de texto, por ejemplo `1-4` o `1,2,5`. Vacío significa `1-4`. Números del 1 al 64. |
| Rutas de flujo | Hikvision: `/Streaming/Channels/N01` (flujo principal) y `/Streaming/Channels/N02` (subflujo). Dahua: `/cam/realmonitor?channel=N&subtype=0` (principal) y `subtype=1` (sub). |
| Enlaces propios | Enlaces `rtsp://…`, uno por cámara, separados por espacios, saltos de línea o comas. |
| Inicio de sesión | Un usuario y una contraseña para todas las cámaras del grabador. Usted los introduce. |
| Flujo principal / subflujo | La ventana pequeña usa el subflujo ligero con decodificación por software, de modo que el decodificador por hardware se queda con el canal. **Sharp picture in full screen** (desactivado por defecto) usa el flujo principal cuando la cámara está en pantalla completa. |
| Conexión | RTSP sobre TCP mediante LibVLC, sin sonido. Si la cámara no responde, la aplicación lo reintenta cada 5 segundos. El flujo se detiene cuando la ventana se cierra o la aplicación pasa a segundo plano. |
| Prueba | **Test** en **Settings → Cameras** guarda los campos y muestra la primera cámara en una vista previa. |
| Introducir desde un ordenador o teléfono | **Show address** inicia en el box una pequeña página web, solo en su red local. Abra la dirección en un navegador de la misma red y rellene allí los campos. La dirección lleva un código aleatorio. La página nunca muestra la contraseña guardada. Se detiene cuando pulsa **Close**, a los 20 minutos, o cuando la aplicación pasa a segundo plano. La página usa HTTP sin cifrar dentro de su red. |
| Dónde está la contraseña | En los ajustes privados de la aplicación en el box. **No está cifrada**. La copia de seguridad de Android está desactivada para esta aplicación, de modo que la contraseña no va a una copia de seguridad en la nube. |

## Instalar el APK

1. Descargue `Episode-IPTV.apk` (o `Episode-IPTV-cam.apk`) de la [última versión](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest).
2. Copie el archivo a una memoria USB, o descárguelo directamente en el dispositivo.
3. Permita las instalaciones desde **unknown sources** para su administrador de archivos o su navegador. En Android 8 y posterior, Android lo pide cuando abre el archivo. El nombre de este interruptor cambia según el dispositivo.
4. Abra el archivo con un administrador de archivos y pulse **Install**.
5. **Google Play Protect** puede mostrar una advertencia para las aplicaciones que se instalan fuera de la tienda. Lea la advertencia. Si aun así aparece y el archivo es su propio archivo de confianza de esta página de versiones, pulse **More details** y luego **Install anyway**. No desactive Play Protect.
6. Abra **Episode IPTV**. En la primera pantalla elija **Add playlist**.
7. Añada su lista: **From a file**, **From a link** o **From a phone** (escanee el código QR con la cámara del teléfono).
8. Elija un canal y pulse **OK**. Pulse **OK** otra vez para la pantalla completa.

**Actualización.** Use **Settings → Updates** en la aplicación, o instale el nuevo APK sobre el antiguo. Instale la misma versión: `Episode-IPTV.apk` sobre `Episode IPTV` (o el antiguo `ETV`), `Episode-IPTV-cam.apk` sobre `Episode IPTV cam` (o el antiguo `ETV cam`). Sus datos se conservan. Las dos versiones son aplicaciones separadas con datos separados: no comparten listas ni ajustes.

**Firma.** El APK está firmado con una clave de depuración, la misma clave que v1.0 y v1.1. Está hecho para su propio dispositivo, no para una tienda de aplicaciones. Como la clave es la misma, la nueva versión se instala sobre la antigua y conserva sus datos.

### Instalar con un ordenador (ADB)

```
adb connect <box-address>:5555
adb install -r Episode-IPTV.apk
```

## Requisitos

- **Android 7.0 o posterior** (API 24). La aplicación apunta a Android 15 (API 35).
- **Procesador ARM**: de 32 bits (`armeabi-v7a`) o de 64 bits (`arm64-v8a`). Un solo APK contiene ambos. **No** se instala en dispositivos x86.
- Probado en TV box: Amlogic S905W2 (Android 11), Allwinner H618 (Android 12), Allwinner H6 (Android 9).
- Mac: macOS 13 Ventura o posterior, consulte [`mac/README.md`](mac/README.md).

## ¿Necesita una lista?

La aplicación no tiene listas propias. Se probó con un proveedor de listas que ofrece un período de prueba gratuito. Enlace de socio: https://episode-lab.github.io/go/iptv/

## Capturas de pantalla

La aplicación no muestra canales propios. Las capturas de pantalla muestran la versión 1.1 (nombre antiguo ETV).

<p align="center">
  <img src="docs/screenshots/etv-menu.png" alt="Menú principal de Episode IPTV Player: Channels, Favourites, Recent, TV guide, Archive, Search, Playlists, Settings" width="260">
</p>
<p align="center">
  <img src="docs/screenshots/etv-player-bar.png" alt="Barra de Episode IPTV Player: lista, en directo, archivo, guía de TV, anterior, retroceso, pausa, avance, siguiente, favorito, cámara, ajustes, detener" width="760">
</p>

## Compilar desde el código fuente

Necesita JDK 17 y el SDK de Android (platform 35).

```
./gradlew test                  # unit tests
./gradlew assembleV1Release     # Episode IPTV
./gradlew assembleV1cRelease    # Episode IPTV cam
```

Los archivos APK aparecen en `app/build/outputs/apk/`. Si `gradlew` no es ejecutable después de la descarga, ejecute primero `chmod +x gradlew`.

| Versión | Paquete | Nombre en el lanzador |
|---|---|---|
| `v1` | `dev.tv.app` | Episode IPTV |
| `v1c` | `dev.tv.app.cam` | Episode IPTV cam |

## Privacidad

- Sin cuenta, sin analíticas, sin servidor del desarrollador.
- La aplicación se conecta a las direcciones de lista, guía y logotipos que usted añade y (versión cam) a las direcciones de cámaras que usted introduce.
- **Actualizaciones:** la aplicación se conecta a `api.github.com` cuando comprueba las actualizaciones. Esta comprobación está **activada por defecto** al iniciar (como máximo una vez al día), y puede desactivarla en **Settings → Updates**. Cuando pulsa **Download update**, el gestor de descargas de Android guarda el archivo desde `github.com` y su servidor de archivos en **Downloads**. La aplicación lee el archivo solo para comprobarlo y no lo instala. La aplicación no envía identificadores. Envía solo el encabezado `User-Agent` con la versión de la aplicación, por ejemplo `EpisodeIPTV/v1.2`. GitHub ve su dirección IP, como cualquier servidor web.
- **From a phone** y **Enter from a computer or phone** inician una pequeña página web solo en su red local, mientras esa pantalla está abierta.
- Las listas, los favoritos y los ajustes permanecen en su dispositivo.

## Licencia

[Mozilla Public License 2.0](LICENSE). Si modifica archivos de este proyecto, los archivos modificados siguen bajo MPL 2.0 y usted conserva los avisos de derechos de autor. © 2026 Episode Lab.

> **Sobre la traducción.** Esta página fue traducida por un modelo de IA y puede contener errores. Si encuentra un error, escriba a epiai.lab@gmail.com o [abra una incidencia en GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) e indique dónde está.
