import SwiftUI
import VLCKit

struct ContentView: View {
    @EnvironmentObject var state: AppState

    var body: some View {
        Group {
            if state.channels.isEmpty {
                WelcomeView()
            } else if state.playerOnly {
                PlayerPane()
            } else {
                NavigationSplitView {
                    SidebarView()
                        .navigationSplitViewColumnWidth(min: 180, ideal: 210)
                } content: {
                    ChannelListView()
                        .navigationSplitViewColumnWidth(min: 240, ideal: 300)
                } detail: {
                    PlayerPane()
                }
            }
        }
        .sheet(isPresented: $state.showURLSheet) { URLSheet() }
        .alert("Что-то пошло не так",
               isPresented: Binding(get: { state.loadError != nil }, set: { if !$0 { state.loadError = nil } })) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(state.loadError ?? "")
        }
    }
}

// MARK: - Первый запуск

struct WelcomeView: View {
    @EnvironmentObject var state: AppState

    var body: some View {
        VStack(spacing: 18) {
            Image(systemName: "play.tv.fill")
                .font(.system(size: 64))
                .foregroundStyle(.tint)
            Text("Episode IPTV for Mac").font(.largeTitle.bold())
            Text("Добавьте плейлист от вашего провайдера — ссылкой или файлом .m3u / .m3u8.")
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
            if state.isLoading {
                ProgressView("Загружаю плейлист…").padding(.top, 8)
            } else {
                HStack(spacing: 12) {
                    Button { state.showURLSheet = true } label: {
                        Label("Вставить ссылку…", systemImage: "link")
                    }
                    .keyboardShortcut(.defaultAction)
                    Button { state.openFilePanel() } label: {
                        Label("Открыть файл…", systemImage: "folder")
                    }
                    Button { openPartnerLink() } label: {
                        Label("Получить плейлист: регистрация у партнёра", systemImage: "person.badge.plus")
                    }
                }
                .controlSize(.large)
                .padding(.top, 8)
                Text("Нет плейлиста? Плейлист выдаёт провайдер после регистрации, есть тестовый период. Партнёрская ссылка.")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: 480)
            }
        }
        .padding(40)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

struct URLSheet: View {
    @EnvironmentObject var state: AppState
    @Environment(\.dismiss) private var dismiss
    @State private var text = ""

    private var url: URL? {
        let t = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard let u = URL(string: t), let scheme = u.scheme?.lowercased(),
              ["http", "https"].contains(scheme), u.host != nil else { return nil }
        return u
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Плейлист по ссылке").font(.headline)
            TextField("http://провайдер/playlist.m3u8", text: $text)
                .textFieldStyle(.roundedBorder)
                .frame(width: 460)
                .onSubmit(submit)
            Text("Ссылка запомнится, и список каналов будет обновляться при каждом запуске.")
                .font(.caption).foregroundStyle(.secondary)
            HStack {
                Spacer()
                Button("Отмена", role: .cancel) { dismiss() }
                    .keyboardShortcut(.cancelAction)
                Button("Загрузить", action: submit)
                    .keyboardShortcut(.defaultAction)
                    .disabled(url == nil)
            }
        }
        .padding(20)
        .onAppear {
            if let s = state.sourceURL, !s.isFileURL { text = s.absoluteString }
        }
    }

    private func submit() {
        guard let url else { return }
        dismiss()
        Task { await state.load(from: url) }
    }
}

// MARK: - Колонки

struct SidebarView: View {
    @EnvironmentObject var state: AppState

    var body: some View {
        List(selection: $state.sidebar) {
            Section {
                Label("Все каналы", systemImage: "tv")
                    .badge(state.channels.count)
                    .tag(SidebarItem.all)
                Label("Избранное", systemImage: "star")
                    .badge(state.favorites.isEmpty ? 0 : state.channels.filter { state.isFavorite($0) }.count)
                    .tag(SidebarItem.favorites)
            }
            Section("Группы") {
                ForEach(state.groups, id: \.self) { g in
                    Label(g, systemImage: "folder")
                        .badge(state.groupCounts[g] ?? 0)
                        .tag(SidebarItem.group(g))
                }
            }
        }
        .listStyle(.sidebar)
    }
}

