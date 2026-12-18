// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package dev.tv.app.player

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import java.nio.ByteBuffer

/**
 * Многоканальный звук (5.1, 7.1) сводим в стерео сами. Некоторые прошивки (Tanix TX6, Android 9)
 * рвут шестиканальный звук: на таких каналах хрип или тишина. Обычное стерео они играют чисто.
 */
class DownmixProcessor : BaseAudioProcessor() {
    private var left = FloatArray(0)
    private var right = FloatArray(0)

    override fun onConfigure(f: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (f.encoding != C.ENCODING_PCM_16BIT) return AudioProcessor.AudioFormat.NOT_SET
        // порядок каналов Android: левый, правый, центр, бас, задние, боковые; бас в стерео не берём
        val m = 0.707f; val s = 0.5f
        when (f.channelCount) {
            3 -> { left = floatArrayOf(m, 0f, s); right = floatArrayOf(0f, m, s) }
            4 -> { left = floatArrayOf(m, 0f, s, 0f); right = floatArrayOf(0f, m, 0f, s) }
            5 -> { left = floatArrayOf(m, 0f, s, s, 0f); right = floatArrayOf(0f, m, s, 0f, s) }
            6 -> { left = floatArrayOf(m, 0f, s, 0f, s, 0f); right = floatArrayOf(0f, m, s, 0f, 0f, s) }
            8 -> { left = floatArrayOf(m, 0f, s, 0f, s, 0f, s, 0f); right = floatArrayOf(0f, m, s, 0f, 0f, s, 0f, s) }
            else -> return AudioProcessor.AudioFormat.NOT_SET
        }
        dev.tv.app.Dlog.i("downmix ${f.channelCount} ch to stereo")
        return AudioProcessor.AudioFormat(f.sampleRate, 2, C.ENCODING_PCM_16BIT)
    }

    override fun queueInput(input: ByteBuffer) {
        val ch = inputAudioFormat.channelCount
        val n = input.remaining() / (2 * ch)
        if (n == 0) return
        val start = input.position()
        val out = replaceOutputBuffer(n * 4)
        for (i in 0 until n) {
            var l = 0f; var r = 0f
            for (c in 0 until ch) { val v = input.getShort(start + (i * ch + c) * 2); l += v * left[c]; r += v * right[c] }
            out.putShort(l.toInt().coerceIn(-32768, 32767).toShort())
            out.putShort(r.toInt().coerceIn(-32768, 32767).toShort())
        }
        input.position(input.limit())
        out.flip()
    }
}
