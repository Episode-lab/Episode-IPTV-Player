import Foundation

/// Язык интерфейса: как в системе или выбранный в настройках.
enum Lang: String, CaseIterable {
    case system = "", ru, en

    /// Выбор из настроек; меняет AppState.
    static var current: Lang = .system

    /// Код языка, который реально используется: «ru» или «en».
    static var resolved: String {
        switch current {
        case .ru: return "ru"
        case .en: return "en"
        case .system: return systemLanguage
        }
    }

    /// Русский, если он первый в списке языков системы; иначе английский.
    private static let systemLanguage = Locale.preferredLanguages.first?.hasPrefix("ru") == true ? "ru" : "en"

    var title: String {
        switch self {
        case .system: return tr("Как в системе")
        case .ru: return "Русский"
        case .en: return "English"
        }
    }
}

private let englishBundle = Bundle.main.path(forResource: "en", ofType: "lproj").flatMap(Bundle.init(path:))

/// Перевод строки: ключ — русский текст, английский вариант лежит в en.lproj/Localizable.strings.
func tr(_ s: String) -> String {
    Lang.resolved == "ru" ? s : englishBundle?.localizedString(forKey: s, value: s, table: nil) ?? s
}

/// «1 канал», «2 канала», «5 каналов»; по-английски — «1 channel», «5 channels».
func channelsText(_ n: Int) -> String {
    if Lang.resolved == "en" { return "\(n) " + (n == 1 ? "channel" : "channels") }
    let a = n % 100, b = n % 10
    let form = (11...14).contains(a) ? "каналов" : b == 1 ? "канал" : (2...4).contains(b) ? "канала" : "каналов"
    return "\(n) \(form)"
}
