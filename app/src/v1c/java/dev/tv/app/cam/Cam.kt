// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.cam

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PictureInPicture
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import dev.tv.app.AppState
import dev.tv.app.Dlog
import dev.tv.app.Screen
import dev.tv.app.ui.*
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.interfaces.IVLCVout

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
    val pc = T("Ввести с компьютера или телефона", "Ввести з комп’ютера чи телефона", "Enter from a computer or phone", "Am Computer oder Handy eingeben", "Saisir depuis un ordinateur ou un téléphone", "Bilgisayardan veya telefondan girin", "Escribir desde una computadora o un teléfono")
    val pcSub = T("Приставка покажет адрес страницы. Откройте его в браузере компьютера в той же сети и заполните поля там",
        "Приставка покаже адресу сторінки. Відкрийте її в браузері комп’ютера в тій самій мережі й заповніть поля там",
        "The box shows a page address. Open it in a browser on a computer in the same network and fill in the fields there",
        "Die TV-Box zeigt eine Seitenadresse. Öffnen Sie sie im Browser eines Computers im selben Netzwerk und füllen Sie dort die Felder aus",
        "Le boîtier affiche l’adresse d’une page. Ouvrez-la dans le navigateur d’un ordinateur du même réseau et remplissez-y les champs",
        "TV kutusu bir sayfa adresi gösterir. Bunu aynı ağdaki bir bilgisayarın tarayıcısında açın ve alanları orada doldurun",
        "El TV box muestra la dirección de una página. Ábrela en el navegador de una computadora de la misma red y rellena allí los campos")
    val pcOpen = T("Откройте в браузере:", "Відкрийте в браузері:", "Open in a browser:", "Im Browser öffnen:", "Ouvrez dans un navigateur :", "Tarayıcıda açın:", "Abre en un navegador:")
    val pcGot = T("Настройки камер получены", "Налаштування камер отримано", "Camera settings received", "Kameraeinstellungen empfangen", "Paramètres des caméras reçus", "Kamera ayarları alındı", "Ajustes de cámara recibidos")
    val pcShow = T("Показать адрес", "Показати адресу", "Show address", "Adresse anzeigen", "Afficher l’adresse", "Adresi göster", "Mostrar dirección")
    val pcHide = T("Закрыть", "Закрити", "Close", "Schließen", "Fermer", "Kapat", "Cerrar")
    val pcKeep = T("Пароль (пусто — не менять)", "Пароль (порожньо — не міняти)", "Password (empty: keep)", "Passwort (leer: beibehalten)", "Mot de passe (vide : inchangé)", "Şifre (boş: değişmez)", "Contraseña (vacío: sin cambios)")
    val noNet = T("Нет сети", "Немає мережі", "No network", "Kein Netzwerk", "Pas de réseau", "Ağ yok", "Sin red")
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
 * Камера наблюдения поверх канала. В окне берём второй, лёгкий поток и декодируем программно:
 * аппаратный декодер остаётся основному видео.
 * Картинка камеры рисуется в TextureView: её можно класть и над каналом (окно), и под ним (камера на весь экран, канал в окне).
 */
class Cam(private val ctx: Context) {
    val enabled = true
    private val prefs = ctx.getSharedPreferences("cam", Context.MODE_PRIVATE)
    private val main = Handler(Looper.getMainLooper())
    // остановка RTSP ждёт сеть и может длиться секундами: не в главном потоке
    private val work = java.util.concurrent.Executors.newSingleThreadExecutor()
    private val lib by lazy { LibVLC(ctx, arrayListOf("--no-audio", "--rtsp-tcp", "--no-stats", "--quiet")) }
    private var player: MediaPlayer? = null
    // у каждого плеера своя TextureView: новая камера не ждёт, пока прежний поток закроет соединение
    private var tex = android.view.TextureView(ctx).also { it.isOpaque = true }
    private var texAlpha = 1f

