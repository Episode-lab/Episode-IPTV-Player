// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.player

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.widget.FrameLayout
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.tv.app.data.Catchup
import dev.tv.app.data.Channel
import dev.tv.app.data.Epg
import dev.tv.app.data.Prog
import dev.tv.app.Dlog
import dev.tv.app.ui.L

enum class EngineMode { AUTO, EXO, VLC }

/**
 * Управляет просмотром: эфир, архив, пауза, перемотка, выбор движка.
 * Главная величина — lag: насколько картинка отстаёт от настоящего времени.
 * cfg — настройки просмотра для канала: формат картинки бывает своим у канала.
 */
class PlayerController(private val ctx: Context, private val cfg: (Channel?) -> Config) {
    class Config(val engine: EngineMode, val bufferSec: Int, val audioLang: String, val aspect: Aspect, val pcm: Boolean = false, val softVideo: Boolean = false, val level: Boolean = true)

    var channel by mutableStateOf<Channel?>(null); private set
    var paused by mutableStateOf(false); private set
    var buffering by mutableStateOf(false); private set
    var archive by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null); private set
    /** Время картинки, мс Unix. */
    var contentMs by mutableLongStateOf(System.currentTimeMillis()); private set
    var vodPos by mutableLongStateOf(0); private set
    var vodDur by mutableLongStateOf(0); private set
    var pendingSeek by mutableLongStateOf(0); private set
    var info by mutableStateOf(""); private set
    /** Размер и частота последнего видео; при переключении каналов не сбрасываем, чтобы экран не мигал лишний раз. */
    var video by mutableStateOf<VideoMode?>(null); private set
    var engineName by mutableStateOf(""); private set
    var tracksVersion by mutableIntStateOf(0); private set
    var programs by mutableStateOf<List<Prog>>(emptyList())

    val container = FrameLayout(ctx)
    private val main = Handler(Looper.getMainLooper())
    private var engine: Engine? = null
    private var lag = 0L
    private var started = false
    private var startAt = 0L
    private var retries = 0
    private var pausedAt = 0L
    private val needVlc = HashSet<String>()
    private var lastTick = SystemClock.elapsedRealtime()

    val isVod get() = vodDur > 0 && !archive && channel?.archiveDays == 0
    val atLive get() = !archive && lag < 45_000
    val program: Prog? get() = programs.getOrNull(Epg.indexAt(programs, contentMs / 1000))

    private val ticker = object : Runnable {
        override fun run() {
            val t = SystemClock.elapsedRealtime(); val dt = t - lastTick; lastTick = t
            if (channel != null) {
                if (!started && buffering && engine is ExoEngine && cfg(channel).engine == EngineMode.AUTO && t - startAt > 15_000) { Dlog.i("no start in 15 s, switching to VLC ch=${channel?.num}"); needVlc += channel!!.id; again() }
                if (started && (paused || buffering)) lag += dt
                contentMs = System.currentTimeMillis() - lag
                engine?.let { vodPos = it.position; vodDur = it.duration; if (started) { info = it.info(); it.video()?.let { v -> video = v } } }
            }
            main.postDelayed(this, 500)
        }
    }
    init { main.post(ticker) }

    // ---------- команды ----------

    fun open(ch: Channel, immediate: Boolean = true) {
        main.removeCallbacksAndMessages(TOKEN)
        if (channel?.id != ch.id) programs = emptyList()
        channel = ch; retries = 0
        if (immediate) goLive() else { engine?.setPaused(true); started = false; buffering = true; message = null; info = ""; post(350) { goLive() } }
    }

    fun openArchive(ch: Channel, startSec: Long) {
        if (channel?.id != ch.id) programs = emptyList()
        channel = ch; retries = 0
        playArchive(startSec)
    }

    fun goLive() {
        val ch = channel ?: return
        archive = false; lag = 0
        start(ch.url)
    }

    private fun playArchive(sec: Long) {
        val ch = channel ?: return
        val now = System.currentTimeMillis() / 1000
        if (!canArchive(ch, sec)) { flash(L.noArchive()); return }
        // записи ближе минуты к эфиру у сервера ещё нет
        val from = minOf(sec, now - MIN_LAG)
        val p = programs.getOrNull(Epg.indexAt(programs, from))
        // короткую передачу догружаем с запасом, чтобы просмотр не обрывался на её конце
        val to = minOf(now, maxOf(p?.stop ?: 0, from + 4 * 3600))
        archive = true; lag = (now - from) * 1000; contentMs = from * 1000
        start(Catchup.url(ch, from, to, now))
    }

    fun togglePause() {
        val ch = channel ?: return
        val e = engine ?: return
        if (!paused) { paused = true; pausedAt = SystemClock.elapsedRealtime(); e.setPaused(true); return }
        paused = false
        val long = SystemClock.elapsedRealtime() - pausedAt > 20_000
        // после долгой паузы место в эфире уже ушло: продолжаем с него же через архив
        if (long && !isVod && canArchive(ch, contentMs / 1000)) playArchive(contentMs / 1000) else e.setPaused(false)
    }

    /** Перемотка: быстрые нажатия складываются. */
    fun seekBy(ms: Long) {
        if (channel == null) return
        pendingSeek += ms
        main.removeCallbacksAndMessages(SEEK)
        main.postAtTime({ val d = pendingSeek; pendingSeek = 0; applySeek(d) }, SEEK, SystemClock.uptimeMillis() + 700)
    }

    fun seekToContent(ms: Long) { pendingSeek = 0; applySeek(ms - contentMs) }
    fun seekVod(ms: Long) { engine?.seekTo(ms); vodPos = ms }

    private fun applySeek(d: Long) {
        val ch = channel ?: return
        val e = engine ?: return
        if (isVod) { e.seekTo((e.position + d).coerceIn(0, vodDur)); return }
        val target = contentMs + d
        val now = System.currentTimeMillis()
        when {
            // с эфира назад меньше чем на минуту: такой записи у сервера ещё нет — берём самую свежую
            d < 0 && atLive && target >= now - MIN_LAG * 1000 && canArchive(ch, target / 1000) -> playArchive(now / 1000 - MIN_LAG)
            d >= 0 && target >= now - MIN_LAG * 1000 -> if (!atLive || d > 0 && lag > 5000 || paused) goLive()
            canArchive(ch, target / 1000) -> playArchive(target / 1000)
            else -> {
                val moved = e.seekInLive(d)
                if (moved == 0L) flash(L.noArchive()) else { lag = (lag - moved).coerceAtLeast(0); if (paused) { paused = false; e.setPaused(false) } }
            }
        }
    }

    fun canArchive(ch: Channel, sec: Long) = ch.archiveDays > 0 && sec >= System.currentTimeMillis() / 1000 - ch.archiveDays * 86400L

    /** Полностью прекращает просмотр и закрывает соединение с сервером. */
    fun stop() {
        main.removeCallbacksAndMessages(TOKEN); main.removeCallbacksAndMessages(SEEK)
        engine?.stop()
        channel = null; paused = false; buffering = false; archive = false; message = null; started = false; pendingSeek = 0; info = ""; programs = emptyList(); vodDur = 0; video = null
    }

    private var resume: (() -> Unit)? = null
    /** Приложение свернули: освобождаем видеодекодер, но помним, что смотрели. */
    fun suspend() {
        val ch = channel ?: return
        val wasArchive = archive; val at = contentMs / 1000; val wasVod = isVod; val pos = vodPos
        main.removeCallbacksAndMessages(TOKEN)
        engine?.release(); engine = null; container.removeAllViews(); started = false
        resume = { channel = ch; if (wasArchive) playArchive(at) else goLive(); if (wasVod) pendingVod = pos }
    }
    fun wake() { resume?.invoke(); resume = null }
    private var pendingVod = 0L

    // ---------- движок ----------

    fun tracks(k: TrackKind) = engine?.tracks(k) ?: emptyList()
    fun select(k: TrackKind, id: String?) { engine?.select(k, id); post(400) { tracksVersion++ } }
    fun applyAspect() { engine?.setAspect(cfg(channel).aspect) }
    /** Сменили движок или буфер в настройках — пересоздаём и продолжаем. */
    fun rebuild() {
        engine?.release(); engine = null; container.removeAllViews(); needVlc.clear()
        if (channel != null) { if (archive) playArchive(contentMs / 1000) else goLive() }
    }

    private fun wantVlc(url: String): Boolean = when (cfg(channel).engine) {
        EngineMode.EXO -> false
        EngineMode.VLC -> true
        EngineMode.AUTO -> url.substringBefore("://").lowercase() !in setOf("http", "https", "file", "content") || channel?.id in needVlc
    }

    private fun start(url: String) {
        main.removeCallbacksAndMessages(TOKEN)
        val ch = channel ?: return
        val vlc = wantVlc(url)
        val c = cfg(channel)
        if (engine == null || (engine is VlcEngine) != vlc) {
            engine?.release(); container.removeAllViews()
            engine = if (vlc) VlcEngine(ctx, c.bufferSec, c.softVideo, c.level, c.audioLang, listener()) else ExoEngine(ctx, c.bufferSec, c.audioLang, c.pcm, c.softVideo, c.level, listener())
            container.addView(engine!!.view, FrameLayout.LayoutParams(-1, -1))
        }
        startAt = SystemClock.elapsedRealtime(); stallAt = 0
        Dlog.i("start ch=${ch.num} '${ch.name}' ${if (archive) "archive lag=${lag / 1000}s" else "live"} engine=${if (vlc) "VLC" else "Media3"}")
        paused = false; started = false; buffering = true; message = null; info = ""; vodDur = 0; vodPos = 0
        engineName = engine!!.title
        engine!!.setAspect(c.aspect)
        engine!!.play(url.trim(), ch.userAgent, ch.referrer, archive)
    }

    private fun listener(): EngineListener = object : EngineListener {
        private fun mine(block: () -> Unit) { if (channel != null) block() }
        override fun onBuffering() = mine { if (!buffering && started) { stallAt = SystemClock.elapsedRealtime(); Dlog.i("stall ch=${channel?.num} lag=${lag / 1000}s") }; buffering = true }
        override fun onPlaying() = mine {
            if (stallAt > 0) { Dlog.i("resume ch=${channel?.num} after ${SystemClock.elapsedRealtime() - stallAt} ms"); stallAt = 0 }
            else if (!started) Dlog.i("playing ch=${channel?.num} ${engineName} start=${SystemClock.elapsedRealtime() - startAt} ms ${engine?.info()}")
            buffering = false; started = true; retries = 0; message = null
            info = engine?.info() ?: ""; engine?.video()?.let { video = it }; tracksVersion++
            if (pendingVod > 0) { engine?.seekTo(pendingVod); pendingVod = 0 }
        }
        override fun onTracks() = mine { info = engine?.info() ?: ""; engine?.video()?.let { video = it }; tracksVersion++ }
        override fun onEnded() = mine {
            if (isVod) { paused = true; return@mine }
            retry()
        }
        override fun onError(e: PlayError) = mine {
            val ch = channel!!
            Dlog.i("error ch=${ch.num} http=${e.http} behind=${e.behindLive} unsupported=${e.unsupported} soft=${e.soft} ${e.text} retries=$retries")
            when {
                e.behindLive -> if (archive) playArchive(contentMs / 1000) else goLive()
                // отказ (401/403/405/429…) часто значит, что сервер ещё не закрыл прошлое соединение: ждём и спрашиваем снова
                e.http in 400..499 && e.http != 404 && retries < 3 -> { engine?.stop(); retries++; val r = retries; buffering = true; post(1500L * r) { again(); retries = r } }
                e.http in 400..499 || e.http in 500..599 && retries >= 1 -> fail(if (archive) L.archiveFail() + " (${e.http})" else L.channelFail() + " (${e.http})")
                // Media3 не понял формат — передаём VLC
                e.unsupported && cfg(channel).engine == EngineMode.AUTO && ch.id !in needVlc -> { needVlc += ch.id; post(50) { again() } }
                e.soft -> onTracks()
                else -> retry()
            }
        }
    }

    private fun again() { if (archive) playArchive(contentMs / 1000) else goLive() }

    private fun retry() {
        if (retries >= 3) { fail(L.noAnswer()); return }
        retries++
        val r = retries
        buffering = true
        post(1200L * r) { again(); retries = r }
    }

    private var stallAt = 0L
    private fun fail(text: String) { Dlog.i("fail ch=${channel?.num}: $text"); buffering = false; message = text; engine?.stop(); started = false }

    private fun flash(text: String) { message = text; post(2500) { if (message == text) message = null } }
    private fun post(ms: Long, f: () -> Unit) = main.postAtTime(f, TOKEN, SystemClock.uptimeMillis() + ms)

    companion object {
        private const val MIN_LAG = 60L
        private val TOKEN = Any()
        private val SEEK = Any()
    }
}
