// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import SwiftUI
import VLCKit

/// Камера наблюдения поверх канала (как в Android и в версии для Windows и Linux). В маленьком окне — лёгкий поток регистратора.
/// Настройки камеры лежат в тех же настройках приложения (UserDefaults), ключи «cam.*». Адрес с логином и паролем в журнал не пишется.
@MainActor
final class Cam: NSObject, ObservableObject {
    /// 0 — Hikvision, 1 — Dahua, 2 — свои ссылки.
    static let own = 2
    /// Номер раздела «Камеры» в настройках.
    static let section = 7

    @Published private(set) var shown = false
    @Published private(set) var swapped = false
    /// Окно закрыто, но VLC ещё останавливается: картинка скрыта, а её NSView остаётся на месте до конца остановки.
    @Published private(set) var closing = false
    @Published private(set) var index = 0
    @Published private(set) var state = ""
    @Published var corner: Int { didSet { d.set(corner, forKey: "cam.corner") } }
    @Published var size: Int { didSet { d.set(size, forKey: "cam.size") } }
    @Published var kind: Int { didSet { d.set(kind, forKey: "cam.kind"); index = 0; if attached > 0 && !closing { start() } } }
    @Published var hd: Bool { didSet { d.set(hd, forKey: "cam.hd") } }

    /// Сюда кладётся NSView текущего потока; контейнер переносится между окном камеры и проверкой в настройках.
    let container: NSView

    private let d = AppPaths.defaults
    // своя библиотека VLC: без звука и без надписей поверх картинки
    private lazy var lib = VLCLibrary(options: ["--no-audio", "--no-stats", "--quiet", "--no-video-title-show", "--no-osd"])
    private var player: VLCMediaPlayer?
    private var view: CamVideoView?
    /// Остановка RTSP ждёт сеть и может длиться секундами: она идёт не в главном потоке.
    private let work = DispatchQueue(label: "local.iptvplayer.cam.stop")
    private var stopping = 0
    private var again = false
    /// Сколько мест на экране сейчас показывают картинку (окно камеры, проверка в настройках).
    private var attached = 0
    private var retryTask: Task<Void, Never>?
    private var watchTask: Task<Void, Never>?

    override init() {
        let d = AppPaths.defaults
        corner = min(3, max(0, d.object(forKey: "cam.corner") == nil ? 1 : d.integer(forKey: "cam.corner")))
        size = min(2, max(0, d.object(forKey: "cam.size") == nil ? 1 : d.integer(forKey: "cam.size")))
        kind = min(2, max(0, d.integer(forKey: "cam.kind")))
        hd = d.bool(forKey: "cam.hd")
        container = NSView(frame: NSRect(x: 0, y: 0, width: 360, height: 202))
        container.wantsLayer = true
        container.autoresizingMask = [.width, .height]
        super.init()
    }

    // MARK: - Настройки

    func get(_ k: String) -> String { d.string(forKey: "cam." + k) ?? "" }

    /// Сохранить поля настроек; видимая картинка переподключается.
    func save(host: String, user: String, pass: String, cams: String, links: String) {
        let t = { (s: String) in s.trimmingCharacters(in: .whitespacesAndNewlines) }
        d.set(t(host), forKey: "cam.host")
        d.set(t(user), forKey: "cam.user")
        d.set(pass, forKey: "cam.pass")
        d.set(t(cams), forKey: "cam.cams")
        d.set(t(links), forKey: "cam.links")
        index = 0
        if attached > 0 && !closing { start() }
    }

    var ready: Bool { kind == Self.own ? !links().isEmpty : !get("host").trimmingCharacters(in: .whitespaces).isEmpty }

    private func links() -> [String] {
        get("links").components(separatedBy: CharacterSet(charactersIn: " \n\t,;")).map { $0.trimmingCharacters(in: .whitespaces) }.filter { $0.contains("://") }
    }

    /// «1-4» → 1, 2, 3, 4; «1,2,5» → 1, 2, 5. Пусто — 1-4.
    func cams() -> [Int] {
        var out: [Int] = []
        let text = get("cams").isEmpty ? "1-4" : get("cams")
        for p in text.components(separatedBy: CharacterSet(charactersIn: ", ;")) where !p.isEmpty {
            let r = p.split(separator: "-").compactMap { Int($0.trimmingCharacters(in: .whitespaces)).map { min(64, max(1, $0)) } }
            if r.count == 1 { out.append(r[0]) } else if r.count == 2 && r[0] <= r[1] { out += Array(r[0]...r[1]) }
        }
        var seen = Set<Int>()
        out = out.filter { seen.insert($0).inserted }
        return out.isEmpty ? [1] : out
    }