    /**
     * Прозрачность картинки. Видимое окно — непрозрачная TextureView: кадры VLC приходят с неполным альфа-каналом,
     * и без этого канал под окном просвечивает сквозь камеру при любой прозрачности панелей. Прозрачна только при закрытии.
     */
    private fun android.view.TextureView.see(a: Float) { isOpaque = a >= 1f; alpha = a }
    private val view by lazy {
        android.widget.FrameLayout(ctx).apply {
            addView(tex, android.widget.FrameLayout.LayoutParams(-1, -1, android.view.Gravity.CENTER))
            addOnLayoutChangeListener { _, l, t, r, b, ol, ot, or, ob -> if (r - l != or - ol || b - t != ob - ot) post { fit() } }
        }
    }
    // размер картинки камеры (с учётом формы точки): по нему вписываем её в окно без искажений
    private var vw = 0
    private var vh = 0
    private fun fit() {
        val bw = view.width; val bh = view.height
        if (bw == 0 || bh == 0) return
        var w = bw; var h = bh
        if (vw > 0 && vh > 0) { if (bw.toLong() * vh > bh.toLong() * vw) w = (bh.toLong() * vw / vh).toInt() else h = (bw.toLong() * vh / vw).toInt() }
        val lp = tex.layoutParams
        if (lp.width != w || lp.height != h) { lp.width = w; lp.height = h; tex.layoutParams = lp }
        player?.let { runCatching { it.vlcVout.setWindowSize(w, h) } }
    }
    /** Картинка камеры сейчас на экране (окно, весь экран или проверка в настройках). */
    private var attached = false
    private val retry = Runnable { if (attached) start() }

    var shown by mutableStateOf(false); private set
    var swapped by mutableStateOf(false); private set
    /** Окно закрыто, но VLC ещё останавливается: картинка невидима, а TextureView остаётся на месте до конца остановки. */
    private var closing by mutableStateOf(false)
    private var index by mutableIntStateOf(0)
    private var state by mutableStateOf("")
    private var corner by mutableIntStateOf(prefs.getInt("corner", 1).coerceIn(0, 3))
    private var size by mutableIntStateOf(prefs.getInt("size", 1).coerceIn(0, 2))
    private var kind by mutableIntStateOf(prefs.getInt("kind", 0).coerceIn(0, 2))
    private var hd by mutableStateOf(prefs.getBoolean("hd", false))

    private fun get(k: String) = prefs.getString(k, "")!!

