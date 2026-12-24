// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.player

import dev.tv.app.data.Links
import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer
import javax.swing.SwingUtilities

/** libVLC shared by the channel player and the camera window: started once, it takes a second or two. */
object Vlc {
    // one library per volume-levelling choice: a camera window may still use the other one
    private val made = HashMap<Boolean, MediaPlayerFactory>()
    @Synchronized fun factory(level: Boolean): MediaPlayerFactory = made.getOrPut(level) {
        val args = arrayListOf("--no-video-title-show", "--http-reconnect", "--audio-time-stretch", "--no-stats", "--no-snapshot-preview", "--quiet", "--swscale-mode=0")
        if (level) { args += "--audio-filter=normvol"; args += "--norm-buff-size=20"; args += "--norm-max-level=2.0" }
        // EPISODE_VLC_LOG=1: full VLC log on stderr, for fault finding
        if (System.getenv("EPISODE_VLC_LOG") == "1") { args.remove("--quiet"); args += "-vv" }
        MediaPlayerFactory(args)
    }
    /** VLC version, for Settings. */
    val version: String by lazy { runCatching { factory(true).application().version().substringBefore(' ') }.getOrDefault("") }
    /** VLC library found on this computer. */
    val available: Boolean by lazy { runCatching { uk.co.caprica.vlcj.factory.discovery.NativeDiscovery().discover() }.getOrDefault(false) }
}

class VlcEngine(private val bufferSec: Int, private val soft: Boolean, level: Boolean, private val audioLang: String, private val out: EngineListener) : Engine {
    override val title = "VLC"
    override val frame = VideoFrame()
    private val player: EmbeddedMediaPlayer = Vlc.factory(level).mediaPlayers().newEmbeddedMediaPlayer()
    private var announced = false
    @Volatile private var stopping = false
    @Volatile private var released = false
    // stop and switching streams wait for the network and can take seconds: not on the window thread
    private val work = java.util.concurrent.Executors.newSingleThreadExecutor()
    private fun ui(f: () -> Unit) = SwingUtilities.invokeLater { if (!released && !stopping) f() }

    init {
        player.videoSurface().set(Vlc.factory(level).videoSurfaces().newVideoSurface(frame.format, frame.render, true))
        player.events().addMediaPlayerEventListener(object : MediaPlayerEventAdapter() {
            override fun buffering(mediaPlayer: MediaPlayer, newCache: Float) = ui { if (newCache < 100f) { if (announced) { announced = false; out.onBuffering() } } else if (player.status().isPlaying) ready() }
            override fun playing(mediaPlayer: MediaPlayer) = ui { ready() }
            override fun timeChanged(mediaPlayer: MediaPlayer, newTime: Long) = ui { ready() }
            override fun finished(mediaPlayer: MediaPlayer) = ui { out.onEnded() }
            override fun error(mediaPlayer: MediaPlayer) = ui { out.onError(PlayError(text = "VLC")) }
            override fun elementaryStreamAdded(mediaPlayer: MediaPlayer, type: uk.co.caprica.vlcj.media.TrackType, id: Int) = ui { out.onTracks() }
            override fun elementaryStreamSelected(mediaPlayer: MediaPlayer, type: uk.co.caprica.vlcj.media.TrackType, id: Int) = ui { out.onTracks() }
        })
    }

    private fun ready() { if (!announced) { announced = true; out.onPlaying() } }

    override var volume: Int = 100
        set(v) { field = v.coerceIn(0, 150); work.execute { if (!released) runCatching { player.audio().setVolume(field) } } }

    override fun play(url: String, userAgent: String?, referrer: String?, fromStart: Boolean) {
        stopping = false; announced = false
        frame.clear()
        val opts = arrayListOf(":network-caching=${(bufferSec * 1000).coerceIn(1500, 20_000)}", ":http-user-agent=${userAgent ?: Links.UA}")
        if (referrer != null) opts += ":http-referrer=$referrer"
        // libVLC turns hardware decoding off for pictures drawn by the app. Windows copies them back fast (DXVA2, D3D11);
        // on Linux VA-API cannot copy back in VLC 3, and VDPAU over VA-API gave 7 pictures a second: software is faster there
        if (soft) { opts += ":codec=avcodec"; opts += ":avcodec-hw=none" } else if (dev.tv.app.Platform.windows) opts += ":avcodec-hw=any"
        if (audioLang.isNotEmpty()) opts += ":audio-language=$audioLang"
        out.onBuffering()
        val v = volume
        work.execute { if (!released) runCatching { player.media().play(url, *opts.toTypedArray()); player.audio().setVolume(v) } }
    }

    override fun setPaused(p: Boolean) { work.execute { if (!released) runCatching { player.controls().setPause(p) } } }
    override fun stop() { stopping = true; work.execute { if (!released) runCatching { player.controls().stop() } } }
    override fun release() {
        released = true
        work.execute { runCatching { player.controls().stop(); player.release() } }
        work.shutdown()
    }
    override val position get() = runCatching { player.status().time() }.getOrDefault(0).coerceAtLeast(0)
    override val duration get() = runCatching { if (player.status().isSeekable) player.status().length() else 0 }.getOrDefault(0).coerceAtLeast(0)
    override fun seekTo(ms: Long) { work.execute { if (!released) runCatching { player.controls().setTime(ms) } } }
    override fun seekInLive(delta: Long) = 0L

    override fun tracks(kind: TrackKind): List<Track> = runCatching {
        val (list, cur) = when (kind) {
            TrackKind.AUDIO -> player.audio().trackDescriptions() to player.audio().track()
            TrackKind.TEXT -> player.subpictures().trackDescriptions() to player.subpictures().track()
            TrackKind.VIDEO -> return emptyList()
        }
        list.orEmpty().filter { it.id() >= 0 }.map { Track("${it.id()}", it.description(), it.id() == cur) }
    }.getOrDefault(emptyList())

    override fun select(kind: TrackKind, id: String?) {
        work.execute {
            if (!released) runCatching {
                when (kind) {
                    TrackKind.AUDIO -> id?.let { player.audio().setTrack(it.toInt()) }
                    TrackKind.TEXT -> player.subpictures().setTrack(id?.toInt() ?: -1)
                    TrackKind.VIDEO -> {}
                }
            }
        }
    }

    override fun setAspect(a: Aspect) { frame.aspect = a }

    private fun track() = runCatching { player.media().info()?.videoTracks()?.let { l -> l.firstOrNull { it.width() == frame.source?.first } ?: l.firstOrNull { it.width() > 0 } } }.getOrNull()
    // size of the picture now playing: an HLS stream moves between qualities, the track list keeps the first one
    // the track with the same width gives the visible height (1080, not the coded 1088)
    private fun size(t: uk.co.caprica.vlcj.media.VideoTrackInfo?): Pair<Int, Int>? {
        val (w, h) = frame.source ?: return t?.let { it.width() to it.height() }
        val same = runCatching { player.media().info()?.videoTracks()?.firstOrNull { it.width() == w } }.getOrNull()
        return w to (same?.height()?.takeIf { it in 1..h } ?: h)
    }
    override fun video(): VideoMode? { val t = track(); val (w, h) = size(t) ?: return null
        return VideoMode(w, h, if (t != null && t.frameRateBase() > 0) t.frameRate().toFloat() / t.frameRateBase() else 0f) }
    override fun info(): String {
        val t = track(); val (w, h) = size(t) ?: return ""
        return listOfNotNull("$w×$h", t?.codecName()?.takeIf { it.isNotBlank() }?.uppercase()).joinToString(" · ")
    }
}
