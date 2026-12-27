// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.cam

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import dev.tv.app.*
import dev.tv.app.player.VideoFrame
import dev.tv.app.player.VideoView
import dev.tv.app.ui.*
import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer
import javax.swing.SwingUtilities
import uk.co.caprica.vlcj.media.callback.nonseekable.NonSeekableInputStreamMedia

import dev.tv.app.AppState
import dev.tv.app.Dlog
import dev.tv.app.Screen

private object C {
    val name = T("Камера", "Камера", "Camera", "Kamera", "Caméra", "Kamera", "Cámara")
    val help = T("Кнопка «Камера» в панели просмотра открывает окно камеры поверх канала. Нажатие на окно (или долгое нажатие кнопки «Камера») меняет камеру и канал местами. Кнопка «Назад» возвращает канал на весь экран.",
        "Кнопка «Камера» в панелі перегляду відкриває вікно камери поверх каналу. Натискання на вікно (або довге натискання кнопки «Камера») міняє камеру й канал місцями. Кнопка «Назад» повертає канал на весь екран.",
        "The Camera button in the player bar opens a camera window over the channel. Click the window (or long-press the Camera button) to swap the camera and the channel. Back returns the channel to full screen.",
        "Die Taste „Kamera“ in der Player-Leiste öffnet ein Kamerafenster über dem Kanal. Klicken Sie auf das Fenster (oder halten Sie die Taste „Kamera“ gedrückt), um Kamera und Kanal zu tauschen. „Zurück“ zeigt den Kanal wieder im Vollbild.",
        "Le bouton « Caméra » de la barre du lecteur ouvre une fenêtre de la caméra par-dessus la chaîne. Cliquez sur la fenêtre (ou maintenez le bouton « Caméra ») pour échanger la caméra et la chaîne. « Retour » remet la chaîne en plein écran.",
        "Oynatıcı çubuğundaki “Kamera” düğmesi kanalın üzerinde bir kamera penceresi açar. Kamera ile kanalın yerini değiştirmek için pencereye tıklayın (veya “Kamera” düğmesini basılı tutun). “Geri” kanalı yeniden tam ekran yapar.",
        "El botón «Cámara» de la barra del reproductor abre una ventana de la cámara sobre el canal. Haz clic en la ventana (o mantén presionado el botón «Cámara») para intercambiar la cámara y el canal. «Atrás» devuelve el canal a pantalla completa.")
    val kind = T("Что подключаем", "Що підключаємо", "Device", "Gerät", "Appareil", "Cihaz", "Dispositivo")
    val own = T("Своя ссылка", "Власне посилання", "Own link", "Eigener Link", "Lien personnalisé", "Özel bağlantı", "Enlace propio")
    val host = T("Адрес регистратора, например 192.0.2.10", "Адреса реєстратора, наприклад 192.0.2.10", "Recorder address, for example 192.0.2.10", "Rekorder-Adresse, z. B. 192.0.2.10", "Adresse de l’enregistreur, par exemple 192.0.2.10", "Kayıt cihazı adresi, örneğin 192.0.2.10", "Dirección del grabador, por ejemplo 192.0.2.10")
    val port = T("RTSP-порт (обычно 554)", "RTSP-порт (зазвичай 554)", "RTSP port (usually 554)", "RTSP-Port (meist 554)", "Port RTSP (souvent 554)", "RTSP portu (genelde 554)", "Puerto RTSP (normalmente 554)")
    val links = T("Ссылки rtsp://… через пробел, по одной на камеру", "Посилання rtsp://… через пробіл, по одному на камеру", "rtsp://… links separated by spaces, one per camera", "rtsp://…-Links, durch Leerzeichen getrennt, einer pro Kamera", "Liens rtsp://… séparés par des espaces, un par caméra", "Boşlukla ayrılmış rtsp://… bağlantıları, kamera başına bir tane", "Enlaces rtsp://… separados por espacios, uno por cámara")
    val user = T("Логин", "Логін", "Login", "Benutzername", "Identifiant", "Kullanıcı adı", "Usuario")
    val pass = T("Пароль", "Пароль", "Password", "Passwort", "Mot de passe", "Şifre", "Contraseña")
    val list = T("Камеры: 1-4 или 1,2,5", "Камери: 1-4 або 1,2,5", "Cameras: 1-4 or 1,2,5", "Kameras: 1-4 oder 1,2,5", "Caméras : 1-4 ou 1,2,5", "Kameralar: 1-4 veya 1,2,5", "Cámaras: 1-4 o 1,2,5")
    val setup = T("Сначала укажите камеру в настройках", "Спочатку вкажіть камеру в налаштуваннях", "Set up the camera in Settings first", "Richten Sie zuerst die Kamera in den Einstellungen ein", "Configurez d’abord la caméra dans les paramètres", "Önce kamerayı ayarlarda tanımlayın", "Configura primero la cámara en Ajustes")
    val wait = T("подключение…", "з’єднання…", "connecting…", "Verbindung…", "connexion…", "bağlanıyor…", "conectando…")
    val fail = T("нет связи, пробую снова…", "немає зв’язку, пробую знову…", "no connection, retrying…", "keine Verbindung, neuer Versuch…", "pas de connexion, nouvel essai…", "ulaşılamıyor, yeniden deneniyor…", "sin conexión, reintentando…")
    val saved = T("Сохранено", "Збережено", "Saved", "Gespeichert", "Enregistré", "Kaydedildi", "Guardado")
    val test = T("Проверить", "Перевірити", "Test", "Testen", "Tester", "Test et", "Probar")
    val testOff = T("Закрыть проверку", "Закрити перевірку", "Close test", "Test beenden", "Fermer le test", "Testi kapat", "Cerrar prueba")
    val size = T("Размер окна", "Розмір вікна", "Window size", "Fenstergröße", "Taille de la fenêtre", "Pencere boyutu", "Tamaño de la ventana")
    val sizes = listOf(T("Маленькое", "Мале", "Small", "Klein", "Petite", "Küçük", "Pequeña"), T("Среднее", "Середнє", "Medium", "Mittel", "Moyenne", "Orta", "Mediana"), T("Большое", "Велике", "Large", "Groß", "Grande", "Büyük", "Grande"))
    val place = T("Место окна", "Місце вікна", "Window position", "Fensterposition", "Position de la fenêtre", "Pencere konumu", "Posición de la ventana")
    val places = listOf(T("Слева сверху", "Зліва вгорі", "Top left", "Oben links", "En haut à gauche", "Sol üst", "Arriba a la izquierda"), T("Справа сверху", "Справа вгорі", "Top right", "Oben rechts", "En haut à droite", "Sağ üst", "Arriba a la derecha"), T("Слева снизу", "Зліва внизу", "Bottom left", "Unten links", "En bas à gauche", "Sol alt", "Abajo a la izquierda"), T("Справа снизу", "Справа внизу", "Bottom right", "Unten rechts", "En bas à droite", "Sağ alt", "Abajo a la derecha"))
    val hd = T("Чёткая картинка на весь экран", "Чітке зображення на весь екран", "Sharp picture in full screen", "Scharfes Bild im Vollbild", "Image nette en plein écran", "Tam ekranda net görüntü", "Imagen nítida en pantalla completa")
    val hdSub = T("Когда камера на весь экран, брать основной поток вместо лёгкого. Если картинка дёргается или не идёт — выключите",
        "Коли камера на весь екран, брати основний потік замість легкого. Якщо зображення смикається чи не йде — вимкніть",
        "Use the main stream instead of the light one when the camera is full screen. Turn off if the picture stutters or does not start",
        "Im Vollbild den Hauptstream statt des leichten Streams nutzen. Schalten Sie es aus, wenn das Bild ruckelt oder nicht startet",
        "Utiliser le flux principal au lieu du flux léger quand la caméra est en plein écran. Désactivez si l’image saccade ou ne démarre pas",
        "Kamera tam ekrandayken hafif akış yerine ana akışı kullan. Görüntü takılırsa veya başlamazsa kapatın",
        "Usar la transmisión principal en lugar de la ligera cuando la cámara está en pantalla completa. Desactívalo si la imagen se entrecorta o no inicia")
}

