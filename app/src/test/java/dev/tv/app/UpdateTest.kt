// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import android.content.SharedPreferences
import dev.tv.app.data.UpdFreq
import dev.tv.app.data.UpdateLogic
import dev.tv.app.player.Aspect
import dev.tv.app.player.EngineMode
import org.junit.Assert.*
import org.junit.Test

class UpdateTest {
    @Test fun versionEqual() {
        assertFalse(UpdateLogic.isNewer("v1.2", "v1.2"))
        assertFalse(UpdateLogic.isNewer("v1.2", "v1.2c"))
        assertFalse(UpdateLogic.isNewer("1.2.0", "v1.2"))
        assertEquals(0, UpdateLogic.compare(UpdateLogic.parse("v1.2")!!, UpdateLogic.parse("1.2.0")!!))
    }

    @Test fun versionNewer() {
        assertTrue(UpdateLogic.isNewer("v1.3", "v1.2"))
        assertTrue(UpdateLogic.isNewer("v1.2.1", "v1.2c"))
        assertTrue(UpdateLogic.isNewer("v1.10", "v1.9"))
        assertTrue(UpdateLogic.isNewer("v2.0", "v1.99"))
        assertTrue(UpdateLogic.isNewer("V1.2", "v1.1"))
    }

    @Test fun versionOlder() {
        assertFalse(UpdateLogic.isNewer("v1.1", "v1.2"))
        assertFalse(UpdateLogic.isNewer("v1.1c", "v1.2c"))
        assertFalse(UpdateLogic.isNewer("v0.9", "v1.2"))
    }

    @Test fun versionSuffix() {
        assertEquals(listOf(1, 2), UpdateLogic.parse("v1.2c"))
        assertEquals(listOf(1, 2), UpdateLogic.parse(" v1.2 "))
        assertTrue(UpdateLogic.isNewer("v1.3c", "v1.2"))
    }

    @Test fun versionGarbage() {
        for (g in listOf(null, "", "v", "latest", "1..2", "v1.2-beta.1", "release 1.2", "v1.2.3.4.5", "١.٢")) {
            assertNull("parse $g", UpdateLogic.parse(g))
            assertFalse("newer $g", UpdateLogic.isNewer(g, "v1.2"))
        }
        assertFalse(UpdateLogic.isNewer("v9.9", "garbage"))
    }

    @Test fun assetByFlavor() {
        val v12 = listOf("Episode-IPTV-cam.apk", "Episode-IPTV.apk", "Episode-IPTV-for-Mac.dmg")
        assertEquals(1, UpdateLogic.pickAsset(v12, cam = false))
        assertEquals(0, UpdateLogic.pickAsset(v12, cam = true))
        val v11 = listOf("ETV-cam.apk", "ETV-for-Mac-1.1.0.dmg", "ETV-for-Mac-1.1.0.zip", "ETV.apk")
        assertEquals(3, UpdateLogic.pickAsset(v11, cam = false))
        assertEquals(0, UpdateLogic.pickAsset(v11, cam = true))
        assertEquals(-1, UpdateLogic.pickAsset(listOf("ETV-for-Mac-1.1.0.dmg"), cam = false))
        assertEquals(-1, UpdateLogic.pickAsset(emptyList(), cam = true))
        // после 1.3: новое имя файла единого приложения находится по шаблону; пробные сборки и файлы для Mac/Windows — нет
        val v14 = listOf("episode-iptv-1.4.0-x64.msi", "episode-iptv-test-1.4.0.apk", "episode-iptv-1.4.0.apk")
        assertEquals(2, UpdateLogic.pickAsset(v14, cam = true))
        assertEquals(-1, UpdateLogic.pickAsset(v14, cam = false))
    }

    @Test fun digest() {
        val h = "b0a3a686ee945869bd1639137bb7c9fee55a37391bf9d39eaeb7fe28eacae087"
        assertEquals(h, UpdateLogic.sha256Of("sha256:$h"))
        assertEquals(h, UpdateLogic.sha256Of("SHA256:${h.uppercase()}"))
        assertNull(UpdateLogic.sha256Of(null)); assertNull(UpdateLogic.sha256Of("sha512:$h")); assertNull(UpdateLogic.sha256Of("sha256:xyz"))
    }

