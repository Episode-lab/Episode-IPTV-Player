// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.remote

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import dev.tv.app.BuildConfig
import dev.tv.app.Dlog
import dev.tv.app.MainActivity
import java.lang.ref.WeakReference

/** Пульт на телефоне, сторона Android: нажатия идут в открытый экран плеера, как с пульта приставки. */
class AndroidRemote(private val ctx: Context) : RemotePlatform {
    override val platform = "android"
    override val test: Boolean get() = BuildConfig.APPLICATION_ID.endsWith(".test") || BuildConfig.VERSION_NAME.endsWith("-beta")
    override val version: String = BuildConfig.VERSION_NAME.removePrefix("v")
    private val main = Handler(Looper.getMainLooper())
    @Volatile var activity: WeakReference<MainActivity>? = null

    override fun deviceName(): String =
        runCatching { android.provider.Settings.Global.getString(ctx.contentResolver, "device_name") }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: Build.MODEL.ifBlank { "Android" }

    override fun key(code: Int, long: Boolean) {
        val a = activity?.get() ?: return
        val t = SystemClock.uptimeMillis()
        a.dispatchKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, code, 0))
        if (long) { val t2 = SystemClock.uptimeMillis(); a.dispatchKeyEvent(KeyEvent(t, t2, KeyEvent.ACTION_DOWN, code, 1)) }
        a.dispatchKeyEvent(KeyEvent(t, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, code, 0))
    }

    override fun ui(block: () -> Unit) { main.post { runCatching(block).onFailure { Dlog.i("remote cmd: $it") } } }

    override fun mute(): Boolean {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, AudioManager.FLAG_SHOW_UI)
        return true
    }

    override fun log(s: String) = Dlog.i(s)
}