/**
 * Камера наблюдения поверх канала (как в Android). В окне берём второй, лёгкий поток.
 * Картинку рисует окно приложения (VideoFrame): её можно класть и над каналом, и под ним, и делать полупрозрачной.
 */
class Cam {
    val enabled = true
    private val prefs = Prefs(java.io.File(Platform.dir, "camera.properties"))
    private val main = Main()
    // остановка RTSP ждёт сеть и может длиться секундами: не в главном потоке
    private val work = java.util.concurrent.Executors.newSingleThreadExecutor()
    private val lib by lazy { MediaPlayerFactory("--no-audio", "--no-stats", "--quiet", "--no-video-title-show", "--swscale-mode=0") }
    private var player: EmbeddedMediaPlayer? = null
    private var relay: FfmpegRelay? = null
    private val frame = VideoFrame()
    /** Картинка камеры сейчас на экране (окно, весь экран или проверка в настройках). */
    private var attached = false
    private val RETRY = Any()
    private fun retryLater() { main.cancel(RETRY); main.post(RETRY, 5000) { if (attached) start() } }

    var shown by mutableStateOf(false); private set
    var swapped by mutableStateOf(false); private set
    private var index by mutableIntStateOf(0)
    private var state by mutableStateOf("")
    private var corner by mutableIntStateOf(prefs.getInt("corner", 1).coerceIn(0, 3))
    private var size by mutableIntStateOf(prefs.getInt("size", 1).coerceIn(0, 2))
    private var kind by mutableIntStateOf(prefs.getInt("kind", 0).coerceIn(0, 2))
    private var hd by mutableStateOf(prefs.getBoolean("hd", false))

