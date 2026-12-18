// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.data

/** Разбор M3U/M3U8. Терпимо относится к «кривым» плейлистам. */
object M3u {
    private val attr = Regex("""([A-Za-z0-9_-]+)\s*=\s*(?:"([^"]*)"|([^\s",]+))""")

    fun looksLikePlaylist(text: String): Boolean {
        val head = text.trimStart('﻿', ' ', '\r', '\n', '\t').take(4000)
        return head.startsWith("#EXTM3U", true) || head.contains("#EXTINF", true)
    }

    /** Это не список каналов, а сам видеопоток HLS. */
    fun isStream(text: String) = text.contains("#EXT-X-TARGETDURATION") || text.contains("#EXT-X-STREAM-INF")

    fun parse(text: String): Playlist {
        val out = ArrayList<Channel>()
        val epg = LinkedHashSet<String>()
        val seen = HashMap<String, Int>()
        var attrs: Map<String, String> = emptyMap()
        var header: Map<String, String> = emptyMap()
        var name: String? = null
        var extGroup: String? = null
        var ua: String? = null
        var ref: String? = null

        for (raw in text.lineSequence()) {
            val line = raw.trim().removePrefix("﻿")
            if (line.isEmpty()) continue
            when {
                line.startsWith("#EXTM3U", true) -> {
                    header = header + attributes(line)
                    for (k in listOf("url-tvg", "x-tvg-url", "tvg-url"))
                        header[k]?.split(',')?.map { it.trim() }?.filter { it.startsWith("http", true) }?.let { epg += it }
                }
                line.startsWith("#EXTINF:", true) -> {
                    val body = line.substring(8)
                    var quoted = false
                    var comma = -1
                    for (i in body.indices) {
                        val c = body[i]
                        if (c == '"') quoted = !quoted else if (c == ',' && !quoted) { comma = i; break }
                    }
                    if (comma < 0) comma = body.lastIndexOf(',')
                    attrs = attributes(if (comma >= 0) body.substring(0, comma) else body)
                    name = if (comma >= 0) body.substring(comma + 1).trim() else null
                }
                line.startsWith("#EXTGRP:", true) -> extGroup = line.substring(8).trim()
                line.startsWith("#EXTVLCOPT:", true) -> {
                    val v = line.substring(11)
                    if (v.startsWith("http-user-agent=", true)) ua = v.substringAfter('=').trim()
                    if (v.startsWith("http-referrer=", true)) ref = v.substringAfter('=').trim()
                }
                line.startsWith("#") -> {}
                else -> {
                    val title = name?.takeIf { it.isNotEmpty() } ?: attrs["tvg-name"] ?: "TV ${out.size + 1}"
                    val group = (attrs["group-title"].clean() ?: extGroup.clean() ?: "").substringBefore(';')
                    val base = "${normalize(title, false)}|${group.lowercase()}"
                    val n = (seen[base] ?: 0) + 1
                    seen[base] = n
                    // адрес вида http://…|User-Agent=…&Referer=…
                    val url = line.substringBefore('|').trim()
                    if (line.contains('|')) for (p in line.substringAfter('|').split('&')) {
                        if (p.startsWith("user-agent=", true)) ua = decode(p.substringAfter('='))
                        if (p.startsWith("referer=", true)) ref = decode(p.substringAfter('='))
                    }
                    val type = (attrs["catchup"] ?: attrs["catchup-type"] ?: header["catchup"] ?: header["catchup-type"]).clean()
                    val days = listOf("catchup-days", "tvg-rec", "timeshift").firstNotNullOfOrNull { attrs[it]?.toIntOrNull() }
                        ?: header["catchup-days"]?.toIntOrNull()
                        ?: if (type != null && type != "0" && type != "none") 3 else 0
                    out += Channel(
                        id = if (n == 1) base else "$base#$n",
                        num = out.size + 1, name = title, url = url, group = group,
                        logo = attrs["tvg-logo"].clean(), tvgId = attrs["tvg-id"].clean(), tvgName = attrs["tvg-name"].clean(),
                        archiveDays = days.coerceIn(0, 60), catchup = type?.lowercase(),
                        catchupSource = (attrs["catchup-source"] ?: header["catchup-source"]).clean(),
                        userAgent = ua ?: attrs["user-agent"].clean(), referrer = ref,
                    )
                    attrs = emptyMap(); name = null; extGroup = null; ua = null; ref = null
                }
            }
        }
        return Playlist(out, epg.toList())
    }

    private fun String?.clean() = this?.trim()?.takeIf { it.isNotEmpty() }
    private fun decode(s: String) = runCatching { java.net.URLDecoder.decode(s, "UTF-8") }.getOrDefault(s)

    private fun attributes(s: String): Map<String, String> =
        attr.findAll(s).associate { it.groupValues[1].lowercase() to it.groupValues[2].ifEmpty { it.groupValues[3] } }

    private val suffixes = arrayOf("uhd", "fhd", "hd", "sd", "4k", "8k")

    /** «Первый канал UHD» → «первыйканал»: так названия из плейлиста совпадают с телепрограммой. */
    fun normalize(name: String, dropQuality: Boolean = true): String {
        val sb = StringBuilder(name.length)
        for (c in name.lowercase()) if (c.isLetterOrDigit() || c == '+') sb.append(c)
        var s = sb.toString()
        if (dropQuality) for (x in suffixes) if (s.endsWith(x) && s.length > x.length) { s = s.dropLast(x.length); break }
        return s
    }
}
