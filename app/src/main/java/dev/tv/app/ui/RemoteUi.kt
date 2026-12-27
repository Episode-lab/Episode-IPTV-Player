// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import dev.tv.app.AppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Номер раздела «Пульт на телефоне» в настройках (после «Обновлений», перед «Камерами»). */
const val REMOTE_SEC = 7

/** Раздел настроек «Пульт на телефоне»: включение, QR-код для пары, подключённые телефоны. Общий для Android и ПК. */
fun LazyListScope.remoteItems(app: AppState) {
    item { Switch(L.remoteOn(), L.remoteOnSub(), app.remoteOn) { app.setRemote(!app.remoteOn) } }
    if (!app.remoteOn) return
    item { RemotePair(app) }
    item { Txt(L.remotePhones(), 18.sp, weight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)) }
    item { RemotePhones(app) }
    item { RemoteHelp() }
}

/** Короткая инструкция: Android — приложение или браузер, iPhone — браузер; значок на главном экране. */
@Composable
private fun RemoteHelp() = Column(Modifier.fillMaxWidth().padding(top = 12.dp).clipTo(16).background(Surface1).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Txt(L.remoteHelpTitle(), 17.sp, weight = FontWeight.Bold)
    for (t in listOf(L.remoteHelpNet(), L.remoteHelpAndroid(), L.remoteHelpIphone(), L.remoteHelpPin())) Txt("•  $t", 14.sp, TextDim, lines = 4, lineHeight = 20.sp)
}

@Composable
private fun RemotePair(app: AppState) {
    val srv = app.remote?.server ?: return
    if (!srv.isRunning) { Line(L.remoteNoPort()) {}; return }
    var show by remember { mutableStateOf(app.remoteQrNow.also { app.remoteQrNow = false }) }
    if (!show) { Line(L.remotePair()) { Btn(L.remoteShowQr(), Icons.Rounded.QrCode2) { show = true } }; return }
    // новый код при каждом показе; до истечения пяти минут — следующий
    var code by remember { mutableStateOf(srv.newCode()) }
    LaunchedEffect(code) { delay(270_000); code = srv.newCode() }
    var url by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(code) { url = withContext(Dispatchers.IO) { srv.pairUrl(code) }; done = true }
    val u = url
    Row(Modifier.fillMaxWidth().clipTo(16).background(Surface1).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
        if (u == null) { if (done) Txt(L.noNet(), 18.sp); return@Row }
        // один код: пульт в браузере телефона
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            QrCard(u, L.remoteWeb())
        }
        Spacer(Modifier.width(28.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Txt(L.remoteScan(), 17.sp, weight = FontWeight.SemiBold, lines = 3)
            Txt(srv.address() ?: "", 18.sp, LocalAccent.current, FontWeight.SemiBold)
            Txt("${L.remoteCode()}: $code", 22.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Btn(L.close()) { show = false }
        }
    }
}

@Composable
private fun QrCard(url: String, label: String) = Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Box(Modifier.size(230.dp).clipTo(12).background(Color.White).padding(10.dp)) { Qr(url, Modifier.fillMaxSize()) }
    Spacer(Modifier.height(8.dp))
    Txt(label, 15.sp, TextDim, FontWeight.SemiBold, lines = 2)
}

@Composable
private fun RemotePhones(app: AppState) {
    val srv = app.remote?.server ?: return
    // список меняется в потоках сервера: проверяем раз в секунду
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(1000); tick++ } }
    tick
    val list = srv.phones
    if (list.isEmpty()) { Txt(L.remoteNone(), 15.sp, TextDim, modifier = Modifier.padding(start = 4.dp)); return }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (p in list) Line(p.name, if (srv.online(p)) L.remoteOnline() else "${L.remoteLast()} ${dayName(p.last / 1000)}, ${hm(p.last)}") {
            Btn(L.remoteRemove(), Icons.Rounded.LinkOff) { srv.remove(p) }
        }
    }
}

/** QR-код рисуется квадратами: одинаково на Android и ПК, без картинки. */
@Composable
fun Qr(text: String, modifier: Modifier) {
    val m = remember(text) { QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.MARGIN to 0)) }
    Canvas(modifier) {
        val cell = minOf(size.width / m.width, size.height / m.height)
        for (y in 0 until m.height) for (x in 0 until m.width) if (m.get(x, y))
            drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell + 0.5f, cell + 0.5f))
    }
}
