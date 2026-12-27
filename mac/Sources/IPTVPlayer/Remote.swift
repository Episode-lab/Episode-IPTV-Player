// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import AppKit
import CryptoKit
import Darwin
import Security
import SystemConfiguration

/// Что плеер даёт серверу пульта. Вызывается из потоков сервера, поэтому только потокобезопасные данные.
protocol RemoteHost: AnyObject {
    /// id, name, version, platform.
    func player() -> [String: Any]
    func lang() -> String
    /// accent "#RRGGBB", dark.
    func theme() -> [String: Any]
    /// Событие state (как в Android и в версии для Windows и Linux).
    func state() -> [String: Any]
    /// Команда пульта; false — неизвестная команда.
    func command(_ k: String, _ j: [String: Any]) -> Bool
    /// Список подключённых телефонов (JSON-строка) — хранит платформа.
    func loadPaired() -> String?
    func savePaired(_ s: String)
    /// Телефон подключился или отключился — для экрана настроек.
    func changed()
}

/// Подключённый телефон. В настройках хранится только хэш токена.
struct Paired: Codable, Identifiable {
    let hash: String
    let name: String
    let client: String
    /// Последняя связь, мс от 1970 (как в Android).
    var last: Int64
    var id: String { hash }
}

/// Приём команд с телефона в домашней сети (протокол v1, как в Android и в версии для Windows и Linux).
/// HTTP: страница пульта, пара по одноразовому коду, поток событий (SSE), команды. UDP: поиск плеера.
final class RemoteServer {
    static let firstPort: UInt16 = 47651
    static let proto = 1
    static let maxPhones = 8
    private static let abc = Array("23456789ABCDEFGHJKMNPQRSTUVWXYZ")
    private static let codeTTL: TimeInterval = 5 * 60

    private weak var host: RemoteHost?
    private let lock = NSLock()
    private var tcp: Int32 = -1
    private var udp: Int32 = -1
    private var _running = false
    private(set) var port: UInt16 = RemoteServer.firstPort
    var isRunning: Bool { lock.lock(); defer { lock.unlock() }; return _running }

    private var paired: [Paired] = []
    private var code: String?
    private var codeUntil = Date.distantPast
    private var wrong: [String: [Date]] = [:]

    /// Открытый поток событий: пишет один поток за раз; dead — сокет уже закрыт владельцем.
    private final class Sink {
        let hash: String
        let fd: Int32
        let lock = NSLock()
        var dead = false
        init(hash: String, fd: Int32) { self.hash = hash; self.fd = fd }
    }
    private var sinks: [Sink] = []

    init(host: RemoteHost) { self.host = host }

    var phones: [Paired] { lock.lock(); defer { lock.unlock() }; return paired }
    func online(_ p: Paired) -> Bool { lock.lock(); defer { lock.unlock() }; return sinks.contains { $0.hash == p.hash } }

    @discardableResult
    func start() -> Bool {
        if isRunning { return true }
        load()
        var s: Int32 = -1
        for p in Self.firstPort...(Self.firstPort + 9) {
            let fd = socket(AF_INET, SOCK_STREAM, 0)
            guard fd >= 0 else { continue }
            var one: Int32 = 1
            setsockopt(fd, SOL_SOCKET, SO_REUSEADDR, &one, socklen_t(MemoryLayout<Int32>.size))
            var a = sockaddr_in()
            a.sin_len = UInt8(MemoryLayout<sockaddr_in>.size)
            a.sin_family = sa_family_t(AF_INET)
            a.sin_port = p.bigEndian
            a.sin_addr.s_addr = INADDR_ANY
            let ok = withUnsafePointer(to: &a) { $0.withMemoryRebound(to: sockaddr.self, capacity: 1) { bind(fd, $0, socklen_t(MemoryLayout<sockaddr_in>.size)) } } == 0
            if ok && listen(fd, 16) == 0 { s = fd; port = p; break }
            close(fd)
        }
        guard s >= 0 else { NSLog("remote: no free port"); return false }
        lock.lock(); tcp = s; _running = true; lock.unlock()
        NSLog("remote: listening on %d", Int(port))
        thread("remote-http") { [weak self] in self?.acceptLoop(s) }
        thread("remote-udp") { [weak self] in self?.discovery() }
        thread("remote-tick") { [weak self] in self?.tick() }
        return true
    }

