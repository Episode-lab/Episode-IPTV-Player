// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.remote

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/** Что плеер даёт серверу пульта. Команды выполняются в потоке интерфейса — это забота платформы. */
interface RemoteHost {
    /** id, name, version, platform. */
    fun player(): JSONObject
    fun lang(): String
    /** accent "#RRGGBB", dark. */
    fun theme(): JSONObject
    /** Событие state (см. PROTOCOL.md, раздел 4). */
    fun state(): JSONObject
    /** Команда пульта; false — неизвестная команда. */
    fun command(k: String, j: JSONObject): Boolean
    /** Файл страницы пульта: "" — главная, иначе имя файла; null — нет такого. */
    fun asset(name: String): Pair<String, ByteArray>?
    /** Список подключённых телефонов (JSON-строка) — хранит платформа. */
    fun loadPaired(): String?
    fun savePaired(s: String)
    fun log(s: String) {}
}

/** Подключённый телефон. В настройках хранится только хэш токена. */
class Paired(val hash: String, val name: String, val client: String, var last: Long) {
    fun json() = JSONObject().put("hash", hash).put("name", name).put("client", client).put("last", last)
    companion object { fun of(j: JSONObject) = Paired(j.getString("hash"), j.optString("name"), j.optString("client"), j.optLong("last")) }
}

/**
 * Приём команд с телефона в домашней сети (протокол v1, docs/PROTOCOL.md в репозитории пульта).
 * HTTP: страница пульта, пара по одноразовому коду, поток событий (SSE), команды. UDP: поиск плеера.
 */
