import Foundation

struct Programme: Codable, Hashable {
    let start: Date
    let stop: Date
    let title: String
    let desc: String?

    func isOn(at t: Date) -> Bool { start <= t && t < stop }
}

struct EPGData: Codable {
    /// xmltv channel id (lowercased) → передачи, отсортированные по времени
    var schedule: [String: [Programme]] = [:]
    /// нормализованное display-name → xmltv channel id
    var names: [String: String] = [:]
    /// xmltv channel id → ссылка на логотип
    var icons: [String: String] = [:]
    var fetched = Date()
    var source = ""

    mutating func merge(_ other: EPGData) {
        for (id, list) in other.schedule { schedule[id, default: []] += list }
        for (name, id) in other.names where names[name] == nil { names[name] = id }
        for (id, url) in other.icons where icons[id] == nil { icons[id] = url }
    }

    mutating func finalize() {
        for (id, list) in schedule {
            var seen = Set<Date>()
            schedule[id] = list.sorted { $0.start < $1.start }.filter { seen.insert($0.start).inserted }
        }
    }
}

@MainActor
final class EPGStore: ObservableObject {
    @Published private(set) var data: EPGData?
    @Published private(set) var isLoading = false
    @Published private(set) var status = ""
    private var cacheReady = false
    private var pending: (urls: [String], back: TimeInterval, force: Bool)?

    /// Идентификатор канала в телепрограмме: по tvg-id, затем по названию.
    func xmltvID(for channel: Channel) -> String? {
        guard let data else { return nil }
        if let id = channel.tvgID?.lowercased(), data.schedule[id] != nil || data.icons[id] != nil { return id }
        for name in [channel.tvgName, channel.name].compactMap({ $0 }) {
            if let id = data.names[M3UParser.normalize(name)] { return id }
        }
        return nil
    }

    func programmes(for channel: Channel) -> [Programme] {
        guard let id = xmltvID(for: channel) else { return [] }
        return data?.schedule[id] ?? []
    }

    /// Передача, которая идёт в момент t.
    func programme(for channel: Channel, at t: Date = Date()) -> Programme? {
        Self.at(programmes(for: channel), t)
    }

