import Foundation

// Отладочные режимы без интерфейса: проверка разбора плейлиста и телепрограммы.
let arguments = CommandLine.arguments
if arguments.count >= 3, arguments[1] == "--dump-playlist" {
    let pl = M3UParser.parse(try Links.read(file: URL(fileURLWithPath: arguments[2])))
    print("channels: \(pl.channels.count), epg: \(pl.epgURLs)")
    for ch in pl.channels {
        print("#\(ch.num) [\(ch.group)] \(ch.name) | key=\(ch.id) | id=\(ch.tvgID ?? "-") | logo=\(ch.logo?.absoluteString ?? "-") | ua=\(ch.userAgent ?? "-") | archive=\(ch.archiveDays) \(ch.catchup ?? "-") | \(ch.url)")
    }
    exit(0)
}
if arguments.count >= 3, arguments[1] == "--dump-epg" {
    var data = try XMLTV.parse(file: URL(fileURLWithPath: arguments[2]),
                               now: arguments.count >= 4 ? XMLTV.date(arguments[3]) ?? Date() : Date())
    data.finalize()
    for (id, list) in data.schedule.sorted(by: { $0.key < $1.key }) {
        print("\(id): \(list.count) programmes, first: \(list.first!.title) @ \(list.first!.start)")
    }
    print("names: \(data.names)")
    exit(0)
}

IPTVApp.main()
