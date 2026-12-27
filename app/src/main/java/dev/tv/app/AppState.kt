// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import dev.tv.app.data.Channel
import dev.tv.app.data.Epg
import dev.tv.app.data.LinkError
import dev.tv.app.data.Links
import dev.tv.app.data.M3u
import dev.tv.app.data.Prog
import dev.tv.app.data.Source
import dev.tv.app.data.SourceType
import dev.tv.app.data.UpdFreq
import dev.tv.app.player.Aspect
import dev.tv.app.player.ChannelAspects
import dev.tv.app.player.EngineMode
import dev.tv.app.player.PlayerController
import dev.tv.app.ui.L
import dev.tv.app.ui.Lang
import dev.tv.app.ui.lang
import java.io.File

class App : Application() {
    lateinit var state: AppState
    lateinit var remotePlatform: dev.tv.app.remote.AndroidRemote
    override fun onCreate() {
        super.onCreate()
        Dlog.init(this)
        // падение записываем в журнал событий: потом видно, что именно сломалось
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching { java.io.File(filesDir, "events.log").appendText("CRASH in ${t.name}: ${android.util.Log.getStackTraceString(e).take(4000)}\n") }
            prev?.uncaughtException(t, e)
        }
        // логотипы: маленькие картинки, ограниченная память, без плавного появления (оно тормозит прокрутку)
        coil.Coil.setImageLoader(coil.ImageLoader.Builder(this)
            .memoryCache { coil.memory.MemoryCache.Builder(this).maxSizeBytes(24 shl 20).build() }
            .diskCache { coil.disk.DiskCache.Builder().directory(cacheDir.resolve("logos")).maxSizeBytes(40L shl 20).build() }
            .crossfade(false).respectCacheHeaders(false).build())
        Dlog.i("app start pid=${android.os.Process.myPid()}")
        state = AppState(this)
        // пульт на телефоне: сервер живёт с приложением, включается в настройках
        remotePlatform = dev.tv.app.remote.AndroidRemote(this)
        state.remote = dev.tv.app.remote.RemoteBridge(state, remotePlatform).also { if (state.remoteOn) it.apply(true) }
    }
}

enum class HomeLayout { MENU, GRID, TILES, VIDEO }

data class Settings(
    val layout: HomeLayout = HomeLayout.MENU,
    val accent: Int = 0,
    val startLast: Boolean = false,
    val hideAdult: Boolean = true,
    val engine: EngineMode = EngineMode.AUTO,
    val bufferSec: Int = 20,
    val audioLang: String = "",
    val aspect: Aspect = Aspect.FIT,
    val seekStep: Int = 30,
    val epgUrl: String = "",
    /** Остановка просмотра при бездействии. */
    val idleOn: Boolean = true,
    val idleMin: Int = 180,
    /** Открывать приложение при включении приставки. */
    val autoStart: Boolean = false,
    val autoScreen: AutoScreen = AutoScreen.RES,
    /** Звук раскодирует приставка (надёжно). false — Dolby/DTS уходят на телевизор или ресивер как есть. */
    val pcm: Boolean = true,
    val softVideo: Boolean = false,
    /** Сколько каналов в ряду в виде «Сетка». */
    val gridCols: Int = 8,
    /** Выравнивать громкость между каналами. */
    val level: Boolean = true,
    /** Автопроверка обновлений на GitHub. Ключ v1.3 «updFreq»; без него берётся ключ v1.2 «autoUpdate»: вкл — раз в сутки. */
    val updFreq: UpdFreq = UpdFreq.DAILY,
    /** Размер боковых панелей плеера (каналы и настройки): 0 — большой, 1 — стандартный, 2 — малый. */
    val menuSize: Int = 0,
    /** Прозрачность панелей плеера и окна камеры: 0 — непрозрачные, 3 — самые прозрачные. */
    val panelAlpha: Int = 0,
    /** Камера наблюдения включена: кнопка «Камера» в плеере и её настройки. Выключено — кнопки нет. */
    val camOn: Boolean = true,
)

