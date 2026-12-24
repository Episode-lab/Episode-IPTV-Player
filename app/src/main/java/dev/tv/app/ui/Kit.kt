// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import dev.tv.app.AppState
import dev.tv.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------- цвета и шрифт ----------
val Ink = Color(0xFF070B10)
val Surface1 = Color(0x12FFFFFF)
val Surface2 = Color(0x1CFFFFFF)
val Hover = Color(0x2BFFFFFF)
val Line = Color(0x1AFFFFFF)
val Panel = Color(0xF00D131B)

/** Фон приложения: тёмный, с лёгким оттенком цвета оформления. */
@Composable
fun appBackground(): androidx.compose.ui.graphics.Brush { val a = LocalAccent.current; return androidx.compose.ui.graphics.Brush.linearGradient(listOf(androidx.compose.ui.graphics.lerp(Color(0xFF070B10), a, 0.17f), Color(0xFF080C12), Color(0xFF0A1122))) }

/** Полупрозрачная карточка с тонкой рамкой. */
@Composable
fun Glass(modifier: Modifier = Modifier, r: Int = 16, fill: Color = Surface1, content: @Composable BoxScope.() -> Unit) =
    Box(modifier.clip(RoundedCornerShape(r.dp)).background(fill).border(1.dp, Line, RoundedCornerShape(r.dp)), content = content)

/** Маленькая метка: HD, 4K, архив. */
@Composable
fun Tag(t: String, color: Color = TextDim, fill: Color = Surface2) = Box(Modifier.clip(RoundedCornerShape(5.dp)).background(fill).padding(horizontal = 5.dp, vertical = 1.dp)) { Txt(t, 10.sp, color, FontWeight.Bold) }
val TextMain = Color(0xFFF2F5F8)
val TextDim = Color(0xFF98A4B3)
val Accents = listOf(Color(0xFFFF6B3D), Color(0xFF2EC4A6), Color(0xFF4C9DFF), Color(0xFFE8B931), Color(0xFFE85D8F))
val LocalAccent = compositionLocalOf { Accents[0] }

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Manrope = if (Build.VERSION.SDK_INT >= 26) FontFamily(
    listOf(FontWeight.Normal to 450, FontWeight.SemiBold to 650, FontWeight.Bold to 780).map { (w, v) -> Font(R.font.manrope, w, variationSettings = FontVariation.Settings(FontVariation.weight(v))) }
) else FontFamily.SansSerif

@Composable
fun Txt(s: String, size: TextUnit = 15.sp, color: Color = TextMain, weight: FontWeight = FontWeight.Normal, modifier: Modifier = Modifier, lines: Int = 1, lineHeight: TextUnit = size * 1.3f) =
    androidx.compose.foundation.text.BasicText(s, modifier, TextStyle(fontFamily = Manrope, fontSize = size, fontWeight = weight, lineHeight = lineHeight), maxLines = lines, overflow = TextOverflow.Ellipsis, color = { color })

// ---------- нажимаемый элемент: курсор, пульт, касание ----------
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Press(
    onClick: () -> Unit, modifier: Modifier = Modifier, onLong: (() -> Unit)? = null, selected: Boolean = false,
    shape: Shape = RoundedCornerShape(12.dp), idle: Color = Color.Transparent, grow: Float = 1f, focus: FocusRequester? = null,
    onActive: (() -> Unit)? = null, activeBg: Color? = null, content: @Composable BoxScope.(active: Boolean) -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val focused by src.collectIsFocusedAsState()
    val hovered by src.collectIsHoveredAsState()
    val active = focused || hovered
    val scale = if (grow == 1f) 1f else animateFloatAsState(if (active) grow else 1f, label = "grow").value
    if (onActive != null) LaunchedEffect(active) { if (active) onActive() }
    var held by remember { mutableStateOf(false) }
    val accent = LocalAccent.current
    Box(
        modifier.let { if (focus != null) it.focusRequester(focus) else it }
            .let { if (grow == 1f) it else it.graphicsLayer { scaleX = scale; scaleY = scale } }
            .clip(shape)
            .background(if (active) activeBg ?: accent.copy(alpha = 0.24f) else if (selected) accent.copy(alpha = 0.13f) else idle)
            .border(if (active) 1.5.dp else 1.dp, if (active) (if (activeBg != null) Color.Transparent else accent) else if (selected) accent.copy(alpha = 0.45f) else Color.Transparent, shape)
            .onPreviewKeyEvent { e ->
                // долгое нажатие OK на пульте
                val ok = e.key == Key.DirectionCenter || e.key == Key.Enter || e.key == Key.NumPadEnter
                if (!ok || onLong == null) false
                else if (e.type == KeyEventType.KeyDown && e.nativeKeyEvent.repeatCount > 0) { if (!held) { held = true; onLong() }; true }
                else if (e.type == KeyEventType.KeyUp && held) { held = false; true }
                else false
            }
            .combinedClickable(src, null, onLongClick = onLong, onClick = onClick),
    ) { content(active) }
}

