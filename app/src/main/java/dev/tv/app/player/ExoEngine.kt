// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package dev.tv.app.player

import android.content.Context
import android.view.SurfaceView
import android.view.View
import android.widget.FrameLayout
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.text.CueGroup
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioCapabilities
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.hls.DefaultHlsExtractorFactory
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.SubtitleView
import dev.tv.app.data.Links
import java.util.Locale

class ExoEngine(ctx: Context, private val bufferSec: Int, audioLang: String, pcm: Boolean, soft: Boolean, level: Boolean, private val out: EngineListener) : Engine {
    override val title = "Media3"
    private val http = DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(true).setConnectTimeoutMs(15_000).setReadTimeoutMs(20_000)
    private val frame = AspectRatioFrameLayout(ctx)
    private val subs = SubtitleView(ctx).apply { setUserDefaultStyle(); setUserDefaultTextSize() }
    private var ratio = 16f / 9
    private var aspect = Aspect.FIT
    override val view: View = FrameLayout(ctx).apply {
        addView(frame, FrameLayout.LayoutParams(-1, -1, android.view.Gravity.CENTER))
    }
    private val data = DefaultDataSource.Factory(ctx, http)
    // у многих телеканалов нет IDR-кадров: без этого флага плеер ждёт их вечно и показывает чёрный экран
    private val hls = HlsMediaSource.Factory(data).setExtractorFactory(FieldMergeHlsFactory(FLAG_ALLOW_NON_IDR_KEYFRAMES))
    private val stock = java.io.File(ctx.filesDir, "stock").exists()
    private val steady = !java.io.File(ctx.filesDir, "nosteady").exists()
    private val player = if (stock) ExoPlayer.Builder(ctx).build() else ExoPlayer.Builder(ctx, object : DefaultRenderersFactory(ctx) {
        // «Стерео»: считаем, что телевизор понимает только обычный звук, — Dolby и DTS раскодирует сама приставка
        override fun buildAudioSink(context: Context, enableFloatOutput: Boolean, enableAudioTrackPlaybackParams: Boolean): AudioSink? =
            DefaultAudioSink.Builder(context).apply { if (pcm) setAudioCapabilities(AudioCapabilities.DEFAULT_AUDIO_CAPABILITIES); setAudioProcessors(listOfNotNull(if (pcm) DownmixProcessor() else null, if (level) LevelProcessor() else null).toTypedArray()) }
                .setEnableFloatOutput(enableFloatOutput).setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams).build().let { if (steady) SteadySink(it) else it }
        // «Обычный» звук: Dolby раскодирует сам плеер. Системный декодер приставки отдаёт Dolby на телевизор как есть, и громкость тогда не регулируется
        override fun buildAudioRenderers(context: Context, extensionRendererMode: Int, mediaCodecSelector: MediaCodecSelector, enableDecoderFallback: Boolean, audioSink: AudioSink,
                                         eventHandler: android.os.Handler, eventListener: androidx.media3.exoplayer.audio.AudioRendererEventListener, out: ArrayList<androidx.media3.exoplayer.Renderer>) =
            super.buildAudioRenderers(context, if (pcm) EXTENSION_RENDERER_MODE_PREFER else extensionRendererMode, mediaCodecSelector, enableDecoderFallback, audioSink, eventHandler, eventListener, out)
    }.setEnableDecoderFallback(true)
        .setMediaCodecSelector { mime, secure, tunneling -> MediaCodecSelector.DEFAULT.getDecoderInfos(mime, secure, tunneling).let { l -> if (soft && mime.startsWith("video/")) l.sortedBy { !it.softwareOnly } else l } }
        .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON))
        // большой буфер: дольше копим запас перед стартом и после обрыва, зато реже замираем
        .setLoadControl(DefaultLoadControl.Builder()
            .setBufferDurationsMs(bufferSec * 1000, maxOf(bufferSec * 1000 + 10_000, 30_000), if (bufferSec < 40) 2_500 else bufferSec * 150, (bufferSec * 150).coerceIn(3_000, 12_000))
            // память под запас: около 2,5 МБ на секунду (4K ~20 Мбит/с), но не больше четверти доступной — иначе сборщик мусора начинает тормозить экран
            .setTargetBufferBytes(((bufferSec + 10) * 2_500_000L).coerceIn(40L shl 20, Runtime.getRuntime().maxMemory() / 4).toInt())
            .setPrioritizeTimeOverSizeThresholds(false).build())
        .setMediaSourceFactory(DefaultMediaSourceFactory(data, FieldMergeExtractors(DefaultExtractorsFactory().setTsExtractorFlags(FLAG_ALLOW_NON_IDR_KEYFRAMES))))
        // не ускорять видео, чтобы «догнать» эфир после паузы
        .setLivePlaybackSpeedControl(DefaultLivePlaybackSpeedControl.Builder().setFallbackMinPlaybackSpeed(1f).setFallbackMaxPlaybackSpeed(1f).build())
        .build()

    init {
        // склейка полукадров выключена: декодер получает поток как есть, как в заводском плеере (файл merge включает её для проверки)
        FieldMergeSwitch.on = java.io.File(ctx.filesDir, "merge").exists()
        // у приставки один режим экрана: подсказки о частоте кадров ничего не дают, а их смена дёргает вывод видео
        if (!stock && java.io.File(ctx.filesDir, "froff").exists()) player.videoChangeFrameRateStrategy = C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_OFF
        val tunnel = java.io.File(ctx.filesDir, "tunnel").exists()
        if (tunnel) (player.trackSelector as? androidx.media3.exoplayer.trackselection.DefaultTrackSelector)?.let { it.setParameters(it.buildUponParameters().setTunnelingEnabled(true)) }
        dev.tv.app.Dlog.i("engine Media3 merge=${FieldMergeSwitch.on} pcm=$pcm soft=$soft buffer=$bufferSec level=$level tunnel=$tunnel stock=$stock steady=$steady")
        val surface = SurfaceView(ctx)
        frame.addView(surface, FrameLayout.LayoutParams(-1, -1))
        frame.addView(subs, FrameLayout.LayoutParams(-1, -1))
        player.setVideoSurfaceView(surface)
        if (audioLang.isNotEmpty()) player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().setPreferredAudioLanguage(audioLang).build()
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(s: Int) {
                when (s) {
                    Player.STATE_BUFFERING -> out.onBuffering()
                    Player.STATE_READY -> out.onPlaying()
                    Player.STATE_ENDED -> out.onEnded()
                    else -> {}
                }
            }
            override fun onVideoSizeChanged(v: VideoSize) {
                if (v.height > 0) { ratio = v.width * v.pixelWidthHeightRatio / v.height; setAspect(aspect); out.onTracks() }
            }
            override fun onCues(c: CueGroup) { subs.setCues(c.cues) }
            override fun onTracksChanged(t: Tracks) {
                val bad = listOf(C.TRACK_TYPE_VIDEO, C.TRACK_TYPE_AUDIO).any { t.containsType(it) && !t.isTypeSupported(it, true) }
                if (bad) out.onError(PlayError(unsupported = true, soft = true)) else out.onTracks()
            }
            override fun onPlayerError(e: PlaybackException) {
                dev.tv.app.Dlog.i("exo error ${e.errorCodeName} cause=${generateSequence(e.cause) { it.cause }.joinToString(" <- ") { it.javaClass.simpleName + ":" + (it.message ?: "").replace(Regex("https?://\\S+"), "URL").take(80) }}")
                val code = generateSequence(e.cause) { it.cause }.filterIsInstance<HttpDataSource.InvalidResponseCodeException>().firstOrNull()?.responseCode ?: 0
                val c = e.errorCode
                val network = c in 2000..2999 && c != PlaybackException.ERROR_CODE_IO_INVALID_HTTP_CONTENT_TYPE
                out.onError(PlayError(code, !network && c != PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW,
                    c == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW, text = e.errorCodeName))
            }
        })
    }

    override fun play(url: String, userAgent: String?, referrer: String?, fromStart: Boolean) {
        http.setUserAgent(userAgent ?: Links.UA)
        http.setDefaultRequestProperties(if (referrer != null) mapOf("Referer" to referrer) else emptyMap())
        val u = url.lowercase()
        val b = MediaItem.Builder().setUri(url)
            .setLiveConfiguration(MediaItem.LiveConfiguration.Builder().apply { if (bufferSec >= 40) setTargetOffsetMs((bufferSec + 10) * 1000L) }.setMinPlaybackSpeed(1f).setMaxPlaybackSpeed(1f).build())
        when {
            "m3u8" in u -> b.setMimeType(MimeTypes.APPLICATION_M3U8)
            ".mpd" in u -> b.setMimeType(MimeTypes.APPLICATION_MPD)
            ".ism" in u -> b.setMimeType(MimeTypes.APPLICATION_SS)
        }
        subs.setCues(null)
        // декодер приставки нельзя использовать повторно для другого канала: после этого он выводит кадры рывками. stop() освобождает его, и для нового канала создаётся свежий
        player.stop()
        if (stock) { player.setMediaItem(MediaItem.fromUri(url)); player.prepare(); player.playWhenReady = true; return }
        if ("m3u8" in u) player.setMediaSource(hls.createMediaSource(b.build())) else player.setMediaItem(b.build())
        // архив приходит как «живой» список: без этого плеер начал бы на полминуты позже выбранного места
        if (fromStart) player.seekTo(0)
        player.prepare(); player.playWhenReady = true
    }

    override fun setPaused(p: Boolean) { player.playWhenReady = !p }
    override fun stop() { player.stop(); player.clearMediaItems() }
    override fun release() { player.release() }
    override val position get() = player.currentPosition.coerceAtLeast(0)
    override val duration get() = if (player.isCurrentMediaItemLive || player.duration == C.TIME_UNSET) 0 else player.duration
    override fun seekTo(ms: Long) = player.seekTo(ms)
    override fun seekInLive(delta: Long): Long {
        if (!player.isCurrentMediaItemSeekable || player.duration == C.TIME_UNSET) return 0
        val from = player.currentPosition
        val to = (from + delta).coerceIn(0, (player.duration - 8_000).coerceAtLeast(0))
        if (kotlin.math.abs(to - from) < 3_000) return 0
        player.seekTo(to); return to - from
    }

    private fun type(k: TrackKind) = when (k) { TrackKind.AUDIO -> C.TRACK_TYPE_AUDIO; TrackKind.TEXT -> C.TRACK_TYPE_TEXT; TrackKind.VIDEO -> C.TRACK_TYPE_VIDEO }

    override fun tracks(kind: TrackKind): List<Track> {
        val res = ArrayList<Track>()
        val pinned = player.trackSelectionParameters.overrides.values.any { it.type == type(kind) }
        player.currentTracks.groups.forEachIndexed { g, group ->
            if (group.type == type(kind)) for (i in 0 until group.length) {
                if (!group.isTrackSupported(i, true)) continue
                val f = group.getTrackFormat(i)
                val lang = f.language?.takeIf { it != "und" }?.let { Locale(it).displayLanguage.replaceFirstChar(Char::uppercase) }
                val text = when (kind) {
                    TrackKind.VIDEO -> listOfNotNull(if (f.height > 0) "${f.width}×${f.height}" else null, if (f.bitrate > 0) "%.1f Mbit/s".format(Locale.US, f.bitrate / 1e6) else null)
                    TrackKind.AUDIO -> listOfNotNull(lang, f.label?.takeIf { it != lang }, codec(f.sampleMimeType), channels(f.channelCount))
                    TrackKind.TEXT -> listOfNotNull(lang, f.label?.takeIf { it != lang })
                }.joinToString(" · ").ifEmpty { "${res.size + 1}" }
                res += Track("$g:$i", text, group.isTrackSelected(i) && (kind != TrackKind.VIDEO || pinned))
            }
        }
        return res
    }

    override fun select(kind: TrackKind, id: String?) {
        val b = player.trackSelectionParameters.buildUpon().clearOverridesOfType(type(kind))
        b.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, if (kind == TrackKind.TEXT) id == null else C.TRACK_TYPE_TEXT in player.trackSelectionParameters.disabledTrackTypes)
        if (id != null) {
            val (g, i) = id.split(':').map { it.toInt() }
            player.currentTracks.groups.getOrNull(g)?.let { b.addOverride(TrackSelectionOverride(it.mediaTrackGroup, i)) }
        }
        player.trackSelectionParameters = b.build()
    }

    override fun setAspect(a: Aspect) {
        aspect = a
        frame.resizeMode = when (a) {
            Aspect.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
            Aspect.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        }
        frame.setAspectRatio(when (a) { Aspect.R16_9 -> 16f / 9; Aspect.R4_3 -> 4f / 3; else -> ratio })
    }

    override fun video() = player.videoFormat?.takeIf { it.height > 0 }?.let { VideoMode(it.width, it.height, it.frameRate.coerceAtLeast(0f)) }

    override fun info(): String {
        val v = player.videoFormat; val a = player.audioFormat
        val hdr = when (v?.colorInfo?.colorTransfer) { C.COLOR_TRANSFER_ST2084 -> "HDR10"; C.COLOR_TRANSFER_HLG -> "HLG"; else -> null }
        return listOfNotNull(v?.takeIf { it.height > 0 }?.let { "${it.width}×${it.height}" }, hdr, codec(v?.sampleMimeType),
            v?.frameRate?.takeIf { it > 0 }?.let { "${Math.round(it)} fps" }, codec(a?.sampleMimeType), a?.let { channels(it.channelCount) }).joinToString(" · ")
    }

    private fun channels(n: Int) = when (n) { 1 -> "1.0"; 2 -> "2.0"; 6 -> "5.1"; 8 -> "7.1"; else -> null }
    private fun codec(m: String?) = when (m) {
        null -> null
        MimeTypes.VIDEO_H264 -> "H.264"; MimeTypes.VIDEO_H265 -> "HEVC"; MimeTypes.VIDEO_MPEG2 -> "MPEG-2"; MimeTypes.VIDEO_AV1 -> "AV1"; MimeTypes.VIDEO_VP9 -> "VP9"
        MimeTypes.AUDIO_AAC -> "AAC"; MimeTypes.AUDIO_MPEG, MimeTypes.AUDIO_MPEG_L2 -> "MPEG Audio"; MimeTypes.AUDIO_AC3 -> "Dolby Digital"
        MimeTypes.AUDIO_E_AC3, MimeTypes.AUDIO_E_AC3_JOC -> "Dolby Digital+"; MimeTypes.AUDIO_DTS, MimeTypes.AUDIO_DTS_HD -> "DTS"
        else -> m.substringAfter('/').uppercase()
    }
}