    @Test fun notesAndSize() {
        assertEquals("What is new\n- A\n- B", UpdateLogic.shortNotes("## What is new\r\n- **A**\r\n\r\n- `B`"))
        assertTrue(UpdateLogic.shortNotes("x".repeat(2000), 100).length <= 101)
        assertEquals("41.6 MB", UpdateLogic.sizeText(43571629))
        assertEquals("", UpdateLogic.sizeText(0))
    }

    @Test fun downloadUrl() {
        val ok = "https://github.com/Episode-lab/Episode-IPTV-Player/releases/download/v1.2/Episode-IPTV.apk"
        assertTrue(UpdateLogic.okUrl(ok))
        assertTrue(UpdateLogic.okUrl("https://github.com/Episode-lab/Episode-IPTV-Player/releases/download/v1.1/ETV-cam.apk"))
        for (bad in listOf(null, "", "http://github.com/Episode-lab/Episode-IPTV-Player/releases/download/v1.2/Episode-IPTV.apk",
            "https://github.com/other/repo/releases/download/v1.2/Episode-IPTV.apk",
            "https://github.com.evil.example/Episode-lab/Episode-IPTV-Player/releases/download/v1.2/a.apk",
            "https://github.com/Episode-lab/Episode-IPTV-Player/releases/download/../../x/a.apk",
            "https://github.com/Episode-lab/Episode-IPTV-Player/releases/download/v1.2/a.apk?x=1",
            "https://github.com/Episode-lab/Episode-IPTV-Player/releases/download/v1.2/sub/a.apk",
            "https://github.com/Episode-lab/Episode-IPTV-Player/releases/download/v1.2/"))
            assertFalse("url $bad", UpdateLogic.okUrl(bad))
    }

    @Test fun downloadNameAndTitle() {
        assertEquals("Episode-IPTV-v1.3.apk", UpdateLogic.dlName("v1.3", cam = false))
        assertEquals("Episode-IPTV-cam-v1.3.apk", UpdateLogic.dlName(" v1.3 ", cam = true))
        assertEquals("Episode-IPTV-v1.3.apk", UpdateLogic.dlName("v1.3/../", cam = false))
        assertEquals("Episode-IPTV-new.apk", UpdateLogic.dlName("../", cam = false))
        assertEquals("Episode IPTV v1.3", UpdateLogic.dlTitle("Episode IPTV", "v1.3"))
        assertEquals("Episode IPTV cam v1.3", UpdateLogic.dlTitle("Episode IPTV cam", " v1.3"))
    }

    @Test fun fileCheck() {
        val h = "b0a3a686ee945869bd1639137bb7c9fee55a37391bf9d39eaeb7fe28eacae087"
        val a = dev.tv.app.data.UpdAsset("Episode-IPTV.apk", "https://x", 100, h)
        assertTrue(UpdateLogic.fileOk(100, h, a))
        assertFalse(UpdateLogic.fileOk(99, h, a))
        assertFalse(UpdateLogic.fileOk(100, "0".repeat(64), a))
        assertTrue("no digest in release", UpdateLogic.fileOk(100, "0".repeat(64), a.copy(sha256 = null)))
        assertFalse(UpdateLogic.fileOk(101, null, a.copy(sha256 = null)))
    }

    @Test fun autoSchedule() {
        val day = UpdateLogic.DAY; val t = 1_800_000_000_000L
        assertTrue(UpdateLogic.dueAuto(t, 0, 0))
        assertFalse(UpdateLogic.dueAuto(t, t - day / 2, 0))
        assertTrue(UpdateLogic.dueAuto(t, t - day, 0))
        assertFalse("snoozed", UpdateLogic.dueAuto(t, t - 2 * day, t + 1000))
        assertTrue("clock moved back", UpdateLogic.dueAuto(t, t + day, 0))
    }

