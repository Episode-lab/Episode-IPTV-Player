// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import Foundation

enum LinkError: LocalizedError {
    case badLink, notPlaylist, http(Int), empty, tooBig

    var errorDescription: String? {
        switch self {
        case .badLink: return tr("Это не похоже на ссылку. Пример: clck.ru/abc")
        case .notPlaylist: return tr("По этой ссылке нет плейлиста M3U")
        case .http(let code): return tr("Сервер ответил ошибкой") + " (\(code))"
        case .empty: return tr("В плейлисте нет каналов")
        case .tooBig: return tr("Файл слишком большой")
        }
    }
}

/// Загрузка плейлиста по обычной или сокращённой ссылке.
enum Links {
    static let userAgent = "Mozilla/5.0 (Macintosh) EpisodeIPTV/\(UpdateCheck.current)"
    private static let maxSize = 80 * 1024 * 1024

    /// «clck.ru/abc» → список адресов, которые стоит попробовать.
    static func candidates(_ input: String) -> [String] {
        let s = input.trimmingCharacters(in: .whitespacesAndNewlines)
            .trimmingCharacters(in: CharacterSet(charactersIn: "\"<>"))
            .replacingOccurrences(of: " ", with: "")
        if s.isEmpty { return [] }
        let lower = s.lowercased()
        if lower.hasPrefix("http://") || lower.hasPrefix("https://") { return [direct(s)] }
        guard !s.contains("://"), s.range(of: #"^[^\s/:]+\.[^\s/:]{2,}(:\d+)?(/.*)?$"#, options: .regularExpression) != nil else { return [] }
        return [direct("https://\(s)"), "http://\(s)"]
    }

    /// Страницы облаков превращаем в прямые ссылки на файл.
    private static func direct(_ u: String) -> String {
        if let m = match(#"^https://drive\.google\.com/file/d/([^/]+)"#, u) {
            return "https://drive.google.com/uc?export=download&id=\(m[1])"
        }
        if let m = match(#"^https://github\.com/([^/]+)/([^/]+)/blob/(.+)$"#, u) {
            return "https://raw.githubusercontent.com/\(m[1])/\(m[2])/\(m[3])"
        }
        if let m = match(#"^https://pastebin\.com/(\w+)$"#, u) { return "https://pastebin.com/raw/\(m[1])" }
        if u.hasPrefix("https://www.dropbox.com/") { return u.replacingOccurrences(of: "dl=0", with: "dl=1") }
        return u
    }

    /// Текст плейлиста по ссылке. Видеопоток HLS превращается в плейлист из одного канала.
    static func load(_ input: String) async throws -> String {
        let list = candidates(input)
        guard !list.isEmpty else { throw LinkError.badLink }
        var last: Error = LinkError.badLink
        for u in list {
            do { return try await loadOne(u, depth: 0) } catch {
                if !(last is LinkError) || error is LinkError { last = error }
            }
        }
        throw last
    }

    private static func loadOne(_ url: String, depth: Int) async throws -> String {
        let (finalURL, bytes) = try await get(url)
        let text = decode(bytes)
        if text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty { throw LinkError.empty }
        if M3UParser.isStream(text) { return "#EXTM3U\n#EXTINF:-1,\(finalURL.host ?? "IPTV")\n\(finalURL.absoluteString)\n" }
        if M3UParser.looksLikePlaylist(text) { return text }
        // некоторые сокращатели показывают промежуточную страницу: ищем на ней настоящий адрес
        if depth < 3, let next = nextLink(text, base: finalURL) { return try await loadOne(next, depth: depth + 1) }
        throw LinkError.notPlaylist
    }

    static func nextLink(_ html: String, base: URL) -> String? {
        let raw = match(#"https?://[^\s"'<>\\]+\.m3u8?[^\s"'<>\\]*"#, html, caseless: true)?[0]
            ?? match(#"http-equiv=["']?refresh["']?[^>]*url=['"]?([^"'>\s]+)"#, html, caseless: true)?[1]
            ?? match(#"location(?:\.href)?\s*(?:=|\.replace\()\s*["']([^"']+)["']"#, html)?[1]
        guard let raw, let u = URL(string: raw.replacingOccurrences(of: "&amp;", with: "&"), relativeTo: base)?.absoluteURL,
              u != base, u.scheme?.hasPrefix("http") == true else { return nil }
        return u.absoluteString
    }

    /// Загрузка с ограничением размера. URLSession сам проходит переадресации, в том числе между http и https.
    private static func get(_ s: String) async throws -> (URL, Data) {
        guard let url = URL(string: s) else { throw LinkError.badLink }
        var req = URLRequest(url: url, timeoutInterval: 40)
        req.setValue(userAgent, forHTTPHeaderField: "User-Agent")
        let (data, resp) = try await URLSession.shared.data(for: req)
        if let http = resp as? HTTPURLResponse, !(200..<300).contains(http.statusCode) { throw LinkError.http(http.statusCode) }
        if data.count > maxSize { throw LinkError.tooBig }
        return (resp.url ?? url, try unpack(data))
    }

    /// Файл с диска: тот же разбор сжатия и кодировки, что и для ссылок.
    static func read(file: URL) throws -> String {
        let data = try Data(contentsOf: file)
        if data.count > maxSize { throw LinkError.tooBig }
        return decode(try unpack(data))
    }

    /// Распаковывает gzip; обычные данные возвращает как есть.
    static func unpack(_ data: Data) throws -> Data {
        guard data.count > 2, data[data.startIndex] == 0x1f, data[data.startIndex + 1] == 0x8b else { return data }
        let dir = FileManager.default.temporaryDirectory
        let input = dir.appendingPathComponent(UUID().uuidString + ".gz")
        let output = dir.appendingPathComponent(UUID().uuidString)
        defer { try? FileManager.default.removeItem(at: input); try? FileManager.default.removeItem(at: output) }
        try data.write(to: input)
        try gunzip(input, to: output)
        let attrs = try FileManager.default.attributesOfItem(atPath: output.path)
        if (attrs[.size] as? Int ?? 0) > maxSize { throw LinkError.tooBig }
        return try Data(contentsOf: output)
    }

    /// Распаковка системной утилитой gzip.
    static func gunzip(_ input: URL, to output: URL) throws {
        FileManager.default.createFile(atPath: output.path, contents: nil)
        let handle = try FileHandle(forWritingTo: output)
        defer { try? handle.close() }
        let p = Process()
        p.executableURL = URL(fileURLWithPath: "/usr/bin/gzip")
        p.arguments = ["-dc", input.path]
        p.standardOutput = handle
        try p.run()
        p.waitUntilExit()
        guard p.terminationStatus == 0 else { throw LinkError.notPlaylist }
    }

    /// UTF-8, а если не вышло — Windows-1251 (старые плейлисты русских провайдеров).
    static func decode(_ data: Data) -> String {
        var text = String(data: data, encoding: .utf8)
            ?? String(data: data, encoding: .windowsCP1251)
            ?? String(decoding: data, as: UTF8.self)
        if text.hasPrefix("\u{FEFF}") { text.removeFirst() }
        return text
    }

    private static func match(_ pattern: String, _ s: String, caseless: Bool = false) -> [String]? {
        guard let re = try? NSRegularExpression(pattern: pattern, options: caseless ? .caseInsensitive : []),
              let m = re.firstMatch(in: s, range: NSRange(s.startIndex..., in: s)) else { return nil }
        return (0..<m.numberOfRanges).map { i in Range(m.range(at: i), in: s).map { String(s[$0]) } ?? "" }
    }
}

/// Строит ссылку на архив передачи. Все времена — секунды Unix.
enum Catchup {
    static func url(_ ch: Channel, start: Int, stop: Int, now: Int) -> String {
        let duration = max(60, stop - start)
        let src = ch.catchupSource
        switch ch.catchup {
        case "default":
            return src.map { fill($0, start, stop, now) } ?? shift(ch.url, start, now)
        case "append":
            return src.map { ch.url + fill($0, start, stop, now) } ?? shift(ch.url, start, now)
        case "flussonic", "flussonic-hls", "flussonic-ts", "fs":
            return flussonic(ch.url, start, duration, now)
        case "xc":
            return xtream(ch.url, start, duration) ?? shift(ch.url, start, now)
        default:
            guard let src else { return shift(ch.url, start, now) }
            return src.lowercased().hasPrefix("http") ? fill(src, start, stop, now) : ch.url + fill(src, start, stop, now)
        }
    }

    private static func shift(_ url: String, _ start: Int, _ now: Int) -> String {
        url + (url.contains("?") ? "&" : "?") + "utc=\(start)&lutc=\(now)"
    }

    private static func flussonic(_ url: String, _ start: Int, _ duration: Int, _ now: Int) -> String {
        let parts = url.split(separator: "?", maxSplits: 1, omittingEmptySubsequences: false)
        let path = String(parts[0])
        let query = parts.count > 1 ? "?" + parts[1] : ""
        guard let slash = path.lastIndex(of: "/") else { return shift(url, start, now) }
        let dir = path[..<slash], file = path[path.index(after: slash)...]
        if file == "mpegts" { return "\(dir)/timeshift_abs-\(start).ts\(query)" }
        if file.hasSuffix(".m3u8") { return "\(dir)/\(file.dropLast(5))-\(start)-\(duration).m3u8\(query)" }
        return shift(url, start, now)
    }

    private static let xc = try! NSRegularExpression(pattern: #"^(https?://[^/]+)/(?:live/)?([^/]+)/([^/]+)/(\d+)(\.\w+)?$"#)

    private static func xtream(_ url: String, _ start: Int, _ duration: Int) -> String? {
        let base = String(url.split(separator: "?", maxSplits: 1, omittingEmptySubsequences: false)[0])
        guard let m = xc.firstMatch(in: base, range: NSRange(base.startIndex..., in: base)) else { return nil }
        func g(_ i: Int) -> String { Range(m.range(at: i), in: base).map { String(base[$0]) } ?? "" }
        let ext = g(5).isEmpty ? ".ts" : g(5)
        return "\(g(1))/timeshift/\(g(2))/\(g(3))/\((duration + 59) / 60)/\(utc("yyyy-MM-dd:HH-mm", start))/\(g(4))\(ext)"
    }

    private static func utc(_ pattern: String, _ sec: Int) -> String {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.timeZone = TimeZone(identifier: "UTC")
        f.dateFormat = pattern
        return f.string(from: Date(timeIntervalSince1970: TimeInterval(sec)))
    }

    private static let token = try! NSRegularExpression(pattern: #"\$?\{([A-Za-z]+)(?::([^}]+))?\}"#)

    /// Подстановка {utc}, {start:Y-m-d}, ${duration:60} и подобных меток в шаблон провайдера.
    private static func fill(_ template: String, _ start: Int, _ stop: Int, _ now: Int) -> String {
        let ns = template as NSString
        var out = ""
        var last = 0
        for m in token.matches(in: template, range: NSRange(location: 0, length: ns.length)) {
            out += ns.substring(with: NSRange(location: last, length: m.range.location - last))
            last = m.range.location + m.range.length
            let name = ns.substring(with: m.range(at: 1))
            let arg = m.range(at: 2).location == NSNotFound ? "" : ns.substring(with: m.range(at: 2))
            func time(_ v: Int) -> String { arg.isEmpty ? "\(v)" : arg.map { part($0, v) ?? String($0) }.joined() }
            func num(_ v: Int) -> String { "\(Int(arg).flatMap { $0 > 0 ? v / $0 : nil } ?? v)" }
            switch name {
            case "utc", "start": out += time(start)
            case "utcend", "end": out += time(stop)
            case "lutc", "now", "timestamp": out += time(now)
            case "duration": out += num(max(60, stop - start))
            case "offset": out += num(now - start)
            case "Y", "m", "d", "H", "M", "S": out += part(name.first!, start) ?? ""
            default: out += ns.substring(with: m.range)
            }
        }
        return out + ns.substring(from: last)
    }

    private static func part(_ c: Character, _ v: Int) -> String? {
        switch c {
        case "Y": return utc("yyyy", v)
        case "m": return utc("MM", v)
        case "d": return utc("dd", v)
        case "H": return utc("HH", v)
        case "M": return utc("mm", v)
        case "S": return utc("ss", v)
        default: return nil
        }
    }
}
