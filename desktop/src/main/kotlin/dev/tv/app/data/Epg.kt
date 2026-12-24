// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.data

import dev.tv.app.Platform
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.sql.Connection
import java.sql.DriverManager
import java.util.zip.GZIPInputStream
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import javax.xml.stream.XMLStreamReader

/** TV guide (XMLTV) in a local SQLite file. Same tables and queries as the Android app. */
class Epg {
    private val file = File(Platform.dir, "epg.db")
    @Volatile private var db: Connection? = null
    @Volatile private var keys: Map<String, String> = emptyMap()
    @Volatile private var icons: Map<String, String> = emptyMap()
    private val lock = Any()
    val isOpen get() = db != null

    private fun connect(f: File, readOnly: Boolean): Connection {
        val c = DriverManager.getConnection("jdbc:sqlite:" + f.path, java.util.Properties().apply { if (readOnly) setProperty("open_mode", "1") })
        return c
    }

    fun openExisting(): Boolean = synchronized(lock) {
        if (db != null) return true
        if (!file.exists()) return false
        try { attach(connect(file, true)); true } catch (e: Exception) { file.delete(); false }
    }

    private fun attach(d: Connection) {
        val k = HashMap<String, String>(); val ic = HashMap<String, String>()
        d.createStatement().use { s -> s.executeQuery("SELECT k,id FROM names").use { while (it.next()) k[it.getString(1)] = it.getString(2) } }
        d.createStatement().use { s -> s.executeQuery("SELECT k,url FROM logos").use { while (it.next()) ic[it.getString(1)] = it.getString(2) } }
        keys = k; icons = ic; db = d; dropCaches()
    }

    private val NONE = String()
    private val logoCache = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val idCache = java.util.concurrent.ConcurrentHashMap<String, String>()
    private fun dropCaches() { logoCache.clear(); idCache.clear() }

    fun logoOf(ch: Channel): String? {
        val k = ch.id + "|" + (ch.logo ?: "")
        val v = logoCache[k] ?: ((ch.logo ?: keyList(ch).firstNotNullOfOrNull { icons[it] })?.let(::mirror) ?: NONE).also { logoCache[k] = it }
        return if (v === NONE) null else v
    }

    fun idOf(ch: Channel): String? {
        val v = idCache[ch.id] ?: (keyList(ch).firstNotNullOfOrNull { keys[it] } ?: NONE).also { idCache[ch.id] = it }
        return if (v === NONE) null else v
    }

    fun programs(ch: Channel): List<Prog> {
        val id = idOf(ch) ?: return emptyList()
        return synchronized(lock) {
            val d = db ?: return emptyList()
            d.prepareStatement("SELECT start,stop,title,descr FROM p WHERE ch=? ORDER BY start").use { st ->
                st.setString(1, id)
                st.executeQuery().use { r -> ArrayList<Prog>().apply { while (r.next()) add(Prog(r.getLong(1), r.getLong(2), r.getString(3), r.getString(4))) } }
            }
        }
    }

    fun nowPlaying(now: Long): Map<String, Prog> = synchronized(lock) {
        val d = db ?: return emptyMap()
        val m = HashMap<String, Prog>()
        d.prepareStatement("SELECT ch,start,stop,title FROM p WHERE start BETWEEN ? AND ? AND stop>?").use { st ->
            st.setLong(1, now - 43200); st.setLong(2, now); st.setLong(3, now)
            st.executeQuery().use { while (it.next()) m[it.getString(1)] = Prog(it.getLong(2), it.getLong(3), it.getString(4)) }
        }
        return m
    }

    fun search(q: String, from: Long, to: Long, limit: Int): List<Pair<String, Prog>> = synchronized(lock) {
        val d = db ?: return emptyList()
        val like = "%" + q.lowercase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%"
        val out = ArrayList<Pair<String, Prog>>()
        d.prepareStatement("SELECT ch,start,stop,title,descr FROM p WHERE low LIKE ? ESCAPE '\\' AND start BETWEEN ? AND ? ORDER BY start DESC LIMIT $limit").use { st ->
            st.setString(1, like); st.setLong(2, from); st.setLong(3, to)
            st.executeQuery().use { while (it.next()) out += it.getString(1) to Prog(it.getLong(2), it.getLong(3), it.getString(4), it.getString(5)) }
        }
        return out
    }

