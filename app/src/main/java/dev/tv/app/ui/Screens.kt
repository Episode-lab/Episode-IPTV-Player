// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Environment
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import dev.tv.app.*
import dev.tv.app.data.Channel
import dev.tv.app.data.PhoneServer
import dev.tv.app.data.Prog
import dev.tv.app.data.SourceType
import dev.tv.app.player.EngineMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

fun Modifier.clipTo(r: Int) = this.clip(RoundedCornerShape(r.dp))

@Composable fun BackLayer(enabled: Boolean, f: () -> Unit) = BackHandler(enabled, f)

/**
 * Поле ввода: щелчок курсором открывает клавиатуру, стрелки пульта уходят на соседние кнопки.
 * Когда клавиатура открылась, список с полем прокручивается так, чтобы поле было видно над ней.
 */
@OptIn(ExperimentalLayoutApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun Field(value: String, hint: String, modifier: Modifier = Modifier, url: Boolean = false, secret: Boolean = false, focus: FocusRequester? = null, onDone: () -> Unit = {}, onChange: (String) -> Unit) {
    var on by remember { mutableStateOf(false) }
    val fm = LocalFocusManager.current
    val bring = remember { BringIntoViewRequester() }
    val ime = WindowInsets.isImeVisible
    // ждём, пока клавиатура доедет и экран станет ниже
    LaunchedEffect(on, ime) { if (on && ime) { delay(300); bring.bringIntoView() } }
    BasicTextField(value, onChange, modifier.height(52.dp).bringIntoViewRequester(bring).let { if (focus != null) it.focusRequester(focus) else it }.onFocusChanged { on = it.isFocused }
        .onPreviewKeyEvent { e -> if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionDown) fm.moveFocus(FocusDirection.Down) else if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionUp) fm.moveFocus(FocusDirection.Up) else false }
        .clipTo(12).background(Surface2).border(2.dp, if (on) LocalAccent.current else Color.Transparent, RoundedCornerShape(12.dp)),
        singleLine = true, textStyle = TextStyle(TextMain, 16.sp, fontFamily = Manrope), cursorBrush = SolidColor(LocalAccent.current),
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = !url, keyboardType = if (secret) KeyboardType.Password else if (url) KeyboardType.Uri else KeyboardType.Text, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        visualTransformation = if (secret) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        decorationBox = { inner -> Box(Modifier.fillMaxSize().padding(horizontal = 16.dp), Alignment.CenterStart) { if (value.isEmpty()) Txt(hint, 16.sp, TextDim); inner() } })
}

