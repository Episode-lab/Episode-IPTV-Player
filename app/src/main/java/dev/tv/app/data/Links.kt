// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.data

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.util.zip.GZIPInputStream

class LinkError(val kind: Kind, val detail: String = "") : Exception("$kind $detail") {
    enum class Kind { BAD_LINK, NOT_PLAYLIST, HTTP, EMPTY, TOO_BIG }
}

/** Загрузка плейлиста по обычной или сокращённой ссылке. */
object Links {
    const val UA = "Mozilla/5.0 (Linux; Android 11) ETV/1.0"
    private const val MAX = 80 * 1024 * 1024

    /** «clck.ru/abc» → список адресов, которые стоит попробовать. */
    fun candidates(input: String): List<String> {
        val s = input.trim().trim('"', '<', '>').replace(" ", "")
        if (s.isEmpty()) return emptyList()
        if (s.startsWith("http://", true) || s.startsWith("https://", true)) return listOf(direct(s))
        if ("://" in s || !Regex("""^[^\s/:]+\.[^\s/:]{2,}(:\d+)?(/.*)?$""").matches(s)) return emptyList()
        return listOf(direct("https://$s"), "http://$s")
    }

    /** Страницы облаков превращаем в прямые ссылки на файл. */
    private fun direct(u: String): String {
        Regex("""^https://drive\.google\.com/file/d/([^/]+)""").find(u)?.let { return "https://drive.google.com/uc?export=download&id=${it.groupValues[1]}" }
        Regex("""^https://github\.com/([^/]+)/([^/]+)/blob/(.+)$""").find(u)?.let { return "https://raw.githubusercontent.com/${it.groupValues[1]}/${it.groupValues[2]}/${it.groupValues[3]}" }
        Regex("""^https://pastebin\.com/(\w+)$""").find(u)?.let { return "https://pastebin.com/raw/${it.groupValues[1]}" }
        if (u.startsWith("https://www.dropbox.com/")) return u.replace("dl=0", "dl=1")
        return u
    }

    fun load(input: String): String {
        val list = candidates(input)
        if (list.isEmpty()) throw LinkError(LinkError.Kind.BAD_LINK)
        var last: Exception? = null
        for (u in list) try { return loadOne(u, 0) } catch (e: Exception) { if (last !is LinkError || e is LinkError) last = e }
        throw last!!
    }

    private fun loadOne(url: String, depth: Int): String {
        val (finalUrl, bytes) = get(url)
        val text = decode(bytes)
        if (text.isBlank()) throw LinkError(LinkError.Kind.EMPTY)
        if (M3u.isStream(text)) return "#EXTM3U\n#EXTINF:-1,${URL(finalUrl).host}\n$finalUrl\n"
        if (M3u.looksLikePlaylist(text)) return text
        // некоторые сокращатели показывают промежуточную страницу: ищем на ней настоящий адрес
        if (depth < 3) nextLink(text, finalUrl)?.let { return loadOne(it, depth + 1) }
        throw LinkError(LinkError.Kind.NOT_PLAYLIST)
    }

    private val refresh = Regex("""http-equiv=["']?refresh["']?[^>]*url=['"]?([^"'>\s]+)""", RegexOption.IGNORE_CASE)
    private val jsMove = Regex("""location(?:\.href)?\s*(?:=|\.replace\()\s*["']([^"']+)["']""")
    private val m3uLink = Regex("""https?://[^\s"'<>\\]+\.m3u8?[^\s"'<>\\]*""", RegexOption.IGNORE_CASE)

    fun nextLink(html: String, base: String): String? {
        val raw = m3uLink.find(html)?.value ?: refresh.find(html)?.groupValues?.get(1) ?: jsMove.find(html)?.groupValues?.get(1) ?: return null
        val u = runCatching { URL(URL(base), raw.replace("&amp;", "&")).toString() }.getOrNull() ?: return null
        return u.takeIf { it != base && it.startsWith("http") }
    }

    /** Переходы делаем сами: стандартный клиент не умеет переходить между http и https. */
    fun open(start: String, readTimeout: Int = 40_000): HttpURLConnection {
        var url = start
        var cookies = ""
        repeat(12) {
            val c = URL(url).openConnection() as HttpURLConnection
            c.instanceFollowRedirects = false
            c.connectTimeout = 15_000
            c.readTimeout = readTimeout
            c.setRequestProperty("User-Agent", UA)
            if (cookies.isNotEmpty()) c.setRequestProperty("Cookie", cookies)
            val code = c.responseCode
            if (code in intArrayOf(301, 302, 303, 307, 308)) {
                val next = c.getHeaderField("Location") ?: throw LinkError(LinkError.Kind.HTTP, "$code")
                val from = URL(url)
                val to = URL(from, next)
                if (to.protocol != "http" && to.protocol != "https") throw LinkError(LinkError.Kind.BAD_LINK)
                // куки отдаём только тому же сайту
                cookies = if (to.host == from.host) c.headerFields["Set-Cookie"]?.joinToString("; ") { it.substringBefore(';') } ?: cookies else ""
                url = to.toString()
                c.disconnect()
            } else {
                if (code !in 200..299) { c.disconnect(); throw LinkError(LinkError.Kind.HTTP, "$code") }
                return c
            }
        }
        throw LinkError(LinkError.Kind.BAD_LINK)
    }

    private fun get(url: String): Pair<String, ByteArray> {
        val c = open(url)
        try {
            return c.url.toString() to c.inputStream.use { readAll(it) }
        } finally { c.disconnect() }
    }

    fun readAll(i: InputStream): ByteArray {
        val o = ByteArrayOutputStream(1 shl 16)
        val b = ByteArray(1 shl 16)
        while (true) {
            val n = i.read(b)
            if (n < 0) break
            o.write(b, 0, n)
            if (o.size() > MAX) throw LinkError(LinkError.Kind.TOO_BIG)
        }
        val r = o.toByteArray()
        return if (r.size > 2 && r[0] == 0x1f.toByte() && r[1] == 0x8b.toByte()) GZIPInputStream(r.inputStream()).use { gz ->
            val u = ByteArrayOutputStream(r.size * 4)
            while (true) { val n = gz.read(b); if (n < 0) break; u.write(b, 0, n); if (u.size() > MAX) throw LinkError(LinkError.Kind.TOO_BIG) }
            u.toByteArray()
        } else r
    }

    /** UTF-8, а если не вышло — Windows-1251 (старые плейлисты). */
    fun decode(b: ByteArray): String = try {
        Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(b)).toString()
    } catch (e: Exception) { String(b, Charset.forName("windows-1251")) }
}