    @Test fun autoFrequency() {
        val day = UpdateLogic.DAY; val t = 1_800_000_000_000L
        fun due(f: UpdFreq, cold: Boolean, last: Long, snooze: Long = 0) = UpdateLogic.dueAuto(f, cold, t, last, snooze)
        assertFalse(due(UpdFreq.OFF, true, 0))
        assertTrue("every start", due(UpdFreq.START, true, t - 1000))
        assertFalse("start only, not on return to screen", due(UpdFreq.START, false, 0))
        assertFalse("start respects remind later", due(UpdFreq.START, true, 0, t + 1000))
        assertFalse(due(UpdFreq.DAILY, true, t - day / 2)); assertTrue(due(UpdFreq.DAILY, false, t - day))
        assertFalse(due(UpdFreq.WEEKLY, true, t - 6 * day)); assertTrue(due(UpdFreq.WEEKLY, false, t - 7 * day))
        assertTrue("weekly, clock moved back", due(UpdFreq.WEEKLY, true, t + day))
    }

    /** Установка v1.2 поверх v1.1: старые ключи «devtv» читаются как были, новый ключ autoUpdate включён по умолчанию. */
    @Test fun oldPrefsKept() {
        val v11 = FakePrefs(mapOf("layout" to "GRID", "accent" to 3, "startLast" to true, "hideAdult" to false, "engine" to "VLC", "buffer" to 40,
            "audioLang" to "uk", "aspect" to "ZOOM", "seek" to 60, "epgUrl" to "http://example.org/epg.xml.gz", "idleOn" to false, "idleMin" to 240,
            "autoStart" to true, "autoScreen" to "FULL", "pcmOut" to false, "softVideo" to true, "gridCols" to 10, "level" to false,
            "sources" to "[]", "fav" to "[\"a\"]", "recent" to "[\"b\"]", "active" to "x"))
        val s = loadSettings(v11)
        assertEquals(HomeLayout.GRID, s.layout); assertEquals(3, s.accent); assertTrue(s.startLast); assertFalse(s.hideAdult)
        assertEquals(EngineMode.VLC, s.engine); assertEquals(40, s.bufferSec); assertEquals("uk", s.audioLang); assertEquals(Aspect.ZOOM, s.aspect)
        assertEquals(60, s.seekStep); assertEquals("http://example.org/epg.xml.gz", s.epgUrl); assertFalse(s.idleOn); assertEquals(240, s.idleMin)
        assertTrue(s.autoStart); assertEquals(AutoScreen.FULL, s.autoScreen); assertFalse(s.pcm); assertTrue(s.softVideo); assertEquals(10, s.gridCols); assertFalse(s.level)
        assertEquals("v1.2 key absent: daily", UpdFreq.DAILY, s.updFreq)
        assertEquals("v1.2 auto-check off stays off", UpdFreq.OFF, loadSettings(FakePrefs(mapOf("autoUpdate" to false))).updFreq)
        assertEquals(UpdFreq.DAILY, loadSettings(FakePrefs(mapOf("autoUpdate" to true))).updFreq)
        assertEquals("v1.3 key wins", UpdFreq.WEEKLY, loadSettings(FakePrefs(mapOf("autoUpdate" to false, "updFreq" to "WEEKLY"))).updFreq)
        assertEquals("v1.3: panels are opaque by default", 0, s.panelAlpha)
        assertEquals(3, loadSettings(FakePrefs(mapOf("panelAlpha" to 3))).panelAlpha)
        // пустые настройки (первая установка) и испорченное значение — значения по умолчанию
        assertEquals(Settings(), loadSettings(FakePrefs(emptyMap())))
        assertEquals(HomeLayout.MENU, loadSettings(FakePrefs(mapOf("layout" to "BROKEN"))).layout)
    }

    /** SharedPreferences только для чтения поверх словаря. */
    private class FakePrefs(private val m: Map<String, Any>) : SharedPreferences {
        override fun getAll(): MutableMap<String, *> = m.toMutableMap()
        override fun getString(k: String?, d: String?) = m[k] as? String ?: d
        override fun getStringSet(k: String?, d: MutableSet<String>?) = d
        override fun getInt(k: String?, d: Int) = m[k] as? Int ?: d
        override fun getLong(k: String?, d: Long) = m[k] as? Long ?: d
        override fun getFloat(k: String?, d: Float) = m[k] as? Float ?: d
        override fun getBoolean(k: String?, d: Boolean) = m[k] as? Boolean ?: d
        override fun contains(k: String?) = k in m
        override fun edit(): SharedPreferences.Editor = throw UnsupportedOperationException()
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    }
}
