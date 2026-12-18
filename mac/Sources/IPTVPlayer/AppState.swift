import AppKit
import UniformTypeIdentifiers

enum SidebarItem: Hashable {
    case all, favorites, group(String)
}

enum Prefs {
    static let source = "playlistSource"
    static let favorites = "favorites"
    static let lastChannel = "lastChannelURL"
    static let autoplay = "autoplayLast"
    static let epgEnabled = "epgEnabled"
    static let epgURL = "epgURL"
}

@MainActor
final class AppState: ObservableObject {
    @Published private(set) var channels: [Channel] = []
    @Published private(set) var groups: [String] = []
    @Published private(set) var groupCounts: [String: Int] = [:]
    @Published private(set) var playlistEPGURLs: [String] = []
    @Published private(set) var favorites: Set<String>
    @Published private(set) var current: Channel?
    @Published private(set) var isFullscreen = false
    @Published var listHidden = false

    /// Только видео, без списков: полный экран или скрытый вручную список (клавиша L).
    var playerOnly: Bool { isFullscreen || listHidden }
    @Published private(set) var isLoading = false
    @Published var loadError: String?
    @Published var showURLSheet = false
    @Published var sidebar: SidebarItem? = .all
    @Published var search = ""
    @Published var selectedID: Channel.ID? {
        didSet {
            guard let id = selectedID, id != current?.id, let ch = byID[id] else { return }
            play(ch)
        }
    }

    let engine = PlayerEngine()
    let epg = EPGStore()

    private var byID: [Channel.ID: Channel] = [:]
    private var keyMonitor: Any?
    private var started = false
    private let defaults = AppPaths.defaults

    init() {
        defaults.register(defaults: [Prefs.autoplay: true, Prefs.epgEnabled: true])
        favorites = Set(defaults.stringArray(forKey: Prefs.favorites) ?? [])
        let center = NotificationCenter.default
        center.addObserver(forName: NSWindow.didEnterFullScreenNotification, object: nil, queue: .main) { [weak self] _ in
            guard let self else { return }
            Task { @MainActor in self.isFullscreen = true }
        }
        center.addObserver(forName: NSWindow.didExitFullScreenNotification, object: nil, queue: .main) { [weak self] _ in
            guard let self else { return }
            Task { @MainActor in self.isFullscreen = false }
        }
    }

    var sourceURL: URL? { defaults.string(forKey: Prefs.source).flatMap(URL.init(string:)) }

    var sourceDescription: String {
        guard let url = sourceURL else { return tr("не выбран") }
        return url.isFileURL ? url.lastPathComponent : (url.host ?? url.absoluteString)
    }

    var visibleChannels: [Channel] {
        var list: [Channel]
        switch sidebar ?? .all {
        case .all: list = channels
        case .favorites: list = channels.filter { favorites.contains($0.key) }
        case .group(let g): list = channels.filter { $0.group == g }
        }
        let q = search.trimmingCharacters(in: .whitespaces)
        if !q.isEmpty { list = list.filter { $0.name.localizedCaseInsensitiveContains(q) } }
        return list
    }

    // MARK: - Плейлист

    func start() {
        guard !started else { return }
        started = true
        installKeyboardShortcuts()
        if let data = try? Data(contentsOf: AppPaths.playlistCache) {
            apply(M3UParser.parse(M3UParser.decode(data)), restoreLast: true)
        }
        epg.loadCache()   // refresh, запрошенный до окончания загрузки кэша, выполнится после неё
        if let src = sourceURL {
            Task { await load(from: src, isRefresh: true) }
        }
    }

    func reload() async {
        guard let src = sourceURL else { return }
        await load(from: src)
    }

    func load(from url: URL, isRefresh: Bool = false) async {
        isLoading = true
        defer { isLoading = false }
        do {
            let data: Data
            if url.isFileURL {
                data = try Data(contentsOf: url)
            } else {
                let (d, resp) = try await URLSession.shared.data(from: url)
                if let http = resp as? HTTPURLResponse, !(200..<300).contains(http.statusCode) {
                    throw LoadError.http(http.statusCode)
                }
                data = d
            }
            let playlist = await Task.detached { M3UParser.parse(M3UParser.decode(data)) }.value
            guard !playlist.channels.isEmpty else { throw LoadError.empty }
            try? data.write(to: AppPaths.playlistCache)
            defaults.set(url.absoluteString, forKey: Prefs.source)
            apply(playlist, restoreLast: current == nil)
        } catch {
            // При фоновом обновлении молча остаёмся на сохранённой копии.
            if isRefresh && !channels.isEmpty { return }
            loadError = error.localizedDescription
        }
    }

