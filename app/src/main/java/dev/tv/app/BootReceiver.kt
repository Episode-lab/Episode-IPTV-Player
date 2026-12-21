// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper

/** Автозапуск: после включения приставки открывает приложение, если это выбрано в настройках. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) {
        if (i.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!(ctx.applicationContext as App).state.settings.autoStart) return
        val done = goAsync()
        // рабочий стол при загрузке открывается сам; ждём, чтобы оказаться поверх него
        Handler(Looper.getMainLooper()).postDelayed({
            // Android 15 (targetSdk 35) сверяет запрос с intent-filter окна: передаём те же MAIN и LAUNCHER, что и ярлык.
            // Запуск из фона Android 10+ разрешает, только если пользователь включил «Поверх других окон» (SYSTEM_ALERT_WINDOW).
            runCatching { ctx.startActivity(Intent(ctx, MainActivity::class.java).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            done.finish()
        }, 4000)
    }
}