    func stop() {
        lock.lock()
        guard _running else { lock.unlock(); return }
        _running = false
        let list = sinks
        sinks.removeAll()
        code = nil
        lock.unlock()
        for k in list { send(k, "bye", ["reason": "off"]); hangUp(k) }
        // сокеты приёма закрывают свои потоки: они проверяют running раз в полсекунды
        changed()
    }

    /// Новый одноразовый код пары для QR-кода; прежний больше не действует.
    func newCode() -> String {
        var b = [UInt8](repeating: 0, count: 8)
        _ = SecRandomCopyBytes(kSecRandomDefault, b.count, &b)
        let c = String(b.map { Self.abc[Int($0) % Self.abc.count] })
        lock.lock(); code = c; codeUntil = Date().addingTimeInterval(Self.codeTTL); lock.unlock()
        return c
    }

    /// Демо-режим: текущий код пары для проверки без экрана.
    var currentCode: String? { lock.lock(); defer { lock.unlock() }; return code }

    /// Адрес для QR-кода, либо nil, если нет домашней сети.
    func pairURL(_ c: String) -> String? { address().map { "http://\($0)/?pair=\(c)" } }
    func address() -> String? { Self.localIP().map { "\($0):\(port)" } }

    func remove(_ p: Paired) {
        lock.lock()
        paired.removeAll { $0.hash == p.hash }
        let gone = sinks.filter { $0.hash == p.hash }
        sinks.removeAll { $0.hash == p.hash }
        lock.unlock()
        save()
        for k in gone { send(k, "bye", ["reason": "removed"]); hangUp(k) }
        changed()
    }

    private func changed() { host?.changed() }

    private func load() {
        let list = (host?.loadPaired()?.data(using: .utf8)).flatMap { try? JSONDecoder().decode([Paired].self, from: $0) } ?? []
        lock.lock(); paired = list; lock.unlock()
    }

    private func save() {
        let list = phones
        if let d = try? JSONEncoder().encode(list) { host?.savePaired(String(decoding: d, as: UTF8.self)) }
    }

    private func thread(_ name: String, _ f: @escaping () -> Void) {
        let t = Thread(block: f)
        t.name = name
        t.start()
    }

    // MARK: - HTTP

    private func acceptLoop(_ s: Int32) {
        while isRunning {
            var p = pollfd(fd: s, events: Int16(POLLIN), revents: 0)
            let n = poll(&p, 1, 500)
            if n <= 0 { continue }
            var a = sockaddr_in()
            var len = socklen_t(MemoryLayout<sockaddr_in>.size)
            let c = withUnsafeMutablePointer(to: &a) { $0.withMemoryRebound(to: sockaddr.self, capacity: 1) { accept(s, $0, &len) } }
            if c < 0 { continue }
            let from = a.sin_addr
            thread("remote-conn") { [weak self] in
                guard let self else { close(c); return }
                self.serve(c, from)
            }
        }
        close(s)
    }

    /// Чтение запроса по байту из своего буфера.
    private final class Reader {
        let fd: Int32
        private var buf = [UInt8](repeating: 0, count: 4096)
        private var pos = 0, end = 0
        init(_ fd: Int32) { self.fd = fd }

        func byte() -> Int {
            if pos == end {
                let n = buf.withUnsafeMutableBytes { read(fd, $0.baseAddress, 4096) }
                if n <= 0 { return -1 }
                pos = 0; end = n
            }
            pos += 1
            return Int(buf[pos - 1])
        }

        func line() -> String? {
            var b: [UInt8] = []
            while b.count < 8192 {
                let c = byte()
                if c < 0 { return b.isEmpty ? nil : String(decoding: b, as: UTF8.self) }
                if c == 10 { break }
                if c != 13 { b.append(UInt8(c)) }
            }
            return String(decoding: b, as: UTF8.self)
        }

        func bytes(_ n: Int) -> [UInt8] {
            var out: [UInt8] = []
            out.reserveCapacity(n)
            while out.count < n { let c = byte(); if c < 0 { break }; out.append(UInt8(c)) }
            return out
        }
    }

