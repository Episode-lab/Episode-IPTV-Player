// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import dev.tv.app.*
import dev.tv.app.player.Aspect
import dev.tv.app.player.EngineMode
import dev.tv.app.player.TrackKind

fun Modifier.tap(f: () -> Unit) = composed { val g by rememberUpdatedState(f); pointerInput(Unit) { detectTapGestures { g() } } }

private enum class Sheet { MENU, AUDIO, SUBS, QUALITY, FORMAT, ENGINE, TIMER, BUFFER }

@Composable
fun PlayerScreen(app: AppState, home: Boolean) {
    val pl = app.player
    val ch = pl.channel
    var bar by remember { mutableStateOf(true) }
    var poke by remember { mutableIntStateOf(0) }
    var sheet by remember { mutableStateOf<Sheet?>(null) }
    var digits by remember { mutableStateOf("") }
    val root = remember { FocusRequester() }
    val playBtn = remember { FocusRequester() }
    fun show() { bar = true; poke++ }

    LaunchedEffect(ch?.id, pl.archive) { if (ch != null) show() }
    LaunchedEffect(poke, bar, sheet, pl.paused) { if (bar && sheet == null && !pl.paused) { delay(5000); bar = false } }
    LaunchedEffect(bar, sheet, app.panelOpen) { if (!bar && sheet == null && !app.panelOpen) { withFrameNanos { }; runCatching { root.requestFocus() } } }
    // одиночный «0» — возврат к прошлому каналу: номера каналов начинаются с 1
    LaunchedEffect(digits) { if (digits.isNotEmpty()) { delay(1500); if (digits == "0") app.previous() else digits.toIntOrNull()?.let { app.byNumber(it) }; digits = "" } }
    LaunchedEffect(ch) { if (ch == null && !home) app.back() }

    BackLayer(enabled = app.cam.shown && app.cam.swapped) { app.cam.swap() }
    BackLayer(enabled = sheet != null || app.panelOpen || bar && ch != null && home) {
        when { sheet != null -> sheet = if (sheet == Sheet.MENU) null else Sheet.MENU; app.panelOpen -> app.panelOpen = false; else -> bar = false }
    }

    // Кнопки пульта ловим на уровне окна: после щелчка мышкой у экрана нет фокуса, и первое нажатие иначе терялось бы
    DisposableEffect(Unit) {
        app.keyHook = hook@{ e ->
            if (app.panelOpen || sheet != null) return@hook false
            val down = e.action == android.view.KeyEvent.ACTION_DOWN
            val c = e.keyCode
            val step = app.settings.seekStep * 1000L
            val hidden = !bar
            if (down && !hidden) poke++
            val n = if (c in 7..16) c - 7 else if (c in 144..153) c - 144 else -1
            when {
                n >= 0 -> { if (down && digits.length < 4) digits += n; true }
                c == android.view.KeyEvent.KEYCODE_LAST_CHANNEL -> { if (down) app.previous(); true }
                c == android.view.KeyEvent.KEYCODE_CHANNEL_UP || c == android.view.KeyEvent.KEYCODE_PAGE_UP || c == android.view.KeyEvent.KEYCODE_DPAD_UP || c == android.view.KeyEvent.KEYCODE_MEDIA_NEXT -> { if (down) app.step(1); true }
                c == android.view.KeyEvent.KEYCODE_CHANNEL_DOWN || c == android.view.KeyEvent.KEYCODE_PAGE_DOWN || c == android.view.KeyEvent.KEYCODE_DPAD_DOWN || c == android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { if (down) app.step(-1); true }
                c == android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || c == android.view.KeyEvent.KEYCODE_SPACE || c == android.view.KeyEvent.KEYCODE_MEDIA_PLAY || c == android.view.KeyEvent.KEYCODE_MEDIA_PAUSE -> { if (down) { pl.togglePause(); show() }; true }
                c == android.view.KeyEvent.KEYCODE_MEDIA_STOP -> { if (down) pl.stop(); true }
                c == android.view.KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> { if (down) { pl.seekBy(step); show() }; true }
                c == android.view.KeyEvent.KEYCODE_MEDIA_REWIND -> { if (down) { pl.seekBy(-step); show() }; true }
                // панель спрятана: влево/вправо — громкость
                hidden && c == android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> { if (down) app.volume(1); true }
                hidden && c == android.view.KeyEvent.KEYCODE_DPAD_LEFT -> { if (down) app.volume(-1); true }
                c == android.view.KeyEvent.KEYCODE_MENU -> { if (down) { if (home) app.panelOpen = true else app.home() }; true }
                hidden && (c == android.view.KeyEvent.KEYCODE_DPAD_CENTER || c == android.view.KeyEvent.KEYCODE_ENTER || c == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER) -> { if (down) show(); true }
                else -> false
            }
        }
        onDispose { app.keyHook = null }
    }

    Box(Modifier.fillMaxSize()
        // курсор сдвинулся — показываем панель
        // Аэропульт в покое дрожит и понемногу «уплывает»: панель показываем, только если курсор прошёл заметный путь за короткое время.
        .pointerInput(Unit) { awaitPointerEventScope { var x = -1f; var y = 0f; var t0 = 0L; val need = 70.dp.toPx(); while (true) {
            val e = awaitPointerEvent(PointerEventPass.Initial); val c = e.changes.first(); val p = c.position
            if (e.type == PointerEventType.Press && bar) poke++
            if (e.type == PointerEventType.Move) {
                if (x < 0 || c.uptimeMillis - t0 > 350) { x = p.x; y = p.y; t0 = c.uptimeMillis }
                else if (kotlin.math.abs(p.x - x) + kotlin.math.abs(p.y - y) > need) { show(); x = p.x; y = p.y; t0 = c.uptimeMillis }
            }
        } } }) {
        Box(Modifier.fillMaxSize().focusRequester(root).focusable().tap { if (bar && sheet == null) bar = false else { sheet = null; show() } })

        // состояние в центре
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            val msg = pl.message
            when {
                pl.pendingSeek != 0L -> Pill((if (pl.pendingSeek > 0) "+" else "−") + dur(kotlin.math.abs(pl.pendingSeek)) + if (pl.isVod) "" else "   →   " + hm(minOf(pl.contentMs + pl.pendingSeek, System.currentTimeMillis())))
                msg != null -> Pill(msg)
                pl.buffering && ch != null -> CircularProgressIndicator(color = LocalAccent.current, strokeWidth = 4.dp, modifier = Modifier.size(54.dp))
                ch == null -> Pill(L.nothingPlaying())
            }
        }
        if (digits.isNotEmpty()) Box(Modifier.align(Alignment.TopEnd).padding(30.dp)) { Txt(digits, 54.sp, weight = FontWeight.Bold) }

        app.cam.Controls(bar && !app.panelOpen && sheet == null)
        AnimatedVisibility(bar && !app.panelOpen, enter = fadeIn(), exit = fadeOut()) { Controls(app, home, playBtn) { sheet = it; poke++ } }
        sheet?.let { s -> key(s) { MenuScale(app) { Options(app, s, { sheet = it }) { sheet = null; show() } } } }
        if (app.panelOpen) MenuScale(app) { SidePanel(app) { app.panelOpen = false } }
    }
}

