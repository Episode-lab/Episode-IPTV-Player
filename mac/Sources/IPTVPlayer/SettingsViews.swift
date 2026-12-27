// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import SwiftUI
import UniformTypeIdentifiers

// MARK: - Плейлисты и первый запуск

struct SourcesScreen: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent
    @State private var ask: String?

    var body: some View {
        let welcome = state.sources.isEmpty
        VStack(alignment: .leading, spacing: 0) {
            if welcome {
                HStack(alignment: .top) {
                    VStack(alignment: .leading, spacing: 2) {
                        Txt(tr("Добро пожаловать"), 32, .textMain, .bold)
                        Txt(tr("Добавьте плейлист, чтобы начать смотреть"), 16, .textDim)
                    }
                    Spacer()
                    HStack(spacing: 8) {
                        ForEach(Lang.allCases, id: \.self) { l in Chip(l.title, state.settings.lang == l) { state.update { $0.lang = l } } }
                    }
                }
                .padding(.horizontal, 40).padding(.top, 34)
            } else {
                Header(title: tr("Плейлисты"), onBack: { state.back() })
            }
            VStack(alignment: .leading, spacing: 0) {
                if !welcome {
                    ScrollView {
                        VStack(spacing: 8) {
                            ForEach(state.sources) { s in row(s) }
                        }
                    }
                    Txt(tr("Добавить плейлист"), 18, .textMain, .bold).padding(.top, 10)
                } else {
                    Spacer()
                }
                HStack(spacing: 14) {
                    card(icon: "folder", title: tr("Из файла"), sub: tr("M3U или M3U8 с диска или флешки"), big: welcome) { state.go(.add(.file)) }
                    card(icon: "link", title: tr("По ссылке"), sub: tr("Обычная или сокращённая"), big: welcome) { state.go(.add(.link)) }
                    card(icon: "person.badge.plus", title: tr("Получить плейлист: регистрация у партнёра"), sub: tr("Нет плейлиста?"), big: welcome) { openPartnerLink() }
                }
                .padding(.top, 10)
                .padding(.bottom, welcome ? 130 : 24)
                if welcome {
                    Txt(tr("Плейлист выдаёт провайдер после регистрации, есть тестовый период. Партнёрская ссылка"), 12, .textDim, lines: 2)
                        .padding(.bottom, 24)
                }
            }
            .padding(.horizontal, 40)
        }
    }

    private func row(_ s: Source) -> some View {
        let active = s.id == state.activeID
        return HStack(spacing: 8) {
            Button { if active { state.home() } else { state.openSource(s) } } label: {
                HStack(spacing: 14) {
                    Image(systemName: s.type == .file ? "folder" : "link").font(.system(size: 21, weight: .semibold)).modifier(OnPress(normal: accent))
                    VStack(alignment: .leading, spacing: 1) {
                        Txt(s.name, 16, .textMain, .bold)
                        Txt("\(channelsText(s.count)) · \(dayName(s.updatedAt)), \(hm(s.updatedAt))", 12, .textDim).modifier(OnPress(normal: .textDim))
                    }
                    Spacer()
                    if active { Txt(tr("Открыт"), 13, accent, .bold).modifier(OnPress(normal: accent)) }
                }
                .padding(.horizontal, 16)
            }
            .buttonStyle(PressStyle(selected: active, idle: .surface1))
            .frame(height: 62)
            if !s.url.isEmpty { Btn(tr("Обновить"), icon: "arrow.clockwise") { state.refreshSource(s) } }
            Btn(ask == s.id ? tr("Точно удалить?") : tr("Удалить"), icon: "trash") {
                if ask == s.id { state.deleteSource(s); ask = nil } else {
                    ask = s.id
                    DispatchQueue.main.asyncAfter(deadline: .now() + 4) { if ask == s.id { ask = nil } }
                }
            }
        }
    }

    private func card(icon: String, title: String, sub: String, big: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 0) {
                Image(systemName: icon).font(.system(size: big ? 38 : 26, weight: .semibold)).modifier(OnPress(normal: accent))
                Spacer()
                Txt(title, 19, .textMain, .bold, lines: 2)
                Txt(sub, 13, .textDim, lines: 2).modifier(OnPress(normal: .textDim))
            }
            .padding(18)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .buttonStyle(PressStyle(radius: 18, idle: .surface1))
        .frame(height: big ? 190 : 140)
    }
}

