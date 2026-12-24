<img src="docs/icon.png" width="128" height="128" alt="Episode IPTV simgesi">

# Episode IPTV Player: Android TV box ve Mac için IPTV oynatıcı

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: ARM 32 and 64-bit](https://img.shields.io/badge/CPU-armeabi--v7a_%7C_arm64--v8a-blue)
![Version: v1.2](https://img.shields.io/badge/Version-v1.2-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player, Android TV box cihazları ve Mac için ücretsiz, açık kaynaklı bir IPTV oynatıcıdır.** Kendi M3U ve M3U8 oynatma listelerinizi, TV rehberi ve geriye dönük izleme arşiviyle (geçmiş programları izleme) birlikte oynatır. Cam sürümü bir kamera penceresi ekler: kanalın yanında RTSP üzerinden güvenlik kameralarını ve kayıt cihazlarını gösterir. Bir TV kumandası ve hava faresi için yapılmıştır. Uygulamada **hiç kanal ve hiç oynatma listesi yoktur**: sağlayıcınızdan aldığınız kendi oynatma listenizi eklersiniz.

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · **Türkçe** · [Español](README.es.md)

[Site kartı](https://episode-lab.github.io/etv.html) · [Episode Lab](https://episode-lab.github.io) projesinin bir parçası

> **Sorumluluk reddi.** Bu bir deneydir; bilgi amacıyla ve kişisel, ticari olmayan kullanım için yayımlanmıştır. Olduğu gibi, garanti olmadan sunulur. Oynattığınız içerikten ve sağlayıcınızın ile ülkenizin kurallarına uymaktan tamamen siz sorumlusunuz. [DISCLAIMER.md](DISCLAIMER.tr.md) dosyasını okuyun.

## İndirme

| Dosya | Hangi cihaz için | Nedir |
|---|---|---|
| `Episode-IPTV.apk` | Android 7.0 veya daha yeni | Oynatıcı. |
| `Episode-IPTV-cam.apk` | Android 7.0 veya daha yeni | Aynı oynatıcı ve IP kameralar ile kayıt cihazları için bir pencere. |
| `Episode-IPTV-for-Mac-1.2.0.dmg` | macOS 13 veya daha yeni | Mac için oynatıcı (Intel ve Apple Silicon). Bkz. [`mac/README.md`](mac/README.md). |

Tüm dosyalar [son sürüm](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) sayfasındadır. v1.0 ve v1.1 sürümleri `ETV.apk`, `ETV-cam.apk` ve `ETV-for-Mac-…` eski adlarını kullanıyordu.

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Bir Android TV box üzerinde Episode IPTV Player ayarları: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

## Hangi cihazlar desteklenir

| Cihaz | Uygulama | Notlar |
|---|---|---|
| Android TV box veya Android TV, Android 7.0 veya daha yeni | Episode IPTV, Episode IPTV cam | Kumanda veya hava faresi için yapılmıştır. Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) ve Allwinner H6 (Android 9) üzerinde test edilmiştir. |
| Android telefon veya tablet, Android 7.0 veya daha yeni | Episode IPTV, Episode IPTV cam | Ekranlar bir TV için düzenlenmiştir. Dokunmatik ile de çalışırlar. Uygulama her zaman yatay yönde çalışır. |
| Intel veya Apple Silicon işlemcili Mac, macOS 13 Ventura veya daha yeni | Episode IPTV for Mac | Evrensel sürüm. macOS 12 ve daha eski sürümler **desteklenmez**. |

## Neler yapar

### Oynatma listeleri

| Özellik | Ayrıntılar |
|---|---|
| Eklemenin üç yolu | **From a file** (USB bellek veya depolama), **From a link** veya **From a phone**: TV'deki QR kodunu tarayın, sonra telefon tarayıcısından bir bağlantı yapıştırın veya bir dosya gönderin. |
| Bağlantılar | Kısa bağlantılar (örneğin bit.ly) çalışır. Uygulama yönlendirmeleri ve basit ara sayfaları izler. Google Drive, GitHub, Dropbox ve Pastebin sayfa bağlantıları doğrudan dosya bağlantılarına çevrilir. `http://` yazmayabilirsiniz. |
| Biçimler | M3U ve M3U8, gzip ile sıkıştırılmış olanlar da. Windows-1251 kodlamalı eski oynatma listeleri doğru okunur. 80 MB'a kadar dosyalar. |
| Birden çok oynatma listesi | Birden çok oynatma listesi tutun ve aralarında geçiş yapın. Bağlantıdan alınan oynatma listesi günde bir kez arka planda veya **Refresh** düğmesiyle yenilenir. |
| Android 11 ve üzerinde dosyalar | Yerleşik dosya listesi USB belleklerini ve depolamayı gösterir. Android orada bir dosyayı gizlerse **System file picker** düğmesine basın. Bazı TV box cihazlarında sistem dosya seçici yoktur; o zaman **From a link** veya **From a phone** kullanın. |

### Kanallar

| Özellik | Ayrıntılar |
|---|---|
| Gruplar ve listeler | Oynatma listesindeki gruplar, **All channels**, **Favourites** (bir kanalda OK tuşunu basılı tutun) ve **Recent** (son 40 kanal). |
| Arama | Kanalları ada göre ve TV rehberindeki programları arayın (8 gün geriye, 2 gün ileriye). |
| Geçiş | Yukarı ve Aşağı, Channel +/− ve kumandanın rakam tuşları. |
| 18+ grupları | Varsayılan olarak gizlidir. Ayarlarda gösterebilirsiniz. |

### TV rehberi ve arşiv

| Özellik | Ayrıntılar |
|---|---|
| TV rehberi | Oynatma listesi bağlantısından veya kendi bağlantınızdan XMLTV rehberi (`.xml.gz` de olur). Her 12 saatte bir yenilenir. |
| Arşiv (catch-up) | Sağlayıcı sunduğunda geçmiş programları izleyin. Desteklenen catch-up türleri: `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| İkiz kanalın arşivi | Bir kanalın arşivi yoksa ama aynı ada sahip bir kanalın arşivi varsa uygulama o arşivi önerir. |

### Oynatıcı

| Özellik | Ayrıntılar |
|---|---|
| İki motor | Media3 (ExoPlayer) ve VLC. Media3 bir biçimi oynatamadığında **Auto** VLC'ye geçer. |
| Parçalar | Ses parçası, tercih edilen ses dili, altyazılar, çözünürlük. **Auto** çözünürlük bağlantı hızını izler. |
| Kontroller | Duraklatma, 10 sn, 30 sn, 1 dk veya 5 dk atlama adımıyla geri ve ileri sarma, "Live" düğmesi. Çubuk gizliyken Sol ve Sağ sesi değiştirir. |
| Tampon | Yavaş internet için daha büyük bir tampon: kanal daha yavaş başlar ama daha seyrek donar. |
| Durdurma zamanlayıcısı | Kumanda veya fare etkinliği olmadan belirlenen süreden sonra oynatmayı durdurur. Bir dakika önce "Are you still watching?" diye sorar. |

### Görüntü ve ses

| Özellik | Ayrıntılar |
|---|---|
| TV modu | Box, 4K kanallar için TV'yi 4K'ya geçirebilir ve kare hızını da eşleştirebilir. Bu yalnızca box birden çok ekran modu bildirdiğinde çalışır. |
| Video kod çözücü | Donanım (varsayılan) veya yazılım; bloklu veya siyah görüntülü kanallar için. |
| Görüntü biçimi | Fit, Stretch, Zoom and crop, 16:9, 4:3. |
| Ses çıkışı | **Standard**: box sesi çözer ve 5.1 ile 7.1'i stereoya indirger. **Direct**: Dolby ve DTS olduğu gibi alıcıya gider. |
| Ses seviyesi dengeleme | İsteğe bağlı. Ses yüksekliği tüm kanallarda aynı kalır. |

### Görünüm ve başlangıç

| Özellik | Ayrıntılar |
|---|---|
| Ana ekran | Dört düzen: önizlemeli menü, ızgara (satır başına 6 ila 10 kanal), karolar, önce video. |
| Renkler ve diller | Beş vurgu rengi. İngilizce, Rusça ve Ukraynaca. |
| Başlangıç | Başlangıçta son kanalı oynat. **Start with the box**: uygulama box açıldıktan sonra açılır. Bunun için Android 10 ve üzeri "Display over other apps" izni ister. |

### Güncellemeler

| Özellik | Ayrıntılar |
|---|---|
| Güncelleme denetimi | **Updates** ayar bölümü: kurulu sürüm, **Check for updates** düğmesi, **Check at start** anahtarı. |
| Başlangıçta denetim | Varsayılan olarak açık. Uygulama başlangıçta GitHub'ı, günde en fazla bir kez denetler. Kapatabilirsiniz. |
| Yeni sürüm | Tüm ekranların üzerinde bir pencere yeni sürümü, kısa sürüm notlarını ve dosya boyutunu gösterir. **Download update** dosyayı Android indirme yöneticisine verir. Dosya, indirme bildirimiyle birlikte **Downloads** klasörüne gider (Android 7–9: cihaz depolamasındaki uygulama klasörü). Sonra uygulama dosyayı denetler: boyut, sürümdeki SHA-256, paket adı, sürüm ve imzalama anahtarı. Denetim başarısız olursa uygulama dosyayı siler ve hatayı gösterir. **Remind later** pencereyi 24 saat gizler. **Open release page** sürümü tarayıcıda açar. |
| Kurulum | Uygulama dosyayı indirir; kurmak için dosyaya dokunursunuz. İndirme bildirimini veya **Downloads** uygulamasını açın ve dosyaya dokunun. Uygulama hiçbir şey kurmaz ve yükleyiciyi kendisi açmaz. Android, dosyayı açan uygulamadan (örneğin Files veya Downloads) kuruluma izin vermenizi bir kez isteyebilir. Downloads uygulaması olmayan bir TV box üzerinde dosyayı bir dosya yöneticisinde açın. |
| Verileriniz | Oynatma listeleri, favoriler, son kanallar, ayarlar ve kamera ayarları korunur. Bu, paket adı ve imzalama anahtarı aynı kaldığı için çalışır. |

### Kameralar (Episode IPTV cam)

Aşağıdaki [Kamera penceresi](#kamera-penceresi-episode-iptv-cam) bölümüne bakın.

### Mac

Episode IPTV for Mac daha basit bir oynatıcıdır: dosyadan veya bağlantıdan oynatma listeleri, gruplar, arama, favoriler, XMLTV rehberi, ses parçaları, tam ekran ve klavye kontrolü. Arşivi ve kamera penceresi yoktur. Ayrıntılar: [`mac/README.md`](mac/README.md).

## Kamera penceresi (Episode IPTV cam)

`Episode IPTV cam` sürümü IP kameralar ve video kayıt cihazları için bir pencere ekler. Normal `Episode IPTV` sürümünde kamera kodu yoktur.

| Özellik | Ayrıntılar |
|---|---|
| Kamera penceresi | Oynatıcı çubuğundaki **Camera** düğmesi, kanalın üzerinde küçük bir pencere açar. Kanal oynatılmaya devam eder. |
| Yer değiştirme | Pencereye tıklayın veya **Camera** düğmesini basılı tutun: kamera tam ekrana, kanal küçük pencereye geçer. **Back** kanalı tam ekrana döndürür. |
| Pencere düğmeleri | Önceki / sonraki kamera, yer değiştirme, pencere boyutu (küçük, orta, büyük), pencere konumu (dört köşe), kapat. |
| Cihazlar | **Hikvision** ve **Dahua** kayıt cihazları ve kameraları veya **Own link**. |
| Kayıt cihazı adresi | Kayıt cihazının adresi ve portu, örneğin `192.0.2.10`. Port yoksa uygulama 554 kullanır. |
| Kamera numaraları | Bir metin alanı, örneğin `1-4` veya `1,2,5`. Boş olması `1-4` demektir. 1 ile 64 arasındaki numaralar. |
| Akış yolları | Hikvision: `/Streaming/Channels/N01` (ana akış) ve `/Streaming/Channels/N02` (alt akış). Dahua: `/cam/realmonitor?channel=N&subtype=0` (ana) ve `subtype=1` (alt). |
| Kendi bağlantılarınız | `rtsp://…` bağlantıları, kamera başına bir tane; boşluk, yeni satır veya virgülle ayrılır. |
| Giriş | Kayıt cihazının tüm kameraları için tek kullanıcı adı ve tek parola. Bunları kendiniz girersiniz. |
| Ana akış / alt akış | Küçük pencere yazılımla kod çözülen hafif alt akışı kullanır; böylece donanım kod çözücü kanalda kalır. **Sharp picture in full screen** (varsayılan olarak kapalı), kamera tam ekrandayken ana akışı kullanır. |
| Bağlantı | LibVLC üzerinden TCP üzerinde RTSP, sessiz. Kamera yanıt vermezse uygulama her 5 saniyede bir yeniden dener. Pencere kapandığında veya uygulama arka plana geçtiğinde akış durur. |
| Test | **Settings → Cameras** içindeki **Test**, alanları kaydeder ve ilk kamerayı bir önizlemede gösterir. |
| Bilgisayardan veya telefondan giriş | **Show address**, box üzerinde yalnızca yerel ağınızda küçük bir web sayfası başlatır. Adresi aynı ağdaki bir tarayıcıda açın ve alanları orada doldurun. Adreste rastgele bir kod vardır. Sayfa kayıtlı parolayı asla göstermez. **Close** düğmesine bastığınızda, 20 dakika sonra veya uygulama arka plana geçtiğinde durur. Sayfa, ağınızın içinde düz HTTP kullanır. |
| Parola nerede | Box üzerindeki uygulamanın özel ayarlarında. **Şifrelenmemiştir**. Bu uygulama için Android yedeklemesi kapalıdır, bu nedenle parola bulut yedeğine gitmez. |

## APK'yı kurma

1. `Episode-IPTV.apk` (veya `Episode-IPTV-cam.apk`) dosyasını [son sürümden](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) indirin.
2. Dosyayı bir USB belleğe kopyalayın veya doğrudan cihazda indirin.
3. Dosya yöneticiniz veya tarayıcınız için **unknown sources** kaynaklarından kurulumlara izin verin. Android 8 ve üzerinde dosyayı açtığınızda Android bunu ister. Bu anahtarın adı cihazdan cihaza değişir.
4. Dosyayı bir dosya yöneticisiyle açın ve **Install** düğmesine basın.
5. **Google Play Protect**, mağaza dışından kurulan uygulamalar için uyarı gösterebilir. Uyarıyı okuyun. Uyarı yine de çıkıyorsa ve dosya bu sürüm sayfasından aldığınız, güvendiğiniz kendi dosyanızsa **More details** düğmesine, sonra **Install anyway** düğmesine basın. Play Protect'i kapatmayın.
6. **Episode IPTV** uygulamasını açın. İlk ekranda **Add playlist** seçeneğini seçin.
7. Oynatma listenizi ekleyin: **From a file**, **From a link** veya **From a phone** (QR kodunu telefon kamerasıyla tarayın).
8. Bir kanal seçin ve **OK** düğmesine basın. Tam ekran için tekrar **OK** düğmesine basın.

**Güncelleme.** Uygulamada **Settings → Updates** bölümünü kullanın veya yeni APK'yı eskisinin üzerine kurun. Aynı sürümü kurun: `Episode-IPTV.apk` dosyasını `Episode IPTV` (veya eski `ETV`) üzerine, `Episode-IPTV-cam.apk` dosyasını `Episode IPTV cam` (veya eski `ETV cam`) üzerine. Verileriniz korunur. İki sürüm, ayrı verileri olan ayrı uygulamalardır: oynatma listelerini veya ayarları paylaşmazlar.

**İmzalama.** APK bir debug anahtarıyla imzalanmıştır; bu anahtar v1.0 ve v1.1 ile aynıdır. Bir uygulama mağazası için değil, kendi cihazınız için yapılmıştır. Anahtar aynı olduğundan yeni sürüm eskisinin üzerine kurulur ve verilerinizi korur.

### Bilgisayarla kurma (ADB)

```
adb connect <box-address>:5555
adb install -r Episode-IPTV.apk
```

## Gereksinimler

- **Android 7.0 veya daha yeni** (API 24). Uygulama Android 15'i (API 35) hedefler.
- **ARM işlemci**: 32 bit (`armeabi-v7a`) veya 64 bit (`arm64-v8a`). Tek APK ikisini de içerir. x86 cihazlara **kurulmaz**.
- TV box cihazlarında test edildi: Amlogic S905W2 (Android 11), Allwinner H618 (Android 12), Allwinner H6 (Android 9).
- Mac: macOS 13 Ventura veya daha yeni, bkz. [`mac/README.md`](mac/README.md).

## Oynatma listesi mi lazım?

Uygulamanın kendi oynatma listesi yoktur. Ücretsiz deneme süresi sunan bir oynatma listesi sağlayıcısıyla test edildi. Ortak bağlantısı: https://episode-lab.github.io/go/iptv/

## Ekran görüntüleri

Uygulama kendi kanallarını göstermez. Ekran görüntüleri 1.1 sürümünü gösterir (eski ad ETV).

<p align="center">
  <img src="docs/screenshots/etv-menu.png" alt="Episode IPTV Player ana menüsü: Channels, Favourites, Recent, TV guide, Archive, Search, Playlists, Settings" width="260">
</p>
<p align="center">
  <img src="docs/screenshots/etv-player-bar.png" alt="Episode IPTV Player çubuğu: liste, canlı, arşiv, TV rehberi, önceki, geri sarma, duraklatma, ileri sarma, sonraki, favori, kamera, ayarlar, durdurma" width="760">
</p>

## Kaynaktan derleme

JDK 17 ve Android SDK (platform 35) gerekir.

```
./gradlew test                  # unit tests
./gradlew assembleV1Release     # Episode IPTV
./gradlew assembleV1cRelease    # Episode IPTV cam
```

APK dosyaları `app/build/outputs/apk/` içinde oluşur. İndirmeden sonra `gradlew` çalıştırılabilir değilse önce `chmod +x gradlew` komutunu çalıştırın.

| Derleme | Paket | Başlatıcıdaki ad |
|---|---|---|
| `v1` | `dev.tv.app` | Episode IPTV |
| `v1c` | `dev.tv.app.cam` | Episode IPTV cam |

## Gizlilik

- Hesap yok, analiz yok, geliştiricinin sunucusu yok.
- Uygulama, eklediğiniz oynatma listesi, rehber ve logo adreslerine ve (cam sürümü) girdiğiniz kamera adreslerine bağlanır.
- **Güncellemeler:** Uygulama güncellemeleri denetlerken `api.github.com` adresine bağlanır. Bu denetim başlangıçta **varsayılan olarak açıktır** (günde en fazla bir kez) ve **Settings → Updates** içinden kapatabilirsiniz. **Download update** düğmesine bastığınızda Android indirme yöneticisi dosyayı `github.com` ve dosya sunucusundan **Downloads** klasörüne kaydeder. Uygulama dosyayı yalnızca denetlemek için okur ve kurmaz. Uygulama hiçbir tanımlayıcı göndermez. Yalnızca uygulama sürümünü içeren `User-Agent` başlığını gönderir, örneğin `EpisodeIPTV/v1.2`. GitHub, her web sunucusu gibi IP adresinizi görür.
- **From a phone** ve **Enter from a computer or phone**, bu ekran açıkken yalnızca yerel ağınızda küçük bir web sayfası başlatır.
- Oynatma listeleri, favoriler ve ayarlar cihazınızda kalır.

## Lisans

[Mozilla Public License 2.0](LICENSE). Bu projenin dosyalarını değiştirirseniz değiştirilen dosyalar MPL 2.0 altında kalır ve telif hakkı bildirimlerini korursunuz. © 2026 Episode Lab.

> **Çeviri hakkında.** Bu sayfa bir yapay zekâ modeli tarafından çevrilmiştir ve hata içerebilir. Bir hata fark ederseniz epiai.lab@gmail.com adresine yazın veya [GitHub'da bir kayıt açın](https://github.com/Episode-lab/Episode-IPTV-Player/issues) ve hatanın yerini belirtin.