/**
 * Настройки из SharedPreferences «devtv». Ключи v1.0/v1.1 читаются как раньше; новые ключи (v1.2: autoUpdate; v1.3: panelAlpha, updFreq) имеют значение по умолчанию.
 * При смене версии ничего не сбрасывается (проверка — UpdateTest.oldPrefsKept).
 */
internal fun loadSettings(prefs: android.content.SharedPreferences): Settings {
    fun <E : Enum<E>> enum(key: String, def: E): E = runCatching { def.javaClass.enumConstants!!.first { it.name == prefs.getString(key, null) } }.getOrDefault(def)
    return Settings().let { d -> Settings(enum("layout", d.layout), prefs.getInt("accent", 0), prefs.getBoolean("startLast", false), prefs.getBoolean("hideAdult", true),
        enum("engine", d.engine), prefs.getInt("buffer", d.bufferSec), prefs.getString("audioLang", "")!!, enum("aspect", d.aspect),
        prefs.getInt("seek", d.seekStep), prefs.getString("epgUrl", "")!!, prefs.getBoolean("idleOn", true), prefs.getInt("idleMin", 180), prefs.getBoolean("autoStart", false), enum("autoScreen", d.autoScreen), prefs.getBoolean("pcmOut", true), prefs.getBoolean("softVideo", false), prefs.getInt("gridCols", 8), prefs.getBoolean("level", true), enum("updFreq", if (prefs.getBoolean("autoUpdate", true)) UpdFreq.DAILY else UpdFreq.OFF), prefs.getInt("menuSize", 0), prefs.getInt("panelAlpha", d.panelAlpha), prefs.getBoolean("camOn", true)) }
}

/** Предыдущий канал по списку недавних (первым в нём стоит текущий); каналы не из открытого плейлиста пропускаем. */
internal fun previousChannel(recent: List<String>, current: String?, exists: (String) -> Boolean): String? =
    recent.firstOrNull { it != current && exists(it) }

sealed interface Screen {
    data object Home : Screen
    data object Player : Screen
    data class Guide(val archiveOnly: Boolean, val channelId: String? = null) : Screen
    data object Search : Screen
    data object Sources : Screen
    data class Add(val type: SourceType) : Screen
    data object Settings : Screen
}

/** Группа каналов на экране; key не зависит от языка. */
class Group(val key: String, val channels: List<Channel>) {
    val title: String get() = when (key) { ALL -> L.all(); FAV -> L.favorites(); HIST -> L.history(); "" -> L.noGroup(); else -> key }
    companion object { const val ALL = "\u0001all"; const val FAV = "\u0001fav"; const val HIST = "\u0001hist" }
}