    // ---------- ввод настроек с компьютера ----------
    private var server: dev.tv.app.data.PhoneServer? = null
    private var pcAddr by mutableStateOf<String?>(null)
    private var rev by mutableIntStateOf(0)
    private var note by mutableStateOf("")
    private val pcStop = Runnable { pcClose() }
    private fun pcOpen() {
        pcClose()
        val s = dev.tv.app.data.PhoneServer({ page() }, { j -> main.post { accept(j) } }, { _, _ -> })
        server = s; pcAddr = ""
        kotlin.concurrent.thread { val a = runCatching { s.start() }.getOrNull(); main.post { if (server === s) { pcAddr = a ?: C.noNet(); main.postDelayed(pcStop, 20 * 60_000L) } } }
    }
    private fun pcClose() { main.removeCallbacks(pcStop); server?.stop(); server = null; pcAddr = null }
    private fun accept(json: String) {
        val o = runCatching { org.json.JSONObject(json) }.getOrNull() ?: return
        kind = o.optInt("kind", kind).coerceIn(0, 2)
        val e = prefs.edit().putInt("kind", kind)
        for (k in listOf("host", "port", "user", "cams", "links")) e.putString(k, o.optString(k).trim().take(2000))
        if (o.optString("pass").isNotEmpty()) e.putString("pass", o.optString("pass").take(200))
        e.apply()
        index = 0; rev++; note = C.pcGot()
        Dlog.i("camera settings received from browser")
        if (attached) start()
    }
    private fun esc(t: String) = t.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;")
    private fun page() = """<!doctype html><html><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Episode IPTV cam</title>
<style>body{background:#0a0d12;color:#f2f5f8;font:17px/1.45 system-ui,sans-serif;padding:28px 20px;max-width:560px;margin:auto}h1{font-size:26px}label{display:block;color:#98a4b3;margin-top:12px;font-size:14px}input,select,button{width:100%;box-sizing:border-box;font:inherit;border-radius:12px;border:0;padding:14px;margin:4px 0;background:#1c232e;color:#f2f5f8;min-height:54px}button{background:#ff6b3d;color:#0a0d12;font-weight:700;margin-top:18px}#m{font-weight:600}</style>
<h1>${C.name()}</h1>
<label>${C.kind()}</label><select id="kind" onchange="t()"><option value="0">Hikvision</option><option value="1">Dahua</option><option value="2">${C.own()}</option></select>
<div id="a"><label>${C.host()}</label><input id="host" value="${esc(get("host"))}" autocapitalize="off"><label>${C.port()}</label><input id="port" inputmode="numeric" value="${esc(get("port"))}"><label>${C.list()}</label><input id="cams" value="${esc(get("cams"))}"></div>
<div id="b"><label>${C.links()}</label><input id="links" value="${esc(get("links"))}" autocapitalize="off"></div>
<label>${C.user()}</label><input id="user" value="${esc(get("user"))}" autocapitalize="off"><label>${C.pcKeep()}</label><input id="pass" type="password">
<button onclick="s()">${L.save()}</button><p id="m"></p>
<script>var g=function(i){return document.getElementById(i)};g('kind').value='$kind';function t(){var o=g('kind').value=='2';g('a').style.display=o?'none':'';g('b').style.display=o?'':'none'}t();
function s(){var d={kind:+g('kind').value};['host','port','cams','links','user','pass'].forEach(function(k){d[k]=g(k).value});g('m').textContent='…';var x=new XMLHttpRequest();x.open('POST',location.pathname.replace(/\/$/,'')+'/link');x.onload=function(){g('m').textContent=x.status==200?'${C.saved()}':'Error '+x.status};x.onerror=function(){g('m').textContent='Error'};x.send(JSON.stringify(d))}</script></html>"""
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
        if (closing) { closing = false; again = true; if (stopping == 0) { again = false; start() } }
        else if (shown) close()
        else if (!ready) { app.say(C.setup()); app.settingsCam = true; app.go(Screen.Settings) }
        else shown = true
    }
    private fun close() {
        swapped = false
        closing = true
        stop()
        if (stopping == 0) { closing = false; shown = false }
    }
    fun swap() { if (!shown || closing) return; swapped = !swapped; if (hd && kind != 2 && attached) start() }
    fun suspend() { stop(); pcClose() }
    fun wake() { if (attached) start() }
    private fun step(d: Int) { val n = count(); index = (index + d + n) % n; if (attached) start() }

    private fun start() {
        stop()
        if (stopping > 0) {
            // окно закрывается: новый поток не нужен
            if (closing) { again = true; return }
            // прежний плеер ещё держит свою поверхность: новому даём новую, старая уйдёт после его остановки
            val old = tex
            tex = android.view.TextureView(ctx).also { it.see(texAlpha) }
            view.addView(tex, android.widget.FrameLayout.LayoutParams(old.layoutParams.width, old.layoutParams.height, android.view.Gravity.CENTER))
            old.see(0f)
        }
        index = index.coerceIn(0, count() - 1)
        val full = swapped && shown && hd && kind != 2
        val u = url(full) ?: run { state = C.setup(); return }
        state = C.wait()
        val mp = MediaPlayer(lib)
        vw = 0; vh = 0
        mp.vlcVout.setVideoView(tex)
        mp.vlcVout.attachViews(IVLCVout.OnNewVideoLayoutListener { _, _, _, visW, visH, sarNum, sarDen ->
            main.post { if (player === mp && visW > 0 && visH > 0) { vw = if (sarNum > 0 && sarDen > 0) visW * sarNum / sarDen else visW; vh = visH; fit() } }
        })
        mp.setEventListener { e ->
            if (player === mp) when (e.type) {
                MediaPlayer.Event.Vout -> if (e.voutCount > 0) { state = ""; Dlog.i("camera ${label()} picture ok") } else Dlog.i("camera ${label()} picture lost")
                MediaPlayer.Event.EncounteredError, MediaPlayer.Event.EndReached -> {
                    Dlog.i("camera ${label()} no connection")
                    state = C.fail(); main.removeCallbacks(retry); main.postDelayed(retry, 5000)
                }
            }
        }
        val m = Media(lib, Uri.parse(u))
        // основной поток тяжёлый: его отдаём аппаратному декодеру, лёгкий считаем программно
        m.setHWDecoderEnabled(full, false)
        val user = get("user").trim()
        if (user.isNotEmpty()) { m.addOption(":rtsp-user=$user"); m.addOption(":rtsp-pwd=${get("pass")}") }
        m.addOption(":network-caching=400")
        player = mp
        fit()
        Dlog.i("camera ${label()} start ${if (full) "main" else "light"} stream")
        work.execute { runCatching { mp.media = m; m.release(); mp.play() } }
    }

    /**
     * Порядок остановки важен. Сначала VLC закрывает поток и вывод картинки, и только потом отпускает TextureView.
     * Если отпустить TextureView раньше (detachViews до stop), VLC не узнаёт, что окно камеры убрали, и рисует
     * в уничтоженную поверхность. А при обмене новый плеер подключался к поверхности, которую держал старый.
     * На приставках с Mali (Allwinner H618) это давало чёрную камеру на весь экран, мерцание и прыжки картинки
     * после закрытия окна.
     */
    private var stopping = 0
    private var again = false
    private fun stop() {
        main.removeCallbacks(retry)
        val p = player ?: return
        player = null
        p.setEventListener(null)
        stopping++
        val t = tex
        work.execute {
            runCatching { p.stop() }
            main.post {
                runCatching { p.vlcVout.detachViews() }
                if (t !== tex) view.removeView(t)
                work.execute { runCatching { p.release() } }
                if (--stopping == 0) {
                    if (closing) { closing = false; shown = false; val re = again; again = false; if (re && attached) start() }
                    else if (again) { again = false; if (attached) start() }
                }
            }
        }
    }

    /** Картинка живёт, пока она на экране: ушли в меню — поток закрыт. alpha 0 — окно закрывается. */
    @Composable private fun Picture(modifier: Modifier, alpha: Float = 1f) {
        AndroidView({ view.also { (it.parent as? android.view.ViewGroup)?.removeView(it) } }, modifier, update = { texAlpha = alpha; tex.see(alpha) })
        DisposableEffect(Unit) { attached = true; if (!closing) start() else again = true; onDispose { attached = false; stop(); state = "" } }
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
        val a = if (closing) 0f else 1f
        Box((if (swapped) Modifier.zIndex(-1f).fillMaxSize() else mini()).let { if (a >= 1f) it.opaque() else it }) {
            Picture(Modifier.fillMaxSize(), a)
            if (!closing) Label(Modifier.align(if (bottom && !swapped) Alignment.BottomStart else Alignment.TopStart))
        }
    }

    /**
     * Окно без единой прозрачной точки. VLC пишет в TextureView свой альфа-канал, и одной чёрной подложки мало:
     * канал под окном всё равно просвечивал. Окно рисуется в отдельный слой, затем чёрный цвет заполняет
     * всё, что осталось прозрачным (DstOver), и слой ложится на экран целиком непрозрачным.
     */
    private fun Modifier.opaque() = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent { drawContent(); drawRect(Color.Black, blendMode = BlendMode.DstOver) }

    /** Кнопки на маленьком окне. Нажатие на само окно меняет камеру и канал местами. */
    @Composable fun Controls(bar: Boolean) {
        if (!shown || closing) return
        Box(mini()) {
            Box(Modifier.fillMaxSize().tap { swap() })
            if (bar) Row(Modifier.align(if (bottom) Alignment.TopCenter else Alignment.BottomCenter).padding(4.dp).clipTo(21).background(panelColor(Color(0xFF0A0D12))).padding(4.dp), Arrangement.spacedBy(4.dp)) {
                RoundBtn(Icons.Rounded.ChevronLeft, size = 34.dp) { step(-1) }
                RoundBtn(Icons.Rounded.ChevronRight, size = 34.dp) { step(1) }
                RoundBtn(Icons.Rounded.SwapHoriz, size = 34.dp) { swap() }
                RoundBtn(Icons.Rounded.OpenInFull, size = 34.dp) { size = (size + 1) % 3; prefs.edit().putInt("size", size).apply() }
                RoundBtn(Icons.Rounded.PictureInPicture, size = 34.dp) { corner = (corner + 1) % 4; prefs.edit().putInt("corner", corner).apply() }
                RoundBtn(Icons.Rounded.Close, size = 34.dp) { close() }
            }
        }
    }

    fun settings(scope: LazyListScope) = with(scope) {
        item { Txt(C.help(), 13.sp, TextDim, lines = 4, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 4.dp)) }
        item { Line(C.kind()) { listOf("Hikvision", "Dahua", C.own()).forEachIndexed { i, t -> Chip(t, kind == i) { kind = i; index = 0; prefs.edit().putInt("kind", i).apply() } } } }
        item {
            val a = pcAddr
            Column(Modifier.fillMaxWidth().clipTo(16).background(Surface1).padding(horizontal = 18.dp, vertical = 11.dp), Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Txt(C.pc(), 15.sp, weight = FontWeight.SemiBold); Txt(C.pcSub(), 12.sp, TextDim, lines = 3) }
                    Spacer(Modifier.width(12.dp))
                    Btn(if (a == null) C.pcShow() else C.pcHide(), Icons.Rounded.Computer) { note = ""; if (a == null) pcOpen() else pcClose() }
                }
                if (!a.isNullOrEmpty()) Row(verticalAlignment = Alignment.CenterVertically) { Txt(C.pcOpen() + "  ", 15.sp, TextDim); Txt(a, 22.sp, LocalAccent.current, FontWeight.Bold) }
                if (note.isNotEmpty()) Txt(note, 14.sp, LocalAccent.current, FontWeight.SemiBold)
            }
        }
        item(key = "f$rev") {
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
