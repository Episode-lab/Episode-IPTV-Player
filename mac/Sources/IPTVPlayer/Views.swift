import SwiftUI
import UniformTypeIdentifiers
import VLCKit

/// Корень окна: видео одним слоем снизу, экраны поверх (как Root в Android).
struct ContentView: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var cam: Cam

    var body: some View {
        let scr = state.screen
        let noList = state.ready && state.sources.isEmpty
        let preview = scr == .home && !noList && (state.settings.layout == .menu || state.settings.layout == .tiles)
        let bare = state.bare && !noList
        // камера — только на экранах с видео на всё окно; после обмена канал уходит в маленькое окно
        let camera = bare && cam.shown && state.settings.camOn
        let swapped = camera && cam.swapped
        ZStack(alignment: .topLeading) {
            if bare { Color.black } else { AppBackground() }
            ZStack(alignment: .topLeading) {
                if state.current != nil { VideoLayer(preview: preview, mini: swapped).zIndex(swapped ? 1 : 0) }
                if camera { CamLayer(alpha: 1, top: state.isFullscreen ? 12 : 30).zIndex(swapped ? 0 : 1) }
            }
            if !bare && !preview { AppBackground().opacity(0.97) }
            Group {
                if !state.ready {
                    ProgressView().controlSize(.large).frame(maxWidth: .infinity, maxHeight: .infinity)
                } else if noList, !isAddOrSettings(scr) {
                    SourcesScreen()
                } else {
                    screenView(scr).id(scr)
                }
            }
            .padding(.top, bare || state.isFullscreen ? 0 : 26)
            if let t = state.toast {
                VStack {
                    Spacer()
                    Txt(t, 15, .ink, .semibold, lines: 2)
                        .padding(.horizontal, 22).padding(.vertical, 12)
                        .background(RoundedRectangle(cornerRadius: 14).fill(Color.textMain))
                        .padding(.bottom, 26)
                }
                .frame(maxWidth: .infinity)
                .allowsHitTesting(false)
            }
            if let left = state.idleLeft { IdleWarning(left: left) }
            if state.loading { BusyOverlay() }
            if state.dropTargeted { DropHint() }
        }
        .coordinateSpace(name: "root")
        .onPreferenceChange(PreviewRectKey.self) { state.previewRect = $0 }
        .environment(\.accent, state.accent)
        .preferredColorScheme(.dark)
        .ignoresSafeArea()
        .onDrop(of: [.fileURL], isTargeted: $state.dropTargeted) { providers in
            loadURLs(providers) { state.drop($0) }
            return true
        }
        .id(state.settings.lang)
    }

    private func isAddOrSettings(_ s: Screen) -> Bool {
        if case .add = s { return true }
        return s == .settings
    }

    @ViewBuilder private func screenView(_ s: Screen) -> some View {
        switch s {
        case .home:
            switch state.settings.layout {
            case .menu: HomeMenu()
            case .grid: HomeGrid()
            case .tiles: HomeTiles()
            case .video: PlayerScreen(home: true)
            }
        case .player: PlayerScreen(home: false)
        case .guide(let archiveOnly, let id): GuideScreen(archiveOnly: archiveOnly, channelID: id)
        case .search: SearchScreen()
        case .sources: SourcesScreen()
        case .add(let type): AddScreen(type: type)
        case .settings: SettingsScreen()
        }
    }
}

private func loadURLs(_ providers: [NSItemProvider], _ done: @escaping ([URL]) -> Void) {
    var urls: [URL] = []
    let group = DispatchGroup()
    for p in providers where p.hasItemConformingToTypeIdentifier(UTType.fileURL.identifier) {
        group.enter()
        _ = p.loadObject(ofClass: URL.self) { url, _ in
            if let url { DispatchQueue.main.async { urls.append(url) } }
            group.leave()
        }
    }
    group.notify(queue: .main) { done(urls) }
}