struct ChannelListView: View {
    @EnvironmentObject var state: AppState

    var body: some View {
        let list = state.visibleChannels
        List(list, selection: $state.selectedID) { ch in
            ChannelRow(channel: ch)
                .tag(ch.id)
                .contextMenu {
                    Button(state.isFavorite(ch) ? tr("Убрать из избранного") : tr("В избранное")) { state.toggleFavorite(ch) }
                    Divider()
                    Button("Скопировать ссылку на поток") {
                        NSPasteboard.general.clearContents()
                        NSPasteboard.general.setString(ch.url.absoluteString, forType: .string)
                    }
                }
        }
        .overlay {
            if list.isEmpty {
                Text(state.sidebar == .favorites && state.search.isEmpty
                     ? "Здесь появятся избранные каналы.\nПравый клик по каналу → «В избранное»."
                     : tr("Ничего не найдено"))
                    .multilineTextAlignment(.center)
                    .foregroundStyle(.secondary)
            }
        }
        .searchable(text: $state.search, prompt: "Поиск канала")
        .navigationTitle(title)
        .navigationSubtitle(String(format: tr("%d каналов"), list.count))
        .toolbar {
            ToolbarItem {
                Menu {
                    Button("Вставить ссылку…") { state.showURLSheet = true }
                    Button("Открыть файл…") { state.openFilePanel() }
                    Divider()
                    Button("Обновить плейлист") { Task { await state.reload() } }
                        .disabled(state.sourceURL == nil)
                } label: {
                    Label("Плейлист", systemImage: state.isLoading ? "arrow.triangle.2.circlepath" : "list.bullet.rectangle")
                }
                .help(String(format: tr("Плейлист: %@"), state.sourceDescription))
            }
        }
    }

    private var title: String {
        switch state.sidebar ?? .all {
        case .all: return tr("Все каналы")
        case .favorites: return tr("Избранное")
        case .group(let g): return g
        }
    }
}

struct ChannelRow: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var epg: EPGStore
    @AppStorage(Prefs.epgEnabled) private var epgEnabled = true
    let channel: Channel

    var body: some View {
        HStack(spacing: 10) {
            LogoView(url: channel.logo, size: 30)
            VStack(alignment: .leading, spacing: 2) {
                Text(channel.name).lineLimit(1)
                if epgEnabled, let now = epg.nowNext(for: channel).now {
                    Text(now.title)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .lineLimit(1)
                }
            }
            Spacer(minLength: 0)
            if state.isFavorite(channel) {
                Image(systemName: "star.fill").foregroundStyle(.yellow).font(.caption)
            }
        }
        .padding(.vertical, 2)
    }
}

// MARK: - Плеер

