import Foundation

struct Channel: Identifiable, Hashable {
    /// Устойчивый ключ «название|группа»: не зависит от ссылки, поэтому избранное переживает смену ключа у провайдера.
    let id: String
    let num: Int
    let name: String
    let url: String
    let group: String
    let logo: URL?
    let tvgID: String?
    let tvgName: String?
    /// Глубина архива в днях, 0 — архива нет.
    let archiveDays: Int
    let catchup: String?
    let catchupSource: String?
    let userAgent: String?
    let referrer: String?
}

struct Playlist {
    var channels: [Channel] = []
    var epgURLs: [String] = []
}

enum SourceType: String, Codable, CaseIterable {
    case file = "FILE", link = "LINK"
}

/// Сохранённый плейлист: файл или ссылка провайдера.
struct Source: Codable, Identifiable, Hashable {
    let id: String
    var name: String
    var type: SourceType
    /// Ссылка, как её ввёл пользователь (может быть сокращённой); пусто для файлов.
    var url: String
    var updatedAt: Date
    var count: Int
}

/// Разбор M3U/M3U8. Терпимо относится к «кривым» плейлистам.
enum M3UParser {
    private static let attrRegex = try! NSRegularExpression(pattern: #"([A-Za-z0-9_-]+)\s*=\s*(?:"([^"]*)"|([^\s",]+))"#)

    static func looksLikePlaylist(_ text: String) -> Bool {
        let head = text.drop { "\u{FEFF} \r\n\t".contains($0) }.prefix(4000)
        return head.uppercased().hasPrefix("#EXTM3U") || head.range(of: "#EXTINF", options: .caseInsensitive) != nil
    }

    /// Это не список каналов, а сам видеопоток HLS.
    static func isStream(_ text: String) -> Bool {
        text.contains("#EXT-X-TARGETDURATION") || text.contains("#EXT-X-STREAM-INF")
    }

    static func parse(_ text: String) -> Playlist {
        var result = Playlist()
        var epg: [String] = []
        var seen: [String: Int] = [:]
        var attrs: [String: String] = [:]
        var header: [String: String] = [:]
        var name: String?
        var extGroup: String?
        var userAgent: String?
        var referrer: String?

        for raw in text.components(separatedBy: .newlines) {
            var line = raw.trimmingCharacters(in: .whitespaces)
            if line.hasPrefix("\u{FEFF}") { line.removeFirst() }
            if line.isEmpty { continue }
            let upper = line.prefix(12).uppercased()

            if upper.hasPrefix("#EXTM3U") {
                header.merge(attributes(in: line)) { _, new in new }
                for key in ["url-tvg", "x-tvg-url", "tvg-url"] {
                    guard let value = header[key] else { continue }
                    for u in value.split(separator: ",").map({ $0.trimmingCharacters(in: .whitespaces) })
                    where u.lowercased().hasPrefix("http") && !epg.contains(u) {
                        epg.append(u)
                    }
                }
            } else if upper.hasPrefix("#EXTINF:") {
                let (attrPart, title) = splitExtInf(String(line.dropFirst(8)))
                attrs = attributes(in: attrPart)
                name = title
            } else if upper.hasPrefix("#EXTGRP:") {
                extGroup = String(line.dropFirst(8)).trimmingCharacters(in: .whitespaces)
            } else if upper.hasPrefix("#EXTVLCOPT:") {
                let opt = String(line.dropFirst(11))
                if opt.lowercased().hasPrefix("http-user-agent=") { userAgent = value(after: opt) }
                if opt.lowercased().hasPrefix("http-referrer=") { referrer = value(after: opt) }
            } else if line.hasPrefix("#") {
                continue
            } else {
                defer { attrs = [:]; name = nil; extGroup = nil; userAgent = nil; referrer = nil }
                let title = name.nonEmpty ?? attrs["tvg-name"].nonEmpty ?? "TV \(result.channels.count + 1)"
                let group = (attrs["group-title"].nonEmpty ?? extGroup.nonEmpty ?? "")
                    .split(separator: ";", maxSplits: 1, omittingEmptySubsequences: false).first.map(String.init) ?? ""
                let base = "\(normalize(title, dropQuality: false))|\(group.lowercased())"
                let n = (seen[base] ?? 0) + 1
                seen[base] = n

                // адрес вида http://…|User-Agent=…&Referer=…
                let parts = line.split(separator: "|", maxSplits: 1, omittingEmptySubsequences: false)
                let url = parts[0].trimmingCharacters(in: .whitespaces)
                if parts.count > 1 {
                    for p in parts[1].split(separator: "&") {
                        let lower = p.lowercased()
                        let v = String(p.drop { $0 != "=" }.dropFirst())
                        if lower.hasPrefix("user-agent=") { userAgent = v.removingPercentEncoding ?? v }
                        if lower.hasPrefix("referer=") { referrer = v.removingPercentEncoding ?? v }
                    }
                }
                guard url.contains("://") || url.hasPrefix("/") else { continue }

                let type = (attrs["catchup"] ?? attrs["catchup-type"] ?? header["catchup"] ?? header["catchup-type"]).nonEmpty
                let days = ["catchup-days", "tvg-rec", "timeshift"].lazy.compactMap { attrs[$0].flatMap { Int($0) } }.first
                    ?? header["catchup-days"].flatMap { Int($0) }
                    ?? (type != nil && type != "0" && type != "none" ? 3 : 0)
                let logo = attrs["tvg-logo"].nonEmpty.flatMap { URL(string: $0) }
                result.channels.append(Channel(
                    id: n == 1 ? base : "\(base)#\(n)",
                    num: result.channels.count + 1,
                    name: title,
                    url: url,
                    group: group,
                    logo: logo?.scheme == nil ? nil : logo,
                    tvgID: attrs["tvg-id"].nonEmpty,
                    tvgName: attrs["tvg-name"].nonEmpty,
                    archiveDays: min(60, max(0, days)),
                    catchup: type?.lowercased(),
                    catchupSource: (attrs["catchup-source"] ?? header["catchup-source"]).nonEmpty,
                    userAgent: userAgent ?? attrs["user-agent"].nonEmpty,
                    referrer: referrer
                ))
            }
        }
        result.epgURLs = epg
        return result
    }

    private static func value(after option: String) -> String {
        String(option.drop { $0 != "=" }.dropFirst()).trimmingCharacters(in: .whitespaces)
    }

    private static func attributes(in text: String) -> [String: String] {
        var out: [String: String] = [:]
        let ns = text as NSString
        for m in attrRegex.matches(in: text, range: NSRange(location: 0, length: ns.length)) {
            let quoted = m.range(at: 2), bare = m.range(at: 3)
            let value = quoted.location != NSNotFound ? ns.substring(with: quoted) : bare.location != NSNotFound ? ns.substring(with: bare) : ""
            out[ns.substring(with: m.range(at: 1)).lowercased()] = value
        }
        return out
    }

    /// `-1 tvg-id="x" group-title="a, b",Имя канала` → (атрибуты, имя). Запятые внутри кавычек не считаются.
    private static func splitExtInf(_ s: String) -> (String, String) {
        var inQuotes = false
        for i in s.indices {
            let c = s[i]
            if c == "\"" { inQuotes.toggle() }
            else if c == ",", !inQuotes {
                return (String(s[..<i]), s[s.index(after: i)...].trimmingCharacters(in: .whitespaces))
            }
        }
        if let comma = s.lastIndex(of: ",") {
            return (String(s[..<comma]), s[s.index(after: comma)...].trimmingCharacters(in: .whitespaces))
        }
        return (s, "")
    }

    private static let qualitySuffixes = ["uhd", "fhd", "hd", "sd", "4k", "8k"]

    /// «Первый канал UHD» → «первыйканал»: так названия из плейлиста совпадают с телепрограммой.
    static func normalize(_ name: String, dropQuality: Bool = true) -> String {
        var s = String(name.lowercased().filter { $0.isLetter || $0.isNumber || $0 == "+" })
        if dropQuality {
            for x in qualitySuffixes where s.hasSuffix(x) && s.count > x.count {
                s.removeLast(x.count)
                break
            }
        }
        return s
    }
}

extension Optional where Wrapped == String {
    var nonEmpty: String? {
        guard let s = self?.trimmingCharacters(in: .whitespaces), !s.isEmpty else { return nil }
        return s
    }
}

enum AppPaths {
    /// Set IPTV_DEMO=1 to use a separate data folder and settings (for demos and screenshots).
    static let demo = ProcessInfo.processInfo.environment["IPTV_DEMO"] == "1"
    /// A test build (`TEST=1 bash build.sh`) has its own bundle identifier, so its settings and data folder are separate from the main app.
    static let test = Bundle.main.bundleIdentifier?.hasSuffix(".test") == true
    static let defaults: UserDefaults = demo ? (UserDefaults(suiteName: "local.iptvplayer.demo") ?? .standard) : .standard
    static let support: URL = {
        let dir = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
            .appendingPathComponent(demo ? "IPTVPlayer-demo" : test ? "IPTVPlayer-test" : "IPTVPlayer", isDirectory: true)
        try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        return dir
    }()
    /// Плейлист версии 1.2 (один источник); переносится в список плейлистов при первом запуске.
    static var legacyPlaylist: URL { support.appendingPathComponent("playlist.m3u") }
    static var epgCache: URL { support.appendingPathComponent("epg.json") }
    static func playlist(_ id: String) -> URL { support.appendingPathComponent("pl_\(id).m3u") }
}
