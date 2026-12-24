import Foundation

/// Язык интерфейса. При первом запуске — английский; язык системы не учитывается.
enum Lang: String, CaseIterable {
    case en, ru, uk, de, fr, tr, es

    /// Выбор из настроек; меняет AppState.
    static var current: Lang = .en

    /// Код языка, который реально используется: «en», «ru», «uk» и т. д.
    static var resolved: String { current.rawValue }

    /// Сохранённое значение → язык. Пустое («как в системе» из старых версий) и неизвестное — английский.
    init(stored: String?) { self = stored.flatMap(Lang.init(rawValue:)) ?? .en }

    var title: String {
        switch self {
        case .en: return "English"
        case .ru: return "Русский"
        case .uk: return "Українська"
        case .de: return "Deutsch"
        case .fr: return "Français"
        case .tr: return "Türkçe"
        case .es: return "Español"
        }
    }
}

/// Таблицы переводов <код>.lproj/Localizable.strings; загружаются один раз.
private let bundles: [Lang: Bundle] = Dictionary(uniqueKeysWithValues: Lang.allCases.compactMap { l in
    Bundle.main.path(forResource: l.rawValue, ofType: "lproj").flatMap(Bundle.init(path:)).map { (l, $0) }
})

/// Перевод строки: ключ — русский текст. Для других языков — своя таблица, затем английская, затем сам ключ.
func tr(_ s: String) -> String {
    let l = Lang.current
    if l == .ru { return s }
    let miss = "\u{0}"
    if let v = bundles[l]?.localizedString(forKey: s, value: miss, table: nil), v != miss { return v }
    if l != .en, let v = bundles[.en]?.localizedString(forKey: s, value: miss, table: nil), v != miss { return v }
    return s
}

/// «1 канал», «2 канала», «5 каналов»; «1 channel», «5 channels»; «1 Kanal», «2 Kanäle» и т. д.
func channelsText(_ n: Int) -> String {
    let one = n == 1
    switch Lang.current {
    case .en: return "\(n) " + (one ? "channel" : "channels")
    case .de: return "\(n) " + (one ? "Kanal" : "Kanäle")
    case .fr: return "\(n) " + (n == 0 || n == 1 ? "chaîne" : "chaînes")
    case .tr: return "\(n) kanal"
    case .es: return "\(n) " + (one ? "canal" : "canales")
    case .ru, .uk:
        let a = n % 100, b = n % 10
        let few = (2...4).contains(b) && !(11...14).contains(a)
        let single = b == 1 && a != 11
        if Lang.current == .uk { return "\(n) " + (single ? "канал" : few ? "канали" : "каналів") }
        return "\(n) " + (single ? "канал" : few ? "канала" : "каналов")
    }
}
