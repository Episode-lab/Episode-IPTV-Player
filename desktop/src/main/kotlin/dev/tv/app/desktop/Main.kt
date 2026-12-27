// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.window.Window
import dev.tv.app.AppState
import dev.tv.app.Dlog
import dev.tv.app.Platform
import dev.tv.app.BuildInfo
import dev.tv.app.player.Vlc
import dev.tv.app.ui.*
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import java.awt.datatransfer.DataFlavor
import java.awt.dnd.DnDConstants
import java.awt.dnd.DropTarget
import java.awt.dnd.DropTargetAdapter
import java.awt.dnd.DropTargetDropEvent
import java.io.File
import android.view.KeyEvent as Remote

/**
 * The Windows installer carries VLC in «resources/vlc» (libvlc.dll, libvlccore.dll, plugins).
 * vlcj looks in jna.library.path first and takes the plugins folder next to libvlc.dll, so a VLC
 * installed on the computer is not needed. Without that folder (Linux, an older install) the usual search runs.
 */
private fun useBundledVlc() {
    val dir = System.getProperty("compose.application.resources.dir")?.let { java.io.File(it, "vlc") } ?: return
    if (!java.io.File(dir, "libvlc.dll").isFile) return
    val old = System.getProperty("jna.library.path")
    System.setProperty("jna.library.path", if (old.isNullOrEmpty()) dir.path else dir.path + java.io.File.pathSeparator + old)
    Dlog.i("bundled VLC: ${dir.path}")
}

fun main() {
    Dlog.i("app start ${Platform.name} ${BuildInfo.VERSION} java=${System.getProperty("java.version")} os=${System.getProperty("os.name")}")
    limitMallocArenas()
    useBundledVlc()
    if (!Vlc.available) { noVlc(); return }
    application {
        val ws = rememberWindowState(size = DpSize(1280.dp, 760.dp))
        val remote = remember { arrayOfNulls<DesktopRemote>(1) }
        val app = remember {
            AppState().also { a ->
                // phone remote: the server lives with the app and is switched on in the settings
                val r = DesktopRemote(a); remote[0] = r
                a.remote = dev.tv.app.remote.RemoteBridge(a, r).also { if (a.remoteOn) it.apply(true) }
            }
        }
        val keys = remember { Keys(app, ws) }
        val focus = remember { arrayOfNulls<androidx.compose.ui.focus.FocusManager>(1) }
        Window(onCloseRequest = { app.remote?.apply(false); app.player.stop(); exitApplication() }, ws, title = Platform.name, icon = painterResource("icon.png"),
            onPreviewKeyEvent = { keys.handle(it) },
            // an arrow nobody took: nothing has focus (the focused item left the screen) — pick the nearest item
            onKeyEvent = { e -> e.type == KeyEventType.KeyDown && arrow(e.key)?.let { focus[0]?.moveFocus(it) } == true }) {
            LaunchedEffect(Unit) {
                window.minimumSize = java.awt.Dimension(960, 600)
                acceptDrops(window, app)
                remote[0]?.window = window
                TestProbe.start(window)
                TestProbe.cam = { a -> when (a) { "swap" -> app.cam.swap(); "next" -> app.cam.testStep(); else -> app.cam.toggle(app) } }
                dev.tv.app.player.VideoFrame.follow(window)
                app.touch(); app.uiStarted()
            }
            Awake.watch(app.player.channel != null && !app.player.paused)
            val fm = LocalFocusManager.current
            focus[0] = fm
            Box(Modifier.fillMaxSize()
                // стрелки двигают выделение, как кнопки пульта на Android
                .onKeyEvent { e -> e.type == KeyEventType.KeyDown && arrow(e.key)?.let { fm.moveFocus(it) } == true }
                // движение мыши — пользователь у экрана; первое нажатие при предупреждении «Вы ещё смотрите?» только закрывает его
                .pointerInput(Unit) { awaitPointerEventScope { while (true) { val e = awaitPointerEvent(PointerEventPass.Initial); if (app.touch()) e.changes.forEach { it.consume() } } } }
            ) { Root(app) }
        }
    }
}

/**
 * glibc memory settings for video. Every picture (several MB, up to 60 a second) is allocated and freed;
 * by default glibc then raises its mmap threshold and keeps such blocks in per-thread arenas,
 * and the process grew by ~50 MB per channel switch. A fixed threshold returns big blocks to the system at once.
 */
private interface LibC : com.sun.jna.Library { fun mallopt(param: Int, value: Int): Int }
private fun limitMallocArenas() {
    if (dev.tv.app.Platform.windows) return
    runCatching {
        val c = com.sun.jna.Native.load("c", LibC::class.java)
        c.mallopt(-3 /* M_MMAP_THRESHOLD */, 512 * 1024)
        if (System.getenv("MALLOC_ARENA_MAX") == null) c.mallopt(-8 /* M_ARENA_MAX */, 2)
    }.onFailure { Dlog.i("mallopt: $it") }
}

private fun arrow(k: Key): FocusDirection? = when (k) {
    Key.DirectionUp -> FocusDirection.Up; Key.DirectionDown -> FocusDirection.Down
    Key.DirectionLeft -> FocusDirection.Left; Key.DirectionRight -> FocusDirection.Right
    else -> null
}

