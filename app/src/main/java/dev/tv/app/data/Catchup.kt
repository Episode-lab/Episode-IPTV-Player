// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Строит ссылку на архив. Все времена — секунды Unix. */
object Catchup {
    fun url(ch: Channel, start: Long, stop: Long, now: Long): String {
        val dur = (stop - start).coerceAtLeast(60)
        val src = ch.catchupSource
        return when (ch.catchup) {
            "default" -> if (src != null) fill(src, start, stop, now) else shift(ch.url, start, now)
            "append" -> if (src != null) ch.url + fill(src, start, stop, now) else shift(ch.url, start, now)
            "flussonic", "flussonic-hls", "flussonic-ts", "fs" -> flussonic(ch.url, start, dur, now)
            "xc" -> xtream(ch.url, start, dur) ?: shift(ch.url, start, now)
            else -> if (src != null) {
                if (src.startsWith("http", true)) fill(src, start, stop, now) else ch.url + fill(src, start, stop, now)
            } else shift(ch.url, start, now)
        }
    }

    private fun shift(url: String, start: Long, now: Long) = url + (if ('?' in url) '&' else '?') + "utc=$start&lutc=$now"

    private fun flussonic(url: String, start: Long, dur: Long, now: Long): String {
        val path = url.substringBefore('?')
        val q = if ('?' in url) "?" + url.substringAfter('?') else ""
        val dir = path.substringBeforeLast('/')
        val file = path.substringAfterLast('/')
        return when {
            file == "mpegts" -> "$dir/timeshift_abs-$start.ts$q"
            file.endsWith(".m3u8") -> "$dir/${file.removeSuffix(".m3u8")}-$start-$dur.m3u8$q"
            else -> shift(url, start, now)
        }
    }

    private val xc = Regex("""^(https?://[^/]+)/(?:live/)?([^/]+)/([^/]+)/(\d+)(\.\w+)?$""")

    private fun xtream(url: String, start: Long, dur: Long): String? {
        val m = xc.find(url.substringBefore('?')) ?: return null
        val (host, user, pass, id, ext) = m.destructured
        return "$host/timeshift/$user/$pass/${(dur + 59) / 60}/${fmt("yyyy-MM-dd:HH-mm", start)}/$id${ext.ifEmpty { ".ts" }}"
    }

    private fun fmt(p: String, sec: Long) =
        SimpleDateFormat(p, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(sec * 1000))

    private val token = Regex("""\$?\{([A-Za-z]+)(?::([^}]+))?\}""")

    private fun fill(t: String, start: Long, stop: Long, now: Long): String = token.replace(t) { m ->
        val arg = m.groupValues[2]
        fun time(v: Long) = if (arg.isEmpty()) v.toString() else buildString {
            for (c in arg) append(part(c, v) ?: c.toString())
        }
        fun num(v: Long) = (arg.toLongOrNull()?.takeIf { it > 0 }?.let { v / it } ?: v).toString()
        when (m.groupValues[1]) {
            "utc", "start" -> time(start)
            "utcend", "end" -> time(stop)
            "lutc", "now", "timestamp" -> time(now)
            "duration" -> num((stop - start).coerceAtLeast(60))
            "offset" -> num(now - start)
            "Y", "m", "d", "H", "M", "S" -> part(m.groupValues[1][0], start)!!
            else -> m.value
        }
    }

    private fun part(c: Char, v: Long): String? = when (c) {
        'Y' -> fmt("yyyy", v); 'm' -> fmt("MM", v); 'd' -> fmt("dd", v)
        'H' -> fmt("HH", v); 'M' -> fmt("mm", v); 'S' -> fmt("ss", v)
        else -> null
    }
}
