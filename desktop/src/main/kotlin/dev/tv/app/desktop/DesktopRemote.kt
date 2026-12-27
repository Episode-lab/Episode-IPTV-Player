// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.desktop

import android.view.KeyEvent as Remote
import dev.tv.app.AppState
import dev.tv.app.BuildInfo
import dev.tv.app.Dlog
import dev.tv.app.Platform
import java.awt.Window
import java.awt.event.KeyEvent
import javax.swing.SwingUtilities

/** Phone remote, desktop side: remote keys become key presses in the player window, like the keyboard. */
class DesktopRemote(private val app: AppState) : dev.tv.app.remote.RemotePlatform {
    override val platform = if (Platform.windows) "windows" else "linux"
    override val version: String = BuildInfo.VERSION.removePrefix("v")
    override val test: Boolean get() = BuildInfo.TEST
    @Volatile var window: Window? = null
    private var muted = -1

    override fun deviceName(): String =
        System.getenv("COMPUTERNAME")?.takeIf { it.isNotBlank() }
            ?: runCatching { java.io.File("/etc/hostname").readText().trim() }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: runCatching { java.net.InetAddress.getLocalHost().hostName }.getOrNull() ?: "PC"

    /** Android key code → window key (the same keys Keys in Main.kt turns back into remote keys). */
    private fun vk(code: Int): Int? = when (code) {
        Remote.KEYCODE_DPAD_UP -> KeyEvent.VK_UP; Remote.KEYCODE_DPAD_DOWN -> KeyEvent.VK_DOWN
        Remote.KEYCODE_DPAD_LEFT -> KeyEvent.VK_LEFT; Remote.KEYCODE_DPAD_RIGHT -> KeyEvent.VK_RIGHT
        Remote.KEYCODE_DPAD_CENTER -> KeyEvent.VK_ENTER; Remote.KEYCODE_BACK -> KeyEvent.VK_ESCAPE
        Remote.KEYCODE_MENU -> KeyEvent.VK_M; Remote.KEYCODE_MEDIA_PLAY_PAUSE -> KeyEvent.VK_SPACE
        Remote.KEYCODE_MEDIA_REWIND -> KeyEvent.VK_COMMA; Remote.KEYCODE_MEDIA_FAST_FORWARD -> KeyEvent.VK_PERIOD
        else -> null
    }

    override fun key(code: Int, long: Boolean) {
        val w = window ?: return
        val k = vk(code) ?: return
        val target = w.mostRecentFocusOwner ?: w
        val ch = if (k == KeyEvent.VK_ENTER) '\n' else if (k == KeyEvent.VK_SPACE) ' ' else KeyEvent.CHAR_UNDEFINED
        fun send(id: Int) = target.dispatchEvent(KeyEvent(target, id, System.currentTimeMillis(), 0, k, ch))
        send(KeyEvent.KEY_PRESSED)
        if (long) send(KeyEvent.KEY_PRESSED)
        send(KeyEvent.KEY_RELEASED)
    }

    override fun ui(block: () -> Unit) = SwingUtilities.invokeLater { runCatching(block).onFailure { Dlog.i("remote cmd: $it") } }

    /** VLC on the PC has its own volume: mute keeps the old level to bring it back. */
    override fun mute(): Boolean {
        val v = app.player.volume
        if (muted < 0 && v > 0) { muted = v; app.player.changeVolume(0) } else { app.player.changeVolume(if (muted > 0) muted else 50); muted = -1 }
        return true
    }

    override fun log(s: String) = Dlog.i(s)
}
