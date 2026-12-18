// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.player

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.DataReader
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.ParsableByteArray
import androidx.media3.common.util.TimestampAdjuster
import androidx.media3.common.util.UnstableApi
import androidx.media3.container.NalUnitUtil
import androidx.media3.exoplayer.analytics.PlayerId
import androidx.media3.exoplayer.hls.DefaultHlsExtractorFactory
import androidx.media3.exoplayer.hls.HlsExtractorFactory
import androidx.media3.exoplayer.hls.HlsMediaChunkExtractor
import androidx.media3.extractor.Extractor
import androidx.media3.extractor.ExtractorInput
import androidx.media3.extractor.ExtractorOutput
import androidx.media3.extractor.ExtractorsFactory
import androidx.media3.extractor.PositionHolder
import androidx.media3.extractor.SeekMap
import androidx.media3.extractor.TrackOutput
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory
import androidx.media3.extractor.ts.TsExtractor
import dev.tv.app.Dlog

/*
 * Чересстрочные телеканалы часто кодируют каждое полукадр отдельной «картинкой» (PAFF).
 * Стандартный разбор отдаёт декодеру каждое полукадр отдельной порцией, и аппаратный декодер
 * приставок Amlogic на этом сбоит: то 25, то 50 кадров в секунду, пачки и замирания.
 * Здесь два полукадра одного кадра склеиваются в одну порцию — так же, как это делают VLC и ffmpeg.
 */

/** Выключатель склейки (для сравнения режимов). */
object FieldMergeSwitch { @Volatile var on = true }

/** Выход дорожки видео: придерживает первое полукадр и выпускает его вместе со вторым. */
@UnstableApi
class FieldMergeOutput(private val out: TrackOutput) : TrackOutput {
    private class Slice(val pos: Long, val field: Boolean, val bottom: Boolean, val frameNum: Int)
    private class Held(val timeUs: Long, val flags: Int, val size: Int, val slice: Slice)

    private var active = false           // поток H.264 с полукадрами
    private var frameNumLen = 4
    private var colourPlane = false
    private var total = 0L               // всего байт записано в дорожку
    private var zeros = 0                // подряд идущих нулевых байт перед текущим
    private var capture = -1             // сколько байт заголовка среза уже собрано; -1 — не собираем
    private var capturePos = 0L
    private val head = ByteArray(24)
    private val slices = ArrayDeque<Slice>()
    private var held: Held? = null
    private var merged = 0L
    private var logged = false

    fun reset() { held = null; slices.clear(); zeros = 0; capture = -1 }

    override fun format(f: Format) {
        active = false
        if (f.sampleMimeType == MimeTypes.VIDEO_H264 && f.initializationData.isNotEmpty()) runCatching {
            val sps = f.initializationData[0]
            var o = 0; while (o < sps.size - 1 && sps[o].toInt() == 0) o++   // пропускаем стартовый код 00 00 (00) 01
            val d = NalUnitUtil.parseSpsNalUnit(sps, o + 1, sps.size)
            frameNumLen = d.frameNumLength; colourPlane = d.separateColorPlaneFlag; active = !d.frameMbsOnlyFlag && FieldMergeSwitch.on
        }
        if (!active) reset()
        out.format(f)
    }

    override fun sampleData(input: DataReader, length: Int, allowEndOfInput: Boolean, sampleDataPart: Int): Int {
        val n = out.sampleData(input, length, allowEndOfInput, sampleDataPart)
        if (n > 0) { total += n; zeros = 0; capture = -1 }   // этим путём разбор TS не пользуется; содержимое не видим
        return n
    }

    override fun sampleData(data: ParsableByteArray, length: Int, sampleDataPart: Int) {
        if (active) scan(data.data, data.position, length)
        total += length
        out.sampleData(data, length, sampleDataPart)
    }

    /** Ищем начало каждого среза (NAL 1 или 5) и запоминаем первые байты его заголовка. */
    private fun scan(b: ByteArray, from: Int, len: Int) {
        var i = from; val end = from + len
        while (i < end) {
            val v = b[i].toInt() and 0xFF
            if (capture >= 0) {
                head[capture++] = v.toByte()
                if (capture == head.size) { parse(); capture = -1 }
                // стартовый код внутри собираемого заголовка — срез короче: разбираем, что есть
            } else if (zeros >= 2 && v == 1) {
                if (i + 1 < end) { val t = b[i + 1].toInt() and 0x1F; if (t == 1 || t == 5) { capture = 0; capturePos = total + (i - from); i++ } }
                else pendingHeader = true
                zeros = 0; i++; continue
            } else if (pendingHeader) {
                pendingHeader = false
                val t = v and 0x1F; if (t == 1 || t == 5) { capture = 0; capturePos = total + (i - from) - 1 }
            }
            zeros = if (v == 0) zeros + 1 else 0
            i++
        }
    }
    private var pendingHeader = false

    private fun parse() {
        // убираем байты-вставки 00 00 03
        val r = ByteArray(head.size); var n = 0; var z = 0
        for (x in head) { val v = x.toInt() and 0xFF; if (z >= 2 && v == 3) { z = 0; continue }; r[n++] = x; z = if (v == 0) z + 1 else 0 }
        val bits = Bits(r, n)
        runCatching {
            bits.ue(); bits.ue(); bits.ue()                 // first_mb_in_slice, slice_type, pps_id
            if (colourPlane) bits.u(2)
            val frameNum = bits.u(frameNumLen)
            val field = bits.u(1) == 1
            val bottom = field && bits.u(1) == 1
            if (slices.size < 64) slices.addLast(Slice(capturePos, field, bottom, frameNum))
        }
    }

