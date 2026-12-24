import AppKit
import VLCKit

enum Aspect: String, CaseIterable {
    case fit = "FIT", fill = "FILL", zoom = "ZOOM", r16x9 = "R16_9", r4x3 = "R4_3"

    var title: String {
        switch self {
        case .fit: return tr("По размеру экрана")
        case .fill: return tr("Растянуть")
        case .zoom: return tr("Увеличить с обрезкой")
        case .r16x9: return "16:9"
        case .r4x3: return "4:3"
        }
    }
}

enum TrackKind { case audio, text, video }

struct Track: Identifiable, Hashable {
    let id: Int32
    let label: String
    let selected: Bool
}

/// Просмотр через встроенный движок VLC: эфир, архив, пауза, перемотка.
/// Главная величина — lag: насколько картинка отстаёт от настоящего времени.
@MainActor
final class PlayerEngine: NSObject, ObservableObject {
    struct Config: Equatable {
        var bufferSec = 20
        var audioLang = ""
        var aspect = Aspect.fit
        var softVideo = false
        var level = true
    }

    @Published private(set) var channel: Channel?
    @Published private(set) var paused = false
    @Published private(set) var buffering = false
    @Published private(set) var archive = false
    @Published private(set) var message: String?
    /// Время картинки, секунды Unix.
    @Published private(set) var contentSec = Date().timeIntervalSince1970
    @Published private(set) var vodPos: TimeInterval = 0
    @Published private(set) var vodDur: TimeInterval = 0
    @Published private(set) var pendingSeek: TimeInterval = 0
    /// «1920×1080 · H264»
    @Published private(set) var info = ""
    @Published private(set) var tracksVersion = 0
    @Published var programs: [Programme] = []
    @Published var volume: Double {
        didSet {
            applyVolume()
            AppPaths.defaults.set(volume, forKey: Self.volumeKey)
        }
    }
    /// IPTV_SILENT=1 в демо-режиме: звук выключен всегда, дорожки остаются в списке.
    static let silent = AppPaths.demo && ProcessInfo.processInfo.environment["IPTV_SILENT"] == "1"

    @Published var isMuted = silent {
        didSet { player.audio?.isMuted = isMuted || Self.silent }
    }

    let videoView: VLCVideoView
    let engineName = "VLC"
    var config: () -> Config = { Config() }

    private var player: VLCMediaPlayer
    private var playerLevel: Bool
    private var lag: TimeInterval = 0
    private var started = false
    private var startAt = Date()
    private var retries = 0
    /// Поток запущен и ещё не показал первый кадр.
    private var waiting = false
    private var pausedAt = Date()
    private var lastTick = Date()
    private var lastTime: Int32 = -1
    private var lastTimeAt = Date()
    private var tasks: [Task<Void, Never>] = []
    private var seekTask: Task<Void, Never>?
    private var ticker: Timer?

    private static let volumeKey = "volume"
    /// Записи ближе минуты к эфиру у сервера ещё нет.
    private static let minLag: TimeInterval = 60

    override init() {
        AppPaths.defaults.register(defaults: [Self.volumeKey: 100.0])
        volume = AppPaths.defaults.double(forKey: Self.volumeKey)
        videoView = VLCVideoView(frame: NSRect(x: 0, y: 0, width: 640, height: 360))
        videoView.backColor = .black
        videoView.autoresizingMask = [.width, .height]
        playerLevel = false
        player = VLCMediaPlayer(videoView: videoView)
        super.init()
        player.delegate = self
        videoView.postsFrameChangedNotifications = true
        NotificationCenter.default.addObserver(forName: NSView.frameDidChangeNotification, object: videoView, queue: .main) { [weak self] _ in
            guard let self else { return }
            Task { @MainActor in self.applyAspect() }
        }
        ticker = Timer.scheduledTimer(withTimeInterval: 0.5, repeats: true) { [weak self] _ in
            guard let self else { return }
            Task { @MainActor in self.tick() }
        }
    }

