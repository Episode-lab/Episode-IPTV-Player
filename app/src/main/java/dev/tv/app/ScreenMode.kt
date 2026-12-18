// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import android.app.Activity
import android.view.Display
import dev.tv.app.player.VideoMode
import kotlin.math.abs
import kotlin.math.roundToInt

/** OFF — не трогать экран; RES — 4K-каналы выводить в 4K; FULL — ещё и подбирать частоту кадров. */
enum class AutoScreen { OFF, RES, FULL }

/** Просит телевизор перейти в режим, подходящий видео. После просмотра возвращает обычный режим. */
class ScreenMode(private val act: Activity) {
    class Mode(val id: Int, val w: Int, val h: Int, val hz: Float)

    private var base: Mode? = null

    @Suppress("DEPRECATION")
    private val display: Display get() = act.windowManager.defaultDisplay

    fun apply(v: VideoMode?, auto: AutoScreen) {
        val cur = display.mode.let { Mode(it.modeId, it.physicalWidth, it.physicalHeight, it.refreshRate) }
        if (base == null) base = cur
        val id = if (v == null || auto == AutoScreen.OFF) 0
        else pick(display.supportedModes.map { Mode(it.modeId, it.physicalWidth, it.physicalHeight, it.refreshRate) }, base!!, v, auto)?.id ?: 0
        val lp = act.window.attributes
        if (lp.preferredDisplayModeId != id) { lp.preferredDisplayModeId = id; act.window.attributes = lp }
    }

    /** Есть ли из чего выбирать: многие приставки сообщают приложениям только один режим. */
    val canSwitch get() = display.supportedModes.size > 1

    companion object {
        fun pick(all: List<Mode>, base: Mode, v: VideoMode, auto: AutoScreen): Mode? {
            val uhd = v.w > 2600 || v.h > 1500
            // обычные каналы смотрим в режиме, который выбран на приставке
            val h = if (uhd) 2160 else base.h
            val same = all.filter { it.h == h && (it.w == h * 16 / 9) }.ifEmpty { return null }
            val keep = same.minByOrNull { abs(it.hz - base.hz) }
            if (auto != AutoScreen.FULL || v.fps < 10) return keep
            // частота экрана должна быть кратна частоте видео: 25 → 50, 23.976 → 24 и так далее
            fun fits(m: Mode): Boolean { val k = (m.hz / v.fps).roundToInt(); return k >= 1 && abs(m.hz - v.fps * k) < 0.1f * k }
            return same.filter { fits(it) }.maxByOrNull { it.hz } ?: keep
        }
    }
}
