import SwiftUI

final class AppDelegate: NSObject, NSApplicationDelegate {
    func applicationShouldTerminateAfterLastWindowClosed(_ sender: NSApplication) -> Bool { true }
}

struct IPTVApp: App {
    @NSApplicationDelegateAdaptor(AppDelegate.self) private var delegate
    @StateObject private var state = AppState()

    var body: some Scene {
        Window("Episode IPTV for Mac", id: "main") {
            ContentView()
                .environmentObject(state)
                .environmentObject(state.epg)
                .environmentObject(state.engine)
                .frame(minWidth: 900, minHeight: 540)
                .task { state.start(); UpdateCheck.atLaunch() }
        }
        .commands { AppCommands(state: state) }

        Settings {
            SettingsView()
                .environmentObject(state)
                .environmentObject(state.epg)
        }
    }
}

struct AppCommands: Commands {
    @ObservedObject var state: AppState

    var body: some Commands {
        CommandGroup(after: .appInfo) {
            Button("Проверить обновления…") { Task { await UpdateCheck.run(manual: true) } }
        }
        CommandGroup(replacing: .newItem) {
            Button("Плейлист по ссылке…") { state.showURLSheet = true }
                .keyboardShortcut("l")
            Button("Открыть файл плейлиста…") { state.openFilePanel() }
                .keyboardShortcut("o")
            Button("Обновить плейлист") { Task { await state.reload() } }
                .keyboardShortcut("r")
                .disabled(state.sourceURL == nil)
            Divider()
            Button("Получить плейлист: регистрация у партнёра") { openPartnerLink() }
        }
        CommandMenu("Канал") {
            Button("Следующий канал") { state.step(1) }
                .keyboardShortcut(.downArrow, modifiers: .command)
            Button("Предыдущий канал") { state.step(-1) }
                .keyboardShortcut(.upArrow, modifiers: .command)
            Button(state.listHidden ? tr("Показать список каналов   (L)") : tr("Скрыть список каналов   (L)")) {
                state.listHidden.toggle()
            }
            Divider()
            Button((state.current.map { state.isFavorite($0) } ?? false) ? tr("Убрать из избранного") : tr("Добавить в избранное")) {
                if let ch = state.current { state.toggleFavorite(ch) }
            }
            .keyboardShortcut("d")
            .disabled(state.current == nil)
            Button("Пауза / продолжить   (пробел)") { state.engine.togglePause() }
                .disabled(state.current == nil)
            Button("Включить / выключить звук   (M)") { state.engine.isMuted.toggle() }
                .disabled(state.current == nil)
            Button("Остановить") { state.stop() }
                .keyboardShortcut(".")
                .disabled(state.current == nil)
        }
    }
}

/// Короткий адрес партнёрской ссылки на сайте автора. Меняется в одном месте.
let partnerURLString = "https://episode-lab.github.io/go/iptv/"

/// Открывает партнёрскую ссылку в браузере по умолчанию.
func openPartnerLink() {
    if let u = URL(string: partnerURLString) { NSWorkspace.shared.open(u) }
}
