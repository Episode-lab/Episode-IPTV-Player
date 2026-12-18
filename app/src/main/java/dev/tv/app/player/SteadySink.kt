// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.player

import android.os.SystemClock
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.ForwardingAudioSink
import dev.tv.app.Dlog

/**
 * Ровные часы по звуку. На некоторых приставках звуковая служба отдаёт позицию рывками
 * (стоит 0,2–0,5 с, потом прыгает), а видео идёт по этим часам — картинка замирает каждую секунду.
 *
 * Между отсчётами время досчитываем по системным часам. Настоящая позиция звука — верхняя граница
 * «пилы», поэтому раз в секунду смотрим, насколько наши часы разошлись с этой границей, и плавно
 * подтягиваем их (не больше 15 мс за раз, незаметно для глаза). Расхождение больше 0,6 с — это уже
 * не дрожание, а настоящая остановка или скачок: тогда сразу берём позицию у службы.
 */
@UnstableApi
class SteadySink(sink: AudioSink) : ForwardingAudioSink(sink) {
    private var anchorPos = C.TIME_UNSET
    private var anchorAt = 0L
    private var playing = false
    private var speed = 1f
    private var peak = Long.MIN_VALUE      // наибольшее (raw − est) за окно
    private var low = 0L                   // наибольший провал за окно, для журнала
    private var windowAt = 0L
    private var logAt = 0L
    private var worst = 0L

    private fun drop() { anchorPos = C.TIME_UNSET; peak = Long.MIN_VALUE; low = 0 }
    override fun play() { drop(); playing = true; super.play() }
    override fun pause() { playing = false; drop(); super.pause() }
    override fun flush() { drop(); super.flush() }
    override fun handleDiscontinuity() { drop(); super.handleDiscontinuity() }
    override fun playToEndOfStream() { drop(); playing = false; super.playToEndOfStream() }
    override fun setPlaybackParameters(p: PlaybackParameters) { drop(); speed = p.speed; super.setPlaybackParameters(p) }

    override fun getCurrentPositionUs(sourceEnded: Boolean): Long {
        val raw = super.getCurrentPositionUs(sourceEnded)
        if (raw == AudioSink.CURRENT_POSITION_NOT_SET || !playing || sourceEnded) { drop(); return raw }
        val now = SystemClock.elapsedRealtimeNanos() / 1000
        if (anchorPos == C.TIME_UNSET) { anchorPos = raw; anchorAt = now; windowAt = now; return raw }
        var est = anchorPos + ((now - anchorAt) * speed).toLong()
        val d = raw - est
        if (d > 600_000 || d < -600_000) { anchorPos = raw; anchorAt = now; windowAt = now; peak = Long.MIN_VALUE; return raw }
        if (d > peak) peak = d
        if (-d > low) low = -d
        if (now - windowAt >= 1_000_000) {
            // peak ≈ 0, если часы верны; иначе подтягиваем
            val fix = peak.coerceIn(-15_000, 15_000)
            anchorPos += fix; est += fix
            if (low > worst) worst = low
            peak = Long.MIN_VALUE; low = 0; windowAt = now
            if (now - logAt > 60_000_000) { if (worst > 80_000) Dlog.i("audio clock jitter up to ${worst / 1000} ms, smoothed"); worst = 0; logAt = now }
        }
        return est
    }
}