/// Добавление плейлиста. Внизу всегда инструкция для выбранного способа.
struct AddScreen: View {
    @EnvironmentObject var state: AppState
    @Environment(\.accent) private var accent
    let type: SourceType
    @State private var busy = false
    @State private var error: String?
    @State private var url = ""
    @State private var name = ""

    var body: some View {
        VStack(spacing: 0) {
            Header(title: tr("Добавить плейлист"), onBack: { state.back() }) {
                HStack(spacing: 8) {
                    Chip(tr("Из файла"), type == .file) { if type != .file { state.back(); state.go(.add(.file)) } }
                    Chip(tr("По ссылке"), type == .link) { if type != .link { state.back(); state.go(.add(.link)) } }
                }
            }
            ZStack {
                Group {
                    switch type {
                    case .file: filePane
                    case .link: linkForm
                    }
                }
                if busy {
                    ZStack {
                        Color(hex: 0xCC0A0D12)
                        HStack(spacing: 16) { ProgressView().controlSize(.large).tint(accent); Txt(tr("Загружаю плейлист…"), 18) }
                    }
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .padding(.horizontal, 40)
            if let error {
                HStack(spacing: 10) {
                    Image(systemName: "exclamationmark.circle").foregroundColor(.textMain)
                    Txt(error, 15, .textMain, lines: 2)
                    Spacer()
                }
                .padding(12)
                .background(RoundedRectangle(cornerRadius: 12).fill(Color.errorFill))
                .padding(.horizontal, 40).padding(.vertical, 6)
            }
            VStack(alignment: .leading, spacing: 4) {
                HStack(spacing: 8) {
                    Image(systemName: "questionmark.circle").foregroundColor(accent)
                    Txt(tr("Как это сделать"), 15, .textMain, .bold)
                }
                Txt(type == .file ? fileHelp : linkHelp, 13.5, .helpText, lines: 8).fixedSize(horizontal: false, vertical: true)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 18).padding(.vertical, 12)
            .background(RoundedRectangle(cornerRadius: 16).fill(Color.surface1))
            .padding(.horizontal, 40).padding(.top, 6).padding(.bottom, 18)
        }
    }

    private var fileHelp: String {
        tr("1. Нажмите «Выбрать файл» и найдите файл .m3u или .m3u8. Подойдёт и флешка.\n2. Можно просто перетащить файл в окно приложения.\n3. Список сохранится в приложении, файл и флешку потом можно убрать.")
    }

    private var linkHelp: String {
        tr("1. Введите ссылку от провайдера. Подойдёт и короткая, например clck.ru/abc или bit.ly/abc. Писать http:// не обязательно.\n2. Нажмите «Загрузить» или Return. Приложение само откроет короткую ссылку и найдёт плейлист.\n3. Ссылку из письма или сообщения удобно вставить: ⌘V.")
    }

    private var filePane: some View {
        VStack(spacing: 14) {
            Image(systemName: "tray.and.arrow.down").font(.system(size: 46)).foregroundColor(accent)
            Txt(tr("Перетащите файл M3U в окно или выберите его на диске"), 18, .textMain, .semibold)
            Btn(tr("Выбрать файл…"), icon: "folder", primary: true) { pickFile() }
        }
    }

    private var linkForm: some View {
        VStack(spacing: 12) {
            Field(text: $url, hint: tr("Ссылка на плейлист"), autofocus: true) { load() }
            HStack(spacing: 12) {
                Field(text: $name, hint: tr("Название (не обязательно)")) { load() }
                Btn(tr("Загрузить"), icon: "arrow.down.circle", primary: true, height: 52) { load() }
            }
        }
    }

    private func run(_ f: @escaping () async -> String?) {
        guard !busy else { return }
        busy = true
        error = nil
        Task {
            error = await f()
            busy = false
        }
    }

    private func load() {
        let u = url, n = name
        run { await state.addLink(u, name: n) }
    }

    private func pickFile() {
        let panel = NSOpenPanel()
        panel.title = tr("Выберите плейлист")
        panel.allowedContentTypes = ["m3u", "m3u8"].compactMap { UTType(filenameExtension: $0) } + [.plainText]
        panel.allowsOtherFileTypes = true
        guard panel.runModal() == .OK, let file = panel.url else { return }
        run { await state.addFile(file) }
    }
}

/// Короткий адрес партнёрской ссылки на сайте автора. Меняется в одном месте.
let partnerURLString = "https://episode-lab.github.io/go/iptv/"

/// Открывает партнёрскую ссылку в браузере по умолчанию.
func openPartnerLink() {
    if let u = URL(string: partnerURLString) { NSWorkspace.shared.open(u) }
}

// MARK: - Настройки: плитки-разделы

private struct SettingsSection: Identifiable {
    let icon: String
    let title: String
    let sub: String
    var id: String { title }
}

struct SettingsScreen: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var epg: EPGStore
    @ObservedObject private var upd = UpdateStatus.shared
    @Environment(\.accent) private var accent
    @State private var sec = -1
    @State private var epgURL = ""

    static let updatesSection = 6

    private var secs: [SettingsSection] {
        [SettingsSection(icon: "paintpalette.fill", title: tr("Вид"), sub: tr("Язык, главный экран, цвет")),
         SettingsSection(icon: "play.circle.fill", title: tr("Плеер"), sub: tr("Движок, буфер, перемотка")),
         SettingsSection(icon: "tv", title: tr("Картинка"), sub: tr("Декодер, формат")),
         SettingsSection(icon: "headphones", title: tr("Звук"), sub: tr("Язык дорожки, громкость")),
         SettingsSection(icon: "list.bullet.rectangle", title: tr("Плейлисты и программа"), sub: tr("Списки каналов, телепрограмма, 18+")),
         SettingsSection(icon: "timer", title: tr("Таймер и запуск"), sub: tr("Остановка при бездействии, вход в систему")),
         SettingsSection(icon: "arrow.down.circle.fill", title: tr("Обновления"), sub: tr("Версия, проверка, автопроверка")),
         SettingsSection(icon: "iphone", title: tr("Пульт на телефоне"), sub: tr("QR-код, подключённые телефоны")),
         SettingsSection(icon: "video.fill", title: tr("Камеры"), sub: tr("Регистратор, окно камеры, проверка"))]
    }

    var body: some View {
        VStack(spacing: 0) {
            Header(title: sec < 0 ? tr("Настройки") : tr("Настройки") + "  ›  " + secs[sec].title,
                   onBack: { if sec >= 0 { sec = -1 } else { state.back() } }) {
                Txt("Episode IPTV \(UpdateCheck.current)", 13, .textDim)
            }
            if sec < 0 { tiles } else { section }
        }
        .onAppear {
            if let s = state.settingsSection { sec = s }
            state.settingsSection = nil
            epgURL = state.settings.epgURL
        }
        .onChange(of: state.settingsSection) { s in if let s { sec = s; state.settingsSection = nil } }
    }

    private var tiles: some View {
        let rows = stride(from: 0, to: secs.count, by: 4).map { Array(secs.indices[$0..<min($0 + 4, secs.count)]) }
        return VStack(spacing: 12) {
            ForEach(rows, id: \.self) { row in
                HStack(spacing: 12) {
                    ForEach(row, id: \.self) { i in
                        Button { sec = i } label: {
                            VStack(alignment: .leading, spacing: 0) {
                                Image(systemName: secs[i].icon).font(.system(size: 26)).foregroundColor(accent)
                                Spacer()
                                Txt(secs[i].title, 19, .textMain, .bold)
                                Txt(secs[i].sub, 12, .textDim, lines: 2)
                            }
                            .padding(20)
                            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
                            .overlay(RoundedRectangle(cornerRadius: 20).strokeBorder(Color.line))
                        }
                        .buttonStyle(PressStyle(radius: 20, idle: .surface1))
                    }
                    ForEach(0..<(4 - row.count), id: \.self) { _ in Color.clear }
                }
            }
        }
        .padding(.horizontal, 88).padding(.top, 6).padding(.bottom, 30)
    }

    private var section: some View {
        let s = state.settings
        return ScrollView {
            VStack(spacing: 8) {
                switch sec {
                case 0:
                    Line(tr("Язык")) { ForEach(Lang.allCases, id: \.self) { l in Chip(l.title, s.lang == l) { state.update { $0.lang = l } } } }
                    Line(tr("Главный экран")) { ForEach(HomeLayout.allCases, id: \.self) { l in Chip(l.title, s.layout == l) { state.update { $0.layout = l } } } }
                    if s.layout == .grid {
                        Line(tr("Каналов в ряду (сетка)")) { ForEach([6, 7, 8, 9, 10], id: \.self) { n in Chip("\(n)", s.gridCols == n) { state.update { $0.gridCols = n } } } }
                    }
                    Line(tr("Размер боковых панелей"), tr("Каналы и настройки поверх видео")) {
                        ForEach(Array([tr("Большой"), tr("Стандартный"), tr("Малый")].enumerated()), id: \.offset) { i, t in
                            Chip(t, s.menuSize == i) { state.update { $0.menuSize = i } }
                        }
                    }
                    Line(tr("Прозрачность панелей"), tr("Панели и меню поверх видео")) {
                        ForEach(Array([tr("Непрозрачный"), tr("25%"), tr("50%"), tr("Прозрачный")].enumerated()), id: \.offset) { i, t in
                            Chip(t, s.panelAlpha == i) { state.update { $0.panelAlpha = i } }
                        }
                    }
                    Line(tr("Цвет оформления")) {
                        ForEach(accents.indices, id: \.self) { i in
                            Button { state.update { $0.accent = i } } label: {
                                ZStack {
                                    Circle().fill(accents[i]).frame(width: s.accent == i ? 32 : 22)
                                    if s.accent == i { Image(systemName: "checkmark").font(.system(size: 13, weight: .bold)).foregroundColor(.ink) }
                                }
                            }
                            .buttonStyle(PressStyle(idle: .surface2, circle: true))
                            .frame(width: 42, height: 42)
                        }
                    }
                case 1:
                    Line(tr("Движок плеера"), tr("На Mac каналы играет VLC: он понимает HEVC и 4K в MPEG-TS, UDP, RTSP и несколько звуковых дорожек")) { Chip("VLC", true) {} }
                    Line(tr("Запас буфера"), tr("Медленный интернет — выбирайте 40–60 сек: канал включается дольше, но реже замирает")) {
                        ForEach(bufferSizes, id: \.self) { b in Chip("\(b) \(tr("сек"))", s.bufferSec == b) { state.update { $0.bufferSec = b } } }
                    }
                    Line(tr("Шаг перемотки"), tr("Клавиши ← и →")) {
                        ForEach(seekSteps, id: \.self) { b in Chip(b < 60 ? "\(b) \(tr("сек"))" : "\(b / 60) \(tr("мин"))", s.seekStep == b) { state.update { $0.seekStep = b } } }
                    }
                    SwitchLine(title: tr("Включать последний канал при запуске"), on: s.startLast) { state.update { $0.startLast.toggle() } }
                case 2:
                    Line(tr("Декодер видео"), tr("Программный — если на канале квадраты или чёрный экран. Сильнее нагружает Mac")) {
                        Chip(tr("Аппаратный"), !s.softVideo) { state.update { $0.softVideo = false } }
                        Chip(tr("Программный"), s.softVideo) { state.update { $0.softVideo = true } }
                    }
                    Line(tr("Формат"), tr("Для всех каналов. Формат, выбранный в плеере, запоминается для канала")) { ForEach(Aspect.allCases, id: \.self) { a in Chip(a.title, s.aspect == a) { state.update { $0.aspect = a } } } }
                case 3:
                    Line(tr("Предпочитаемый язык звука")) {
                        ForEach([("", tr("Как в потоке"))] + Lang.allCases.map { ($0.rawValue, $0.title) }, id: \.0) { c, t in
                            Chip(t, s.audioLang == c) { state.update { $0.audioLang = c } }
                        }
                    }
                    SwitchLine(title: tr("Выравнивать громкость"), sub: tr("Громкость одинаковая на всех каналах — не нужно убавлять и прибавлять при переключении"), on: s.level) {
                        state.update { $0.level.toggle() }
                    }
                case 4:
                    Line(tr("Плейлисты"), "\(state.sources.count)") { Btn(tr("Открыть"), icon: "text.badge.plus") { state.go(.sources) } }
                    Line(tr("Нет плейлиста?"), tr("Плейлист выдаёт провайдер после регистрации, есть тестовый период. Партнёрская ссылка")) {
                        Btn(tr("Получить плейлист: регистрация у партнёра"), icon: "person.badge.plus") { openPartnerLink() }
                    }
                    SwitchLine(title: tr("Скрывать группы 18+"), on: s.hideAdult) { state.update { $0.hideAdult.toggle() } }
                    Line(tr("Программа передач"), epg.status.isEmpty ? nil : epg.status) {
                        if epg.isLoading { ProgressView().controlSize(.small).tint(accent) }
                        Btn(tr("Обновить"), icon: "arrow.clockwise") { state.updateEPG(force: true) }
                    }
                    VStack(alignment: .leading, spacing: 0) {
                        Txt(tr("Своя ссылка на программу (XMLTV)"), 15, .textMain, .semibold)
                        Txt(state.epgURLs.isEmpty || !epgURL.isEmpty ? tr("Пусто — берётся из плейлиста")
                            : tr("Пусто — берётся из плейлиста") + ": " + state.epgURLs.joined(separator: ", "), 12, .textDim, lines: 2)
                        HStack(spacing: 10) {
                            Field(text: $epgURL, hint: "http://…/epg.xml.gz") { state.update { $0.epgURL = epgURL.trimmingCharacters(in: .whitespaces) } }
                            Btn(tr("Сохранить"), icon: "checkmark", height: 52) { state.update { $0.epgURL = epgURL.trimmingCharacters(in: .whitespaces) } }
                        }
                        .padding(.top, 8)
                    }
                    .padding(14)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(RoundedRectangle(cornerRadius: 16).fill(Color.surface1))
                case 5:
                    SwitchLine(title: tr("Остановка при бездействии"), sub: tr("Если не трогать клавиатуру и мышку, просмотр прервётся и откроется выбор канала"), on: s.idleOn) {
                        state.update { $0.idleOn.toggle() }
                    }
                    if s.idleOn {
                        Line(tr("Время до остановки") + ", " + tr("мин")) { ForEach(idleTimes, id: \.self) { m in Chip("\(m)", s.idleMin == m) { state.update { $0.idleMin = m } } } }
                    }
                    SwitchLine(title: tr("Открывать при входе в систему"), sub: tr("Mac сам откроет Episode IPTV после включения и входа"), on: state.openAtLogin) {
                        state.openAtLogin.toggle()
                    }
                case Remote.section:
                    RemoteSettings(remote: state.remote)
                case Cam.section:
                    SwitchLine(title: tr("Камера наблюдения"), sub: tr("Кнопка «Камера» в плеере и окно камеры поверх канала. Выключите, если камеры нет"), on: s.camOn) {
                        state.update { $0.camOn.toggle() }
                    }
                    if s.camOn { CamSettings() }
                default:
                    Line(tr("Установлена версия"), "Episode IPTV \(UpdateCheck.current)") {
                        if upd.checking { ProgressView().controlSize(.small).tint(accent) }
                        Btn(tr("Проверить обновления"), icon: "arrow.clockwise", primary: true) { Task { await UpdateCheck.run(manual: true) } }
                    }
                    Line(tr("Автопроверка"), tr("Новая версия открывается на странице релиза, приложение ничего не скачивает само")) {
                        ForEach(UpdFreq.allCases, id: \.self) { f in Chip(f.title, s.updFreq == f) { state.update { $0.updFreq = f } } }
                    }
                    if let t = upd.text {
                        Line(upd.newer ? tr("Доступна новая версия") : t, upd.newer ? t : nil) {
                            if upd.newer { Btn(tr("Открыть страницу релиза"), icon: "arrow.up.right.square", primary: true) { NSWorkspace.shared.open(UpdateCheck.page) } }
                        }
                    }
                    Txt(tr("Проверка обращается к api.github.com и передаёт только номер версии. Новая версия открывается на странице релиза."), 12, .textDim, lines: 4)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .padding(.horizontal, 4)
                }
            }
            .padding(.leading, 88).padding(.trailing, 54).padding(.bottom, 14)
        }
    }
}

/// Строка настройки: название слева, выбор справа.
struct Line<Content: View>: View {
    let title: String
    var sub: String?
    @ViewBuilder let content: Content