@Composable
private fun Pill(t: String) = Box(Modifier.clip2(18).background(panelColor()).padding(horizontal = 24.dp, vertical = 14.dp)) { Txt(t, 20.sp, weight = FontWeight.SemiBold, lines = 3) }
private fun Modifier.clip2(r: Int) = this.then(Modifier.clipTo(r))

@Composable
private fun Controls(app: AppState, home: Boolean, playBtn: FocusRequester, open: (Sheet) -> Unit) {
    val pl = app.player
    val ch = pl.channel
    val p = pl.program
    val shape = RoundedCornerShape(24.dp)
    Box(Modifier.fillMaxSize()) {
        if (!home) RoundBtn(Icons.AutoMirrored.Rounded.ArrowBack, Modifier.align(Alignment.TopStart).padding(18.dp), idle = panelColor()) { app.back() }
        Column(Modifier.align(Alignment.BottomCenter).padding(start = 24.dp, end = 24.dp, bottom = 18.dp).fillMaxWidth().clip(shape).background(panelColor()).border(1.dp, Line, shape).padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp)) {
            if (ch != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Logo(ch.name, app.logo(ch), Modifier.size(58.dp, 44.dp), 16.sp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Txt("${ch.num}", 14.sp, LocalAccent.current, FontWeight.Bold)
                            Txt(ch.name, 19.sp, weight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                            Spacer(Modifier.width(4.dp))
                            for (t in pl.info.split(" · ").filter { it.isNotEmpty() }) Tag(t, if (t.startsWith("HDR") || t == "HLG") LocalAccent.current else TextDim)
                            if (pl.engineName.isNotEmpty()) Tag(pl.engineName)
                            if (ch.archiveDays > 0) Tag("${L.archive()} ${ch.archiveDays} ${L.days()}")
                        }
                        Spacer(Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val live = pl.atLive
                            Box(Modifier.clip(RoundedCornerShape(5.dp)).background(if (live) Color(0xFFE5484D) else Hover).padding(horizontal = 6.dp, vertical = 1.dp)) { Txt(if (live) "LIVE" else if (pl.archive) L.recording() else "−" + dur(System.currentTimeMillis() - pl.contentMs), 10.sp, Color.White, FontWeight.Bold) }
                            Spacer(Modifier.width(8.dp))
                            Txt(p?.title ?: L.noProgram(), 14.sp, TextDim, FontWeight.SemiBold, Modifier.weight(1f))
                        }
                    }
                    if (p != null && ch.archiveDays > 0) { Spacer(Modifier.width(10.dp)); Btn(L.fromStart(), Icons.Rounded.SkipPrevious, Modifier.height(38.dp)) { pl.seekToContent(p.start * 1000) } }
                    Spacer(Modifier.width(16.dp))
                    Txt(hm(app.nowSec * 1000), 24.sp, weight = FontWeight.Bold)
                }
                SeekLine(app)
            }
            // три группы: навигация — управление — сервис. Середина стоит по центру, поэтому края делят место поровну.
            // На узком экране кнопки сужаются, чтобы поместились все
            val side = maxOf(5, 2 + (if (app.cam.enabled && app.settings.camOn) 1 else 0) + (if (!home) 1 else 0))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val w = ((maxWidth - 66.dp) / (4 + 2 * side)).coerceAtMost(70.dp)
                CompositionLocalProvider(LocalCtlWidth provides w) { Buttons(app, home, playBtn, open) }
            }
        }
    }
    playBtn.grab()
}

