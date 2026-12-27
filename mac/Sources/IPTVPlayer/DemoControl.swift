// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import AppKit

/// Только в демо-режиме (IPTV_DEMO=1): управление по сценарию для скриншотов, без мыши и фокуса окна.
/// Команда — строка в уведомлении local.iptvplayer.demo.command, например:
/// `go settings`, `section 3`, `layout grid`, `play 2`, `prev`, `key 51`, `aspect zoom`, `menusize 2`, `alpha 3`, `updfreq weekly`, `group Кино`, `sheet menu`, `link <url> <name>`, `cam toggle|swap|next|prev|size|corner|close`, `camlinks <url> <url>…`, `camkind 0|1|2`, `camframe <имя>`, `camstate`, `screen <имя>`, `burst <имя> <кадров> <мс>`, `camon on|off`, `remote on|off|qr|code|forget`, `shot 01-home`, `frame 01-video`.
/// Снимок окна не содержит видео: его кадр сохраняет команда `frame`. Файлы сохраняются в IPTV_SHOT_DIR (по умолчанию — «Рабочий стол»).
@MainActor
enum DemoControl {
    private static var listener: Listener?

    static func install(_ state: AppState) {
        guard AppPaths.demo, listener == nil else { return }
        listener = Listener(state)
    }

    /// Окно сценария обычно в фоне: команды принимаются сразу, а «сон» приложения (App Nap) отключён.
    private final class Listener: NSObject {
        let state: AppState
        let activity = ProcessInfo.processInfo.beginActivity(options: .userInitiated, reason: "Demo control")

        init(_ state: AppState) {
            self.state = state
            super.init()
            DistributedNotificationCenter.default().addObserver(
                self, selector: #selector(receive(_:)), name: Notification.Name("local.iptvplayer.demo.command"),
                object: nil, suspensionBehavior: .deliverImmediately)
        }

        @objc func receive(_ n: Notification) {
            let text = n.object as? String ?? ""
            let state = state
            Task { @MainActor in DemoControl.run(text, state) }
        }
    }