    private var count: Int { kind == Self.own ? max(1, links().count) : cams().count }
    var label: Int { kind == Self.own ? index + 1 : cams().indices.contains(index) ? cams()[index] : 1 }

    /// Адрес потока. main — основной (чёткий) поток, иначе лёгкий. Форматы — как в версии для Windows и Linux.
    func url(main: Bool) -> String? {
        if kind == Self.own { let l = links(); return l.indices.contains(index) ? l[index] : nil }
        var host = get("host").trimmingCharacters(in: .whitespaces)
        if host.lowercased().hasPrefix("rtsp://") { host = String(host.dropFirst(7)) }
        while host.hasSuffix("/") { host.removeLast() }
        if !host.contains(":") { host += ":554" }
        let n = label
        return kind == 1 ? "rtsp://\(host)/cam/realmonitor?channel=\(n)&subtype=\(main ? 0 : 1)"
            : "rtsp://\(host)/Streaming/Channels/\(n)\(main ? "01" : "02")"
    }

    /// rtsp://логин:пароль@адрес/… — символы логина и пароля закодированы.
    static func withLogin(_ u: String, user: String, pass: String) -> String {
        let ok = CharacterSet(charactersIn: "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-._~")
        func enc(_ s: String) -> String { s.addingPercentEncoding(withAllowedCharacters: ok) ?? s }
        guard let r = u.range(of: "rtsp://", options: [.caseInsensitive, .anchored]) else { return u }
        return u.replacingCharacters(in: r, with: "rtsp://\(enc(user)):\(enc(pass))@")
    }

    /// Кадр камеры (только для проверки в демо-режиме).
    func saveFrame(to path: String) {
        player?.saveVideoSnapshot(at: path, withWidth: 0, andHeight: 0)
    }

    // MARK: - Окно

    func toggle(_ app: AppState) {
        if closing {
            // открыли снова, пока прежний поток закрывается: запуск — после остановки
            closing = false
            again = true
            if stopping == 0 { again = false; if attached > 0 { start() } }
        } else if shown {
            close()
        } else if !ready {
            app.say(tr("Сначала укажите камеру в настройках"))
            app.openSettings(section: Self.section)
        } else {
            shown = true
        }
    }

    /// Закрыть окно. Канал сразу возвращается на весь экран; картинка камеры скрыта, её NSView убирается после остановки VLC.
    func close() {
        guard shown, !closing else { return }
        swapped = false
        closing = true
        stop()
        if stopping == 0 { closing = false; shown = false }
    }

    func swap() {
        guard shown, !closing else { return }
        swapped.toggle()
        if hd && kind != Self.own && attached > 0 { start() }
    }

    func step(_ dlt: Int) {
        let n = count
        index = ((index + dlt) % n + n) % n
        if attached > 0 && !closing { start() }
    }

    func nextSize() { size = (size + 1) % 3 }
    func nextCorner() { corner = (corner + 1) % 4 }

    /// Место маленького окна в области size (как mini() в версии для Windows и Linux).
    func miniRect(_ area: CGSize) -> CGRect {
        let w = CGFloat([260, 360, 480][min(2, max(0, size))])
        let h = w * 9 / 16
        let x: CGFloat = corner % 2 == 0 ? 20 : area.width - 20 - w
        let y: CGFloat = corner < 2 ? 84 : area.height - 84 - h
        return CGRect(x: x, y: y, width: w, height: h)
    }

    var bottom: Bool { corner >= 2 }

    // MARK: - Поток

    /// Картинка живёт, пока она на экране: ушли в меню — поток закрыт.
    func attach() {
        attached += 1
        if attached == 1 && !closing { start() }
    }

    func detach() {
        attached = max(0, attached - 1)
        if attached == 0 { stop(); state = "" }
    }