struct PlayerPane: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine
    @AppStorage(Prefs.epgEnabled) private var epgEnabled = true
    @AppStorage("guideVisible") private var guideVisible = true
    @State private var controlsVisible = true
    @State private var hideTask: Task<Void, Never>?

    var body: some View {
        HStack(spacing: 0) {
            videoColumn
            if guideVisible, epgEnabled, !state.isFullscreen, let ch = state.current {
                Divider()
                GuidePanel(channel: ch)
                    .frame(width: 300)
            }
        }
        .navigationTitle(state.current?.name ?? "Episode IPTV for Mac")
        .toolbar {
            ToolbarItemGroup {
                if !state.isFullscreen {
                    Button { state.listHidden.toggle() } label: {
                        Label(state.listHidden ? tr("Показать каналы") : tr("Скрыть каналы"),
                              systemImage: state.listHidden ? "list.bullet" : "rectangle.expand.vertical")
                    }
                    .help(state.listHidden ? tr("Показать список каналов (L)") : tr("Скрыть список каналов (L)"))
                    if epgEnabled {
                        Button { guideVisible.toggle() } label: {
                            Label("Телепрограмма", systemImage: "calendar.day.timeline.left")
                        }
                        .help(guideVisible ? tr("Скрыть телепрограмму") : tr("Показать телепрограмму"))
                    }
                }
            }
        }
    }

    private var videoColumn: some View {
        VStack(spacing: 0) {
            ZStack {
                Color.black
                PlayerSurface(videoView: engine.videoView)
                Color.clear
                    .contentShape(Rectangle())
                    .onTapGesture(count: 2) { state.toggleFullscreen() }
                overlay
                if state.current != nil {
                    VStack(spacing: 0) {
                        if state.isFullscreen, let ch = state.current {
                            FullscreenTitle(channel: ch, showEPG: epgEnabled)
                        }
                        Spacer()
                        PlayerControls()
                    }
                    .opacity(showControls ? 1 : 0)
                    .animation(.easeInOut(duration: 0.25), value: showControls)
                }
            }
            .onContinuousHover { phase in
                switch phase {
                case .active: revealControls()
                case .ended: controlsVisible = false
                }
            }
            if let ch = state.current, !state.isFullscreen {
                InfoBar(channel: ch, showEPG: epgEnabled)
            }
        }
    }

    private var showControls: Bool {
        controlsVisible || engine.isPaused || engine.state != .playing
    }

    private func revealControls() {
        controlsVisible = true
        hideTask?.cancel()
        hideTask = Task {
            try? await Task.sleep(nanoseconds: 3_000_000_000)
            guard !Task.isCancelled else { return }
            controlsVisible = false
            if state.isFullscreen { NSCursor.setHiddenUntilMouseMoves(true) }
        }
    }

    @ViewBuilder private var overlay: some View {
        switch engine.state {
        case .idle:
            if state.current == nil {
                VStack(spacing: 8) {
                    Image(systemName: "tv").font(.system(size: 44))
                    Text("Выберите канал слева")
                }
                .foregroundStyle(.white.opacity(0.6))
            }
        case .loading:
            ProgressView().controlSize(.large).colorScheme(.dark)
        case .playing:
            EmptyView()
        case .failed(let message):
            VStack(spacing: 10) {
                Image(systemName: "exclamationmark.triangle.fill")
                    .font(.system(size: 34)).foregroundStyle(.yellow)
                Text("Не удалось воспроизвести канал").font(.headline)
                Text(message)
                    .font(.callout).foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: 360)
                Button("Повторить") { state.retry() }
                    .keyboardShortcut(.defaultAction)
                    .padding(.top, 4)
            }
            .padding(24)
            .background(.regularMaterial, in: RoundedRectangle(cornerRadius: 14))
            .colorScheme(.dark)
        }
    }
}

/// Один и тот же VLCVideoView переносится между контейнерами, чтобы видео не прерывалось при перестройке интерфейса.
struct PlayerSurface: NSViewRepresentable {
    let videoView: NSView

    func makeNSView(context: Context) -> NSView {
        let container = NSView()
        container.wantsLayer = true
        container.layer?.backgroundColor = NSColor.black.cgColor
        attach(to: container)
        return container
    }

    func updateNSView(_ container: NSView, context: Context) {
        if videoView.superview !== container { attach(to: container) }
    }

    private func attach(to container: NSView) {
        videoView.removeFromSuperview()
        videoView.frame = container.bounds
        videoView.autoresizingMask = [.width, .height]
        container.addSubview(videoView)
    }
}