// ======================= Плейлисты =======================
/** Открывает партнёрскую ссылку в браузере. Если браузера нет (часть приставок), ничего не происходит. */
fun openPartner(ctx: android.content.Context) {
    try { ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://" + PARTNER_URL)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
}

@Composable
fun SourcesScreen(app: AppState) {
    val f = remember { FocusRequester() }
    val ctx = LocalContext.current
    val welcome = app.sources.isEmpty()
    // узкий экран (телефон): приветствие над строкой языков, карточки ниже и названия в две строки
    WidthBox { narrow ->
    val cardH = if (!welcome) 120.dp else if (narrow) 170.dp else 190.dp
    Column(Modifier.fillMaxSize()) {
        if (welcome && narrow) Column(Modifier.fillMaxWidth().padding(start = 40.dp, end = 40.dp, top = 18.dp)) {
            Txt(L.welcome(), 28.sp, weight = FontWeight.Bold); Txt(L.welcomeSub(), 15.sp, TextDim, lines = 2)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (l in Lang.entries) Chip(l.title, lang == l) { app.setLanguage(l) } }
        }
        else if (welcome) Row(Modifier.fillMaxWidth().padding(start = 40.dp, end = 40.dp, top = 34.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Txt(L.welcome(), 32.sp, weight = FontWeight.Bold); Txt(L.welcomeSub(), 16.sp, TextDim) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (l in Lang.entries) Chip(l.title, lang == l) { app.setLanguage(l) } }
        } else Header(L.playlists(), { app.back() })
        Column(Modifier.weight(1f).padding(horizontal = 40.dp)) {
            if (!welcome) {
                val ls = rememberLazyListState()
                Row(Modifier.weight(1f)) {
                    LazyColumn(Modifier.weight(1f), ls, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(app.sources, key = { it.id }) { s ->
                            var ask by remember { mutableStateOf(false) }
                            LaunchedEffect(ask) { if (ask) { delay(4000); ask = false } }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Press({ if (s.id == app.activeId) app.home() else app.openSource(s) }, Modifier.weight(1f).height(62.dp), idle = Surface1, selected = s.id == app.activeId) { a ->
                                    Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(typeIcon(s.type), null, Modifier.size(26.dp), onPress(a, LocalAccent.current)); Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) { Txt(s.name, 16.sp, onPress(a), FontWeight.Bold); Txt("${L.channels(s.count)} · ${dayName(s.updatedAt / 1000)}, ${hm(s.updatedAt)}", 12.sp, onPress(a, TextDim)) }
                                        if (s.id == app.activeId) Txt(L.active(), 13.sp, onPress(a, LocalAccent.current), FontWeight.Bold)
                                    }
                                }
                                if (s.url.isNotEmpty()) Btn(L.update(), Icons.Rounded.Refresh) { app.refreshSource(s) }
                                Btn(if (ask) L.sure() else L.delete(), Icons.Rounded.Delete) { if (ask) app.deleteSource(s) else ask = true }
                            }
                        }
                    }
                    Scroller(ls)
                }
                Txt(L.add(), 18.sp, weight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            } else Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = if (welcome && !narrow) 130.dp else if (narrow) 16.dp else 24.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                SourceType.entries.forEachIndexed { i, t ->
                    Press({ app.go(Screen.Add(t)) }, Modifier.weight(1f).height(cardH), idle = Surface1, grow = 1.02f, shape = RoundedCornerShape(18.dp), focus = if (i == 0) f else null) { a ->
                        Column(Modifier.fillMaxSize().padding(18.dp), Arrangement.SpaceBetween) {
                            Icon(typeIcon(t), null, Modifier.size(if (!welcome) 32.dp else if (narrow) 38.dp else 46.dp), onPress(a, LocalAccent.current))
                            Column { Txt(typeTitle(t), if (narrow) 17.sp else 19.sp, onPress(a), FontWeight.Bold, lines = if (narrow) 2 else 1); Txt(typeSub(t), 13.sp, onPress(a, TextDim), lines = if (narrow) 3 else 2) }
                        }
                    }
                }
                // третья-четвёртая карточка: получить плейлист по партнёрской ссылке (адрес виден на карточке)
                Press({ openPartner(ctx) },
                    Modifier.weight(1f).height(cardH), idle = Surface1, grow = 1.02f, shape = RoundedCornerShape(18.dp)) { a ->
                    Column(Modifier.fillMaxSize().padding(18.dp), Arrangement.SpaceBetween) {
                        Icon(Icons.Rounded.PersonAdd, null, Modifier.size(if (!welcome) 32.dp else if (narrow) 38.dp else 46.dp), onPress(a, LocalAccent.current))
                        Column { Txt(L.partnerBtn(), if (narrow) 15.sp else 19.sp, onPress(a), FontWeight.Bold, lines = if (narrow) 4 else 2, lineHeight = if (narrow) 18.sp else 19.sp * 1.3f); Txt(L.partnerTitle(), 13.sp, onPress(a, TextDim), lines = 2) }
                    }
                }
            }
        }
    }
    }
    f.grab()
}

private fun typeIcon(t: SourceType): ImageVector = when (t) { SourceType.FILE -> Icons.Rounded.Usb; SourceType.LINK -> Icons.Rounded.Link; SourceType.PHONE -> Icons.Rounded.QrCode2 }
private fun typeTitle(t: SourceType) = when (t) { SourceType.FILE -> L.byFile(); SourceType.LINK -> L.byLink(); SourceType.PHONE -> L.byPhone() }
private fun typeSub(t: SourceType) = when (t) { SourceType.FILE -> L.byFileSub(); SourceType.LINK -> L.byLinkSub(); SourceType.PHONE -> L.byPhoneSub() }
private fun typeHelp(t: SourceType) = when (t) { SourceType.FILE -> L.fileHelp(); SourceType.LINK -> L.linkHelp(); SourceType.PHONE -> L.phoneHelp() }

@Composable
fun Chip(text: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) = ChipView(text, on, modifier, onClick)

@Composable
private fun ChipView(text: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) =
    Press(onClick, modifier.height(40.dp), idle = if (on) LocalAccent.current else Surface2, activeBg = if (on) Color.White else null, shape = CircleShape) { _ -> Box(Modifier.fillMaxHeight().padding(horizontal = 16.dp), Alignment.Center) { Txt(text, 14.sp, if (on) Ink else TextMain, FontWeight.SemiBold) } }

