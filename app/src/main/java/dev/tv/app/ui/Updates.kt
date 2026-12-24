// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.tv.app.AppState
import dev.tv.app.BuildConfig
import dev.tv.app.R
import dev.tv.app.UpdSt
import dev.tv.app.data.UpdFreq
import dev.tv.app.data.UpdRelease
import dev.tv.app.data.UpdateLogic

/** Номер раздела «Обновления» в настройках (камеры идут после него). */
const val UPD_SEC = 6

/** Раздел настроек «Обновления». */
fun LazyListScope.updateItems(app: AppState) {
    item {
        val f = remember { FocusRequester() }
        val busy = app.upd.st is UpdSt.Checking
        Line(L.updCurrent(), "${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME}") {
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
            is UpdSt.Latest -> Line("${L.updLatest()} (${BuildConfig.VERSION_NAME})") { }
            is UpdSt.Failed -> Line(s.text.lines().first(), null) {
                if (s.rel != null) Btn(L.updNow(), Icons.Rounded.SystemUpdateAlt) { app.upd.showDialog() }
                Btn(L.updPage(), Icons.AutoMirrored.Rounded.OpenInNew) { app.upd.openPage(s.rel?.page) }
            }
            is UpdSt.Found, is UpdSt.Loading, is UpdSt.Ready -> Line(L.updNew()) { Btn(L.updNow(), Icons.Rounded.SystemUpdateAlt, primary = true) { app.upd.showDialog() } }
        }
    }
    item { Txt(L.updPrivacy(), 12.sp, TextDim, lines = 4, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 4.dp)) }
}

/**
 * Окно «Доступна новая версия» поверх всего приложения: меню, настроек и видео на весь экран (видео под ним продолжает идти).
 * Это обычное окно приложения (Dialog), не системный оверлей. Фокус пульта — на первой кнопке, «Назад» = «Напомнить позже».
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpdateDialog(app: AppState) {
    val u = app.upd
    if (!u.dialog) return
    val s = u.st
    val rel: UpdRelease = when (s) { is UpdSt.Found -> s.rel; is UpdSt.Loading -> s.rel; is UpdSt.Ready -> s.rel; is UpdSt.Failed -> s.rel; else -> null } ?: return
    Dialog(onDismissRequest = { u.later() }, properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false)) {
        val f = remember { FocusRequester() }
        val a = LocalAccent.current
        Column(Modifier.width(620.dp).heightIn(max = 520.dp).clip16().background(Color(0xFF0D131B)).border(1.dp, Line, RoundedCornerShape(22.dp)).padding(28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SystemUpdateAlt, null, Modifier.size(34.dp), a); Spacer(Modifier.width(12.dp))
                Column {
                    Txt(L.updNew(), 24.sp, weight = FontWeight.Bold)
                    Txt("${rel.tag} · ${L.updSize()} ${UpdateLogic.sizeText(rel.asset?.size ?: 0)} · ${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME} →", 14.sp, TextDim)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (rel.notes.isNotEmpty()) Box(Modifier.weight(1f, fill = false).heightIn(max = 210.dp).fillMaxWidth().clipTo(12).background(Surface1).verticalScroll(rememberScrollState()).padding(12.dp)) {
                Txt(rel.notes, 13.sp, Color(0xFFC6CFDA), lines = 40, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(10.dp))
            Txt(if (u.cam) L.updKeptCam() else L.updKept(), 14.sp, weight = FontWeight.SemiBold, lines = 2)
            Txt(L.updRestart(), 12.sp, TextDim)
            Spacer(Modifier.height(12.dp))
            when (s) {
                is UpdSt.Loading -> {
                    val total = rel.asset?.size ?: 1
                    Txt("${L.updDownloading()}: ${(s.done * 100 / total.coerceAtLeast(1))}%  ·  ${UpdateLogic.sizeText(s.done)} / ${UpdateLogic.sizeText(total)}", 14.sp)
                    Spacer(Modifier.height(6.dp)); Bar(s.done.toFloat() / total, Modifier.fillMaxWidth().height(6.dp)); Spacer(Modifier.height(12.dp))
                    Btn(L.updCancel(), Icons.Rounded.Close, focus = f) { u.later() }
                }
                is UpdSt.Failed -> {
                    Row(Modifier.fillMaxWidth().clipTo(12).background(Color(0xFF4A1F1F)).padding(12.dp)) { Icon(Icons.Rounded.ErrorOutline, null, tint = TextMain); Spacer(Modifier.width(10.dp)); Txt(s.text, 14.sp, lines = 4) }
                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Btn(L.updRetry(), Icons.Rounded.Refresh, primary = true, focus = f) { u.downloadNow() }
                        Btn(L.updPage(), Icons.AutoMirrored.Rounded.OpenInNew) { u.openPage(rel.page) }
                        Btn(L.updLater(), Icons.Rounded.Schedule) { u.later() }
                    }
                }
                is UpdSt.Ready -> {
                    Row(Modifier.fillMaxWidth().clipTo(12).background(Surface1).padding(12.dp)) { Icon(Icons.Rounded.CheckCircle, null, tint = a); Spacer(Modifier.width(10.dp)); Txt(L.updDone(), 14.sp, lines = 4) }
                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Btn(L.updOk(), Icons.Rounded.Check, primary = true, focus = f) { u.close() }
                        Btn(L.updDownloads(), Icons.Rounded.Download) { u.openDownloads() }
                    }
                    Spacer(Modifier.height(6.dp))
                    PageLink(u, rel)
                }
                else -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Btn(L.updNow(), Icons.Rounded.Download, primary = true, focus = f) { u.downloadNow() }
                        Btn(L.updLater(), Icons.Rounded.Schedule) { u.later() }
                    }
                    Spacer(Modifier.height(6.dp))
                    PageLink(u, rel)
                }
            }
        }
        // фокус пульта — на первой кнопке; заново при смене состояния (кнопки меняются)
        f.grab(s::class)
    }
}

/** Небольшая ссылка «Страница релиза» — для тех, кто хочет скачать файл в браузере. */
@Composable
private fun PageLink(u: dev.tv.app.Updater, rel: UpdRelease) {
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val focused by src.collectIsFocusedAsState()
    Row(Modifier.clipTo(8).background(if (focused) Surface1 else Color.Transparent)
        .clickable(interactionSource = src, indication = null) { u.openPage(rel.page) }.padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(16.dp), TextDim); Spacer(Modifier.width(6.dp))
        Txt(L.updPage(), 13.sp, if (focused) TextMain else TextDim)
    }
}

private fun Modifier.clip16() = this.clipTo(22)
