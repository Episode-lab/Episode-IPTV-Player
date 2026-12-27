// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.sp
import dev.tv.app.*
import dev.tv.app.data.Channel
import dev.tv.app.data.Prog
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun AppState.cycleLayout() {
    val all = HomeLayout.entries
    update { it.copy(layout = all[(it.layout.ordinal + 1) % all.size]) }
    panelOpen = settings.layout == HomeLayout.VIDEO
    say("${L.layoutName()}: ${layoutTitle(settings.layout)}")
}
fun layoutTitle(l: HomeLayout) = when (l) { HomeLayout.MENU -> L.layMenu(); HomeLayout.GRID -> L.layGrid(); HomeLayout.TILES -> L.layTiles(); HomeLayout.VIDEO -> L.layVideo() }

class NavItem(val icon: ImageVector, val title: String, val selected: Boolean = false, val run: () -> Unit)

@Composable
fun navItems(app: AppState) = listOf(
    NavItem(Icons.Rounded.LiveTv, L.tv(), app.groupKey != Group.FAV && app.groupKey != Group.HIST) { app.selectGroup(Group.ALL); app.home() },
    NavItem(Icons.Rounded.Star, L.favorites(), app.groupKey == Group.FAV) { app.selectGroup(Group.FAV); app.home() },
    NavItem(Icons.Rounded.History, L.history(), app.groupKey == Group.HIST) { app.selectGroup(Group.HIST); app.home() },
    NavItem(Icons.Rounded.CalendarMonth, L.guide()) { app.go(Screen.Guide(false, app.player.channel?.id)) },
    NavItem(Icons.Rounded.Replay, L.archive()) { app.go(Screen.Guide(true, app.player.channel?.id)) },
    NavItem(Icons.Rounded.Search, L.search()) { app.go(Screen.Search) },
    NavItem(Icons.AutoMirrored.Rounded.PlaylistAdd, L.playlists()) { app.go(Screen.Sources) },
    NavItem(Icons.Rounded.Settings, L.settings()) { app.go(Screen.Settings) },
    NavItem(Icons.Rounded.PhoneAndroid, L.connectRemote()) { app.openRemote() },
)

// ======================= Вариант 1: полоска значков, группы, каналы, карточка передачи =======================
@Composable
fun HomeMenu(app: AppState) {
    val first = remember { FocusRequester() }
    // узкий экран (телефон): группы и превью уже, место отдаётся названиям каналов
    WidthBox { narrow ->
        Column(Modifier.fillMaxSize().padding(start = 78.dp, end = if (narrow) 8.dp else 14.dp, top = 10.dp, bottom = 12.dp)) {
            TopBar(app, narrow)
            Row(Modifier.weight(1f)) {
                Glass(Modifier.width(if (narrow) 132.dp else 176.dp).fillMaxHeight()) { GroupList(app, Modifier.fillMaxSize(), service = false, narrow = narrow) }
                ChannelList(app, Modifier.weight(1f), first, narrow) { ch -> if (app.player.channel?.id == ch.id) app.go(Screen.Player) else app.play(ch) }
                PreviewPane(app, Modifier.width(if (narrow) 300.dp else 318.dp), narrow)
            }
        }
        Rail(app, Modifier.align(Alignment.CenterStart))
    }
}

