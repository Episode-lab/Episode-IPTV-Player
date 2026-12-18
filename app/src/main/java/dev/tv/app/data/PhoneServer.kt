// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.data

import java.io.BufferedInputStream
import java.io.InputStream
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.security.SecureRandom
import kotlin.concurrent.thread

/**
 * Маленькая веб-страница для телефона. Живёт, только пока открыт экран с QR-кодом,
 * и отвечает только по адресу со случайным кодом.
 */
class PhoneServer(
    private val page: () -> String,
    private val onLink: (String) -> Unit,
    private val onFile: (name: String, bytes: ByteArray) -> Unit,
) {
    private val code = SecureRandom().let { r -> (1..6).map { "abcdefghjkmnpqrstuvwxyz23456789"[r.nextInt(31)] }.joinToString("") }
    private var socket: ServerSocket? = null

    /** Запускает сервер и возвращает адрес для телефона, либо null, если нет сети. */
    fun start(): String? {
        val ip = localIp() ?: return null
        val s = runCatching { ServerSocket(8899, 8, ip) }.getOrElse { ServerSocket(0, 8, ip) }
        socket = s
        thread(name = "phone", isDaemon = true) {
            while (!s.isClosed) { val c = runCatching { s.accept() }.getOrNull() ?: break; thread(isDaemon = true) { runCatching { c.use { serve(it) } } } }
        }
        return "http://${ip.hostAddress}:${s.localPort}/$code"
    }

    fun stop() { runCatching { socket?.close() }; socket = null }

    private fun line(i: InputStream): String {
        val sb = StringBuilder()
        while (sb.length < 8192) { val c = i.read(); if (c < 0 || c == '\n'.code) break; if (c != '\r'.code) sb.append(c.toChar()) }
        return sb.toString()
    }

    private fun serve(c: Socket) {
        c.soTimeout = 30_000
        val i = BufferedInputStream(c.getInputStream())
        val req = line(i).split(' ')
        if (req.size < 2) return
        val h = HashMap<String, String>()
        while (h.size < 100) { val l = line(i); if (l.isEmpty()) break; h[l.substringBefore(':').lowercase()] = l.substringAfter(':').trim() }
        val path = req[1].substringBefore('?').trimEnd('/')
        fun reply(status: String, body: String) {
            val b = body.toByteArray()
            c.getOutputStream().apply {
                write("HTTP/1.1 $status\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: ${b.size}\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n".toByteArray())
                write(b); flush()
            }
        }
        if (!path.startsWith("/$code")) return reply("404 Not Found", "404")
        if (req[0] == "GET") return reply("200 OK", page())
        val len = h["content-length"]?.toIntOrNull() ?: return reply("411 Length Required", "")
        if (len !in 1..80 * 1024 * 1024) return reply("413 Too Large", "")
        val body = ByteArray(len); var got = 0
        while (got < len) { val n = i.read(body, got, len - got); if (n < 0) return; got += n }
        when (path) {
            "/$code/link" -> { onLink(String(body).trim()); reply("200 OK", "ok") }
            "/$code/file" -> { onFile(runCatching { URLDecoder.decode(h["x-name"] ?: "", "UTF-8") }.getOrDefault(""), body); reply("200 OK", "ok") }
            else -> reply("404 Not Found", "404")
        }
    }

    private fun localIp(): InetAddress? = runCatching {
        NetworkInterface.getNetworkInterfaces().toList().filter { it.isUp && !it.isLoopback && !it.isPointToPoint }
            .sortedBy { if (it.name.startsWith("eth")) 0 else if (it.name.startsWith("wlan")) 1 else 2 }
            .flatMap { it.inetAddresses.toList() }.firstOrNull { it is Inet4Address && it.isSiteLocalAddress }
    }.getOrNull()
}
