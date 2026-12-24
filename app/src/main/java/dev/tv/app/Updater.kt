// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.tv.app.data.UpdRelease
import dev.tv.app.data.UpdateError
import dev.tv.app.data.UpdateLogic
import dev.tv.app.data.UpdateNet
import dev.tv.app.data.UpdFreq
import dev.tv.app.ui.L
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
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
    /** Файл в «Загрузках» и проверен. Ставит пользователь сам: нажимает на файл. */
    data class Ready(val rel: UpdRelease) : UpdSt
    data class Failed(val text: String, val rel: UpdRelease?) : UpdSt
}

/**
 * Проверка обновлений на GitHub. Приложение ничего не устанавливает и не открывает установщик:
 * файл скачивает системный менеджер загрузок в папку «Загрузки», пользователь сам нажимает на него.
 * Данные приложения сохраняются, потому что пакет и ключ подписи те же.
 */
class Updater(private val ctx: Context, private val scope: CoroutineScope, private val prefs: SharedPreferences, private val say: (String) -> Unit) {
    val cam = BuildConfig.FLAVOR == "v1c"
    private val ua = "EpisodeIPTV/${BuildConfig.VERSION_NAME}"
    /** Временная копия только для чтения PackageManager; удаляется сразу после проверки. */
    private val dir = File(ctx.cacheDir, "updates")
    private val dm: DownloadManager? get() = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager

    var st by mutableStateOf<UpdSt>(UpdSt.Idle); private set
    /** Окно поверх всего приложения. */
    var dialog by mutableStateOf(false); private set
    private var job: Job? = null

    /** Номер загрузки в менеджере загрузок и тег релиза: чтобы после перезапуска не качать второй раз. */
    private var dlId: Long
        get() = prefs.getLong("updDl", -1)
        set(v) { prefs.edit().putLong("updDl", v).apply() }
    private var dlTag: String
        get() = prefs.getString("updDlTag", "") ?: ""
        set(v) { prefs.edit().putString("updDlTag", v).apply() }

    init {
        // копии от прошлых проверок (и файлы установщика из v1.2-ранних сборок) не нужны
        runCatching { dir.listFiles()?.forEach { it.delete() } }
        prefs.edit().remove("updResume").apply()
    }

