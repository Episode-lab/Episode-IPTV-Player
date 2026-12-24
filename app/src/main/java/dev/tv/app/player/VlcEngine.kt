// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.player

import android.content.Context
import android.net.Uri
import android.view.View
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.interfaces.IMedia
import org.videolan.libvlc.util.VLCVideoLayout
import dev.tv.app.data.Links

/** Запасной движок: берёт то, что не умеет Media3 (UDP/RTP, RTMP, RTSP, редкие кодеки). */
class VlcEngine(ctx: Context, private val bufferSec: Int, private val soft: Boolean, level: Boolean, private val audioLang: String, private val out: EngineListener) : Engine {
    override val title = "VLC"
    private val layout = VLCVideoLayout(ctx)
    override val view: View get() = layout
    private val vlc = LibVLC(ctx, arrayListOf("--http-reconnect", "--audio-time-stretch", "--no-stats").apply { if (level) { add("--audio-filter=normvol"); add("--norm-buff-size=20"); add("--norm-max-level=2.0") } })
    private val player = MediaPlayer(vlc)
    private var attached = false
    private var announced = false
    private var stopping = false
    private var released = false
    // остановка и смена потока в VLC ждут сеть и могут длиться секундами: делаем это не в главном потоке, иначе приложение «виснет»
    private val work = java.util.concurrent.Executors.newSingleThreadExecutor()

    init {
        player.setEventListener { e ->
            if (!released && !stopping) when (e.type) {
                MediaPlayer.Event.Buffering -> if (e.buffering < 100f) { if (announced) { announced = false; out.onBuffering() } } else if (player.isPlaying) ready()
                MediaPlayer.Event.Playing, MediaPlayer.Event.TimeChanged -> ready()
                MediaPlayer.Event.EndReached -> out.onEnded()
                MediaPlayer.Event.EncounteredError -> out.onError(PlayError(text = "VLC"))
                MediaPlayer.Event.ESAdded, MediaPlayer.Event.ESSelected -> out.onTracks()
            }
        }
    }

    private fun ready() { if (!announced) { announced = true; out.onPlaying() } }

    override fun play(url: String, userAgent: String?, referrer: String?, fromStart: Boolean) {
        stopping = false; announced = false
        if (!attached) { player.attachViews(layout, null, true, false); attached = true }
        val m = Media(vlc, Uri.parse(url))
        m.setHWDecoderEnabled(!soft, false)
        m.addOption(":network-caching=${(bufferSec * 1000).coerceIn(1500, 20_000)}")
        m.addOption(":http-user-agent=${userAgent ?: Links.UA}")
        if (referrer != null) m.addOption(":http-referrer=$referrer")
        if (audioLang.isNotEmpty()) m.addOption(":audio-language=$audioLang")
        out.onBuffering()
        work.execute { if (!released) runCatching { player.media = m; m.release(); player.play() } }
    }

    override fun setPaused(p: Boolean) { if (p) player.pause() else player.play() }
    override fun stop() { stopping = true; work.execute { if (!released) runCatching { player.stop() } } }
    override fun release() {
        released = true; player.setEventListener(null)
        if (attached) runCatching { player.detachViews() }
        work.execute { runCatching { player.stop(); player.release(); vlc.release() } }
        work.shutdown()
    }
    override val position get() = player.time.coerceAtLeast(0)
    override val duration get() = if (player.isSeekable) player.length.coerceAtLeast(0) else 0
    override fun seekTo(ms: Long) { player.time = ms }
    override fun seekInLive(delta: Long) = 0L

    override fun tracks(kind: TrackKind): List<Track> {
        val (list, cur) = when (kind) {
            TrackKind.AUDIO -> player.audioTracks to player.audioTrack
            TrackKind.TEXT -> player.spuTracks to player.spuTrack
            TrackKind.VIDEO -> return emptyList()
        }
        return list.orEmpty().filter { it.id >= 0 }.map { Track("${it.id}", it.name, it.id == cur) }
    }

    override fun select(kind: TrackKind, id: String?) {
        when (kind) {
            TrackKind.AUDIO -> id?.let { player.audioTrack = it.toInt() }
            TrackKind.TEXT -> player.spuTrack = id?.toInt() ?: -1
            TrackKind.VIDEO -> {}
        }
    }

    override fun setAspect(a: Aspect) {
        player.videoScale = when (a) {
            Aspect.FIT -> MediaPlayer.ScaleType.SURFACE_BEST_FIT
            Aspect.FILL -> MediaPlayer.ScaleType.SURFACE_FILL
            Aspect.ZOOM -> MediaPlayer.ScaleType.SURFACE_FIT_SCREEN
            Aspect.R16_9 -> MediaPlayer.ScaleType.SURFACE_16_9
            Aspect.R4_3 -> MediaPlayer.ScaleType.SURFACE_4_3
        }
    }

    override fun video() = player.currentVideoTrack?.takeIf { it.height > 0 }?.let { VideoMode(it.width, it.height, if (it.frameRateDen > 0) it.frameRateNum.toFloat() / it.frameRateDen else 0f) }

    override fun info(): String {
        val t: IMedia.VideoTrack = player.currentVideoTrack ?: return ""
        return listOfNotNull(if (t.height > 0) "${t.width}×${t.height}" else null, t.codec).joinToString(" · ")
    }
}
