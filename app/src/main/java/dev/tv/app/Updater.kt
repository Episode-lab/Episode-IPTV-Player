// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.tv.app.data.UpdRelease
import dev.tv.app.data.UpdateError
import dev.tv.app.data.UpdateLogic
import dev.tv.app.data.UpdateNet
import dev.tv.app.ui.L
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/** Что сейчас с обновлением. */
sealed interface UpdSt {
    data object Idle : UpdSt
    data object Checking : UpdSt
    data class Latest(val tag: String) : UpdSt
    data class Found(val rel: UpdRelease) : UpdSt
    data class Loading(val rel: UpdRelease, val done: Long) : UpdSt
    /** Файл скачан и проверен. asked — уже открывали установщик или экран разрешения. */
    data class Ready(val rel: UpdRelease, val file: File, val asked: Boolean = false) : UpdSt
    data class Failed(val text: String, val rel: UpdRelease?) : UpdSt
}

/**
 * Проверка обновлений на GitHub. Ничего не ставит само: скачанный файл открывается в системном установщике,
 * установку подтверждает пользователь. Данные приложения сохраняются, потому что пакет и ключ подписи те же.
 */
class Updater(private val ctx: Context, private val scope: CoroutineScope, private val prefs: SharedPreferences, private val say: (String) -> Unit) {
    val cam = BuildConfig.FLAVOR == "v1c"
    private val ua = "EpisodeIPTV/${BuildConfig.VERSION_NAME}"
    private val dir = File(ctx.cacheDir, "updates")

    var st by mutableStateOf<UpdSt>(UpdSt.Idle); private set
    /** Окно поверх всего приложения. */
    var dialog by mutableStateOf(false); private set
    private var job: Job? = null
    @Volatile private var stop = false

    /** Пользователя отправили на экран «Разрешить установку». Android при смене разрешения часто перезапускает приложение: тогда продолжаем после запуска. */
    private var resume: Boolean
        get() = prefs.getBoolean("updResume", false)
        set(v) { prefs.edit().putBoolean("updResume", v).apply() }
    private var cont = false

    init {
        // после установки старый файл не нужен; если ждём разрешения на установку — оставляем
        if (!resume) runCatching { dir.listFiles()?.forEach { it.delete() } }
    }

    /** При запуске: продолжить прерванную установку или проверить (включено в настройках, не чаще раза в сутки, без ошибок на экране). */
    fun atStart(enabled: Boolean) {
        if (resume) { resume = false; cont = true; check(quiet = false); return }
        val now = System.currentTimeMillis()
        if (!enabled || !UpdateLogic.dueAuto(now, prefs.getLong("updAt", 0), prefs.getLong("updSnooze", 0))) return
        check(quiet = true)
    }

    /** quiet — проверка при запуске: окно только при новой версии. Ручная проверка всегда показывает результат. */
    fun check(quiet: Boolean) {
        if (st is UpdSt.Checking || st is UpdSt.Loading) { if (!quiet) dialog = st is UpdSt.Loading; return }
        if (!quiet && st is UpdSt.Ready) { dialog = true; return }
        st = UpdSt.Checking
        prefs.edit().putLong("updAt", System.currentTimeMillis()).apply()
        job = scope.launch {
            st = try {
                val r = withContext(Dispatchers.IO) { UpdateNet.latest(ua, cam) }
                if (!UpdateLogic.isNewer(r.tag, BuildConfig.VERSION_NAME)) UpdSt.Latest(r.tag)
                else if (r.asset == null) UpdSt.Failed(L.updNoAsset(), r)
                else UpdSt.Found(r)
            } catch (e: UpdateError) { UpdSt.Failed(text(e), null) } catch (e: Exception) { UpdSt.Failed(L.updErrNet(), null) }
            Dlog.i("update check: ${st::class.simpleName}")
            val s = st
            val go = cont; cont = false
            if (s is UpdSt.Found && go) { dialog = true; download(s.rel) }
            else if (s is UpdSt.Found || !quiet && s is UpdSt.Failed && s.rel != null) dialog = true
            else if (quiet && s is UpdSt.Failed) st = UpdSt.Idle
            else if (!quiet && s is UpdSt.Latest) say("${L.updLatest()} (${s.tag})")
            else if (!quiet && s is UpdSt.Failed) say(s.text)
        }
    }

    /** «Установить сейчас»: скачать, проверить, открыть установщик. */
    fun installNow() {
        when (val s = st) {
            is UpdSt.Found -> download(s.rel)
            is UpdSt.Failed -> if (s.rel?.asset != null) download(s.rel) else check(quiet = false)
            is UpdSt.Ready -> install(s)
            else -> {}
        }
    }

    /** «Напомнить позже»: окно снова появится при проверке через сутки. */
    fun later() {
        if (st is UpdSt.Loading) { stop = true; job?.cancel() }
        resume = false; waitAllow = false
        prefs.edit().putLong("updSnooze", System.currentTimeMillis() + UpdateLogic.DAY).apply()
        dialog = false
    }

    fun showDialog() { if (st is UpdSt.Found || st is UpdSt.Loading || st is UpdSt.Ready || st is UpdSt.Failed) dialog = true }

