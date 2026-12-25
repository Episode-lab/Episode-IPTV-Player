// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import dev.tv.app.R

// Android side of the shared UI kit (Kit.kt). The desktop app has its own Platform.kt.

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Manrope = if (Build.VERSION.SDK_INT >= 26) FontFamily(
    listOf(FontWeight.Normal to 450, FontWeight.SemiBold to 650, FontWeight.Bold to 780).map { (w, v) -> Font(R.font.manrope, w, variationSettings = FontVariation.Settings(FontVariation.weight(v))) }
) else FontFamily.SansSerif

/** The player has more than one engine to choose from (Media3 and VLC). */
const val ENGINE_CHOICE = true

/** The engine can list video tracks (resolutions), so the player menu shows «Quality». */
const val QUALITY_CHOICE = true

/** How many times a held key has repeated. */
fun repeatCount(e: KeyEvent): Int = e.nativeKeyEvent.repeatCount

/** Channel logo: painter and whether the picture has loaded; null without a link. */
@Composable
fun logoPainter(url: String?): Pair<Painter, Boolean>? {
    if (url == null) return null
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val p = rememberAsyncImagePainter(remember(url) { coil.request.ImageRequest.Builder(ctx).data(url).size(192, 144).build() }, contentScale = ContentScale.Fit)
    return p to (p.state is AsyncImagePainter.State.Success)
}
