// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.data

import java.io.File
import java.io.FileNotFoundException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.URL
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.Locale
import javax.net.ssl.SSLException

/** Файл обновления в релизе на GitHub. sha256 — из поля digest, если GitHub его дал. */
data class UpdAsset(val name: String, val url: String, val size: Long, val sha256: String?)

/** Последний релиз: номер, короткое описание, страница и подходящий этой сборке файл (или null). */
data class UpdRelease(val tag: String, val notes: String, val page: String, val asset: UpdAsset?)

class UpdateError(val kind: Kind, val code: Int = 0) : Exception("$kind $code") {
    enum class Kind { NET, TLS, RATE, HTTP, NO_RELEASE, NO_ASSET, BAD_DATA, SIZE, DIGEST, SPACE, CANCELLED }
}

/** Логика проверки обновлений без Android: её проверяют юнит-тесты. */
object UpdateLogic {
    const val REPO = "Episode-lab/IPTV-Player-Toolkit"
    const val API = "https://api.github.com/repos/$REPO/releases/latest"
    const val PAGE = "https://github.com/$REPO/releases/latest"

    private val tagRx = Regex("""^\s*[vV]?(\d{1,6}(?:\.\d{1,6}){0,3})([A-Za-z]{0,4})\s*$""")

    /** «v1.2», «1.2.0», «v1.2c» → [1, 2] / [1, 2, 0] / [1, 2]. Буква в конце (c — сборка с камерой) не влияет на номер. Мусор → null. */
    fun parse(tag: String?): List<Int>? {
        val m = tagRx.matchEntire(tag ?: return null) ?: return null
        return m.groupValues[1].split('.').map { it.toInt() }
    }

    /** Сравнение номеров: недостающие части считаются нулями (1.2 == 1.2.0). */
    fun compare(a: List<Int>, b: List<Int>): Int {
        for (i in 0 until maxOf(a.size, b.size)) {
            val c = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }

    /** true, только если оба номера понятны и номер релиза больше номера приложения. */
    fun isNewer(remote: String?, local: String?): Boolean {
        val r = parse(remote) ?: return false
        val l = parse(local) ?: return false
        return compare(r, l) > 0
    }

    /** Имена файлов по сборке. Старые имена (ETV.apk) нужны для релиза v1.1. */
    fun assetNames(cam: Boolean): List<String> =
        if (cam) listOf("Episode-IPTV-cam.apk", "ETV-cam.apk") else listOf("Episode-IPTV.apk", "ETV.apk")

    /** Индекс подходящего файла в списке имён или -1. Порядок предпочтения — как в assetNames. */
    fun pickAsset(names: List<String>, cam: Boolean): Int {
        for (want in assetNames(cam)) { val i = names.indexOfFirst { it.equals(want, ignoreCase = true) }; if (i >= 0) return i }
        return -1
    }

    /** «sha256:ABC…» → «abc…» (64 шестнадцатеричных знака), иначе null. */
    fun sha256Of(digest: String?): String? {
        val d = digest?.trim() ?: return null
        if (!d.startsWith("sha256:", ignoreCase = true)) return null
        val h = d.substring(7).lowercase(Locale.US)
        return h.takeIf { it.length == 64 && it.all { c -> c in '0'..'9' || c in 'a'..'f' } }
    }

    /** Короткое описание релиза из Markdown: без разметки, не длиннее max знаков. */
    fun shortNotes(body: String?, max: Int = 600): String {
        val t = (body ?: "").replace("\r", "").lines()
            .map { it.trim().removePrefix("#").removePrefix("#").removePrefix("#").trim().replace("**", "").replace("`", "") }
            .filter { it.isNotEmpty() }.joinToString("\n")
        return if (t.length <= max) t else t.take(max).substringBeforeLast('\n', t.take(max)).trimEnd() + "…"
    }

    /** 45 634 567 → «43.5 MB». */
    fun sizeText(bytes: Long): String = if (bytes <= 0) "" else String.format(Locale.US, "%.1f MB", bytes / 1048576.0)

    /** Повторная автопроверка: не чаще раза в сутки и не раньше, чем кончится «напомнить позже». */
    fun dueAuto(now: Long, lastCheck: Long, snoozeUntil: Long): Boolean =
        now >= snoozeUntil && (now - lastCheck >= DAY || now < lastCheck)

    const val DAY = 24 * 3600_000L
}

/** Запросы к GitHub. Передаётся только заголовок User-Agent с номером версии; ничего о пользователе и устройстве. */
object UpdateNet {
    private fun conn(url: String, ua: String, accept: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000; readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", ua)
            setRequestProperty("Accept", accept)
        }

