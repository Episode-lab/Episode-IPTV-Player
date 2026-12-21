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
    item { Switch(L.updAuto(), L.updAutoSub(), app.settings.autoUpdate) { app.update { it.copy(autoUpdate = !it.autoUpdate) } } }
    item {
        when (val s = app.upd.st) {
            UpdSt.Idle -> {}
            UpdSt.Checking -> Row(Modifier.fillMaxWidth().clipTo(16).background(Surface1).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp), LocalAccent.current); Spacer(Modifier.width(12.dp)); Txt(L.updChecking(), 15.sp)
            }
            is UpdSt.Latest -> Line("${L.updLatest()} (${s.tag})") { }
            is UpdSt.Failed -> Line(s.text.lines().first(), null) {
                if (s.rel != null) Btn(L.updNow(), Icons.Rounded.SystemUpdateAlt) { app.upd.showDialog() }
                Btn(L.updPage(), Icons.AutoMirrored.Rounded.OpenInNew) { app.upd.openPage(s.rel?.page) }
            }
            is UpdSt.Found, is UpdSt.Loading, is UpdSt.Ready -> Line(L.updNew()) { Btn(L.updNow(), Icons.Rounded.SystemUpdateAlt, primary = true) { app.upd.showDialog() } }
        }
    }
    item { Txt(L.updPrivacy(), 12.sp, TextDim, lines = 3, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 4.dp)) }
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
                        Btn(L.updRetry(), Icons.Rounded.Refresh, primary = true, focus = f) { u.installNow() }
                        Btn(L.updPage(), Icons.AutoMirrored.Rounded.OpenInNew) { u.openPage(rel.page) }
                        Btn(L.updLater(), Icons.Rounded.Schedule) { u.later() }
                    }
                }
                else -> {
                    if (s is UpdSt.Ready && s.asked) { Txt(L.updConfirm(), 13.sp, a, FontWeight.SemiBold); Spacer(Modifier.height(8.dp)) }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Btn(if (s is UpdSt.Ready) L.updInstall() else L.updNow(), Icons.Rounded.SystemUpdateAlt, primary = true, focus = f) { u.installNow() }
                        Btn(L.updLater(), Icons.Rounded.Schedule) { u.later() }
                        Btn(L.updPage(), Icons.AutoMirrored.Rounded.OpenInNew) { u.openPage(rel.page) }
                    }
                }
            }
        }
        // фокус пульта — на первой кнопке; заново при смене состояния (кнопки меняются)
        f.grab(s::class)
    }
}

private fun Modifier.clip16() = this.clipTo(22)