    override fun sampleMetadata(timeUs: Long, flags: Int, size: Int, offset: Int, cryptoData: TrackOutput.CryptoData?) {
        if (!active) { out.sampleMetadata(timeUs, flags, size, offset, cryptoData); return }
        val start = total - offset - size; val stop = total - offset
        // первый срез этой порции
        var s: Slice? = null
        while (slices.isNotEmpty() && slices.first().pos < stop) { val x = slices.removeFirst(); if (s == null && x.pos >= start) s = x }
        val h = held
        if (h != null) {
            held = null
            if (s != null && s.field && s.frameNum == h.slice.frameNum && s.bottom != h.slice.bottom) {
                merged++
                if (!logged) { logged = true; Dlog.i("interlaced field pairs are merged into frames") }
                out.sampleMetadata(h.timeUs, h.flags, h.size + size, offset, cryptoData)
                return
            }
            out.sampleMetadata(h.timeUs, h.flags, h.size, offset + size, cryptoData)   // пары не нашлось — выпускаем как было
        }
        if (s != null && s.field) held = Held(timeUs, flags, size, s)
        else out.sampleMetadata(timeUs, flags, size, offset, cryptoData)
    }

    private class Bits(val d: ByteArray, val n: Int) {
        var p = 0
        fun u(c: Int): Int { var v = 0; repeat(c) { if (p >= n * 8) throw IllegalStateException(); v = (v shl 1) or ((d[p shr 3].toInt() shr (7 - (p and 7))) and 1); p++ }; return v }
        fun ue(): Int { var z = 0; while (u(1) == 0) { z++; if (z > 24) throw IllegalStateException() }; return (1 shl z) - 1 + if (z > 0) u(z) else 0 }
    }
}

/** Разбор TS, у которого видеодорожка идёт через склейку полукадров. */
@UnstableApi
class FieldMergeExtractor(private val inner: Extractor) : Extractor {
    private val outs = ArrayList<FieldMergeOutput>()
    override fun sniff(input: ExtractorInput) = inner.sniff(input)
    override fun init(output: ExtractorOutput) = inner.init(object : ExtractorOutput {
        override fun track(id: Int, type: Int): TrackOutput = output.track(id, type).let { if (type == C.TRACK_TYPE_VIDEO) FieldMergeOutput(it).also(outs::add) else it }
        override fun endTracks() = output.endTracks()
        override fun seekMap(seekMap: SeekMap) = output.seekMap(seekMap)
    })
    override fun read(input: ExtractorInput, seekPosition: PositionHolder) = inner.read(input, seekPosition)
    override fun seek(position: Long, timeUs: Long) { outs.forEach { it.reset() }; inner.seek(position, timeUs) }
    override fun release() = inner.release()
}

/** Для HLS: сегменты TS разбираем со склейкой, всё остальное — как обычно. */
@UnstableApi
class FieldMergeHlsFactory(private val tsFlags: Int) : HlsExtractorFactory {
    private val fallback = DefaultHlsExtractorFactory(tsFlags, true)

    override fun createExtractor(uri: Uri, format: Format, muxedCaptionFormats: MutableList<Format>?, timestampAdjuster: TimestampAdjuster,
                                 responseHeaders: MutableMap<String, MutableList<String>>, sniffingExtractorInput: ExtractorInput, playerId: PlayerId): HlsMediaChunkExtractor {
        val ts = TsExtractor(TsExtractor.MODE_HLS, timestampAdjuster, DefaultTsPayloadReaderFactory(tsFlags or DefaultTsPayloadReaderFactory.FLAG_IGNORE_SPLICE_INFO_STREAM, muxedCaptionFormats ?: emptyList()))
        val isTs = try { ts.sniff(sniffingExtractorInput) } catch (e: java.io.EOFException) { false } finally { sniffingExtractorInput.resetPeekPosition() }
        if (!isTs) return fallback.createExtractor(uri, format, muxedCaptionFormats, timestampAdjuster, responseHeaders, sniffingExtractorInput, playerId)
        val ex = FieldMergeExtractor(ts)
        return object : HlsMediaChunkExtractor {
            private val pos = PositionHolder()
            override fun init(extractorOutput: ExtractorOutput) = ex.init(extractorOutput)
            override fun read(extractorInput: ExtractorInput) = ex.read(extractorInput, pos) == Extractor.RESULT_CONTINUE
            override fun isPackedAudioExtractor() = false
            override fun isReusable() = true
            override fun recreate(): HlsMediaChunkExtractor = throw IllegalStateException()
            override fun onTruncatedSegmentParsed() = ex.seek(0, 0)
        }
    }
}

/** Для потоков не-HLS (прямой TS по ссылке). */
@UnstableApi
class FieldMergeExtractors(private val base: ExtractorsFactory) : ExtractorsFactory {
    private fun wrap(a: Array<Extractor>) = Array(a.size) { i -> a[i].let { if (it is TsExtractor) FieldMergeExtractor(it) else it } }
    override fun createExtractors(): Array<Extractor> = wrap(base.createExtractors())
    override fun createExtractors(uri: Uri, responseHeaders: MutableMap<String, MutableList<String>>): Array<Extractor> = wrap(base.createExtractors(uri, responseHeaders))
}
