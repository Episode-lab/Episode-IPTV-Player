// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
import SwiftUI
import CoreImage
import CoreImage.CIFilterBuiltins

/// Раздел настроек «Пульт на телефоне»: включение, QR-код для пары, подключённые телефоны (как в Android и в версии для Windows и Linux).
struct RemoteSettings: View {
    @ObservedObject var remote: Remote

    var body: some View {
        SwitchLine(title: tr("Управление с телефона"), sub: tr("Телефон в домашней сети работает как пульт. Выключено — плеер не принимает команды."), on: remote.on) {
            remote.set(!remote.on)
        }
        if remote.on {
            RemotePair(remote: remote)
            Txt(tr("Подключённые телефоны"), 18, .textMain, .bold)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.top, 12).padding(.leading, 4)
            RemotePhones(remote: remote)
            RemoteHelp()
        }
    }
}

/// Один QR-код: пульт в браузере телефона. Адрес и код — для ввода вручную.
private struct RemotePair: View {
    @ObservedObject var remote: Remote
    @Environment(\.accent) private var accent
    @State private var show = false
    @State private var code = ""
    @State private var url: String?
    @State private var renew: Timer?

    var body: some View {
        Group {
            if !remote.running {
                Line(tr("Не удалось открыть порт для пульта")) {}
            } else if !show {
                Line(tr("Подключить телефон")) { Btn(tr("Показать QR-код"), icon: "qrcode") { open() } }
            } else {
                HStack(spacing: 28) {
                    if let url {
                        VStack(spacing: 8) {
                            QRCode(text: url)
                                .frame(width: 210, height: 210)
                                .padding(10)
                                .background(RoundedRectangle(cornerRadius: 12).fill(Color.white))
                            Txt(tr("Пульт в браузере"), 15, .textDim, .semibold, lines: 2)
                        }
                        VStack(alignment: .leading, spacing: 8) {
                            Txt(tr("Отсканируйте камерой телефона. Код действует 5 минут."), 17, .textMain, .semibold, lines: 3)
                            Txt(remote.server.address() ?? "", 18, accent, .semibold)
                            Txt("\(tr("Код")): \(code)", 22, .textMain, .bold)
                            Btn(tr("Закрыть")) { close() }.padding(.top, 4)
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                    } else {
                        Txt(tr("Нет сети: подключите Mac к Wi-Fi или к роутеру"), 18, .textMain, lines: 2)
                        Spacer()
                        Btn(tr("Закрыть")) { close() }
                    }
                }
                .padding(18)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(RoundedRectangle(cornerRadius: 16).fill(Color.surface1))
            }
        }
        .onAppear { if remote.qrNow { remote.qrNow = false; open() } }
        .onDisappear { renew?.invalidate(); renew = nil }
    }

    /// Новый код при каждом показе; до истечения пяти минут — следующий.
    private func open() {
        show = true
        newCode()
        renew?.invalidate()
        renew = Timer.scheduledTimer(withTimeInterval: 270, repeats: true) { _ in Task { @MainActor in newCode() } }
    }

    private func newCode() {
        code = remote.server.newCode()
        url = remote.server.pairURL(code)
    }

    private func close() {
        show = false
        renew?.invalidate()
        renew = nil
    }
}

private struct RemotePhones: View {
    @ObservedObject var remote: Remote

    var body: some View {
        // «на связи» и «был …» меняются в потоках сервера: перерисовка раз в секунду
        TimelineView(.periodic(from: .now, by: 1)) { _ in
            let _ = remote.version
            let list = remote.server.phones
            if list.isEmpty {
                Txt(tr("Нет подключённых телефонов"), 15, .textDim)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.leading, 4)
            } else {
                VStack(spacing: 8) {
                    ForEach(list) { p in
                        let last = Date(timeIntervalSince1970: TimeInterval(p.last) / 1000)
                        Line(p.name, remote.server.online(p) ? tr("на связи") : "\(tr("был")) \(dayName(last)), \(hm(last))") {
                            Btn(tr("Отключить"), icon: "xmark.circle") { remote.server.remove(p) }
                        }
                    }
                }
            }
        }
    }
}

/// Короткая инструкция: Android и iPhone — браузер; значок на главном экране.
private struct RemoteHelp: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Txt(tr("Как пользоваться пультом"), 17, .textMain, .bold)
            ForEach([tr("Телефон и плеер должны быть в одной домашней сети (один роутер или Wi-Fi)."),
                     tr("Android: отсканируйте QR-код камерой. Пульт откроется в браузере, приложение не нужно."),
                     tr("iPhone: отсканируйте QR-код камерой. Пульт откроется в Safari, приложение не нужно."),
                     tr("Значок на главном экране: в Chrome на Android — меню ⋮ › «Добавить на главный экран»; в Safari на iPhone — «Поделиться» › «На экран Домой». С этого значка пульт открывается сразу, на iPhone — на весь экран.")],
                    id: \.self) { t in
                Txt("•  " + t, 14, .textDim, lines: 4).fixedSize(horizontal: false, vertical: true)
            }
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 16).fill(Color.surface1))
        .padding(.top, 12)
    }
}

/// QR-код рисуется на месте средствами macOS (CoreImage), без сети и сторонних библиотек.
struct QRCode: View {
    let text: String

    var body: some View {
        if let img = Self.image(text) {
            Image(decorative: img, scale: 1).interpolation(.none).resizable().aspectRatio(1, contentMode: .fit)
        } else {
            Color.white
        }
    }

    private static let context = CIContext()

    static func image(_ text: String) -> CGImage? {
        let f = CIFilter.qrCodeGenerator()
        f.message = Data(text.utf8)
        f.correctionLevel = "M"
        guard let out = f.outputImage else { return nil }
        return context.createCGImage(out, from: out.extent)
    }
}
