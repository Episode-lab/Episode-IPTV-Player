// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import SwiftUI
import CoreText

// MARK: - Цвета (те же, что в Android: Kit.kt)

extension Color {
    init(hex: UInt32) {
        self.init(.sRGB,
                  red: Double((hex >> 16) & 0xFF) / 255,
                  green: Double((hex >> 8) & 0xFF) / 255,
                  blue: Double(hex & 0xFF) / 255,
                  opacity: Double((hex >> 24) & 0xFF) / 255)
    }

    static let ink = Color(hex: 0xFF070B10)
    static let surface1 = Color(hex: 0x12FFFFFF)
    static let surface2 = Color(hex: 0x1CFFFFFF)
    static let hover = Color(hex: 0x2BFFFFFF)
    static let line = Color(hex: 0x1AFFFFFF)
    static let panel = Color(hex: 0xF00D131B)
    static let textMain = Color(hex: 0xFFF2F5F8)
    static let textDim = Color(hex: 0xFF98A4B3)
    static let starOff = Color(hex: 0xFF4A5563)
    static let liveRed = Color(hex: 0xFFE5484D)
    static let errorFill = Color(hex: 0xFF4A1F1F)
    static let helpText = Color(hex: 0xFFC6CFDA)
}

/// Цвета оформления; числа нужны и пульту на телефоне (тема страницы).
let accentHex: [UInt32] = [0xFFFF6B3D, 0xFF2EC4A6, 0xFF4C9DFF, 0xFFE8B931, 0xFFE85D8F]
let accents: [Color] = accentHex.map { Color(hex: $0) }

private struct AccentKey: EnvironmentKey {
    static let defaultValue = accents[0]
}

extension EnvironmentValues {
    var accent: Color {
        get { self[AccentKey.self] }
        set { self[AccentKey.self] = newValue }
    }
}

private struct MenuScaleKey: EnvironmentKey {
    static let defaultValue: CGFloat = 1
}

extension EnvironmentValues {
    /// Размер боковых панелей плеера (настройка «Размер боковых панелей»): текст, значки и отступы уменьшаются вместе.
    var menuScale: CGFloat {
        get { self[MenuScaleKey.self] }
        set { self[MenuScaleKey.self] = newValue }
    }
}

/// Тёмный фон с лёгким оттенком цвета оформления.
struct AppBackground: View {
    @Environment(\.accent) private var accent

    var body: some View {
        LinearGradient(colors: [Color.ink.mix(accent, 0.17), Color(hex: 0xFF080C12), Color(hex: 0xFF0A1122)],
                       startPoint: .topLeading, endPoint: .bottomTrailing)
    }
}

extension Color {
    func mix(_ other: Color, _ t: Double) -> Color {
        let a = NSColor(self).usingColorSpace(.sRGB) ?? .black
        let b = NSColor(other).usingColorSpace(.sRGB) ?? .black
        return Color(.sRGB,
                     red: a.redComponent + (b.redComponent - a.redComponent) * t,
                     green: a.greenComponent + (b.greenComponent - a.greenComponent) * t,
                     blue: a.blueComponent + (b.blueComponent - a.blueComponent) * t,
                     opacity: 1)
    }
}

// MARK: - Шрифт Manrope

enum Weight { case regular, semibold, bold }

enum AppFont {
    /// Регистрирует Manrope из ресурсов приложения. Без файла остаётся системный шрифт.
    static func register() {
        guard let url = Bundle.main.url(forResource: "Manrope", withExtension: "ttf") else { return }
        CTFontManagerRegisterFontsForURL(url as CFURL, .process, nil)
    }

    static func font(_ size: CGFloat, _ weight: Weight) -> Font {
        switch weight {
        case .regular: return .custom("Manrope-Medium", size: size)
        case .semibold: return .custom("Manrope-SemiBold", size: size)
        case .bold: return .custom("Manrope-ExtraBold", size: size)
        }
    }
}

/// Текст в одну или несколько строк с многоточием, как Txt в Android.
struct Txt: View {
    @Environment(\.menuScale) private var k
    let text: String
    var size: CGFloat = 15
    var color: Color = .textMain
    var weight: Weight = .regular
    var lines: Int = 1

    init(_ text: String, _ size: CGFloat = 15, _ color: Color = .textMain, _ weight: Weight = .regular, lines: Int = 1) {
        self.text = text
        self.size = size
        self.color = color
        self.weight = weight
        self.lines = lines
    }

    var body: some View {
        Text(verbatim: text)
            .font(AppFont.font(size * k, weight))
            .foregroundColor(color)
            .lineLimit(lines)
            .truncationMode(.tail)
    }
}

// MARK: - Нажимаемые элементы

/// Подсветка под курсором и выбранное состояние, как Press в Android.
struct PressStyle: ButtonStyle {
    var selected = false
    var radius: CGFloat = 12
    var idle: Color = .clear
    var activeFill: Color?
    var circle = false

    func makeBody(configuration: Configuration) -> some View {
        PressBody(configuration: configuration, style: self)
    }

