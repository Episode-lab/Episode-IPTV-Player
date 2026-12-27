// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import SwiftUI

/// Просмотр на всё окно. home = true — главный экран «Сразу видео».
struct PlayerScreen: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine
    @Environment(\.accent) private var accent
    let home: Bool
    @State private var lastMove = Date.distantPast

    var body: some View {
        ZStack {
            Color.clear
                .contentShape(Rectangle())
                .onTapGesture(count: 2) { state.toggleFullscreen() }
                .onTapGesture {
                    if state.bar && state.sheet == nil { state.hideBar() } else { state.sheet = nil; state.showBar() }
                }
            center
            if !state.digits.isEmpty {
                VStack { HStack { Spacer(); Txt(state.digits, 54, .textMain, .bold).padding(30) }; Spacer() }
                    .allowsHitTesting(false)
            }
            if state.settings.camOn {
                CamControls(bar: state.bar && !state.panelOpen && state.sheet == nil, alpha: state.settings.panelOpacity)
            }
            if state.bar && !state.panelOpen {
                PlayerControls(home: home).transition(.opacity)
            }
            if let s = state.sheet {
                OptionsSheet(sheet: s).id(s).environment(\.menuScale, state.settings.menuScale)
            }
            if state.panelOpen {
                SidePanel { state.panelOpen = false }.environment(\.menuScale, state.settings.menuScale)
            }
        }
        .animation(.easeInOut(duration: 0.2), value: state.bar)
        .onContinuousHover { phase in
            // движение мыши показывает панель; таймер скрытия перезапускаем не чаще раза в полсекунды
            guard case .active = phase, !state.bar || Date().timeIntervalSince(lastMove) > 0.5 else { return }
            lastMove = Date()
            state.showBar()
        }
        .onAppear {
            if home && engine.channel == nil { state.panelOpen = true }
            state.showBar()
        }
        .onChange(of: engine.channel?.id) { id in
            if id != nil { state.showBar() } else if !home { state.back() }
        }
    }

    @ViewBuilder private var center: some View {
        Group {
            if engine.pendingSeek != 0 {
                let d = engine.pendingSeek
                let target = min(engine.contentSec + d, Date().timeIntervalSince1970)
                Pill(alpha: state.settings.panelOpacity, text: (d > 0 ? "+" : "−") + dur(abs(d)) + (engine.isVod ? "" : "   →   " + hm(target)))
            } else if let m = engine.message {
                Pill(alpha: state.settings.panelOpacity, text: m)
            } else if engine.buffering && engine.channel != nil {
                ProgressView().controlSize(.large).tint(accent)
            } else if engine.channel == nil {
                Pill(alpha: state.settings.panelOpacity, text: tr("Выберите канал"))
            }
        }
        .allowsHitTesting(false)
    }
}

private struct Pill: View {
    let alpha: Double
    let text: String

    var body: some View {
        Txt(text, 20, .textMain, .semibold, lines: 3)
            .multilineTextAlignment(.center)
            .padding(.horizontal, 24).padding(.vertical, 14)
            .background(RoundedRectangle(cornerRadius: 18).fill(Color(hex: 0xFF0B1018).opacity(alpha)))
            .frame(maxWidth: 640)
    }
}