class RemoteServer(private val host: RemoteHost) {
    companion object {
        const val PORT = 47651
        const val PROTO = 1
        const val MAX_PHONES = 8
        private const val CODE_ABC = "23456789ABCDEFGHJKMNPQRSTUVWXYZ"
        private const val CODE_TTL = 5 * 60_000L

        /** Только домашняя сеть: частные адреса IPv4, link-local, ULA IPv6, сам плеер. */
        fun isHome(a: InetAddress): Boolean {
            if (a.isLoopbackAddress || a.isSiteLocalAddress || a.isLinkLocalAddress) return true
            if (a is Inet6Address) { val b = a.address; if (b[0].toInt() and 0xFE == 0xFC) return true
                // IPv4 внутри IPv6 (::ffff:192.168.x.x)
                if (b.take(10).all { it == 0.toByte() } && b[10] == 0xFF.toByte() && b[11] == 0xFF.toByte()) return isHome(InetAddress.getByAddress(b.copyOfRange(12, 16))) }
            return false
        }

        fun sha(s: String): String = MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    private val rnd = SecureRandom()
    @Volatile private var tcp: ServerSocket? = null
    @Volatile private var udp: DatagramSocket? = null
    @Volatile private var running = false
    val port: Int get() = tcp?.localPort ?: PORT
    val isRunning: Boolean get() = running

    private val paired = CopyOnWriteArrayList<Paired>()
    @Volatile private var code: String? = null
    @Volatile private var codeUntil = 0L
    private val wrong = ConcurrentHashMap<String, MutableList<Long>>()

    /** Открытые потоки событий: хэш токена → выход. */
    private class Sink(val hash: String, val out: OutputStream, val sock: Socket)
    private val sinks = CopyOnWriteArrayList<Sink>()

    /** Меняется при подключении и отключении телефонов — для экрана настроек. */
    @Volatile var version = 0; private set
    var onChange: (() -> Unit)? = null

    val phones: List<Paired> get() = paired.toList()
    fun online(p: Paired) = sinks.any { it.hash == p.hash }

    fun start(): Boolean {
        if (running) return true
        load()
        val s = (PORT..PORT + 9).firstNotNullOfOrNull { p -> runCatching { ServerSocket().apply { reuseAddress = true; bind(InetSocketAddress(p), 16) } }.getOrNull() }
            ?: return false.also { host.log("remote: no free port") }
        tcp = s; running = true
        host.log("remote: listening on ${s.localPort}")
        thread(name = "remote-http", isDaemon = true) {
            while (running) { val c = runCatching { s.accept() }.getOrNull() ?: break; thread(name = "remote-conn", isDaemon = true) { runCatching { serve(c) }; } }
        }
        thread(name = "remote-udp", isDaemon = true) { discovery() }
        thread(name = "remote-tick", isDaemon = true) { tick() }
        return true
    }

    fun stop() {
        if (!running) return
        running = false
        for (k in sinks) send(k, "bye", JSONObject().put("reason", "off"))
        for (k in sinks) runCatching { k.sock.close() }
        sinks.clear()
        runCatching { tcp?.close() }; runCatching { udp?.close() }
        tcp = null; udp = null; code = null
        changed()
    }

    /** Новый одноразовый код пары для QR-кода; прежний больше не действует. */
    fun newCode(): String {
        val c = (1..8).map { CODE_ABC[rnd.nextInt(CODE_ABC.length)] }.joinToString("")
        code = c; codeUntil = System.currentTimeMillis() + CODE_TTL
        return c
    }

    /** Адрес для QR-кода, либо null, если нет домашней сети. */
    fun pairUrl(c: String): String? = localIp()?.let { "http://${it.hostAddress}:$port/?pair=$c" }
    fun address(): String? = localIp()?.let { "${it.hostAddress}:$port" }

    fun remove(p: Paired) {
        paired.removeAll { it.hash == p.hash }; save()
        for (k in sinks.filter { it.hash == p.hash }) { send(k, "bye", JSONObject().put("reason", "removed")); runCatching { k.sock.close() }; sinks.remove(k) }
        changed()
    }

    private fun changed() { version++; onChange?.invoke() }

    private fun load() {
        paired.clear()
        runCatching { val a = JSONArray(host.loadPaired() ?: "[]"); for (i in 0 until a.length()) paired += Paired.of(a.getJSONObject(i)) }
    }
    private fun save() = host.savePaired(JSONArray().apply { paired.forEach { put(it.json()) } }.toString())

    // ---------------- HTTP ----------------

    private fun line(i: InputStream): String? {
        val sb = StringBuilder()
        while (sb.length < 8192) { val c = i.read(); if (c < 0) return if (sb.isEmpty()) null else sb.toString(); if (c == '\n'.code) break; if (c != '\r'.code) sb.append(c.toChar()) }
        return sb.toString()
    }

    private fun serve(c: Socket) {
        val from = c.inetAddress
        if (!isHome(from)) { c.close(); return }
        c.soTimeout = 15_000; c.tcpNoDelay = true
        val i = BufferedInputStream(c.getInputStream())
        val o = c.getOutputStream()
        val req = line(i)?.split(' ') ?: return c.close()
        if (req.size < 2) return c.close()
        val h = HashMap<String, String>()
        while (h.size < 64) { val l = line(i) ?: break; if (l.isEmpty()) break; h[l.substringBefore(':').trim().lowercase()] = l.substringAfter(':').trim() }
        val method = req[0]
        val target = req[1]
        val path = target.substringBefore('?')
        val query = target.substringAfter('?', "").split('&').filter { '=' in it }.associate { it.substringBefore('=') to java.net.URLDecoder.decode(it.substringAfter('='), "UTF-8") }
        val body = if (method == "POST") {
            val len = h["content-length"]?.toIntOrNull() ?: 0
            if (len !in 0..64 * 1024) return reply(o, c, 413, "{}")
            ByteArray(len).also { b -> var got = 0; while (got < len) { val n = i.read(b, got, len - got); if (n < 0) break; got += n } }.toString(Charsets.UTF_8)
        } else ""
        val token = h["authorization"]?.removePrefix("Bearer ")?.trim() ?: query["token"]
        val me = token?.let { t -> sha(t).let { hs -> paired.firstOrNull { it.hash == hs } } }

        when {
            method == "GET" && (path == "/" || path.startsWith("/r/")) -> {
                val a = host.asset(if (path == "/") "" else path.removePrefix("/r/")) ?: return reply(o, c, 404, "{}")
                return raw(o, c, 200, a.first, a.second, cache = path != "/")
            }
            method == "POST" && path == "/api/pair" -> return pair(o, c, from, body)
            me == null && path.startsWith("/api/") -> return reply(o, c, 401, """{"error":"token"}""")
            me == null -> return reply(o, c, 404, "{}")
        }
        me!!.last = System.currentTimeMillis()
        when {
            method == "GET" && path == "/api/events" -> events(o, c, me)
            method == "GET" && path == "/api/state" -> reply(o, c, 200, host.state().toString())
            method == "POST" && path == "/api/cmd" -> {
                val j = runCatching { JSONObject(body) }.getOrNull() ?: return reply(o, c, 400, """{"error":"json"}""")
                val k = j.optString("k")
                reply(o, c, if (k.isNotEmpty() && host.command(k, j)) 204 else 400, if (k.isEmpty()) """{"error":"k"}""" else "")
            }
            else -> reply(o, c, 404, "{}")
        }
    }

    private fun pair(o: OutputStream, c: Socket, from: InetAddress, body: String) {
        val ip = from.hostAddress ?: ""
        val now = System.currentTimeMillis()
        val w = wrong.getOrPut(ip) { mutableListOf() }.apply { removeAll { it < now - 60_000 } }
        if (w.size >= 10) return reply(o, c, 429, """{"error":"later"}""")
        val j = runCatching { JSONObject(body) }.getOrNull() ?: return reply(o, c, 400, """{"error":"json"}""")
        val ok = code != null && j.optString("code").uppercase() == code && now < codeUntil
        if (!ok) { w += now; return reply(o, c, 403, """{"error":"code"}""") }
        if (paired.size >= MAX_PHONES) return reply(o, c, 409, """{"error":"full"}""")
        code = null
        val t = ByteArray(32).also { rnd.nextBytes(it) }.let { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }
        val name = j.optString("name").take(40).ifBlank { "Phone" }
        paired += Paired(sha(t), name, j.optString("client").take(10).ifBlank { "web" }, now)
        save(); changed()
        host.log("remote: paired ${j.optString("client")}")
        reply(o, c, 200, JSONObject().put("token", t).put("player", host.player()).toString())
    }

    private fun events(o: OutputStream, c: Socket, me: Paired) {
        c.soTimeout = 0
        o.write("HTTP/1.1 200 OK\r\nContent-Type: text/event-stream; charset=utf-8\r\nCache-Control: no-store\r\nConnection: keep-alive\r\nX-Accel-Buffering: no\r\n\r\n".toByteArray())
        o.flush()
        val k = Sink(me.hash, o, c)
        send(k, "hello", JSONObject().put("v", PROTO).put("player", host.player()).put("lang", host.lang()).put("theme", host.theme()).put("layoutC", false))
        send(k, "state", host.state())
        sinks += k; changed()
        // держим соединение: чтение вернёт -1, когда телефон закроет его
        runCatching { while (running && c.getInputStream().read() >= 0) {} }
        sinks.remove(k); runCatching { c.close() }; changed()
    }

    private fun send(k: Sink, event: String, data: JSONObject): Boolean = runCatching {
        synchronized(k) { k.out.write("event: $event\ndata: $data\n\n".toByteArray()); k.out.flush() }
    }.isSuccess.also { if (!it) { sinks.remove(k); runCatching { k.sock.close() } } }

    private fun broadcast(event: String, data: JSONObject) { for (k in sinks) send(k, event, data) }

    /** Раз в секунду: изменилось состояние, язык или тема — разослать. Раз в 15 с — ping. */
    private fun tick() {
        var st = ""; var lg = ""; var th = ""; var n = 0
        while (running) {
            Thread.sleep(1000)
            if (sinks.isEmpty()) { st = ""; lg = ""; th = ""; continue }
            runCatching {
                val s = host.state(); val ss = s.toString()
                if (ss != st) { st = ss; broadcast("state", s) }
                val l = host.lang(); if (l != lg) { if (lg.isNotEmpty()) broadcast("lang", JSONObject().put("lang", l)); lg = l }
                val t = host.theme(); val ts = t.toString(); if (ts != th) { if (th.isNotEmpty()) broadcast("theme", t); th = ts }
            }
            if (++n % 15 == 0) for (k in sinks) runCatching { synchronized(k) { k.out.write(":ping\n\n".toByteArray()); k.out.flush() } }.onFailure { sinks.remove(k); changed() }
        }
    }

    private fun reply(o: OutputStream, c: Socket, code: Int, json: String) =
        raw(o, c, code, "application/json; charset=utf-8", json.toByteArray(), cache = false)

    private fun raw(o: OutputStream, c: Socket, code: Int, type: String, b: ByteArray, cache: Boolean) {
        val text = when (code) { 200 -> "OK"; 204 -> "No Content"; 400 -> "Bad Request"; 401 -> "Unauthorized"; 403 -> "Forbidden"; 404 -> "Not Found"; 409 -> "Conflict"; 413 -> "Too Large"; 429 -> "Too Many Requests"; else -> "Error" }
        runCatching {
            o.write(("HTTP/1.1 $code $text\r\nContent-Type: $type\r\n" + (if (code == 204) "" else "Content-Length: ${b.size}\r\n") +
                "Cache-Control: ${if (cache) "no-cache" else "no-store"}\r\nConnection: close\r\n\r\n").toByteArray())
            if (code != 204) o.write(b)
            o.flush()
        }
        runCatching { c.close() }
    }

    // ---------------- UDP: поиск плеера ----------------

    private fun discovery() {
        val pt = port  // внутри apply «port» — порт самого сокета (-1)
        val u = runCatching { DatagramSocket(null).apply { reuseAddress = true; broadcast = true; bind(InetSocketAddress(pt)) } }
            .onFailure { host.log("remote: udp busy: $it") }.getOrNull() ?: return
        udp = u
        val buf = ByteArray(256)
        while (running) {
            val p = DatagramPacket(buf, buf.size)
            runCatching { u.receive(p) }.getOrNull() ?: break
            if (!isHome(p.address)) continue
            if (String(p.data, 0, p.length).trim() != "EPISODE-IPTV?1") continue
            val a = host.player().put("port", port).put("v", PROTO).toString().toByteArray()
            runCatching { u.send(DatagramPacket(a, a.size, p.address, p.port)) }
        }
    }

    private fun localIp(): InetAddress? = runCatching {
        NetworkInterface.getNetworkInterfaces().toList().filter { it.isUp && !it.isLoopback && !it.isPointToPoint && !it.isVirtual }
            .sortedBy { if (it.name.startsWith("eth") || it.name.startsWith("en")) 0 else if (it.name.startsWith("wlan") || it.name.startsWith("wl")) 1 else 2 }
            .flatMap { it.inetAddresses.toList() }.firstOrNull { it is Inet4Address && it.isSiteLocalAddress }
    }.getOrNull()
}
