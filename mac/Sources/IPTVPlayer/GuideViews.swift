// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import SwiftUI

/// Программа передач и архив: канал → день → передача.
struct GuideScreen: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine
    @EnvironmentObject var epg: EPGStore
    @Environment(\.accent) private var accent
    let archiveOnly: Bool
    let channelID: String?

    @State private var sel: String?
    @State private var day = ""
    @State private var picked: Programme?
    @State private var pick = false
    @State private var prepared = false

    private var list: [Channel] { archiveOnly ? state.visible.filter { $0.archiveDays > 0 } : state.visible }
    private var wanted: Channel? { state.channel(channelID) ?? (engine.channel?.id == channelID ? engine.channel : nil) }
    /// Архива у канала нет — ищем тот же канал в другом качестве.
    private var twin: Channel? {
        guard let w = wanted, !list.contains(where: { $0.id == w.id }) else { return nil }
        let n = M3UParser.normalize(w.name)
        return list.first { M3UParser.normalize($0.name) == n }
    }
    /// Смотрим запись — открываем её день и передачу, а не сегодняшний день.
    private var at: Date {
        engine.archive && engine.channel?.id == channelID ? Date(timeIntervalSince1970: engine.contentSec) : state.now
    }

    var body: some View {
        VStack(spacing: 0) {
            Header(title: archiveOnly ? tr("Архив") : tr("Программа"), onBack: { state.back() }) {
                Txt(epg.status, 13, .textDim)
            }
            HStack(alignment: .top, spacing: 10) {
                if pick { channelPicker } else { channelCard }
                programmesColumn
            }
            .padding(.leading, 24).padding(.trailing, 16).padding(.bottom, 14)
        }
        .onAppear(perform: prepare)
        .onChange(of: sel) { _ in choose() }
        .onChange(of: epg.data?.fetched) { _ in choose() }
    }

    private func prepare() {
        guard !prepared else { return }
        prepared = true
        pick = wanted == nil
        sel = wanted == nil ? list.first?.id : (list.first { $0.id == wanted?.id } ?? twin)?.id
        choose()
    }

    private var channel: Channel? { list.first { $0.id == sel } }

    private var progs: [Programme] {
        guard let ch = channel else { return [] }
        let l = epg.programmes(for: ch)
        return archiveOnly ? l.filter { $0.start <= state.now && engine.canArchive(ch, $0.start.timeIntervalSince1970) } : l
    }

    private func choose() {
        let t = sel == channelID ? at : state.now
        day = dayKey(t)
        let p = progs
        picked = p.first { $0.isOn(at: t) } ?? p.last
    }

    private var channelPicker: some View {
        ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(spacing: 2) {
                    ForEach(list) { c in
                        Button { sel = c.id } label: {
                            HStack(spacing: 10) {
                                Logo(name: c.name, url: state.logo(c), width: 44, height: 34, font: 13)
                                Txt(c.name, 14, .textMain, .semibold)
                                Spacer(minLength: 4)
                                if c.archiveDays > 0 { Txt("\(c.archiveDays) \(tr("дн."))", 11, .textDim).modifier(OnPress(normal: .textDim)) }
                            }
                            .padding(.horizontal, 8)
                        }
                        .buttonStyle(PressStyle(selected: c.id == sel))
                        .frame(height: 48)
                        .id(c.id)
                    }
                }
                .padding(.trailing, 8)
            }
            .onAppear { proxy.scrollTo(sel, anchor: .center) }
        }
        .frame(width: 290)
    }

    private var channelCard: some View {
        Glass {
            VStack(alignment: .leading, spacing: 0) {
                if let c = channel ?? wanted {
                    Logo(name: c.name, url: state.logo(c), width: 96, height: 72, font: 24, radius: 14)
                    Spacer().frame(height: 12)
                    Txt("\(c.num)", 13, accent, .bold)
                    Txt(c.name, 20, .textMain, .bold, lines: 2)
                    Spacer().frame(height: 4)
                    Txt(c.archiveDays > 0 ? "\(tr("Архив")): \(c.archiveDays) \(tr("дн."))" : tr("У канала нет архива на это время"), 13, .textDim, lines: 2)
                }
                Spacer()
                Btn(tr("Другой канал"), icon: "arrow.left.arrow.right") { pick = true }
            }
            .padding(16)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        }
        .frame(width: 250)
    }

    @ViewBuilder private var programmesColumn: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let w = wanted, sel == nil {
                VStack(spacing: 6) {
                    Txt(w.name, 22, .textMain, .bold)
                    Txt(tr("У этого канала архива нет"), 15, .textDim, lines: 3)
                    if !pick { Btn(tr("Другой канал"), icon: "arrow.left.arrow.right", primary: true) { pick = true }.padding(.top, 8) }
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else if let ch = channel, !progs.isEmpty {
                if let t = twin, sel == t.id, let w = wanted {
                    Txt("\(w.name): \(tr("архива нет, показан архив канала")) \(t.name)", 13, accent, .semibold, lines: 2).padding(.bottom, 8)
                }
                dayChips
                Spacer().frame(height: 8)
                programmeList(ch)
                if let p = picked { details(ch, p) }
            } else {
                Txt(tr("Нет программы передач"), 18, .textDim).frame(maxWidth: .infinity, maxHeight: .infinity)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private var days: [String] {
        var seen = Set<String>()
        return progs.map { dayKey($0.start) }.filter { seen.insert($0).inserted }
    }

    private var shown: String { days.contains(day) ? day : days.last ?? day }

    private var dayChips: some View {
        ScrollViewReader { proxy in
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 6) {
                    ForEach(days, id: \.self) { d in
                        let on = d == shown
                        Button { day = d } label: {
                            Txt(dayName(progs.first { dayKey($0.start) == d }?.start ?? Date()), 13, on ? accent : .textMain, .semibold)
                                .modifier(OnPress(normal: on ? accent : .textMain))
                                .padding(.horizontal, 14)
                        }
                        .buttonStyle(PressStyle(selected: on, idle: .surface1))
                        .fixedSize()
                        .frame(height: 44)
                        .id(d)
                    }
                }
            }
            .onAppear { proxy.scrollTo(shown, anchor: .center) }
        }
        .frame(height: 44)
    }

    private func canPlay(_ ch: Channel, _ p: Programme) -> Bool {
        engine.canArchive(ch, p.start.timeIntervalSince1970) && p.start < state.now.addingTimeInterval(-60)
    }

    private func programmeList(_ ch: Channel) -> some View {
        let dl = progs.filter { dayKey($0.start) == shown }
        let t = sel == channelID ? at : state.now
        let first = dl.first { $0.stop > t }
        return ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(spacing: 2) {
                    ForEach(dl, id: \.self) { p in
                        let can = canPlay(ch, p)
                        let isNow = p.isOn(at: state.now)
                        Button {
                            if picked == p || (can && !isNow) {
                                if can { state.playArchive(ch, p) } else if isNow { state.play(ch); state.go(.player) }
                            }
                            picked = p
                        } label: {
                            HStack(spacing: 0) {
                                Txt(hm(p.start), 14, isNow ? accent : .textDim, .bold).modifier(OnPress(normal: isNow ? accent : .textDim)).frame(width: 54, alignment: .leading)
                                Txt(p.title, 14, can || p.stop > state.now ? .textMain : .textDim).modifier(OnPress(normal: can || p.stop > state.now ? .textMain : .textDim))
                                Spacer(minLength: 6)
                                if can { Image(systemName: "play.circle.fill").font(.system(size: 19)).foregroundColor(accent) }
                            }
                            .padding(.horizontal, 12)
                        }
                        .buttonStyle(PressStyle(selected: picked == p))
                        .frame(height: 46)
                        .onHover { if $0 { picked = p } }
                        .id(p)
                    }
                }
                .padding(.trailing, 8)
            }
            .onAppear { scroll(proxy, dl, first) }
            .onChange(of: shown) { _ in scroll(proxy, dl, first) }
        }
    }

    private func scroll(_ proxy: ScrollViewProxy, _ dl: [Programme], _ first: Programme?) {
        guard let first, let i = dl.firstIndex(of: first) else { return }
        DispatchQueue.main.async { proxy.scrollTo(dl[max(0, i - 2)], anchor: .top) }
    }

    private func details(_ ch: Channel, _ p: Programme) -> some View {
        let can = canPlay(ch, p)
        let isNow = p.isOn(at: state.now)
        return HStack(spacing: 12) {
            VStack(alignment: .leading, spacing: 2) {
                Txt("\(hm(p.start))–\(hm(p.stop))  \(p.title)", 15, .textMain, .bold)
                Txt(p.desc ?? "", 12, .textDim, lines: 3)
            }
            Spacer(minLength: 0)
            if isNow { Btn(tr("Эфир"), icon: "dot.radiowaves.left.and.right", primary: true) { state.play(ch); state.go(.player) } }
            if can { Btn(isNow ? tr("С начала") : tr("Смотреть запись"), icon: "gobackward", primary: !isNow) { state.playArchive(ch, p) } }
        }
        .padding(14)
        .background(RoundedRectangle(cornerRadius: 14).fill(Color.surface1))
        .padding(.top, 8)
    }
}

