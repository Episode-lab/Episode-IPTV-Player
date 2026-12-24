// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.tv.app.AppState
import dev.tv.app.BuildInfo
import dev.tv.app.Platform
import dev.tv.app.UpdSt
import dev.tv.app.data.UpdFreq

/** Index of the «Updates» section in Settings. */
const val UPD_SEC = 6

/** Settings › Updates. On a computer the app opens the release page; it installs nothing itself. */
fun LazyListScope.updateItems(app: AppState) {
    item {
        val f = remember { FocusRequester() }
        val busy = app.upd.st is UpdSt.Checking
        Line(L.updCurrent(), "${Platform.name} ${BuildInfo.VERSION}") {
            Btn(L.updCheck(), Icons.Rounded.Refresh, primary = true, focus = f) { if (!busy) app.upd.check(quiet = false) }
        }
        f.grab()
    }
    item {
        Line(L.updAuto(), L.updAutoSub()) {
            for (f in UpdFreq.entries) Chip(when (f) { UpdFreq.START -> L.updStart(); UpdFreq.DAILY -> L.updDaily(); UpdFreq.WEEKLY -> L.updWeekly(); UpdFreq.OFF -> L.off() }, app.settings.updFreq == f) { app.update { it.copy(updFreq = f) } }
        }
    }
    item {
        when (val s = app.upd.st) {
            UpdSt.Idle -> {}
            UpdSt.Checking -> Row(Modifier.fillMaxWidth().clipTo(16).background(Surface1).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp), LocalAccent.current); Spacer(Modifier.width(12.dp)); Txt(L.updChecking(), 15.sp)
            }
            is UpdSt.Latest -> Line("${L.updLatest()} (${BuildInfo.VERSION})") { }
            is UpdSt.Failed -> Line(s.text.lines().first(), null) { Btn(L.updPage(), Icons.AutoMirrored.Rounded.OpenInNew) { app.upd.openPage(null) } }
            is UpdSt.Found -> Line(L.updNew(), s.rel.tag) { Btn(L.updPage(), Icons.AutoMirrored.Rounded.OpenInNew, primary = true) { app.upd.openPage(s.rel.page) } }
        }
    }
    item { Txt(L.updPrivacy(), 12.sp, TextDim, lines = 4, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 4.dp)) }
}

/** «A new version is available» over the whole window; the video under it keeps playing. */
@Composable
fun UpdateDialog(app: AppState) {
    val u = app.upd
    if (!u.dialog) return
    val rel = (u.st as? UpdSt.Found)?.rel ?: return
    BackLayer(true) { u.later() }
    Box(Modifier.fillMaxSize().background(Color(0xB30A0D12)), Alignment.Center) {
        val f = remember { FocusRequester() }
        Column(Modifier.width(620.dp).heightIn(max = 520.dp).clipTo(22).background(Color(0xFF0D131B)).border(1.dp, Line, RoundedCornerShape(22.dp)).padding(28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SystemUpdateAlt, null, Modifier.size(34.dp), LocalAccent.current); Spacer(Modifier.width(12.dp))
                Column { Txt(L.updNew(), 24.sp, weight = FontWeight.Bold); Txt("${rel.tag} · ${Platform.name} ${BuildInfo.VERSION} →", 14.sp, TextDim) }
            }
            Spacer(Modifier.height(12.dp))
            if (rel.notes.isNotEmpty()) Box(Modifier.weight(1f, fill = false).heightIn(max = 210.dp).fillMaxWidth().clipTo(12).background(Surface1).verticalScroll(rememberScrollState()).padding(12.dp)) {
                Txt(rel.notes, 13.sp, Color(0xFFC6CFDA), lines = 40, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(10.dp))
            Txt(L.updKept(), 14.sp, weight = FontWeight.SemiBold, lines = 2)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Btn(L.updPage(), Icons.AutoMirrored.Rounded.OpenInNew, primary = true, focus = f) { u.openPage(rel.page) }
                Btn(L.updLater(), Icons.Rounded.Schedule) { u.later() }
            }
        }
        f.grab()
    }
}