    private struct PressBody: View {
        let configuration: Configuration
        let style: PressStyle
        @Environment(\.accent) private var accent
        @Environment(\.isEnabled) private var enabled
        @State private var hovered = false

        var body: some View {
            let active = hovered && enabled
            let shape = RoundedRectangle(cornerRadius: style.circle ? 999 : style.radius, style: .continuous)
            configuration.label
                .environment(\.pressActive, active)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(shape.fill(active ? (style.activeFill ?? accent.opacity(0.24))
                                       : style.selected ? accent.opacity(0.13) : style.idle))
                .overlay(shape.strokeBorder(active ? (style.activeFill != nil ? .clear : accent)
                                            : style.selected ? accent.opacity(0.45) : .clear,
                                            lineWidth: active ? 1.5 : 1))
                .contentShape(shape)
                .opacity(configuration.isPressed ? 0.8 : enabled ? 1 : 0.45)
                .onHover { hovered = $0 }
        }
    }
}

private struct PressActiveKey: EnvironmentKey {
    static let defaultValue = false
}

extension EnvironmentValues {
    /// Элемент под курсором: подписи становятся светлее.
    var pressActive: Bool {
        get { self[PressActiveKey.self] }
        set { self[PressActiveKey.self] = newValue }
    }
}

/// Цвет подписи: под курсором — основной.
struct OnPress: ViewModifier {
    @Environment(\.pressActive) private var active
    let normal: Color

    func body(content: Content) -> some View {
        content.foregroundColor(active ? .textMain : normal)
    }
}

/// Крупная кнопка с подписью.
struct Btn: View {
    @Environment(\.accent) private var accent
    let text: String
    var icon: String?
    var primary = false
    var height: CGFloat = 46
    let action: () -> Void

    init(_ text: String, icon: String? = nil, primary: Bool = false, height: CGFloat = 46, action: @escaping () -> Void) {
        self.text = text
        self.icon = icon
        self.primary = primary
        self.height = height
        self.action = action
    }

    var body: some View {
        Button(action: action) {
            HStack(spacing: 10) {
                if let icon { Image(systemName: icon).font(.system(size: 17, weight: .semibold)) }
                Txt(text, 15, primary ? .ink : .textMain, .semibold)
            }
            .foregroundColor(primary ? .ink : .textMain)
            .padding(.horizontal, 18)
        }
        .buttonStyle(PressStyle(radius: 14, idle: primary ? accent : .surface2, activeFill: primary ? .white : nil))
        .fixedSize(horizontal: true, vertical: false)
        .frame(height: height)
    }
}

/// Круглая кнопка со значком.
struct RoundBtn: View {
    @Environment(\.menuScale) private var k
    let icon: String
    var size: CGFloat = 48
    var idle: Color = .surface2
    var tint: Color = .textMain
    var help: String?
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: icon)
                .font(.system(size: size * k * 0.4, weight: .semibold))
                .modifier(OnPress(normal: tint))
        }
        .buttonStyle(PressStyle(idle: idle, circle: true))
        .frame(width: size * k, height: size * k)
        .help(help ?? "")
    }
}

/// Переключатель-«таблетка» для выбора значения.
struct Chip: View {
    @Environment(\.accent) private var accent
    let text: String
    let on: Bool
    let action: () -> Void

    init(_ text: String, _ on: Bool, action: @escaping () -> Void) {
        self.text = text
        self.on = on
        self.action = action
    }

    var body: some View {
        Button(action: action) {
            Txt(text, 14, on ? .ink : .textMain, .semibold).padding(.horizontal, 16)
        }
        .buttonStyle(PressStyle(idle: on ? accent : .surface2, activeFill: on ? .white : nil, circle: true))
        .fixedSize(horizontal: true, vertical: false)
        .frame(height: 40)
    }
}

/// Полупрозрачная карточка с тонкой рамкой.
struct Glass<Content: View>: View {
    var radius: CGFloat = 16
    var fill: Color = .surface1
    @ViewBuilder let content: Content

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: radius, style: .continuous)
        content
            .background(shape.fill(fill))
            .overlay(shape.strokeBorder(Color.line))
            .clipShape(shape)
    }
}

/// Маленькая метка: HD, 4K, архив.
struct Tag: View {
    let text: String
    var color: Color = .textDim
    var fill: Color = .surface2

    init(_ text: String, color: Color = .textDim, fill: Color = .surface2) {
        self.text = text
        self.color = color
        self.fill = fill
    }

    var body: some View {
        Txt(text, 10, color, .bold)
            .padding(.horizontal, 5)
            .padding(.vertical, 1)
            .background(RoundedRectangle(cornerRadius: 5).fill(fill))
    }
}

/// Полоса прогресса передачи.
struct Bar: View {
    @Environment(\.accent) private var accent
    let part: Double
    var height: CGFloat = 4
    var color: Color?
    var back = Color(hex: 0x33FFFFFF)

    var body: some View {
        GeometryReader { g in
            ZStack(alignment: .leading) {
                Capsule().fill(back)
                Capsule().fill(color ?? accent).frame(width: g.size.width * min(1, max(0, part.isFinite ? part : 0)))
            }
        }
        .frame(height: height)
    }
}