/** Узкая полоска значков; под курсором или с пульта раскрывается с подписями. */
@Composable
fun Rail(app: AppState, modifier: Modifier) {
    val src = remember { MutableInteractionSource() }
    val hover by src.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    val open = hover || focused
    val w by animateDpAsState(if (open) 204.dp else 52.dp, label = "rail")
    val shape = RoundedCornerShape(26.dp)
    Column(modifier.padding(start = 12.dp).width(w).clip(shape).background(if (open) Panel else Surface1).border(1.dp, Line, shape).hoverable(src)
        .onFocusChanged { focused = it.hasFocus }.padding(6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        for (n in navItems(app)) Press(n.run, Modifier.fillMaxWidth().height(40.dp), selected = n.selected, shape = CircleShape) { a ->
            Row(Modifier.fillMaxSize().padding(start = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(n.icon, null, Modifier.size(22.dp), if (n.selected) LocalAccent.current else onPress(a, TextDim))
                if (open) { Spacer(Modifier.width(12.dp)); Txt(n.title, 14.sp, onPress(a, if (n.selected) TextMain else TextDim), FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun TopBar(app: AppState, narrow: Boolean = false) {
    val g = app.group
    Row(Modifier.fillMaxWidth().height(52.dp).padding(start = 6.dp, end = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Txt(L.tv(), 25.sp, weight = FontWeight.Bold)
        Spacer(Modifier.width(12.dp))
        Txt("${g.title}  ·  ${g.channels.size}", 13.sp, LocalAccent.current, FontWeight.SemiBold, Modifier.weight(1f))
        Press({ app.go(Screen.Search) }, Modifier.size(220.dp, 38.dp), shape = CircleShape, idle = Surface1) { a ->
            Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Search, null, Modifier.size(18.dp), onPress(a, TextDim)); Spacer(Modifier.width(8.dp)); Txt(L.searchHint(), 13.sp, onPress(a, TextDim))
            }
        }
        Spacer(Modifier.width(if (narrow) 12.dp else 18.dp))
        Column(horizontalAlignment = Alignment.End) {
            Txt(hm(app.nowSec * 1000), 22.sp, LocalAccent.current, FontWeight.Bold, lineHeight = 24.sp)
            Txt(SimpleDateFormat("EEE, d MMMM", Locale(lang.code)).format(Date(app.nowSec * 1000)), 11.sp, TextDim, lineHeight = 13.sp)
        }
    }
}

@Composable
fun GroupList(app: AppState, modifier: Modifier, service: Boolean = true, narrow: Boolean = false) {
    val groups = app.groups.filter { service || it.key != Group.FAV && it.key != Group.HIST }
    val st = rememberLazyListState((groups.indexOfFirst { it.key == app.groupKey } - 2).coerceAtLeast(0))
    Row(modifier.padding(start = 6.dp, top = 6.dp, bottom = 6.dp)) {
        LazyColumn(Modifier.weight(1f), st, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(groups, key = { it.key }, contentType = { 0 }) { g ->
                val on = g.key == app.groupKey
                Press({ app.selectGroup(g.key) }, Modifier.fillMaxWidth().height(40.dp), selected = on, shape = RoundedCornerShape(11.dp)) { a ->
                    Row(Modifier.fillMaxSize().padding(horizontal = if (narrow) 8.dp else 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Txt(g.title, 13.sp, onPress(a, if (on) TextMain else TextDim), FontWeight.SemiBold, Modifier.weight(1f))
                        Txt("${g.channels.size}", 11.sp, if (on) LocalAccent.current else TextDim, FontWeight.SemiBold)
                    }
                }
            }
        }
        Scroller(st, Modifier.width(if (narrow) 18.dp else 26.dp))
    }
}

@Composable
fun ChannelList(app: AppState, modifier: Modifier, focus: FocusRequester, narrow: Boolean = false, onOpen: (Channel) -> Unit) {
    val list = app.group.channels
    val cur = app.player.channel?.id
    val start = list.indexOfFirst { it.id == cur }.coerceAtLeast(0)
    key(app.groupKey) {
        val st = rememberLazyListState((start - 3).coerceAtLeast(0))
        Row(modifier.fillMaxHeight().padding(start = 8.dp)) {
            if (list.isEmpty()) Box(Modifier.weight(1f).fillMaxHeight(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Txt(L.emptyFav(), 18.sp, TextDim); Spacer(Modifier.height(6.dp)); Txt(L.holdFav(), 13.sp, TextDim) }
            }
            else LazyColumn(Modifier.weight(1f), st, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                itemsIndexed(list, key = { _, c -> c.id }, contentType = { _, _ -> 0 }) { i, ch -> ChannelRow(app, ch, ch.id == cur, if (i == start) focus else null, narrow) { onOpen(ch) } }
            }
            Scroller(st, Modifier.width(if (narrow) 18.dp else 28.dp))
        }
        focus.grab(app.ready)
    }
}

private val q4k = Regex("""\b(4K|UHD)\b""", RegexOption.IGNORE_CASE)
private val qHd = Regex("""\b(FHD|HD)\b""", RegexOption.IGNORE_CASE)
/** Метка качества по названию: «Первый канал UHD» → 4K. */
fun qualityOf(name: String): String? = if (q4k.containsMatchIn(name)) "4K" else qHd.find(name)?.value?.uppercase()

@Composable
fun ChannelRow(app: AppState, ch: Channel, playing: Boolean, focus: FocusRequester?, narrow: Boolean = false, onOpen: () -> Unit) {
    val fav = ch.id in app.favorites
    val p = app.nowOn(ch)
    Row(Modifier.fillMaxWidth().height(54.dp), verticalAlignment = Alignment.CenterVertically) {
        Press(onOpen, Modifier.weight(1f).fillMaxHeight(), onLong = { app.toggleFav(ch) }, selected = playing, focus = focus, shape = RoundedCornerShape(13.dp)) { a ->
            Row(Modifier.fillMaxSize().padding(start = 4.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(if (narrow) 28.dp else 36.dp), Alignment.Center) { Txt("${ch.num}", 12.sp, if (playing) LocalAccent.current else TextDim, FontWeight.SemiBold) }
                Logo(ch.name, app.logo(ch), if (narrow) Modifier.size(40.dp, 30.dp) else Modifier.size(48.dp, 36.dp), radius = 8.dp)
                Spacer(Modifier.width(if (narrow) 8.dp else 11.dp))
                Column(Modifier.weight(1f)) {
                    // без передачи название может занять две строки
                    Txt(ch.name, if (narrow) 14.sp else 15.sp, onPress(a), FontWeight.SemiBold, lines = if (p == null) 2 else 1, lineHeight = 18.sp)
                    if (p != null) {
                        Txt(p.title, 12.sp, TextDim, lineHeight = 15.sp)
                        Spacer(Modifier.height(3.dp))
                        Bar((app.nowSec - p.start).toFloat() / (p.stop - p.start), Modifier.fillMaxWidth(0.72f).height(3.dp), back = Color(0x1FFFFFFF))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    qualityOf(ch.name)?.let { Tag(it, if (it == "4K") LocalAccent.current else TextDim) }
                    if (ch.archiveDays > 0) Row(Modifier.clip(RoundedCornerShape(5.dp)).background(Surface2).padding(horizontal = 4.dp, vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Replay, null, Modifier.size(11.dp), TextDim); Spacer(Modifier.width(2.dp)); Txt("${ch.archiveDays}", 10.sp, TextDim, FontWeight.Bold)
                    }
                }
            }
        }
        // звёздочка отдельно — для курсора
        RoundBtn(if (fav) Icons.Rounded.Star else Icons.Rounded.StarOutline, size = if (narrow) 30.dp else 36.dp, idle = Color.Transparent, tint = if (fav) LocalAccent.current else Color(0xFF4A5563)) { app.toggleFav(ch) }
    }
}

@Composable
private fun PreviewPane(app: AppState, modifier: Modifier, narrow: Boolean = false) {
    val pl = app.player
    val ch = pl.channel
    Column(modifier.fillMaxHeight().padding(start = 8.dp)) {
        Box {
            PreviewBox(app, Modifier.fillMaxWidth().aspectRatio(16f / 9))
            if (ch != null) Row(Modifier.padding(8.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xB3000000)).padding(horizontal = 7.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).background(if (pl.atLive) Color(0xFFFF4D4D) else TextDim, CircleShape)); Spacer(Modifier.width(5.dp))
                Txt(if (pl.atLive) "LIVE" else L.recording(), 10.sp, weight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(10.dp))
        if (ch == null) {
            Txt(L.pickChannel(), 20.sp, weight = FontWeight.Bold); Spacer(Modifier.height(4.dp))
            Txt(L.holdFav(), 13.sp, TextDim, lines = 2); return@Column
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Logo(ch.name, app.logo(ch), Modifier.size(38.dp, 28.dp), 11.sp, radius = 7.dp); Spacer(Modifier.width(9.dp))
            Txt("${ch.num}", 13.sp, LocalAccent.current, FontWeight.Bold); Spacer(Modifier.width(7.dp))
            Txt(ch.name, 13.sp, TextDim, FontWeight.SemiBold, Modifier.weight(1f))
            if (pl.info.isNotEmpty()) Tag(pl.info.substringBefore(" · "))
        }
        Spacer(Modifier.height(6.dp))
        val p = pl.program
        Txt(p?.title ?: L.noProgram(), 20.sp, weight = FontWeight.Bold, lines = 2, lineHeight = 24.sp)
        (pl.message ?: if (pl.buffering) L.buffering() else null)?.let { Txt(it, 13.sp, LocalAccent.current, FontWeight.SemiBold, lines = 2) }
        if (p != null) {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt("${hm(p.start * 1000)} – ${hm(p.stop * 1000)}", 12.sp, TextDim, FontWeight.SemiBold); Spacer(Modifier.width(10.dp))
                Bar((pl.contentMs / 1000 - p.start).toFloat() / (p.stop - p.start), Modifier.weight(1f).height(4.dp)); Spacer(Modifier.width(10.dp))
                Txt("${((p.stop - pl.contentMs / 1000) / 60).coerceAtLeast(0)} ${L.minLeft()}", 11.sp, TextDim)
            }
            p.desc?.takeIf { it.isNotBlank() }?.let { Spacer(Modifier.height(6.dp)); Txt(it, 12.sp, TextDim, lines = 3, lineHeight = 16.sp) }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // на узкой панели длинная надпись («На весь экран») сокращается, круглые кнопки остаются видны
            Btn(L.full(), Icons.Rounded.Fullscreen, Modifier.weight(1f, fill = false), primary = true) { app.go(Screen.Player) }
            RoundBtn(Icons.Rounded.Replay, size = if (narrow) 42.dp else 46.dp) { app.go(Screen.Guide(true, ch.id)) }
            RoundBtn(Icons.Rounded.Stop, size = if (narrow) 42.dp else 46.dp) { pl.stop() }
        }
        Spacer(Modifier.height(10.dp))
        val next = pl.programs.filter { it.start > pl.contentMs / 1000 }.take(6)
        Column(Modifier.weight(1f).clip(RoundedCornerShape(0.dp))) {
            for (n in next) Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Txt(hm(n.start * 1000), 12.sp, LocalAccent.current, FontWeight.SemiBold, Modifier.width(46.dp))
                Txt(n.title, 12.sp, TextDim)
            }
        }
    }
}

/** Место, куда ложится живое видео: сам плеер нарисован слоем ниже. */
@Composable
fun PreviewBox(app: AppState, modifier: Modifier) {
    val pl = app.player
    Press({ if (pl.channel != null) app.go(Screen.Player) }, modifier.onGloballyPositioned { app.previewRect = it.boundsInRoot() }.border(1.dp, Line, RoundedCornerShape(6.dp)),
        shape = RoundedCornerShape(6.dp), idle = if (pl.channel == null) Surface1 else Color.Transparent) { }
}


// ======================= Вариант «Сетка»: разделы сверху, каналы сеткой =======================
@Composable
fun HomeGrid(app: AppState) {
    val first = remember { FocusRequester() }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(start = 78.dp, end = 10.dp, top = 10.dp, bottom = 8.dp)) {
            TopBar(app)
            GroupChips(app)
            Spacer(Modifier.height(8.dp))
            ChannelGrid(app, Modifier.weight(1f), first)
        }
        Rail(app, Modifier.align(Alignment.CenterStart))
    }
}

/** Разделы одной строкой. */
@Composable
private fun GroupChips(app: AppState) {
    val groups = app.groups.filter { it.key != Group.FAV && it.key != Group.HIST }
    val st = rememberLazyListState((groups.indexOfFirst { it.key == app.groupKey } - 1).coerceAtLeast(0))
    Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
        ArrowLeft(st)
        LazyRow(Modifier.weight(1f), st, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            items(groups, key = { it.key }, contentType = { 0 }) { g ->
                val on = g.key == app.groupKey
                Press({ app.selectGroup(g.key) }, Modifier.height(36.dp), selected = on, shape = CircleShape, idle = Surface1) { a ->
                    Row(Modifier.fillMaxHeight().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Txt(g.title, 13.sp, onPress(a, if (on) TextMain else TextDim), FontWeight.SemiBold); Spacer(Modifier.width(7.dp))
                        Txt("${g.channels.size}", 11.sp, if (on) LocalAccent.current else TextDim, FontWeight.SemiBold)
                    }
                }
            }
        }
        ArrowRight(st)
    }
}

@Composable
private fun ChannelGrid(app: AppState, modifier: Modifier, focus: FocusRequester) {
    val cols = app.settings.gridCols.coerceIn(6, 10)
    val list = app.group.channels
    val cur = app.player.channel?.id
    val start = list.indexOfFirst { it.id == cur }.coerceAtLeast(0)
    val rows = remember(list, cols) { list.chunked(cols) }
    val cellH = when { cols <= 6 -> 104.dp; cols <= 8 -> 88.dp; else -> 76.dp }
    key(app.groupKey, cols) {
        val st = rememberLazyListState((start / cols - 1).coerceAtLeast(0))
        Row(modifier.fillMaxWidth()) {
            if (list.isEmpty()) Box(Modifier.weight(1f).fillMaxHeight(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Txt(L.emptyFav(), 18.sp, TextDim); Spacer(Modifier.height(6.dp)); Txt(L.holdFav(), 13.sp, TextDim) }
            }
            else LazyColumn(Modifier.weight(1f), st, contentPadding = PaddingValues(top = 2.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                itemsIndexed(rows, key = { _, r -> r[0].id }, contentType = { _, _ -> 0 }) { ri, row ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        row.forEachIndexed { i, ch ->
                            GridCell(app, ch, ch.id == cur, if (ri * cols + i == start) focus else null, Modifier.weight(1f).height(cellH), cols) {
                                if (app.player.channel?.id != ch.id) app.play(ch); app.go(Screen.Player)
                            }
                        }
                        repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            Scroller(st, Modifier.width(30.dp))
        }
        focus.grab(app.ready)
    }
}

@Composable
private fun GridCell(app: AppState, ch: Channel, playing: Boolean, focus: FocusRequester?, modifier: Modifier, cols: Int, onOpen: () -> Unit) {
    val big = cols <= 7
    Press(onOpen, modifier, onLong = { app.toggleFav(ch) }, selected = playing, idle = Surface1, focus = focus, shape = RoundedCornerShape(12.dp)) { a ->
        Column(Modifier.fillMaxSize().clearAndSetSemantics { }.padding(horizontal = 6.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().weight(1f)) {
                Logo(ch.name, app.logo(ch), Modifier.align(Alignment.Center).size(if (big) 66.dp else if (cols <= 8) 56.dp else 46.dp, if (big) 46.dp else if (cols <= 8) 40.dp else 32.dp), radius = 8.dp)
                Txt("${ch.num}", 9.sp, if (playing) LocalAccent.current else TextDim, FontWeight.SemiBold, Modifier.align(Alignment.TopStart))
                Column(Modifier.align(Alignment.TopEnd), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (ch.id in app.favorites) Icon(Icons.Rounded.Star, null, Modifier.size(12.dp), LocalAccent.current)
                    else if (qualityOf(ch.name) == "4K") Tag("4K", LocalAccent.current)
                    if (ch.archiveDays > 0 && cols <= 8) Icon(Icons.Rounded.Replay, null, Modifier.size(11.dp), TextDim)
                }
            }
            Txt(ch.name, if (big) 12.sp else 11.sp, onPress(a, if (playing) TextMain else TextDim), FontWeight.SemiBold, lineHeight = 14.sp)
        }
    }
}

// ======================= Вариант 2: плитки =======================
@Composable
fun HomeTiles(app: AppState) {
    val first = remember { FocusRequester() }
    var hero by remember { mutableStateOf<Channel?>(null) }
    val fresh = app.groups.filter { it.channels.isNotEmpty() && it.key != Group.ALL }
    val rows = if (fresh.isEmpty()) app.groups.filter { it.channels.isNotEmpty() } else fresh
    val nav = navItems(app).drop(3)
    Column(Modifier.fillMaxSize()) {
        LazyRow(Modifier.fillMaxWidth().padding(top = 10.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(nav) { n ->
                Press(n.run, Modifier.height(44.dp), shape = CircleShape) { a ->
                    Row(Modifier.fillMaxHeight().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(n.icon, null, Modifier.size(20.dp), onPress(a)); Spacer(Modifier.width(8.dp)); Txt(n.title, 14.sp, onPress(a), FontWeight.SemiBold)
                    }
                }
            }
        }
        // крупный блок: что под курсором и живое превью
        Row(Modifier.fillMaxWidth().height(176.dp).padding(horizontal = 24.dp, vertical = 8.dp)) {
            val ch = hero ?: app.player.channel
            Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.Center) {
                if (ch == null) Txt(L.nothingPlaying(), 30.sp, weight = FontWeight.Bold)
                else {
                    val p = app.nowOn(ch)
                    Txt(ch.group.ifEmpty { L.noGroup() }, 13.sp, LocalAccent.current, FontWeight.SemiBold)
                    Txt(ch.name, 30.sp, weight = FontWeight.Bold)
                    Txt(p?.title ?: L.noProgram(), 16.sp, TextDim, lines = 2)
                    if (p != null) { Spacer(Modifier.height(8.dp)); Bar((app.nowSec - p.start).toFloat() / (p.stop - p.start), Modifier.width(260.dp).height(4.dp)) }
                }
            }
            if (app.player.channel != null) PreviewBox(app, Modifier.fillMaxHeight().aspectRatio(16f / 9))
        }
        val st = rememberLazyListState()
        Row(Modifier.weight(1f)) {
            LazyColumn(Modifier.weight(1f), st, contentPadding = PaddingValues(bottom = 20.dp)) {
                itemsIndexed(rows, key = { _, g -> g.key }, contentType = { _, _ -> 0 }) { gi, g ->
                    Column(Modifier.padding(top = 8.dp)) {
                        Txt("${g.title}  ·  ${g.channels.size}", 16.sp, weight = FontWeight.Bold, modifier = Modifier.padding(start = 24.dp, bottom = 6.dp))
                        val rs = rememberLazyListState()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ArrowLeft(rs, Modifier.height(96.dp).width(28.dp))
                            LazyRow(Modifier.weight(1f), rs, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                itemsIndexed(g.channels, key = { _, c -> c.id }, contentType = { _, _ -> 0 }) { i, ch ->
                                    Tile(app, ch, if (gi == 0 && i == 0) first else null, { hero = ch }) { app.selectGroup(g.key); if (app.player.channel?.id != ch.id) app.play(ch); app.go(Screen.Player) }
                                }
                            }
                            ArrowRight(rs, Modifier.height(96.dp).width(28.dp))
                        }
                    }
                }
            }
            Scroller(st)
        }
    }
    first.grab(app.ready)
}

@Composable
private fun Tile(app: AppState, ch: Channel, focus: FocusRequester?, onActive: () -> Unit, onOpen: () -> Unit) {
    val p = app.nowOn(ch)
    Press(onOpen, Modifier.size(172.dp, 100.dp), onLong = { app.toggleFav(ch) }, idle = Surface1, grow = 1.04f, focus = focus, onActive = onActive, shape = RoundedCornerShape(14.dp)) { a ->
        Column(Modifier.fillMaxSize().padding(10.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Logo(ch.name, app.logo(ch), Modifier.size(58.dp, 38.dp), 16.sp)
                Spacer(Modifier.weight(1f))
                if (ch.id in app.favorites) Icon(Icons.Rounded.Star, null, Modifier.size(16.dp), LocalAccent.current)
                if (ch.archiveDays > 0) Icon(Icons.Rounded.Replay, null, Modifier.size(16.dp), onPress(a, TextDim))
            }
            Spacer(Modifier.weight(1f))
            Txt(ch.name, 13.sp, onPress(a), FontWeight.SemiBold)
            Txt(p?.title ?: " ", 11.sp, TextDim)
        }
    }
}

// ======================= Вариант 3: сразу видео, панель каналов поверх =======================
@Composable
fun HomeVideo(app: AppState) {
    LaunchedEffect(Unit) { if (app.player.channel == null) app.panelOpen = true }
    PlayerScreen(app, home = true)
}

/** Панель каналов поверх видео — для плеера и третьего варианта. */
@Composable
fun SidePanel(app: AppState, onClose: () -> Unit) {
    val f = remember { FocusRequester() }
    Row(Modifier.fillMaxSize()) {
        // край панели мягко уходит в видео; непрозрачная панель — без перехода
        val a = LocalPanelAlpha.current
        val c = Color(0xFF080C12)
        Row(Modifier.fillMaxHeight().width(700.dp).background(if (a >= 1f) SolidColor(c) else Brush.horizontalGradient(0f to c.copy(alpha = a), 0.85f to c.copy(alpha = a * 0.96f), 1f to c.copy(alpha = a * 0.75f)))) {
            Column(Modifier.width(230.dp).fillMaxHeight()) {
                Row(Modifier.padding(start = 12.dp, top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundBtn(Icons.Rounded.Close, onClick = onClose)
                    RoundBtn(Icons.Rounded.Search) { app.go(Screen.Search) }
                    RoundBtn(Icons.AutoMirrored.Rounded.PlaylistAdd) { app.go(Screen.Sources) }
                    RoundBtn(Icons.Rounded.Settings) { app.go(Screen.Settings) }
                }
                GroupList(app, Modifier.fillMaxWidth().weight(1f))
            }
            ChannelList(app, Modifier.weight(1f), f) { ch -> if (app.player.channel?.id != ch.id) app.play(ch); onClose() }
        }
        // щелчок мимо панели закрывает её
        Box(Modifier.weight(1f).fillMaxHeight().tap(onClose))
    }
}