struct PreviewRectKey: PreferenceKey {
    static var defaultValue: CGRect = .zero
    static func reduce(value: inout CGRect, nextValue: () -> CGRect) {
        let n = nextValue()
        if n != .zero { value = n }
    }
}

/// Живое видео: в окошке превью или на всё окно.
private struct VideoLayer: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine
    @EnvironmentObject var cam: Cam
    let preview: Bool
    /// Камера на весь экран: канал в маленьком окне камеры.
    var mini = false

    var body: some View {
        GeometryReader { g in
            let r = mini ? cam.miniRect(g.size) : preview ? state.previewRect : CGRect(origin: .zero, size: g.size)
            PlayerSurface(videoView: engine.videoView)
                .frame(width: max(1, r.width), height: max(1, r.height))
                .offset(x: r.minX, y: r.minY)
                .opacity(r.width > 1 ? 1 : 0)
        }
        .allowsHitTesting(false)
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

private struct IdleWarning: View {
    @Environment(\.accent) private var accent
    let left: Int

    var body: some View {
        ZStack {
            Color(hex: 0xD90A0D12)
            VStack(spacing: 0) {
                Image(systemName: "timer").font(.system(size: 44)).foregroundColor(accent)
                Spacer().frame(height: 12)
                Txt(tr("Вы ещё смотрите?"), 28, .textMain, .bold)
                Txt("\(tr("Просмотр остановится через")) \(left) \(tr("сек"))", 18)
                Spacer().frame(height: 14)
                Txt(tr("Нажмите любую клавишу или подвигайте мышкой, чтобы продолжить"), 14, .textDim, lines: 2)
                    .multilineTextAlignment(.center)
            }
            .padding(34)
            .frame(width: 560)
            .background(RoundedRectangle(cornerRadius: 22).fill(Color.panel))
        }
    }
}

private struct BusyOverlay: View {
    @Environment(\.accent) private var accent

    var body: some View {
        ZStack {
            Color(hex: 0xCC0A0D12)
            HStack(spacing: 16) {
                ProgressView().controlSize(.large).tint(accent)
                Txt(tr("Загружаю плейлист…"), 18)
            }
        }
    }
}

private struct DropHint: View {
    @Environment(\.accent) private var accent

    var body: some View {
        ZStack {
            Color(hex: 0xCC0A0D12)
            VStack(spacing: 12) {
                Image(systemName: "tray.and.arrow.down").font(.system(size: 46)).foregroundColor(accent)
                Txt(tr("Отпустите файл M3U, чтобы добавить плейлист"), 20, .textMain, .bold)
            }
            RoundedRectangle(cornerRadius: 22).strokeBorder(accent, style: StrokeStyle(lineWidth: 2, dash: [8])).padding(24)
        }
        .allowsHitTesting(false)
    }
}

// MARK: - Навигация

struct NavItem: Identifiable {
    let icon: String
    let title: String
    var selected = false
    let run: () -> Void
    var id: String { title }
}

@MainActor
func navItems(_ state: AppState) -> [NavItem] {
    let g = state.groupKey
    return [
        NavItem(icon: "tv", title: tr("Каналы"), selected: g != ChannelGroup.fav && g != ChannelGroup.hist) { state.selectGroup(ChannelGroup.all); state.home() },
        NavItem(icon: "star.fill", title: tr("Избранное"), selected: g == ChannelGroup.fav) { state.selectGroup(ChannelGroup.fav); state.home() },
        NavItem(icon: "clock.arrow.circlepath", title: tr("Недавние"), selected: g == ChannelGroup.hist) { state.selectGroup(ChannelGroup.hist); state.home() },
        NavItem(icon: "calendar", title: tr("Программа")) { state.go(.guide(archiveOnly: false, channelID: state.current?.id)) },
        NavItem(icon: "gobackward", title: tr("Архив")) { state.go(.guide(archiveOnly: true, channelID: state.current?.id)) },
        NavItem(icon: "magnifyingglass", title: tr("Поиск")) { state.go(.search) },
        NavItem(icon: "text.badge.plus", title: tr("Плейлисты")) { state.go(.sources) },
        NavItem(icon: "gearshape.fill", title: tr("Настройки")) { state.openSettings() },
        NavItem(icon: "iphone", title: tr("Подключить пульт")) { state.openRemote() },
    ]
}

/// Узкая полоска значков; под курсором раскрывается с подписями.
struct Rail: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent
    @State private var open = false

    var body: some View {
        VStack(spacing: 3) {
            ForEach(navItems(state)) { n in
                Button(action: n.run) {
                    HStack(spacing: 12) {
                        Image(systemName: n.icon)
                            .font(.system(size: 17, weight: .semibold))
                            .frame(width: 22)
                            .modifier(OnPress(normal: n.selected ? accent : .textDim))
                        if open {
                            Txt(n.title, 14, n.selected ? .textMain : .textDim, .semibold).modifier(OnPress(normal: n.selected ? .textMain : .textDim))
                            Spacer(minLength: 0)
                        }
                    }
                    .padding(.leading, 9)
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .buttonStyle(PressStyle(selected: n.selected, circle: true))
                .frame(height: 40)
                .help(n.title)
            }
        }
        .padding(6)
        .frame(width: open ? 204 : 52)
        .background(RoundedRectangle(cornerRadius: 26).fill(open ? Color.panel : Color.surface1))
        .overlay(RoundedRectangle(cornerRadius: 26).strokeBorder(Color.line))
        .onHover { h in withAnimation(.easeOut(duration: 0.15)) { open = h } }
        .padding(.leading, 12)
    }
}

private struct TopBar: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent

    var body: some View {
        let g = state.group
        HStack(spacing: 0) {
            Txt(tr("Каналы"), 25, .textMain, .bold)
            Spacer().frame(width: 12)
            Txt("\(g.title)  ·  \(g.channels.count)", 13, accent, .semibold)
            Spacer()
            Button { state.go(.search) } label: {
                HStack(spacing: 8) {
                    Image(systemName: "magnifyingglass").font(.system(size: 13, weight: .semibold))
                    Txt(tr("Канал или передача"), 13, .textDim).modifier(OnPress(normal: .textDim))
                    Spacer(minLength: 0)
                }
                .modifier(OnPress(normal: .textDim))
                .padding(.horizontal, 14)
            }
            .buttonStyle(PressStyle(idle: .surface1, circle: true))
            .frame(width: 220, height: 38)
            .help(tr("Поиск") + " (⌘F)")
            Spacer().frame(width: 18)
            VStack(alignment: .trailing, spacing: 0) {
                Txt(hm(state.now), 22, accent, .bold)
                Txt(longDate(state.now), 11, .textDim)
            }
        }
        .frame(height: 52)
        .padding(.leading, 6).padding(.trailing, 4).padding(.bottom, 8)
    }
}