@Composable
private fun Buttons(app: AppState, home: Boolean, playBtn: FocusRequester, open: (Sheet) -> Unit) {
    val pl = app.player
    val ch = pl.channel
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Row(Modifier.weight(1f)) {
        Ctl(Icons.AutoMirrored.Rounded.FormatListBulleted, L.list()) { if (home) app.panelOpen = true else app.home() }
        Ctl(Icons.AutoMirrored.Rounded.Undo, L.lastCh()) { app.previous() }
        Ctl(Icons.Rounded.Sensors, L.live()) { pl.goLive() }
        Ctl(Icons.Rounded.Replay, L.archive()) { app.go(Screen.Guide(true, ch?.id)) }
        Ctl(Icons.Rounded.CalendarMonth, L.guide()) { app.go(Screen.Guide(false, ch?.id)) }
      }
        Ctl(Icons.Rounded.SkipPrevious, L.prev()) { app.step(-1) }
        Ctl(Icons.Rounded.FastRewind, "−${step(app)}") { pl.seekBy(-app.settings.seekStep * 1000L) }
        Spacer(Modifier.width(6.dp))
        Press({ pl.togglePause() }, Modifier.size(54.dp), shape = CircleShape, idle = LocalAccent.current, activeBg = Color.White, focus = playBtn) { _ ->
            Icon(if (pl.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, if (pl.paused) L.play() else L.pause(), Modifier.align(Alignment.Center).size(32.dp), Ink)
        }
        Spacer(Modifier.width(6.dp))
        Ctl(Icons.Rounded.FastForward, "+${step(app)}") { pl.seekBy(app.settings.seekStep * 1000L) }
        Ctl(Icons.Rounded.SkipNext, L.next()) { app.step(1) }
      Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
        val fav = ch != null && ch.id in app.favorites
        Ctl(if (fav) Icons.Rounded.Star else Icons.Rounded.StarOutline, L.favShort(), if (fav) LocalAccent.current else TextMain) { ch?.let { app.toggleFav(it) } }
        if (app.cam.enabled && app.settings.camOn) Ctl(Icons.Rounded.Videocam, L.camera(), if (app.cam.shown) LocalAccent.current else TextMain, onLong = { if (app.cam.shown) app.cam.swap() else app.cam.toggle(app) }) { app.cam.toggle(app) }
        // настройки — отдельное меню, с просмотром не смешиваем
        Ctl(Icons.Rounded.Settings, L.settings()) { open(Sheet.MENU) }
        if (!home) Ctl(Icons.Rounded.Stop, L.stop()) { pl.stop() }
      }
    }
}