/// Панель внизу: канал и передача, полоса передачи, три группы кнопок.
private struct PlayerControls: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine
    @EnvironmentObject var cam: Cam
    @Environment(\.accent) private var accent
    let home: Bool

    var body: some View {
        VStack {
            if !home {
                HStack {
                    RoundBtn(icon: "arrow.left", idle: Color(hex: 0xFF0B1018).opacity(state.settings.panelOpacity), help: tr("Назад") + " (Esc)") { state.back() }
                    Spacer()
                }
                .padding(18)
                .padding(.top, state.isFullscreen ? 0 : 22)
            }
            Spacer()
            VStack(spacing: 0) {
                if let ch = engine.channel {
                    channelLine(ch)
                    SeekLine()
                }
                buttons
            }
            .padding(.horizontal, 18).padding(.top, 14).padding(.bottom, 8)
            .background(RoundedRectangle(cornerRadius: 24).fill(Color(hex: 0xFF0B1018).opacity(state.settings.panelOpacity)))
            .overlay(RoundedRectangle(cornerRadius: 24).strokeBorder(Color.line))
            .padding(.horizontal, 24).padding(.bottom, 18)
        }
    }

    private func channelLine(_ ch: Channel) -> some View {
        let p = engine.program
        let live = engine.atLive
        return HStack(spacing: 0) {
            Logo(name: ch.name, url: state.logo(ch), width: 58, height: 44, font: 16)
            Spacer().frame(width: 14)
            VStack(alignment: .leading, spacing: 3) {
                HStack(spacing: 6) {
                    Txt("\(ch.num)", 14, accent, .bold)
                    Txt(ch.name, 19, .textMain, .bold).layoutPriority(1)
                    ForEach(engine.info.components(separatedBy: " · ").filter { !$0.isEmpty }, id: \.self) { Tag($0) }
                    Tag(engine.engineName)
                    if ch.archiveDays > 0 { Tag("\(tr("Архив")) \(ch.archiveDays) \(tr("дн."))") }
                }
                HStack(spacing: 8) {
                    if !engine.isVod {
                        Txt(live ? "LIVE" : engine.archive ? tr("Запись") : "−" + dur(Date().timeIntervalSince1970 - engine.contentSec), 10, .white, .bold)
                            .padding(.horizontal, 6).padding(.vertical, 1)
                            .background(RoundedRectangle(cornerRadius: 5).fill(live ? Color.liveRed : Color.hover))
                    }
                    Txt(p?.title ?? tr("Нет программы передач"), 14, .textDim, .semibold)
                }
            }
            Spacer(minLength: 10)
            if let p, ch.archiveDays > 0 {
                Btn(tr("С начала"), icon: "backward.end.fill", height: 38) { engine.seekToContent(p.start.timeIntervalSince1970) }
                Spacer().frame(width: 16)
            }
            Txt(hm(state.now), 24, .textMain, .bold)
        }
    }

    private var buttons: some View {
        let ch = engine.channel
        let fav = ch.map { state.isFavorite($0) } ?? false
        let step = stepText(state.settings.seekStep)
        return HStack(spacing: 0) {
            HStack(spacing: 0) {
                Ctl(icon: "list.bullet", label: tr("Список"), help: "L") { state.list() }
                Ctl(icon: "arrow.uturn.backward", label: tr("Возврат"), help: "⌫") { state.previous() }
                Ctl(icon: "dot.radiowaves.left.and.right", label: tr("Эфир"), help: "⌘⇧L") { engine.goLive() }
                Ctl(icon: "gobackward", label: tr("Архив"), help: "⌘⇧G") { state.go(.guide(archiveOnly: true, channelID: ch?.id)) }
                Ctl(icon: "calendar", label: tr("Программа"), help: "G") { state.go(.guide(archiveOnly: false, channelID: ch?.id)) }
                Spacer(minLength: 0)
            }
            .frame(maxWidth: .infinity)
            Ctl(icon: "backward.end.fill", label: tr("Пред."), help: "↓") { state.step(-1) }
            Ctl(icon: "backward.fill", label: "−\(step)", help: "←") { engine.seekBy(-TimeInterval(state.settings.seekStep)) }
            Button { engine.togglePause() } label: {
                Image(systemName: engine.paused ? "play.fill" : "pause.fill").font(.system(size: 24, weight: .bold)).foregroundColor(.ink)
            }
            .buttonStyle(PressStyle(idle: accent, activeFill: .white, circle: true))
            .frame(width: 54, height: 54)
            .padding(.horizontal, 6)
            .help((engine.paused ? tr("Смотреть") : tr("Пауза")) + " (" + tr("пробел") + ")")
            Ctl(icon: "forward.fill", label: "+\(step)", help: "→") { engine.seekBy(TimeInterval(state.settings.seekStep)) }
            Ctl(icon: "forward.end.fill", label: tr("След."), help: "↑") { state.step(1) }
            HStack(spacing: 0) {
                Spacer(minLength: 0)
                VolumeControl()
                if state.settings.camOn {
                    Ctl(icon: "video.fill", label: tr("Камера"), tint: cam.shown && !cam.closing ? accent : .textMain) { cam.toggle(state) }
                }
                Ctl(icon: fav ? "star.fill" : "star", label: tr("В избр."), tint: fav ? accent : .textMain, help: "⌘D") {
                    if let ch { state.toggleFavorite(ch) }
                }
                Ctl(icon: "gearshape.fill", label: tr("Настройки")) { state.sheet = .menu; state.showBar() }
                Ctl(icon: state.isFullscreen ? "arrow.down.right.and.arrow.up.left" : "arrow.up.left.and.arrow.down.right",
                    label: tr("Экран"), help: "F") { state.toggleFullscreen() }
                if !home { Ctl(icon: "stop.fill", label: tr("Стоп"), help: "⌘.") { state.stop() } }
            }
            .frame(maxWidth: .infinity)
        }
    }
}

