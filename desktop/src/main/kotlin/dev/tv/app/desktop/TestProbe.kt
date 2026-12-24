// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.desktop

import dev.tv.app.BuildInfo
import dev.tv.app.Dlog
import dev.tv.app.Platform
import java.awt.Component
import java.awt.Container
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.io.File
import javax.swing.SwingUtilities
import javax.swing.Timer

/**
 * Test builds only: remote checks on a test computer without a person at it.
 * A line in «probe.txt» in the data folder is one command; the window runs it and deletes the file:
 *   shot NAME        — picture of the window into NAME.png (data folder)
 *   key NAME [...]   — key presses (java.awt.event.KeyEvent names without VK_, e.g. DOWN ENTER ESCAPE)
 *   click X Y        — left mouse click in window points
 *   type TEXT        — types text into the focused field
 *   cam [swap|next]  — open or close the camera window; swap camera and channel; next camera
 */
object TestProbe {
    /** «cam» — open or close the camera window (set by Main). */
    var cam: ((String) -> Unit)? = null
    fun start(w: java.awt.Window) {
        if (!BuildInfo.TEST) return
        val f = File(Platform.dir, "probe.txt")
        Timer(300) {
            if (!f.exists()) return@Timer
            val lines = runCatching { f.readLines() }.getOrDefault(emptyList()); f.delete()
            for (l in lines) runCatching { run(w, l.trim()) }.onFailure { Dlog.i("probe '$l' failed: $it") }
        }.start()
    }

    private fun run(w: java.awt.Window, l: String) {
        val p = l.split(' ')
        when (p[0]) {
            "shot" -> shot(w, p.getOrElse(1) { "shot" })
            "cam" -> cam?.invoke(p.getOrElse(1) { "" })
            "key" -> for (k in p.drop(1)) {
                val code = KeyEvent::class.java.getField("VK_$k").getInt(null)
                val t = target(w)
                for (id in listOf(KeyEvent.KEY_PRESSED, KeyEvent.KEY_RELEASED)) t.dispatchEvent(KeyEvent(t, id, System.currentTimeMillis(), 0, code, KeyEvent.CHAR_UNDEFINED))
            }
            "type" -> { val t = target(w); for (c in l.removePrefix("type ")) t.dispatchEvent(KeyEvent(t, KeyEvent.KEY_TYPED, System.currentTimeMillis(), 0, KeyEvent.VK_UNDEFINED, c)) }
            "click" -> {
                val t = target(w); val x = p[1].toInt(); val y = p[2].toInt()
                val pt = SwingUtilities.convertPoint(w, x + w.insets.left, y + w.insets.top, t)
                for (id in listOf(MouseEvent.MOUSE_MOVED, MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED))
                    t.dispatchEvent(MouseEvent(t, id, System.currentTimeMillis(), if (id == MouseEvent.MOUSE_MOVED) 0 else InputEvent.BUTTON1_DOWN_MASK, pt.x, pt.y, 1, false, MouseEvent.BUTTON1))
            }
        }
        Dlog.i("probe: $l")
    }

    private fun layer(c: Component): org.jetbrains.skiko.SkiaLayer? {
        if (c is org.jetbrains.skiko.SkiaLayer) return c
        if (c is Container) for (k in c.components) layer(k)?.let { return it }
        return null
    }
    private fun target(w: java.awt.Window): Component = w.focusOwner ?: layer(w) ?: w

    private fun shot(w: java.awt.Window, name: String) {
        val b = layer(w)?.screenshot() ?: return
        val png = org.jetbrains.skia.Image.makeFromBitmap(b).encodeToData(org.jetbrains.skia.EncodedImageFormat.PNG) ?: return
        File(Platform.dir, "$name.png").writeBytes(png.bytes)
    }
}