    init(_ title: String, _ sub: String? = nil, @ViewBuilder content: () -> Content) {
        self.title = title
        self.sub = sub
        self.content = content()
    }

    var body: some View {
        // ширина делится как в Android (weight 0.8 : 1.4), поэтому кнопки идут в ряд и переносятся, а не встают по одной
        SplitRow(weights: [0.8, 1.4], spacing: 12) {
            VStack(alignment: .leading, spacing: 1) {
                Txt(title, 15, .textMain, .semibold, lines: 2)
                if let sub { Txt(sub, 12, .textDim, lines: 3) }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            FlowRow(spacing: 8, lineSpacing: 6) { content }
        }
        .padding(.horizontal, 18).padding(.vertical, 11)
        .background(RoundedRectangle(cornerRadius: 16).fill(Color.surface1))
    }
}

/// Переключатель «Вкл / Выкл» во всю ширину.
struct SwitchLine: View {
    @Environment(\.accent) private var accent
    let title: String
    var sub: String?
    let on: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 0) {
                VStack(alignment: .leading, spacing: 1) {
                    Txt(title, 15, .textMain, .semibold)
                    if let sub { Txt(sub, 12, .textDim, lines: 2) }
                }
                Spacer(minLength: 16)
                Txt(on ? tr("Вкл") : tr("Выкл"), 13, .textDim, .semibold).modifier(OnPress(normal: .textDim))
                Spacer().frame(width: 10)
                ZStack(alignment: on ? .trailing : .leading) {
                    Capsule().fill(on ? accent : Color.starOff).frame(width: 50, height: 28)
                    Circle().fill(Color.white).frame(width: 20, height: 20).padding(4)
                }
            }
            .padding(.horizontal, 18).padding(.vertical, 10)
        }
        .buttonStyle(PressStyle(radius: 16, idle: .surface1))
        .frame(minHeight: 60)
    }
}