private func stepText(_ s: Int) -> String {
    s < 60 ? "\(s) \(tr("сек"))" : "\(s / 60) \(tr("мин"))"
}

/// Кнопка панели: значок и короткая подпись.
private struct Ctl: View {
    let icon: String
    let label: String
    var tint: Color = .textMain
    var help: String?
    let run: () -> Void

    var body: some View {
        Button(action: run) {
            VStack(spacing: 2) {
                Image(systemName: icon).font(.system(size: 19, weight: .semibold)).modifier(OnPress(normal: tint))
                Txt(label, 10.5, .textDim, .semibold).modifier(OnPress(normal: .textDim))
            }
        }
        .buttonStyle(PressStyle(radius: 14))
        .frame(width: 70, height: 54)
        .help(help.map { "\(label) (\($0))" } ?? label)
    }
}

/// Громкость: значок со звуком и ползунок (на Android громкость меняет пульт).
private struct VolumeControl: View {
    @EnvironmentObject var engine: PlayerEngine

    var body: some View {
        HStack(spacing: 6) {
            Button { engine.isMuted.toggle() } label: {
                Image(systemName: engine.isMuted || engine.volume == 0 ? "speaker.slash.fill" : "speaker.wave.2.fill")
                    .font(.system(size: 15, weight: .semibold)).modifier(OnPress(normal: .textMain))
            }
            .buttonStyle(PressStyle(circle: true))
            .frame(width: 34, height: 34)
            .help(tr("Звук") + " (M)")
            Slider(value: $engine.volume, in: 0...125).controlSize(.small).frame(width: 80)
        }
        .padding(.trailing, 6)
    }
}

/// Полоса передачи: щёлкните или потяните в нужное место.
private struct SeekLine: View {
    @EnvironmentObject var engine: PlayerEngine
    @Environment(\.accent) private var accent
    @State private var hoverX: CGFloat?
    @State private var dragX: CGFloat?

    var body: some View {
        if let ch = engine.channel {
            let now = Date().timeIntervalSince1970
            let p = engine.program
            let vod = engine.isVod
            // без программы показываем последний час
            let from = vod ? 0 : p?.start.timeIntervalSince1970 ?? now - 3600
            let to = vod ? engine.vodDur : p?.stop.timeIntervalSince1970 ?? now
            let pos = vod ? engine.vodPos : engine.contentSec + engine.pendingSeek
            let can = vod || ch.archiveDays > 0
            HStack(spacing: 12) {
                Txt(vod ? dur(pos) : hm(from), 13, .textDim)
                GeometryReader { g in
                    let w = max(1, g.size.width)
                    let h: CGFloat = hoverX != nil && can ? 9 : 5
                    let x = dragX ?? hoverX
                    ZStack(alignment: .leading) {
                        Capsule().fill(Color(hex: 0x33FFFFFF)).frame(height: h)
                        if !vod { Capsule().fill(Color(hex: 0x55FFFFFF)).frame(width: w * part(now, from, to), height: h) }
                        Capsule().fill(accent).frame(width: w * part(pos, from, to), height: h)
                        if let x, can {
                            Rectangle().fill(Color.textMain).frame(width: 2, height: 18).offset(x: min(w, max(0, x)) - 1)
                            Txt(vod ? dur(time(x, w, from, to)) : hm(time(x, w, from, to)), 12, .ink, .bold)
                                .padding(.horizontal, 8).padding(.vertical, 2)
                                .background(RoundedRectangle(cornerRadius: 6).fill(Color.textMain))
                                .fixedSize()
                                .offset(x: min(w, max(0, x)) - 26, y: -24)
                        }
                    }
                    .frame(width: w, height: g.size.height)
                    .contentShape(Rectangle())
                    .onContinuousHover { phase in
                        if case .active(let pt) = phase { hoverX = pt.x } else { hoverX = nil }
                    }
                    .gesture(DragGesture(minimumDistance: 0)
                        .onChanged { dragX = $0.location.x }
                        .onEnded { v in
                            dragX = nil
                            guard can else { return }
                            let t = time(v.location.x, w, from, to)
                            if vod { engine.seekVod(t) }
                            else if t >= Date().timeIntervalSince1970 - 60 { engine.goLive() }
                            else { engine.seekToContent(t) }
                        })
                }
                Txt(vod ? dur(to) : hm(to), 13, .textDim)
            }
            .frame(height: 40)
        }
    }