    /// Выравнивание громкости — фильтр всей библиотеки VLC, поэтому для него нужен свой экземпляр библиотеки.
    private static func makePlayer(level: Bool, view: VLCVideoView) -> VLCMediaPlayer {
        guard level else { return VLCMediaPlayer(videoView: view) }
        let p = VLCMediaPlayer(options: ["--audio-filter=normvol", "--norm-buff-size=20", "--norm-max-level=2.0"])
        p.setVideoView(view)
        return p
    }

    /// Кадр видео в исходном размере; VLC пишет файл асинхронно.
    func saveFrame(to path: String) {
        player.saveVideoSnapshot(at: path, withWidth: 0, andHeight: 0)
    }

    var isVod: Bool { vodDur > 0 && !archive && channel?.archiveDays == 0 }
    var atLive: Bool { !archive && lag < 45 }
    var program: Programme? { EPGStore.at(programs, Date(timeIntervalSince1970: contentSec)) }
    var position: TimeInterval { vodPos }

    var resolutionLabel: String? {
        let h = player.videoSize.height
        guard h > 0 else { return nil }
        switch h {
        case 2000...: return "4K"
        case 1000...: return "Full HD"
        case 700...: return "HD"
        default: return "\(Int(h))p"
        }
    }

    // MARK: - Команды

    /// immediate = false: переключение «листанием» — запуск через 350 мс, чтобы быстрые нажатия не открывали каждый канал.
    func open(_ ch: Channel, immediate: Bool = true) {
        cancelTasks()
        if channel?.id != ch.id { programs = [] }
        channel = ch
        retries = 0
        if immediate {
            goLive()
        } else {
            player.pause()
            started = false; buffering = true; message = nil; info = ""
            post(0.35) { $0.goLive() }
        }
    }

    func openArchive(_ ch: Channel, at sec: TimeInterval) {
        if channel?.id != ch.id { programs = [] }
        channel = ch
        retries = 0
        playArchive(sec)
    }

    func goLive() {
        guard let ch = channel else { return }
        archive = false
        lag = 0
        start(ch.url)
    }

    private func playArchive(_ sec: TimeInterval) {
        guard let ch = channel else { return }
        let now = Date().timeIntervalSince1970
        guard canArchive(ch, sec) else { flash(tr("У канала нет архива на это время")); return }
        let from = min(sec, now - Self.minLag)
        let p = EPGStore.at(programs, Date(timeIntervalSince1970: from))
        // короткую передачу догружаем с запасом, чтобы просмотр не обрывался на её конце
        let to = min(now, max(p?.stop.timeIntervalSince1970 ?? 0, from + 4 * 3600))
        archive = true
        lag = now - from
        contentSec = from
        start(Catchup.url(ch, start: Int(from), stop: Int(to), now: Int(now)))
    }

    func togglePause() {
        guard let ch = channel else { return }
        if !paused {
            paused = true
            pausedAt = Date()
            player.pause()
            return
        }
        paused = false
        // после долгой паузы место в эфире уже ушло: продолжаем с него же через архив, без архива — с эфира
        if Date().timeIntervalSince(pausedAt) > 20 && !isVod {
            if canArchive(ch, contentSec) { playArchive(contentSec) } else { goLive() }
        } else {
            player.play()
        }
    }