    /// Логотип: сначала из плейлиста, потом из телепрограммы.
    func logo(for channel: Channel) -> URL? {
        if let logo = channel.logo { return logo }
        guard let id = xmltvID(for: channel), let s = data?.icons[id] else { return nil }
        return URL(string: s.replacingOccurrences(of: #"^https?://(www\.)?epg\.one/"#, with: "https://cdn.epg.one/", options: .regularExpression))
    }

    /// Поиск по названиям передач: xmltv id → передача, новые сверху.
    func search(_ query: String, from: Date, to: Date, limit: Int) -> [(String, Programme)] {
        guard let data else { return [] }
        var out: [(String, Programme)] = []
        for (id, list) in data.schedule {
            for p in list where p.start >= from && p.start <= to && p.title.localizedCaseInsensitiveContains(query) {
                out.append((id, p))
            }
        }
        return Array(out.sorted { $0.1.start > $1.1.start }.prefix(limit))
    }

    /// Двоичный поиск передачи, идущей в момент t.
    nonisolated static func at(_ list: [Programme], _ t: Date) -> Programme? {
        var lo = 0, hi = list.count - 1, r = -1
        while lo <= hi {
            let m = (lo + hi) / 2
            if list[m].start <= t { r = m; lo = m + 1 } else { hi = m - 1 }
        }
        return r >= 0 && t < list[r].stop ? list[r] : nil
    }

    func loadCache() {
        Task {
            let cached = await Task.detached { () -> EPGData? in
                guard let raw = try? Data(contentsOf: AppPaths.epgCache) else { return nil }
                return try? JSONDecoder().decode(EPGData.self, from: raw)
            }.value
            if data == nil, let cached {
                data = cached
                status = Self.summary(cached)
            }
            cacheReady = true
            if let p = pending {
                pending = nil
                refresh(urls: p.urls, back: p.back, force: p.force)
            }
        }
    }

    /// Загружает программу. back — сколько секунд назад хранить (глубина архива каналов).
    func refresh(urls: [String], back: TimeInterval, force: Bool) {
        guard cacheReady else {
            pending = (urls, back, force || (pending?.force ?? false))
            return
        }
        guard !isLoading else { return }
        guard !urls.isEmpty else {
            status = tr("В плейлисте нет ссылки на программу")
            return
        }
        let key = urls.joined(separator: ",") + "|\(Int(back))"
        if !force, let data, data.source == key, Date().timeIntervalSince(data.fetched) < 12 * 3600 { return }

        isLoading = true
        status = tr("Скачиваю программу") + "…"
        Task {
            do {
                var result = try await Self.fetch(urls: urls, back: back)
                result.source = key
                data = result
                status = Self.summary(result)
                let snapshot = result
                Task.detached { try? JSONEncoder().encode(snapshot).write(to: AppPaths.epgCache) }
            } catch {
                status = tr("Не удалось загрузить программу")
            }
            isLoading = false
        }
    }

    private static func summary(_ d: EPGData) -> String {
        tr("Программа готова, каналов") + ": \(d.schedule.count)"
    }

    nonisolated static func fetch(urls: [String], back: TimeInterval) async throws -> EPGData {
        var merged = EPGData()
        var lastError: Error?
        for s in urls {
            do {
                let file: URL
                var downloaded = false
                if s.hasPrefix("/") {
                    file = URL(fileURLWithPath: s)
                } else if let u = URL(string: s), u.isFileURL {
                    file = u
                } else if let u = URL(string: s), u.scheme != nil {
                    var req = URLRequest(url: u, timeoutInterval: 60)
                    req.setValue(Links.userAgent, forHTTPHeaderField: "User-Agent")
                    let (tmp, resp) = try await URLSession.shared.download(for: req)
                    if let http = resp as? HTTPURLResponse, !(200..<300).contains(http.statusCode) {
                        throw URLError(.badServerResponse)
                    }
                    file = tmp
                    downloaded = true
                } else { continue }
                defer { if downloaded { try? FileManager.default.removeItem(at: file) } }
                merged.merge(try XMLTV.parse(file: file, back: back))
            } catch {
                lastError = error
            }
        }
        if merged.schedule.isEmpty, let lastError { throw lastError }
        merged.finalize()
        merged.fetched = Date()
        return merged
    }
}

/// Потоковый разбор XMLTV (обычный или .gz). Хранит окно от глубины архива (минус 6 ч) до +3 суток.
enum XMLTV {
    struct ParseError: LocalizedError {
        var errorDescription: String? { tr("Файл телепрограммы не распознан (ожидается XMLTV).") }
    }

    static func parse(file: URL, now: Date = Date(), back: TimeInterval = 0) throws -> EPGData {
        let (xml, isTemp) = try gunzipIfNeeded(file)
        defer { if isTemp { try? FileManager.default.removeItem(at: xml) } }
        guard let stream = InputStream(url: xml) else { throw ParseError() }
        let parser = XMLParser(stream: stream)
        let delegate = Delegate(now: now, back: back)
        parser.delegate = delegate
        _ = parser.parse()
        guard !delegate.data.schedule.isEmpty || !delegate.data.names.isEmpty else {
            throw parser.parserError ?? ParseError()
        }
        return delegate.data
    }

    private static func gunzipIfNeeded(_ url: URL) throws -> (URL, Bool) {
        let handle = try FileHandle(forReadingFrom: url)
        let magic = try handle.read(upToCount: 2) ?? Data()
        try handle.close()
        guard magic == Data([0x1f, 0x8b]) else { return (url, false) }
        let out = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString + ".xml")
        do { try Links.gunzip(url, to: out) } catch { throw ParseError() }
        return (out, true)
    }

    private final class Delegate: NSObject, XMLParserDelegate {
        var data = EPGData()
        private let lo: Date, hi: Date
        private var text = ""
        private var capturing = false
        private var channelID: String?
        private var progChannel: String?
        private var start: Date?, stop: Date?
        private var title: String?, desc: String?

        init(now: Date, back: TimeInterval) {
            lo = now.addingTimeInterval(-back - 6 * 3600)
            hi = now.addingTimeInterval(3 * 86400)
        }

        func parser(_ parser: XMLParser, didStartElement name: String, namespaceURI: String?,
                    qualifiedName: String?, attributes a: [String: String] = [:]) {
            switch name {
            case "channel": channelID = a["id"]
            case "icon":
                if let id = channelID?.lowercased(), progChannel == nil, data.icons[id] == nil,
                   let src = a["src"], src.hasPrefix("http") {
                    data.icons[id] = src
                }
            case "programme":
                progChannel = a["channel"]
                start = XMLTV.date(a["start"]); stop = XMLTV.date(a["stop"])
                title = nil; desc = nil
            case "display-name", "title", "desc":
                text = ""; capturing = true
            default: break
            }
        }

        func parser(_ parser: XMLParser, foundCharacters string: String) {
            if capturing { text += string }
        }

        func parser(_ parser: XMLParser, foundCDATA block: Data) {
            if capturing, let s = String(data: block, encoding: .utf8) { text += s }
        }

        func parser(_ parser: XMLParser, didEndElement name: String, namespaceURI: String?, qualifiedName: String?) {
            switch name {
            case "display-name":
                if let id = channelID, progChannel == nil {
                    let key = M3UParser.normalize(text)
                    if !key.isEmpty, data.names[key] == nil { data.names[key] = id.lowercased() }
                }
            case "title": if title == nil { title = text.trimmingCharacters(in: .whitespacesAndNewlines) }
            case "desc": if desc == nil { desc = text.trimmingCharacters(in: .whitespacesAndNewlines) }
            case "channel": channelID = nil
            case "programme":
                if let id = progChannel, let start, let stop, let title, stop > lo, start < hi {
                    data.schedule[id.lowercased(), default: []]
                        .append(Programme(start: start, stop: stop, title: title, desc: desc.flatMap { $0.isEmpty ? nil : $0 }))
                }
                progChannel = nil
            default: break
            }
            if name == "display-name" || name == "title" || name == "desc" { capturing = false }
        }
    }

    /// `20231113120000 +0300` → Date. Без смещения считаем местным временем.
    static func date(_ s: String?) -> Date? {
        guard let s else { return nil }
        let u = Array(s.utf8)
        guard u.count >= 14 else { return nil }
        func num(_ r: Range<Int>) -> Int? {
            var v = 0
            for i in r {
                let d = Int(u[i]) - 48
                guard (0...9).contains(d) else { return nil }
                v = v * 10 + d
            }
            return v
        }
        guard let y = num(0..<4), let mo = num(4..<6), let d = num(6..<8),
              let h = num(8..<10), let mi = num(10..<12), let se = num(12..<14) else { return nil }

        var offset = TimeZone.current.secondsFromGMT()
        if let signIdx = u[14...].firstIndex(where: { $0 == UInt8(ascii: "+") || $0 == UInt8(ascii: "-") }),
           signIdx + 4 < u.count, let oh = num(signIdx + 1..<signIdx + 3), let om = num(signIdx + 3..<signIdx + 5) {
            offset = (oh * 3600 + om * 60) * (u[signIdx] == UInt8(ascii: "-") ? -1 : 1)
        }

        // days-from-civil (Howard Hinnant)
        let yy = mo <= 2 ? y - 1 : y
        let era = (yy >= 0 ? yy : yy - 399) / 400
        let yoe = yy - era * 400
        let doy = (153 * (mo + (mo > 2 ? -3 : 9)) + 2) / 5 + d - 1
        let doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        let days = era * 146097 + doe - 719468
        return Date(timeIntervalSince1970: TimeInterval(days * 86400 + h * 3600 + mi * 60 + se - offset))
    }
}
