import AppKit

let dir = URL(fileURLWithPath: CommandLine.arguments[1])
try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)

func render(_ px: Int) -> Data {
    let rep = NSBitmapImageRep(bitmapDataPlanes: nil, pixelsWide: px, pixelsHigh: px, bitsPerSample: 8,
                               samplesPerPixel: 4, hasAlpha: true, isPlanar: false,
                               colorSpaceName: .deviceRGB, bytesPerRow: 0, bitsPerPixel: 0)!
    NSGraphicsContext.saveGraphicsState()
    NSGraphicsContext.current = NSGraphicsContext(bitmapImageRep: rep)
    let s = CGFloat(px)
    let inset = s * 0.09
    let bg = NSRect(x: inset, y: inset, width: s - 2 * inset, height: s - 2 * inset)
    let accent = NSColor(calibratedRed: 0.36, green: 0.22, blue: 0.86, alpha: 1)
    NSGradient(colors: [NSColor(calibratedRed: 0.16, green: 0.30, blue: 0.92, alpha: 1), accent])!
        .draw(in: NSBezierPath(roundedRect: bg, xRadius: bg.width * 0.225, yRadius: bg.width * 0.225), angle: -70)

    NSColor.white.setFill()
    NSBezierPath(roundedRect: NSRect(x: s * 0.22, y: s * 0.34, width: s * 0.56, height: s * 0.38),
                 xRadius: s * 0.05, yRadius: s * 0.05).fill()
    NSBezierPath(roundedRect: NSRect(x: s * 0.38, y: s * 0.26, width: s * 0.24, height: s * 0.04),
                 xRadius: s * 0.02, yRadius: s * 0.02).fill()

    let tri = NSBezierPath()
    tri.move(to: NSPoint(x: s * 0.445, y: s * 0.43))
    tri.line(to: NSPoint(x: s * 0.445, y: s * 0.63))
    tri.line(to: NSPoint(x: s * 0.605, y: s * 0.53))
    tri.close()
    accent.setFill()
    tri.fill()

    NSGraphicsContext.restoreGraphicsState()
    return rep.representation(using: .png, properties: [:])!
}

for size in [16, 32, 128, 256, 512] {
    try! render(size).write(to: dir.appendingPathComponent("icon_\(size)x\(size).png"))
    try! render(size * 2).write(to: dir.appendingPathComponent("icon_\(size)x\(size)@2x.png"))
}
