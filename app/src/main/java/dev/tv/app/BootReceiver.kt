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
            runCatching { ctx.startActivity(Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            done.finish()
        }, 4000)
    }
}