// MARK: - Вариант «Меню и превью»

struct HomeMenu: View {
    var body: some View {
        ZStack(alignment: .leading) {
            VStack(spacing: 0) {
                TopBar()
                HStack(spacing: 0) {
                    Glass { GroupList(service: false) }.frame(width: 176)
                    ChannelList()
                    PreviewPane().frame(width: 318)
                }
            }
            .padding(.leading, 78).padding(.trailing, 14).padding(.top, 10).padding(.bottom, 12)
            Rail()
        }
    }
}

struct GroupList: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent
    @Environment(\.menuScale) private var k
    var service = true

    var body: some View {
        let groups = state.groups.filter { service || ($0.key != ChannelGroup.fav && $0.key != ChannelGroup.hist) }
        ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(spacing: 2) {
                    ForEach(groups) { g in
                        let on = g.key == state.groupKey
                        Button { state.selectGroup(g.key) } label: {
                            HStack {
                                Txt(g.title, 13, on ? .textMain : .textDim, .semibold).modifier(OnPress(normal: on ? .textMain : .textDim))
                                Spacer(minLength: 4)
                                Txt("\(g.channels.count)", 11, on ? accent : .textDim, .semibold)
                            }
                            .padding(.horizontal, 10 * k)
                        }
                        .buttonStyle(PressStyle(selected: on, radius: 11 * k))
                        .frame(height: 40 * k)
                        .id(g.key)
                    }
                }
                .padding(6 * k)
            }
            .onAppear { proxy.scrollTo(state.groupKey, anchor: .center) }
        }
    }
}