/** Добавление плейлиста. Внизу инструкция для выбранного способа; при открытой клавиатуре она прячется, чтобы поле было видно. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddScreen(app: AppState, type: SourceType) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    fun run(f: suspend () -> String?) { if (!busy) { busy = true; error = null; scope.launch { error = f(); busy = false } } }
    Column(Modifier.fillMaxSize()) {
        Header(L.add(), { app.back() }) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (t in SourceType.entries) Chip(typeTitle(t), t == type) { if (t != type) { app.back(); app.go(Screen.Add(t)) } } }
        }
        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 40.dp)) {
            when (type) {
                SourceType.FILE -> FilePick({ f -> run { app.addFile(f) } }, { u -> run { app.addUri(u) } }, { error = it })
                SourceType.LINK -> LinkForm { u, n -> run { app.addLink(u, n) } }
                SourceType.PHONE -> PhonePane({ u -> run { app.addLink(u, "", SourceType.PHONE) } }, { n, b -> run { app.addBytes(n, b) } })
            }
            if (busy) Box(Modifier.fillMaxSize().background(Color(0xCC0A0D12)), Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(34.dp), LocalAccent.current); Spacer(Modifier.width(16.dp)); Txt(L.loading(), 18.sp) }
            }
        }
        error?.let { Row(Modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = 6.dp).clipTo(12).background(Color(0xFF4A1F1F)).padding(12.dp)) { Icon(Icons.Rounded.ErrorOutline, null, tint = TextMain); Spacer(Modifier.width(10.dp)); Txt(it, 15.sp, lines = 2) } }
        if (!WindowInsets.isImeVisible) Column(Modifier.fillMaxWidth().padding(start = 40.dp, end = 40.dp, top = 6.dp, bottom = 18.dp).clipTo(16).background(Surface1).padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.HelpOutline, null, Modifier.size(20.dp), LocalAccent.current); Spacer(Modifier.width(8.dp)); Txt(L.howTo(), 15.sp, weight = FontWeight.Bold) }
            Txt(typeHelp(type), 13.5.sp, Color(0xFFC6CFDA), lines = 8, lineHeight = 19.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun LinkForm(onLoad: (String, String) -> Unit) {
    var url by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    val f = remember { FocusRequester() }
    Column(Modifier.fillMaxSize(), Arrangement.spacedBy(12.dp, Alignment.CenterVertically)) {
        Field(url, L.linkHint(), Modifier.fillMaxWidth(), url = true, focus = f, onDone = { onLoad(url, name) }) { url = it }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Field(name, L.nameHint(), Modifier.weight(1f)) { name = it }
            Btn(L.load(), Icons.Rounded.Download, Modifier.height(52.dp), primary = true) { onLoad(url, name) }
        }
    }
    f.grab()
}

private class Entry(val file: File, val title: String, val dir: Boolean)

private fun roots(ctx: Context): List<Entry> {
    val main = Environment.getExternalStorageDirectory()
    val usb = (ctx.getExternalFilesDirs(null).filterNotNull().map { File(it.path.substringBefore("/Android/data")) } + (File("/storage").listFiles()?.toList() ?: emptyList()))
        .filter { it.path != main.path && it.name !in setOf("self", "emulated") && it.canRead() }.distinctBy { it.path }
    return usb.map { Entry(it, "${L.usb()} ${it.name}", true) } + Entry(main, L.storage(), true) + Entry(File(main, "Download"), "Download", true)
}

/**
 * Свой просмотр флешки и памяти (удобно с пульта) и системный выбор файла.
 * Android 11+ при targetSdk 35 показывает своему просмотру не все файлы, а Android 13+ не даёт разрешение на чтение вовсе:
 * тогда файл открывают через системный выбор. На части ТВ-приставок системного выбора нет — тогда подсказка.
 */
