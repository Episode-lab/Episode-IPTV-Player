import SwiftUI

final class AppDelegate: NSObject, NSApplicationDelegate {
    func applicationShouldTerminateAfterLastWindowClosed(_ sender: NSApplication) -> Bool { true }
}

struct IPTVApp: App {
    @NSApplicationDelegateAdaptor(AppDelegate.self) private var delegate
    @StateObject private var state = AppState()

    init() {
        AppFont.register()
    }

    var body: some Scene {
        Window("Episode IPTV", id: "main") {
            ContentView()
                .environmentObject(state)
                .environmentObject(state.epg)
                .environmentObject(state.engine)
                .environmentObject(state.cam)
                .frame(minWidth: 960, minHeight: 600)
                .task {
                    state.start()
                    if AppPaths.demo { DemoControl.install(state) }
                    UpdateCheck.auto(state.settings.updFreq, cold: true)
                }
        }
        .defaultSize(width: 1280, height: 760)
        .windowStyle(.hiddenTitleBar)
        .commands { AppCommands(state: state, engine: state.engine) }
    }
}

/// Меню приложения. Те же действия, что кнопки на экране и клавиши пульта на Android.
struct AppCommands: Commands {
    @ObservedObject var state: AppState
    @ObservedObject var engine: PlayerEngine

    var body: some Commands {
        CommandGroup(after: .appInfo) {
            Button(tr("Проверить обновления…")) { Task { await UpdateCheck.run(manual: true) } }
        }
        CommandGroup(replacing: .appSettings) {
            Button(tr("Настройки…")) { state.openSettings() }
                .keyboardShortcut(",")
        }
        CommandGroup(replacing: .newItem) {
            Button(tr("Плейлист по ссылке…")) { state.go(.add(.link)) }
                .keyboardShortcut("l")
            Button(tr("Открыть файл плейлиста…")) { state.openFilePanel() }
                .keyboardShortcut("o")
            Button(tr("Обновить плейлист")) { state.refreshActive() }
                .keyboardShortcut("r")
                .disabled(state.activeSource?.url.isEmpty ?? true)
            Button(tr("Плейлисты")) { state.go(.sources) }
                .keyboardShortcut("p", modifiers: [.command, .shift])
            Divider()
            Button(tr("Получить плейлист: регистрация у партнёра")) { openPartnerLink() }
        }
        CommandGroup(before: .toolbar) {
            Button(tr("Назад")) { state.back() }
                .keyboardShortcut("[")
                .disabled(state.stack.count < 2)
            Button(tr("Главный экран")) { state.home() }
                .keyboardShortcut("h", modifiers: [.command, .shift])
            Button(tr("Поиск")) { state.go(.search) }
                .keyboardShortcut("f")
            Button(tr("Программа")) { state.go(.guide(archiveOnly: false, channelID: state.current?.id)) }
                .keyboardShortcut("g")
            Button(tr("Архив")) { state.go(.guide(archiveOnly: true, channelID: state.current?.id)) }
                .keyboardShortcut("g", modifiers: [.command, .shift])
            Menu(tr("Главный экран")) {
                ForEach(Array(HomeLayout.allCases.enumerated()), id: \.offset) { i, l in
                    Button((state.settings.layout == l ? "✓ " : "") + l.title) { state.update { $0.layout = l } }
                        .keyboardShortcut(KeyEquivalent(Character("\(i + 1)")))
                }
            }
            Divider()
        }
        CommandMenu(tr("Канал")) {
            Button(tr("Следующий канал")) { state.step(1) }
                .keyboardShortcut(.upArrow, modifiers: .command)
            Button(tr("Предыдущий канал")) { state.step(-1) }
                .keyboardShortcut(.downArrow, modifiers: .command)
            Button(tr("Возврат") + "   (⌫)") { state.previous() }
            Button(tr("Список каналов   (L)")) { state.list() }
            Divider()
            Button((state.current.map { state.isFavorite($0) } ?? false) ? tr("Убрать из избранного") : tr("Добавить в избранное")) {
                if let ch = state.current { state.toggleFavorite(ch) }
            }
            .keyboardShortcut("d")
            .disabled(state.current == nil)
            Divider()
            playback
            Divider()
            Button(tr("Остановить")) { state.stop() }
                .keyboardShortcut(".")
                .disabled(state.current == nil)
        }
    }

    @ViewBuilder private var playback: some View {
        Group {
            Button(tr("Пауза / продолжить   (пробел)")) { engine.togglePause() }
                .disabled(state.current == nil)
            Button(tr("Эфир")) { engine.goLive() }
                .keyboardShortcut("l", modifiers: [.command, .shift])
                .disabled(state.current == nil)
            Button(String(format: tr("Назад на %@   (←)"), seekText)) { engine.seekBy(-TimeInterval(state.settings.seekStep)) }
                .keyboardShortcut(.leftArrow, modifiers: .command)
                .disabled(state.current == nil)
            Button(String(format: tr("Вперёд на %@   (→)"), seekText)) { engine.seekBy(TimeInterval(state.settings.seekStep)) }
                .keyboardShortcut(.rightArrow, modifiers: .command)
                .disabled(state.current == nil)
            Button(tr("С начала передачи")) { if let p = engine.program { engine.seekToContent(p.start.timeIntervalSince1970) } }
                .disabled((state.current?.archiveDays ?? 0) == 0 || engine.program == nil)
            Divider()
            Button(tr("Включить / выключить звук   (M)")) { engine.isMuted.toggle() }
                .disabled(state.current == nil)
            Button(tr("Громче   (⌥↑)")) { state.changeVolume(1) }
            Button(tr("Тише   (⌥↓)")) { state.changeVolume(-1) }
        }
    }

    private var seekText: String {
        let s = state.settings.seekStep
        return s < 60 ? "\(s) \(tr("сек"))" : "\(s / 60) \(tr("мин"))"
    }
}