struct ChannelList: View {
    @EnvironmentObject var state: AppState
    @Environment(\.menuScale) private var k
    /// Что делать при выборе канала; по умолчанию — включить, повторно — на всё окно.
    var onOpen: ((Channel) -> Void)?

    var body: some View {
        let list = state.group.channels
        let cur = state.current?.id
        Group {
            if list.isEmpty {
                VStack(spacing: 6) {
                    Txt(tr("Здесь пока пусто"), 18, .textDim)
                    Txt(tr("Звёздочка или правый щелчок по каналу — в избранное"), 13, .textDim)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                ScrollViewReader { proxy in
                    ScrollView {
                        LazyVStack(spacing: 3 * k) {
                            ForEach(list) { ch in
                                ChannelRow(channel: ch, playing: ch.id == cur, highlighted: ch.id == state.cursor && ch.id != cur) {
                                    if let onOpen { onOpen(ch) } else { state.open(ch) }
                                }
                                .id(ch.id)
                            }
                        }
                        .padding(.trailing, 8 * k)
                    }
                    .onAppear { proxy.scrollTo(state.cursor ?? cur, anchor: .center) }
                    .onChange(of: state.cursor) { id in withAnimation { proxy.scrollTo(id, anchor: .center) } }
                    .onChange(of: state.groupKey) { _ in proxy.scrollTo(list.first?.id, anchor: .top) }
                }
            }
        }
        .padding(.leading, 8 * k)
    }
}

struct ChannelRow: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent
    @Environment(\.menuScale) private var k
    let channel: Channel
    let playing: Bool
    var highlighted = false
    let onOpen: () -> Void

    var body: some View {
        let fav = state.isFavorite(channel)
        let p = state.nowOn(channel)
        HStack(spacing: 0) {
            Button(action: onOpen) {
                HStack(spacing: 0) {
                    Txt("\(channel.num)", 12, playing ? accent : .textDim, .semibold).frame(width: 36 * k)
                    Logo(name: channel.name, url: state.logo(channel), width: 48 * k, height: 36 * k, radius: 8 * k)
                    Spacer().frame(width: 11 * k)
                    VStack(alignment: .leading, spacing: 0) {
                        Txt(channel.name, 15, .textMain, .semibold)
                        if let p {
                            Txt(p.title, 12, .textDim)
                            Bar(part: state.now.timeIntervalSince(p.start) / p.stop.timeIntervalSince(p.start), height: 3, back: Color(hex: 0x1FFFFFFF))
                                .frame(maxWidth: 200 * k)
                                .padding(.top, 3 * k)
                        }
                    }
                    Spacer(minLength: 6)
                    HStack(spacing: 5) {
                        if let q = qualityOf(channel.name) { Tag(q, color: q == "4K" ? accent : .textDim) }
                        if channel.archiveDays > 0 {
                            HStack(spacing: 2) {
                                Image(systemName: "gobackward").font(.system(size: 9, weight: .bold))
                                Txt("\(channel.archiveDays)", 10, .textDim, .bold)
                            }
                            .foregroundColor(.textDim)
                            .padding(.horizontal, 4).padding(.vertical, 1)
                            .background(RoundedRectangle(cornerRadius: 5).fill(Color.surface2))
                        }
                    }
                }
                .padding(.leading, 4 * k).padding(.trailing, 10 * k)
            }
            .buttonStyle(PressStyle(selected: playing || highlighted, radius: 13 * k))
            .contextMenu { ChannelMenu(channel: channel) }
            RoundBtn(icon: fav ? "star.fill" : "star", size: 36, idle: .clear, tint: fav ? accent : .starOff,
                     help: fav ? tr("Убрать из избранного") : tr("В избранное")) { state.toggleFavorite(channel) }
        }
        .frame(height: 54 * k)
    }
}