@Composable
private fun FilePick(onPick: (File) -> Unit, onDoc: (android.net.Uri) -> Unit, onError: (String) -> Unit) {
    val ctx = LocalContext.current
    val legacy = android.os.Build.VERSION.SDK_INT <= 32
    fun has() = !legacy || ctx.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    var ok by remember { mutableStateOf(has()) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok = it }
    val get = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u -> if (u != null) onDoc(u) }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) onDoc(u) }
    fun system() {
        try { open.launch(arrayOf("*/*")) } catch (e: android.content.ActivityNotFoundException) {
            try { get.launch("*/*") } catch (e: android.content.ActivityNotFoundException) { onError(L.noPicker()) }
        }
    }
    val f = remember { FocusRequester() }
    if (!ok) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Btn(L.needAccess(), Icons.Rounded.FolderOpen, primary = true, focus = f) { ask.launch(Manifest.permission.READ_EXTERNAL_STORAGE) }
                Btn(L.sysPick(), Icons.Rounded.FileOpen) { system() }
            }
        }
        f.grab(); return
    }
    // флешку могли вставить уже при открытом экране
    var rootList by remember { mutableStateOf(roots(ctx)) }
    LaunchedEffect(Unit) { while (true) { delay(3000); rootList = withContext(Dispatchers.IO) { roots(ctx) } } }
    var dir by remember { mutableStateOf(rootList.first().file) }
    var items by remember { mutableStateOf<List<Entry>>(emptyList()) }
    LaunchedEffect(dir) {
        items = withContext(Dispatchers.IO) {
            (dir.listFiles() ?: emptyArray()).filter { !it.name.startsWith(".") && (it.isDirectory || it.extension.lowercase() in setOf("m3u", "m3u8")) }
                .sortedWith(compareBy({ it.isFile }, { it.name.lowercase() })).map { Entry(it, it.name, it.isDirectory) }
        }
    }
    val isRoot = rootList.any { it.file == dir }
    BackLayer(!isRoot) { dir.parentFile?.let { dir = it } }
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.width(230.dp), Arrangement.spacedBy(6.dp)) {
            rootList.forEachIndexed { i, r -> FileRow(r, dir.path.startsWith(r.file.path), if (i == 0) f else null) { dir = r.file } }
            Spacer(Modifier.height(6.dp))
            Press({ system() }, Modifier.fillMaxWidth().height(46.dp), idle = Surface2) { a ->
                Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.FileOpen, null, Modifier.size(22.dp), onPress(a, LocalAccent.current)); Spacer(Modifier.width(12.dp))
                    Txt(L.sysPick(), 14.sp, onPress(a), FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.width(16.dp))
        val ls = rememberLazyListState()
        Row(Modifier.weight(1f)) {
            LazyColumn(Modifier.weight(1f), ls, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!isRoot) item { FileRow(Entry(dir, "↑  ${L.up()}", true), false, null) { dir.parentFile?.let { dir = it } } }
                if (items.none { !it.dir }) item { Txt(L.emptyDir(), 14.sp, TextDim, modifier = Modifier.padding(12.dp)) }
                items(items, key = { it.file.path }) { e -> FileRow(e, false, null) { if (e.dir) dir = e.file else onPick(e.file) } }
            }
            Scroller(ls)
        }
    }
    f.grab()
}

@Composable
private fun FileRow(e: Entry, sel: Boolean, focus: FocusRequester?, onClick: () -> Unit) = Press(onClick, Modifier.fillMaxWidth().height(46.dp), selected = sel, idle = Surface1, focus = focus) { a ->
    Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (e.dir) Icons.Rounded.Folder else Icons.Rounded.PlaylistPlay, null, Modifier.size(22.dp), onPress(a, if (e.dir) TextDim else LocalAccent.current)); Spacer(Modifier.width(12.dp))
        Txt(e.title, 14.sp, onPress(a), FontWeight.SemiBold)
    }
}

@Composable
private fun PhonePane(onLink: (String) -> Unit, onFile: (String, ByteArray) -> Unit) {
    val scope = rememberCoroutineScope()
    var addr by remember { mutableStateOf<String?>(null) }
    var started by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val s = PhoneServer({ phonePage() }, { l -> scope.launch { onLink(l) } }, { n, b -> scope.launch { onFile(n, b) } })
        val job = scope.launch { addr = withContext(Dispatchers.IO) { s.start() }; started = true }
        onDispose { job.cancel(); s.stop() }
    }
    val a = addr
    if (a == null) { if (started) Box(Modifier.fillMaxSize(), Alignment.Center) { Txt(L.noNet(), 18.sp) }; return }
    val qr = remember(a) { qrBitmap(a) }
    Row(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterVertically) {
        Box(Modifier.fillMaxHeight(0.96f).aspectRatio(1f).clipTo(16).background(Color.White).padding(10.dp)) { Image(qr.asImageBitmap(), null, Modifier.fillMaxSize(), filterQuality = FilterQuality.None) }
        Spacer(Modifier.width(36.dp))
        Column { Txt(L.byPhoneSub(), 22.sp, weight = FontWeight.Bold); Spacer(Modifier.height(10.dp)); Txt(a, 20.sp, LocalAccent.current, FontWeight.SemiBold) }
    }
}

