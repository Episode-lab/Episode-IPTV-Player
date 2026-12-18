// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.tv.app.*
import dev.tv.app.data.M3u
import dev.tv.app.data.Prog

/** Программа передач и архив: канал → день → передача. */
@Composable
fun GuideScreen(app: AppState, s: Screen.Guide) {
    val list = remember(s, app.visible) { if (s.archiveOnly) app.visible.filter { it.archiveDays > 0 } else app.visible }
    // архив открываем для текущего канала; если у него архива нет — для него же в другом качестве
    val wanted = remember(s, app.visible) { app.channel(s.channelId) ?: app.player.channel?.takeIf { it.id == s.channelId } }
    val twin = remember(s, app.visible) { if (wanted == null || list.any { it.id == wanted.id }) null else M3u.normalize(wanted.name).let { n -> list.firstOrNull { M3u.normalize(it.name) == n } } }
    var sel by remember(s) { mutableStateOf(if (wanted == null) list.firstOrNull()?.id else (list.firstOrNull { it.id == wanted.id } ?: twin)?.id) }
    // смотрим запись — открываем её день и передачу, а не сегодняшний день
    val at = remember(s) { if (app.player.archive && app.player.channel?.id == s.channelId) app.player.contentMs / 1000 else app.nowSec }
    val ch = list.firstOrNull { it.id == sel }
    var progs by remember { mutableStateOf<List<Prog>>(emptyList()) }
    var day by remember(sel) { mutableStateOf(dayKey(if (sel == s.channelId) at else app.nowSec)) }
    var picked by remember(sel) { mutableStateOf<Prog?>(null) }
    val focus = remember { FocusRequester() }
    // открыли с канала — сразу его передачи; список каналов только по кнопке
    var pick by remember(s) { mutableStateOf(wanted == null) }
    LaunchedEffect(sel, app.epgVersion) {
        val l = ch?.let { app.programs(it) } ?: emptyList()
        progs = if (s.archiveOnly && ch != null) l.filter { it.start <= app.nowSec && app.player.canArchive(ch, it.start) } else l
        val t = if (sel == s.channelId) at else app.nowSec
        picked = progs.firstOrNull { it.start <= t && it.stop > t } ?: progs.lastOrNull()
    }
    Column(Modifier.fillMaxSize()) {
        Header(if (s.archiveOnly) L.archive() else L.guide(), { app.back() }) { app.epgStatus?.let { Txt(it(), 13.sp, TextDim) } }
        Row(Modifier.weight(1f).padding(start = 24.dp, end = 16.dp, bottom = 14.dp)) {
            // каналы
            val first = remember(s) { sel ?: list.firstOrNull()?.id }
            val cs = rememberLazyListState((list.indexOfFirst { it.id == sel } - 3).coerceAtLeast(0))
            if (pick) Row(Modifier.width(290.dp)) {
                LazyColumn(Modifier.weight(1f), cs, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    items(list, key = { it.id }, contentType = { 0 }) { c ->
                        Press({ sel = c.id }, Modifier.fillMaxWidth().height(48.dp), selected = c.id == sel, focus = if (c.id == first) focus else null) { a ->
                            Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Logo(c.name, app.logo(c), Modifier.size(44.dp, 34.dp), 13.sp); Spacer(Modifier.width(10.dp))
                                Txt(c.name, 14.sp, onPress(a), FontWeight.SemiBold, Modifier.weight(1f))
                                if (c.archiveDays > 0) Txt("${c.archiveDays} ${L.days()}", 11.sp, onPress(a, TextDim))
                            }
                        }
                    }
                }
                Scroller(cs)
            }
            else Glass(Modifier.width(250.dp).fillMaxHeight()) {
                val c = ch ?: wanted
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    if (c != null) {
                        Logo(c.name, app.logo(c), Modifier.size(96.dp, 72.dp), 24.sp, radius = 14.dp)
                        Spacer(Modifier.height(12.dp))
                        Txt("${c.num}", 13.sp, LocalAccent.current, FontWeight.Bold)
                        Txt(c.name, 20.sp, weight = FontWeight.Bold, lines = 2, lineHeight = 24.sp)
                        Spacer(Modifier.height(4.dp))
                        Txt(if (c.archiveDays > 0) "${L.archive()}: ${c.archiveDays} ${L.days()}" else L.noArchive(), 13.sp, TextDim, lines = 2)
                    }
                    Spacer(Modifier.weight(1f))
                    Btn(L.otherChannel(), Icons.Rounded.SwapHoriz, Modifier.fillMaxWidth(), focus = focus) { pick = true }
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                if (wanted != null && sel == null) { Box(Modifier.fillMaxSize(), Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Txt(wanted.name, 22.sp, weight = FontWeight.Bold); Spacer(Modifier.height(6.dp)); Txt(L.noArchiveHere(), 15.sp, TextDim, lines = 3); Spacer(Modifier.height(14.dp)); if (!pick) Btn(L.otherChannel(), Icons.Rounded.SwapHoriz, primary = true) { pick = true } } }; return@Column }
                if (twin != null && sel == twin.id) { Txt("${wanted!!.name}: ${L.archiveTwin()} ${twin.name}", 13.sp, LocalAccent.current, FontWeight.SemiBold, lines = 2); Spacer(Modifier.height(8.dp)) }
                if (ch == null || progs.isEmpty()) { Box(Modifier.fillMaxSize(), Alignment.Center) { Txt(L.noProgram(), 18.sp, TextDim) }; return@Column }
                val days = progs.map { dayKey(it.start) }.distinct()
                val shown = if (day in days) day else days.last()
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), state = rememberLazyListState((days.indexOf(shown) - 2).coerceAtLeast(0))) {
                    items(days, key = { it }) { d ->
                        Press({ day = d }, Modifier.height(44.dp), idle = Surface1, selected = d == shown) { a ->
                            Box(Modifier.fillMaxHeight().padding(horizontal = 14.dp), Alignment.Center) { Txt(dayName(progs.first { dayKey(it.start) == d }.start), 13.sp, onPress(a, if (d == shown) LocalAccent.current else TextMain), FontWeight.SemiBold) }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                val dl = progs.filter { dayKey(it.start) == shown }
                val ps = rememberLazyListState()
                LaunchedEffect(shown, sel, progs) { val i = dl.indexOfFirst { it.stop > (if (sel == s.channelId) at else app.nowSec) }; ps.scrollToItem(if (i > 2) i - 2 else if (i < 0) 0 else 0) }
                Row(Modifier.weight(1f)) {
                    LazyColumn(Modifier.weight(1f), ps, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        items(dl, key = { it.start }, contentType = { 0 }) { p ->
                            val can = app.player.canArchive(ch, p.start) && p.start < app.nowSec - 60
                            val now = p.start <= app.nowSec && p.stop > app.nowSec
                            Press({ if (picked == p || can && !now) { if (can) app.playArchive(ch, p) else if (now) { app.play(ch); app.go(Screen.Player) } }; picked = p }, Modifier.fillMaxWidth().height(46.dp), selected = picked == p, onActive = { picked = p }) { a ->
                                Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Txt(hm(p.start * 1000), 14.sp, onPress(a, if (now) LocalAccent.current else TextDim), FontWeight.Bold, Modifier.width(54.dp))
                                    Txt(p.title, 14.sp, onPress(a, if (can || p.stop > app.nowSec) TextMain else TextDim), modifier = Modifier.weight(1f))
                                    if (can) Icon(Icons.Rounded.PlayCircle, null, Modifier.size(22.dp), onPress(a, LocalAccent.current))
                                }
                            }
                        }
                    }
                    Scroller(ps)
                }
                // описание и действия
                picked?.let { p ->
                    val can = app.player.canArchive(ch, p.start) && p.start < app.nowSec - 60
                    val now = p.start <= app.nowSec && p.stop > app.nowSec
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp).clipTo(14).background(Surface1).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Txt("${hm(p.start * 1000)}–${hm(p.stop * 1000)}  ${p.title}", 15.sp, weight = FontWeight.Bold)
                            Txt(p.desc ?: "", 12.sp, TextDim, lines = 3)
                        }
                        Spacer(Modifier.width(12.dp))
                        if (now) Btn(L.live(), Icons.Rounded.Sensors, primary = true) { app.play(ch); app.go(Screen.Player) }
                        if (can) { Spacer(Modifier.width(8.dp)); Btn(if (now) L.fromStart() else L.watchRec(), Icons.Rounded.Replay, primary = !now) { app.playArchive(ch, p) } }
                    }
                }
            }
        }
    }
    focus.grab(pick)
}