class AppState(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("devtv", Context.MODE_PRIVATE)
    private val scope: CoroutineScope = MainScope()
    val epg = Epg(ctx)
    val cam = dev.tv.app.cam.Cam(ctx)

    var settings by mutableStateOf(readSettings()); private set
    /** Формат картинки по каналам, выбранный в плеере. */
    private var aspects by mutableStateOf(ChannelAspects.read(prefs.getString("aspectBy", null)))
    val player = PlayerController(ctx) { ch -> PlayerController.Config(settings.engine, settings.bufferSec, settings.audioLang, aspectOf(ch), settings.pcm, settings.softVideo, settings.level) }

    /** Формат для канала: выбранный для него в плеере, иначе общий из настроек. */
    fun aspectOf(ch: Channel?): Aspect = ch?.let { aspects[it.id] } ?: settings.aspect
    fun ownAspect(ch: Channel?): Aspect? = ch?.let { aspects[it.id] }
    /** a = null — канал снова берёт общий формат. */
    fun setAspect(ch: Channel, a: Aspect?) {
        aspects = ChannelAspects.with(aspects, ch.id, a)
        prefs.edit().putString("aspectBy", ChannelAspects.write(aspects)).apply()
        if (player.channel?.id == ch.id) player.applyAspect()
    }

    // ---------- навигация ----------
    val stack = mutableStateListOf<Screen>(Screen.Home)
    val screen: Screen get() = stack.last()
    fun go(s: Screen) { if (s == Screen.Player) panelOpen = false; if (screen != s) { if (s == Screen.Player) stack.remove(s); stack.add(s) } }
    fun back(): Boolean { if (stack.size <= 1) return false; stack.removeAt(stack.size - 1); return true }
    fun home() { while (stack.size > 1) stack.removeAt(stack.size - 1) }
    /** Перехват кнопок пульта экраном плеера (см. PlayerScreen). */
    var keyHook: ((android.view.KeyEvent) -> Boolean)? = null
    var previewRect by mutableStateOf(Rect.Zero)
    /** Открыта ли панель каналов поверх видео. */
    var panelOpen by mutableStateOf(false)
    /** Открыть настройки сразу на разделе камер. */
    var settingsCam = false
    /** Открыть настройки сразу на разделе обновлений. */
    var settingsUpd = false
    /** Кнопку нажали на пульте в телефоне: «Назад» на главном экране тогда не закрывает плеер. */
    var remoteKey = false
    /** «Подключить пульт»: открыть раздел пульта и сразу показать QR-код. */
    var settingsRemote = false
    var remoteQrNow = false
    fun openRemote() { if (!remoteOn) setRemote(true); settingsRemote = true; remoteQrNow = true; go(Screen.Settings) }
    val upd = Updater(ctx, scope, prefs) { say(it) }
    var toast by mutableStateOf<String?>(null); private set
    fun say(t: String) { toast = t; scope.launch { delay(4000); if (toast == t) toast = null } }

    // ---------- данные ----------
    var sources by mutableStateOf(readSources()); private set
    var activeId by mutableStateOf(prefs.getString("active", null)); private set
    var channels by mutableStateOf<List<Channel>>(emptyList()); private set
    var ready by mutableStateOf(false); private set
    var favorites by mutableStateOf(readList("fav")); private set
    var recent by mutableStateOf(readList("recent")); private set
    var groupKey by mutableStateOf(prefs.getString("group", Group.ALL)!!)
    var nowMap by mutableStateOf<Map<String, Prog>>(emptyMap()); private set
    var nowSec by mutableLongStateOf(System.currentTimeMillis() / 1000); private set
    var epgStatus by mutableStateOf<(() -> String)?>(null); private set
    var epgVersion by mutableLongStateOf(0); private set
    private var epgUrls: List<String> = emptyList()
    private var epgJob: Job? = null

    private val adult = Regex("взросл|доросл|18\\+|\\bxxx\\b|adult|эроти|еротик", RegexOption.IGNORE_CASE)
    val visible by derivedStateOf { if (settings.hideAdult) channels.filterNot { adult.containsMatchIn(it.group) } else channels }
    private val byId by derivedStateOf { visible.associateBy { it.id } }
    val groups by derivedStateOf {
        val g = visible.groupBy { it.group }.map { Group(it.key, it.value) }
        listOf(Group(Group.FAV, favorites.mapNotNull { byId[it] }), Group(Group.HIST, recent.mapNotNull { byId[it] }), Group(Group.ALL, visible)) + g
    }
    val group: Group get() = groups.firstOrNull { it.key == groupKey } ?: groups[2]
    fun selectGroup(k: String) { groupKey = k; prefs.edit().putString("group", k).apply() }
    fun channel(id: String?) = id?.let { byId[it] }
    fun nowOn(ch: Channel): Prog? { epgVersion; return epg.idOf(ch)?.let { nowMap[it] }?.takeIf { it.stop > nowSec } }
    fun logo(ch: Channel): String? { epgVersion; return epg.logoOf(ch) }

    init {
        lang = Lang.entries.firstOrNull { it.code == prefs.getString("lang", null) }
            ?: Lang.EN   // first launch is always English
        scope.launch {
            withContext(Dispatchers.IO) { epg.openExisting() }
            epgVersion++
            openActive(first = true)
            ready = true
            upd.auto(settings.updFreq, cold = true)
        }
        scope.launch { while (true) { refreshNow(); delay(30_000) } }
        scope.launch { while (true) { checkIdle(); delay(1000) } }
    }

    private suspend fun refreshNow() {
        nowSec = System.currentTimeMillis() / 1000
        nowMap = withContext(Dispatchers.IO) { runCatching { epg.nowPlaying(nowSec) }.getOrDefault(emptyMap()) }
    }

    fun loadPrograms(ch: Channel) = scope.launch {
        val l = programs(ch)
        if (player.channel?.id == ch.id) player.programs = l
    }
    suspend fun programs(ch: Channel): List<Prog> = withContext(Dispatchers.IO) { runCatching { epg.programs(ch) }.getOrDefault(emptyList()) }

    // ---------- просмотр ----------
    fun play(ch: Channel, immediate: Boolean = true) { player.open(ch, immediate); remember(ch) }
    fun playArchive(ch: Channel, p: Prog) { playArchive(ch, p.start) }
    fun playArchive(ch: Channel, sec: Long) {
        scope.launch {
            val l = programs(ch)
            player.openArchive(ch, sec); player.programs = l
            remember(ch); go(Screen.Player)
        }
    }
    private fun remember(ch: Channel) {
        loadPrograms(ch)
        recent = (listOf(ch.id) + (recent - ch.id)).take(40); writeList("recent", recent)
    }
    fun step(d: Int) {
        val cur = player.channel ?: return
        val l = group.channels.takeIf { g -> g.any { it.id == cur.id } && groupKey != Group.HIST } ?: visible
        if (l.isEmpty()) return
        val i = l.indexOfFirst { it.id == cur.id }
        play(l[((if (i < 0) 0 else i + d) + l.size) % l.size], immediate = false)
    }
    fun byNumber(n: Int) { visible.firstOrNull { it.num == n }?.let { play(it) } }
    /** Кнопка «Возврат»: канал, который смотрели перед текущим. Повторное нажатие возвращает обратно. */
    fun previous() {
        val ch = channel(previousChannel(recent, player.channel?.id) { byId[it] != null }) ?: run { say(L.noPrevious()); return }
        play(ch)
    }
    fun toggleFav(ch: Channel) {
        favorites = if (ch.id in favorites) favorites - ch.id else favorites + ch.id
        writeList("fav", favorites)
    }

    // ---------- остановка при бездействии ----------
    private var lastTouch = SystemClock.elapsedRealtime()
    /** Сколько секунд осталось до остановки; null — предупреждение не показываем. */
    var idleLeft by mutableStateOf<Int?>(null); private set
    /** Любая кнопка, движение или щелчок мыши. Возвращает true, если нажатие только закрыло предупреждение. */
    fun touch(): Boolean { lastTouch = SystemClock.elapsedRealtime(); val w = idleLeft != null; idleLeft = null; return w }

    private fun checkIdle() {
        val s = settings
        if (!s.idleOn || player.channel == null) { idleLeft = null; return }
        val left = s.idleMin * 60 - ((SystemClock.elapsedRealtime() - lastTouch) / 1000).toInt()
        when {
            left <= 0 -> {
                idleLeft = null
                player.stop(); epgJob?.cancel()
                home(); panelOpen = settings.layout == HomeLayout.VIDEO
                say(L.idleStopped())
            }
            left <= 60 -> idleLeft = left
            else -> idleLeft = null
        }
    }

    // Последний канал включаем только при открытом экране: при включении приставки приложение будят в фоне, и звук шёл бы без картинки.
    private var uiShown = false
    private var startPending = false
    private fun startLast() { if (settings.startLast || settings.layout == HomeLayout.VIDEO) channel(recent.firstOrNull())?.let { play(it) } }
    fun uiStarted() { uiShown = true; if (startPending) { startPending = false; startLast() }; if (ready) upd.auto(settings.updFreq, cold = false) }
    fun uiStopped() { uiShown = false }

    /** Громкость приставки: шаг вверх или вниз, с короткой подсказкой на экране. */
    fun volume(dir: Int) {
        val am = ctx.getSystemService(android.content.Context.AUDIO_SERVICE) as android.media.AudioManager
        val st = android.media.AudioManager.STREAM_MUSIC
        val max = am.getStreamMaxVolume(st).coerceAtLeast(1)
        val stepV = (max / 20).coerceAtLeast(1)
        runCatching { am.setStreamVolume(st, (am.getStreamVolume(st) + dir * stepV).coerceIn(0, max), 0) }
        say("${L.volume()}: ${am.getStreamVolume(st) * 100 / max}%")
    }

    // ---------- плейлисты ----------
    private fun fileOf(id: String) = File(ctx.filesDir, "pl_$id.m3u")

    private suspend fun openActive(first: Boolean = false) {
        val s = sources.firstOrNull { it.id == activeId } ?: sources.firstOrNull()
        if (s == null) { channels = emptyList(); return }
        if (activeId != s.id) { activeId = s.id; prefs.edit().putString("active", s.id).apply() }
        val pl = withContext(Dispatchers.Default) { runCatching { M3u.parse(fileOf(s.id).readText()) }.getOrNull() }
        channels = pl?.channels ?: emptyList()
        epgUrls = pl?.epgUrls ?: emptyList()
        refreshNow()
        if (first) {
            if (uiShown) startLast() else startPending = true
            // ссылку провайдера обновляем раз в сутки, в фоне
            if (s.url.isNotEmpty() && System.currentTimeMillis() - s.updatedAt > 24 * 3600_000L) scope.launch { runCatching { refresh(s) } }
        }
        updateEpg(force = false)
    }

    fun openSource(s: Source) { scope.launch { player.stop(); activeId = s.id; prefs.edit().putString("active", s.id).apply(); selectGroup(Group.ALL); openActive(); home() } }

    /** Возвращает текст ошибки или null. */
    suspend fun addLink(link: String, name: String, type: SourceType = SourceType.LINK): String? = guard {
        val text = withContext(Dispatchers.IO) { Links.load(link) }
        val host = runCatching { java.net.URL(Links.candidates(link).first()).host }.getOrDefault("IPTV")
        addText(text, name.ifBlank { host }, type, link.trim())
    }
    suspend fun addFile(f: File): String? = guard {
        val text = withContext(Dispatchers.IO) { Links.decode(f.inputStream().use { Links.readAll(it) }) }
        addText(text, f.nameWithoutExtension, SourceType.FILE, "")
    }
    /** Файл из системного выбора файлов (Android 11+ не даёт читать флешку напрямую). */
    suspend fun addUri(u: android.net.Uri): String? = guard {
        val (name, bytes) = withContext(Dispatchers.IO) {
            val r = ctx.contentResolver
            val n = runCatching { r.query(u, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null } }.getOrNull() ?: "IPTV"
            n to ((r.openInputStream(u) ?: throw LinkError(LinkError.Kind.EMPTY)).use { Links.readAll(it) })
        }
        addText(withContext(Dispatchers.IO) { Links.decode(bytes) }, name.substringBeforeLast('.').ifBlank { "IPTV" }, SourceType.FILE, "")
    }
    suspend fun addBytes(name: String, b: ByteArray): String? = guard {
        addText(withContext(Dispatchers.IO) { Links.decode(Links.readAll(b.inputStream())) }, name.substringBeforeLast('.').ifBlank { "IPTV" }, SourceType.PHONE, "")
    }

    private suspend fun guard(block: suspend () -> Unit): String? = try { block(); null } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Throwable) { explain(e) }
    private fun explain(e: Throwable): String = if (e is LinkError) when (e.kind) {
        LinkError.Kind.BAD_LINK -> L.errLink()
        LinkError.Kind.NOT_PLAYLIST -> L.errNot()
        LinkError.Kind.HTTP -> "${L.errHttp()} (${e.detail})"
        LinkError.Kind.EMPTY -> L.errEmpty()
        LinkError.Kind.TOO_BIG -> L.errBig()
    } else L.errNet()

    private suspend fun addText(text: String, name: String, type: SourceType, url: String) {
        val n = withContext(Dispatchers.Default) { M3u.parse(text).channels.size }
        if (n == 0) throw LinkError(if (M3u.looksLikePlaylist(text)) LinkError.Kind.EMPTY else LinkError.Kind.NOT_PLAYLIST)
        val id = System.currentTimeMillis().toString(36)
        withContext(Dispatchers.IO) { fileOf(id).writeText(text) }
        sources = sources + Source(id, name.take(60), type, url, System.currentTimeMillis(), n); writeSources()
        player.stop()
        activeId = id; prefs.edit().putString("active", id).apply()
        selectGroup(Group.ALL)
        openActive()
        home()
        say("$name: $n ${L.channelsN()}")
    }

    private suspend fun refresh(s: Source) {
        val text = withContext(Dispatchers.IO) { Links.load(s.url) }
        val n = withContext(Dispatchers.Default) { M3u.parse(text).channels.size }
        if (n == 0) throw LinkError(LinkError.Kind.EMPTY)
        withContext(Dispatchers.IO) { fileOf(s.id).writeText(text) }
        sources = sources.map { if (it.id == s.id) it.copy(updatedAt = System.currentTimeMillis(), count = n) else it }; writeSources()
        if (s.id == activeId) openActive()
    }
    fun refreshSource(s: Source) = scope.launch { say(L.loading()); say(guard { refresh(s) } ?: "${s.name}: ${sources.first { it.id == s.id }.count} ${L.channelsN()}") }

    fun deleteSource(s: Source) {
        fileOf(s.id).delete()
        sources = sources.filter { it.id != s.id }; writeSources()
        if (activeId == s.id) { player.stop(); activeId = null; prefs.edit().remove("active").apply(); scope.launch { openActive() } }
    }

    // ---------- программа передач ----------
    fun updateEpg(force: Boolean) {
        val urls = settings.epgUrl.trim().takeIf { it.isNotEmpty() }?.let { Links.candidates(it).take(1) } ?: epgUrls
        if (channels.isEmpty()) return
        if (urls.isEmpty()) { epgStatus = { L.epgNone() }; return }
        val tag = urls.joinToString() + "|" + activeId
        val age = System.currentTimeMillis() - prefs.getLong("epgAt", 0)
        if (!force && epg.isOpen && prefs.getString("epgTag", "") == tag && age < 12 * 3600_000L) { val n = prefs.getInt("epgN", 0); epgStatus = { "${L.epgReady()}: $n" }; return }
        val old = epgJob
        val list = channels
        epgJob = scope.launch {
            old?.cancel(); old?.join()
            epgStatus = { L.epgDown() + "…" }
            try {
                val job = coroutineContext[Job]!!
                val n = withContext(Dispatchers.IO) {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND)
                    try {
                        epg.update(urls, list) { stage, pc ->
                            if (!job.isActive) throw kotlinx.coroutines.CancellationException()
                            epgStatus = { if (stage == 1) "${L.epgDown()}: $pc%" else "${L.epgParse()}: $pc%" }
                        }
                    } finally { android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_DEFAULT) }
                }
                prefs.edit().putLong("epgAt", System.currentTimeMillis()).putString("epgTag", tag).putInt("epgN", n).apply()
                epgStatus = { "${L.epgReady()}: $n" }
                epgVersion++; refreshNow()
                player.channel?.let { loadPrograms(it) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                epgStatus = null; throw e
            } catch (e: Throwable) { epgStatus = { L.epgFail() } }
        }
    }

    // ---------- пульт на телефоне (1.4.0) ----------
    fun prefGet(k: String): String? = prefs.getString(k, null)
    fun prefPut(k: String, v: String) = prefs.edit().putString(k, v).apply()
    /** «Управление с телефона»: выключено по умолчанию. */
    var remoteOn by mutableStateOf(prefs.getBoolean("remoteOn", false)); private set
    /** Мост пульта; ставит платформа при запуске. */
    var remote: dev.tv.app.remote.RemoteBridge? = null
    fun setRemote(on: Boolean) { remoteOn = on; prefs.edit().putBoolean("remoteOn", on).apply(); remote?.apply(on) }

    // ---------- хранение ----------
    fun setLanguage(l: Lang) { lang = l; prefs.edit().putString("lang", l.code).apply() }

    fun update(f: (Settings) -> Settings) {
        val old = settings; val s = f(old); settings = s
        if (old.layout != s.layout) panelOpen = false
        // ключ autoUpdate пишем и дальше: после отката на v1.2 автопроверка останется включённой или выключенной, как была
        prefs.edit().putString("layout", s.layout.name).putInt("accent", s.accent).putBoolean("startLast", s.startLast).putBoolean("hideAdult", s.hideAdult)
            .putString("engine", s.engine.name).putInt("buffer", s.bufferSec).putString("audioLang", s.audioLang).putString("aspect", s.aspect.name)
            .putInt("seek", s.seekStep).putString("epgUrl", s.epgUrl).putBoolean("idleOn", s.idleOn).putInt("idleMin", s.idleMin).putBoolean("autoStart", s.autoStart).putString("autoScreen", s.autoScreen.name).putBoolean("pcmOut", s.pcm).putBoolean("softVideo", s.softVideo).putInt("gridCols", s.gridCols).putBoolean("level", s.level).putString("updFreq", s.updFreq.name).putBoolean("autoUpdate", s.updFreq != UpdFreq.OFF).putInt("menuSize", s.menuSize).putInt("panelAlpha", s.panelAlpha).putBoolean("camOn", s.camOn).apply()
        if (old.engine != s.engine || old.bufferSec != s.bufferSec || old.audioLang != s.audioLang || old.pcm != s.pcm || old.softVideo != s.softVideo || old.level != s.level) player.rebuild()
        if (old.aspect != s.aspect) player.applyAspect()
        if (old.epgUrl != s.epgUrl) updateEpg(force = true)
    }

    private fun readSettings() = loadSettings(prefs)

    private fun readList(k: String): List<String> = runCatching { JSONArray(prefs.getString(k, "[]")).let { a -> List(a.length()) { a.getString(it) } } }.getOrDefault(emptyList())
    private fun writeList(k: String, l: List<String>) = prefs.edit().putString(k, JSONArray(l).toString()).apply()

    private fun readSources(): List<Source> = runCatching {
        val a = JSONArray(prefs.getString("sources", "[]"))
        List(a.length()) { i -> a.getJSONObject(i).run { Source(getString("id"), getString("name"), SourceType.valueOf(getString("type")), optString("url"), optLong("at"), optInt("n")) } }
    }.getOrDefault(emptyList())
    private fun writeSources() = prefs.edit().putString("sources", JSONArray(sources.map {
        JSONObject().put("id", it.id).put("name", it.name).put("type", it.type.name).put("url", it.url).put("at", it.updatedAt).put("n", it.count)
    }).toString()).apply()
}