/// Правый щелчок по каналу (на Android — долгое нажатие OK).
struct ChannelMenu: View {
    @EnvironmentObject var state: AppState
    let channel: Channel

    var body: some View {
        Button(state.isFavorite(channel) ? tr("Убрать из избранного") : tr("В избранное")) { state.toggleFavorite(channel) }
        Button(tr("Программа")) { state.go(.guide(archiveOnly: false, channelID: channel.id)) }
        if channel.archiveDays > 0 {
            Button(tr("Архив")) { state.go(.guide(archiveOnly: true, channelID: channel.id)) }
        }
        Divider()
        Button(tr("Скопировать ссылку на поток")) {
            NSPasteboard.general.clearContents()
            NSPasteboard.general.setString(channel.url, forType: .string)
        }
    }
}

/// Правая колонка: живое превью, передача, кнопки, что дальше.
private struct PreviewPane: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine
    @Environment(\.accent) private var accent

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            ZStack(alignment: .topLeading) {
                PreviewBox().aspectRatio(16 / 9, contentMode: .fit)
                if engine.channel != nil && !engine.isVod {
                    HStack(spacing: 5) {
                        Circle().fill(engine.atLive ? Color(hex: 0xFFFF4D4D) : .textDim).frame(width: 7, height: 7)
                        Txt(engine.atLive ? "LIVE" : tr("Запись"), 10, .textMain, .bold)
                    }
                    .padding(.horizontal, 7).padding(.vertical, 2)
                    .background(RoundedRectangle(cornerRadius: 6).fill(Color.black.opacity(0.7)))
                    .padding(8)
                    .allowsHitTesting(false)
                }
            }
            Spacer().frame(height: 10)
            if let ch = engine.channel {
                details(ch)
            } else {
                Txt(tr("Выберите канал"), 20, .textMain, .bold)
                Spacer().frame(height: 4)
                Txt(tr("Звёздочка или правый щелчок по каналу — в избранное"), 13, .textDim, lines: 2)
                Spacer()
            }
        }
        .padding(.leading, 8)
    }

    @ViewBuilder private func details(_ ch: Channel) -> some View {
        HStack(spacing: 0) {
            Logo(name: ch.name, url: state.logo(ch), width: 38, height: 28, font: 11, radius: 7)
            Spacer().frame(width: 9)
            Txt("\(ch.num)", 13, accent, .bold)
            Spacer().frame(width: 7)
            Txt(ch.name, 13, .textDim, .semibold)
            Spacer(minLength: 4)
            if !engine.info.isEmpty { Tag(engine.info.components(separatedBy: " · ")[0]) }
        }
        Spacer().frame(height: 6)
        let p = engine.program
        Txt(p?.title ?? tr("Нет программы передач"), 20, .textMain, .bold, lines: 2)
        if let m = engine.message ?? (engine.buffering ? tr("Загрузка…") : nil) {
            Txt(m, 13, accent, .semibold, lines: 2)
        }
        if let p {
            let content = engine.contentSec
            HStack(spacing: 10) {
                Txt("\(hm(p.start)) – \(hm(p.stop))", 12, .textDim, .semibold)
                Bar(part: (content - p.start.timeIntervalSince1970) / p.stop.timeIntervalSince(p.start))
                Txt("\(max(0, Int(p.stop.timeIntervalSince1970 - content) / 60)) \(tr("мин осталось"))", 11, .textDim)
            }
            .padding(.top, 4)
            if let d = p.desc, !d.isEmpty { Txt(d, 12, .textDim, lines: 3).padding(.top, 6) }
        }
        Spacer().frame(height: 10)
        HStack(spacing: 8) {
            Btn(tr("На весь экран"), icon: "arrow.up.left.and.arrow.down.right", primary: true) { state.fullScreen() }
            RoundBtn(icon: "gobackward", size: 46, help: tr("Архив")) { state.go(.guide(archiveOnly: true, channelID: ch.id)) }
            RoundBtn(icon: "stop.fill", size: 46, help: tr("Стоп") + " (⌘.)") { state.stop() }
        }
        Spacer().frame(height: 10)
        let next = engine.programs.filter { $0.start.timeIntervalSince1970 > engine.contentSec }.prefix(6)
        VStack(alignment: .leading, spacing: 0) {
            ForEach(Array(next), id: \.self) { n in
                HStack(spacing: 0) {
                    Txt(hm(n.start), 12, accent, .semibold).frame(width: 46, alignment: .leading)
                    Txt(n.title, 12, .textDim)
                }
                .padding(.vertical, 4)
            }
        }
        Spacer(minLength: 0)
    }
}