@Composable
fun onPress(active: Boolean, normal: Color = TextMain) = if (active) TextMain else normal

/** Крупная кнопка с подписью. */
@Composable
fun Btn(text: String, icon: ImageVector? = null, modifier: Modifier = Modifier, primary: Boolean = false, focus: FocusRequester? = null, onClick: () -> Unit) {
    Press(onClick, modifier.height(46.dp), idle = if (primary) LocalAccent.current else Surface2, focus = focus, activeBg = if (primary) Color.White else null, shape = RoundedCornerShape(14.dp)) { a ->
        Row(Modifier.fillMaxHeight().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, Modifier.size(22.dp), if (primary) Ink else TextMain); Spacer(Modifier.width(10.dp)) }
            Txt(text, 15.sp, if (primary) Ink else TextMain, FontWeight.SemiBold)
        }
    }
}

@Composable
fun RoundBtn(icon: ImageVector, modifier: Modifier = Modifier, size: Dp = 48.dp, idle: Color = Surface2, tint: Color = TextMain, focus: FocusRequester? = null, onClick: () -> Unit) =
    Press(onClick, modifier.size(size), shape = CircleShape, idle = idle, focus = focus) { a -> Icon(icon, null, Modifier.align(Alignment.Center).size(size * 0.5f), onPress(a, tint)) }

/** Шапка экрана: видимая кнопка «Назад» нужна для аэропульта. */
@Composable
fun Header(title: String, onBack: () -> Unit, extra: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().height(72.dp).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundBtn(Icons.AutoMirrored.Rounded.ArrowBack, onClick = onBack)
        Spacer(Modifier.width(16.dp))
        Txt(title, 24.sp, weight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        extra()
    }
}

// ---------- прокрутка курсором ----------
/** Полоса справа от списка: стрелки листают (наведите — листает сама), по дорожке можно щёлкнуть или потянуть. */
@Composable
fun Scroller(st: LazyListState, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val can by remember(st) { derivedStateOf { st.canScrollBackward || st.canScrollForward } }
    Column(modifier.width(34.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (!can) return@Column
        Arrow(Icons.Rounded.KeyboardArrowUp, st, -1)
        var h by remember { mutableIntStateOf(1) }
        fun jump(y: Float) { scope.launch { st.scrollToItem(((y / h).coerceIn(0f, 1f) * st.layoutInfo.totalItemsCount).toInt().coerceIn(0, (st.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))) } }
        Box(Modifier.weight(1f).width(34.dp).onSizeChanged { h = it.height.coerceAtLeast(1) }
            .pointerInput(st) { detectTapGestures { jump(it.y) } }
            .pointerInput(st) { detectVerticalDragGestures { c, _ -> jump(c.position.y) } }, contentAlignment = Alignment.TopCenter) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(Surface2, CircleShape))
            val part by remember(st) { derivedStateOf { val t = st.layoutInfo.totalItemsCount.coerceAtLeast(1); val v = st.layoutInfo.visibleItemsInfo.size.toFloat() / t; v.coerceIn(0.08f, 1f) to (st.firstVisibleItemIndex.toFloat() / (t - st.layoutInfo.visibleItemsInfo.size + 1).coerceAtLeast(1)).coerceIn(0f, 1f) } }
            Box(Modifier.width(6.dp).fillMaxHeight(part.first).graphicsLayer { translationY = part.second * h * (1 - part.first) }.background(TextDim, CircleShape))
        }
        Arrow(Icons.Rounded.KeyboardArrowDown, st, 1)
    }
}

@Composable
private fun Arrow(icon: ImageVector, st: LazyListState, dir: Int, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val src = remember { MutableInteractionSource() }
    val hover by src.collectIsHoveredAsState()
    LaunchedEffect(hover) {
        if (hover) { kotlinx.coroutines.delay(350); var v = 6f; while (true) { withFrameNanos { }; st.scrollBy(dir * v); if (v < 26f) v += 0.12f } }
    }
    Box(modifier.size(34.dp, 40.dp).clip(RoundedCornerShape(10.dp)).background(if (hover) LocalAccent.current.copy(alpha = 0.24f) else Color.Transparent).hoverable(src)
        .pointerInput(st) { detectTapGestures { scope.launch { st.scrollBy(dir * st.layoutInfo.viewportSize.run { if (st.layoutInfo.orientation == androidx.compose.foundation.gestures.Orientation.Vertical) height else width } * 0.85f) } } },
        contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(26.dp), if (hover) TextMain else TextDim) }
}

