[English](PRIVACY.md) · [Русский](PRIVACY.ru.md) · [Українська](PRIVACY.uk.md) · [Deutsch](PRIVACY.de.md) · [Français](PRIVACY.fr.md) · [Türkçe](PRIVACY.tr.md) · **Español**

# Privacidad

Esta página trata de Episode IPTV 1.3 para Android, Mac, Windows y Linux.

## Qué no hace la aplicación

- Sin cuenta, sin analíticas, sin publicidad.
- El desarrollador no tiene ningún servidor para esta aplicación. La aplicación no envía nada al desarrollador.

## A qué direcciones se conecta la aplicación

- **Sus propias direcciones.** La aplicación se conecta a las direcciones de lista, guía de TV, logotipos y flujos que figuran en las listas que usted añade, y a las direcciones de cámaras o grabadores que usted introduce. Estos servidores pertenecen a su proveedor, a usted o a otros terceros. Ven su dirección IP. Cuando la aplicación carga una lista o una guía, envía un encabezado `User-Agent` fijo, parecido al de un navegador.
- **Comprobación de actualizaciones: `api.github.com`.** La aplicación pide a GitHub la última versión de este proyecto (`/repos/Episode-lab/Episode-IPTV-Player/releases/latest`). La solicitud lleva solo dos encabezados: `User-Agent` con la versión de la aplicación (por ejemplo `EpisodeIPTV/v1.3` o `EpisodeIPTVMac/1.3.0`) y `Accept`. No contiene identificadores. GitHub ve su dirección IP, como cualquier servidor web.
  - Con qué frecuencia: **Al iniciar**, **A diario**, **Cada semana** o **Apagado**, en **Ajustes → Actualizaciones**. Por defecto: **A diario**. El botón **Buscar actualizaciones** comprueba en el acto.
  - Android: cuando pulsa **Descargar actualización**, el gestor de descargas de Android guarda el archivo desde `github.com` y su servidor de archivos en **Descargas**. La aplicación lee el archivo solo para comprobarlo y no lo instala.
  - Mac, Windows y Linux: la aplicación abre la página de la versión en su navegador. No descarga nada.

## Página web local (solo Android)

**Desde un teléfono** (añadir una lista) y **Escribir desde una computadora o un teléfono** (configuración de la cámara) inician una pequeña página web en el dispositivo, solo en su red local, mientras esa pantalla está abierta. La página usa HTTP sin cifrar dentro de su red. La dirección lleva un código aleatorio. La página de la cámara nunca muestra la contraseña guardada.

## Qué se guarda en su dispositivo

- Las listas, los favoritos, los canales recientes y los ajustes permanecen en su dispositivo.
- Los ajustes de las cámaras, incluidos el usuario y la contraseña que usted introduce, se guardan en el dispositivo y **no están cifrados**. Android: en los ajustes privados de la aplicación; la copia de seguridad de Android está desactivada para esta aplicación. Mac: en los ajustes de la aplicación. Windows y Linux: en el archivo `camera.properties` de la carpeta de datos de la aplicación (Windows: `%APPDATA%\Episode IPTV`; Linux: `~/.local/share/episode-iptv`).
- La ventana de cámara se puede desactivar en **Ajustes → Cámaras** (interruptor **Cámara de seguridad**).

Si tiene preguntas, escriba a epiai.lab [at] gmail.com.

> **Sobre la traducción.** Esta página fue traducida por un modelo de IA y puede contener errores. Si encuentra un error, escriba a epiai.lab [at] gmail.com o [abra una incidencia en GitHub](https://github.com/Episode-lab/Episode-IPTV-Player/issues) e indique dónde está.
>
> Si esta traducción y el texto en inglés difieren, prevalece el texto en inglés.