    private func time(_ x: CGFloat, _ w: CGFloat, _ from: TimeInterval, _ to: TimeInterval) -> TimeInterval {
        from + (to - from) * Double(min(1, max(0, x / w)))
    }

    private func part(_ v: TimeInterval, _ from: TimeInterval, _ to: TimeInterval) -> CGFloat {
        CGFloat(min(1, max(0, (v - from) / max(1, to - from))))
    }
}

private struct Opt: Identifiable {
    let text: String
    let on: Bool
    var value: String?
    let run: () -> Void
    var id: String { text }
}

/// Меню настроек справа: список пунктов и выбор значения внутри каждого.
private struct OptionsSheet: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine
    @Environment(\.accent) private var accent
    @Environment(\.menuScale) private var k
    let sheet: Sheet

    var body: some View {
        let opts = options()
        HStack(spacing: 0) {
            Color.black.opacity(0.001).onTapGesture { close() }
            VStack(alignment: .leading, spacing: 0) {
                HStack(spacing: 10 * k) {
                    if sheet != .menu { RoundBtn(icon: "arrow.left", help: tr("Назад")) { state.sheet = .menu } }
                    Txt(title, 20, .textMain, .bold, lines: 2)
                    Spacer()
                    RoundBtn(icon: "xmark", help: tr("Закрыть") + " (Esc)") { close() }
                }
                Spacer().frame(height: 12 * k)
                if sheet == .buffer { Txt(tr("Медленный интернет — выбирайте 40–60 сек: канал включается дольше, но реже замирает"), 13, .textDim, lines: 4).padding(.bottom, 10) }
                if sheet == .timer { Txt(tr("Если не трогать клавиатуру и мышку, просмотр прервётся и откроется выбор канала"), 13, .textDim, lines: 4).padding(.bottom, 10) }
                if sheet == .engine { Txt(tr("На Mac каналы играет VLC: он понимает HEVC и 4K в MPEG-TS, UDP, RTSP и несколько звуковых дорожек"), 13, .textDim, lines: 4).padding(.bottom, 10) }
                if opts.isEmpty { Txt(tr("В этом канале выбирать не из чего"), 15, .textDim, lines: 3) }
                ScrollView {
                    VStack(spacing: 4 * k) {
                        ForEach(opts) { o in
                            Button(action: o.run) {
                                HStack {
                                    Txt(o.text, 15, .textMain, .semibold)
                                    Spacer(minLength: 8)
                                    if let v = o.value { Txt(v, 13, .textDim).modifier(OnPress(normal: .textDim)).frame(maxWidth: 170 * k, alignment: .trailing) }
                                    if o.on {
                                        Image(systemName: "checkmark").font(.system(size: 15 * k, weight: .bold)).foregroundColor(accent)
                                    } else if sheet == .menu {
                                        Image(systemName: "chevron.right").font(.system(size: 13 * k, weight: .semibold)).modifier(OnPress(normal: .textDim))
                                    }
                                }
                                .padding(.horizontal, 14 * k)
                            }
                            .buttonStyle(PressStyle(selected: o.on, idle: .surface1))
                            .frame(height: 50 * k)
                        }
                    }
                }
            }
            .padding(16 * k)
            .frame(width: 372 * k)
            .frame(maxHeight: .infinity, alignment: .top)
            .background(RoundedRectangle(cornerRadius: 22 * k).fill(Color(hex: 0xFF0D131B).opacity(state.settings.panelOpacity)))
            .overlay(RoundedRectangle(cornerRadius: 22 * k).strokeBorder(Color.line))
            .padding(14 * k)
            .padding(.top, state.isFullscreen ? 0 : 22)
        }
    }

    private func close() {
        state.sheet = nil
        state.showBar()
    }

    private var title: String {
        switch sheet {
        case .menu: return tr("Настройки")
        case .audio: return tr("Аудио")
        case .subs: return tr("Субтитры")
        case .quality: return tr("Разрешение")
        case .format: return tr("Формат")
        case .engine: return tr("Движок плеера")
        case .buffer: return tr("Запас буфера")
        case .timer: return tr("Остановка при бездействии")
        }
    }

    private func options() -> [Opt] {
        _ = engine.tracksVersion
        let s = state.settings
        func cur(_ k: TrackKind, _ none: String) -> String { engine.tracks(k).first { $0.selected }?.label ?? none }
        switch sheet {
        case .menu:
            return [
                Opt(text: tr("Разрешение"), on: false, value: cur(.video, tr("Авто"))) { state.sheet = .quality },
                Opt(text: tr("Формат"), on: false, value: state.aspectOf(engine.channel).title) { state.sheet = .format },
                Opt(text: tr("Аудио"), on: false, value: cur(.audio, "—")) { state.sheet = .audio },
                Opt(text: tr("Субтитры"), on: false, value: cur(.text, tr("Выкл"))) { state.sheet = .subs },
                Opt(text: tr("Запас буфера"), on: false, value: "\(s.bufferSec) \(tr("сек"))") { state.sheet = .buffer },
                Opt(text: tr("Таймер"), on: false, value: s.idleOn ? "\(s.idleMin) \(tr("мин"))" : tr("Выкл")) { state.sheet = .timer },
                Opt(text: tr("Плеер"), on: false, value: engine.engineName) { state.sheet = .engine },
                Opt(text: tr("Подключить пульт"), on: false) { state.sheet = nil; state.openRemote() },
                Opt(text: tr("Все настройки"), on: false) { state.sheet = nil; state.openSettings() },
            ]
        case .audio:
            return engine.tracks(.audio).map { t in Opt(text: t.label, on: t.selected) { engine.select(.audio, t.id) } }
        case .subs:
            let t = engine.tracks(.text)
            guard !t.isEmpty else { return [] }
            return [Opt(text: tr("Выкл"), on: !t.contains { $0.selected }) { engine.select(.text, nil) }]
                + t.map { x in Opt(text: x.label, on: x.selected) { engine.select(.text, x.id) } }
        case .quality:
            let t = engine.tracks(.video)
            guard t.count > 1 else { return [] }
            return t.map { x in Opt(text: x.label, on: x.selected) { engine.select(.video, x.id) } }
        case .format:
            // выбор запоминается для этого канала; первый пункт возвращает общий формат из настроек
            guard let ch = engine.channel else { return [] }
            let own = state.ownAspect(ch)
            return [Opt(text: tr("Как в настройках"), on: own == nil, value: s.aspect.title) { state.setAspect(ch, nil) }]
                + Aspect.allCases.map { a in Opt(text: a.title, on: own == a) { state.setAspect(ch, a) } }
        case .engine:
            return [Opt(text: engine.engineName, on: true) {}]
        case .buffer:
            return bufferSizes.map { n in Opt(text: "\(n) \(tr("сек"))", on: s.bufferSec == n) { state.update { $0.bufferSec = n } } }
        case .timer:
            return [Opt(text: tr("Выкл"), on: !s.idleOn) { state.update { $0.idleOn = false } }]
                + idleTimes.map { m in Opt(text: "\(m) \(tr("мин"))", on: s.idleOn && s.idleMin == m) { state.update { $0.idleOn = true; $0.idleMin = m } } }
        }
    }
}
