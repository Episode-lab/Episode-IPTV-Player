// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

/**
 * Телепрограмма XMLTV. Файл провайдера огромный (сотни мегабайт), поэтому читаем его потоком
 * и складываем в базу только каналы из плейлиста. Все методы вызывать в фоновом потоке.
 */
class Epg(private val ctx: Context) {
    private val file = File(ctx.filesDir, "epg.db")
    @Volatile private var db: SQLiteDatabase? = null
    /** нормализованное название или tvg-id → id в телепрограмме */
    @Volatile private var keys: Map<String, String> = emptyMap()
    /** нормализованное название или tvg-id → ссылка на логотип (есть и у каналов без программы) */
    @Volatile private var icons: Map<String, String> = emptyMap()
    private val lock = Any()
    val isOpen get() = db != null

    fun openExisting(): Boolean = synchronized(lock) {
        if (db != null) return true
        if (!file.exists()) return false
        try { attach(SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)); true }
        catch (e: Exception) { file.delete(); false }
    }

    private fun attach(d: SQLiteDatabase) {
        val k = HashMap<String, String>(); val ic = HashMap<String, String>()
        d.rawQuery("SELECT k,id FROM names", null).use { while (it.moveToNext()) k[it.getString(0)] = it.getString(1) }
        d.rawQuery("SELECT k,url FROM logos", null).use { while (it.moveToNext()) ic[it.getString(0)] = it.getString(1) }
        keys = k; icons = ic; db = d; dropCaches()
    }

    /** Логотип канала: сначала из плейлиста, потом из телепрограммы. */
    // Эти два поиска зовутся при отрисовке каждой строки списка, поэтому ответ помним по каналу.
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
            d.rawQuery("SELECT start,stop,title,descr FROM p WHERE ch=? ORDER BY start", arrayOf(id)).use { c ->
                ArrayList<Prog>(c.count).apply { while (c.moveToNext()) add(Prog(c.getLong(0), c.getLong(1), c.getString(2), c.getString(3))) }
            }
        }
    }

    /** Что идёт сейчас: id телепрограммы → передача. */
    fun nowPlaying(now: Long): Map<String, Prog> = synchronized(lock) {
        val d = db ?: return emptyMap()
        val m = HashMap<String, Prog>()
        d.rawQuery("SELECT ch,start,stop,title FROM p WHERE start BETWEEN ? AND ? AND stop>?", arrayOf("${now - 43200}", "$now", "$now")).use {
            while (it.moveToNext()) m[it.getString(0)] = Prog(it.getLong(1), it.getLong(2), it.getString(3))
        }
        return m
    }

    /** Поиск по названиям передач (регистр букв не важен). */
    fun search(q: String, from: Long, to: Long, limit: Int): List<Pair<String, Prog>> = synchronized(lock) {
        val d = db ?: return emptyList()
        val like = "%" + q.lowercase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%"
        val out = ArrayList<Pair<String, Prog>>()
        d.rawQuery("SELECT ch,start,stop,title,descr FROM p WHERE low LIKE ? ESCAPE '\\' AND start BETWEEN ? AND ? ORDER BY start DESC LIMIT $limit", arrayOf(like, "$from", "$to")).use {
            while (it.moveToNext()) out += it.getString(0) to Prog(it.getLong(1), it.getLong(2), it.getString(3), it.getString(4))
        }
        return out
    }

    /** Скачивает и разбирает телепрограмму. Возвращает число каналов с программой. */
    fun update(urls: List<String>, channels: List<Channel>, progress: (stage: Int, percent: Int) -> Unit): Int {
        val fresh = File(ctx.filesDir, "epg.new.db")
        SQLiteDatabase.deleteDatabase(fresh)
        val tmp = File(ctx.cacheDir, "epg.download")
        val d = SQLiteDatabase.openOrCreateDatabase(fresh, null)
        var count = 0
        try {
            d.rawQuery("PRAGMA journal_mode=OFF", null).use { it.moveToFirst() }
            d.execSQL("PRAGMA synchronous=OFF")
            d.execSQL("CREATE TABLE p(ch TEXT,start INTEGER,stop INTEGER,title TEXT,low TEXT,descr TEXT)")
            d.execSQL("CREATE TABLE names(k TEXT PRIMARY KEY,id TEXT)")
            d.execSQL("CREATE TABLE logos(k TEXT PRIMARY KEY,url TEXT)")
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
            d.execSQL("CREATE INDEX i1 ON p(ch,start)")
            d.execSQL("CREATE INDEX i2 ON p(start)")
            d.close()
            synchronized(lock) {
                db?.close(); db = null
                SQLiteDatabase.deleteDatabase(file)
                check(fresh.renameTo(file))
                attach(SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY))
            }
            return count
        } finally {
            if (d.isOpen) d.close()
            tmp.delete()
            SQLiteDatabase.deleteDatabase(fresh)
        }
    }

    fun clear() = synchronized(lock) {
        db?.close(); db = null; keys = emptyMap(); icons = emptyMap(); dropCaches()
        SQLiteDatabase.deleteDatabase(file); Unit
    }

    private fun parse(f: File, channels: List<Channel>, d: SQLiteDatabase, progress: (Int) -> Unit): Int {
        val want = HashMap<String, Int>()
        for (ch in channels) for (k in keyList(ch)) want[k] = maxOf(want[k] ?: 0, ch.archiveDays)
        val keep = HashMap<String, Int>()
        val done = HashSet<String>()
        d.rawQuery("SELECT DISTINCT id FROM names", null).use { while (it.moveToNext()) done += it.getString(0) }
        val now = System.currentTimeMillis() / 1000
        val size = f.length().coerceAtLeast(1)
        val used = HashSet<String>()

        val insP = d.compileStatement("INSERT INTO p VALUES(?,?,?,?,?,?)")
        val insN = d.compileStatement("INSERT OR IGNORE INTO names VALUES(?,?)")
        val insI = d.compileStatement("INSERT OR IGNORE INTO logos VALUES(?,?)")
        val counter = Counting(FileInputStream(f))
        d.beginTransaction()
        try {
            unzip(counter).use { input ->
                val p = Xml.newPullParser()
                p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                p.setInput(input, null)
                var chId: String? = null
                var chKeys = ArrayList<String>(); var icon: String? = null
                var progId: String? = null
                var start = 0L; var stop = 0L
                var title: String? = null; var desc: String? = null
                var n = 0
                var ev = p.eventType
                while (ev != XmlPullParser.END_DOCUMENT) {
                    if (ev == XmlPullParser.START_TAG) when (p.name) {
                        "channel" -> { chId = p.getAttributeValue(null, "id")?.lowercase(); chKeys = ArrayList(); icon = null; chId?.let { chKeys += "id:$it" } }
                        "display-name" -> if (chId != null) chKeys += M3u.normalize(p.nextText())
                        "icon" -> if (chId != null && icon == null) icon = p.getAttributeValue(null, "src")
                        "programme" -> {
                            if (++n % 4000 == 0) progress((counter.count * 100 / size).toInt().coerceAtMost(100))
                            progId = p.getAttributeValue(null, "channel")?.lowercase()?.takeIf { keep.containsKey(it) }
                            progId?.let { id ->
                                start = parseTime(p.getAttributeValue(null, "start"))
                                stop = parseTime(p.getAttributeValue(null, "stop"))
                                title = null; desc = null
                                if (stop <= start || stop < now - keep[id]!! * 86400L - 6 * 3600 || start > now + 3 * 86400L) progId = null
                            }
                        }
                        "title" -> if (progId != null && title == null) title = p.nextText().trim()
                        "desc" -> if (progId != null && desc == null) desc = p.nextText().trim().take(400)
                    } else if (ev == XmlPullParser.END_TAG) when (p.name) {
                        "channel" -> {
                            val id = chId
                            if (id != null && id !in done) {
                                val hit = chKeys.filter { want.containsKey(it) }
                                if (hit.isNotEmpty()) {
                                    keep[id] = maxOf(keep[id] ?: 0, hit.maxOf { want[it]!! })
                                    for (k in hit) { insN.bindString(1, k); insN.bindString(2, id); insN.executeInsert() }
                                    icon?.takeIf { it.startsWith("http") }?.let { for (k in hit) { insI.bindString(1, k); insI.bindString(2, it); insI.executeInsert() } }
                                }
                            }
                            chId = null
                        }
                        "programme" -> {
                            val id = progId; val t = title
                            if (id != null && !t.isNullOrEmpty()) {
                                insP.bindString(1, id); insP.bindLong(2, start); insP.bindLong(3, stop)
                                insP.bindString(4, t); insP.bindString(5, t.lowercase())
                                if (desc.isNullOrEmpty()) insP.bindNull(6) else insP.bindString(6, desc!!)
                                insP.executeInsert(); used += id
                            }
                            progId = null
                        }
                    }
                    ev = p.next()
                }
            }
            // канал мог совпасть с «пустой» записью телепрограммы — такие имена убираем
            for (id in keep.keys - used) d.delete("names", "id=?", arrayOf(id))
            d.setTransactionSuccessful()
        } finally { d.endTransaction() }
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

        /** Основной сайт epg.one часто недоступен, те же картинки лежат на его зеркале. */
        private val epgOne = Regex("^https?://(www\\.)?epg\\.one/")
        fun mirror(url: String) = if ("epg.one" in url) url.replace(epgOne, "https://cdn.epg.one/") else url

        /** Индекс передачи, идущей в момент t, или -1. */
        fun indexAt(list: List<Prog>, t: Long): Int {
            var lo = 0; var hi = list.size - 1; var r = -1
            while (lo <= hi) { val m = (lo + hi) / 2; if (list[m].start <= t) { r = m; lo = m + 1 } else hi = m - 1 }
            return if (r >= 0 && t < list[r].stop) r else -1
        }

        /** «20261201203000 +0300» → секунды Unix. Без смещения считаем UTC. */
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
