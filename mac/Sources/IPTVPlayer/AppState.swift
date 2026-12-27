import SwiftUI
import ServiceManagement
import Combine
import UniformTypeIdentifiers

enum HomeLayout: String, CaseIterable {
    case menu = "MENU", grid = "GRID", tiles = "TILES", video = "VIDEO"

    var title: String {
        switch self {
        case .menu: return tr("Меню и превью")
        case .grid: return tr("Сетка")
        case .tiles: return tr("Плитки")
        case .video: return tr("Сразу видео")
        }
    }
}

/// Настройки. Ключи версии 1.2 (autoplayLast, epgURL, updateAutoCheck) читаются как раньше; новые ключи v1.3 (updFreq, menuSize, panelAlpha) имеют значение по умолчанию.
struct Settings: Equatable {
    var layout = HomeLayout.menu
    var accent = 0
    var startLast = true
    var hideAdult = true
    var bufferSec = 20
    var audioLang = ""
    var aspect = Aspect.fit
    var seekStep = 30
    var epgURL = ""
    var idleOn = true
    var idleMin = 180
    var softVideo = false
    var gridCols = 8
    var level = true
    /// Автопроверка обновлений. Без ключа «updFreq» берётся ключ v1.2 «updateAutoCheck»: вкл — раз в сутки, выкл — выкл.
    var updFreq = UpdFreq.daily
    /// Размер боковых панелей: 0 — большой, 1 — стандартный, 2 — малый.
    var menuSize = 0
    /// Прозрачность панелей: 0 — непрозрачные, 1 — 25 %, 2 — 50 %, 3 — прозрачные.
    var panelAlpha = 0
    /// Камера наблюдения: кнопка «Камера» в плеере и её раздел настроек. Выключено — кнопки нет.
    var camOn = true
    var lang = Lang.en

    static func load(_ d: UserDefaults) -> Settings {
        var s = Settings()
        func int(_ k: String, _ def: Int) -> Int { d.object(forKey: k) == nil ? def : d.integer(forKey: k) }
        func bool(_ k: String, _ def: Bool) -> Bool { d.object(forKey: k) == nil ? def : d.bool(forKey: k) }
        s.layout = HomeLayout(rawValue: d.string(forKey: "layout") ?? "") ?? s.layout
        s.accent = min(accents.count - 1, max(0, int("accent", s.accent)))
        s.startLast = bool("autoplayLast", s.startLast)
        s.hideAdult = bool("hideAdult", s.hideAdult)
        s.bufferSec = int("buffer", s.bufferSec)
        s.audioLang = d.string(forKey: "audioLang") ?? ""
        s.aspect = Aspect(rawValue: d.string(forKey: "aspect") ?? "") ?? s.aspect
        s.seekStep = int("seek", s.seekStep)
        s.epgURL = d.string(forKey: "epgURL") ?? ""
        s.idleOn = bool("idleOn", s.idleOn)
        s.idleMin = int("idleMin", s.idleMin)
        s.softVideo = bool("softVideo", s.softVideo)
        s.gridCols = int("gridCols", s.gridCols)
        s.level = bool("level", s.level)
        s.updFreq = UpdFreq(rawValue: d.string(forKey: "updFreq") ?? "") ?? (bool(UpdateCheck.autoKey, true) ? .daily : .off)
        s.menuSize = min(2, max(0, int("menuSize", s.menuSize)))
        s.panelAlpha = min(3, max(0, int("panelAlpha", s.panelAlpha)))
        s.camOn = bool("camOn", s.camOn)
        s.lang = Lang(stored: d.string(forKey: "lang"))
        return s
    }

    func save(_ d: UserDefaults) {
        d.set(layout.rawValue, forKey: "layout")
        d.set(accent, forKey: "accent")
        d.set(startLast, forKey: "autoplayLast")
        d.set(hideAdult, forKey: "hideAdult")
        d.set(bufferSec, forKey: "buffer")
        d.set(audioLang, forKey: "audioLang")
        d.set(aspect.rawValue, forKey: "aspect")
        d.set(seekStep, forKey: "seek")
        d.set(epgURL, forKey: "epgURL")
        d.set(idleOn, forKey: "idleOn")
        d.set(idleMin, forKey: "idleMin")
        d.set(softVideo, forKey: "softVideo")
        d.set(gridCols, forKey: "gridCols")
        d.set(level, forKey: "level")
        d.set(updFreq.rawValue, forKey: "updFreq")
        d.set(updFreq != .off, forKey: UpdateCheck.autoKey)
        d.set(menuSize, forKey: "menuSize")
        d.set(panelAlpha, forKey: "panelAlpha")
        d.set(camOn, forKey: "camOn")
        d.set(lang.rawValue, forKey: "lang")
    }