    private func start() {
        stop()
        // окно закрывается: новый поток не нужен
        if closing { again = true; return }
        index = min(max(0, index), count - 1)
        let full = swapped && shown && hd && kind != Self.own
        guard let u = url(main: full) else { state = tr("Сначала укажите камеру в настройках"); return }
        state = tr("подключение…")
        let user = get("user")
        let src = !user.isEmpty && kind != Self.own ? Self.withLogin(u, user: user, pass: get("pass")) : u
        guard let link = URL(string: src) ?? src.addingPercentEncoding(withAllowedCharacters: .urlFragmentAllowed).flatMap(URL.init(string:)) else {
            state = tr("Сначала укажите камеру в настройках")
            return
        }
        // у каждого потока своё NSView: новая камера не ждёт, пока прежний поток закроет соединение
        let v = CamVideoView(frame: container.bounds)
        container.addSubview(v)
        let media = VLCMedia(url: link)
        media.addOption(":network-caching=400")
        media.addOption(":no-audio")
        media.addOption(":rtsp-tcp")
        if !user.isEmpty {
            media.addOption(":rtsp-user=\(user)")
            media.addOption(":rtsp-pwd=\(get("pass"))")
        }
        let mp = VLCMediaPlayer(library: lib)
        mp.drawable = v
        mp.delegate = self
        mp.media = media
        player = mp
        view = v
        mp.play()
        watchVideo(mp, tries: 60)
        // VLC не всегда сообщает о недоступном адресе: нет картинки 20 секунд — пробуем снова
        watchTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: 20_000_000_000)
            guard let self, !Task.isCancelled, self.player === mp, !self.state.isEmpty else { return }
            self.lost(mp)
        }
    }

    /**
     Порядок остановки важен (урок Android, коммит 247f685). Сначала VLC закрывает поток и вывод картинки,
     и только потом её NSView убирается из окна. Остановка идёт в фоне; до её конца NSView скрыта.
     */
    private func stop() {
        retryTask?.cancel(); retryTask = nil
        watchTask?.cancel(); watchTask = nil
        guard let p = player else { return }
        player = nil
        p.delegate = nil
        let v = view
        view = nil
        v?.isHidden = true
        stopping += 1
        work.async {
            p.stop()
            Task { @MainActor [weak self] in
                // плеер и его NSView освобождаются в главном потоке, когда VLC уже остановлен
                withExtendedLifetime(p) { v?.removeFromSuperview() }
                self?.stopped()
            }
        }
    }

    private func stopped() {
        stopping -= 1
        guard stopping == 0 else { return }
        if closing { closing = false; shown = false; again = false }
        else if again { again = false; if attached > 0 { start() } }
    }

    private func lost(_ mp: VLCMediaPlayer) {
        guard player === mp else { return }
        state = tr("нет связи, пробую снова…")
        retryTask?.cancel()
        retryTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: 5_000_000_000)
            guard let self, !Task.isCancelled, self.attached > 0, !self.closing, self.player === mp else { return }
            self.start()
        }
    }

    fileprivate func changed(_ mp: VLCMediaPlayer) {
        guard player === mp else { return }
        switch mp.state {
        case .error, .ended, .stopped: lost(mp)
        case .playing: if Cam.hasPicture(mp) { state = "" } else { watchVideo(mp, tries: 40) }
        default: break
        }
    }

    /// Картинка пошла: вывод создан, известен размер кадра или декодирован хотя бы один кадр.
    private static func hasPicture(_ mp: VLCMediaPlayer) -> Bool {
        mp.hasVideoOut || mp.videoSize.width > 0 || (mp.media?.numberOfDisplayedPictures ?? 0) > 0
    }

    /// Живой RTSP: при «playing» вывода картинки ещё нет, а время не идёт. Подпись «подключение…» снимаем, когда кадр появился.
    private func watchVideo(_ mp: VLCMediaPlayer, tries: Int) {
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { [weak self] in
            guard let self, self.player === mp, !self.state.isEmpty else { return }
            if Cam.hasPicture(mp) { self.state = "" } else if tries > 0 { self.watchVideo(mp, tries: tries - 1) }
        }
    }

    fileprivate func ticked(_ mp: VLCMediaPlayer) {
        if player === mp, !state.isEmpty, mp.time.intValue > 0 { state = "" }
    }
}

extension Cam: VLCMediaPlayerDelegate {
    nonisolated func mediaPlayerStateChanged(_ aNotification: Notification) {
        guard let mp = aNotification.object as? VLCMediaPlayer else { return }
        Task { @MainActor in self.changed(mp) }
    }

    nonisolated func mediaPlayerTimeChanged(_ aNotification: Notification) {
        guard let mp = aNotification.object as? VLCMediaPlayer else { return }
        Task { @MainActor in self.ticked(mp) }
    }
}

// MARK: - Вид

/**
 Место для картинки одного потока камеры. Не VLCVideoView: тот рисует фон через lockFocus в drawRect,
 а в окне со слоями (layer-backed) это ошибка AppKit и падение программы при скрытии и закрытии окна камеры.
 Вывод VLC сам добавляет сюда свой NSView.
 */
final class CamVideoView: NSView {
    override init(frame: NSRect) {
        super.init(frame: frame)
        wantsLayer = true
        layer?.backgroundColor = NSColor.black.cgColor
        autoresizingMask = [.width, .height]
    }

