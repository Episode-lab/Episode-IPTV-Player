// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.cam

import android.content.Context
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.tv.app.AppState

/** В версии v1 камеры нет. Настоящая реализация — в src/v1c. */
class Cam(@Suppress("UNUSED_PARAMETER") ctx: Context) {
    val enabled = false
    val shown = false
    val swapped = false
    fun toggle(@Suppress("UNUSED_PARAMETER") app: AppState) {}
    fun swap() {}
    fun suspend() {}
    fun wake() {}
    fun mini(): Modifier = Modifier
    @Composable fun Layer() {}
    @Composable fun Controls(@Suppress("UNUSED_PARAMETER") bar: Boolean) {}
    fun settings(@Suppress("UNUSED_PARAMETER") scope: LazyListScope) {}
}