/// Место, куда ложится живое видео: сам плеер нарисован слоем ниже.
struct PreviewBox: View {
    @EnvironmentObject var state: AppState

    var body: some View {
        Button { if state.current != nil { state.go(.player) } } label: { Color.clear }
            .buttonStyle(PressStyle(radius: 6, idle: state.current == nil ? .surface1 : .clear))
            .overlay(RoundedRectangle(cornerRadius: 6).strokeBorder(Color.line))
            .background(GeometryReader { g in
                Color.clear.preference(key: PreviewRectKey.self, value: g.frame(in: .named("root")))
            })
            .help(state.current == nil ? "" : tr("Открыть на всё окно"))
    }
}

// MARK: - Вариант «Сетка»

struct HomeGrid: View {
    var body: some View {
        ZStack(alignment: .leading) {
            VStack(spacing: 0) {
                TopBar()
                GroupChips()
                Spacer().frame(height: 8)
                ChannelGrid()
            }
            .padding(.leading, 78).padding(.trailing, 10).padding(.top, 10).padding(.bottom, 8)
            Rail()
        }
    }
}

private struct GroupChips: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent

    var body: some View {
        let groups = state.groups.filter { $0.key != ChannelGroup.fav && $0.key != ChannelGroup.hist }
        ScrollViewReader { proxy in
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 6) {
                    ForEach(groups) { g in
                        let on = g.key == state.groupKey
                        Button { state.selectGroup(g.key) } label: {
                            HStack(spacing: 7) {
                                Txt(g.title, 13, on ? .textMain : .textDim, .semibold).modifier(OnPress(normal: on ? .textMain : .textDim))
                                Txt("\(g.channels.count)", 11, on ? accent : .textDim, .semibold)
                            }
                            .padding(.horizontal, 14)
                        }
                        .buttonStyle(PressStyle(selected: on, idle: .surface1, circle: true))
                        .fixedSize()
                        .frame(height: 36)
                        .id(g.key)
                    }
                }
            }
            .onAppear { proxy.scrollTo(state.groupKey, anchor: .center) }
        }
        .frame(height: 40)
    }
}

private struct ChannelGrid: View {
    @EnvironmentObject var state: AppState

    var body: some View {
        let cols = min(10, max(6, state.settings.gridCols))
        let list = state.group.channels
        let cellH: CGFloat = cols <= 6 ? 104 : cols <= 8 ? 88 : 76
        if list.isEmpty {
            VStack(spacing: 6) {
                Txt(tr("Здесь пока пусто"), 18, .textDim)
                Txt(tr("Звёздочка или правый щелчок по каналу — в избранное"), 13, .textDim)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        } else {
            ScrollViewReader { proxy in
                ScrollView {
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 7), count: cols), spacing: 7) {
                        ForEach(list) { ch in
                            GridCell(channel: ch, cols: cols, playing: ch.id == state.current?.id, highlighted: ch.id == state.cursor)
                                .frame(height: cellH)
                                .id(ch.id)
                        }
                    }
                    .padding(.horizontal, 2).padding(.top, 2).padding(.bottom, 10)
                }
                .onAppear { proxy.scrollTo(state.cursor ?? state.current?.id, anchor: .center) }
                .onChange(of: state.cursor) { id in withAnimation { proxy.scrollTo(id, anchor: .center) } }
            }
        }
    }
}

