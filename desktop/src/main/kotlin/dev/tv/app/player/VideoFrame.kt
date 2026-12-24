// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.player

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Rect
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.BufferFormat
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.BufferFormatCallback
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.RenderCallback
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.format.RV32BufferFormat
import java.nio.ByteBuffer
import javax.swing.SwingUtilities

/**
 * VLC writes each decoded picture here (its own thread); the window draws the latest one with Compose,
 * so panels and menus can lie over the video with any transparency.
 */
class VideoFrame {
    /** Grows with every new picture: the video view redraws. */
    var version by mutableIntStateOf(0); private set
    var aspect by mutableStateOf(Aspect.FIT)
    /** Picture is translucent (camera window with panel transparency). */
    var alpha by mutableStateOf(1f)

    private val lock = Any()
    private var data = ByteArray(0)
    private var w = 0
    private var h = 0
    private var fresh = false
    @Volatile private var posted = false
    private var image: Image? = null
    /** Size of the stream picture now playing (before scaling to the window). */
    @Volatile var source: Pair<Int, Int>? = null; private set
    private var frames = 0
    private var since = System.currentTimeMillis()
    val hasPicture get() = image != null || synchronized(lock) { fresh }

    companion object {
        @Volatile private var limitW = 1920
        @Volatile private var limitH = 1080
        /** Keeps the largest picture size equal to the window size in screen pixels. */
        fun follow(win: java.awt.Window) {
            fun take() {
                val t = win.graphicsConfiguration?.defaultTransform
                limitW = maxOf(320, (win.width * (t?.scaleX ?: 1.0)).toInt())
                limitH = maxOf(180, (win.height * (t?.scaleY ?: 1.0)).toInt())
            }
            take()
            win.addComponentListener(object : java.awt.event.ComponentAdapter() { override fun componentResized(e: java.awt.event.ComponentEvent) = take() })
        }
    }

    val format = object : BufferFormatCallback {
        override fun getBufferFormat(sourceWidth: Int, sourceHeight: Int): BufferFormat {
            // VLC scales the picture to the window size at once: less colour conversion, copying and drawing
            val k = minOf(1f, limitW.toFloat() / sourceWidth, limitH.toFloat() / sourceHeight)
            val bw = (sourceWidth * k).toInt() and 1.inv(); val bh = (sourceHeight * k).toInt() and 1.inv()
            synchronized(lock) { w = bw; h = bh }
            source = sourceWidth to sourceHeight
            dev.tv.app.Dlog.i("video ${sourceWidth}×$sourceHeight → $bw×$bh")
            return RV32BufferFormat(bw, bh)
        }
        override fun newFormatSize(bufferWidth: Int, bufferHeight: Int, displayWidth: Int, displayHeight: Int) {}
        override fun allocatedBuffers(buffers: Array<out ByteBuffer>) {}
    }

    val render = object : RenderCallback {
        override fun lock(mediaPlayer: MediaPlayer) {}
        override fun unlock(mediaPlayer: MediaPlayer) {}
        override fun display(mediaPlayer: MediaPlayer, nativeBuffers: Array<out ByteBuffer>, bufferFormat: BufferFormat, displayWidth: Int, displayHeight: Int) {
            val b = nativeBuffers[0]
            synchronized(lock) {
                val n = w * h * 4
                if (n <= 0 || b.capacity() < n) return
                if (data.size != n) data = ByteArray(n)
                b.rewind(); b.get(data, 0, n); fresh = true
            }
            if (dev.tv.app.BuildInfo.TEST) {   // test builds: pictures per second into the log
                frames++
                val t = System.currentTimeMillis()
                if (t - since >= 10_000) { dev.tv.app.Dlog.i("fps ${frames * 1000 / (t - since)} (${w}×$h)"); frames = 0; since = t }
            }
            if (!posted) { posted = true; SwingUtilities.invokeLater { posted = false; version++ } }
        }
    }

    /** No picture until the next stream starts. */
    fun clear() { source = null; SwingUtilities.invokeLater { synchronized(lock) { fresh = false }; image?.close(); image = null; version++ } }

    private fun take(): Image? {
        synchronized(lock) {
            if (fresh && w > 0 && h > 0) {
                fresh = false
                image?.close()
                image = Image.makeRaster(ImageInfo(w, h, ColorType.BGRA_8888, ColorAlphaType.OPAQUE), data, w * 4)
            }
        }
        return image
    }

    fun draw(d: DrawScope) {
        val img = take() ?: return
        val sw = img.width.toFloat(); val sh = img.height.toFloat()
        val bw = d.size.width; val bh = d.size.height
        if (bw <= 0 || bh <= 0) return
        // picture proportions: from the stream, or forced 16:9 / 4:3
        val ratio = when (aspect) { Aspect.R16_9 -> 16f / 9; Aspect.R4_3 -> 4f / 3; else -> sw / sh }
        val dst: Rect = when (aspect) {
            Aspect.FILL -> Rect.makeWH(bw, bh)
            Aspect.ZOOM -> { val k = maxOf(bw / ratio, bh); val ww = k * ratio; Rect.makeXYWH((bw - ww) / 2, (bh - k) / 2, ww, k) }
            else -> { val k = minOf(bw / ratio, bh); val ww = k * ratio; Rect.makeXYWH((bw - ww) / 2, (bh - k) / 2, ww, k) }
        }
        d.drawIntoCanvas { c ->
            val paint = org.jetbrains.skia.Paint().apply { if (alpha < 1f) this.alpha = (alpha * 255).toInt() }
            c.nativeCanvas.save()
            c.nativeCanvas.clipRect(Rect.makeWH(bw, bh))
            c.nativeCanvas.drawImageRect(img, Rect.makeWH(sw, sh), dst, org.jetbrains.skia.SamplingMode.LINEAR, paint, true)
            c.nativeCanvas.restore()
        }
    }
}

@Composable
fun VideoView(f: VideoFrame, modifier: Modifier) {
    Canvas(modifier) { f.version; f.draw(this) }
}
