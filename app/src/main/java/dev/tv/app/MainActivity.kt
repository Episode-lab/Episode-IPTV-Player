// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.WindowCompat
import dev.tv.app.ui.Root
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    private val app get() = (application as App).state
    private var hx = -1f
    private var hy = 0f
    private var swallowUp = false
    val screenMode by lazy { ScreenMode(this) }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        (application as App).remotePlatform.activity = java.lang.ref.WeakReference(this)
        // окно на весь экран, отступы считаем сами: так экраны с полями ввода знают высоту клавиатуры (см. Root)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            // экран не гаснет, только пока идёт просмотр
            val watching = app.player.channel != null && !app.player.paused
            LaunchedEffect(watching) { if (watching) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            // режим экрана меняем только для просмотра на весь экран; после остановки возвращаем обычный
            val full = app.screen == Screen.Player || app.screen == Screen.Home && app.settings.layout == HomeLayout.VIDEO
            val video = app.player.video
            LaunchedEffect(video, full, app.settings.autoScreen, app.player.channel == null) {
                if (app.player.channel == null) screenMode.apply(null, app.settings.autoScreen)
                else if (full && video != null) screenMode.apply(video, app.settings.autoScreen)
            }
            Root(app) { app.player.stop(); finish() }
        }
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }

    // первое нажатие при предупреждении «Вы ещё смотрите?» только закрывает его
    private var lastRepeat = 0L
    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (app.touch()) { swallowUp = true; return true }
        if (swallowUp) { if (e.action == KeyEvent.ACTION_UP) swallowUp = false; return true }
        // Кнопку держат, а экран не успевает: устаревшие повторы пропускаем, иначе очередь растёт и система закрывает приложение как зависшее.
        if (e.action == KeyEvent.ACTION_DOWN && e.repeatCount > 0) {
            val now = android.os.SystemClock.uptimeMillis()
            if (now - e.eventTime > 120 || now - lastRepeat < 70) return true
            lastRepeat = now
        }
        if (app.keyHook?.invoke(e) == true) return true
        return super.dispatchKeyEvent(e)
    }

    override fun dispatchTouchEvent(e: MotionEvent): Boolean {
        if (app.touch()) { swallowUp = true }
        if (swallowUp) { if (e.actionMasked == MotionEvent.ACTION_UP || e.actionMasked == MotionEvent.ACTION_CANCEL) swallowUp = false; return true }
        return super.dispatchTouchEvent(e)
    }

    override fun dispatchGenericMotionEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_HOVER_MOVE || e.actionMasked == MotionEvent.ACTION_HOVER_ENTER) {
            // аэропульт на столе слегка дрожит: считаем только заметное движение
            if (hx < 0) { hx = e.x; hy = e.y } else if (abs(e.x - hx) + abs(e.y - hy) > 40) { hx = e.x; hy = e.y; app.touch() }
        } else app.touch()
        return super.dispatchGenericMotionEvent(e)
    }

    override fun onStart() { super.onStart(); app.touch(); app.uiStarted(); app.player.wake(); app.cam.wake() }
    override fun onStop() { super.onStop(); app.uiStopped(); app.player.suspend(); app.cam.suspend() }
}
