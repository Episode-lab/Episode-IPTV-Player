// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import java.io.File
import java.util.Properties

/** Where the desktop app keeps its data, and its name. The test build has its own id, name and folder. */
object Platform {
    val windows = System.getProperty("os.name").lowercase().startsWith("windows")
    val name = if (BuildInfo.TEST) "Episode IPTV test" else "Episode IPTV"
    val id = "dev.tv.app." + (if (windows) "windows" else "linux") + if (BuildInfo.TEST) ".test" else ""
    val dir: File by lazy {
        val base = if (windows) File(System.getenv("APPDATA") ?: (System.getProperty("user.home") + "/AppData/Roaming")) else
            File(System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() } ?: (System.getProperty("user.home") + "/.local/share"))
        File(base, if (windows) name else name.lowercase().replace(' ', '-')).also { it.mkdirs() }
    }
    val cache: File by lazy { File(dir, "cache").also { it.mkdirs() } }

    fun open(url: String) { runCatching { java.awt.Desktop.getDesktop().browse(java.net.URI(url)) }.onFailure { runCatching { ProcessBuilder(if (windows) listOf("cmd", "/c", "start", "", url) else listOf("xdg-open", url)).start() } } }
}

/** Small key-value store with the calls of Android SharedPreferences that the app uses. Written to disk at once, atomically. */
class Prefs(private val file: File) {
    private val p = Properties().apply { runCatching { file.inputStream().use { load(it) } } }
    @Synchronized fun getString(k: String, d: String?): String? = p.getProperty(k) ?: d
    @Synchronized fun getInt(k: String, d: Int): Int = p.getProperty(k)?.toIntOrNull() ?: d
    @Synchronized fun getLong(k: String, d: Long): Long = p.getProperty(k)?.toLongOrNull() ?: d
    @Synchronized fun getBoolean(k: String, d: Boolean): Boolean = p.getProperty(k)?.toBooleanStrictOrNull() ?: d
    fun edit() = Editor()
    inner class Editor {
        private val put = LinkedHashMap<String, String?>()
        fun putString(k: String, v: String?) = apply { put[k] = v }
        fun putInt(k: String, v: Int) = apply { put[k] = v.toString() }
        fun putLong(k: String, v: Long) = apply { put[k] = v.toString() }
        fun putBoolean(k: String, v: Boolean) = apply { put[k] = v.toString() }
        fun remove(k: String) = apply { put[k] = null }
        fun apply() = synchronized(this@Prefs) {
            for ((k, v) in put) if (v == null) p.remove(k) else p.setProperty(k, v)
            val tmp = File(file.path + ".tmp")
            runCatching { tmp.outputStream().use { p.store(it, null) }; if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) } }
            Unit
        }
    }
}

/** Event log for faults: data folder/events.log, at most about 1 MB. */
object Dlog {
    private val f by lazy { File(Platform.dir, "events.log") }
    private val fmt = java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US)
    @Synchronized fun i(s: String) {
        val line = "${fmt.format(java.util.Date())} $s\n"
        System.err.print(line)
        runCatching { if (f.length() > 1 shl 20) f.writeText(f.readText().takeLast(1 shl 19)); f.appendText(line) }
    }
}
