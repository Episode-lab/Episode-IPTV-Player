#!/bin/bash
# Сборка универсального Episode IPTV for Mac.app (Intel + Apple Silicon) без Xcode.
set -euo pipefail
cd "$(dirname "$0")"
SDK=$(xcrun --sdk macosx --show-sdk-path)
mkdir -p build

for arch in x86_64 arm64; do
    echo "Компиляция $arch…"
    swiftc -O -sdk "$SDK" -target "$arch-apple-macos13.0" \
        -F Vendor -framework VLCKit \
        -Xlinker -rpath -Xlinker @executable_path/../Frameworks \
        -Xlinker -rpath -Xlinker @executable_path/../Vendor \
        Sources/IPTVPlayer/*.swift -o "build/IPTVPlayer-$arch"
done
lipo -create build/IPTVPlayer-x86_64 build/IPTVPlayer-arm64 -output build/IPTVPlayer

if [ ! -f build/AppIcon.icns ]; then
    echo "Иконка…"
    swift Tools/make_icon.swift build/AppIcon.iconset
    iconutil -c icns build/AppIcon.iconset -o build/AppIcon.icns
fi

APP="build/Episode IPTV for Mac.app"
rm -rf "$APP"
mkdir -p "$APP/Contents/MacOS" "$APP/Contents/Frameworks" "$APP/Contents/Resources/ru.lproj"
cp build/IPTVPlayer "$APP/Contents/MacOS/IPTVPlayer"
cp Resources/Info.plist "$APP/Contents/Info.plist"
cp -R Resources/en.lproj "$APP/Contents/Resources/"
cp build/AppIcon.icns "$APP/Contents/Resources/AppIcon.icns"
cp Vendor/VLCKit-LICENSE.txt "$APP/Contents/Resources/VLCKit-LICENSE.txt"
ditto Vendor/VLCKit.framework "$APP/Contents/Frameworks/VLCKit.framework"
rm -rf "$APP/Contents/Frameworks/VLCKit.framework/Versions/A/Headers" \
       "$APP/Contents/Frameworks/VLCKit.framework/Versions/A/PrivateHeaders" \
       "$APP/Contents/Frameworks/VLCKit.framework/Versions/A/Modules" \
       "$APP/Contents/Frameworks/VLCKit.framework/Headers" \
       "$APP/Contents/Frameworks/VLCKit.framework/PrivateHeaders" \
       "$APP/Contents/Frameworks/VLCKit.framework/Modules"
codesign --force --sign - "$APP/Contents/Frameworks/VLCKit.framework"
codesign --force --sign - "$APP"

echo "Готово: $APP"