struct PlayerControls: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine

    var body: some View {
        HStack(spacing: 16) {
            Button { state.step(-1) } label: { Image(systemName: "backward.end.fill") }
                .help("Предыдущий канал (⌘↑)")
            Button { engine.togglePause() } label: {
                Image(systemName: engine.isPaused ? "play.fill" : "pause.fill").frame(width: 18)
            }
            .help("Пауза (пробел)")
            .disabled(engine.state != .playing)
            Button { state.step(1) } label: { Image(systemName: "forward.end.fill") }
                .help("Следующий канал (⌘↓)")

            Divider().frame(height: 18).overlay(Color.white.opacity(0.3))

            Button { engine.isMuted.toggle() } label: {
                Image(systemName: engine.isMuted || engine.volume == 0 ? "speaker.slash.fill" : "speaker.wave.2.fill")
                    .frame(width: 22)
            }
            .help("Звук (M)")
            Slider(value: $engine.volume, in: 0...125)
                .controlSize(.small)
                .frame(width: 110)

            Spacer(minLength: 12)

            if let res = engine.resolutionLabel {
                Text(res)
                    .font(.system(size: 11, weight: .bold))
                    .padding(.horizontal, 6).padding(.vertical, 2)
                    .overlay(RoundedRectangle(cornerRadius: 4).stroke(Color.white.opacity(0.7)))
                    .help("\(Int(engine.videoSize.width))×\(Int(engine.videoSize.height))")
            }
            if engine.audioTracks.count > 1 {
                Menu {
                    ForEach(engine.audioTracks) { track in
                        Button { engine.selectAudioTrack(track.id) } label: {
                            if track.id == engine.currentAudioTrack {
                                Label(track.name, systemImage: "checkmark")
                            } else {
                                Text(track.name)
                            }
                        }
                    }
                } label: {
                    Image(systemName: "waveform.circle")
                }
                .menuStyle(.borderlessButton)
                .menuIndicator(.hidden)
                .fixedSize()
                .help("Звуковая дорожка")
            }
            Button { state.toggleFullscreen() } label: {
                Image(systemName: state.isFullscreen
                      ? "arrow.down.right.and.arrow.up.left" : "arrow.up.left.and.arrow.down.right")
            }
            .help("Полный экран (F или двойной щелчок)")
        }
        .buttonStyle(.plain)
        .font(.system(size: 15, weight: .semibold))
        .foregroundStyle(.white)
        .padding(.horizontal, 18)
        .padding(.vertical, 10)
        .background(.ultraThinMaterial, in: Capsule())
        .colorScheme(.dark)
        .frame(maxWidth: 640)
        .padding(16)
    }
}

struct FullscreenTitle: View {
    @EnvironmentObject var epg: EPGStore
    let channel: Channel
    let showEPG: Bool

    var body: some View {
        HStack(spacing: 12) {
            LogoView(url: channel.logo, size: 34)
            VStack(alignment: .leading, spacing: 2) {
                Text(channel.name).font(.title3.bold())
                if showEPG, let now = epg.nowNext(for: channel).now {
                    Text(now.title).font(.callout).foregroundStyle(.secondary)
                }
            }
            Spacer()
        }
        .padding(.horizontal, 22)
        .padding(.vertical, 14)
        .background(LinearGradient(colors: [.black.opacity(0.7), .clear], startPoint: .top, endPoint: .bottom))
        .foregroundStyle(.white)
        .colorScheme(.dark)
    }
}

struct InfoBar: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var epg: EPGStore
    let channel: Channel
    let showEPG: Bool

    var body: some View {
        HStack(alignment: .center, spacing: 12) {
            LogoView(url: channel.logo, size: 36)
            VStack(alignment: .leading, spacing: 3) {
                Text(channel.name).font(.headline).lineLimit(1)
                if showEPG {
                    TimelineView(.periodic(from: .now, by: 30)) { ctx in
                        nowNext(at: ctx.date)
                    }
                } else {
                    Text(channel.group).font(.caption).foregroundStyle(.secondary)
                }
            }
            Spacer()
            Button { state.toggleFavorite(channel) } label: {
                Image(systemName: state.isFavorite(channel) ? "star.fill" : "star")
                    .foregroundStyle(state.isFavorite(channel) ? .yellow : .primary)
            }
            .help("Избранное (⌘D)")
        }
        .buttonStyle(.borderless)
        .font(.title3)
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .background(.bar)
    }

    @ViewBuilder private func nowNext(at date: Date) -> some View {
        let nn = epg.nowNext(for: channel, at: date)
        if let now = nn.now {
            VStack(alignment: .leading, spacing: 3) {
                HStack(spacing: 6) {
                    Text(now.start, format: .dateTime.hour().minute())
                        .monospacedDigit().foregroundStyle(.secondary)
                    Text(now.title).lineLimit(1)
                }
                .font(.caption)
                ProgressView(value: min(1, max(0, date.timeIntervalSince(now.start) / now.stop.timeIntervalSince(now.start))))
                    .frame(maxWidth: 260)
                if let next = nn.next {
                    HStack(spacing: 6) {
                        Text(next.start, format: .dateTime.hour().minute()).monospacedDigit()
                        Text(next.title).lineLimit(1)
                    }
                    .font(.caption2).foregroundStyle(.secondary)
                }
            }
        } else {
            Text(epg.isLoading ? tr("Загрузка телепрограммы…") : tr("Нет телепрограммы для этого канала"))
                .font(.caption).foregroundStyle(.secondary)
        }
    }
}