    private static func run(_ text: String, _ state: AppState) {
        let parts = text.split(separator: " ", maxSplits: 1).map(String.init)
        guard let cmd = parts.first else { return }
        let arg = parts.count > 1 ? parts[1] : ""
        let engine = state.engine
        NSLog("demo: %@", cmd)
        switch cmd {
        case "go":
            switch arg {
            case "home": state.home()
            case "player": state.go(.player)
            case "search": state.go(.search)
            case "sources": state.go(.sources)
            case "settings": state.openSettings()
            case "guide": state.go(.guide(archiveOnly: false, channelID: state.current?.id))
            case "archive": state.go(.guide(archiveOnly: true, channelID: state.current?.id))
            case "add-link": state.go(.add(.link))
            case "add-file": state.go(.add(.file))
            case "back": state.back()
            default: break
            }
        case "section": state.openSettings(section: Int(arg))
        case "layout": if let l = HomeLayout(rawValue: arg.uppercased()) { state.update { $0.layout = l } }
        case "lang": if let l = Lang(rawValue: arg) { state.update { $0.lang = l } }
        case "accent": if let i = Int(arg) { state.update { $0.accent = i } }
        case "play": if let n = Int(arg) { state.byNumber(n) }
        case "prev": state.previous()
        case "menusize": if let i = Int(arg) { state.update { $0.menuSize = i } }
        case "alpha": if let i = Int(arg) { state.update { $0.panelAlpha = i } }
        case "updfreq": if let f = UpdFreq(rawValue: arg.uppercased()) { state.update { $0.updFreq = f } }
        case "aspect": if let ch = state.current { state.setAspect(ch, Aspect(rawValue: arg.uppercased())) }
        case "key":
            // клавиша по коду, как нажатие на клавиатуре: `key 51` — Backspace
            if let code = UInt16(arg), let e = NSEvent.keyEvent(with: .keyDown, location: .zero, modifierFlags: [], timestamp: 0,
                                                              windowNumber: 0, context: nil, characters: "\u{7f}", charactersIgnoringModifiers: "\u{7f}",
                                                              isARepeat: false, keyCode: code) {
                _ = state.handleKey(e)
            }
        case "group": state.selectGroup(arg)
        case "fav": if let ch = state.current { state.toggleFavorite(ch) }
        case "step": state.step(Int(arg) ?? 1)
        case "seek": engine.seekBy(TimeInterval(Int(arg) ?? 30))
        case "pause": engine.togglePause()
        case "live": engine.goLive()
        case "stop": state.stop()
        case "bar": state.showBar()
        case "panel": state.panelOpen = arg != "off"
        case "sheet":
            switch arg {
            case "menu": state.sheet = .menu
            case "audio": state.sheet = .audio
            case "subs": state.sheet = .subs
            case "format": state.sheet = .format
            case "buffer": state.sheet = .buffer
            default: state.sheet = nil
            }
        case "link":
            let a = arg.split(separator: " ", maxSplits: 1).map(String.init)
            state.addFromUI { await state.addLink(a.first ?? "", name: a.count > 1 ? a[1] : "") }
        case "cam":
            let cam = state.cam
            switch arg {
            case "toggle": cam.toggle(state)
            case "swap": cam.swap()
            case "next": cam.step(1)
            case "prev": cam.step(-1)
            case "size": cam.nextSize()
            case "corner": cam.nextCorner()
            case "close": cam.close()
            default: break
            }
        case "camlinks":
            // проверка без камеры: «свои ссылки» на тестовые потоки
            state.cam.kind = Cam.own
            state.cam.save(host: "", user: "", pass: "", cams: "", links: arg)
        case "camframe": state.cam.saveFrame(to: folder.appendingPathComponent((arg.isEmpty ? "cam-frame" : arg) + ".png").path)
        case "camstate":
            // состояние окна камеры для проверки без экрана
            let c = state.cam
            NSLog("cam: shown=%d swapped=%d closing=%d label=%d state=%@ views=%d hidden=%d screen=%@",
                  c.shown ? 1 : 0, c.swapped ? 1 : 0, c.closing ? 1 : 0, c.label, c.state, c.container.subviews.count,
                  c.container.isHidden ? 1 : 0, String(describing: state.screen))
            NSLog("cam: order %@", order(state.engine.videoView, c.container))
        case "camkind": if let k = Int(arg) { state.cam.kind = min(2, max(0, k)) }
        case "camon": state.update { $0.camOn = arg != "off" }
        case "remote":
            // пульт на телефоне: `qr` — раздел с QR-кодом, `code` — код пары в журнал (проверка пары без экрана), `forget` — отключить все телефоны
            switch arg {
            case "on": state.remote.set(true)
            case "off": state.remote.set(false)
            case "qr": state.openRemote()
            case "forget": state.remote.server.phones.forEach { state.remote.server.remove($0) }
            case "code": NSLog("remote: running=%d port=%d code=%@", state.remote.running ? 1 : 0, Int(state.remote.server.port), state.remote.server.currentCode ?? "-")
            default: break
            }
        case "shot": shot(arg.isEmpty ? "episode-iptv" : arg)
        case "screen": screen(arg.isEmpty ? "episode-iptv" : arg)
        case "burst":
            // `burst <имя> <кадров> <мс>`: серия снимков окна с видео, например на обмен и закрытие камеры
            let a = arg.split(separator: " ").map(String.init)
            let name = a.first ?? "burst", n = a.count > 1 ? Int(a[1]) ?? 10 : 10, ms = a.count > 2 ? Int(a[2]) ?? 50 : 50
            for i in 0..<n {
                DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(i * ms)) { screen(String(format: "%@-%02d", name, i)) }
            }
        case "frame": engine.saveFrame(to: folder.appendingPathComponent((arg.isEmpty ? "frame" : arg) + ".png").path)
        default: break
        }
    }

    /// Снимок рисует содержимое окна само, поэтому разрешение на запись экрана не нужно.
    private static func shot(_ name: String) {
        guard let view = NSApp.windows.first(where: { $0.isVisible && $0.canBecomeMain })?.contentView,
              let rep = view.bitmapImageRepForCachingDisplay(in: view.bounds) else { return }
        view.cacheDisplay(in: view.bounds, to: rep)
        guard let png = rep.representation(using: .png, properties: [:]) else { return }
        try? png.write(to: folder.appendingPathComponent(name + ".png"))
    }

    /// Какой вид выше на экране и где они: «channel 0,0 1280x760 | camera … | camera above».
    private static func order(_ a: NSView, _ b: NSView) -> String {
        func chain(_ v: NSView) -> [NSView] { var out: [NSView] = []; var x: NSView? = v; while let y = x { out.append(y); x = y.superview }; return out }
        let ca = chain(a), cb = chain(b)
        func rect(_ v: NSView) -> String {
            guard v.window != nil else { return "no window" }
            let r = v.convert(v.bounds, to: nil)
            return "\(Int(r.minX)),\(Int(r.minY)) \(Int(r.width))x\(Int(r.height))\(v.isHiddenOrHasHiddenAncestor ? " hidden" : "")"
        }
        var rel = "no common parent"
        if let common = ca.first(where: { x in cb.contains { $0 === x } }),
           let ia = ca.firstIndex(where: { $0 === common }), let ib = cb.firstIndex(where: { $0 === common }), ia > 0, ib > 0 {
            let sa = common.subviews.firstIndex { $0 === ca[ia - 1] } ?? -1, sb = common.subviews.firstIndex { $0 === cb[ib - 1] } ?? -1
            rel = sb > sa ? "camera above" : "channel above"
        }
        return "channel \(rect(a)) | camera \(rect(b)) | \(rel)"
    }

    /// Снимок окна вместе с видео (так его видит экран). Своё окно приложение снимает без разрешения на запись экрана.
    private static func screen(_ name: String) {
        guard let w = NSApp.windows.first(where: { $0.isVisible && $0.canBecomeMain }),
              let img = CGWindowListCreateImage(.null, .optionIncludingWindow, CGWindowID(w.windowNumber), [.boundsIgnoreFraming, .bestResolution]) else { return }
        guard let png = NSBitmapImageRep(cgImage: img).representation(using: .png, properties: [:]) else { return }
        try? png.write(to: folder.appendingPathComponent(name + ".png"))
    }

    private static var folder: URL {
        ProcessInfo.processInfo.environment["IPTV_SHOT_DIR"].map { URL(fileURLWithPath: $0) }
            ?? FileManager.default.urls(for: .desktopDirectory, in: .userDomainMask)[0]
    }
}