    private fun get(k: String) = prefs.getString(k, "")!!

    private val ready get() = if (kind == 2) links().isNotEmpty() else get("host").isNotBlank()

    private fun links() = get("links").split(' ', '\n', '\t', ',', ';').map { it.trim() }.filter { "://" in it }
    private fun cams(): List<Int> {
        val out = ArrayList<Int>()
        for (p in get("cams").ifBlank { "1-4" }.split(',', ' ', ';').filter { it.isNotBlank() }) {
            val r = p.split('-').mapNotNull { it.trim().toIntOrNull()?.coerceIn(1, 64) }
            if (r.size == 1) out += r[0] else if (r.size == 2 && r[0] <= r[1]) out += r[0]..r[1]
        }
        return out.distinct().ifEmpty { listOf(1) }
    }
    private fun count() = if (kind == 2) links().size.coerceAtLeast(1) else cams().size
    private fun label() = if (kind == 2) index + 1 else cams().getOrElse(index) { 1 }

    /** Адрес потока. main — основной (чёткий) поток, иначе лёгкий. */
    private fun url(main: Boolean): String? {
        if (kind == 2) return links().getOrNull(index)
        // адрес без схемы и пути; порт — из поля «RTSP-порт», иначе 554. Порт в адресе (часто HTTP 80 или порт сервера 8000/8850)
        // для RTSP не годится: берём его, только если поле порта пустое и это не известный порт веб/сервера.
        val raw = get("host").trim().substringAfter("://").substringBefore('/').substringAfter('@')
        val hp = raw.substringBefore(':'); val inHost = raw.substringAfter(':', "").toIntOrNull()
        val pf = get("port").trim().toIntOrNull()?.takeIf { it in 1..65535 }
        val port = pf ?: inHost?.takeIf { it in 1..65535 && it !in listOf(80, 443, 8000, 8080, 8443) } ?: 554
        val host = "$hp:$port"
        val n = cams().getOrElse(index) { 1 }
        return if (kind == 1) "rtsp://$host/cam/realmonitor?channel=$n&subtype=${if (main) 0 else 1}"
        else "rtsp://$host/Streaming/Channels/$n${if (main) "01" else "02"}"
    }