struct GuidePanel: View {
    @EnvironmentObject var epg: EPGStore
    let channel: Channel
    @State private var expanded: Programme?

    var body: some View {
        let programmes = epg.programmes(for: channel)
        VStack(alignment: .leading, spacing: 0) {
            Text("Телепрограмма")
                .font(.headline)
                .padding(.horizontal, 14)
                .padding(.vertical, 10)
            Divider()
            if programmes.isEmpty {
                VStack(spacing: 10) {
                    if epg.isLoading {
                        ProgressView()
                        Text("Загружаю телепрограмму…")
                    } else {
                        Image(systemName: "calendar.badge.exclamationmark").font(.largeTitle)
                        Text("Для этого канала нет программы передач")
                            .multilineTextAlignment(.center)
                    }
                }
                .foregroundStyle(.secondary)
                .padding()
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                TimelineView(.periodic(from: .now, by: 30)) { ctx in
                    list(programmes, now: ctx.date)
                }
            }
        }
        .background(.background)
    }

    private func list(_ programmes: [Programme], now: Date) -> some View {
        let current = programmes.first { $0.start <= now && now < $0.stop }
        let calendar = Calendar.current
        return ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 0) {
                    ForEach(Array(programmes.enumerated()), id: \.element) { i, p in
                        if i == 0 || !calendar.isDate(p.start, inSameDayAs: programmes[i - 1].start) {
                            Text(p.start, format: .dateTime.weekday(.wide).day().month(.wide))
                                .font(.caption.weight(.semibold))
                                .textCase(.uppercase)
                                .foregroundStyle(.secondary)
                                .padding(.horizontal, 14)
                                .padding(.top, 14)
                                .padding(.bottom, 4)
                        }
                        row(p, isCurrent: p == current, isPast: p.stop <= now, now: now)
                            .id(p)
                    }
                }
                .padding(.bottom, 12)
            }
            .onAppear { scroll(proxy, to: current) }
            .onChange(of: channel.id) { _ in scroll(proxy, to: current) }
        }
    }

    private func row(_ p: Programme, isCurrent: Bool, isPast: Bool, now: Date) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 10) {
            Text(p.start, format: .dateTime.hour().minute())
                .monospacedDigit()
                .foregroundStyle(isCurrent ? Color.accentColor : .secondary)
                .frame(width: 44, alignment: .leading)
            VStack(alignment: .leading, spacing: 4) {
                Text(p.title)
                    .fontWeight(isCurrent ? .semibold : .regular)
                    .fixedSize(horizontal: false, vertical: true)
                if isCurrent {
                    ProgressView(value: min(1, max(0, now.timeIntervalSince(p.start) / p.stop.timeIntervalSince(p.start))))
                        .controlSize(.small)
                }
                if let d = p.desc, isCurrent || expanded == p {
                    Text(d)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .fixedSize(horizontal: false, vertical: true)
                }
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 7)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(isCurrent ? Color.accentColor.opacity(0.12) : Color.clear)
        .opacity(isPast ? 0.45 : 1)
        .contentShape(Rectangle())
        .onTapGesture { expanded = expanded == p ? nil : p }
        .help(p.desc == nil ? "" : tr("Щёлкните, чтобы показать описание"))
    }

    private func scroll(_ proxy: ScrollViewProxy, to p: Programme?) {
        guard let p else { return }
        DispatchQueue.main.async { proxy.scrollTo(p, anchor: .top) }
    }
}