    /** Downloads and parses the guide. Returns the number of channels with programmes. */
    fun update(urls: List<String>, channels: List<Channel>, progress: (stage: Int, percent: Int) -> Unit): Int {
        val fresh = File(Platform.dir, "epg.new.db")
        fresh.delete()
        val tmp = File(Platform.cache, "epg.download")
        val d = connect(fresh, false)
        var count = 0
        try {
            d.createStatement().use { s ->
                s.execute("PRAGMA journal_mode=OFF"); s.execute("PRAGMA synchronous=OFF")
                s.execute("CREATE TABLE p(ch TEXT,start INTEGER,stop INTEGER,title TEXT,low TEXT,descr TEXT)")
                s.execute("CREATE TABLE names(k TEXT PRIMARY KEY,id TEXT)")
                s.execute("CREATE TABLE logos(k TEXT PRIMARY KEY,url TEXT)")
            }
            var lastError: Exception? = null
            for (u in urls) try {
                val c = Links.open(u, 60_000)
                val total = c.contentLengthLong
                c.inputStream.use { i -> FileOutputStream(tmp).use { o ->
                    val b = ByteArray(1 shl 16); var done = 0L
                    while (true) { val n = i.read(b); if (n < 0) break; o.write(b, 0, n); done += n; if (total > 0) progress(1, (done * 100 / total).toInt()) }
                } }
                count += parse(tmp, channels, d) { progress(2, it) }
            } catch (e: Exception) { lastError = e }
            if (count == 0) throw lastError ?: IllegalStateException("empty")
            progress(3, 0)
            d.createStatement().use { s -> s.execute("CREATE INDEX i1 ON p(ch,start)"); s.execute("CREATE INDEX i2 ON p(start)") }
            d.close()
            synchronized(lock) {
                db?.close(); db = null
                file.delete()
                check(fresh.renameTo(file))
                attach(connect(file, true))
            }
            return count
        } finally {
            if (!d.isClosed) d.close()
            tmp.delete()
            fresh.delete()
        }
    }

    fun clear() = synchronized(lock) {
        db?.close(); db = null; keys = emptyMap(); icons = emptyMap(); dropCaches()
        file.delete(); Unit
    }

    private fun parse(f: File, channels: List<Channel>, d: Connection, progress: (Int) -> Unit): Int {
        val want = HashMap<String, Int>()
        for (ch in channels) for (k in keyList(ch)) want[k] = maxOf(want[k] ?: 0, ch.archiveDays)
        val keep = HashMap<String, Int>()
        val done = HashSet<String>()
        d.createStatement().use { s -> s.executeQuery("SELECT DISTINCT id FROM names").use { while (it.next()) done += it.getString(1) } }
        val now = System.currentTimeMillis() / 1000
        val size = f.length().coerceAtLeast(1)
        val used = HashSet<String>()

        d.autoCommit = false
        val insP = d.prepareStatement("INSERT INTO p VALUES(?,?,?,?,?,?)")
        val insN = d.prepareStatement("INSERT OR IGNORE INTO names VALUES(?,?)")
        val insI = d.prepareStatement("INSERT OR IGNORE INTO logos VALUES(?,?)")
        val counter = Counting(FileInputStream(f))
        try {
            unzip(counter).use { input ->
                val xf = XMLInputFactory.newInstance().apply {
                    setProperty(XMLInputFactory.IS_NAMESPACE_AWARE, false)
                    setProperty(XMLInputFactory.SUPPORT_DTD, false)
                    setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
                    setProperty(XMLInputFactory.IS_COALESCING, true)
                }
                val p: XMLStreamReader = xf.createXMLStreamReader(input)
                var chId: String? = null
                var chKeys = ArrayList<String>(); var icon: String? = null
                var progId: String? = null
                var start = 0L; var stop = 0L
                var title: String? = null; var desc: String? = null
                var n = 0
                fun attr(name: String): String? { for (i in 0 until p.attributeCount) if (p.getAttributeLocalName(i) == name) return p.getAttributeValue(i); return null }
                while (p.hasNext()) {
                    val ev = p.next()
                    if (ev == XMLStreamConstants.START_ELEMENT) when (p.localName) {
                        "channel" -> { chId = attr("id")?.lowercase(); chKeys = ArrayList(); icon = null; chId?.let { chKeys += "id:$it" } }
                        "display-name" -> if (chId != null) chKeys += M3u.normalize(p.elementText)
                        "icon" -> if (chId != null && icon == null) icon = attr("src")
                        "programme" -> {
                            if (++n % 4000 == 0) progress((counter.count * 100 / size).toInt().coerceAtMost(100))
                            progId = attr("channel")?.lowercase()?.takeIf { keep.containsKey(it) }
                            progId?.let { id ->
                                start = parseTime(attr("start"))
                                stop = parseTime(attr("stop"))
                                title = null; desc = null
                                if (stop <= start || stop < now - keep[id]!! * 86400L - 6 * 3600 || start > now + 3 * 86400L) progId = null
                            }
                        }
                        "title" -> if (progId != null && title == null) title = p.elementText.trim()
                        "desc" -> if (progId != null && desc == null) desc = p.elementText.trim().take(400)
                    } else if (ev == XMLStreamConstants.END_ELEMENT) when (p.localName) {
                        "channel" -> {
                            val id = chId
                            if (id != null && id !in done) {
                                val hit = chKeys.filter { want.containsKey(it) }
                                if (hit.isNotEmpty()) {
                                    keep[id] = maxOf(keep[id] ?: 0, hit.maxOf { want[it]!! })
                                    for (k in hit) { insN.setString(1, k); insN.setString(2, id); insN.executeUpdate() }
                                    icon?.takeIf { it.startsWith("http") }?.let { for (k in hit) { insI.setString(1, k); insI.setString(2, it); insI.executeUpdate() } }
                                }
                            }
                            chId = null
                        }
                        "programme" -> {
                            val id = progId; val t = title
                            if (id != null && !t.isNullOrEmpty()) {
                                insP.setString(1, id); insP.setLong(2, start); insP.setLong(3, stop)
                                insP.setString(4, t); insP.setString(5, t.lowercase())
                                if (desc.isNullOrEmpty()) insP.setNull(6, java.sql.Types.VARCHAR) else insP.setString(6, desc)
                                insP.executeUpdate(); used += id
                            }
                            progId = null
                        }
                    }
                }
                p.close()
            }
            d.prepareStatement("DELETE FROM names WHERE id=?").use { del -> for (id in keep.keys - used) { del.setString(1, id); del.executeUpdate() } }
            d.commit()
        } catch (e: Exception) { runCatching { d.rollback() }; throw e }
        finally { insP.close(); insN.close(); insI.close(); d.autoCommit = true }
        return used.size
    }

