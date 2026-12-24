// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import dev.tv.app.Dlog
import dev.tv.app.Platform

/** The screen does not go dark while a channel plays (as FLAG_KEEP_SCREEN_ON on Android). */
object Awake {
    private var lock: Process? = null

    @Composable
    fun watch(on: Boolean) = DisposableEffect(on) { if (on) start(); onDispose { stop() } }

    private fun start() {
        if (lock != null) return
        lock = if (Platform.windows) windows() else linux()
    }

    private fun stop() { lock?.destroy(); lock = null }

    // GNOME and KDE honour the session inhibitor; systemd-inhibit covers the rest
    private fun linux(): Process? {
        val cmds = listOf(
            listOf("gnome-session-inhibit", "--inhibit", "idle", "--reason", "Playing", "--inhibit-only"),
            listOf("systemd-inhibit", "--what=idle", "--who=${Platform.name}", "--why=Playing", "--mode=block", "sleep", "infinity"),
        )
        for (c in cmds) runCatching { return ProcessBuilder(c).redirectErrorStream(true).start().also { Dlog.i("keep awake: ${c[0]}") } }
        return null
    }

    // SetThreadExecutionState lives in kernel32; a small PowerShell loop keeps it set without native code here
    private fun windows(): Process? = runCatching {
        ProcessBuilder("powershell", "-NoProfile", "-WindowStyle", "Hidden", "-Command",
            "\$s='[DllImport(\"kernel32.dll\")]public static extern uint SetThreadExecutionState(uint f);';\$t=Add-Type -MemberDefinition \$s -Name P -Namespace W -PassThru;while(\$true){\$t::SetThreadExecutionState(0x80000003)|Out-Null;Start-Sleep 30}").start()
    }.getOrNull()
}

/** «Open at login»: Linux autostart entry or the Windows Run key. Works for the installed app (jpackage launcher). */
object AutoStart {
    private val exe: String? get() = System.getProperty("jpackage.app-path")?.takeIf { java.io.File(it).exists() }
    fun set(on: Boolean) {
        val path = exe ?: run { Dlog.i("autostart: not an installed app"); return }
        runCatching {
            if (Platform.windows) {
                val key = "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run"
                ProcessBuilder(if (on) listOf("reg", "add", key, "/v", Platform.name, "/t", "REG_SZ", "/d", "\"$path\"", "/f") else listOf("reg", "delete", key, "/v", Platform.name, "/f")).start().waitFor()
            } else {
                val f = java.io.File(System.getProperty("user.home"), ".config/autostart/${Platform.id}.desktop")
                if (on) { f.parentFile.mkdirs(); f.writeText("[Desktop Entry]\nType=Application\nName=${Platform.name}\nExec=\"$path\"\nX-GNOME-Autostart-enabled=true\n") } else f.delete()
            }
            Dlog.i("autostart ${if (on) "on" else "off"}")
        }.onFailure { Dlog.i("autostart failed: ${it.message}") }
    }
}
