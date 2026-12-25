// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import dev.tv.app.Platform
import dev.tv.app.data.Links
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

// Desktop side of the shared UI kit (Kit.kt). The Android app has its own Platform.kt.

private val manropeBytes: ByteArray? = Thread.currentThread().contextClassLoader.getResourceAsStream("manrope.ttf")?.use { it.readBytes() }

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Manrope: FontFamily = manropeBytes?.let { b ->
    FontFamily(listOf(FontWeight.Normal to 450, FontWeight.SemiBold to 650, FontWeight.Bold to 780).map { (w, v) ->
        Font("manrope-$v", b, w, FontStyle.Normal, FontVariation.Settings(FontVariation.weight(v)))
    })
} ?: FontFamily.SansSerif

/** How many times a held key has repeated (counted by the window, see desktop/Keys.kt). */
/** Only VLC on a computer. */
const val ENGINE_CHOICE = false

/** VLC on a computer gives no list of video tracks, so the player menu has no «Quality» item. */
const val QUALITY_CHOICE = false

fun repeatCount(@Suppress("UNUSED_PARAMETER") e: KeyEvent): Int = KeyRepeat.count

object KeyRepeat { @Volatile var count = 0 }

// ---------- channel logos: small pictures, memory and disk cache ----------
private object Logos {
    val mem = object : LinkedHashMap<String, ImageBitmap>(64, 0.75f, true) { override fun removeEldestEntry(e: MutableMap.MutableEntry<String, ImageBitmap>) = size > 400 }
    val failed = HashSet<String>()
    val dir by lazy { File(Platform.cache, "logos").also { it.mkdirs() } }
    val net = Semaphore(6)
    fun key(u: String) = MessageDigest.getInstance("SHA-1").digest(u.toByteArray()).joinToString("") { "%02x".format(it) }

    suspend fun load(u: String): ImageBitmap? = withContext(Dispatchers.IO) {
        val f = File(dir, key(u))
        val bytes = if (f.exists() && f.length() > 0) f.readBytes() else net.withPermit {
            runCatching { val c = Links.open(u, 15_000); try { c.inputStream.use { Links.readAll(it) } } finally { c.disconnect() } }.getOrNull()
                ?.takeIf { it.size in 1..(2 shl 20) }?.also { runCatching { f.writeBytes(it) } }
        } ?: return@withContext null
        runCatching {
            val img = org.jetbrains.skia.Image.makeFromEncoded(bytes)
            // logos are drawn small: keep at most 192×144 in memory
            val k = minOf(1f, 192f / img.width, 144f / img.height)
            if (k >= 1f) img.toComposeImageBitmap() else {
                val w = (img.width * k).toInt().coerceAtLeast(1); val h = (img.height * k).toInt().coerceAtLeast(1)
                val s = org.jetbrains.skia.Surface.makeRasterN32Premul(w, h)
                s.canvas.drawImageRect(img, org.jetbrains.skia.Rect.makeWH(w.toFloat(), h.toFloat()))
                s.makeImageSnapshot().toComposeImageBitmap().also { img.close(); s.close() }
            }
        }.getOrNull()
    }
}

private val empty = ColorPainter(androidx.compose.ui.graphics.Color.Transparent)

/** Channel logo: painter and whether the picture has loaded; null without a link. */
@Composable
fun logoPainter(url: String?): Pair<Painter, Boolean>? {
    if (url == null) return null
    var img by remember(url) { mutableStateOf(synchronized(Logos.mem) { Logos.mem[url] }) }
    LaunchedEffect(url) {
        if (img == null && url !in Logos.failed) {
            val r = Logos.load(url)
            if (r == null) Logos.failed += url else { synchronized(Logos.mem) { Logos.mem[url] = r }; img = r }
        }
    }
    val i = img ?: return empty to false
    return remember(i) { BitmapPainter(i) } to true
}
