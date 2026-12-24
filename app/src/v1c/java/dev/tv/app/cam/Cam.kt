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
import androidx.compose.ui.graphics.Color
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
    val name = T("Камера", "Камера", "Camera")
    val help = T("Кнопка «Камера» в панели просмотра открывает окно камеры поверх канала. Нажатие на окно (или долгое нажатие кнопки «Камера») меняет камеру и канал местами. Кнопка «Назад» возвращает канал на весь экран.",
        "Кнопка «Камера» в панелі перегляду відкриває вікно камери поверх каналу. Натискання на вікно (або довге натискання кнопки «Камера») міняє камеру й канал місцями. Кнопка «Назад» повертає канал на весь екран.",
        "The Camera button in the player bar opens a camera window over the channel. Click the window (or long-press the Camera button) to swap the camera and the channel. Back returns the channel to full screen.")
    val kind = T("Что подключаем", "Що підключаємо", "Device")
    val own = T("Своя ссылка", "Власне посилання", "Own link")
    val host = T("Адрес регистратора, например 192.0.2.10", "Адреса реєстратора, наприклад 192.0.2.10", "Recorder address, for example 192.0.2.10")
    val links = T("Ссылки rtsp://… через пробел, по одной на камеру", "Посилання rtsp://… через пробіл, по одному на камеру", "rtsp://… links separated by spaces, one per camera")
    val user = T("Логин", "Логін", "Login")
    val pass = T("Пароль", "Пароль", "Password")
    val list = T("Камеры: 1-4 или 1,2,5", "Камери: 1-4 або 1,2,5", "Cameras: 1-4 or 1,2,5")
    val setup = T("Сначала укажите камеру в настройках", "Спочатку вкажіть камеру в налаштуваннях", "Set up the camera in Settings first")
    val wait = T("подключение…", "з’єднання…", "connecting…")
    val fail = T("нет связи, пробую снова…", "немає зв’язку, пробую знову…", "no connection, retrying…")
    val saved = T("Сохранено", "Збережено", "Saved")
    val test = T("Проверить", "Перевірити", "Test")
    val testOff = T("Закрыть проверку", "Закрити перевірку", "Close test")
    val pc = T("Ввести с компьютера или телефона", "Ввести з комп’ютера чи телефона", "Enter from a computer or phone")
    val pcSub = T("Приставка покажет адрес страницы. Откройте его в браузере компьютера в той же сети и заполните поля там",
        "Приставка покаже адресу сторінки. Відкрийте її в браузері комп’ютера в тій самій мережі й заповніть поля там",
        "The box shows a page address. Open it in a browser on a computer in the same network and fill in the fields there")
    val pcOpen = T("Откройте в браузере:", "Відкрийте в браузері:", "Open in a browser:")
    val pcGot = T("Настройки камер получены", "Налаштування камер отримано", "Camera settings received")
    val pcShow = T("Показать адрес", "Показати адресу", "Show address")
    val pcHide = T("Закрыть", "Закрити", "Close")
    val pcKeep = T("Пароль (пусто — не менять)", "Пароль (порожньо — не міняти)", "Password (empty: keep)")
    val noNet = T("Нет сети", "Немає мережі", "No network")
    val size = T("Размер окна", "Розмір вікна", "Window size")
    val sizes = listOf(T("Маленькое", "Мале", "Small"), T("Среднее", "Середнє", "Medium"), T("Большое", "Велике", "Large"))
    val place = T("Место окна", "Місце вікна", "Window position")
    val places = listOf(T("Слева сверху", "Зліва вгорі", "Top left"), T("Справа сверху", "Справа вгорі", "Top right"), T("Слева снизу", "Зліва внизу", "Bottom left"), T("Справа снизу", "Справа внизу", "Bottom right"))
    val hd = T("Чёткая картинка на весь экран", "Чітке зображення на весь екран", "Sharp picture in full screen")
    val hdSub = T("Когда камера на весь экран, брать основной поток вместо лёгкого. Если картинка дёргается или не идёт — выключите",
        "Коли камера на весь екран, брати основний потік замість легкого. Якщо зображення смикається чи не йде — вимкніть",
        "Use the main stream instead of the light one when the camera is full screen. Turn off if the picture stutters or does not start")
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
    private val tex by lazy { android.view.TextureView(ctx) }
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
        for (k in listOf("host", "user", "cams", "links")) e.putString(k, o.optString(k).trim().take(2000))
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
<div id="a"><label>${C.host()}</label><input id="host" value="${esc(get("host"))}" autocapitalize="off"><label>${C.list()}</label><input id="cams" value="${esc(get("cams"))}"></div>
<div id="b"><label>${C.links()}</label><input id="links" value="${esc(get("links"))}" autocapitalize="off"></div>
<label>${C.user()}</label><input id="user" value="${esc(get("user"))}" autocapitalize="off"><label>${C.pcKeep()}</label><input id="pass" type="password">
<button onclick="s()">${L.save()}</button><p id="m"></p>
<script>var g=function(i){return document.getElementById(i)};g('kind').value='$kind';function t(){var o=g('kind').value=='2';g('a').style.display=o?'none':'';g('b').style.display=o?'':'none'}t();
function s(){var d={kind:+g('kind').value};['host','cams','links','user','pass'].forEach(function(k){d[k]=g(k).value});g('m').textContent='…';var x=new XMLHttpRequest();x.open('POST',location.pathname.replace(/\/$/,'')+'/link');x.onload=function(){g('m').textContent=x.status==200?'${C.saved()}':'Error '+x.status};x.onerror=function(){g('m').textContent='Error'};x.send(JSON.stringify(d))}</script></html>"""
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
        val host = get("host").trim().removePrefix("rtsp://").trimEnd('/').let { if (':' in it) it else "$it:554" }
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
    fun suspend() { stop(); pcClose() }
    fun wake() { if (attached) start() }
    private fun step(d: Int) { val n = count(); index = (index + d + n) % n; if (attached) start() }

    private fun start() {
        stop()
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

    private fun stop() {
        main.removeCallbacks(retry)
        val p = player ?: return
        player = null
        p.setEventListener(null)
        runCatching { p.vlcVout.detachViews() }
        work.execute { runCatching { p.stop(); p.release() } }
    }

    /** Картинка живёт, пока она на экране: ушли в меню — поток закрыт. alpha < 1 — полупрозрачное окно (TextureView это умеет). */
    @Composable private fun Picture(modifier: Modifier, alpha: Float = 1f) {
        AndroidView({ view.also { (it.parent as? android.view.ViewGroup)?.removeView(it) } }, modifier, update = { tex.alpha = alpha })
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
     * Маленькое окно прозрачно так же, как панели плеера; чёрная подложка — только у непрозрачного.
     */
    @Composable fun Layer() {
        if (!shown) return
        val a = if (swapped) 1f else LocalPanelAlpha.current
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
            var l by remember { mutableStateOf(get("links")) }
            var done by remember { mutableStateOf(false) }
            var test by remember { mutableStateOf(false) }
            fun save() { prefs.edit().putString("host", h.trim()).putString("user", u.trim()).putString("pass", p).putString("cams", c.trim()).putString("links", l.trim()).apply(); index = 0; done = true }
            Column(Modifier.clipTo(16).background(Surface1).padding(14.dp), Arrangement.spacedBy(8.dp)) {
                if (kind == 2) Field(l, C.links(), Modifier.fillMaxWidth(), url = true) { l = it; done = false }
                else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Field(h, C.host(), Modifier.weight(1.4f), url = true) { h = it; done = false }; Field(c, C.list(), Modifier.weight(1f)) { c = it; done = false } }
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