    fun toggle(app: AppState) {
        if (shown) { shown = false; swapped = false }
        else if (!ready) { app.say(C.setup()); app.settingsCam = true; app.go(Screen.Settings) }
        else shown = true
    }
    fun swap() { if (!shown) return; swapped = !swapped; if (hd && kind != 2 && attached) start() }
    fun suspend() { stop() }
    fun wake() { if (attached) start() }
    /** Только для проверки (TestProbe): следующая камера. */
    fun testStep() = step(1)
    private fun step(d: Int) { val n = count(); index = (index + d + n) % n; if (attached) start() }

    private fun start() {
        stop()
        index = index.coerceIn(0, count() - 1)
        val full = swapped && shown && hd && kind != 2
        val u = url(full) ?: run { state = C.setup(); return }
        state = C.wait()
        val mp = lib.mediaPlayers().newEmbeddedMediaPlayer()
        mp.videoSurface().set(lib.videoSurfaces().newVideoSurface(frame.format, frame.render, true))
        frame.clear()
        mp.events().addMediaPlayerEventListener(object : MediaPlayerEventAdapter() {
            override fun videoOutput(mediaPlayer: MediaPlayer, newCount: Int) = SwingUtilities.invokeLater {
                if (player === mp) { if (newCount > 0) { state = ""; Dlog.i("camera ${label()} picture ok") } else Dlog.i("camera ${label()} picture lost") }
            }
            override fun error(mediaPlayer: MediaPlayer) = lost(mp)
            override fun finished(mediaPlayer: MediaPlayer) = lost(mp)
        })
        val opts = arrayListOf(":network-caching=400")
        // основной поток тяжёлый: его отдаём аппаратному декодеру, лёгкий считаем программно
        if (!full) { opts += ":codec=avcodec"; opts += ":avcodec-hw=none" } else if (dev.tv.app.Platform.windows) opts += ":avcodec-hw=any"
        // RTSP по TCP. Windows: модуль live555 (:rtsp-tcp). Ubuntu/Debian: live555 нет, RTSP читает avformat —
        // ему нужны свои параметры, а логин и пароль только в адресе. Неизвестный параметр потока VLC пропускает.
        opts += ":rtsp-tcp"; opts += ":avformat-options={rtsp_transport=tcp}"
        val user = get("user").trim()
        val src = if (user.isNotEmpty() && kind != 2) withLogin(u, user, get("pass")) else u
        if (user.isNotEmpty()) { opts += ":rtsp-user=$user"; opts += ":rtsp-pwd=${get("pass")}" }
        val r = if (FfmpegRelay.use && src.startsWith("rtsp://", true)) FfmpegRelay(src) else null
        relay = r
        player = mp
        Dlog.i("camera ${label()} start ${if (full) "main" else "light"} stream")
        work.execute { runCatching { if (r != null) mp.media().play(r, ":demux=ts", ":network-caching=400", ":codec=avcodec", ":avcodec-hw=none") else mp.media().play(src, *opts.toTypedArray()) } }
    }

    /** rtsp://логин:пароль@адрес/… — символы логина и пароля закодированы. Адрес в журнал не пишется. */
    private fun withLogin(u: String, user: String, pass: String): String {
        fun enc(s: String) = java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20")
        return u.replaceFirst("rtsp://", "rtsp://${enc(user)}:${enc(pass)}@")
    }
    private fun lost(mp: EmbeddedMediaPlayer) = SwingUtilities.invokeLater {
        if (player === mp) { Dlog.i("camera ${label()} no connection"); state = C.fail(); retryLater() }
    }

