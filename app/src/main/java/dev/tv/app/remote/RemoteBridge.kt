// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.remote

import android.view.KeyEvent
import dev.tv.app.AppState
import dev.tv.app.Screen
import dev.tv.app.ui.Accents
import dev.tv.app.ui.lang
import org.json.JSONObject
import java.util.UUID

/**
 * Что платформа даёт мосту пульта: имя устройства, нажатие кнопки пульта приставки, поток интерфейса.
 * Код кнопки — как у Android (KeyEvent.KEYCODE_*); на ПК платформа переводит его в клавишу окна.
 */
interface RemotePlatform {
    val platform: String
    val version: String
    fun deviceName(): String
    /** Нажать и отпустить кнопку; long — долгое нажатие (повтор, затем отпускание). */
    fun key(code: Int, long: Boolean)
    fun ui(block: () -> Unit)
    /** Без звука / со звуком; false — платформа не умеет. */
    fun mute(): Boolean
    fun log(s: String)
    /** Пробная сборка: только в ней пульт показывает расширенный режим (решение Шефа: в 1.4 — бесплатный пульт в браузере). */
    val test: Boolean get() = false
}

/** Пульт на телефоне: сервер + команды плеера + состояние для телефона. Общий для Android и ПК. */
class RemoteBridge(private val app: AppState, private val p: RemotePlatform) : RemoteHost {
    val server = RemoteServer(this)

    /** Постоянный id плеера: пульт по нему узнаёт плеер после смены адреса. */
    private val id: String = app.prefGet("remoteId") ?: UUID.randomUUID().toString().also { app.prefPut("remoteId", it) }

    fun apply(on: Boolean) { if (on) server.start() else server.stop() }

    override fun player(): JSONObject = JSONObject().put("id", id).put("name", p.deviceName()).put("version", p.version).put("platform", p.platform)
    override fun lang(): String = lang.code
    override fun theme(): JSONObject {
        val c = Accents[app.settings.accent.coerceIn(Accents.indices)]
        val hex = "#%02X%02X%02X".format((c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
        return JSONObject().put("accent", hex).put("dark", true)
    }

    override fun state(): JSONObject {
        val pl = app.player
        val ch = pl.channel
        val prog = if (ch != null) pl.program else null
        val screen = when (val s = app.screen) {
            Screen.Home -> "home"; Screen.Player -> "player"; Screen.Search -> "search"; Screen.Settings -> "settings"
            is Screen.Guide -> if (s.archiveOnly) "archive" else "guide"
            else -> "other"
        }
        val cam = if (!app.cam.enabled || !app.settings.camOn) "none" else if (app.cam.shown) "on" else "off"
        return JSONObject().put("screen", screen)
            .put("channel", ch?.let { JSONObject().put("id", it.id).put("num", it.num).put("name", it.name) } ?: JSONObject.NULL)
            .put("program", prog?.let { JSONObject().put("title", it.title).put("start", it.start).put("stop", it.stop) } ?: JSONObject.NULL)
            .put("live", ch == null || pl.atLive).put("paused", pl.paused)
            .put("fav", ch != null && ch.id in app.favorites).put("camera", cam)
    }

    override fun command(k: String, j: JSONObject): Boolean {
        val key = when (k) {
            "up" -> KeyEvent.KEYCODE_DPAD_UP; "down" -> KeyEvent.KEYCODE_DPAD_DOWN
            "left" -> KeyEvent.KEYCODE_DPAD_LEFT; "right" -> KeyEvent.KEYCODE_DPAD_RIGHT
            "ok" -> KeyEvent.KEYCODE_DPAD_CENTER; "back" -> KeyEvent.KEYCODE_BACK; "menu" -> KeyEvent.KEYCODE_MENU
            "play_pause" -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            "rew" -> KeyEvent.KEYCODE_MEDIA_REWIND; "ff" -> KeyEvent.KEYCODE_MEDIA_FAST_FORWARD
            else -> null
        }
        if (key != null) { p.ui { app.remoteKey = true; try { p.key(key, k == "ok" && j.optBoolean("long")) } finally { app.remoteKey = false } }; return true }
        val ch = app.player.channel
        val act: (() -> Unit) = when (k) {
            "home" -> { { app.home() } }
            "live" -> { { if (ch != null && !app.player.atLive) app.play(ch) } }
            "archive" -> { { app.go(Screen.Guide(true, ch?.id)) } }
            "guide" -> { { app.go(Screen.Guide(false, ch?.id)) } }
            "settings" -> { { app.go(Screen.Settings) } }
            "stop" -> { { app.player.stop() } }
            "ch_up" -> { { app.step(1) } }
            "ch_down" -> { { app.step(-1) } }
            "last" -> { { app.previous() } }
            "vol_up" -> { { app.volume(1) } }
            "vol_down" -> { { app.volume(-1) } }
            "mute" -> { { p.mute() } }
            "num" -> { val n = j.optInt("n", -1); if (n < 0) return false; { app.byNumber(n) } }
            "fav" -> { { ch?.let { app.toggleFav(it) } } }
            // расширенный пульт: нажатие пункта экрана; пункт ищется в момент выполнения, на потоке интерфейса
            "camera" -> { if (!app.cam.enabled || !app.settings.camOn) return false; { app.cam.toggle(app) } }
            // "text" и "play" (раскладка C) в 1.4.0 не принимаются: пульт прячет эти кнопки по ответу 400
            else -> return false
        }
        p.ui { app.touch(); act() }
        return true
    }

    override fun asset(name: String): Pair<String, ByteArray>? {
        val file = if (name.isEmpty()) "index.html" else name
        if (file.contains("..") || file.contains('/') || file.contains('\\')) return null
        val type = when (file.substringAfterLast('.')) {
            "html" -> "text/html; charset=utf-8"; "js" -> "text/javascript; charset=utf-8"; "css" -> "text/css; charset=utf-8"
            "svg" -> "image/svg+xml"; "png" -> "image/png"; "json" -> "application/json; charset=utf-8"; "webmanifest" -> "application/manifest+json"
            else -> return null
        }
        val b = RemoteBridge::class.java.getResourceAsStream("/remote/$file")?.use { it.readBytes() } ?: return null
        return type to b
    }

    override fun loadPaired(): String? = app.prefGet("remotePaired")
    override fun savePaired(s: String) = app.prefPut("remotePaired", s)
    override fun log(s: String) = p.log(s)
}