/** Keyboard keys → remote keys of the shared player screen; Esc = Back, F11 = full screen. */
private class Keys(val app: AppState, val ws: WindowState) {
    private val down = HashSet<Key>()
    private var swallow: Key? = null

    fun handle(e: KeyEvent): Boolean {
        val isDown = e.type == KeyEventType.KeyDown
        if (isDown) { if (e.key in down) KeyRepeat.count++ else { KeyRepeat.count = 0; down += e.key } } else { down -= e.key; KeyRepeat.count = 0 }
        if (swallow == e.key) { if (!isDown) swallow = null; return true }
        if (isDown && app.touch()) { swallow = e.key; return true }
        when (e.key) {
            Key.Escape, Key.Back -> { if (isDown) { if (!Back.press() && !app.back() && ws.placement == WindowPlacement.Fullscreen) ws.placement = WindowPlacement.Floating }; return true }
            Key.F11 -> { if (isDown) full(); return true }
        }
        val hook = app.keyHook ?: return false
        // громкость — только на экране просмотра: в полях ввода минус и плюс нужны для текста
        when (e.key) {
            Key.Minus, Key.NumPadSubtract -> { if (isDown) app.volume(-1); return true }
            Key.Equals, Key.Plus, Key.NumPadAdd -> { if (isDown) app.volume(1); return true }
            Key.F -> { if (isDown) full(); return true }
        }
        val code = remote(e.key) ?: return false
        return hook(Remote(if (isDown) Remote.ACTION_DOWN else Remote.ACTION_UP, code, KeyRepeat.count))
    }

    private fun full() { ws.placement = if (ws.placement == WindowPlacement.Fullscreen) WindowPlacement.Floating else WindowPlacement.Fullscreen }

    private fun remote(k: Key): Int? = when (k) {
        Key.DirectionUp -> Remote.KEYCODE_DPAD_UP; Key.DirectionDown -> Remote.KEYCODE_DPAD_DOWN
        Key.DirectionLeft -> Remote.KEYCODE_DPAD_LEFT; Key.DirectionRight -> Remote.KEYCODE_DPAD_RIGHT
        Key.Enter -> Remote.KEYCODE_ENTER; Key.NumPadEnter -> Remote.KEYCODE_NUMPAD_ENTER; Key.Spacebar -> Remote.KEYCODE_SPACE
        Key.PageUp -> Remote.KEYCODE_PAGE_UP; Key.PageDown -> Remote.KEYCODE_PAGE_DOWN; Key.Menu, Key.M -> Remote.KEYCODE_MENU
        Key.MediaPlayPause -> Remote.KEYCODE_MEDIA_PLAY_PAUSE; Key.MediaStop -> Remote.KEYCODE_MEDIA_STOP
        Key.MediaNext -> Remote.KEYCODE_MEDIA_NEXT; Key.MediaPrevious -> Remote.KEYCODE_MEDIA_PREVIOUS
        Key.MediaRewind, Key.Comma -> Remote.KEYCODE_MEDIA_REWIND; Key.MediaFastForward, Key.Period -> Remote.KEYCODE_MEDIA_FAST_FORWARD
        Key.Backspace -> Remote.KEYCODE_LAST_CHANNEL
        else -> digit(k)?.let { Remote.KEYCODE_0 + it }
    }

    private fun digit(k: Key): Int? = listOf(Key.Zero, Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine).indexOf(k).takeIf { it >= 0 }
        ?: listOf(Key.NumPad0, Key.NumPad1, Key.NumPad2, Key.NumPad3, Key.NumPad4, Key.NumPad5, Key.NumPad6, Key.NumPad7, Key.NumPad8, Key.NumPad9).indexOf(k).takeIf { it >= 0 }
}

/** A playlist file dropped on the window is added like one chosen in the file dialog. */
private fun acceptDrops(w: java.awt.Window, app: AppState) {
    val scope = MainScope()
    w.dropTarget = DropTarget(w, DnDConstants.ACTION_COPY, object : DropTargetAdapter() {
        override fun drop(e: DropTargetDropEvent) {
            e.acceptDrop(DnDConstants.ACTION_COPY)
            @Suppress("UNCHECKED_CAST")
            val f = runCatching { e.transferable.getTransferData(DataFlavor.javaFileListFlavor) as List<File> }.getOrNull()?.firstOrNull()
            e.dropComplete(f != null)
            if (f != null) scope.launch { app.addFile(f)?.let { app.say(it) } }
        }
    }, true)
}

/** VLC is missing: the window says what to install. */
private fun noVlc() = application {
    Window(::exitApplication, rememberWindowState(size = DpSize(720.dp, 300.dp)), title = Platform.name, icon = painterResource("icon.png")) {
        Box(Modifier.fillMaxSize().background(Color(0xFF0A0D12)).padding(32.dp), Alignment.Center) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Txt(L.noVlc(), 22.sp, lines = 2)
                Txt(if (Platform.windows) "https://www.videolan.org/vlc/" else "sudo apt install vlc", 18.sp, Accents[0])
            }
        }
    }
}