    required init?(coder: NSCoder) { nil }

    @objc func addVoutSubview(_ v: NSView) {
        v.frame = bounds
        v.autoresizingMask = [.width, .height]
        addSubview(v)
    }

    @objc func removeVoutSubview(_ v: NSView) { v.removeFromSuperview() }
}

/// Картинка камеры: контейнер Cam переносится в это место экрана.
struct CamSurface: NSViewRepresentable {
    let cam: Cam
    var alpha: CGFloat = 1

    func makeNSView(context: Context) -> NSView {
        let host = NSView()
        host.wantsLayer = true
        attach(to: host)
        return host
    }

    func updateNSView(_ host: NSView, context: Context) {
        if cam.container.superview !== host { attach(to: host) }
        let a = cam.closing ? 0 : alpha
        cam.container.isHidden = a == 0
        cam.container.alphaValue = max(0.01, a)
        host.layer?.backgroundColor = alpha >= 1 && !cam.closing ? NSColor.black.cgColor : NSColor.clear.cgColor
    }

    private func attach(to host: NSView) {
        cam.container.removeFromSuperview()
        cam.container.frame = host.bounds
        cam.container.autoresizingMask = [.width, .height]
        host.addSubview(cam.container)
    }
}

/// «Камера 3 · подключение…»
struct CamLabel: View {
    @ObservedObject var cam: Cam

    var body: some View {
        Txt("\(tr("Камера")) \(cam.label)\(cam.state.isEmpty ? "" : " · " + cam.state)", 11, .textMain, .semibold)
            .padding(.horizontal, 8).padding(.vertical, 3)
            .background(RoundedRectangle(cornerRadius: 8).fill(Color(hex: 0xF00A0D12)))
            .padding(6)
    }
}

/// Слой с картинкой камеры под экранами: маленькое окно в углу или, после обмена, весь экран.
struct CamLayer: View {
    @EnvironmentObject var cam: Cam
    let alpha: Double
    var top: CGFloat = 0

    var body: some View {
        GeometryReader { g in
            let r = cam.swapped ? CGRect(origin: .zero, size: g.size) : cam.miniRect(g.size)
            ZStack(alignment: cam.swapped ? .top : cam.bottom ? .bottomLeading : .topLeading) {
                CamSurface(cam: cam, alpha: cam.swapped ? 1 : CGFloat(alpha))
                // на весь экран подпись сверху по центру: слева сверху кнопки окна и «Назад»
                if !cam.closing { CamLabel(cam: cam).padding(.top, cam.swapped ? top : 0) }
            }
            .frame(width: max(1, r.width), height: max(1, r.height))
            .offset(x: r.minX, y: r.minY)
        }
        .allowsHitTesting(false)
        .onAppear { cam.attach() }
        .onDisappear { cam.detach() }
    }
}

/// Кнопки на маленьком окне. Щелчок по самому окну меняет камеру и канал местами.
struct CamControls: View {
    @EnvironmentObject var cam: Cam
    let bar: Bool
    let alpha: Double

    var body: some View {
        if cam.shown && !cam.closing {
            GeometryReader { g in
                let r = cam.miniRect(g.size)
                ZStack(alignment: cam.bottom ? .top : .bottom) {
                    Color.clear.contentShape(Rectangle()).onTapGesture { cam.swap() }
                        .help(tr("Поменять камеру и канал местами"))
                    if bar {
                        HStack(spacing: 4) {
                            RoundBtn(icon: "chevron.left", size: 34, help: tr("Предыдущая камера")) { cam.step(-1) }
                            RoundBtn(icon: "chevron.right", size: 34, help: tr("Следующая камера")) { cam.step(1) }
                            RoundBtn(icon: "arrow.left.arrow.right", size: 34, help: tr("Поменять камеру и канал местами")) { cam.swap() }
                            RoundBtn(icon: "arrow.up.left.and.arrow.down.right", size: 34, help: tr("Размер окна")) { cam.nextSize() }
                            RoundBtn(icon: "pip", size: 34, help: tr("Место окна")) { cam.nextCorner() }
                            RoundBtn(icon: "xmark", size: 34, help: tr("Закрыть")) { cam.close() }
                        }
                        .padding(4)
                        .background(Capsule().fill(Color(hex: 0xFF0A0D12).opacity(alpha)))
                        .padding(4)
                    }
                }
                .frame(width: r.width, height: r.height)
                .offset(x: r.minX, y: r.minY)
            }
        }
    }
}