// MARK: - Логотипы

@MainActor
private enum LogoCache {
    static let images = NSCache<NSURL, NSImage>()
    static var failed = Set<URL>()
}

struct LogoView: View {
    let url: URL?
    let size: CGFloat
    @State private var image: NSImage?

    var body: some View {
        Group {
            if let image {
                Image(nsImage: image).resizable().interpolation(.high).scaledToFit()
            } else {
                Image(systemName: "tv").foregroundStyle(.tertiary)
            }
        }
        .frame(width: size, height: size)
        .task(id: url) { await load() }
    }

    @MainActor private func load() async {
        guard let url else { image = nil; return }
        if let cached = LogoCache.images.object(forKey: url as NSURL) { image = cached; return }
        image = nil
        guard !LogoCache.failed.contains(url) else { return }
        guard let (data, _) = try? await URLSession.shared.data(from: url), let img = NSImage(data: data) else {
            LogoCache.failed.insert(url)
            return
        }
        LogoCache.images.setObject(img, forKey: url as NSURL)
        image = img
    }
}

// MARK: - Настройки

struct SettingsView: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var epg: EPGStore
    @AppStorage(Prefs.epgEnabled) private var epgEnabled = true
    @AppStorage(Prefs.epgURL) private var epgURL = ""
    @AppStorage(Prefs.autoplay) private var autoplay = true
    @AppStorage(UpdateCheck.autoKey, store: AppPaths.defaults) private var autoUpdate = true

    var body: some View {
        Form {
            Section("Плейлист") {
                LabeledContent("Источник", value: state.sourceDescription)
                HStack {
                    Button("Изменить ссылку…") { state.showURLSheet = true }
                    Button("Открыть файл…") { state.openFilePanel() }
                    Button("Обновить") { Task { await state.reload() } }.disabled(state.sourceURL == nil)
                }
                Toggle("При запуске включать последний канал", isOn: $autoplay)
            }

            Section("Телепрограмма (EPG)") {
                Toggle("Показывать телепрограмму", isOn: $epgEnabled)
                if epgEnabled {
                    TextField("Ссылка на XMLTV", text: $epgURL,
                              prompt: Text("пусто — взять из плейлиста"))
                    if epgURL.isEmpty {
                        Text(state.playlistEPGURLs.isEmpty
                             ? tr("В плейлисте ссылка на телепрограмму не указана.")
                             : String(format: tr("Из плейлиста: %@"), state.playlistEPGURLs.joined(separator: ", ")))
                            .font(.caption).foregroundStyle(.secondary)
                            .lineLimit(2).truncationMode(.middle)
                    }
                    HStack {
                        Button("Обновить телепрограмму") { state.refreshEPG(force: true) }
                            .disabled(epg.isLoading)
                        if epg.isLoading { ProgressView().controlSize(.small) }
                    }
                    if !epg.status.isEmpty {
                        Text(epg.status).font(.caption).foregroundStyle(.secondary)
                    }
                }
            }
            Section("Обновления") {
                Toggle("Проверять обновления при запуске (раз в сутки)", isOn: $autoUpdate)
                Button("Проверить обновления…") { Task { await UpdateCheck.run(manual: true) } }
                Text("Проверка обращается к api.github.com и передаёт только номер версии. Новая версия открывается на странице релиза.")
                    .font(.caption).foregroundStyle(.secondary)
            }
        }
        .formStyle(.grouped)
        .frame(width: 520)
        .fixedSize(horizontal: false, vertical: true)
        .onChange(of: epgEnabled) { on in if on { state.refreshEPG(force: false) } }
        .onSubmit { if epgEnabled { state.refreshEPG(force: true) } }
    }
}
