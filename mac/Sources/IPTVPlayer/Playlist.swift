import Foundation

struct Channel: Identifiable, Hashable {
    let id: String
    let name: String
    let url: URL
    let logo: URL?
    let group: String
    let tvgID: String?
    let tvgName: String?
    let userAgent: String?
    let referrer: String?

    var key: String { url.absoluteString }

    var httpHeaders: [String: String] {
        var h: [String: String] = [:]
        if let userAgent { h["User-Agent"] = userAgent }
        if let referrer { h["Referer"] = referrer }
        return h
    }
}

struct Playlist {
    var channels: [Channel] = []
    var epgURLs: [String] = []
}

enum M3UParser {
    private static let attrRegex = try! NSRegularExpression(pattern: #"([A-Za-z0-9_-]+)\s*=\s*"([^"]*)""#)

    /// Текст плейлиста: UTF-8, при неудаче — Windows-1251 (частый случай у русских провайдеров).
    static func decode(_ data: Data) -> String {
        var text = String(data: data, encoding: .utf8)
            ?? String(data: data, encoding: .windowsCP1251)
            ?? String(decoding: data, as: UTF8.self)
        if text.hasPrefix("\u{FEFF}") { text.removeFirst() }
        return text
    }

    static func parse(_ text: String) -> Playlist {
        var result = Playlist()
        var attrs: [String: String] = [:]
        var name: String?
        var extGroup: String?
        var userAgent: String?
        var referrer: String?

        func reset() {
            attrs = [:]; name = nil; extGroup = nil; userAgent = nil; referrer = nil
        }

        for raw in text.components(separatedBy: .newlines) {
            let line = raw.trimmingCharacters(in: .whitespaces)
            if line.isEmpty { continue }

            if line.hasPrefix("#EXTM3U") {
                let header = attributes(in: line)
                for key in ["url-tvg", "x-tvg-url", "tvg-url"] {
                    guard let value = header[key] else { continue }
                    result.epgURLs += value.split(separator: ",")
                        .map { $0.trimmingCharacters(in: .whitespaces) }
                        .filter { !$0.isEmpty }
                }
            } else if line.hasPrefix("#EXTINF:") {
                let (attrPart, title) = splitExtInf(String(line.dropFirst(8)))
                attrs = attributes(in: attrPart)
                name = title
            } else if line.hasPrefix("#EXTGRP:") {
                extGroup = String(line.dropFirst(8)).trimmingCharacters(in: .whitespaces)
            } else if line.hasPrefix("#EXTVLCOPT:") {
                let opt = line.dropFirst(11)
                if opt.hasPrefix("http-user-agent=") { userAgent = String(opt.dropFirst(16)) }
                if opt.hasPrefix("http-referrer=") { referrer = String(opt.dropFirst(14)) }
            } else if line.hasPrefix("#") {
                continue
            } else {
                defer { reset() }
                guard let url = URL(string: line)
                        ?? line.addingPercentEncoding(withAllowedCharacters: .urlFragmentAllowed).flatMap(URL.init(string:)),
                      url.scheme != nil else { continue }

                let title = name.nonEmpty ?? attrs["tvg-name"].nonEmpty ?? url.lastPathComponent
                let logo = attrs["tvg-logo"].nonEmpty.flatMap { URL(string: $0) }
                result.channels.append(Channel(
                    id: "\(result.channels.count)|\(url.absoluteString)",
                    name: title,
                    url: url,
                    logo: logo?.scheme == nil ? nil : logo,
                    group: attrs["group-title"].nonEmpty ?? extGroup.nonEmpty ?? tr("Без группы"),
                    tvgID: attrs["tvg-id"].nonEmpty,
                    tvgName: attrs["tvg-name"].nonEmpty,
                    userAgent: userAgent ?? attrs["user-agent"].nonEmpty,
                    referrer: referrer
                ))
            }
        }

        var seen = Set<String>()
        result.epgURLs = result.epgURLs.filter { seen.insert($0).inserted }
        return result
    }

    private static func attributes(in text: String) -> [String: String] {
        var out: [String: String] = [:]
        let ns = text as NSString
        for m in attrRegex.matches(in: text, range: NSRange(location: 0, length: ns.length)) {
            out[ns.substring(with: m.range(at: 1)).lowercased()] = ns.substring(with: m.range(at: 2))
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
        return (s, "")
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
    static let defaults: UserDefaults = demo ? (UserDefaults(suiteName: "local.iptvplayer.demo") ?? .standard) : .standard
    static let support: URL = {
        let dir = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
            .appendingPathComponent(demo ? "IPTVPlayer-demo" : "IPTVPlayer", isDirectory: true)
        try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        return dir
    }()
    static var playlistCache: URL { support.appendingPathComponent("playlist.m3u") }
    static var epgCache: URL { support.appendingPathComponent("epg.json") }
}