/// Раздел настроек «Камеры».
struct CamSettings: View {
    @EnvironmentObject var cam: Cam
    @State private var host = ""
    @State private var user = ""
    @State private var pass = ""
    @State private var list = ""
    @State private var links = ""
    @State private var done = false
    @State private var test = false

    var body: some View {
        VStack(spacing: 8) {
            Txt(tr("Кнопка «Камера» в панели плеера открывает окно камеры поверх канала. Щелчок по окну меняет камеру и канал местами. Esc возвращает канал на весь экран."), 13, .textDim, lines: 4)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal, 4)
            Line(tr("Что подключаем")) {
                ForEach(Array(["Hikvision", "Dahua", tr("Своя ссылка")].enumerated()), id: \.offset) { i, t in
                    Chip(t, cam.kind == i) { cam.kind = i }
                }
            }
            VStack(alignment: .leading, spacing: 10) {
                if cam.kind == Cam.own {
                    CamField(text: $links, hint: tr("Ссылки rtsp://… через пробел, по одной на камеру")) { done = false }
                } else {
                    HStack(spacing: 10) {
                        CamField(text: $host, hint: tr("Адрес регистратора, например 192.0.2.10")) { done = false }.frame(maxWidth: .infinity)
                        CamField(text: $list, hint: tr("Камеры: 1-4 или 1,2,5")) { done = false }.frame(width: 220)
                    }
                }
                HStack(spacing: 10) {
                    CamField(text: $user, hint: tr("Логин")) { done = false }
                    CamField(text: $pass, hint: tr("Пароль"), secret: true) { done = false }
                }
                HStack(spacing: 10) {
                    Btn(done ? tr("Сохранено") : tr("Сохранить"), icon: "checkmark", primary: true) { save() }
                    Btn(test ? tr("Закрыть проверку") : tr("Проверить"), icon: "video.fill") {
                        if test { test = false } else { save(); if cam.ready { test = true } }
                    }
                }
                // проверка: картинка камеры прямо в настройках
                if test {
                    ZStack(alignment: .topLeading) {
                        CamSurface(cam: cam)
                        CamLabel(cam: cam)
                    }
                    .frame(width: 400, height: 225)
                    .clipShape(RoundedRectangle(cornerRadius: 10))
                    .onAppear { cam.attach() }
                    .onDisappear { cam.detach() }
                }
            }
            .padding(14)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 16).fill(Color.surface1))
            Line(tr("Размер окна")) {
                ForEach(Array([tr("Маленькое"), tr("Среднее"), tr("Большое")].enumerated()), id: \.offset) { i, t in
                    Chip(t, cam.size == i) { cam.size = i }
                }
            }
            Line(tr("Место окна")) {
                ForEach(Array([tr("Слева сверху"), tr("Справа сверху"), tr("Слева снизу"), tr("Справа снизу")].enumerated()), id: \.offset) { i, t in
                    Chip(t, cam.corner == i) { cam.corner = i }
                }
            }
            if cam.kind != Cam.own {
                SwitchLine(title: tr("Чёткая картинка на весь экран"),
                           sub: tr("Когда камера на весь экран, брать основной поток вместо лёгкого. Если картинка дёргается или не идёт — выключите"),
                           on: cam.hd) { cam.hd.toggle() }
            }
        }
        .onAppear {
            host = cam.get("host"); user = cam.get("user"); pass = cam.get("pass"); list = cam.get("cams"); links = cam.get("links")
        }
    }

    private func save() {
        cam.save(host: host, user: user, pass: pass, cams: list, links: links)
        done = true
    }
}

/// Поле ввода с подписью сверху; secret — пароль (символы скрыты).
private struct CamField: View {
    @Environment(\.accent) private var accent
    @Binding var text: String
    let hint: String
    var secret = false
    var edited: () -> Void = {}
    @FocusState private var focused: Bool

    init(text: Binding<String>, hint: String, secret: Bool = false, edited: @escaping () -> Void = {}) {
        _text = text
        self.hint = hint
        self.secret = secret
        self.edited = edited
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Txt(hint, 12, .textDim, .semibold)
            Group {
                if secret { SecureField("", text: $text) } else { TextField("", text: $text) }
            }
            .textFieldStyle(.plain)
            .font(AppFont.font(16, .regular))
            .foregroundColor(.textMain)
            .focused($focused)
            .onChange(of: text) { _ in edited() }
            .padding(.horizontal, 16)
            .frame(height: 46)
            .background(RoundedRectangle(cornerRadius: 12).fill(Color.surface2))
            .overlay(RoundedRectangle(cornerRadius: 12).strokeBorder(focused ? accent : .clear, lineWidth: 2))
        }
    }
}
