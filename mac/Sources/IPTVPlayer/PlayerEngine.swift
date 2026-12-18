import AppKit
import VLCKit

enum PlaybackState: Equatable {
    case idle, loading, playing, failed(String)
}

/// Воспроизведение через встроенный движок VLC: понимает HEVC/4K в MPEG-TS, несколько звуковых дорожек и т. д.
@MainActor
final class PlayerEngine: NSObject, ObservableObject {
    struct AudioTrack: Identifiable, Hashable {
        let id: Int32
        let name: String
    }

    @Published private(set) var state: PlaybackState = .idle
    @Published private(set) var isPaused = false
    @Published private(set) var audioTracks: [AudioTrack] = []
    @Published private(set) var currentAudioTrack: Int32 = -1
    @Published private(set) var videoSize: CGSize = .zero
    @Published var volume: Double {
        didSet {
            applyVolume()
            AppPaths.defaults.set(volume, forKey: Self.volumeKey)
        }
    }
    @Published var isMuted = false {
        didSet { player.audio?.isMuted = isMuted }
    }

    let videoView: VLCVideoView
    private let player: VLCMediaPlayer
    private var channel: Channel?
    private var hasStarted = false
    private var retries = 0
    private var timeoutTask: Task<Void, Never>?
    private var retryTask: Task<Void, Never>?

    private static let volumeKey = "volume"
    private static let maxRetries = 2

    override init() {
        AppPaths.defaults.register(defaults: [Self.volumeKey: 100.0])
        volume = AppPaths.defaults.double(forKey: Self.volumeKey)
        videoView = VLCVideoView(frame: NSRect(x: 0, y: 0, width: 640, height: 360))
        videoView.backColor = .black
        videoView.autoresizingMask = [.width, .height]
        player = VLCMediaPlayer(videoView: videoView)
        super.init()
        player.delegate = self
    }

    var resolutionLabel: String? {
        let h = videoSize.height
        guard h > 0 else { return nil }
        switch h {
        case 2000...: return "4K"
        case 1000...: return "Full HD"
        case 700...: return "HD"
        default: return "\(Int(h))p"
        }
    }

    func play(_ ch: Channel) {
        channel = ch
        retries = 0
        start()
    }

    func retry() {
        retries = 0
        start()
    }

    func stop() {
        cancelTasks()
        channel = nil
        player.stop()
        state = .idle
        isPaused = false
        audioTracks = []
        videoSize = .zero
    }

    func togglePause() {
        guard channel != nil, state == .playing else { return }
        if isPaused {
            // В прямом эфире после паузы честнее переподключиться, чем догонять буфер.
            start()
        } else {
            player.pause()
            isPaused = true
        }
    }

    func selectAudioTrack(_ id: Int32) {
        player.currentAudioTrackIndex = id
        currentAudioTrack = id
    }

    private func start() {
        guard let ch = channel else { return }
        cancelTasks()
        hasStarted = false
        isPaused = false
        audioTracks = []
        videoSize = .zero
        state = .loading

        let media = VLCMedia(url: ch.url)
        media.addOption(":network-caching=2000")
        if let ua = ch.userAgent { media.addOption(":http-user-agent=\(ua)") }
        if let ref = ch.referrer { media.addOption(":http-referrer=\(ref)") }
        player.media = media
        player.play()
        applyVolume()

        timeoutTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: 25_000_000_000)
            guard let self, !Task.isCancelled, !self.hasStarted else { return }
            self.player.stop()
            self.state = .failed(tr("Поток не отвечает больше 25 секунд."))
        }
    }

    private func cancelTasks() {
        timeoutTask?.cancel()
        retryTask?.cancel()
    }

    private func applyVolume() {
        player.audio?.volume = Int32(volume.rounded())
        player.audio?.isMuted = isMuted
    }

    private func failed(_ message: String) {
        guard channel != nil else { return }
        if retries < Self.maxRetries {
            retries += 1
            state = .loading
            retryTask?.cancel()
            retryTask = Task { [weak self] in
                try? await Task.sleep(nanoseconds: 2_000_000_000)
                guard let self, !Task.isCancelled else { return }
                self.start()
            }
        } else {
            cancelTasks()
            state = .failed(message)
        }
    }

    private func refreshTracks() {
        let names = player.audioTrackNames as? [String] ?? []
        let ids = (player.audioTrackIndexes as? [NSNumber])?.map(\.int32Value) ?? []
        audioTracks = zip(ids, names)
            .filter { $0.0 >= 0 }
            .enumerated()
            .map { i, t in AudioTrack(id: t.0, name: Self.trackName(t.1, number: i + 1)) }
        currentAudioTrack = player.currentAudioTrackIndex
        videoSize = player.videoSize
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
        switch player.state {
        case .playing:
            hasStarted = true
            retries = 0
            timeoutTask?.cancel()
            state = .playing
            isPaused = false
            refreshTracks()
            // Размер видео становится известен чуть позже начала воспроизведения.
            Task { [weak self] in
                try? await Task.sleep(nanoseconds: 1_500_000_000)
                self?.refreshTracks()
            }
        case .esAdded:
            refreshTracks()
        case .error:
            failed(tr("Не удалось открыть поток. Проверьте подключение к интернету или подписку у провайдера."))
        case .ended:
            failed(tr("Трансляция прервалась."))
        case .paused:
            isPaused = true
        case .opening, .buffering, .stopped:
            break
        @unknown default:
            break
        }
    }
}

extension PlayerEngine: VLCMediaPlayerDelegate {
    nonisolated func mediaPlayerStateChanged(_ aNotification: Notification) {
        Task { @MainActor in self.stateChanged() }
    }
}