/// Шапка экрана с кнопкой «Назад».
struct Header<Extra: View>: View {
    let title: String
    let onBack: () -> Void
    @ViewBuilder var extra: Extra

    var body: some View {
        HStack(spacing: 16) {
            RoundBtn(icon: "arrow.left", help: tr("Назад") + " (Esc)", action: onBack)
            Txt(title, 24, .textMain, .bold)
            Spacer()
            extra
        }
        .frame(height: 72)
        .padding(.horizontal, 24)
    }
}

extension Header where Extra == EmptyView {
    init(title: String, onBack: @escaping () -> Void) {
        self.init(title: title, onBack: onBack) { EmptyView() }
    }
}

// MARK: - Логотип канала

private let tileColors: [Color] = [0xFF2D4A6B, 0xFF5B3A5E, 0xFF2F5D50, 0xFF6B4A2D, 0xFF4A4F7A, 0xFF6B3440, 0xFF35606B].map { Color(hex: $0) }

@MainActor
private enum LogoCache {
    static let images = NSCache<NSURL, NSImage>()
    static var failed = Set<URL>()
}

/// Логотип; пока картинки нет — цветная плитка с буквами названия.
struct Logo: View {
    let name: String
    let url: URL?
    var width: CGFloat
    var height: CGFloat
    var font: CGFloat = 15
    var radius: CGFloat = 10
    @State private var image: NSImage?

    var body: some View {
        ZStack {
            if let image {
                Image(nsImage: image).resizable().interpolation(.high).scaledToFit().padding(1)
            } else {
                Txt(initials(name), font, .white, .bold)
            }
        }
        .frame(width: width, height: height)
        .background(image != nil ? Color(hex: 0x1FFFFFFF) : tileColors[stableHash(name) % tileColors.count])
        .clipShape(RoundedRectangle(cornerRadius: radius, style: .continuous))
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

/// Хэш строки, одинаковый при каждом запуске (у String.hashValue он случайный).
func stableHash(_ s: String) -> Int {
    var h: UInt32 = 0
    for u in s.utf16 { h = h &* 31 &+ UInt32(u) }
    return Int(h & 0x7fffffff)
}

func initials(_ name: String) -> String {
    let words = name.split(whereSeparator: { $0 == " " || $0 == "-" || $0 == "." })
        .filter { $0.first.map { $0.isLetter || $0.isNumber } ?? false }
    guard let first = words.first else { return "TV" }
    if words.count == 1 || ["HD", "FHD", "UHD", "4K"].contains(words[1].uppercased()) {
        return String(first.prefix(2)).uppercased()
    }
    return (String(first.prefix(1)) + String(words[1].prefix(1))).uppercased()
}

private let q4k = try! NSRegularExpression(pattern: #"\b(4K|UHD)\b"#, options: .caseInsensitive)
private let qHD = try! NSRegularExpression(pattern: #"\b(FHD|HD)\b"#, options: .caseInsensitive)

/// Метка качества по названию: «Первый канал UHD» → 4K.
func qualityOf(_ name: String) -> String? {
    let range = NSRange(name.startIndex..., in: name)
    if q4k.firstMatch(in: name, range: range) != nil { return "4K" }
    guard let m = qHD.firstMatch(in: name, range: range), let r = Range(m.range, in: name) else { return nil }
    return name[r].uppercased()
}

// MARK: - Время

private let hmFormatter: DateFormatter = {
    let f = DateFormatter()
    f.locale = Locale(identifier: "en_US_POSIX")
    f.dateFormat = "HH:mm"
    return f
}()

private let dayKeyFormatter: DateFormatter = {
    let f = DateFormatter()
    f.locale = Locale(identifier: "en_US_POSIX")
    f.dateFormat = "yyyyMMdd"
    return f
}()

func hm(_ d: Date) -> String { hmFormatter.string(from: d) }

func hm(_ sec: TimeInterval) -> String { hm(Date(timeIntervalSince1970: sec)) }

/// 75 с → «1:15», 3700 с → «1:01:40».
func dur(_ sec: TimeInterval) -> String {
    let s = Int(max(0, sec))
    return s >= 3600 ? String(format: "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String(format: "%d:%02d", s / 60, s % 60)
}

func dayKey(_ d: Date) -> String { dayKeyFormatter.string(from: d) }

/// «Сегодня», «Вчера», «Завтра» или «Пт, 26 дек.».
func dayName(_ d: Date) -> String {
    let now = Date()
    switch dayKey(d) {
    case dayKey(now): return tr("Сегодня")
    case dayKey(now.addingTimeInterval(-86400)): return tr("Вчера")
    case dayKey(now.addingTimeInterval(86400)): return tr("Завтра")
    default:
        let f = DateFormatter()
        f.locale = Locale(identifier: Lang.resolved)
        f.dateFormat = "EEE, d MMM"
        let s = f.string(from: d)
        return s.prefix(1).uppercased() + s.dropFirst()
    }
}

func longDate(_ d: Date) -> String {
    let f = DateFormatter()
    f.locale = Locale(identifier: Lang.resolved)
    f.dateFormat = "EEE, d MMMM"
    return f.string(from: d)
}