/// Строка из частей с долями ширины (как Modifier.weight в Compose); части выровнены по центру по высоте.
struct SplitRow: Layout {
    var weights: [CGFloat]
    var spacing: CGFloat = 12

    private func widths(_ total: CGFloat, _ n: Int) -> [CGFloat] {
        let w = (0..<n).map { $0 < weights.count ? weights[$0] : 1 }
        let sum = max(0.001, w.reduce(0, +))
        let free = max(0, total - spacing * CGFloat(max(0, n - 1)))
        return w.map { free * $0 / sum }
    }

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        guard let total = proposal.width, total.isFinite else {
            let sizes = subviews.map { $0.sizeThatFits(.unspecified) }
            return CGSize(width: sizes.map(\.width).reduce(0, +) + spacing * CGFloat(max(0, sizes.count - 1)),
                          height: sizes.map(\.height).max() ?? 0)
        }
        let ws = widths(total, subviews.count)
        let h = subviews.indices.map { subviews[$0].sizeThatFits(ProposedViewSize(width: ws[$0], height: nil)).height }.max() ?? 0
        return CGSize(width: total, height: h)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        let ws = widths(bounds.width, subviews.count)
        var x = bounds.minX
        for i in subviews.indices {
            let h = subviews[i].sizeThatFits(ProposedViewSize(width: ws[i], height: nil)).height
            subviews[i].place(at: CGPoint(x: x, y: bounds.midY - h / 2), proposal: ProposedViewSize(width: ws[i], height: h))
            x += ws[i] + spacing
        }
    }
}