private val LocalCtlWidth = compositionLocalOf { 70.dp }

@Composable
private fun Ctl(icon: ImageVector, label: String, tint: Color = TextMain, onLong: (() -> Unit)? = null, run: () -> Unit) =
    Press(run, Modifier.size(LocalCtlWidth.current, 54.dp), onLong = onLong, shape = RoundedCornerShape(14.dp)) { a ->
        Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
            Icon(icon, null, Modifier.size(24.dp), onPress(a, tint))
            Txt(label, 10.5.sp, onPress(a, TextDim), FontWeight.SemiBold, lineHeight = 13.sp)
        }
    }

private fun step(app: AppState) = app.settings.seekStep.let { if (it < 60) "$it ${L.sec()}" else "${it / 60} ${L.min()}" }

/** Полоса передачи: щёлкните курсором в нужное место. */
@Composable
private fun SeekLine(app: AppState) {
    val pl = app.player
    val ch = pl.channel ?: return
    val now = System.currentTimeMillis()
    val p = pl.program
    val vod = pl.isVod
    // без программы показываем последний час
    val from = if (vod) 0L else p?.start?.times(1000) ?: (now - 3600_000)
    val to = if (vod) pl.vodDur else p?.stop?.times(1000) ?: now
    val pos = if (vod) pl.vodPos else pl.contentMs + pl.pendingSeek
    val can = vod || ch.archiveDays > 0
    var w by remember { mutableIntStateOf(1) }
    var x by remember { mutableFloatStateOf(-1f) }
    val src = remember { MutableInteractionSource() }
    val hover by src.collectIsHoveredAsState()
    fun at(v: Float) = from + ((to - from) * (v / w).coerceIn(0f, 1f)).toLong()
    val commit by rememberUpdatedState<(Float) -> Unit> { v -> if (can) { if (vod) pl.seekVod(at(v)) else if (at(v) >= System.currentTimeMillis() - 60_000) pl.goLive() else pl.seekToContent(at(v)) } }
    Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
        Txt(if (vod) dur(pos) else hm(from), 13.sp, TextDim)
        Box(Modifier.weight(1f).padding(horizontal = 12.dp).fillMaxHeight().onSizeChanged { w = it.width.coerceAtLeast(1) }.hoverable(src)
            .pointerInput(Unit) { awaitPointerEventScope { while (true) { val e = awaitPointerEvent(PointerEventPass.Initial); x = e.changes.first().position.x } } }
            .pointerInput(Unit) { detectTapGestures { commit(it.x) } }
            .pointerInput(Unit) { detectHorizontalDragGestures(onDragEnd = { commit(x) }) { _, _ -> } }, Alignment.CenterStart) {
            val h = if (hover && can) 9.dp else 5.dp
            Box(Modifier.fillMaxWidth().height(h).clipTo(9).background(Color(0x33FFFFFF)))
            if (!vod) Box(Modifier.fillMaxWidth(((now - from).toFloat() / (to - from)).coerceIn(0f, 1f)).height(h).clipTo(9).background(Color(0x55FFFFFF)))
            val part = ((pos - from).toFloat() / (to - from).coerceAtLeast(1)).coerceIn(0f, 1f)
            Box(Modifier.fillMaxWidth(part).height(h).clipTo(9).background(LocalAccent.current))
            if (hover && can && x >= 0) {
                val d = with(androidx.compose.ui.platform.LocalDensity.current) { x.coerceIn(0f, w.toFloat()).toDp() }
                Box(Modifier.offset(x = d - 1.dp).width(2.dp).height(18.dp).background(TextMain))
                Box(Modifier.offset(x = d - 26.dp, y = (-24).dp).clipTo(6).background(TextMain).padding(horizontal = 8.dp, vertical = 2.dp)) { Txt(if (vod) dur(at(x)) else hm(at(x)), 12.sp, Ink, FontWeight.Bold) }
            }
        }
        Txt(if (vod) dur(to) else hm(to), 13.sp, TextDim)
    }
}

