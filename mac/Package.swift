// swift-tools-version:5.8
import PackageDescription

let package = Package(
    name: "IPTVPlayer",
    platforms: [.macOS(.v13)],
    targets: [
        .executableTarget(name: "IPTVPlayer", path: "Sources/IPTVPlayer")
    ]
)