private fun qrBitmap(t: String): Bitmap {
    val m = QRCodeWriter().encode(t, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.MARGIN to 1))
    val px = IntArray(m.width * m.height) { if (m.get(it % m.width, it / m.width)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt() }
    return Bitmap.createBitmap(px, m.width, m.height, Bitmap.Config.ARGB_8888)
}

private fun phonePage() = """<!doctype html><html lang="${lang.code}"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Episode IPTV</title>
<style>body{margin:0;background:#0a0d12;color:#f2f5f8;font:17px/1.45 system-ui,sans-serif;padding:28px 20px;max-width:520px;margin:auto}h1{font-size:26px}textarea,button,input{width:100%;box-sizing:border-box;font:inherit;border-radius:12px;border:0;padding:14px;margin:8px 0}textarea,input{background:#1c232e;color:#f2f5f8;min-height:54px}button{background:#ff6b3d;color:#0a0d12;font-weight:700;min-height:54px}p{color:#98a4b3}#m{color:#f2f5f8;font-weight:600}</style>
<h1>${L.add()}</h1><textarea id="u" rows="3" placeholder="${L.linkHint()}" autocapitalize="off" autocorrect="off"></textarea><button onclick="s('link',u.value)">${L.send()}</button>
<p>${L.orFile()}</p><input id="f" type="file"><button onclick="f.files[0]&&s('file',f.files[0],f.files[0].name)">${L.send()}</button><p id="m"></p>
<script>var u=document.getElementById('u'),f=document.getElementById('f'),m=document.getElementById('m');function s(k,b,n){if(!b)return;m.textContent='…';var x=new XMLHttpRequest();x.open('POST',location.pathname.replace(/\/$/,'')+'/'+k);if(n)x.setRequestHeader('X-Name',encodeURIComponent(n));x.onload=function(){m.textContent=x.status==200?'${L.sent()}':'Error '+x.status};x.onerror=function(){m.textContent='Error'};x.send(b)}</script></html>"""

// ======================= Поиск =======================
@Composable
fun SearchScreen(app: AppState) {
    var q by remember { mutableStateOf("") }
    var chs by remember { mutableStateOf<List<Channel>>(emptyList()) }
    var prs by remember { mutableStateOf<List<Pair<Channel, Prog>>>(emptyList()) }
    val f = remember { FocusRequester() }
    LaunchedEffect(q) {
        delay(300)
        val t = q.trim()
        if (t.length < 2) { chs = emptyList(); prs = emptyList(); return@LaunchedEffect }
        val all = app.visible
        chs = withContext(Dispatchers.Default) { all.filter { it.name.contains(t, true) }.take(60) }
        prs = withContext(Dispatchers.IO) {
            val by = HashMap<String, Channel>()
            for (c in all) app.epg.idOf(c)?.let { id -> val o = by[id]; if (o == null || o.archiveDays < c.archiveDays) by[id] = c }
            app.epg.search(t, app.nowSec - 8 * 86400, app.nowSec + 2 * 86400, 80).mapNotNull { (id, p) -> by[id]?.let { it to p } }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Header(L.search(), { app.back() })
        Field(q, L.searchHint(), Modifier.fillMaxWidth().padding(horizontal = 40.dp), focus = f) { q = it }
        val ls = rememberLazyListState()
        Row(Modifier.weight(1f).padding(start = 40.dp, end = 20.dp, top = 12.dp, bottom = 12.dp)) {
            LazyColumn(Modifier.weight(1f), ls, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (q.trim().length >= 2 && chs.isEmpty() && prs.isEmpty()) item { Txt(L.nothing(), 16.sp, TextDim) }
                if (chs.isNotEmpty()) item { Txt(L.foundCh(), 17.sp, weight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp)) }
                items(chs, key = { it.id }, contentType = { 0 }) { c -> ChannelRow(app, c, c.id == app.player.channel?.id, null) { app.play(c); app.go(Screen.Player) } }
                if (prs.isNotEmpty()) item { Txt(L.foundPr(), 17.sp, weight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp)) }
                itemsIndexed(prs) { _, (c, p) ->
                    val can = app.player.canArchive(c, p.start) && p.start < app.nowSec - 60
                    Press({ if (can) app.playArchive(c, p) else if (p.stop > app.nowSec && p.start <= app.nowSec) { app.play(c); app.go(Screen.Player) } else app.go(Screen.Guide(false, c.id)) }, Modifier.fillMaxWidth().height(52.dp)) { a ->
                        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Logo(c.name, app.logo(c), Modifier.size(50.dp, 38.dp), 13.sp); Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) { Txt(p.title, 14.sp, onPress(a), FontWeight.SemiBold); Txt("${c.name} · ${dayName(p.start)}, ${hm(p.start * 1000)}", 12.sp, onPress(a, TextDim)) }
                            if (can) Icon(Icons.Rounded.PlayCircle, null, Modifier.size(24.dp), onPress(a, LocalAccent.current))
                        }
                    }
                }
            }
            Scroller(ls)
        }
    }
    f.grab()
}

