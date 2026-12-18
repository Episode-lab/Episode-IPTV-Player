// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package dev.tv.app.player

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import java.nio.ByteBuffer
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Выравнивание громкости: у каналов звук записан на разном уровне, и при переключении он «прыгает».
 * Измеряем среднюю громкость (самого громкого канала звука) и плавно подводим её к одной отметке.
 * Усиление меняется медленно, чтобы тихие и громкие сцены внутри передачи оставались разными;
 * только в первые секунды после включения канала оно подстраивается быстро. Тишину не усиливаем,
 * пики не даём обрезать. Работает с обычным звуком (PCM 16 бит); Dolby «напрямую» не трогает.
 */
class LevelProcessor : BaseAudioProcessor() {
    private var gain = 1f
    private var level = 0f        // сглаженная средняя мощность (0..1)
    private var heard = 0f        // сколько секунд звука уже измерено после включения канала
    private var sums = FloatArray(0)

    override fun onConfigure(f: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat =
        if (f.encoding == C.ENCODING_PCM_16BIT) f else AudioProcessor.AudioFormat.NOT_SET

    override fun onFlush() { gain = 1f; level = 0f; heard = 0f }

    override fun queueInput(input: ByteBuffer) {
        val ch = inputAudioFormat.channelCount
        val n = input.remaining() / (2 * ch)
        if (n == 0) return
        if (sums.size != ch) sums = FloatArray(ch)
        sums.fill(0f)
        var peak = 0
        val start = input.position()
        for (i in 0 until n) for (c in 0 until ch) {
            val s = input.getShort(start + (i * ch + c) * 2).toInt()
            val a = abs(s); if (a > peak) peak = a
            val x = s / 32768f
            sums[c] += x * x
        }
        val power = sums.max() / n
        val sec = n.toFloat() / inputAudioFormat.sampleRate
        if (power > GATE) {
            // первые секунды усредняем быстро, дальше — за ~8 секунд
            val tau = if (heard < 2f) 0.4f else 8f
            val k = (sec / tau).coerceAtMost(1f)
            level = if (level == 0f) power else level + (power - level) * k
            if (heard < 6f && heard + sec >= 6f) dev.tv.app.Dlog.i("volume leveling: gain x%.2f".format(java.util.Locale.US, gain))
            heard += sec
            val want = (TARGET / sqrt(level)).coerceIn(MIN_GAIN, MAX_GAIN)
            val step = if (heard < 2f) 1f else if (want < gain) sec * 1.5f else sec * 0.25f
            gain += (want - gain).coerceIn(-step, step)
        }
        // пики не обрезаем: если не помещаются — сразу убавляем
        if (peak * gain > 31000f) gain = 31000f / peak
        val out = replaceOutputBuffer(n * ch * 2)
        val g = gain
        for (i in 0 until n * ch) out.putShort((input.getShort(start + i * 2) * g).toInt().coerceIn(-32768, 32767).toShort())
        input.position(input.limit())
        out.flip()
    }

    private companion object {
        const val TARGET = 0.06f      // около −24 дБ: запас, чтобы громкие места не упирались в потолок
        const val GATE = 1e-5f        // тише −50 дБ — тишина, не измеряем
        const val MIN_GAIN = 0.3f     // −10 дБ
        const val MAX_GAIN = 3.5f     // +11 дБ
    }
}
