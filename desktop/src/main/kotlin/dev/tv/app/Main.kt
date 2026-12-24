// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import javax.swing.Timer

/** Delayed calls on the window thread, grouped by token (what Android Handler does in the shared player logic). */
class Main {
    private val timers = HashMap<Any, MutableList<Timer>>()
    fun post(token: Any, ms: Long, f: () -> Unit) {
        val l = timers.getOrPut(token) { mutableListOf() }
        val t = Timer(ms.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(), null)
        t.addActionListener { l.remove(t); f() }
        t.isRepeats = false; l += t; t.start()
    }
    fun cancel(token: Any) { timers.remove(token)?.forEach { it.stop() } }
    fun every(ms: Int, f: () -> Unit) { Timer(ms) { f() }.start() }
    companion object { fun now(): Long = System.nanoTime() / 1_000_000 }
}