    /** Автопроверка по расписанию из настроек, без ошибок на экране. cold — первый запуск процесса. */
    fun auto(f: UpdFreq, cold: Boolean) {
        if (!UpdateLogic.dueAuto(f, cold, System.currentTimeMillis(), prefs.getLong("updAt", 0), prefs.getLong("updSnooze", 0))) return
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
            // новая версия уже стоит: старый файл из «Загрузок» не нужен
            if (s is UpdSt.Latest && dlId >= 0) drop()
            if (s is UpdSt.Found || !quiet && s is UpdSt.Failed && s.rel != null) dialog = true
            else if (quiet && s is UpdSt.Failed) st = UpdSt.Idle
            else if (!quiet && s is UpdSt.Latest) say("${L.updLatest()} (${BuildConfig.VERSION_NAME})")
            else if (!quiet && s is UpdSt.Failed) say(s.text)
        }
    }

    /** «Скачать обновление»: файл качает системный менеджер загрузок. */
    fun downloadNow() {
        when (val s = st) {
            is UpdSt.Found -> download(s.rel)
            is UpdSt.Failed -> if (s.rel?.asset != null) download(s.rel) else check(quiet = false)
            is UpdSt.Ready -> dialog = false
            else -> {}
        }
    }

    /** «Напомнить позже»: окно снова появится при проверке через сутки. Идущая загрузка отменяется. */
    fun later() {
        if (st is UpdSt.Loading) { job?.cancel(); drop(); st = (st as UpdSt.Loading).let { UpdSt.Found(it.rel) } }
        prefs.edit().putLong("updSnooze", System.currentTimeMillis() + UpdateLogic.DAY).apply()
        dialog = false
    }

    /** Закрыть окно «файл в Загрузках». */
    fun close() { dialog = false }

    fun showDialog() { if (st is UpdSt.Found || st is UpdSt.Loading || st is UpdSt.Ready || st is UpdSt.Failed) dialog = true }

    private fun download(rel: UpdRelease) {
        val a = rel.asset ?: return
        val m = dm ?: run { st = UpdSt.Failed(L.updNoDm(), rel); return }
        st = UpdSt.Loading(rel, 0)
        job = scope.launch {
            st = try {
                // та же загрузка уже идёт или закончилась (например, до перезапуска) — не качаем второй раз
                var id = if (dlTag == rel.tag) dlId else -1L
                if (id >= 0 && withContext(Dispatchers.IO) { status(m, id) } == null) id = -1L
                if (id < 0) {
                    drop()
                    val name = UpdateLogic.dlName(rel.tag, cam)
                    val r = DownloadManager.Request(Uri.parse(a.url))
                        .setTitle(UpdateLogic.dlTitle(ctx.getString(R.string.app_name), rel.tag))
                        .setDescription(L.updDlDesc())
                        .addRequestHeader("User-Agent", ua)
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    // Android 10+: общая папка «Загрузки» без разрешений. Android 7–9: туда нужен доступ к памяти,
                    // поэтому файл идёт в папку приложения на памяти устройства; он виден в приложении «Загрузки» и в уведомлении
                    if (Build.VERSION.SDK_INT >= 29) r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
                    else r.setDestinationInExternalFilesDir(ctx, Environment.DIRECTORY_DOWNLOADS, name)
                    id = withContext(Dispatchers.IO) { m.enqueue(r) }
                    dlId = id; dlTag = rel.tag
                }
                wait(m, id, rel)
            } catch (e: kotlinx.coroutines.CancellationException) { throw e
            } catch (e: Exception) { Dlog.i("update download: ${e.javaClass.simpleName}"); drop(); UpdSt.Failed(L.updErrNet(), rel) }
            Dlog.i("update download: ${st::class.simpleName}")
            if (st is UpdSt.Ready) dialog = true
        }
    }

    /** Ждём менеджер загрузок, показываем ход, после успеха проверяем файл. */
    private suspend fun wait(m: DownloadManager, id: Long, rel: UpdRelease): UpdSt {
        val a = rel.asset!!
        while (scope.isActive) {
            val q = withContext(Dispatchers.IO) { status(m, id) } ?: run { dlId = -1; return UpdSt.Failed(L.updErrNet(), rel) }
            when (q.first) {
                DownloadManager.STATUS_SUCCESSFUL -> {
                    val bad = withContext(Dispatchers.IO) { verify(m, id, a) }
                    if (bad != null) { drop(); return UpdSt.Failed(bad, rel) }
                    return UpdSt.Ready(rel)
                }
                DownloadManager.STATUS_FAILED -> { drop(); return UpdSt.Failed(if (q.third == DownloadManager.ERROR_INSUFFICIENT_SPACE) L.updErrSpace() else L.updErrNet(), rel) }
                else -> st = UpdSt.Loading(rel, q.second.coerceAtLeast(0))
            }
            delay(700)
        }
        return UpdSt.Found(rel)
    }

    /** (состояние, скачано байт, причина ошибки) или null, если такой загрузки нет. */
    private fun status(m: DownloadManager, id: Long): Triple<Int, Long, Int>? =
        runCatching {
            m.query(DownloadManager.Query().setFilterById(id))?.use { c ->
                if (!c.moveToFirst()) null
                else Triple(c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                    c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                    c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON)))
            }
        }.getOrNull()

    /** Убрать загрузку из менеджера загрузок (вместе с файлом). */
    private fun drop() {
        val id = dlId
        if (id >= 0) runCatching { dm?.remove(id) }
        dlId = -1; dlTag = ""
    }

    fun openPage(page: String?) {
        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(page ?: UpdateLogic.PAGE)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { st = UpdSt.Failed(L.updNoBrowser() + " " + (page ?: UpdateLogic.PAGE).removePrefix("https://"), rel()) }
    }

    /** Открыть список загрузок системы (не сам файл). На части ТВ-приставок такого экрана нет. */
    fun openDownloads() {
        try { ctx.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { say(L.updNoDlApp()) }
    }

    private fun rel(): UpdRelease? = when (val s = st) { is UpdSt.Found -> s.rel; is UpdSt.Loading -> s.rel; is UpdSt.Ready -> s.rel; is UpdSt.Failed -> s.rel; else -> null }

    // ---------- проверка скачанного файла (только чтение) ----------
    /**
     * Текст ошибки или null. Файл читается через менеджер загрузок: размер и SHA-256 из релиза,
     * затем копия в cacheDir для PackageManager: тот же пакет, не старее текущей версии, та же подпись. Копия удаляется.
     */
    private fun verify(m: DownloadManager, id: Long, a: dev.tv.app.data.UpdAsset): String? {
        dir.mkdirs()
        val copy = File(dir, "check-${System.nanoTime()}.bin")
        try {
            val md = MessageDigest.getInstance("SHA-256")
            var got = 0L
            val pfd = m.openDownloadedFile(id)
            android.os.ParcelFileDescriptor.AutoCloseInputStream(pfd).use { inp ->
                copy.outputStream().use { out ->
                    val b = ByteArray(1 shl 16)
                    while (true) {
                        val n = inp.read(b); if (n < 0) break
                        got += n
                        if (got > a.size) return L.updErrCheck()
                        md.update(b, 0, n); out.write(b, 0, n)
                    }
                }
            }
            val hex = md.digest().joinToString("") { "%02x".format(it) }
            if (!UpdateLogic.fileOk(got, hex, a)) return L.updErrCheck()
            val pm = ctx.packageManager
            val info = archive(pm, copy.path) ?: return L.updBadFile()
            if (info.packageName != ctx.packageName) return L.updOtherApp()
            val mine = runCatching { own(pm) }.getOrNull()
            if (mine != null && code(info) < code(mine)) return L.updOlder()
            val x = certs(info); val y = certs(mine)
            if (x.isEmpty() || y.isEmpty() || x != y) return L.updOtherKey()
            return null
        } catch (e: Exception) {
            Dlog.i("update verify: ${e.javaClass.simpleName}")
            return L.updErrCheck()
        } finally { copy.delete() }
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
