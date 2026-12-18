// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.player

import android.view.View

enum class Aspect { FIT, FILL, ZOOM, R16_9, R4_3 }
enum class TrackKind { AUDIO, TEXT, VIDEO }
data class VideoMode(val w: Int, val h: Int, val fps: Float)
data class Track(val id: String, val label: String, val selected: Boolean)

class PlayError(val http: Int = 0, val unsupported: Boolean = false, val behindLive: Boolean = false, /** часть дорожек не играет, но остальное идёт */ val soft: Boolean = false, val text: String = "")

interface EngineListener {
    fun onBuffering()
    fun onPlaying()
    fun onEnded()
    fun onError(e: PlayError)
    fun onTracks()
}

/** Движок воспроизведения. Все методы — в главном потоке. */
interface Engine {
    val view: View
    val title: String
    fun play(url: String, userAgent: String?, referrer: String?, fromStart: Boolean)
    fun setPaused(p: Boolean)
    fun stop()
    fun release()
    /** Позиция и длительность файла (не эфира), мс; длительность 0 — это эфир. */
    val position: Long
    val duration: Long
    fun seekTo(ms: Long)
    /** Перемотка внутри окна прямого эфира; возвращает фактический сдвиг в мс. */
    fun seekInLive(delta: Long): Long
    fun tracks(kind: TrackKind): List<Track>
    /** id = null: для видео — авто, для субтитров — выключить. */
    fun select(kind: TrackKind, id: String?)
    fun setAspect(a: Aspect)
    fun info(): String
    fun video(): VideoMode?
}
