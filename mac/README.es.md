[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Türkçe](README.tr.md) · **Español**

# Episode IPTV: reproductor IPTV para Mac

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](../LICENSE)
![Platform: macOS](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: Intel and Apple Silicon](https://img.shields.io/badge/CPU-Intel_%7C_Apple_Silicon-blue)
![Engine: VLCKit](https://img.shields.io/badge/Engine-VLCKit_(LGPL_2.1)-orange)
![Version: 1.4.0](https://img.shields.io/badge/Version-1.4.0-orange)

**Episode IPTV es un reproductor IPTV gratuito para macOS.** Reproduce las listas M3U que usted mismo añade. La aplicación **no contiene canales ni listas**. La misma aplicación también funciona en Android, Windows y Linux: consulte el [README principal](../README.es.md). Funciona en Mac con Intel y en Mac con Apple Silicon con macOS 13 Ventura o posterior. macOS 12 y anteriores no son compatibles.

[Episode IPTV para Android, Windows y Linux](../README.es.md) · Parte de [Episode Lab](https://episode-lab.github.io)

> **Descargo de responsabilidad.** Esto es un experimento, publicado con fines informativos y para uso personal y no comercial. Se ofrece tal cual, sin garantía. Usted es el único responsable del contenido que reproduce y de cumplir las normas de su proveedor y de su país. Lea [DISCLAIMER.es.md](../DISCLAIMER.es.md). Privacidad: [PRIVACY.es.md](../PRIVACY.es.md).

![Episode IPTV en Mac: se reproduce un canal, la barra de control está abierta](../docs/screenshots/etv13-mac-player.jpg)

## Funciones

| Función | Detalles |
|---|---|
| Aspecto | Las mismas pantallas que la aplicación Android: cuatro diseños de inicio (menú con vista previa, cuadrícula, mosaicos, vídeo primero), cinco colores de énfasis, tema oscuro. **Tamaño de los paneles laterales** (Grande, Estándar, Pequeño) y **Transparencia de paneles** (Opaco, 25 %, 50 %, Transparente). La ventana cambia de tamaño y pasa a pantalla completa. |
| Listas de reproducción | Varias listas: archivo M3U / M3U8, enlace normal o corto, enlaces de archivo de Google Drive, Dropbox y GitHub. Arrastre un archivo a la ventana para añadirlo. Los grupos con contenido 18+ se pueden ocultar. |
| Canales | Grupos, favoritos, canales recientes, búsqueda por canal o programa, números de canal (escriba los dígitos), vuelta al canal anterior. |
| Guía de programas | XMLTV desde la lista o desde su propio enlace, progreso del programa en la lista, vista del día con 7 días atrás y 3 días adelante. |
| Archivo | Catch-up para los canales que lo tienen: ver un programa pasado, empezar el actual desde el principio, pausar la TV en directo y continuar más tarde. No se probó con canales reales en la versión 1.3. |
| Reproductor | Barra de control con línea de búsqueda, resolución, formato de imagen (se guarda para cada canal), pistas de audio y de subtítulos, tamaño del búfer, nivelación de volumen, decodificación por software, parada tras un período sin actividad. |
| Ventana de cámara | Una cámara IP (Hikvision, Dahua o su propio enlace `rtsp://`) en una ventana pequeña sobre el canal; puede intercambiarlos. Sin sonido. Activada por defecto; desactívela con el interruptor **Cámara de seguridad** en Ajustes. El usuario y la contraseña se guardan en los ajustes de la aplicación, **sin cifrar**. |
| Mando en el móvil | Controle el reproductor desde el navegador de su teléfono en la misma red doméstica. No hay que instalar ninguna aplicación. Elija **Conectar mando** en el menú de la pantalla de inicio o en el menú del reproductor, o abra **Ajustes → Mando en el móvil**. Consulte [Mando en el móvil](#mando-en-el-móvil). |
| Idiomas | Inglés, ruso, ucraniano, alemán, francés, turco y español. El primer inicio es en inglés; cambie el idioma en Ajustes. **Idioma de audio preferido**: como en la transmisión o uno de los 7 idiomas. Algunas traducciones las hizo un modelo de IA. |
| Actualizaciones | **Buscar actualizaciones…** en el menú de la aplicación y en Ajustes. Frecuencia de comprobación: Al iniciar, A diario, Cada semana o Apagado (por defecto: A diario). Cuando existe una versión más nueva, pregunta: **Abrir página de la versión** o **Más tarde**. No descarga ni instala nada por sí misma. |
| Privacidad | Sin cuenta, sin analíticas. La aplicación se comunica con las direcciones que usted añade y con `api.github.com` para la comprobación de actualizaciones. La comprobación envía solo el encabezado `User-Agent` con la versión de la aplicación y un encabezado `Accept`. |

![Episode IPTV en Mac: la ventana de cámara sobre un canal (imagen de prueba)](../docs/screenshots/etv13-mac-camera.png)

## Instalación

1. Abra la [última versión](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) y descargue `Episode-IPTV-for-Mac-1.4.0.dmg`.
2. Haga doble clic en el archivo dmg. Se abre una ventana.
3. Arrastre `Episode IPTV` a la carpeta `Applications` de esa ventana. Sus listas, favoritos y ajustes de una versión anterior se conservan, porque el identificador de la aplicación no cambió. Si tiene la aplicación anterior «Episode IPTV for Mac» (versión 1.2 y anteriores), puede eliminarla después.
4. **Solo en el primer inicio:** la aplicación no tiene firma de código y macOS avisa de un desarrollador no identificado. Haga clic derecho en la aplicación, elija **Abrir** y haga clic en **Abrir** otra vez. O abra **Ajustes del Sistema → Privacidad y seguridad** y elija **Abrir de todos modos**.
5. Si macOS dice que la aplicación está dañada, abra Terminal y ejecute: `xattr -dr com.apple.quarantine "/Applications/Episode IPTV.app"`
6. Haga clic en **Desde un enlace** y pegue el enlace de la lista de su proveedor. O haga clic en **Desde un archivo**.

![Episode IPTV en Mac: Ajustes, Apariencia: idioma, pantalla de inicio, tamaño y transparencia de los paneles](../docs/screenshots/etv13-mac-settings-language.jpg)

Vídeo de demostración en las capturas: Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Mando en el móvil

Controle Episode IPTV desde el navegador de su teléfono. No necesita ninguna aplicación. El teléfono y el Mac deben estar en la misma red doméstica (un router o Wi-Fi). El mando funciona solo dentro de su red doméstica: el reproductor no envía nada a internet.

1. Elija **Conectar mando** en el menú de la pantalla de inicio o en el menú del reproductor, o abra **Ajustes → Mando en el móvil**. El panel muestra un código QR, la dirección del reproductor y un código. El código vale 5 minutos.
2. Apunte la cámara del teléfono al código QR y abra el enlace.
3. El mando se abre en el navegador: en Android, en Chrome; en iPhone, en Safari.
4. Para desactivar el mando, abra **Ajustes → Mando en el móvil** y ponga **Control desde el móvil** en **Apagado**.

Se pueden conectar hasta 8 teléfonos. Para desconectar un solo teléfono, use la lista **Móviles conectados** en la misma sección.

## Teclas

| Tecla | Acción |
|---|---|
| ↑ / ↓ | Reproductor: canal siguiente / anterior. Pantalla de inicio: moverse por la lista |
| ← / → | Reproductor: retroceder / avanzar. Pantalla de inicio: grupo anterior / siguiente |
| Return | Reproductor: mostrar la barra de control. Pantalla de inicio: reproducir el canal |
| Dígitos | Ir al canal con ese número |
| Retroceso o un solo 0 | Canal anterior |
| Espacio | Pausa / reanudar |
| F o doble clic | Pantalla completa |
| M | Silenciar |
| ⌥↑ / ⌥↓ o + / − | Volumen |
| L | Lista de canales |
| G | Guía de programas |
| Esc | Atrás |
| ⌘D | Añadir a favoritos |
| ⌘F | Búsqueda |
| ⌘1 … ⌘4 | Diseño de la pantalla de inicio |
| ⌘, | Ajustes |

Todos los comandos están también en la barra de menús: **Archivo**, **Visualización** y **Canal**.

## Requisitos

macOS 13 Ventura o posterior. Intel y Apple Silicon (versión universal).

## Compilar desde el código fuente

1. Instale las Xcode Command Line Tools: `xcode-select --install`.
2. Descargue VLCKit (VideoLAN) y ponga `VLCKit.framework` en `mac/Vendor/`. El archivo es demasiado grande para este repositorio.
3. Ejecute `bash build.sh` dentro de la carpeta `mac`. La aplicación aparece en `build/`.

`TEST=1 bash build.sh` crea una compilación de prueba con su propio nombre, identificador, ajustes y carpeta de datos. Defina `IPTV_DEMO=1` para ejecutar con una carpeta de datos aparte (útil para las capturas de pantalla). En modo demo, `IPTV_SILENT=1` desactiva el sonido, y la aplicación acepta comandos mediante la notificación distribuida `local.iptvplayer.demo.command`, por ejemplo `go settings` o `shot 01-home`. Las imágenes van a la carpeta indicada en `IPTV_SHOT_DIR`. Una captura de ventana no contiene el vídeo: el comando `frame` guarda el fotograma actual del vídeo.

## Licencia

[MPL-2.0](../LICENSE). El motor de reproducción VLCKit tiene licencia LGPL 2.1; el texto está en `Vendor/VLCKit-LICENSE.txt` y dentro de la aplicación.

> **Sobre la traducción.** Esta página fue traducida por un modelo de IA y puede contener errores. Si encuentra un error, escriba a epiai.lab [at] gmail.com o [abra una incidencia en GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) e indique dónde está.
>
> Si esta traducción y el texto en inglés difieren, prevalece el texto en inglés.