private struct GridCell: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent
    let channel: Channel
    let cols: Int
    let playing: Bool
    let highlighted: Bool

    var body: some View {
        let big = cols <= 7
        Button {
            if state.current?.id != channel.id { state.play(channel) }
            state.go(.player)
        } label: {
            VStack(spacing: 0) {
                ZStack {
                    Logo(name: channel.name, url: state.logo(channel),
                         width: big ? 66 : cols <= 8 ? 56 : 46, height: big ? 46 : cols <= 8 ? 40 : 32, radius: 8)
                    VStack {
                        HStack(alignment: .top) {
                            Txt("\(channel.num)", 9, playing ? accent : .textDim, .semibold)
                            Spacer()
                            VStack(alignment: .trailing, spacing: 2) {
                                if state.isFavorite(channel) {
                                    Image(systemName: "star.fill").font(.system(size: 10)).foregroundColor(accent)
                                } else if qualityOf(channel.name) == "4K" {
                                    Tag("4K", color: accent)
                                }
                                if channel.archiveDays > 0 && cols <= 8 {
                                    Image(systemName: "gobackward").font(.system(size: 9, weight: .bold)).foregroundColor(.textDim)
                                }
                            }
                        }
                        Spacer()
                    }
                }
                .frame(maxHeight: .infinity)
                Txt(channel.name, big ? 12 : 11, playing ? .textMain : .textDim, .semibold).modifier(OnPress(normal: playing ? .textMain : .textDim))
            }
            .padding(.horizontal, 6).padding(.vertical, 5)
        }
        .buttonStyle(PressStyle(selected: playing || highlighted, idle: .surface1))
        .contextMenu { ChannelMenu(channel: channel) }
    }
}

// MARK: - Вариант «Плитки»

struct HomeTiles: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent
    @State private var hero: Channel?

    var body: some View {
        let fresh = state.groups.filter { !$0.channels.isEmpty && $0.key != ChannelGroup.all }
        let rows = fresh.isEmpty ? state.groups.filter { !$0.channels.isEmpty } : fresh
        VStack(alignment: .leading, spacing: 0) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 6) {
                    ForEach(navItems(state).dropFirst(3)) { n in
                        Button(action: n.run) {
                            HStack(spacing: 8) {
                                Image(systemName: n.icon).font(.system(size: 15, weight: .semibold))
                                Txt(n.title, 14, .textMain, .semibold)
                            }
                            .foregroundColor(.textMain)
                            .padding(.horizontal, 14)
                        }
                        .buttonStyle(PressStyle(circle: true))
                        .fixedSize()
                        .frame(height: 44)
                    }
                }
                .padding(.horizontal, 20)
            }
            .padding(.top, 10)
            HStack(spacing: 16) {
                let ch = hero ?? state.current
                VStack(alignment: .leading, spacing: 2) {
                    if let ch {
                        let p = state.nowOn(ch)
                        Txt(ch.group.isEmpty ? tr("Без группы") : ch.group, 13, accent, .semibold)
                        Txt(ch.name, 30, .textMain, .bold)
                        Txt(p?.title ?? tr("Нет программы передач"), 16, .textDim, lines: 2)
                        if let p {
                            Bar(part: state.now.timeIntervalSince(p.start) / p.stop.timeIntervalSince(p.start)).frame(width: 260).padding(.top, 8)
                        }
                    } else {
                        Txt(tr("Выберите канал"), 30, .textMain, .bold)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                if state.current != nil { PreviewBox().aspectRatio(16 / 9, contentMode: .fit) }
            }
            .frame(height: 176)
            .padding(.horizontal, 24).padding(.vertical, 8)
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 0) {
                    ForEach(rows) { g in
                        VStack(alignment: .leading, spacing: 6) {
                            Txt("\(g.title)  ·  \(g.channels.count)", 16, .textMain, .bold).padding(.leading, 24)
                            ScrollView(.horizontal, showsIndicators: false) {
                                LazyHStack(spacing: 10) {
                                    ForEach(g.channels) { ch in
                                        Tile(channel: ch) { hero = ch } open: {
                                            state.selectGroup(g.key)
                                            if state.current?.id != ch.id { state.play(ch) }
                                            state.go(.player)
                                        }
                                    }
                                }
                                .padding(.horizontal, 24).padding(.vertical, 4)
                            }
                        }
                        .padding(.top, 8)
                    }
                }
                .padding(.bottom, 20)
            }
        }
    }
}