    private fun download(rel: UpdRelease) {
        val a = rel.asset ?: return
        stop = false
        st = UpdSt.Loading(rel, 0)
        val f = File(dir, a.name)
        job = scope.launch {
            var last = 0L
            st = try {
                // файл уже скачан до перезапуска (экран разрешения) и совпадает — не качаем снова
                val have = withContext(Dispatchers.IO) { f.length() == a.size && (a.sha256 == null || sha(f) == a.sha256) }
                if (!have) withContext(Dispatchers.IO) {
                    UpdateNet.download(a, f, ua, { got -> if (got - last > 512 * 1024 || got == a.size) { last = got; scope.launch { if (st is UpdSt.Loading) st = UpdSt.Loading(rel, got) } } }, { stop })
                }
                UpdSt.Ready(rel, f)
            } catch (e: UpdateError) {
                if (e.kind == UpdateError.Kind.CANCELLED) UpdSt.Found(rel) else UpdSt.Failed(text(e), rel)
            } catch (e: kotlinx.coroutines.CancellationException) { f.delete(); UpdSt.Found(rel)
            } catch (e: Exception) { UpdSt.Failed(L.updErrNet(), rel) }
            Dlog.i("update download: ${st::class.simpleName}")
            (st as? UpdSt.Ready)?.let { install(it) }
        }
    }

    private fun install(s: UpdSt.Ready) {
        verify(s.file)?.let { st = UpdSt.Failed(it, s.rel); s.file.delete(); return }
        val pm = ctx.packageManager
        if (Build.VERSION.SDK_INT >= 26 && !pm.canRequestPackageInstalls()) {
            // первый раз Android просит разрешить установку из этого приложения; после возврата продолжаем сами (см. resumed)
            st = s.copy(asked = true)
            try {
                resume = true; waitAllow = true
                ctx.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + ctx.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) { resume = false; waitAllow = false; st = UpdSt.Failed(L.updAllowManual(), s.rel) }
            return
        }
        resume = false
        val uri = androidx.core.content.FileProvider.getUriForFile(ctx, ctx.packageName + ".updates", s.file)
        st = s.copy(asked = true)
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) { st = UpdSt.Failed(L.updNoInstaller(), s.rel) }
    }

    private var waitAllow = false
    /** Вернулись в приложение (например, с экрана разрешения установки). */
    fun resumed() {
        val s = st
        if (!waitAllow || s !is UpdSt.Ready) return
        waitAllow = false; resume = false
        if (Build.VERSION.SDK_INT >= 26 && ctx.packageManager.canRequestPackageInstalls()) install(s)
        else st = UpdSt.Failed(L.updAllowNeeded(), s.rel)
    }

    fun openPage(page: String?) {
        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(page ?: UpdateLogic.PAGE)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { st = UpdSt.Failed(L.updNoBrowser() + " " + (page ?: UpdateLogic.PAGE).removePrefix("https://"), rel()) }
    }

    private fun rel(): UpdRelease? = when (val s = st) { is UpdSt.Found -> s.rel; is UpdSt.Loading -> s.rel; is UpdSt.Ready -> s.rel; is UpdSt.Failed -> s.rel; else -> null }

    // ---------- проверка файла до установщика ----------
    /** Текст ошибки или null. Тот же пакет, не старее текущей версии, та же подпись. */
    private fun verify(f: File): String? {
        val pm = ctx.packageManager
        val info = archive(pm, f.path) ?: return L.updBadFile()
        if (info.packageName != ctx.packageName) return L.updOtherApp()
        val mine = runCatching { own(pm) }.getOrNull()
        if (mine != null && code(info) < code(mine)) return L.updOlder()
        val a = certs(info); val b = certs(mine)
        if (a.isNotEmpty() && b.isNotEmpty() && a != b) return L.updOtherKey()
        return null
    }

    private fun sha(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { i -> val b = ByteArray(1 shl 16); while (true) { val n = i.read(b); if (n < 0) break; md.update(b, 0, n) } }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    @Suppress("DEPRECATION")
    private fun archive(pm: PackageManager, path: String): PackageInfo? {
        if (Build.VERSION.SDK_INT >= 28) pm.getPackageArchiveInfo(path, PackageManager.GET_SIGNING_CERTIFICATES)?.let { if (it.signingInfo != null) return it }
        return pm.getPackageArchiveInfo(path, PackageManager.GET_SIGNATURES)
    }

    @Suppress("DEPRECATION")
    private fun own(pm: PackageManager): PackageInfo =
        if (Build.VERSION.SDK_INT >= 28) pm.getPackageInfo(ctx.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        else pm.getPackageInfo(ctx.packageName, PackageManager.GET_SIGNATURES)

    @Suppress("DEPRECATION")
    private fun code(i: PackageInfo): Long = if (Build.VERSION.SDK_INT >= 28) i.longVersionCode else i.versionCode.toLong()

    @Suppress("DEPRECATION")
    private fun certs(i: PackageInfo?): Set<String> {
        if (i == null) return emptySet()
        val sigs = (if (Build.VERSION.SDK_INT >= 28) i.signingInfo?.apkContentsSigners else null) ?: i.signatures ?: return emptySet()
        return sigs.map { s -> MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) } }.toSet()
    }

    private fun text(e: UpdateError): String = when (e.kind) {
        UpdateError.Kind.NET -> L.updErrNet()
        UpdateError.Kind.TLS -> L.updErrTls() + " " + UpdateLogic.PAGE.removePrefix("https://")
        UpdateError.Kind.RATE -> L.updErrRate()
        UpdateError.Kind.HTTP -> "${L.updErrHttp()} (${e.code})"
        UpdateError.Kind.NO_RELEASE -> L.updNoRelease()
        UpdateError.Kind.NO_ASSET -> L.updNoAsset()
        UpdateError.Kind.BAD_DATA -> L.updErrData()
        UpdateError.Kind.SIZE, UpdateError.Kind.DIGEST -> L.updErrCheck()
        UpdateError.Kind.SPACE -> L.updErrSpace()
        UpdateError.Kind.CANCELLED -> ""
    }
}