/// Кнопки в строку с переносом, выровненные по правому краю.
struct FlowRow: Layout {
    var spacing: CGFloat = 8
    var lineSpacing: CGFloat = 8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let rows = arrange(width: proposal.width ?? .infinity, subviews: subviews)
        let height = rows.reduce(0) { $0 + $1.height } + lineSpacing * CGFloat(max(0, rows.count - 1))
        let width = rows.map(\.width).max() ?? 0
        return CGSize(width: proposal.width ?? width, height: height)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var y = bounds.minY
        for row in arrange(width: bounds.width, subviews: subviews) {
            var x = bounds.maxX - row.width
            for i in row.items {
                let size = subviews[i].sizeThatFits(.unspecified)
                subviews[i].place(at: CGPoint(x: x, y: y + (row.height - size.height) / 2), proposal: ProposedViewSize(size))
                x += size.width + spacing
            }
            y += row.height + lineSpacing
        }
    }

    private func arrange(width: CGFloat, subviews: Subviews) -> [(items: [Int], width: CGFloat, height: CGFloat)] {
        var rows: [(items: [Int], width: CGFloat, height: CGFloat)] = []
        var cur: [Int] = [], w: CGFloat = 0, h: CGFloat = 0
        for i in subviews.indices {
            let size = subviews[i].sizeThatFits(.unspecified)
            if !cur.isEmpty && w + spacing + size.width > width {
                rows.append((cur, w, h))
                cur = []; w = 0; h = 0
            }
            w += (cur.isEmpty ? 0 : spacing) + size.width
            h = max(h, size.height)
            cur.append(i)
        }
        if !cur.isEmpty { rows.append((cur, w, h)) }
        return rows
    }
}