@Composable fun ArrowLeft(st: LazyListState, m: Modifier = Modifier) = Arrow(Icons.Rounded.ChevronLeft, st, -1, m)
@Composable fun ArrowRight(st: LazyListState, m: Modifier = Modifier) = Arrow(Icons.Rounded.ChevronRight, st, 1, m)

// ---------- логотип ----------
private val tiles = listOf(0xFF2D4A6B, 0xFF5B3A5E, 0xFF2F5D50, 0xFF6B4A2D, 0xFF4A4F7A, 0xFF6B3440, 0xFF35606B).map { Color(it) }

@Composable
fun Logo(name: String, url: String?, modifier: Modifier, font: TextUnit = 15.sp, radius: Dp = 10.dp) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val painter = if (url != null) rememberAsyncImagePainter(remember(url) { coil.request.ImageRequest.Builder(ctx).data(url).size(192, 144).build() }, contentScale = ContentScale.Fit) else null
    val ok = painter?.state is AsyncImagePainter.State.Success
    Box(modifier.clip(RoundedCornerShape(radius)).background(if (ok) Color(0x1FFFFFFF) else tiles[(name.hashCode() and 0x7fffffff) % tiles.size]), contentAlignment = Alignment.Center) {
        if (painter != null) androidx.compose.foundation.Image(painter, null, Modifier.fillMaxSize().padding(1.dp), contentScale = ContentScale.Fit)
        if (!ok) Txt(initials(name), font, Color.White, FontWeight.Bold)
    }
}

private fun initials(n: String): String {
    val w = n.split(' ', '-', '.').filter { it.isNotEmpty() && it[0].isLetterOrDigit() }
    return when { w.isEmpty() -> "TV"; w.size == 1 || w[1].uppercase() in setOf("HD", "FHD", "UHD", "4K") -> w[0].take(2).uppercase(); else -> "${w[0][0]}${w[1][0]}".uppercase() }
}

// ---------- время ----------
fun hm(ms: Long): String = SimpleDateFormat("HH:mm", Locale.US).format(Date(ms))
fun dur(ms: Long): String { val s = ms / 1000; return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60) else "%d:%02d".format(s / 60, s % 60) }
fun dayKey(sec: Long): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(sec * 1000))
fun dayName(sec: Long): String {
    val now = System.currentTimeMillis() / 1000
    return when (dayKey(sec)) {
        dayKey(now) -> L.today(); dayKey(now - 86400) -> L.yesterday(); dayKey(now + 86400) -> L.tomorrow()
        else -> SimpleDateFormat("EEE, d MMM", Locale(lang.code)).format(Date(sec * 1000)).replaceFirstChar(Char::uppercase)
    }
}

@Composable
fun Bar(part: Float, modifier: Modifier, color: Color = LocalAccent.current, back: Color = Color(0x33FFFFFF)) =
    Box(modifier.clip(CircleShape).background(back)) { Box(Modifier.fillMaxHeight().fillMaxWidth(part.coerceIn(0f, 1f)).background(color)) }

@Composable
fun FocusRequester.grab(key: Any? = Unit) = LaunchedEffect(key) { withFrameNanos { }; runCatching { requestFocus() } }

/** Непрозрачность фона панелей плеера по шагам настройки «Прозрачность». */
private val panelAlphas = floatArrayOf(1f, 0.75f, 0.5f, 0.25f)
fun panelAlpha(step: Int) = panelAlphas[step.coerceIn(panelAlphas.indices)]
val LocalPanelAlpha = compositionLocalOf { panelAlphas[0] }

/** Цвет фона панели плеера с выбранной прозрачностью. */
@Composable
fun panelColor(c: Color = Color(0xFF0B1018)) = c.copy(alpha = LocalPanelAlpha.current)

private val menuScales = floatArrayOf(1f, 0.85f, 0.72f)

/** Боковые панели плеера в выбранном размере: меняется плотность, поэтому отступы, значки и текст уменьшаются вместе. */
@Composable
fun MenuScale(app: AppState, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    val k = menuScales[app.settings.menuSize.coerceIn(menuScales.indices)]
    CompositionLocalProvider(LocalDensity provides Density(d.density * k, d.fontScale), content = content)
}
