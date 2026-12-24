// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app

import org.junit.Assert.*
import org.junit.Test
import dev.tv.app.data.*
import dev.tv.app.player.Aspect as A
import dev.tv.app.player.ChannelAspects

class LogicTest {
    private val ch = Channel("a", 1, "A", "http://h/x/index.m3u8?t=1", "g", archiveDays = 3)

    @Test fun playlist() {
        val p = M3u.parse("﻿#EXTM3U url-tvg=\"http://e/1.gz, http://e/2.gz\"\n#EXTINF:0 tvg-rec=\"3\",Первый, канал HD\n#EXTGRP:Эфир\nhttp://h/1\n" +
            "#EXTINF:-1 tvg-id=x group-title=\"A,B\" catchup=\"shift\",Второй\nhttp://h/2|User-Agent=My%20UA\n#EXTINF:0,Первый, канал HD\n#EXTGRP:Эфир\nhttp://h/3\n")
        assertEquals(listOf("http://e/1.gz", "http://e/2.gz"), p.epgUrls)
        assertEquals(3, p.channels.size)
        assertEquals("Первый, канал HD", p.channels[0].name); assertEquals("Эфир", p.channels[0].group); assertEquals(3, p.channels[0].archiveDays)
        assertEquals("A,B", p.channels[1].group); assertEquals("x", p.channels[1].tvgId); assertEquals("My UA", p.channels[1].userAgent)
        assertEquals("http://h/2", p.channels[1].url); assertEquals(3, p.channels[1].archiveDays)
        assertEquals(3, p.channels.map { it.id }.toSet().size)
    }

    @Test fun catchup() {
        assertEquals("http://h/x/index.m3u8?t=1&utc=100&lutc=999", Catchup.url(ch, 100, 700, 999))
        assertEquals("http://h/x/index-100-600.m3u8?t=1", Catchup.url(ch.copy(catchup = "flussonic"), 100, 700, 999))
        assertEquals("http://z/100/600/10", Catchup.url(ch.copy(catchup = "default", catchupSource = "http://z/\${start}/{duration}/{duration:60}"), 100, 700, 999))
        assertEquals("http://h/x/index.m3u8?t=1&s=19700101000140", Catchup.url(ch.copy(catchup = "append", catchupSource = "&s={utc:YmdHMS}"), 100, 700, 999))
        assertEquals("http://h:80/timeshift/u/p/10/1970-01-01:00-01/55.ts", Catchup.url(ch.copy(url = "http://h:80/live/u/p/55.ts", catchup = "xc"), 100, 700, 999))
    }

    @Test fun links() {
        assertEquals(listOf("https://clck.ru/abc", "http://clck.ru/abc"), Links.candidates(" clck.ru/abc "))
        assertTrue(Links.candidates("привет").isEmpty()); assertTrue(Links.candidates("file:///etc/hosts").isEmpty())
        assertEquals("https://raw.githubusercontent.com/a/b/main/l.m3u", Links.candidates("https://github.com/a/b/blob/main/l.m3u")[0])
        assertEquals("http://x/l.m3u8?a=1&b=2", Links.nextLink("<a href=\"http://x/l.m3u8?a=1&amp;b=2\">", "http://s/"))
        assertEquals("http://s/go", Links.nextLink("<meta http-equiv=\"refresh\" content=\"0; url=/go\">", "http://s/a"))
        assertEquals("Привет", Links.decode("Привет".toByteArray(charset("windows-1251"))))
    }

    @Test fun epgTime() {
        assertEquals(1796146200L, Epg.parseTime("20261201203000 +0300")); assertEquals(1796157000L, Epg.parseTime("20261201203000"))
        val l = listOf(Prog(10, 20, "a"), Prog(20, 30, "b"), Prog(40, 50, "c"))
        assertEquals(1, Epg.indexAt(l, 20)); assertEquals(-1, Epg.indexAt(l, 35)); assertEquals(-1, Epg.indexAt(l, 5))
    }

    @Test fun screenMode() {
        val all = listOf(60f, 50f, 24f, 30f, 25f).mapIndexed { i, hz -> ScreenMode.Mode(i + 1, 1920, 1080, hz) } +
            listOf(60f, 50f, 24f, 30f, 25f).mapIndexed { i, hz -> ScreenMode.Mode(i + 11, 3840, 2160, hz) } + ScreenMode.Mode(30, 4096, 2160, 60f)
        val fhd = all[0]
        fun p(w: Int, h: Int, f: Float, a: AutoScreen) = ScreenMode.pick(all, fhd, dev.tv.app.player.VideoMode(w, h, f), a)!!.id
        assertEquals(11, p(3840, 2160, 25f, AutoScreen.RES)); assertEquals(1, p(1920, 1080, 25f, AutoScreen.RES))
        assertEquals(12, p(3840, 2160, 25f, AutoScreen.FULL)); assertEquals(2, p(720, 576, 50f, AutoScreen.FULL))
        assertEquals(3, p(1920, 1080, 23.976f, AutoScreen.FULL)); assertEquals(11, p(3840, 2160, 0f, AutoScreen.FULL))
    }

    @Test fun previousChannel() {
        val all = setOf("a", "b", "c")
        assertEquals("b", previousChannel(listOf("a", "b", "c"), "a") { it in all })
        // после возврата текущим стал «b», список недавних уже переставлен: следующее нажатие ведёт обратно на «a»
        assertEquals("a", previousChannel(listOf("b", "a", "c"), "b") { it in all })
        assertEquals("c", previousChannel(listOf("a", "x", "c"), "a") { it in all })
        assertEquals("a", previousChannel(listOf("a"), null) { it in all })
        assertNull(previousChannel(listOf("a"), "a") { it in all })
        assertNull(previousChannel(emptyList(), null) { it in all })
    }

    @Test fun channelAspects() {
        val C = ChannelAspects
        assertTrue(C.read(null).isEmpty()); assertTrue(C.read("").isEmpty())
        var m = C.with(emptyMap(), "первый|эфир", A.ZOOM)
        m = C.with(m, "b\tc|g", A.R4_3)
        assertEquals(m, C.read(C.write(m)))
        assertEquals(A.R4_3, C.read(C.write(m))["b\tc|g"])
        // повторный выбор переносит канал в конец, null убирает его
        m = C.with(m, "первый|эфир", A.FILL)
        assertEquals(listOf("b\tc|g", "первый|эфир"), m.keys.toList())
        assertEquals(listOf("b\tc|g"), C.with(m, "первый|эфир", null).keys.toList())
        // испорченные строки пропускаются
        assertEquals(mapOf("x" to A.FIT), C.read("BROKEN\ty\nFIT\tx\nZOOM\t\nnoTab"))
        var big: Map<String, A> = emptyMap()
        for (i in 0..C.MAX) big = C.with(big, "c$i", A.FILL)
        assertEquals(C.MAX, big.size); assertFalse("c0" in big); assertTrue("c${C.MAX}" in big)
    }
}