    func openFilePanel() {
        let panel = NSOpenPanel()
        panel.title = tr("Выберите плейлист")
        panel.allowedContentTypes = ["m3u", "m3u8"].compactMap { UTType(filenameExtension: $0) } + [.plainText]
        panel.allowsOtherFileTypes = true
        guard panel.runModal() == .OK, let url = panel.url else { return }
        Task { await load(from: url) }
    }

    private func apply(_ playlist: Playlist, restoreLast: Bool) {
        channels = playlist.channels
        byID = Dictionary(playlist.channels.map { ($0.id, $0) }, uniquingKeysWith: { a, _ in a })
        var order: [String] = []
        var counts: [String: Int] = [:]
        for ch in playlist.channels {
            if counts[ch.group] == nil { order.append(ch.group) }
            counts[ch.group, default: 0] += 1
        }
        groups = order
        groupCounts = counts
        playlistEPGURLs = playlist.epgURLs
        if case .group(let g)? = sidebar, counts[g] == nil { sidebar = .all }

        if let cur = current, let same = channels.first(where: { $0.key == cur.key }) {
            current = same
            selectedID = same.id
        } else if restoreLast, defaults.bool(forKey: Prefs.autoplay),
                  let last = defaults.string(forKey: Prefs.lastChannel),
                  let ch = channels.first(where: { $0.key == last }) {
            selectedID = ch.id
        }
        refreshEPG(force: false)
    }

    // MARK: - Воспроизведение

    func play(_ channel: Channel) {
        current = channel
        if selectedID != channel.id { selectedID = channel.id }
        defaults.set(channel.key, forKey: Prefs.lastChannel)
        engine.play(channel)
    }

    func retry() {
        engine.retry()
    }

    func stop() {
        engine.stop()
        current = nil
        selectedID = nil
    }

    func toggleFullscreen() {
        (NSApp.mainWindow ?? NSApp.keyWindow ?? NSApp.windows.first { $0.isVisible })?.toggleFullScreen(nil)
    }

    /// Пробел — пауза, F — полный экран, M — звук, Esc — выход из полного экрана.
    /// Не срабатывает, пока курсор в поле ввода (поиск, ссылка).
    private func installKeyboardShortcuts() {
        keyMonitor = NSEvent.addLocalMonitorForEvents(matching: .keyDown) { [weak self] event in
            guard let self,
                  event.modifierFlags.intersection([.command, .control, .option]).isEmpty,
                  !(event.window?.firstResponder is NSText),
                  event.window?.isSheet != true,
                  self.current != nil else { return event }
            switch (event.keyCode, event.charactersIgnoringModifiers?.lowercased()) {
            case (49, _): self.engine.togglePause()
            case (_, "f"), (_, "а"): self.toggleFullscreen()
            case (_, "m"), (_, "ь"): self.engine.isMuted.toggle()
            case (_, "l"), (_, "д"): self.listHidden.toggle()
            case (53, _) where self.isFullscreen: self.toggleFullscreen()
            default: return event
            }
            return nil
        }
    }

    func step(_ delta: Int) {
        let list = visibleChannels
        guard !list.isEmpty else { return }
        let idx = current.flatMap { c in list.firstIndex { $0.id == c.id } } ?? (delta > 0 ? -1 : list.count)
        let next = ((idx + delta) % list.count + list.count) % list.count
        play(list[next])
    }

    // MARK: - Избранное, EPG

    func isFavorite(_ ch: Channel) -> Bool { favorites.contains(ch.key) }

    func toggleFavorite(_ ch: Channel) {
        if favorites.remove(ch.key) == nil { favorites.insert(ch.key) }
        defaults.set(Array(favorites), forKey: Prefs.favorites)
    }

    func refreshEPG(force: Bool) {
        guard defaults.bool(forKey: Prefs.epgEnabled) else { return }
        let manual = (defaults.string(forKey: Prefs.epgURL) ?? "").trimmingCharacters(in: .whitespaces)
        let urls = manual.isEmpty
            ? playlistEPGURLs
            : manual.split(separator: ",").map { $0.trimmingCharacters(in: .whitespaces) }
        epg.refresh(urls: urls, force: force)
    }
}

enum LoadError: LocalizedError {
    case http(Int), empty

    var errorDescription: String? {
        switch self {
        case .http(let code): return String(format: tr("Сервер ответил ошибкой %d. Проверьте ссылку на плейлист."), code)
        case .empty: return tr("В плейлисте не найдено ни одного канала. Это точно файл M3U/M3U8?")
        }
    }
}
