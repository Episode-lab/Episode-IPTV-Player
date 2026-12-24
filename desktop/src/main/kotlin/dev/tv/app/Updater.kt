// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.tv.app.data.UpdFreq
import dev.tv.app.data.UpdRelease
import dev.tv.app.data.UpdateError
import dev.tv.app.data.UpdateLogic
import dev.tv.app.data.UpdateNet
import dev.tv.app.ui.L
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Not used on a computer (Android: display mode for the TV); kept so the shared settings stay the same. */
enum class AutoScreen { OFF, RES, FULL }

sealed interface UpdSt {
    data object Idle : UpdSt
    data object Checking : UpdSt
    data class Latest(val tag: String) : UpdSt
    data class Found(val rel: UpdRelease) : UpdSt
    data class Failed(val text: String, val rel: UpdRelease?) : UpdSt
}

/**
 * Update check on GitHub, as on Android. The computer app installs nothing itself:
 * it opens the release page, and the user downloads the new package there.
 */
class Updater(private val scope: CoroutineScope, private val prefs: Prefs, private val say: (String) -> Unit) {
    private val ua = "EpisodeIPTV/${BuildInfo.VERSION}"
    var st by mutableStateOf<UpdSt>(UpdSt.Idle); private set
    var dialog by mutableStateOf(false); private set

    fun auto(f: UpdFreq, cold: Boolean) {
        val now = System.currentTimeMillis()
        if (UpdateLogic.dueAuto(f, cold, now, prefs.getLong("updAt", 0), prefs.getLong("updSnooze", 0))) check(quiet = true)
    }

    fun check(quiet: Boolean) {
        if (st is UpdSt.Checking) return
        st = UpdSt.Checking
        scope.launch {
            prefs.edit().putLong("updAt", System.currentTimeMillis()).apply()
            st = try {
                val r = withContext(Dispatchers.IO) { UpdateNet.latest(ua, false) }
                if (UpdateLogic.isNewer(r.tag, BuildInfo.VERSION)) { if (quiet) dialog = true; UpdSt.Found(r) } else { if (!quiet) say(L.updLatest()); UpdSt.Latest(r.tag) }
            } catch (e: UpdateError) {
                if (quiet) UpdSt.Idle else UpdSt.Failed(text(e), null)
            }
        }
    }

    private fun text(e: UpdateError) = when (e.kind) {
        UpdateError.Kind.NET -> L.updErrNet()
        UpdateError.Kind.TLS -> L.updErrTls() + " " + UpdateLogic.PAGE.removePrefix("https://")
        UpdateError.Kind.RATE -> L.updErrRate()
        UpdateError.Kind.HTTP -> "${L.updErrHttp()} (${e.code})"
        UpdateError.Kind.NO_RELEASE -> L.updNoRelease()
        else -> L.updErrData()
    }

    fun later() { prefs.edit().putLong("updSnooze", System.currentTimeMillis() + 24 * 3600_000L).apply(); dialog = false }
    fun close() { dialog = false }
    fun showDialog() { if (st is UpdSt.Found) dialog = true }
    fun openPage(page: String?) { Platform.open(page ?: UpdateLogic.PAGE); dialog = false }
}