// ======================= Настройки: плитки-разделы =======================
private class Sec(val icon: ImageVector, val title: String, val sub: String)

@Composable
fun SettingsScreen(app: AppState) {
    val s = app.settings
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val canSwitch = (androidx.compose.ui.platform.LocalContext.current as? dev.tv.app.MainActivity)?.screenMode?.canSwitch == true
    val f = remember { FocusRequester() }
    val secs = listOf(
        Sec(Icons.Rounded.Palette, L.secLook(), L.secLookSub()), Sec(Icons.Rounded.PlayCircle, L.secPlayer(), L.secPlayerSub()),
        Sec(Icons.Rounded.Tv, L.secPicture(), L.secPictureSub()), Sec(Icons.Rounded.Headphones, L.secSound(), L.secSoundSub()),
        Sec(Icons.AutoMirrored.Rounded.PlaylistPlay, L.secSources(), L.secSourcesSub()), Sec(Icons.Rounded.Timer, L.secTimer(), L.secTimerSub()), Sec(Icons.Rounded.SystemUpdateAlt, L.secUpd(), L.secUpdSub()),
        Sec(Icons.Rounded.PhoneAndroid, L.secRemote(), L.secRemoteSub())) +
        if (app.cam.enabled) listOf(Sec(Icons.Rounded.Videocam, L.secCam(), L.secCamSub())) else emptyList()
    // кнопка «Камера» без настроенной камеры ведёт сразу в её раздел
    var sec by remember { mutableIntStateOf(if (app.settingsCam && app.cam.enabled) secs.lastIndex else if (app.settingsUpd) UPD_SEC else if (app.settingsRemote) REMOTE_SEC else -1).also { app.settingsCam = false; app.settingsUpd = false; app.settingsRemote = false } }
    BackLayer(sec >= 0) { sec = -1 }
    Column(Modifier.fillMaxSize()) {
        Header(if (sec < 0) L.settings() else L.settings() + "  ›  " + secs[sec].title, { if (sec >= 0) sec = -1 else app.back() }) { Txt("${androidx.compose.ui.res.stringResource(dev.tv.app.R.string.app_name)} ${BuildConfig.VERSION_NAME}", 13.sp, TextDim) }
        if (sec < 0) {
            // узкий экран (телефон): поля меньше, название плитки в две строки
            WidthBox { narrow ->
            Column(Modifier.fillMaxSize().padding(start = if (narrow) 40.dp else 88.dp, end = if (narrow) 40.dp else 88.dp, top = 6.dp, bottom = if (narrow) 16.dp else 30.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val perRow = if (secs.size > 8) 5 else if (secs.size > 6) 4 else 3
                for (row in secs.indices.chunked(perRow)) Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (i in row) Press({ sec = i }, Modifier.weight(1f).fillMaxHeight(), idle = Surface1, shape = RoundedCornerShape(20.dp), focus = if (i == 0) f else null) { a ->
                        Column(Modifier.fillMaxSize().border(1.dp, Line, RoundedCornerShape(20.dp)).padding(if (narrow) 14.dp else 20.dp)) {
                            Icon(secs[i].icon, null, Modifier.size(if (narrow) 26.dp else 30.dp), LocalAccent.current)
                            Spacer(Modifier.weight(1f))
                            if (narrow) Txt(secs[i].title, 16.sp, onPress(a), FontWeight.Bold, lines = 2, lineHeight = 19.sp)
                            else Txt(secs[i].title, 19.sp, onPress(a), FontWeight.Bold)
                            Txt(secs[i].sub, 12.sp, TextDim, lines = 2, lineHeight = 16.sp)
                        }
                    }
                    repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            }
            f.grab()
            return@Column
        }
        val ls = rememberLazyListState()
        Row(Modifier.weight(1f).padding(start = 88.dp, end = 54.dp, bottom = 14.dp)) {
            LazyColumn(Modifier.weight(1f), ls, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (sec) {
                    0 -> {
                        item { Line(L.language()) { Lang.entries.forEach { l -> Chip(l.title, lang == l) { app.setLanguage(l) } } } }
                        item { Line(L.layoutName()) { for (l in HomeLayout.entries) Chip(layoutTitle(l), s.layout == l) { app.update { it.copy(layout = l) } } } }
                        if (s.layout == HomeLayout.GRID) item { Line(L.gridCols()) { for (n in listOf(6, 7, 8, 9, 10)) Chip("$n", s.gridCols == n) { app.update { it.copy(gridCols = n) } } } }
                        item { Line(L.menuSize(), L.menuSizeSub()) { listOf(L.sizeLarge(), L.sizeStandard(), L.sizeSmall()).forEachIndexed { i, t -> Chip(t, s.menuSize.coerceIn(0, 2) == i) { app.update { it.copy(menuSize = i) } } } } }
                        item { Line(L.panelAlpha(), L.panelAlphaSub()) { L.panelAlphas.forEachIndexed { i, t -> Chip(t(), s.panelAlpha.coerceIn(0, 3) == i) { app.update { it.copy(panelAlpha = i) } } } } }
                        item { Line(L.accentName()) { Accents.forEachIndexed { i, c -> Press({ app.update { it.copy(accent = i) } }, Modifier.size(42.dp), shape = CircleShape, idle = Surface2) { Box(Modifier.align(Alignment.Center).size(if (s.accent == i) 32.dp else 22.dp).background(c, CircleShape)) { if (s.accent == i) Icon(Icons.Rounded.Check, null, Modifier.align(Alignment.Center), Ink) } } } } }
                    }
                    1 -> {
                        item { Line(L.engineName(), L.engineSub()) { for (m in EngineMode.entries) Chip(if (m == EngineMode.EXO) "Media3" else engineTitle(m), s.engine == m) { app.update { it.copy(engine = m) } } } }
                        item { Line(L.bufferName(), L.bufferSub()) { for (b in bufferSizes) Chip("$b ${L.sec()}", s.bufferSec == b) { app.update { it.copy(bufferSec = b) } } } }
                        item { Line(L.seekStep()) { for (b in listOf(10, 30, 60, 300)) Chip(if (b < 60) "$b ${L.sec()}" else "${b / 60} ${L.min()}", s.seekStep == b) { app.update { it.copy(seekStep = b) } } } }
                        item { Switch(L.startLast(), null, s.startLast) { app.update { it.copy(startLast = !it.startLast) } } }
                    }
                    2 -> {
                        if (canSwitch) item { Line(L.autoScreen(), L.autoScreenSub()) { for (m in AutoScreen.entries) Chip(when (m) { AutoScreen.OFF -> L.off(); AutoScreen.RES -> L.scrRes(); AutoScreen.FULL -> L.scrFull() }, s.autoScreen == m) { app.update { it.copy(autoScreen = m) } } } }
                        else item { Line(L.autoScreen(), L.autoScreenFixed()) { } }
                        item { Line(L.videoDec(), L.videoDecSub()) { Chip(L.decHard(), !s.softVideo) { app.update { it.copy(softVideo = false) } }; Chip(L.decSoft(), s.softVideo) { app.update { it.copy(softVideo = true) } } } }
                        item { Line(L.format(), L.formatSub()) { for (a in dev.tv.app.player.Aspect.entries) Chip(aspectTitle(a), s.aspect == a) { app.update { it.copy(aspect = a) } } } }
                    }
                    3 -> {
                        item { Line(L.audioLang()) { for ((c, t) in listOf("" to L.original()) + Lang.entries.map { it.code to it.title }) Chip(t, s.audioLang == c) { app.update { it.copy(audioLang = c) } } } }
                        item { Line(L.audioOut(), L.audioOutSub()) { Chip(L.audioPcm(), s.pcm) { app.update { it.copy(pcm = true) } }; Chip(L.audioDirect(), !s.pcm) { app.update { it.copy(pcm = false) } } } }
                        item { Switch(L.level(), L.levelSub(), s.level) { app.update { it.copy(level = !it.level) } } }
                    }
                    4 -> {
                        item { Line(L.playlists(), "${app.sources.size}") { Btn(L.open(), Icons.AutoMirrored.Rounded.PlaylistAdd) { app.go(Screen.Sources) } } }
                        item { Line(L.partnerTitle(), L.partnerSub()) { Btn(L.partnerBtn(), Icons.Rounded.PersonAdd) { openPartner(ctx) } } }
                        item { Switch(L.hideAdult(), null, s.hideAdult) { app.update { it.copy(hideAdult = !it.hideAdult) } } }
                        item { Line(L.epgName(), app.epgStatus?.invoke()) { Btn(L.update(), Icons.Rounded.Refresh) { app.updateEpg(force = true) } } }
                        item {
                            var u by remember { mutableStateOf(s.epgUrl) }
                            Column(Modifier.clipTo(16).background(Surface1).padding(14.dp)) {
                                Txt(L.epgUrl(), 15.sp, weight = FontWeight.SemiBold); Txt(L.epgUrlSub(), 12.sp, TextDim); Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Field(u, "http://…/epg.xml.gz", Modifier.weight(1f), url = true, onDone = { app.update { it.copy(epgUrl = u.trim()) } }) { u = it }; Btn(L.save(), Icons.Rounded.Check, Modifier.height(52.dp)) { app.update { it.copy(epgUrl = u.trim()) } } }
                            }
                        }
                    }
                    5 -> {
                        item { Switch(L.idleName(), L.idleSub(), s.idleOn) { app.update { it.copy(idleOn = !it.idleOn) } } }
                        if (s.idleOn) item { Line(L.idleTime() + ", " + L.min()) { for (m in idleTimes) Chip("$m", s.idleMin == m) { app.update { it.copy(idleMin = m) } } } }
                        item {
                            val ctx = LocalContext.current
                            Switch(L.autoStart(), L.autoStartSub(), s.autoStart) {
                                app.update { it.copy(autoStart = !it.autoStart) }
                                if (app.settings.autoStart && !android.provider.Settings.canDrawOverlays(ctx)) {
                                    app.say(L.autoStartAsk())
                                    runCatching { ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:" + ctx.packageName))) }
                                }
                            }
                        }
                    }
                    UPD_SEC -> updateItems(app)
                    REMOTE_SEC -> remoteItems(app)
                    else -> {
                        item { Switch(L.camOn(), L.camOnSub(), s.camOn) { if (s.camOn && app.cam.shown) app.cam.toggle(app); app.update { it.copy(camOn = !it.camOn) } } }
                        if (s.camOn) app.cam.settings(this)
                    }
                }
            }
            Scroller(ls)
        }
    }
}

private fun LazyListScope.title(t: () -> String) = item { Txt(t(), 18.sp, weight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)) }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Line(title: String, sub: String? = null, content: @Composable () -> Unit) =
    LineView(title, sub, content)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LineView(title: String, sub: String?, content: @Composable () -> Unit) = Row(Modifier.fillMaxWidth().clipTo(16).background(Surface1).padding(horizontal = 18.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(0.8f)) { Txt(title, 15.sp, weight = FontWeight.SemiBold, lines = 2); if (sub != null) Txt(sub, 12.sp, TextDim, lines = 3) }
    Spacer(Modifier.width(12.dp))
    FlowRow(Modifier.weight(1.4f), Arrangement.spacedBy(8.dp, Alignment.End), Arrangement.spacedBy(6.dp)) { content() }
}

@Composable
fun Switch(title: String, sub: String?, on: Boolean, onClick: () -> Unit) = SwitchView(title, sub, on, onClick)

@Composable
private fun SwitchView(title: String, sub: String?, on: Boolean, onClick: () -> Unit) = Press(onClick, Modifier.fillMaxWidth().heightIn(min = 60.dp), idle = Surface1, shape = RoundedCornerShape(16.dp)) { a ->
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp).align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Txt(title, 15.sp, onPress(a), FontWeight.SemiBold); if (sub != null) Txt(sub, 12.sp, TextDim, lines = 2) }
        Spacer(Modifier.width(16.dp))
        Txt(if (on) L.on() else L.off(), 13.sp, onPress(a, TextDim), FontWeight.SemiBold); Spacer(Modifier.width(10.dp))
        Box(Modifier.size(50.dp, 28.dp).background(if (on) LocalAccent.current else Color(0xFF4A5563), CircleShape).padding(4.dp), if (on) Alignment.CenterEnd else Alignment.CenterStart) { Box(Modifier.size(20.dp).background(Color.White, CircleShape)) }
    }
}