    private fun stop() {
        main.cancel(RETRY)
        relay?.kill(); relay = null
        val p = player ?: return
        player = null
        work.execute { runCatching { p.controls().stop(); p.release() } }
    }

    /** Картинка живёт, пока она на экране: ушли в меню — поток закрыт. alpha < 1 — полупрозрачное окно. */
    @Composable private fun Picture(modifier: Modifier, alpha: Float = 1f) {
        frame.alpha = alpha
        VideoView(frame, modifier)
        DisposableEffect(Unit) { attached = true; start(); onDispose { attached = false; stop(); state = "" } }
    }

    @Composable private fun Label(modifier: Modifier) =
        Box(modifier.padding(6.dp).clipTo(8).background(panelColor(Color(0xFF0A0D12))).padding(horizontal = 8.dp, vertical = 3.dp)) { Txt("${C.name()} ${label()}${if (state.isEmpty()) "" else " · $state"}", 11.sp, weight = FontWeight.SemiBold) }

    private val bottom get() = corner >= 2

    /** Место маленького окна. В обычном режиме в нём камера, после обмена — канал. */
    fun mini(): Modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 84.dp)
        .wrapContentSize(listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd)[corner])
        .width(listOf(260, 360, 480)[size].dp).aspectRatio(16f / 9)

    /**
     * Слой с картинкой камеры. После обмена лежит под каналом: окно канала «прорезает» в нём место.
     * Окно камеры всегда непрозрачное, с чёрной подложкой: канал сквозь камеру не виден. Прозрачность панелей его не меняет.
     */
    @Composable fun Layer() {
        if (!shown) return
        val a = 1f
        Box((if (swapped) Modifier.zIndex(-1f).fillMaxSize() else mini()).let { if (a >= 1f) it.background(Color.Black) else it }) {
            Picture(Modifier.fillMaxSize(), a)
            Label(Modifier.align(if (bottom && !swapped) Alignment.BottomStart else Alignment.TopStart))
        }
    }

    /** Кнопки на маленьком окне. Нажатие на само окно меняет камеру и канал местами. */
    @Composable fun Controls(bar: Boolean) {
        if (!shown) return
        Box(mini()) {
            Box(Modifier.fillMaxSize().tap { swap() })
            if (bar) Row(Modifier.align(if (bottom) Alignment.TopCenter else Alignment.BottomCenter).padding(4.dp).clipTo(21).background(panelColor(Color(0xFF0A0D12))).padding(4.dp), Arrangement.spacedBy(4.dp)) {
                RoundBtn(Icons.Rounded.ChevronLeft, size = 34.dp) { step(-1) }
                RoundBtn(Icons.Rounded.ChevronRight, size = 34.dp) { step(1) }
                RoundBtn(Icons.Rounded.SwapHoriz, size = 34.dp) { swap() }
                RoundBtn(Icons.Rounded.OpenInFull, size = 34.dp) { size = (size + 1) % 3; prefs.edit().putInt("size", size).apply() }
                RoundBtn(Icons.Rounded.PictureInPicture, size = 34.dp) { corner = (corner + 1) % 4; prefs.edit().putInt("corner", corner).apply() }
                RoundBtn(Icons.Rounded.Close, size = 34.dp) { shown = false; swapped = false }
            }
        }
    }

    fun settings(scope: LazyListScope) = with(scope) {
        item { Txt(C.help(), 13.sp, TextDim, lines = 4, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 4.dp)) }
        item { Line(C.kind()) { listOf("Hikvision", "Dahua", C.own()).forEachIndexed { i, t -> Chip(t, kind == i) { kind = i; index = 0; prefs.edit().putInt("kind", i).apply() } } } }
        item {
            var h by remember { mutableStateOf(get("host")) }; var u by remember { mutableStateOf(get("user")) }
            var p by remember { mutableStateOf(get("pass")) }; var c by remember { mutableStateOf(get("cams")) }
            var l by remember { mutableStateOf(get("links")) }; var pt by remember { mutableStateOf(get("port")) }
            var done by remember { mutableStateOf(false) }
            var test by remember { mutableStateOf(false) }
            fun save() { prefs.edit().putString("host", h.trim()).putString("user", u.trim()).putString("pass", p).putString("cams", c.trim()).putString("links", l.trim()).putString("port", pt.trim()).apply(); index = 0; done = true }
            Column(Modifier.clipTo(16).background(Surface1).padding(14.dp), Arrangement.spacedBy(8.dp)) {
                if (kind == 2) Field(l, C.links(), Modifier.fillMaxWidth(), url = true) { l = it; done = false }
                else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Field(h, C.host(), Modifier.weight(1.4f), url = true) { h = it; done = false }; Field(pt, C.port(), Modifier.weight(0.7f), url = true) { pt = it.filter(Char::isDigit).take(5); done = false }; Field(c, C.list(), Modifier.weight(1f)) { c = it; done = false } }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field(u, C.user(), Modifier.weight(1f), url = true) { u = it; done = false }
                    Field(p, C.pass(), Modifier.weight(1f), url = true, secret = true) { p = it; done = false }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Btn(if (done) C.saved() else L.save(), Icons.Rounded.Check, primary = true) { save(); if (attached) start() }
                    Btn(if (test) C.testOff() else C.test(), Icons.Rounded.Videocam) { if (test) test = false else { save(); if (ready) test = true } }
                }
                // проверка: картинка первой камеры прямо в настройках
                if (test) Box(Modifier.width(400.dp).aspectRatio(16f / 9).clipTo(10).background(Color.Black)) {
                    Picture(Modifier.fillMaxSize()); Label(Modifier.align(Alignment.TopStart))
                }
            }
        }
        item { Line(C.size()) { C.sizes.forEachIndexed { i, t -> Chip(t(), size == i) { size = i; prefs.edit().putInt("size", i).apply() } } } }
        item { Line(C.place()) { C.places.forEachIndexed { i, t -> Chip(t(), corner == i) { corner = i; prefs.edit().putInt("corner", i).apply() } } } }
        if (kind != 2) item { Switch(C.hd(), C.hdSub(), hd) { hd = !hd; prefs.edit().putBoolean("hd", hd).apply() } }
    }
}