    private class Counting(private val i: InputStream) : InputStream() {
        @Volatile var count = 0L
        override fun read() = i.read().also { if (it >= 0) count++ }
        override fun read(b: ByteArray, o: Int, l: Int) = i.read(b, o, l).also { if (it > 0) count += it }
        override fun close() = i.close()
    }

    private fun unzip(s: InputStream): InputStream {
        val raw = BufferedInputStream(s, 1 shl 16)
        raw.mark(2)
        val gz = raw.read() == 0x1f && raw.read() == 0x8b
        raw.reset()
        return if (gz) BufferedInputStream(GZIPInputStream(raw, 1 shl 16), 1 shl 16) else raw
    }

    companion object {
        private fun keyList(ch: Channel) = listOfNotNull(ch.tvgId?.let { "id:" + it.lowercase() }, ch.tvgName?.let { M3u.normalize(it) }, M3u.normalize(ch.name)).filter { it.isNotEmpty() }.distinct()

        private val epgOne = Regex("^https?://(www\\.)?epg\\.one/")
        fun mirror(url: String) = if ("epg.one" in url) url.replace(epgOne, "https://cdn.epg.one/") else url

        fun indexAt(list: List<Prog>, t: Long): Int {
            var lo = 0; var hi = list.size - 1; var r = -1
            while (lo <= hi) { val m = (lo + hi) / 2; if (list[m].start <= t) { r = m; lo = m + 1 } else hi = m - 1 }
            return if (r >= 0 && t < list[r].stop) r else -1
        }

        fun parseTime(s: String?): Long {
            if (s == null || s.length < 12) return 0
            fun n(a: Int, b: Int): Int { var v = 0; for (i in a until b) { val c = s.getOrNull(i) ?: return 0; if (c !in '0'..'9') return 0; v = v * 10 + (c - '0') }; return v }
            val y = n(0, 4); val mo = n(4, 6); val da = n(6, 8)
            if (y < 1970 || mo !in 1..12 || da !in 1..31) return 0
            var off = 0
            val sg = s.indexOfAny(charArrayOf('+', '-'), 12)
            if (sg >= 0 && sg + 4 < s.length) off = (n(sg + 1, sg + 3) * 3600 + n(sg + 3, sg + 5) * 60) * if (s[sg] == '-') -1 else 1
            val yy = if (mo <= 2) y - 1 else y
            val era = yy / 400; val yoe = yy - era * 400
            val doy = (153 * (mo + if (mo > 2) -3 else 9) + 2) / 5 + da - 1
            val days = era * 146097L + yoe * 365 + yoe / 4 - yoe / 100 + doy - 719468
            return days * 86400 + n(8, 10) * 3600 + n(10, 12) * 60 + (if (s.length >= 14 && s[12].isDigit()) n(12, 14) else 0) - off
        }
    }
}