    private func serve(_ c: Int32, _ from: in_addr) {
        let ip = UInt32(bigEndian: from.s_addr)
        guard Self.isHome(ip) else { close(c); return }
        var one: Int32 = 1
        setsockopt(c, SOL_SOCKET, SO_NOSIGPIPE, &one, socklen_t(MemoryLayout<Int32>.size))
        setsockopt(c, IPPROTO_TCP, TCP_NODELAY, &one, socklen_t(MemoryLayout<Int32>.size))
        timeout(c, SO_RCVTIMEO, 15)
        timeout(c, SO_SNDTIMEO, 15)
        let i = Reader(c)
        guard let req = i.line()?.split(separator: " ").map(String.init), req.count >= 2 else { close(c); return }
        var h: [String: String] = [:]
        while h.count < 64, let l = i.line(), !l.isEmpty {
            let k = l.split(separator: ":", maxSplits: 1, omittingEmptySubsequences: false).map(String.init)
            h[k[0].trimmingCharacters(in: .whitespaces).lowercased()] = k.count > 1 ? k[1].trimmingCharacters(in: .whitespaces) : ""
        }
        let method = req[0], target = req[1]
        let path = String(target.split(separator: "?", maxSplits: 1, omittingEmptySubsequences: false)[0])
        var query: [String: String] = [:]
        if let q = target.firstIndex(of: "?") {
            for part in target[target.index(after: q)...].split(separator: "&") {
                guard let e = part.firstIndex(of: "=") else { continue }
                let v = part[part.index(after: e)...].replacingOccurrences(of: "+", with: " ")
                query[String(part[..<e])] = v.removingPercentEncoding ?? v
            }
        }
        var body = ""
        if method == "POST" {
            let len = Int(h["content-length"] ?? "") ?? 0
            guard (0...64 * 1024).contains(len) else { return reply(c, 413, "{}") }
            body = String(decoding: i.bytes(len), as: UTF8.self)
        }
        let auth = h["authorization"].map { ($0.hasPrefix("Bearer ") ? String($0.dropFirst(7)) : $0).trimmingCharacters(in: .whitespaces) }
        let token = auth ?? query["token"]
        let me: Paired? = token.flatMap { (t: String) -> Paired? in let hs = Self.sha(t); lock.lock(); defer { lock.unlock() }; return paired.first { $0.hash == hs } }

        if method == "GET" && (path == "/" || path.hasPrefix("/r/")) {
            guard let a = Self.asset(path == "/" ? "" : String(path.dropFirst(3))) else { return reply(c, 404, "{}") }
            return raw(c, 200, a.type, a.data, cache: path != "/")
        }
        if method == "POST" && path == "/api/pair" { return pair(c, ip, body) }
        guard let me else { return reply(c, path.hasPrefix("/api/") ? 401 : 404, path.hasPrefix("/api/") ? #"{"error":"token"}"# : "{}") }
        touch(me.hash)
        switch (method, path) {
        case ("GET", "/api/events"): events(c, me)
        case ("GET", "/api/state"): reply(c, 200, Self.json(host?.state() ?? [:]))
        case ("POST", "/api/cmd"):
            guard let j = Self.object(body) else { return reply(c, 400, #"{"error":"json"}"#) }
            let k = j["k"] as? String ?? ""
            let ok = !k.isEmpty && (host?.command(k, j) ?? false)
            reply(c, ok ? 204 : 400, k.isEmpty ? #"{"error":"k"}"# : "")
        default: reply(c, 404, "{}")
        }
    }

    private func touch(_ hash: String) {
        lock.lock()
        if let i = paired.firstIndex(where: { $0.hash == hash }) { paired[i].last = Int64(Date().timeIntervalSince1970 * 1000) }
        lock.unlock()
    }

    private func pair(_ c: Int32, _ ip: UInt32, _ body: String) {
        let key = String(ip)
        let now = Date()
        lock.lock()
        var w = (wrong[key] ?? []).filter { $0 > now.addingTimeInterval(-60) }
        wrong[key] = w
        lock.unlock()
        if w.count >= 10 { return reply(c, 429, #"{"error":"later"}"#) }
        guard let j = Self.object(body) else { return reply(c, 400, #"{"error":"json"}"#) }
        let got = (j["code"] as? String ?? "").uppercased()
        lock.lock()
        let ok = code != nil && got == code && now < codeUntil
        if !ok { w.append(now); wrong[key] = w; lock.unlock(); return reply(c, 403, #"{"error":"code"}"#) }
        if paired.count >= Self.maxPhones { lock.unlock(); return reply(c, 409, #"{"error":"full"}"#) }
        code = nil
        var b = [UInt8](repeating: 0, count: 32)
        _ = SecRandomCopyBytes(kSecRandomDefault, b.count, &b)
        let t = Data(b).base64EncodedString().replacingOccurrences(of: "+", with: "-").replacingOccurrences(of: "/", with: "_").replacingOccurrences(of: "=", with: "")
        let name = String((j["name"] as? String ?? "").prefix(40)).trimmingCharacters(in: .whitespaces)
        let client = String((j["client"] as? String ?? "").prefix(10)).trimmingCharacters(in: .whitespaces)
        paired.append(Paired(hash: Self.sha(t), name: name.isEmpty ? "Phone" : name, client: client.isEmpty ? "web" : client,
                             last: Int64(now.timeIntervalSince1970 * 1000)))
        lock.unlock()
        save(); changed()
        NSLog("remote: paired %@", client)
        reply(c, 200, Self.json(["token": t, "player": host?.player() ?? [:]]))
    }

    private func events(_ c: Int32, _ me: Paired) {
        timeout(c, SO_RCVTIMEO, 0)
        timeout(c, SO_SNDTIMEO, 5)
        let head = "HTTP/1.1 200 OK\r\nContent-Type: text/event-stream; charset=utf-8\r\nCache-Control: no-store\r\nConnection: keep-alive\r\nX-Accel-Buffering: no\r\n\r\n"
        guard write(c, Array(head.utf8)) else { close(c); return }
        let k = Sink(hash: me.hash, fd: c)
        let host = host
        send(k, "hello", ["v": Self.proto, "player": host?.player() ?? [:], "lang": host?.lang() ?? "en",
                          "theme": host?.theme() ?? [:], "layoutC": false])
        send(k, "state", host?.state() ?? [:])
        lock.lock()
        let on = _running
        if on { sinks.append(k) }
        lock.unlock()
        if on {
            changed()
            // держим соединение: чтение вернёт 0, когда телефон закроет его
            var b = [UInt8](repeating: 0, count: 256)
            while isRunning, (b.withUnsafeMutableBytes { read(c, $0.baseAddress, 256) }) > 0 {}
        }
        lock.lock(); sinks.removeAll { $0 === k }; lock.unlock()
        k.lock.lock(); k.dead = true; close(c); k.lock.unlock()
        changed()
    }

    /// Разорвать поток событий; сокет закроет его поток.
    private func hangUp(_ k: Sink) {
        k.lock.lock()
        if !k.dead { shutdown(k.fd, SHUT_RDWR) }
        k.lock.unlock()
    }

    @discardableResult
    private func send(_ k: Sink, _ event: String, _ data: [String: Any]) -> Bool {
        out(k, "event: \(event)\ndata: \(Self.json(data))\n\n")
    }

    private func out(_ k: Sink, _ s: String) -> Bool {
        k.lock.lock()
        let ok = !k.dead && write(k.fd, Array(s.utf8))
        k.lock.unlock()
        if !ok {
            lock.lock(); sinks.removeAll { $0 === k }; lock.unlock()
            hangUp(k)
        }
        return ok
    }

    private func broadcast(_ event: String, _ data: [String: Any]) {
        lock.lock(); let list = sinks; lock.unlock()
        for k in list { send(k, event, data) }
    }

    /// Раз в секунду: изменилось состояние, язык или тема — разослать. Раз в 15 с — ping.
    private func tick() {
        var st = "", lg = "", th = "", n = 0
        while isRunning {
            Thread.sleep(forTimeInterval: 1)
            lock.lock(); let list = sinks; lock.unlock()
            if list.isEmpty { st = ""; lg = ""; th = ""; continue }
            guard let host else { continue }
            let s = host.state(), ss = Self.json(s)
            if ss != st { st = ss; broadcast("state", s) }
            let l = host.lang()
            if l != lg { if !lg.isEmpty { broadcast("lang", ["lang": l]) }; lg = l }
            let t = host.theme(), ts = Self.json(t)
            if ts != th { if !th.isEmpty { broadcast("theme", t) }; th = ts }
            n += 1
            if n % 15 == 0 { for k in list where !out(k, ":ping\n\n") { changed() } }
        }
    }

    private func reply(_ c: Int32, _ code: Int, _ json: String) {
        raw(c, code, "application/json; charset=utf-8", Data(json.utf8), cache: false)
    }

    private func raw(_ c: Int32, _ code: Int, _ type: String, _ b: Data, cache: Bool) {
        let text = [200: "OK", 204: "No Content", 400: "Bad Request", 401: "Unauthorized", 403: "Forbidden", 404: "Not Found",
                    409: "Conflict", 413: "Too Large", 429: "Too Many Requests"][code] ?? "Error"
        let head = "HTTP/1.1 \(code) \(text)\r\nContent-Type: \(type)\r\n" + (code == 204 ? "" : "Content-Length: \(b.count)\r\n")
            + "Cache-Control: \(cache ? "no-cache" : "no-store")\r\nConnection: close\r\n\r\n"
        if write(c, Array(head.utf8)), code != 204 { _ = write(c, [UInt8](b)) }
        close(c)
    }

    private func write(_ fd: Int32, _ b: [UInt8]) -> Bool {
        var done = 0
        while done < b.count {
            let n = b.withUnsafeBytes { Darwin.write(fd, $0.baseAddress! + done, b.count - done) }
            if n <= 0 { return false }
            done += n
        }
        return true
    }

    private func timeout(_ fd: Int32, _ opt: Int32, _ sec: Int) {
        var t = timeval(tv_sec: sec, tv_usec: 0)
        setsockopt(fd, SOL_SOCKET, opt, &t, socklen_t(MemoryLayout<timeval>.size))
    }

    // MARK: - UDP: поиск плеера

    private func discovery() {
        let u = socket(AF_INET, SOCK_DGRAM, 0)
        guard u >= 0 else { return }
        var one: Int32 = 1
        setsockopt(u, SOL_SOCKET, SO_REUSEADDR, &one, socklen_t(MemoryLayout<Int32>.size))
        setsockopt(u, SOL_SOCKET, SO_BROADCAST, &one, socklen_t(MemoryLayout<Int32>.size))
        var a = sockaddr_in()
        a.sin_len = UInt8(MemoryLayout<sockaddr_in>.size)
        a.sin_family = sa_family_t(AF_INET)
        a.sin_port = port.bigEndian
        a.sin_addr.s_addr = INADDR_ANY
        guard (withUnsafePointer(to: &a) { $0.withMemoryRebound(to: sockaddr.self, capacity: 1) { bind(u, $0, socklen_t(MemoryLayout<sockaddr_in>.size)) } }) == 0 else {
            NSLog("remote: udp busy")
            close(u)
            return
        }
        var buf = [UInt8](repeating: 0, count: 256)
        while isRunning {
            var p = pollfd(fd: u, events: Int16(POLLIN), revents: 0)
            if poll(&p, 1, 500) <= 0 { continue }
            var from = sockaddr_in()
            var len = socklen_t(MemoryLayout<sockaddr_in>.size)
            let n = buf.withUnsafeMutableBytes { b in
                withUnsafeMutablePointer(to: &from) { $0.withMemoryRebound(to: sockaddr.self, capacity: 1) { recvfrom(u, b.baseAddress, 256, 0, $0, &len) } }
            }
            guard n > 0, Self.isHome(UInt32(bigEndian: from.sin_addr.s_addr)) else { continue }
            guard String(decoding: buf[0..<n], as: UTF8.self).trimmingCharacters(in: .whitespacesAndNewlines) == "EPISODE-IPTV?1" else { continue }
            var info = host?.player() ?? [:]
            info["port"] = Int(port)
            info["v"] = Self.proto
            let r = Array(Self.json(info).utf8)
            _ = r.withUnsafeBytes { b in
                withUnsafePointer(to: &from) { $0.withMemoryRebound(to: sockaddr.self, capacity: 1) { sendto(u, b.baseAddress, r.count, 0, $0, len) } }
            }
        }
        close(u)
    }

    // MARK: - Общее

    /// Только домашняя сеть: частные адреса IPv4, link-local, сам плеер.
    static func isHome(_ ip: UInt32) -> Bool {
        let a = ip >> 24, b = (ip >> 16) & 0xFF
        return a == 127 || a == 10 || (a == 172 && (16...31).contains(b)) || (a == 192 && b == 168) || (a == 169 && b == 254)
    }

    static func sha(_ s: String) -> String { SHA256.hash(data: Data(s.utf8)).map { String(format: "%02x", $0) }.joined() }

    static func json(_ o: [String: Any]) -> String {
        (try? JSONSerialization.data(withJSONObject: o, options: [.sortedKeys, .withoutEscapingSlashes])).map { String(decoding: $0, as: UTF8.self) } ?? "{}"
    }

    static func object(_ s: String) -> [String: Any]? {
        (try? JSONSerialization.jsonObject(with: Data(s.utf8))) as? [String: Any]
    }

    /// Файл страницы пульта из Resources/remote (копия app/src/main/resources/remote при сборке): "" — главная.
    static func asset(_ name: String) -> (type: String, data: Data)? {
        let file = name.isEmpty ? "index.html" : name
        if file.contains("..") || file.contains("/") || file.contains("\\") { return nil }
        let types = ["html": "text/html; charset=utf-8", "js": "text/javascript; charset=utf-8", "css": "text/css; charset=utf-8",
                     "svg": "image/svg+xml", "png": "image/png", "json": "application/json; charset=utf-8", "webmanifest": "application/manifest+json"]
        guard let type = types[(file as NSString).pathExtension],
              let dir = Bundle.main.resourceURL?.appendingPathComponent("remote"),
              let d = try? Data(contentsOf: dir.appendingPathComponent(file)) else { return nil }
        return (type, d)
    }

    /// Адрес Mac в домашней сети: сначала проводная сеть и Wi-Fi (en*), затем остальные.
    static func localIP() -> String? {
        var list: UnsafeMutablePointer<ifaddrs>?
        guard getifaddrs(&list) == 0, let first = list else { return nil }
        defer { freeifaddrs(list) }
        var found: [(rank: Int, ip: String)] = []
        for p in sequence(first: first, next: { $0.pointee.ifa_next }) {
            let f = Int32(p.pointee.ifa_flags)
            guard f & IFF_UP != 0, f & IFF_LOOPBACK == 0, f & IFF_POINTOPOINT == 0,
                  let sa = p.pointee.ifa_addr, sa.pointee.sa_family == sa_family_t(AF_INET) else { continue }
            let ip = sa.withMemoryRebound(to: sockaddr_in.self, capacity: 1) { UInt32(bigEndian: $0.pointee.sin_addr.s_addr) }
            let a = ip >> 24, b = (ip >> 16) & 0xFF
            guard a == 10 || (a == 172 && (16...31).contains(b)) || (a == 192 && b == 168) else { continue }
            let name = String(cString: p.pointee.ifa_name)
            found.append((name.hasPrefix("en") ? 0 : 2, "\(a).\(b).\((ip >> 8) & 0xFF).\(ip & 0xFF)"))
        }
        return found.sorted { $0.rank < $1.rank }.first?.ip
    }
}

// MARK: - Мост: плеер для сервера

/// Снимок плеера для потоков сервера. Обновляется на главном потоке раз в секунду и после каждой команды.
private final class RemoteSnapshot: RemoteHost {
    let lock = NSLock()
    var playerInfo: [String: Any] = [:]
    var langCode = "en"
    var themeInfo: [String: Any] = [:]
    var stateInfo: [String: Any] = [:]
    var camOK = false
    weak var bridge: Remote?

    private func read<T>(_ f: () -> T) -> T { lock.lock(); defer { lock.unlock() }; return f() }
    func player() -> [String: Any] { read { playerInfo } }
    func lang() -> String { read { langCode } }
    func theme() -> [String: Any] { read { themeInfo } }
    func state() -> [String: Any] { read { stateInfo } }

    static let keys: Set<String> = ["up", "down", "left", "right", "ok", "back", "menu", "play_pause", "rew", "ff"]
    static let acts: Set<String> = ["home", "live", "archive", "guide", "settings", "stop", "ch_up", "ch_down", "last",
                                    "vol_up", "vol_down", "mute", "num", "fav", "camera"]

    func command(_ k: String, _ j: [String: Any]) -> Bool {
        guard Self.keys.contains(k) || Self.acts.contains(k) else { return false }
        // «text» и «play» (раскладка C) в 1.4.0 не принимаются: пульт прячет эти кнопки по ответу 400
        let n = (j["n"] as? NSNumber)?.intValue ?? -1
        if k == "num" && n < 0 { return false }
        if k == "camera" && !read({ camOK }) { return false }
        let long = (j["long"] as? Bool) ?? false
        Task { @MainActor [weak self] in self?.bridge?.run(k, n: n, long: long) }
        return true
    }

    func loadPaired() -> String? { AppPaths.defaults.string(forKey: "remotePaired") }
    func savePaired(_ s: String) { AppPaths.defaults.set(s, forKey: "remotePaired") }
    func changed() { Task { @MainActor [weak self] in self?.bridge?.phonesChanged() } }
}

/// Пульт на телефоне, сторона Mac: сервер + команды плеера + состояние для телефона.
/// Кнопки пульта становятся нажатиями клавиш в окне плеера, как с клавиатуры.
@MainActor
final class Remote: ObservableObject {
    /// Номер раздела «Пульт на телефоне» в настройках (после «Обновлений», перед «Камерами»).
    static let section = 7

    @Published private(set) var on: Bool
    @Published private(set) var running = false
    /// Меняется при подключении и отключении телефонов — для экрана настроек.
    @Published private(set) var version = 0
    /// Открыть QR-код сразу при входе в раздел (кнопка «Подключить пульт»).
    var qrNow = false

    private let snap = RemoteSnapshot()
    private(set) lazy var server = RemoteServer(host: snap)
    private weak var app: AppState?
    private var timer: Timer?
    /// Постоянный id плеера: пульт по нему узнаёт плеер после смены адреса.
    private let id: String
    private let name: String

    init() {
        let d = AppPaths.defaults
        on = d.bool(forKey: "remoteOn")
        if let s = d.string(forKey: "remoteId") { id = s } else { id = UUID().uuidString.lowercased(); d.set(id, forKey: "remoteId") }
        // демо-режим (снимки экрана): имя задаётся переменной, имя компьютера в снимки не попадает
        let demoName = AppPaths.demo ? ProcessInfo.processInfo.environment["IPTV_REMOTE_NAME"] : nil
        name = demoName ?? (SCDynamicStoreCopyComputerName(nil, nil) as String?).flatMap { $0.isEmpty ? nil : $0 } ?? "Mac"
        snap.bridge = self
    }

    func attach(_ app: AppState) {
        self.app = app
        if on { apply(true) }
    }

    func set(_ v: Bool) {
        on = v
        AppPaths.defaults.set(v, forKey: "remoteOn")
        apply(v)
    }

    private func apply(_ v: Bool) {
        if v {
            refresh()
            running = server.start()
            if running, timer == nil {
                timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { [weak self] _ in
                    guard let me = self else { return }
                    Task { @MainActor in me.refresh() }
                }
            }
        } else {
            server.stop()
            running = false
            timer?.invalidate()
            timer = nil
        }
    }

    func phonesChanged() { version += 1 }

    /// Снимок для потоков сервера.
    func refresh() {
        guard let app else { return }
        let engine = app.engine
        let ch = engine.channel
        let prog = ch != nil ? engine.program : nil
        let screen: String
        switch app.screen {
        case .home: screen = "home"
        case .player: screen = "player"
        case .search: screen = "search"
        case .settings: screen = "settings"
        case .guide(let archive, _): screen = archive ? "archive" : "guide"
        default: screen = "other"
        }
        let camOK = app.cam.ready && app.settings.camOn
        let cam = !camOK ? "none" : app.cam.shown ? "on" : "off"
        let st: [String: Any] = [
            "screen": screen,
            "channel": orNull(ch.map { ["id": $0.id, "num": $0.num, "name": $0.name] }),
            "program": orNull(prog.map { ["title": $0.title, "start": Int64($0.start.timeIntervalSince1970), "stop": Int64($0.stop.timeIntervalSince1970)] }),
            "live": ch == nil || engine.atLive, "paused": engine.paused,
            "fav": ch.map { app.isFavorite($0) } ?? false, "camera": cam]
        let hex = accentHex[min(accentHex.count - 1, max(0, app.settings.accent))] & 0xFFFFFF
        snap.lock.lock()
        snap.playerInfo = ["id": id, "name": name, "version": UpdateCheck.current, "platform": "mac"]
        snap.langCode = Lang.resolved
        snap.themeInfo = ["accent": String(format: "#%06X", hex), "dark": true]
        snap.stateInfo = st
        snap.camOK = camOK
        snap.lock.unlock()
    }

    private func orNull(_ v: [String: Any]?) -> Any { if let v { return v }; return NSNull() }

    /// Команда с телефона (на главном потоке).
    func run(_ k: String, n: Int, long: Bool) {
        guard let app else { return }
        defer { refresh() }
        if let code = Self.keyCodes[k] {
            key(code, app)
            return
        }
        let swallowed = app.touch()
        if swallowed { return }
        let engine = app.engine
        let ch = engine.channel
        switch k {
        case "menu":
            // как MENU на Android: в плеере «Сразу видео» — панель каналов, в остальных случаях — главный экран
            guard app.bare else { return }
            if app.screen == .home && app.settings.layout == .video { app.panelOpen = true } else { app.home() }
        case "rew", "ff":
            guard ch != nil, app.bare else { return }
            engine.seekBy(TimeInterval(app.settings.seekStep) * (k == "ff" ? 1 : -1))
            app.showBar()
        case "home": app.home()
        case "live": if ch != nil && !engine.atLive { engine.goLive() }
        case "archive": app.go(.guide(archiveOnly: true, channelID: ch?.id))
        case "guide": app.go(.guide(archiveOnly: false, channelID: ch?.id))
        case "settings": app.openSettings()
        case "stop": app.stop()
        case "ch_up": app.step(1)
        case "ch_down": app.step(-1)
        case "last": app.previous()
        case "vol_up": app.changeVolume(1)
        case "vol_down": app.changeVolume(-1)
        case "mute": engine.isMuted.toggle()
        case "num": app.byNumber(n)
        case "fav": if let ch { app.toggleFavorite(ch) }
        case "camera": if app.cam.ready && app.settings.camOn { app.cam.toggle(app) }
        default: break
        }
    }

    /// Кнопка пульта → клавиша Mac (те же клавиши, что на клавиатуре; см. AppState.handleKey).
    private static let keyCodes: [String: UInt16] = ["up": 126, "down": 125, "left": 123, "right": 124, "ok": 36, "back": 53, "play_pause": 49]
    private static let keyChars: [UInt16: String] = [126: "\u{F700}", 125: "\u{F701}", 123: "\u{F702}", 124: "\u{F703}", 36: "\r", 53: "\u{1b}", 49: " "]

    private func key(_ code: UInt16, _ app: AppState) {
        // как монитор клавиш: нажатие сначала только закрывает предупреждение о бездействии
        if app.touch() { return }
        let w = NSApp.mainWindow ?? NSApp.windows.first { $0.isVisible && $0.canBecomeMain }
        let ch = Self.keyChars[code] ?? ""
        guard let e = NSEvent.keyEvent(with: .keyDown, location: .zero, modifierFlags: [], timestamp: ProcessInfo.processInfo.systemUptime,
                                       windowNumber: w?.windowNumber ?? 0, context: nil, characters: ch, charactersIgnoringModifiers: ch,
                                       isARepeat: false, keyCode: code) else { return }
        if app.handleKey(e) { return }
        // клавиша не нужна плееру: её получает окно (кнопки и списки с фокусом)
        w?.sendEvent(e)
        if let up = NSEvent.keyEvent(with: .keyUp, location: .zero, modifierFlags: [], timestamp: ProcessInfo.processInfo.systemUptime,
                                     windowNumber: w?.windowNumber ?? 0, context: nil, characters: ch, charactersIgnoringModifiers: ch,
                                     isARepeat: false, keyCode: code) { w?.sendEvent(up) }
    }
}