private class Opt(val text: String, val on: Boolean, val value: String? = null, val run: () -> Unit)

/** Меню настроек справа: список пунктов и выбор значения внутри каждого. */
@Composable
private fun Options(app: AppState, s: Sheet, open: (Sheet) -> Unit, close: () -> Unit) {
    val pl = app.player
    pl.tracksVersion
    val st = app.settings
    val title = when (s) { Sheet.MENU -> L.settings(); Sheet.AUDIO -> L.audio(); Sheet.SUBS -> L.subs(); Sheet.QUALITY -> L.quality(); Sheet.FORMAT -> L.format(); Sheet.ENGINE -> L.engineName(); Sheet.BUFFER -> L.bufferName(); Sheet.TIMER -> L.idleName() }
    fun cur(k: TrackKind, none: String) = pl.tracks(k).firstOrNull { it.selected }?.label ?: none
    val opts: List<Opt> = when (s) {
        Sheet.MENU -> listOf(
            Opt(L.quality(), false, cur(TrackKind.VIDEO, L.auto())) { open(Sheet.QUALITY) },
            Opt(L.format(), false, aspectTitle(app.aspectOf(pl.channel))) { open(Sheet.FORMAT) },
            Opt(L.audio(), false, cur(TrackKind.AUDIO, "—")) { open(Sheet.AUDIO) },
            Opt(L.subs(), false, cur(TrackKind.TEXT, L.off())) { open(Sheet.SUBS) },
            Opt(L.bufferName(), false, "${st.bufferSec} ${L.sec()}") { open(Sheet.BUFFER) },
            Opt(L.timer(), false, if (st.idleOn) "${st.idleMin} ${L.min()}" else L.off()) { open(Sheet.TIMER) },
            Opt(L.connectRemote(), false) { close(); app.openRemote() },
            Opt(L.allSettings(), false) { close(); app.go(Screen.Settings) })
            .let { if (QUALITY_CHOICE) it else it.drop(1) }
            .let { if (ENGINE_CHOICE) it.toMutableList().apply { add(size - 1, Opt(L.engine(), false, engineTitle(st.engine)) { open(Sheet.ENGINE) }) } else it }
        Sheet.AUDIO -> pl.tracks(TrackKind.AUDIO).map { Opt(it.label, it.selected) { pl.select(TrackKind.AUDIO, it.id) } }
        Sheet.SUBS -> pl.tracks(TrackKind.TEXT).let { t -> if (t.isEmpty()) emptyList() else listOf(Opt(L.off(), t.none { it.selected }) { pl.select(TrackKind.TEXT, null) }) + t.map { Opt(it.label, it.selected) { pl.select(TrackKind.TEXT, it.id) } } }
        Sheet.QUALITY -> pl.tracks(TrackKind.VIDEO).let { t -> if (t.isEmpty()) emptyList() else listOf(Opt(L.auto(), t.none { it.selected }) { pl.select(TrackKind.VIDEO, null) }) + t.map { Opt(it.label, it.selected) { pl.select(TrackKind.VIDEO, it.id) } } }
        // выбор запоминается для этого канала; первый пункт возвращает общий формат из настроек
        Sheet.FORMAT -> pl.channel?.let { ch ->
            val own = app.ownAspect(ch)
            listOf(Opt(L.aspDefault(), own == null, aspectTitle(st.aspect)) { app.setAspect(ch, null) }) +
                Aspect.entries.map { a -> Opt(aspectTitle(a), own == a) { app.setAspect(ch, a) } }
        } ?: emptyList()
        Sheet.ENGINE -> EngineMode.entries.map { m -> Opt(engineTitle(m), st.engine == m) { app.update { it.copy(engine = m) } } }
        Sheet.BUFFER -> bufferSizes.map { n -> Opt("$n ${L.sec()}", st.bufferSec == n) { app.update { it.copy(bufferSec = n) } } }
        Sheet.TIMER -> idleOptions(app)
    }
    val f = remember { FocusRequester() }
    Row(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxHeight().tap(close))
        Column(Modifier.padding(14.dp).width(372.dp).fillMaxHeight().clip(RoundedCornerShape(22.dp)).background(panelColor(Panel)).border(1.dp, Line, RoundedCornerShape(22.dp)).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (s != Sheet.MENU) { RoundBtn(Icons.AutoMirrored.Rounded.ArrowBack) { open(Sheet.MENU) }; Spacer(Modifier.width(10.dp)) }
                Txt(title, 20.sp, weight = FontWeight.Bold, modifier = Modifier.weight(1f), lines = 2)
                RoundBtn(Icons.Rounded.Close, focus = if (opts.isEmpty()) f else null, onClick = close)
            }
            Spacer(Modifier.height(12.dp))
            if (s == Sheet.BUFFER) { Txt(L.bufferSub(), 13.sp, TextDim, lines = 4); Spacer(Modifier.height(10.dp)) }
            if (s == Sheet.TIMER) { Txt(L.idleSub(), 13.sp, TextDim, lines = 4); Spacer(Modifier.height(10.dp)) }
            if (opts.isEmpty()) Txt(L.onlyOne(), 15.sp, TextDim, lines = 3)
            val ls = rememberLazyListState()
            val sel = opts.indexOfFirst { it.on }.coerceAtLeast(0)
            Row(Modifier.weight(1f)) {
                LazyColumn(Modifier.weight(1f), ls, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    itemsIndexed(opts) { i, o -> Press(o.run, Modifier.fillMaxWidth().height(50.dp), idle = Surface1, selected = o.on, focus = if (i == sel) f else null) { a ->
                        Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Txt(o.text, 15.sp, onPress(a), FontWeight.SemiBold, Modifier.weight(1f))
                            o.value?.let { Txt(it, 13.sp, onPress(a, TextDim), modifier = Modifier.widthIn(max = 170.dp)) }
                            if (o.on) Icon(Icons.Rounded.Check, null, Modifier.size(22.dp), LocalAccent.current)
                            else if (s == Sheet.MENU) Icon(Icons.Rounded.ChevronRight, null, Modifier.size(22.dp), onPress(a, TextDim))
                        }
                    } }
                }
                Scroller(ls)
            }
        }
    }
    f.grab()
}

fun aspectTitle(a: Aspect) = when (a) { Aspect.FIT -> L.aspFit(); Aspect.FILL -> L.aspFill(); Aspect.ZOOM -> L.aspZoom(); Aspect.R16_9 -> "16:9"; Aspect.R4_3 -> "4:3" }
fun engineTitle(m: EngineMode) = when (m) { EngineMode.AUTO -> L.auto(); EngineMode.EXO -> "Media3 (ExoPlayer)"; EngineMode.VLC -> "VLC" }
val bufferSizes = listOf(5, 10, 20, 40, 60)
val idleTimes = listOf(30, 60, 90, 120, 180, 240, 360)
private fun idleOptions(app: AppState): List<Opt> {
    val s = app.settings
    return listOf(Opt(L.off(), !s.idleOn) { app.update { it.copy(idleOn = false) } }) +
        idleTimes.map { m -> Opt("$m ${L.min()}", s.idleOn && s.idleMin == m) { app.update { it.copy(idleOn = true, idleMin = m) } } }
}