    /// Масштаб боковых панелей и меню плеера (как menuScales в Android).
    var menuScale: CGFloat { [1, 0.85, 0.72][min(2, max(0, menuSize))] }
    /// Непрозрачность фона панелей плеера (как panelAlphas в Android).
    var panelOpacity: Double { [1, 0.75, 0.5, 0.25][min(3, max(0, panelAlpha))] }

    var engineConfig: PlayerEngine.Config {
        PlayerEngine.Config(bufferSec: bufferSec, audioLang: audioLang, aspect: aspect, softVideo: softVideo, level: level)
    }
}

enum Screen: Hashable {
    case home, player, guide(archiveOnly: Bool, channelID: String?), search, sources, add(SourceType), settings
}

/// Меню настроек справа в плеере.
enum Sheet { case menu, audio, subs, quality, format, engine, timer, buffer }

/// Предыдущий канал по списку недавних (первым в нём стоит текущий); каналы не из открытого плейлиста пропускаем.
func previousChannel(_ recent: [String], current: String?, exists: (String) -> Bool) -> String? {
    recent.first { $0 != current && exists($0) }
}

/// Формат по каналам: строки «FIT\t<id канала>», не больше 500 (как ChannelAspects в Android).
enum ChannelAspects {
    static let max = 500

    static func read(_ text: String?) -> [String: Aspect] {
        var m: [String: Aspect] = [:]
        for line in (text ?? "").split(separator: "\n", omittingEmptySubsequences: true) {
            let parts = line.split(separator: "\t", maxSplits: 1, omittingEmptySubsequences: false)
            guard parts.count == 2, let a = Aspect(rawValue: String(parts[0])), !parts[1].isEmpty else { continue }
            m[String(parts[1])] = a
        }
        return m
    }

    /// Порядок записи не важен для чтения; при переполнении убираем лишние.
    static func write(_ m: [String: Aspect]) -> String {
        m.map { "\($0.value.rawValue)\t\($0.key)" }.sorted().joined(separator: "\n")
    }

    static func with(_ m: [String: Aspect], _ id: String, _ a: Aspect?) -> [String: Aspect] {
        var out = m
        out[id] = nil
        if let a, !id.contains("\n") { out[id] = a }
        while out.count > max, let k = out.keys.first(where: { $0 != id }) { out[k] = nil }
        return out
    }
}

/// Группа каналов на экране; key не зависит от языка.
struct ChannelGroup: Identifiable {
    let key: String
    let channels: [Channel]
    var id: String { key }

    static let all = "\u{1}all", fav = "\u{1}fav", hist = "\u{1}hist"

    var title: String {
        switch key {
        case Self.all: return tr("Все каналы")
        case Self.fav: return tr("Избранное")
        case Self.hist: return tr("Недавние")
        case "": return tr("Без группы")
        default: return key
        }
    }
}

let bufferSizes = [5, 10, 20, 40, 60]
let idleTimes = [30, 60, 90, 120, 180, 240, 360]
let seekSteps = [10, 30, 60, 300]

@MainActor
final class AppState: ObservableObject {
    @Published private(set) var settings: Settings
    let engine = PlayerEngine()
    let cam = Cam()
    let epg = EPGStore()
    /// Пульт на телефоне (страница в браузере телефона).
    let remote = Remote()
    /// Программа приходит позже канала, запущенного при старте, поэтому плеер получает её при каждом обновлении.
    private var epgWatch: AnyCancellable?

    // навигация
    @Published private(set) var stack: [Screen] = [.home]
    var screen: Screen { stack.last ?? .home }
    @Published var panelOpen = false
    @Published var sheet: Sheet?
    @Published var bar = true
    @Published private(set) var barPoke = 0
    @Published var digits = ""
    @Published var settingsSection: Int?
    @Published var previewRect: CGRect = .zero
    @Published private(set) var isFullscreen = false
    @Published private(set) var toast: String?
    @Published var dropTargeted = false

