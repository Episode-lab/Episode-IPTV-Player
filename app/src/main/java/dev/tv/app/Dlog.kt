// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/** Журнал событий плеера: в logcat и в файл files/events.log (последние ~300 КБ). Нужен, чтобы разбирать сбои после просмотра. */
object Dlog {
    private var file: File? = null
    private val io = Executors.newSingleThreadExecutor { Thread(it, "dlog").apply { isDaemon = true; priority = Thread.MIN_PRIORITY } }
    private val fmt = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US)
    fun init(ctx: Context) { file = File(ctx.filesDir, "events.log") }
    fun i(msg: String) {
        Log.i("ETV", msg)
        val now = System.currentTimeMillis()
        io.execute {
            val f = file ?: return@execute
            runCatching {
                if (f.length() > 300_000) { val old = File(f.path + ".1"); old.delete(); f.renameTo(old) }
                f.appendText(fmt.format(Date(now)) + " " + msg + "\n")
            }
        }
    }
}
