// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import AppKit

/// Состояние проверки для раздела «Обновления» в настройках.
@MainActor
final class UpdateStatus: ObservableObject {
    static let shared = UpdateStatus()
    @Published var checking = false
    @Published var text: String?
    @Published var newer = false
}

/// Проверка новой версии на GitHub. Ничего не скачивает и не ставит: при новой версии открывает страницу релиза в браузере.
/// Запрос передаёт только заголовок User-Agent с номером версии.
enum UpdateCheck {
    static let api = URL(string: "https://api.github.com/repos/Episode-lab/Episode-IPTV-Player/releases/latest")!
    static let page = URL(string: "https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest")!
    static let autoKey = "updateAutoCheck"
    private static let lastKey = "updateLastCheck"
    private static let snoozeKey = "updateSnoozeUntil"
    private static let day: TimeInterval = 24 * 3600

    static var current: String { Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "0" }

    /// «v1.2», «1.2.0», «v1.2c» → [1, 2] / [1, 2, 0] / [1, 2]; мусор → nil.
    static func parse(_ tag: String) -> [Int]? {
        var s = tag.trimmingCharacters(in: .whitespaces)
        if s.first == "v" || s.first == "V" { s.removeFirst() }
        while let c = s.last, c.isLetter, c.isASCII { s.removeLast() }
        let parts = s.split(separator: ".", omittingEmptySubsequences: false)
        guard (1...4).contains(parts.count) else { return nil }
        var out: [Int] = []
        for p in parts {
            guard !p.isEmpty, p.count <= 6, p.allSatisfy({ $0.isASCII && $0.isNumber }), let n = Int(p) else { return nil }
            out.append(n)
        }
        return out
    }

    static func isNewer(_ remote: String, than local: String) -> Bool {
        guard let r = parse(remote), let l = parse(local) else { return false }
        for i in 0..<max(r.count, l.count) {
            let a = i < r.count ? r[i] : 0, b = i < l.count ? l[i] : 0
            if a != b { return a > b }
        }
        return false
    }

    /// Проверка при запуске: включена по умолчанию, не чаще раза в сутки, ошибки не показываются.
    @MainActor static func atLaunch() {
        let d = AppPaths.defaults
        d.register(defaults: [autoKey: true])
        let now = Date().timeIntervalSince1970
        guard d.bool(forKey: autoKey), now >= d.double(forKey: snoozeKey),
              now - d.double(forKey: lastKey) >= day || now < d.double(forKey: lastKey) else { return }
        Task { await run(manual: false) }
    }

    /// Пункт меню «Проверить обновления…»: результат показывается всегда.
    @MainActor static func run(manual: Bool) async {
        let status = UpdateStatus.shared
        guard !status.checking else { return }
        status.checking = true
        defer { status.checking = false }
        AppPaths.defaults.set(Date().timeIntervalSince1970, forKey: lastKey)
        var req = URLRequest(url: api, timeoutInterval: 20)
        req.setValue("application/vnd.github+json", forHTTPHeaderField: "Accept")
        req.setValue("EpisodeIPTVMac/\(current)", forHTTPHeaderField: "User-Agent")
        let text: String
        var newer = false
        do {
            let (data, resp) = try await URLSession.shared.data(for: req)
            let code = (resp as? HTTPURLResponse)?.statusCode ?? 0
            guard code == 200,
                  let o = try JSONSerialization.jsonObject(with: data) as? [String: Any],
                  let tag = o["tag_name"] as? String, parse(tag) != nil else {
                text = code == 403 || code == 429 ? tr("GitHub временно ограничил запросы. Попробуйте позже.") : String(format: tr("GitHub ответил ошибкой %d."), code)
                status.text = text
                status.newer = false
                if manual { alert(tr("Не удалось проверить обновления"), text, newer: false) }
                return
            }
            newer = isNewer(tag, than: current)
            text = newer ? String(format: tr("Доступна версия %@. У вас %@."), tag, current) : String(format: tr("У вас последняя версия (%@)."), current)
        } catch {
            status.text = tr("Нет связи с GitHub. Проверьте интернет.")
            status.newer = false
            if manual { alert(tr("Не удалось проверить обновления"), tr("Нет связи с GitHub. Проверьте интернет."), newer: false) }
            return
        }
        status.text = text
        status.newer = newer
        if newer || manual { alert(newer ? tr("Доступна новая версия") : tr("Обновлений нет"), text, newer: newer) }
    }

    @MainActor private static func alert(_ title: String, _ text: String, newer: Bool) {
        let a = NSAlert()
        a.messageText = title
        a.informativeText = newer ? text + "\n" + tr("Ваш плейлист, избранное и настройки сохранятся.") : text
        if newer {
            a.addButton(withTitle: tr("Открыть страницу релиза"))
            a.addButton(withTitle: tr("Позже"))
        } else {
            a.addButton(withTitle: "OK")
        }
        let r = a.runModal()
        if newer {
            if r == .alertFirstButtonReturn { NSWorkspace.shared.open(page) }
            else { AppPaths.defaults.set(Date().timeIntervalSince1970 + day, forKey: snoozeKey) }
        }
    }
}