    // данные
    @Published private(set) var sources: [Source] = []
    @Published private(set) var activeID: String?
    @Published private(set) var channels: [Channel] = []
    @Published private(set) var ready = false
    @Published private(set) var favorites: [String]
    @Published private(set) var recent: [String]
    @Published private(set) var groupKey: String
    @Published private(set) var groups: [ChannelGroup] = []
    @Published private(set) var visible: [Channel] = []
    @Published private(set) var epgURLs: [String] = []
    @Published private(set) var now = Date()
    @Published private(set) var idleLeft: Int?
    @Published private(set) var loading = false
    /// Подсвеченный канал на главном экране (стрелки ↑/↓).
    @Published var cursor: String?

    /// Формат картинки по каналам, выбранный в плеере.
    @Published private(set) var aspects: [String: Aspect]
    private var byID: [String: Channel] = [:]
    private let defaults = AppPaths.defaults
    private var started = false
    private var monitors: [Any] = []
    private var lastTouch = Date()
    private var toastTask: Task<Void, Never>?
    private var barTask: Task<Void, Never>?
    private var digitsTask: Task<Void, Never>?
    private var awake: NSObjectProtocol?

    private static let adult = try! NSRegularExpression(pattern: #"взросл|доросл|18\+|\bxxx\b|adult|эроти|еротик"#, options: .caseInsensitive)

    init() {
        settings = Settings.load(AppPaths.defaults)
        favorites = Self.readList(AppPaths.defaults, "fav")
        recent = Self.readList(AppPaths.defaults, "recent")
        aspects = ChannelAspects.read(AppPaths.defaults.string(forKey: "aspectBy"))
        groupKey = AppPaths.defaults.string(forKey: "group") ?? ChannelGroup.all
        Lang.current = settings.lang
        engine.config = { [weak self] in
            guard let self else { return Settings().engineConfig }
            var c = self.settings.engineConfig
            c.aspect = self.aspectOf(self.engine.channel)
            return c
        }
        sources = readSources()
        activeID = defaults.string(forKey: "active")
        let center = NotificationCenter.default
        center.addObserver(forName: NSWindow.didEnterFullScreenNotification, object: nil, queue: .main) { [weak self] _ in
            guard let self else { return }
            Task { @MainActor in self.isFullscreen = true }
        }
        center.addObserver(forName: NSWindow.didExitFullScreenNotification, object: nil, queue: .main) { [weak self] _ in
            guard let self else { return }
            Task { @MainActor in self.isFullscreen = false }
        }
        center.addObserver(forName: NSApplication.didBecomeActiveNotification, object: nil, queue: .main) { [weak self] _ in
            guard let self else { return }
            Task { @MainActor in if self.started { UpdateCheck.auto(self.settings.updFreq, cold: false) } }
        }
        epgWatch = epg.$data.dropFirst().receive(on: RunLoop.main).sink { [weak self] _ in
            guard let self, let ch = self.engine.channel else { return }
            self.engine.programs = self.epg.programmes(for: ch)
        }
    }

    var group: ChannelGroup { groups.first { $0.key == groupKey } ?? groups.first { $0.key == ChannelGroup.all } ?? ChannelGroup(key: ChannelGroup.all, channels: []) }
    var accent: Color { accents[min(accents.count - 1, max(0, settings.accent))] }
    var current: Channel? { engine.channel }
    var activeSource: Source? { sources.first { $0.id == activeID } }
    /// Экран с видео на всё окно: плеер или главный экран «Сразу видео».
    var bare: Bool { screen == .player || (screen == .home && settings.layout == .video) }

    func channel(_ id: String?) -> Channel? { id.flatMap { byID[$0] } }
    func nowOn(_ ch: Channel) -> Programme? { epg.programme(for: ch, at: now) }
    func logo(_ ch: Channel) -> URL? { epg.logo(for: ch) }
    func isFavorite(_ ch: Channel) -> Bool { favorites.contains(ch.id) }

    /// Формат для канала: выбранный для него в плеере, иначе общий из настроек.
    func aspectOf(_ ch: Channel?) -> Aspect { ch.flatMap { aspects[$0.id] } ?? settings.aspect }
    func ownAspect(_ ch: Channel?) -> Aspect? { ch.flatMap { aspects[$0.id] } }
    /// a = nil — канал снова берёт общий формат.
    func setAspect(_ ch: Channel, _ a: Aspect?) {
        aspects = ChannelAspects.with(aspects, ch.id, a)
        defaults.set(ChannelAspects.write(aspects), forKey: "aspectBy")
        if engine.channel?.id == ch.id { engine.applyAspect() }
    }

    // MARK: - Запуск

    func start() {
        guard !started else { return }
        started = true
        installMonitors()
        engine.rebuild()
        migrateLegacySource()
        epg.loadCache()
        remote.attach(self)
        Task { await openActive(first: true) }
        Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { [weak self] _ in
            guard let self else { return }
            Task { @MainActor in self.everySecond() }
        }
    }

    private func everySecond() {
        let t = Date()
        if Int(t.timeIntervalSince1970) / 10 != Int(now.timeIntervalSince1970) / 10 { now = t }
        checkIdle()
        keepAwake(engine.channel != nil && !engine.paused)
    }

    /// Пока идёт просмотр, экран не гаснет.
    private func keepAwake(_ on: Bool) {
        if on, awake == nil {
            awake = ProcessInfo.processInfo.beginActivity(options: [.idleDisplaySleepDisabled, .userInitiated], reason: "Playback")
        } else if !on, let a = awake {
            ProcessInfo.processInfo.endActivity(a)
            awake = nil
        }
    }

    // MARK: - Навигация

    func go(_ s: Screen) {
        if s == .player { panelOpen = false; sheet = nil; showBar() }
        guard screen != s else { return }
        if s == .player { stack.removeAll { $0 == .player } }
        stack.append(s)
    }

    @discardableResult
    func back() -> Bool {
        guard stack.count > 1 else { return false }
        stack.removeLast()
        return true
    }

    func home() { stack = [.home] }

    func openSettings(section: Int? = nil) {
        settingsSection = section
        if case .settings = screen { return }
        go(.settings)
    }

    /// Кнопка «Подключить пульт»: включить пульт и открыть его раздел настроек сразу с QR-кодом.
    func openRemote() {
        if !remote.on { remote.set(true) }
        remote.qrNow = true
        openSettings(section: Remote.section)
    }

    func say(_ text: String) {
        toast = text
        toastTask?.cancel()
        toastTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: 4_000_000_000)
            guard !Task.isCancelled else { return }
            self?.toast = nil
        }
    }

    /// Панель плеера: показать и запустить отсчёт до скрытия (5 с).
    func showBar() {
        bar = true
        barPoke += 1
        barTask?.cancel()
        barTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: 5_000_000_000)
            guard let self, !Task.isCancelled else { return }
            if self.sheet == nil && !self.engine.paused && self.engine.channel != nil {
                self.bar = false
                if self.isFullscreen { NSCursor.setHiddenUntilMouseMoves(true) }
            }
        }
    }

    func hideBar() {
        barTask?.cancel()
        bar = false
    }

    func toggleFullscreen() {
        window?.toggleFullScreen(nil)
    }

    /// Кнопка «На весь экран»: плеер на всё окно и полноэкранный режим macOS.
    func fullScreen() {
        go(.player)
        if !isFullscreen { toggleFullscreen() }
    }

    private var window: NSWindow? {
        NSApp.mainWindow ?? NSApp.keyWindow ?? NSApp.windows.first { $0.isVisible && $0.canBecomeMain }
    }

    // MARK: - Просмотр

    func play(_ ch: Channel, immediate: Bool = true) {
        engine.open(ch, immediate: immediate)
        remember(ch)
    }

    func playArchive(_ ch: Channel, _ p: Programme) {
        engine.openArchive(ch, at: p.start.timeIntervalSince1970)
        engine.programs = epg.programmes(for: ch)
        remember(ch)
        go(.player)
    }

    /// Открыть канал: первый щелчок включает его в превью, второй — на всё окно.
    func open(_ ch: Channel) {
        cursor = ch.id
        if current?.id == ch.id { go(.player) } else { play(ch) }
    }

    func stop() {
        engine.stop()
    }

    private func remember(_ ch: Channel) {
        cursor = ch.id
        engine.programs = epg.programmes(for: ch)
        recent = Array(([ch.id] + recent.filter { $0 != ch.id }).prefix(40))
        writeList("recent", recent)
        rebuildGroups()
    }

    func step(_ d: Int) {
        guard let cur = current else {
            if let first = group.channels.first ?? visible.first { play(first) }
            return
        }
        let g = group.channels
        let list = g.contains { $0.id == cur.id } && groupKey != ChannelGroup.hist ? g : visible
        guard !list.isEmpty else { return }
        let i = list.firstIndex { $0.id == cur.id }
        let next = ((i.map { $0 + d } ?? 0) % list.count + list.count) % list.count
        play(list[next], immediate: false)
    }

    func byNumber(_ n: Int) {
        if let ch = visible.first(where: { $0.num == n }) { play(ch) }
    }

    /// Кнопка «Возврат»: канал, который смотрели перед текущим. Повторное нажатие возвращает обратно.
    func previous() {
        guard let ch = channel(previousChannel(recent, current: current?.id) { self.byID[$0] != nil }) else {
            say(tr("Предыдущего канала нет"))
            return
        }
        play(ch)
    }

    func toggleFavorite(_ ch: Channel) {
        if let i = favorites.firstIndex(of: ch.id) { favorites.remove(at: i) } else { favorites.append(ch.id) }
        writeList("fav", favorites)
        rebuildGroups()
    }

    func selectGroup(_ key: String) {
        groupKey = key
        defaults.set(key, forKey: "group")
    }

    func changeVolume(_ dir: Int) {
        engine.volume = min(125, max(0, engine.volume + Double(dir * 5)))
        say(tr("Громкость") + ": \(Int(engine.volume))%")
    }

    // MARK: - Остановка при бездействии

    /// Любая клавиша, движение или щелчок мыши. Возвращает true, если нажатие только закрыло предупреждение.
    @discardableResult
    func touch() -> Bool {
        lastTouch = Date()
        let shown = idleLeft != nil
        idleLeft = nil
        return shown
    }

    private func checkIdle() {
        guard settings.idleOn, engine.channel != nil else { idleLeft = nil; return }
        let left = settings.idleMin * 60 - Int(Date().timeIntervalSince(lastTouch))
        if left <= 0 {
            idleLeft = nil
            engine.stop()
            home()
            panelOpen = settings.layout == .video
            say(tr("Просмотр остановлен: не было активности"))
        } else {
            idleLeft = left <= 60 ? left : nil
        }
    }

    // MARK: - Плейлисты

    private func openActive(first: Bool = false) async {
        guard let s = sources.first(where: { $0.id == activeID }) ?? sources.first else {
            apply(Playlist())
            ready = true
            return
        }
        if activeID != s.id { setActive(s.id) }
        let file = AppPaths.playlist(s.id)
        let playlist = await Task.detached { M3UParser.parse((try? Links.read(file: file)) ?? "") }.value
        apply(playlist)
        ready = true
        if first {
            migrateLegacyFavorites()
            if settings.startLast || settings.layout == .video, let ch = channel(recent.first) { play(ch) }
            // ссылку провайдера обновляем раз в сутки, в фоне
            if !s.url.isEmpty, Date().timeIntervalSince(s.updatedAt) > 24 * 3600 {
                Task { try? await refresh(s) }
            }
        }
        updateEPG(force: false)
    }

    private func apply(_ playlist: Playlist) {
        channels = playlist.channels
        epgURLs = playlist.epgURLs
        rebuildGroups()
    }

    private func rebuildGroups() {
        let vis = settings.hideAdult ? channels.filter { ch in
            Self.adult.firstMatch(in: ch.group, range: NSRange(ch.group.startIndex..., in: ch.group)) == nil
        } : channels
        visible = vis
        byID = Dictionary(vis.map { ($0.id, $0) }, uniquingKeysWith: { a, _ in a })
        var order: [String] = []
        var byGroup: [String: [Channel]] = [:]
        for ch in vis {
            if byGroup[ch.group] == nil { order.append(ch.group) }
            byGroup[ch.group, default: []].append(ch)
        }
        groups = [ChannelGroup(key: ChannelGroup.fav, channels: favorites.compactMap { byID[$0] }),
                  ChannelGroup(key: ChannelGroup.hist, channels: recent.compactMap { byID[$0] }),
                  ChannelGroup(key: ChannelGroup.all, channels: vis)]
            + order.map { ChannelGroup(key: $0, channels: byGroup[$0] ?? []) }
    }

    func openSource(_ s: Source) {
        engine.stop()
        setActive(s.id)
        selectGroup(ChannelGroup.all)
        home()
        Task { await openActive() }
    }

    /// Добавляет плейлист по ссылке. Возвращает текст ошибки или nil.
    func addLink(_ link: String, name: String) async -> String? {
        await guarded {
            let text = try await Links.load(link)
            let host = Links.candidates(link).first.flatMap { URL(string: $0)?.host } ?? "IPTV"
            try await self.addText(text, name: name.trimmingCharacters(in: .whitespaces).isEmpty ? host : name, type: .link,
                                   url: link.trimmingCharacters(in: .whitespacesAndNewlines))
        }
    }

    func addFile(_ url: URL) async -> String? {
        await guarded {
            let text = try await Task.detached { try Links.read(file: url) }.value
            let name = url.deletingPathExtension().lastPathComponent
            try await self.addText(text, name: name.isEmpty ? "IPTV" : name, type: .file, url: "")
        }
    }

    func openFilePanel() {
        let panel = NSOpenPanel()
        panel.title = tr("Выберите плейлист")
        panel.allowedContentTypes = ["m3u", "m3u8"].compactMap { UTType(filenameExtension: $0) } + [.plainText]
        panel.allowsOtherFileTypes = true
        guard panel.runModal() == .OK, let url = panel.url else { return }
        addFromUI { await self.addFile(url) }
    }

    /// Запуск добавления из меню или перетаскивания: ошибка показывается внизу окна.
    func addFromUI(_ f: @escaping () async -> String?) {
        loading = true
        Task {
            if let error = await f() { say(error) }
            loading = false
        }
    }

    private func guarded(_ block: () async throws -> Void) async -> String? {
        do {
            try await block()
            return nil
        } catch let e as LinkError {
            return e.localizedDescription
        } catch {
            return tr("Не удалось соединиться. Проверьте интернет и ссылку")
        }
    }

    private func addText(_ text: String, name: String, type: SourceType, url: String) async throws {
        let n = await Task.detached { M3UParser.parse(text).channels.count }.value
        guard n > 0 else { throw M3UParser.looksLikePlaylist(text) ? LinkError.empty : LinkError.notPlaylist }
        let id = String(Int(Date().timeIntervalSince1970 * 1000), radix: 36)
        try text.write(to: AppPaths.playlist(id), atomically: true, encoding: .utf8)
        sources.append(Source(id: id, name: String(name.prefix(60)), type: type, url: url, updatedAt: Date(), count: n))
        writeSources()
        engine.stop()
        setActive(id)
        selectGroup(ChannelGroup.all)
        await openActive()
        home()
        say("\(name): \(channelsText(n))")
    }

    private func refresh(_ s: Source) async throws {
        let text = try await Links.load(s.url)
        let n = await Task.detached { M3UParser.parse(text).channels.count }.value
        guard n > 0 else { throw LinkError.empty }
        try text.write(to: AppPaths.playlist(s.id), atomically: true, encoding: .utf8)
        if let i = sources.firstIndex(where: { $0.id == s.id }) {
            sources[i].updatedAt = Date()
            sources[i].count = n
        }
        writeSources()
        if s.id == activeID { await openActive() }
    }

    func refreshSource(_ s: Source) {
        say(tr("Загружаю плейлист…"))
        Task {
            if let error = await guarded({ try await self.refresh(s) }) {
                say(error)
            } else {
                say("\(s.name): \(channelsText(sources.first { $0.id == s.id }?.count ?? 0))")
            }
        }
    }

    func refreshActive() {
        if let s = activeSource, !s.url.isEmpty { refreshSource(s) }
    }

    func deleteSource(_ s: Source) {
        try? FileManager.default.removeItem(at: AppPaths.playlist(s.id))
        sources.removeAll { $0.id == s.id }
        writeSources()
        if activeID == s.id {
            engine.stop()
            activeID = nil
            defaults.removeObject(forKey: "active")
            Task { await openActive() }
        }
    }

    private func setActive(_ id: String) {
        activeID = id
        defaults.set(id, forKey: "active")
    }

    // MARK: - Программа передач

    var epgStatus: String { epg.status }

    func updateEPG(force: Bool) {
        guard !channels.isEmpty else { return }
        let manual = settings.epgURL.trimmingCharacters(in: .whitespaces)
        let urls = manual.isEmpty ? epgURLs : Array(Links.candidates(manual).prefix(1))
        let days = channels.map(\.archiveDays).max() ?? 0
        epg.refresh(urls: urls, back: TimeInterval(days * 86400), force: force)
    }

    // MARK: - Настройки

    func update(_ f: (inout Settings) -> Void) {
        let old = settings
        var s = old
        f(&s)
        guard s != old else { return }
        settings = s
        s.save(defaults)
        if old.layout != s.layout { panelOpen = s.layout == .video && engine.channel == nil }
        if old.lang != s.lang { Lang.current = s.lang }
        if old.hideAdult != s.hideAdult { rebuildGroups() }
        if old.bufferSec != s.bufferSec || old.audioLang != s.audioLang || old.softVideo != s.softVideo || old.level != s.level {
            engine.rebuild()
        }
        if old.aspect != s.aspect { engine.applyAspect() }
        if old.epgURL != s.epgURL { updateEPG(force: true) }
        if old.camOn && !s.camOn { cam.close() }
    }

    /// Открывать приложение при входе в систему (на Android — автозапуск приставки).
    var openAtLogin: Bool {
        get { SMAppService.mainApp.status == .enabled }
        set {
            do {
                if newValue { try SMAppService.mainApp.register() } else { try SMAppService.mainApp.unregister() }
            } catch {
                say(tr("macOS не разрешила вход в систему для приложения. Проверьте «Системные настройки» → «Основные» → «Объекты входа»"))
            }
            objectWillChange.send()
        }
    }

    // MARK: - Хранение

    private static func readList(_ d: UserDefaults, _ key: String) -> [String] {
        guard let s = d.string(forKey: key), let data = s.data(using: .utf8),
              let list = try? JSONDecoder().decode([String].self, from: data) else { return [] }
        return list
    }

    private func writeList(_ key: String, _ list: [String]) {
        if let data = try? JSONEncoder().encode(list) { defaults.set(String(decoding: data, as: UTF8.self), forKey: key) }
    }

    private func readSources() -> [Source] {
        guard let data = defaults.data(forKey: "sources"), let list = try? JSONDecoder().decode([Source].self, from: data) else { return [] }
        return list
    }

    private func writeSources() {
        if let data = try? JSONEncoder().encode(sources) { defaults.set(data, forKey: "sources") }
    }

    /// Версия 1.2 хранила один плейлист: переносим его в список, чтобы ничего не пропало.
    private func migrateLegacySource() {
        guard sources.isEmpty, let src = defaults.string(forKey: "playlistSource").flatMap(URL.init(string:)),
              let text = try? Links.read(file: AppPaths.legacyPlaylist) else { return }
        let n = M3UParser.parse(text).channels.count
        guard n > 0 else { return }
        let id = String(Int(Date().timeIntervalSince1970 * 1000), radix: 36)
        guard (try? text.write(to: AppPaths.playlist(id), atomically: true, encoding: .utf8)) != nil else { return }
        let name = src.isFileURL ? src.deletingPathExtension().lastPathComponent : (src.host ?? "IPTV")
        sources = [Source(id: id, name: name, type: src.isFileURL ? .file : .link, url: src.isFileURL ? "" : src.absoluteString,
                          updatedAt: Date(), count: n)]
        writeSources()
        setActive(id)
        defaults.removeObject(forKey: "playlistSource")
        try? FileManager.default.removeItem(at: AppPaths.legacyPlaylist)
    }

    /// В версии 1.2 избранное и последний канал хранились по ссылке на поток.
    private func migrateLegacyFavorites() {
        let oldFav = defaults.stringArray(forKey: "favorites") ?? []
        let oldLast = defaults.string(forKey: "lastChannelURL")
        guard !oldFav.isEmpty || oldLast != nil else { return }
        let byURL = Dictionary(channels.map { ($0.url, $0.id) }, uniquingKeysWith: { a, _ in a })
        for u in oldFav { if let id = byURL[u], !favorites.contains(id) { favorites.append(id) } }
        if let u = oldLast, let id = byURL[u], recent.isEmpty { recent = [id] }
        writeList("fav", favorites)
        writeList("recent", recent)
        defaults.removeObject(forKey: "favorites")
        defaults.removeObject(forKey: "lastChannelURL")
        rebuildGroups()
    }

    // MARK: - Клавиатура и мышь

    private func installMonitors() {
        monitors.append(NSEvent.addLocalMonitorForEvents(matching: [.mouseMoved, .leftMouseDown, .rightMouseDown, .scrollWheel]) { [weak self] e in
            guard let self else { return e }
            if self.touch(), e.type == .leftMouseDown { return nil }
            return e
        } as Any)
        monitors.append(NSEvent.addLocalMonitorForEvents(matching: .keyDown) { [weak self] e in
            guard let self else { return e }
            if self.touch() { return nil }
            return self.handleKey(e) ? nil : e
        } as Any)
    }

    /// Клавиши без ⌘. Сочетания с ⌘ — в меню (App.swift). Пока курсор в поле ввода, клавиши не перехватываются.
    func handleKey(_ e: NSEvent) -> Bool {
        let mods = e.modifierFlags.intersection([.command, .control, .option])
        if e.window?.firstResponder is NSText || e.window?.isSheet == true || mods.contains(.command) || mods.contains(.control) {
            return false
        }
        let option = mods.contains(.option)
        let key = e.charactersIgnoringModifiers?.lowercased() ?? ""
        let code = e.keyCode
        let inPlayer = bare

        if code == 53 { return escape() }
        if let n = Int(key), key.count == 1, !option, sheet == nil, !panelOpen {
            if digits.count < 4 { digits += "\(n)" }
            digitsTask?.cancel()
            digitsTask = Task { [weak self] in
                try? await Task.sleep(nanoseconds: 1_500_000_000)
                guard let self, !Task.isCancelled else { return }
                // одиночный «0» — возврат к прошлому каналу: номера каналов начинаются с 1
                if self.digits == "0" { self.previous() } else if let n = Int(self.digits) { self.byNumber(n) }
                self.digits = ""
            }
            return true
        }
        switch (code, key) {
        case (126, _) where option, (_, "+"), (_, "="): changeVolume(1)
        case (125, _) where option, (_, "-"): changeVolume(-1)
        case (49, _) where current != nil: engine.togglePause(); if inPlayer { showBar() }
        case (_, "f"), (_, "а"): toggleFullscreen()
        case (_, "m"), (_, "ь"): engine.isMuted.toggle()
        case (_, "l"), (_, "д"): list()
        case (_, "g"), (_, "п"): go(.guide(archiveOnly: false, channelID: current?.id))
        default:
            return inPlayer ? playerKey(code) : homeKey(code)
        }
        return true
    }

    private func playerKey(_ code: UInt16) -> Bool {
        guard sheet == nil, !panelOpen else { return false }
        let seek = TimeInterval(settings.seekStep)
        switch code {
        case 126: step(1)
        case 125: step(-1)
        case 124: engine.seekBy(seek); showBar()
        case 123: engine.seekBy(-seek); showBar()
        case 36, 76: if bar { return false } else { showBar() }
        case 51: previous()  // Backspace, как Keys.remote на компьютерах (KEYCODE_LAST_CHANNEL)
        default: return false
        }
        return true
    }

    /// Главный экран: ↑/↓ — канал в списке, ←/→ — группа, Return — включить.
    private func homeKey(_ code: UInt16) -> Bool {
        guard screen == .home else { return false }
        let list = group.channels
        switch code {
        case 125, 126:
            guard !list.isEmpty else { return false }
            let i = list.firstIndex { $0.id == (cursor ?? current?.id) }
            let next = i.map { min(list.count - 1, max(0, $0 + (code == 125 ? 1 : -1))) } ?? 0
            cursor = list[next].id
        case 123, 124:
            let keys = groups.filter { $0.key != ChannelGroup.fav && $0.key != ChannelGroup.hist }.map(\.key)
            guard let i = keys.firstIndex(of: groupKey) ?? keys.firstIndex(of: ChannelGroup.all) else { return false }
            selectGroup(keys[min(keys.count - 1, max(0, i + (code == 124 ? 1 : -1)))])
        case 36, 76:
            guard let ch = channel(cursor) ?? current else { return false }
            open(ch)
        default:
            return false
        }
        return true
    }

    /// Esc: закрыть меню или панель, выйти из полноэкранного режима, затем — назад.
    private func escape() -> Bool {
        if sheet != nil { sheet = sheet == .menu ? nil : .menu; return true }
        if panelOpen { panelOpen = false; return true }
        // камера на весь экран: Esc возвращает канал на весь экран
        if bare && cam.shown && cam.swapped { cam.swap(); return true }
        if isFullscreen { toggleFullscreen(); return true }
        if bare && bar && screen == .home { hideBar(); return true }
        return back()
    }

    /// Кнопка «Список»: на главном экране «Сразу видео» — панель каналов, иначе — главный экран.
    func list() {
        if settings.layout == .video { home(); panelOpen = true } else if screen == .player { home() } else { go(.player) }
    }

    /// Файл, брошенный на окно.
    func drop(_ urls: [URL]) {
        guard let url = urls.first(where: { ["m3u", "m3u8", "txt"].contains($0.pathExtension.lowercased()) }) ?? urls.first else { return }
        addFromUI { await self.addFile(url) }
    }
}