/**
 * Linux: VLC из репозиториев Ubuntu/Debian собран без live555 и не открывает rtsp://.
 * ffmpeg принимает поток камеры по TCP и без перекодирования отдаёт видео в VLC как MPEG-TS (нагрузка — доли процента).
 */
private class FfmpegRelay(private val url: String) : NonSeekableInputStreamMedia() {
    @Volatile private var proc: Process? = null
    override fun onOpenStream(): java.io.InputStream {
        val p = ProcessBuilder(BIN!!, "-hide_banner", "-loglevel", "error", "-rtsp_transport", "tcp", "-i", url,
            "-map", "0:v:0", "-c", "copy", "-f", "mpegts", "pipe:1").redirectError(ProcessBuilder.Redirect.DISCARD).start()
        proc = p
        return p.inputStream
    }
    override fun onGetSize(): Long = 0
    override fun onCloseStream(s: java.io.InputStream) { runCatching { s.close() }; kill() }
    fun kill() { proc?.destroy(); proc = null }
    companion object {
        private val BIN: String? by lazy { listOf("/usr/bin/ffmpeg", "/usr/local/bin/ffmpeg").firstOrNull { java.io.File(it).canExecute() } }
        /** Только Linux и только если ffmpeg есть (пакет ставится вместе с программой). Windows и Mac: в VLC есть live555. */
        val use: Boolean get() = !dev.tv.app.Platform.windows && BIN != null
    }
}