private struct Tile: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent
    let channel: Channel
    let onHover: () -> Void
    let open: () -> Void
    @State private var hovered = false

    var body: some View {
        let p = state.nowOn(channel)
        Button(action: open) {
            VStack(alignment: .leading, spacing: 0) {
                HStack(alignment: .top) {
                    Logo(name: channel.name, url: state.logo(channel), width: 58, height: 38, font: 16)
                    Spacer()
                    if state.isFavorite(channel) { Image(systemName: "star.fill").font(.system(size: 13)).foregroundColor(accent) }
                    if channel.archiveDays > 0 { Image(systemName: "gobackward").font(.system(size: 13)).modifier(OnPress(normal: .textDim)) }
                }
                Spacer()
                Txt(channel.name, 13, .textMain, .semibold)
                Txt(p?.title ?? " ", 11, .textDim)
            }
            .padding(10)
        }
        .buttonStyle(PressStyle(radius: 14, idle: .surface1))
        .frame(width: 172, height: 100)
        .scaleEffect(hovered ? 1.04 : 1)
        .animation(.easeOut(duration: 0.12), value: hovered)
        .onHover { h in hovered = h; if h { onHover() } }
        .contextMenu { ChannelMenu(channel: channel) }
    }
}

// MARK: - Панель каналов поверх видео

struct SidePanel: View {
    @EnvironmentObject var state: AppState
    @Environment(\.menuScale) private var k
    let onClose: () -> Void

    var body: some View {
        // край панели мягко уходит в видео; непрозрачная панель — без перехода
        let a = state.settings.panelOpacity
        let c = Color(hex: 0xFF080C12)
        let fill = a >= 1 ? LinearGradient(colors: [c], startPoint: .leading, endPoint: .trailing)
            : LinearGradient(stops: [.init(color: c.opacity(a), location: 0), .init(color: c.opacity(a * 0.96), location: 0.85),
                                     .init(color: c.opacity(a * 0.75), location: 1)], startPoint: .leading, endPoint: .trailing)
        HStack(spacing: 0) {
            HStack(spacing: 0) {
                VStack(alignment: .leading, spacing: 0) {
                    HStack(spacing: 8 * k) {
                        RoundBtn(icon: "xmark", help: tr("Закрыть") + " (Esc)", action: onClose)
                        RoundBtn(icon: "magnifyingglass", help: tr("Поиск")) { state.go(.search) }
                        RoundBtn(icon: "text.badge.plus", help: tr("Плейлисты")) { state.go(.sources) }
                        RoundBtn(icon: "gearshape.fill", help: tr("Настройки")) { state.openSettings() }
                    }
                    .padding(.leading, 12 * k).padding(.top, 12 * k)
                    GroupList()
                }
                .frame(width: 230 * k)
                ChannelList { ch in
                    if state.current?.id != ch.id { state.play(ch) }
                    onClose()
                }
                .padding(.vertical, 12 * k)
            }
            .frame(width: 700 * k)
            .background(fill)
            Color.black.opacity(0.001).onTapGesture(perform: onClose)
        }
    }
}