// MARK: - Поиск

struct SearchScreen: View {
    @EnvironmentObject var state: AppState
    @EnvironmentObject var engine: PlayerEngine
    @EnvironmentObject var epg: EPGStore
    @Environment(\.accent) private var accent
    @State private var q = ""
    @State private var chs: [Channel] = []
    @State private var prs: [(Channel, Programme)] = []

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Header(title: tr("Поиск"), onBack: { state.back() })
            Field(text: $q, hint: tr("Канал или передача"), autofocus: true)
                .padding(.horizontal, 40)
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 2) {
                    let t = q.trimmingCharacters(in: .whitespaces)
                    if t.count >= 2 && chs.isEmpty && prs.isEmpty { Txt(tr("Ничего не найдено"), 16, .textDim) }
                    if !chs.isEmpty { Txt(tr("Каналы"), 17, .textMain, .bold).padding(.vertical, 6) }
                    ForEach(chs) { c in
                        ChannelRow(channel: c, playing: c.id == engine.channel?.id) { state.play(c); state.go(.player) }
                    }
                    if !prs.isEmpty { Txt(tr("Передачи"), 17, .textMain, .bold).padding(.vertical, 6) }
                    ForEach(Array(prs.enumerated()), id: \.offset) { _, item in
                        programmeRow(item.0, item.1)
                    }
                }
                .padding(.leading, 40).padding(.trailing, 20).padding(.vertical, 12)
            }
        }
        .task(id: q) { await search() }
    }

    private func programmeRow(_ c: Channel, _ p: Programme) -> some View {
        let can = engine.canArchive(c, p.start.timeIntervalSince1970) && p.start < state.now.addingTimeInterval(-60)
        return Button {
            if can { state.playArchive(c, p) }
            else if p.isOn(at: state.now) { state.play(c); state.go(.player) }
            else { state.go(.guide(archiveOnly: false, channelID: c.id)) }
        } label: {
            HStack(spacing: 12) {
                Logo(name: c.name, url: state.logo(c), width: 50, height: 38, font: 13)
                VStack(alignment: .leading, spacing: 1) {
                    Txt(p.title, 14, .textMain, .semibold)
                    Txt("\(c.name) · \(dayName(p.start)), \(hm(p.start))", 12, .textDim).modifier(OnPress(normal: .textDim))
                }
                Spacer(minLength: 4)
                if can { Image(systemName: "play.circle.fill").font(.system(size: 21)).foregroundColor(accent) }
            }
            .padding(.horizontal, 10)
        }
        .buttonStyle(PressStyle())
        .frame(height: 52)
    }

    private func search() async {
        try? await Task.sleep(nanoseconds: 300_000_000)
        guard !Task.isCancelled else { return }
        let t = q.trimmingCharacters(in: .whitespaces)
        guard t.count >= 2 else { chs = []; prs = []; return }
        let all = state.visible
        chs = Array(all.filter { $0.name.localizedCaseInsensitiveContains(t) }.prefix(60))
        var byID: [String: Channel] = [:]
        for c in all {
            if let id = epg.xmltvID(for: c), byID[id].map({ $0.archiveDays < c.archiveDays }) ?? true { byID[id] = c }
        }
        let now = state.now
        prs = epg.search(t, from: now.addingTimeInterval(-8 * 86400), to: now.addingTimeInterval(2 * 86400), limit: 80)
            .compactMap { id, p in byID[id].map { ($0, p) } }
    }
}

/// Поле ввода в стиле приложения: тёмная подложка, рамка цвета оформления в фокусе.
struct Field: View {
    @Environment(\.accent) private var accent
    @Binding var text: String
    let hint: String
    var autofocus = false
    var onSubmit: () -> Void = {}
    @FocusState private var focused: Bool

    var body: some View {
        ZStack(alignment: .leading) {
            if text.isEmpty { Txt(hint, 16, .textDim).allowsHitTesting(false) }
            TextField("", text: $text)
                .textFieldStyle(.plain)
                .font(AppFont.font(16, .regular))
                .foregroundColor(.textMain)
                .focused($focused)
                .onSubmit(onSubmit)
        }
        .padding(.horizontal, 16)
        .frame(height: 52)
        .background(RoundedRectangle(cornerRadius: 12).fill(Color.surface2))
        .overlay(RoundedRectangle(cornerRadius: 12).strokeBorder(focused ? accent : .clear, lineWidth: 2))
        .onAppear { if autofocus { DispatchQueue.main.async { focused = true } } }
    }
}