    /** Ошибки сети — в понятные виды. */
    fun <T> guard(f: () -> T): T = try { f() } catch (e: UpdateError) { throw e } catch (e: Exception) { throw map(e) }

    fun map(e: Throwable): UpdateError = when (e) {
        is SSLException -> UpdateError(UpdateError.Kind.TLS)
        is UnknownHostException, is ConnectException, is NoRouteToHostException, is InterruptedIOException, is SocketException -> UpdateError(UpdateError.Kind.NET)
        is org.json.JSONException -> UpdateError(UpdateError.Kind.BAD_DATA)
        else -> if (e.cause is java.security.cert.CertificateException || e is java.security.GeneralSecurityException) UpdateError(UpdateError.Kind.TLS) else UpdateError(UpdateError.Kind.NET)
    }

    fun latest(ua: String, cam: Boolean): UpdRelease = guard {
        val c = conn(UpdateLogic.API, ua, "application/vnd.github+json")
        try {
            val code = c.responseCode
            if (code == 404) throw UpdateError(UpdateError.Kind.NO_RELEASE)
            if (code == 429 || code == 403 && (c.getHeaderField("X-RateLimit-Remaining") == "0" || c.getHeaderField("Retry-After") != null)) throw UpdateError(UpdateError.Kind.RATE, code)
            if (code !in 200..299) throw UpdateError(UpdateError.Kind.HTTP, code)
            val text = c.inputStream.use { String(Links.readAll(it), Charsets.UTF_8) }
            val o = org.json.JSONObject(text)
            val tag = o.optString("tag_name")
            if (UpdateLogic.parse(tag) == null) throw UpdateError(UpdateError.Kind.BAD_DATA)
            val arr = o.optJSONArray("assets") ?: org.json.JSONArray()
            val list = List(arr.length()) { arr.getJSONObject(it) }
            val i = UpdateLogic.pickAsset(list.map { it.optString("name") }, cam)
            val asset = if (i < 0) null else list[i].let {
                UpdAsset(it.optString("name"), it.optString("browser_download_url"), it.optLong("size"), UpdateLogic.sha256Of(it.optString("digest").takeIf { d -> d.isNotEmpty() }))
            }?.takeIf { it.url.startsWith("https://") && it.size > 0 }
            UpdRelease(tag, UpdateLogic.shortNotes(o.optString("body")), o.optString("html_url").takeIf { it.startsWith("https://github.com/") } ?: UpdateLogic.PAGE, asset)
        } finally { c.disconnect() }
    }

    /** Скачивает файл, проверяет размер и SHA-256 (если известна). При ошибке файл удаляется. */
    fun download(a: UpdAsset, dest: File, ua: String, progress: (Long) -> Unit, cancelled: () -> Boolean): Unit = guard {
        dest.parentFile?.mkdirs()
        if ((dest.parentFile ?: dest).usableSpace < a.size + 20L * 1048576) throw UpdateError(UpdateError.Kind.SPACE)
        val tmp = File(dest.path + ".part")
        val c = conn(a.url, ua, "application/octet-stream")
        try {
            val code = c.responseCode
            if (code == 404) throw UpdateError(UpdateError.Kind.NO_ASSET)
            if (code !in 200..299) throw UpdateError(UpdateError.Kind.HTTP, code)
            val md = MessageDigest.getInstance("SHA-256")
            var got = 0L
            c.inputStream.use { inp ->
                tmp.outputStream().use { out ->
                    val b = ByteArray(1 shl 16)
                    while (true) {
                        if (cancelled()) throw UpdateError(UpdateError.Kind.CANCELLED)
                        val n = inp.read(b); if (n < 0) break
                        got += n
                        if (got > a.size) throw UpdateError(UpdateError.Kind.SIZE)
                        md.update(b, 0, n); out.write(b, 0, n); progress(got)
                    }
                }
            }
            if (got != a.size) throw UpdateError(UpdateError.Kind.SIZE)
            val hex = md.digest().joinToString("") { "%02x".format(it) }
            if (a.sha256 != null && hex != a.sha256) throw UpdateError(UpdateError.Kind.DIGEST)
            dest.delete()
            if (!tmp.renameTo(dest)) throw FileNotFoundException(dest.path)
        } catch (e: Throwable) { tmp.delete(); throw e } finally { c.disconnect() }
    }
}