    /// Перемотка: быстрые нажатия складываются.
    func seekBy(_ sec: TimeInterval) {
        guard channel != nil else { return }
        pendingSeek += sec
        seekTask?.cancel()
        seekTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: 700_000_000)
            guard let self, !Task.isCancelled else { return }
            let d = self.pendingSeek
            self.pendingSeek = 0
            self.applySeek(d)
        }
    }

    func seekToContent(_ sec: TimeInterval) {
        pendingSeek = 0
        applySeek(sec - contentSec)
    }

    func seekVod(_ sec: TimeInterval) {
        player.time = VLCTime(int: Int32(max(0, sec) * 1000))
        vodPos = sec
    }

    private func applySeek(_ d: TimeInterval) {
        guard let ch = channel else { return }
        if isVod { seekVod(min(vodDur, max(0, vodPos + d))); return }
        let target = contentSec + d
        let now = Date().timeIntervalSince1970
        if d < 0 && atLive && target >= now - Self.minLag && canArchive(ch, target) {
            playArchive(now - Self.minLag)
        } else if d >= 0 && target >= now - Self.minLag {
            if !atLive || (d > 0 && lag > 5) || paused { goLive() }
        } else if canArchive(ch, target) {
            playArchive(target)
        } else {
            flash(tr("У канала нет архива на это время"))
        }
    }

    func canArchive(_ ch: Channel, _ sec: TimeInterval) -> Bool {
        ch.archiveDays > 0 && sec >= Date().timeIntervalSince1970 - TimeInterval(ch.archiveDays * 86400)
    }

    /// Полностью прекращает просмотр и закрывает соединение с сервером.
    func stop() {
        cancelTasks()
        seekTask?.cancel()
        player.stop()
        channel = nil; paused = false; buffering = false; archive = false; message = nil; started = false; waiting = false
        pendingSeek = 0; info = ""; programs = []; vodDur = 0; vodPos = 0
    }

    /// Сменились настройки движка — продолжаем с того же места.
    func rebuild() {
        let level = config().level
        if level != playerLevel {
            player.stop()
            player.delegate = nil
            player = Self.makePlayer(level: level, view: videoView)
            player.delegate = self
            playerLevel = level
        }
        guard channel != nil else { return }
        if archive { playArchive(contentSec) } else { goLive() }
    }

    // MARK: - Дорожки и формат

    func tracks(_ kind: TrackKind) -> [Track] {
        let names: [Any], ids: [Any], current: Int32
        switch kind {
        case .audio: (names, ids, current) = (player.audioTrackNames, player.audioTrackIndexes, player.currentAudioTrackIndex)
        case .text: (names, ids, current) = (player.videoSubTitlesNames, player.videoSubTitlesIndexes, player.currentVideoSubTitleIndex)
        case .video: (names, ids, current) = (player.videoTrackNames, player.videoTrackIndexes, player.currentVideoTrackIndex)
        }
        let pairs = zip(ids.compactMap { ($0 as? NSNumber)?.int32Value }, names.compactMap { $0 as? String }).filter { $0.0 >= 0 }
        let size = info.components(separatedBy: " · ").first ?? ""
        return pairs.enumerated().map { i, t in
            let label: String
            switch kind {
            case .audio, .text: label = Self.trackName(t.1, number: i + 1)
            case .video: label = pairs.count == 1 && !size.isEmpty ? size : Self.trackName(t.1, number: i + 1)
            }
            return Track(id: t.0, label: label, selected: t.0 == current)
        }
    }

    /// id = nil: для субтитров — выключить, для видео — первая дорожка.
    func select(_ kind: TrackKind, _ id: Int32?) {
        switch kind {
        case .audio: if let id { player.currentAudioTrackIndex = id }
        case .text: player.currentVideoSubTitleIndex = id ?? -1
        case .video: if let id = id ?? tracks(.video).first?.id { player.currentVideoTrackIndex = id }
        }
        post(0.4) { $0.tracksVersion += 1 }
    }

    func applyAspect() {
        let size = videoView.bounds.size
        let view = size.width > 0 && size.height > 0 ? "\(Int(size.width)):\(Int(size.height))" : nil
        let (ratio, crop): (String?, String?)
        switch config().aspect {
        case .fit: (ratio, crop) = (nil, nil)
        case .fill: (ratio, crop) = (view, nil)
        case .zoom: (ratio, crop) = (nil, view)
        case .r16x9: (ratio, crop) = ("16:9", nil)
        case .r4x3: (ratio, crop) = ("4:3", nil)
        }
        setString(ratio) { self.player.videoAspectRatio = $0 }
        setString(crop) { self.player.videoCropGeometry = $0 }
    }

    private func setString(_ s: String?, _ apply: (UnsafeMutablePointer<CChar>?) -> Void) {
        guard let s else { apply(nil); return }
        s.withCString { apply(UnsafeMutablePointer(mutating: $0)) }
    }

    // MARK: - Движок

    private func start(_ url: String) {
        cancelTasks()
        guard let ch = channel else { return }
        let c = config()
        startAt = Date()
        paused = false; started = false; buffering = true; message = nil; info = ""; vodDur = 0; vodPos = 0
        lastTime = -1
        guard let u = URL(string: url.trimmingCharacters(in: .whitespaces))
                ?? url.addingPercentEncoding(withAllowedCharacters: .urlFragmentAllowed).flatMap(URL.init(string:)) else {
            fail(tr("Не удалось открыть поток. Проверьте подключение к интернету или подписку у провайдера."))
            return
        }
        let media = VLCMedia(url: u)
        media.addOption(":network-caching=\(min(20_000, max(1500, c.bufferSec * 1000)))")
        if let ua = ch.userAgent { media.addOption(":http-user-agent=\(ua)") }
        if let ref = ch.referrer { media.addOption(":http-referrer=\(ref)") }
        if !c.audioLang.isEmpty { media.addOption(":audio-language=\(c.audioLang)") }
        if Self.silent { media.addOption(":gain=0") }
        if c.softVideo {
            media.addOption(":codec=avcodec")
            media.addOption(":avcodec-hw=none")
        }
        player.media = media
        waiting = true
        player.play()
        applyVolume()
        applyAspect()
        post(25) { me in
            guard !me.started else { return }
            me.retry()
        }
    }

    private func tick() {
        let now = Date()
        let dt = now.timeIntervalSince(lastTick)
        lastTick = now
        guard channel != nil else { return }
        let t = player.time.intValue
        if started && !paused {
            if t != lastTime {
                lastTime = t
                lastTimeAt = now
                if buffering { buffering = false }
            } else if now.timeIntervalSince(lastTimeAt) > 20 && !isVod {
                started = false
                retry()
                return
            } else if now.timeIntervalSince(lastTimeAt) > 1.5 {
                buffering = true
            }
        }
        if started && (paused || buffering) { lag += dt }
        contentSec = now.timeIntervalSince1970 - lag
        vodPos = TimeInterval(max(0, t)) / 1000
        let length = TimeInterval(player.media?.length.intValue ?? 0) / 1000
        vodDur = player.isSeekable && length > 0 ? length : 0
        if started { refreshInfo() }
    }

    private func ready() {
        guard !started else { return }
        started = true
        waiting = false
        buffering = false
        retries = 0
        message = nil
        lastTimeAt = Date()
        cancelTasks()
        refreshInfo()
        tracksVersion += 1
        // размер видео становится известен чуть позже начала воспроизведения
        post(1.5) { $0.refreshInfo(); $0.tracksVersion += 1 }
    }

    private func refreshInfo() {
        let tracks = player.media?.tracksInformation as? [[String: Any]] ?? []
        let video = tracks.first { $0[VLCMediaTracksInformationType] as? String == VLCMediaTracksInformationTypeVideo }
        var parts: [String] = []
        let size = player.videoSize
        if size.height > 0 { parts.append("\(Int(size.width))×\(Int(size.height))") }
        if let fourcc = (video?[VLCMediaTracksInformationCodec] as? NSNumber)?.uint32Value, fourcc != 0 {
            let name = VLCMedia.codecName(forFourCC: fourcc, trackType: VLCMediaTracksInformationTypeVideo)
            if !name.isEmpty { parts.append(Self.shortCodec(name)) }
        }
        let text = parts.joined(separator: " · ")
        if text != info { info = text }
    }

    /// «H264 - MPEG-4 AVC (part 10)» → «H264».
    private static func shortCodec(_ name: String) -> String {
        String(name.split(separator: " ").first ?? Substring(name))
    }

    private func again() {
        if archive { playArchive(contentSec) } else { goLive() }
    }

    private func retry() {
        waiting = false
        guard retries < 3 else { fail(tr("Канал не отвечает. Попробуйте другой")); return }
        retries += 1
        let r = retries
        buffering = true
        player.stop()
        post(1.2 * Double(r)) { me in
            me.again()
            me.retries = r
        }
    }

    private func fail(_ text: String) {
        waiting = false
        cancelTasks()
        buffering = false
        message = text
        player.stop()
        started = false
    }

    private func flash(_ text: String) {
        message = text
        post(2.5) { if $0.message == text { $0.message = nil } }
    }

    private func post(_ sec: Double, _ f: @escaping (PlayerEngine) -> Void) {
        tasks.append(Task { [weak self] in
            try? await Task.sleep(nanoseconds: UInt64(sec * 1_000_000_000))
            guard let self, !Task.isCancelled else { return }
            f(self)
        })
    }

    private func cancelTasks() {
        tasks.forEach { $0.cancel() }
        tasks = []
    }

    private func applyVolume() {
        player.audio?.volume = Int32(volume.rounded())
        player.audio?.isMuted = isMuted || Self.silent
    }

    private static let languages = [
        "russian": "русский", "english": "английский", "kazakh": "казахский", "ukrainian": "украинский",
        "belarusian": "белорусский", "german": "немецкий", "french": "французский", "spanish": "испанский",
        "italian": "итальянский", "turkish": "турецкий", "uzbek": "узбекский", "armenian": "армянский",
        "georgian": "грузинский", "azerbaijani": "азербайджанский", "tatar": "татарский", "chinese": "китайский",
        "japanese": "японский", "polish": "польский", "original": "оригинал",
    ]

    /// «Track 2 - [Kazakh]» → «Дорожка 2 — казахский»
    private static func trackName(_ raw: String, number: Int) -> String {
        guard let open = raw.lastIndex(of: "["), let close = raw.lastIndex(of: "]"), open < close else {
            return raw.isEmpty || raw.lowercased().hasPrefix("track") ? String(format: tr("Дорожка %d"), number) : raw
        }
        let lang = String(raw[raw.index(after: open)..<close])
        return String(format: tr("Дорожка %d — %@"), number, tr(languages[lang.lowercased()] ?? lang))
    }

    fileprivate func stateChanged() {
        guard channel != nil else { return }
        switch player.state {
        case .playing:
            // VLC сообщает «playing» и для потока, который не открылся; готовность — первые кадры или ход времени.
            if player.hasVideoOut || player.time.intValue > 0 { ready() }
        case .esAdded:
            refreshInfo()
            tracksVersion += 1
        case .error:
            retry()
        case .ended:
            if isVod { paused = true } else { retry() }
        case .stopped:
            // Недоступный адрес VLC закрывает без ошибки. Остановка старого потока при переключении сюда тоже попадает,
            // но через полсекунды плеер уже открывает новый.
            if waiting { post(0.5) { me in if me.waiting && me.player.state == .stopped { me.retry() } } }
        case .paused, .opening, .buffering:
            break
        @unknown default:
            break
        }
    }

    fileprivate func timeChanged() {
        if channel != nil, !started, player.time.intValue > 0 { ready() }
    }
}

extension PlayerEngine: VLCMediaPlayerDelegate {
    nonisolated func mediaPlayerStateChanged(_ aNotification: Notification) {
        Task { @MainActor in self.stateChanged() }
    }

    nonisolated func mediaPlayerTimeChanged(_ aNotification: Notification) {
        Task { @MainActor in self.timeChanged() }
    }
}
