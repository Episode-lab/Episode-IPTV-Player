#!/bin/bash
# Сборка универсального Episode IPTV.app (Intel + Apple Silicon) без Xcode.
# TEST=1 bash build.sh — пробная сборка: отдельное имя, идентификатор, настройки и папка данных; основную программу не затрагивает.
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

# Иконка: из готового рисунка 1024×1024 (Resources/AppIcon-1024.png, отрисован из SVG-мастера), все размеры — через sips
echo "Иконка…"
rm -rf build/AppIcon.iconset && mkdir -p build/AppIcon.iconset
for s in 16 32 128 256 512; do
    sips -s format png -z $s $s Resources/AppIcon-1024.png --out "build/AppIcon.iconset/icon_${s}x${s}.png" >/dev/null
    d=$((s * 2))
    sips -s format png -z $d $d Resources/AppIcon-1024.png --out "build/AppIcon.iconset/icon_${s}x${s}@2x.png" >/dev/null
done
iconutil -c icns build/AppIcon.iconset -o build/AppIcon.icns

APP="build/Episode IPTV.app"
[ "${TEST:-}" = 1 ] && APP="build/Episode IPTV test.app"
rm -rf "$APP"
mkdir -p "$APP/Contents/MacOS" "$APP/Contents/Frameworks" "$APP/Contents/Resources/ru.lproj"
cp build/IPTVPlayer "$APP/Contents/MacOS/IPTVPlayer"
cp Resources/Info.plist "$APP/Contents/Info.plist"
if [ "${TEST:-}" = 1 ]; then
    /usr/libexec/PlistBuddy -c "Set :CFBundleIdentifier local.iptvplayer.app.test" \
        -c "Set :CFBundleName Episode IPTV test" -c "Set :CFBundleDisplayName Episode IPTV test" "$APP/Contents/Info.plist"
fi
# Переводы интерфейса: все Resources/<код>.lproj (en, uk, de, fr, tr, es); в ru.lproj только InfoPlist.strings — русский текст в коде
for l in Resources/*.lproj; do cp -R "$l" "$APP/Contents/Resources/"; done
# Страница пульта на телефоне: те же файлы, что в Android и в версии для Windows и Linux (не копия в репозитории)
ditto ../app/src/main/resources/remote "$APP/Contents/Resources/remote"
cp build/AppIcon.icns "$APP/Contents/Resources/AppIcon.icns"
cp Resources/Manrope.ttf "$APP/Contents/Resources/Manrope.ttf"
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
