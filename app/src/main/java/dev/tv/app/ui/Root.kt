// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.tv.app.*

@Composable
fun Root(app: AppState, exit: () -> Unit) {
    CompositionLocalProvider(LocalAccent provides Accents[app.settings.accent.coerceIn(Accents.indices)], LocalPanelAlpha provides panelAlpha(app.settings.panelAlpha)) {
        // «Назад» на главном экране не закрывает плеер сразу: с пульта на телефоне — никогда, с пульта приставки — по второму нажатию за 2,5 с
        var lastBack by remember { mutableLongStateOf(0L) }
        BackHandler {
            if (app.back() || app.remoteKey) return@BackHandler
            val now = System.currentTimeMillis()
            if (now - lastBack < 2500) exit() else { lastBack = now; app.say(L.backAgain()) }
        }
        val scr = app.screen
        val layout = app.settings.layout
        val noList = app.ready && app.sources.isEmpty()
        val preview = scr == Screen.Home && layout != HomeLayout.VIDEO && layout != HomeLayout.GRID && !noList
        val bare = scr == Screen.Player || scr == Screen.Home && layout == HomeLayout.VIDEO
        Box(Modifier.fillMaxSize().background(if (bare) androidx.compose.ui.graphics.SolidColor(Color.Black) else appBackground())) {
            // камера на весь экран: канал уходит в маленькое окно
            val swapped = bare && app.cam.shown && app.cam.swapped
            if (app.player.channel != null) VideoLayer(app, preview, if (swapped) app.cam.mini() else null)
            if (bare) app.cam.Layer()
            // экраны меню лежат поверх видео на тёмной подложке
            if (!bare && !preview) Box(Modifier.fillMaxSize().background(appBackground(), alpha = 0.97f))
            // экранная клавиатура поднимает низ экрана: поле ввода остаётся над ней
            Box(Modifier.fillMaxSize().imePadding()) { when {
                !app.ready -> CircularProgressIndicator(Modifier.align(Alignment.Center), LocalAccent.current)
                noList && scr !is Screen.Add && scr != Screen.Settings -> SourcesScreen(app)
                else -> key(scr) { when (scr) {
                    Screen.Home -> when (layout) { HomeLayout.MENU -> HomeMenu(app); HomeLayout.GRID -> HomeGrid(app); HomeLayout.TILES -> HomeTiles(app); HomeLayout.VIDEO -> HomeVideo(app) }
                    Screen.Player -> PlayerScreen(app, home = false)
                    is Screen.Guide -> GuideScreen(app, scr)
                    Screen.Search -> SearchScreen(app)
                    Screen.Sources -> SourcesScreen(app)
                    is Screen.Add -> AddScreen(app, scr.type)
                    Screen.Settings -> SettingsScreen(app)
                } }
            } }
            app.toast?.let { Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp).clipTo(14).background(TextMain).padding(horizontal = 22.dp, vertical = 12.dp)) { Txt(it, 15.sp, Ink, FontWeight.SemiBold, lines = 2) } }
            app.idleLeft?.let { IdleWarning(it) }
        }
        // новая версия: окно поверх всех экранов и плеера
        UpdateDialog(app)
    }
}

@Composable
private fun BoxScope.VideoLayer(app: AppState, preview: Boolean, mini: Modifier?) {
    val r = app.previewRect
    val d = LocalDensity.current
    val m = if (mini != null) mini else if (!preview) Modifier.fillMaxSize() else with(d) { Modifier.offset { IntOffset(r.left.toInt(), r.top.toInt()) }.size(r.width.toDp(), r.height.toDp()) }
    AndroidView({ app.player.container.also { (it.parent as? android.view.ViewGroup)?.removeView(it) } }, m)
}

@Composable
private fun IdleWarning(left: Int) = Box(Modifier.fillMaxSize().background(Color(0xD90A0D12)), Alignment.Center) {
    Column(Modifier.width(560.dp).clipTo(22).background(Panel).padding(34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Rounded.Timer, null, Modifier.size(48.dp), LocalAccent.current)
        Spacer(Modifier.height(12.dp))
        Txt(L.idleTitle(), 28.sp, weight = FontWeight.Bold)
        Txt("${L.idleText()} $left ${L.sec()}", 18.sp)
        Spacer(Modifier.height(14.dp))
        Txt(L.idleHint(), 14.sp, TextDim, lines = 2)
    }
}
