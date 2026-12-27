<img src="docs/icon.png" width="128" height="128" alt="Episode IPTV simgesi">

# Episode IPTV Player: Android, Mac, Windows ve Linux için IPTV oynatıcı

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android_7.0%2B-3DDC84)
![Platform: macOS 13+](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![Platform: Windows 10/11 x64](https://img.shields.io/badge/Platform-Windows_10%2F11_x64-0078D6)
![Platform: Linux x86-64](https://img.shields.io/badge/Platform-Linux_x86--64-FCC624)
![Version: v1.4](https://img.shields.io/badge/Version-v1.4-orange)
![Status: experimental](https://img.shields.io/badge/Status-experimental-yellow)

**Episode IPTV Player; Android TV box cihazları, telefonlar ve tabletler, Mac, Windows ve Linux için ücretsiz, açık kaynaklı bir IPTV oynatıcıdır.** Kendi M3U ve M3U8 oynatma listelerinizi, TV rehberi ve geriye dönük izleme arşiviyle (geçmiş programları izleme) birlikte oynatır. Bir kamera penceresi, kanalın yanında RTSP üzerinden güvenlik kameralarını ve kayıt cihazlarını gösterir. Uygulama dört platformda da Episode IPTV'dir. Arayüz yedi dillidir. Uygulamada **hiç kanal ve hiç oynatma listesi yoktur**: sağlayıcınızdan aldığınız kendi oynatma listenizi eklersiniz.

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · **Türkçe** · [Español](README.es.md)

[Site kartı](https://episode-lab.github.io/etv.html) · [Episode Lab](https://episode-lab.github.io) projesinin bir parçası

> **Sorumluluk reddi.** Bu bir deneydir; bilgi amacıyla ve kişisel, ticari olmayan kullanım için yayımlanmıştır. Olduğu gibi, garanti olmadan sunulur. Oynattığınız içerikten ve sağlayıcınızın ile ülkenizin kurallarına uymaktan tamamen siz sorumlusunuz. [DISCLAIMER.tr.md](DISCLAIMER.tr.md) dosyasını okuyun. Gizlilik: [PRIVACY.tr.md](PRIVACY.tr.md).

## Dosyaları indirme

| Dosya | Hangi cihaz için | Nedir |
|---|---|---|
| `Episode-IPTV-cam.apk` | Android 7.0 veya daha yeni, ARM 32/64 bit | Android TV box cihazları, telefonlar ve tabletler için Episode IPTV, kamera penceresiyle birlikte. Kameralı 1.2 sürümü kendini güncelleyebilsin diye dosya eski adını korur. |
| `Episode-IPTV-for-Mac-1.4.0.dmg` | macOS 13 veya daha yeni, Intel ve Apple Silicon | Episode IPTV for Mac. Bkz. [`mac/README.tr.md`](mac/README.tr.md). |
| `episode-iptv-1.4.0-x64.msi` | Windows 10 ve 11, 64 bit | Windows için Episode IPTV. VideoLAN tarafından VLC media player bileşenlerini içerir; lisans LGPL/GPL, kaynak: videolan.org. |
| `episode-iptv_1.4.0-1_amd64.deb` | Linux x86-64 (Ubuntu, Debian) | Linux için Episode IPTV. apt, libvlc5, vlc-plugin-base ve ffmpeg paketlerini de kurar. |

Tüm dosyalar [son sürüm](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) sayfasındadır.

> **Kamerasız Android uygulaması artık güncellenmiyor.** `Episode-IPTV.apk` dosyasının 1.2 sürümünden (paket `dev.tv.app`) sonra yeni sürüm gelmez. Episode IPTV 1.4'ü (`Episode-IPTV-cam.apk`) kurun ve oynatma listenizi yeniden ekleyin. Kamerasız uygulamadaki oynatma listeleri taşınmaz. İki uygulama cihazda birlikte durabilir.

> **Kurulum dosyaları kod imzalı değildir.** Windows SmartScreen ve macOS, tanımlanmamış bir geliştirici hakkında uyarı gösterir. Dosyaları yalnızca bu projenin Releases sayfasından indirin. Adımlar [Kurulum](#kurulum) bölümündedir.

<p align="center">
  <img src="docs/screenshots/etv13-mac-player.jpg" alt="Mac'te Episode IPTV: bir kanal oynatılıyor, kontrol çubuğu açık" width="760">
</p>

## 1.4 sürümündeki yenilikler

- Telefon kumandası: oynatıcıyı aynı ev ağındaki telefonunuzun tarayıcısından kontrol edin. Uygulama kurmanız gerekmez. Android, Mac, Windows ve Linux'ta. Bkz. [Telefon kumandası](#telefon-kumandası).
- Kamera penceresi her zaman opaktır: panel saydamlığı ne olursa olsun kanal artık kamera görüntüsünün arkasından görünmez.
- Kamera ayarları: yeni RTSP portu alanı (genelde 554). Adres alanı yalnızca kayıt cihazının IP adresini veya ana bilgisayar adını alır; içine yazılan web portu veya `http://` yok sayılır.
- Android: ana ekranda Geri tuşu, uygulama kapanmadan önce tuşa bir kez daha basmanızı ister.
- Android: Ayarlar'daki kamera test görüntüsü, kamera penceresini kapattıktan hemen sonra açtığınızda doğru başlar.

## 1.3 sürümünde gelen yenilikler

- Windows ve Linux (Ubuntu) sürümleri: Android'deki oynatıcının aynısı, fare ve klavye ile.
- 7 arayüz dili: İngilizce, Rusça, Ukraynaca, Almanca, Fransızca, Türkçe, İspanyolca. İlk açılış her zaman İngilizcedir; dili Ayarlar'dan değiştirin.
- Tercih edilen ses dili: orijinal ya da 7 dilden biri. Yayında bu dilde bir ses parçası varsa oynatıcı onu seçer.
- Tüm platformlarda kamera penceresi: bir IP kamerayı (Hikvision, Dahua veya kendi `rtsp://` bağlantınız) kanalın üzerinde küçük bir pencerede izleyin ya da yerlerini değiştirin. Kamera Ayarlar'dan kapatılabilir.
- Android: TV box cihazları ve telefonlar için tek uygulama, kamera dahil.
- Yan panel boyutu ve panel saydamlığı.
- Önceki kanala dönüş.
- Her kanal için görüntü formatı.
- Güncelleme denetim sıklığı: açılışta, günlük, haftalık veya kapalı. Varsayılan günlüktür.
- Düzeltmeler (Android): kamera ve kanal yer değiştirmişken kamera penceresi kapatıldığında oluşan ekran titremesi giderildi; kameralar arasında geçiş daha hızlı.

## Hangi cihazlar desteklenir

| Cihaz | Dosya | Notlar |
|---|---|---|
| Android TV box veya Android TV, Android 7.0 veya daha yeni | `Episode-IPTV-cam.apk` | Kumanda veya hava faresi için yapılmıştır. Önceki sürümler Amlogic S905W2 (Android 11), Allwinner H618 (Android 12) ve Allwinner H6 (Android 9) üzerinde denenmiştir. 1.4 sürümü H618 box üzerinde denenmiştir. |
| Android telefon veya tablet, Android 7.0 veya daha yeni | `Episode-IPTV-cam.apk` | Ekranlar bir TV için düzenlenmiştir. Dokunmatik ile de çalışırlar. Uygulama her zaman yatay yönde çalışır. |
| Intel veya Apple Silicon işlemcili Mac, macOS 13 Ventura veya daha yeni | `Episode-IPTV-for-Mac-1.4.0.dmg` | Evrensel sürüm. macOS 12 ve daha eski sürümler **desteklenmez**. |
| Windows 10 veya 11 yüklü, 64 bit PC | `episode-iptv-1.4.0-x64.msi` | VLC kurulum dosyasının içindedir. ARM üzerinde Windows için sürüm yoktur. |
| Linux x86-64 yüklü PC | `episode-iptv_1.4.0-1_amd64.deb` | Yalnızca Ubuntu 26.04 üzerinde denenmiştir. ARM64 sürümü yoktur. |

## Neler yapar

### Oynatma listeleri

| Özellik | Ayrıntılar |
|---|---|
| Ekleme yolları | Tüm platformlarda **Dosyadan** ve **Bağlantıdan**. **Telefondan** yalnızca Android'de: TV'deki QR kodunu tarayın, sonra telefon tarayıcısından bir bağlantı yapıştırın veya bir dosya gönderin. Mac, Windows ve Linux'ta bir dosyayı pencerenin üzerine de bırakabilirsiniz. |
| Bağlantılar | Kısa bağlantılar (örneğin bit.ly) çalışır. Uygulama yönlendirmeleri ve basit ara sayfaları izler. Google Drive, GitHub, Dropbox ve Pastebin sayfa bağlantıları doğrudan dosya bağlantılarına çevrilir. `http://` yazmayabilirsiniz. |
| Biçimler | M3U ve M3U8, gzip ile sıkıştırılmış olanlar da. Windows-1251 kodlamalı eski oynatma listeleri doğru okunur. 80 MB'a kadar dosyalar. |
| Birden çok oynatma listesi | Birden çok oynatma listesi tutun ve aralarında geçiş yapın. Bağlantıdan alınan oynatma listesi 24 saatten eskiyse uygulama açılışında veya **Yenile** düğmesiyle yenilenir. |
| Android 11 ve üzerinde dosyalar | Yerleşik dosya listesi USB belleklerini ve depolamayı gösterir. Android orada bir dosyayı gizlerse **Sistem dosya seçici** düğmesine basın. Bazı TV box cihazlarında sistem dosya seçici yoktur; o zaman **Bağlantıdan** veya **Telefondan** kullanın. |

### Kanallar

| Özellik | Ayrıntılar |
|---|---|
| Gruplar ve listeler | Oynatma listesindeki gruplar, **Tüm kanallar**, **Favoriler** ve **Son izlenenler**. |
| Arama | Kanalları ada göre ve TV rehberindeki programları arayın. |
| Geçiş | Yukarı ve Aşağı, Channel +/− ve rakam tuşları. **Önceki kanal**, daha önce izlediğiniz kanala döner (Android: oynatıcı çubuğundaki düğme, LAST tuşu veya tek bir 0; Mac, Windows ve Linux: Backspace). |
| 18+ grupları | Varsayılan olarak gizlidir. Ayarlarda gösterebilirsiniz. |

### TV rehberi ve arşiv

| Özellik | Ayrıntılar |
|---|---|
| TV rehberi | Oynatma listesi bağlantısından veya kendi bağlantınızdan XMLTV rehberi (`.xml.gz` de olur). |
| Arşiv (catch-up) | Sağlayıcı sunduğunda geçmiş programları izleyin. Desteklenen catch-up türleri: `default`, `append`, `shift`, `flussonic`, `xc` (Xtream Codes). |
| İkiz kanalın arşivi | Bir kanalın arşivi yoksa ama aynı ada sahip bir kanalın arşivi varsa uygulama o arşivi önerir. |

### Oynatıcı

| Özellik | Ayrıntılar |
|---|---|
| Motorlar | Android: Media3 (ExoPlayer) ve VLC; Media3 bir biçimi oynatamadığında **Otomatik** VLC'ye geçer. Mac, Windows ve Linux: VLC. |
| Parçalar | Ses parçası, altyazılar. Android ve Mac'te çözünürlük seçimi (bkz. [Bilinen sınırlamalar](#bilinen-sınırlamalar)). |
| Tercih edilen ses dili | **Akıştaki gibi** veya 7 dilden biri. Yayında bu dilde bir ses parçası varsa oynatıcı onu seçer. Ses çevrilmez. |
| Görüntü biçimi | Sığdır, Uzat, Yakınlaştır ve kırp, 16:9, 4:3. Biçim her kanal için ayrı saklanır. |
| Kontroller | Duraklatma, geri ve ileri sarma, "Canlı" düğmesi. |
| Ses seviyesi dengeleme | İsteğe bağlı. Ses yüksekliği tüm kanallarda aynı kalır. |
| Durdurma zamanlayıcısı | Belirlenen süre etkinlik olmadığında oynatmayı durdurur (varsayılan olarak açık, 180 dakika). Bir dakika önce "Hâlâ izliyor musunuz?" diye sorar. |

### Görünüm ve diller

| Özellik | Ayrıntılar |
|---|---|
| Ana ekran | Dört düzen: önizlemeli menü, ızgara, karolar, önce video. |
| Paneller | **Yan panel boyutu**: Büyük, Standart veya Küçük. **Panel saydamlığı**: Opak, %25, %50 veya Saydam (varsayılan Opak). |
| Diller | İngilizce, Rusça, Ukraynaca, Almanca, Fransızca, Türkçe ve İspanyolca; dört platformun hepsinde. İlk açılış her zaman İngilizcedir; dili **Ayarlar → Görünüm** bölümünden değiştirin. Çevirilerin bir kısmı bir yapay zekâ modeliyle yapılmıştır ve ana dili konuşanlar tarafından denetlenmemiştir. |
| Renkler | Beş vurgu rengi. |

### Güncellemeler

| Özellik | Ayrıntılar |
|---|---|
| Güncelleme denetimi | **Ayarlar → Güncellemeler**: kurulu sürüm, **Güncellemeleri denetle** düğmesi, denetim sıklığı: **Açılışta**, **Her gün**, **Her hafta** veya **Kapalı**. Varsayılan **Her gün**. |
| Android | Bir pencere yeni sürümü, kısa sürüm notlarını ve dosya boyutunu gösterir. **Güncellemeyi indir** dosyayı Android indirme yöneticisine verir; dosya **Downloads** klasörüne gider. Sonra uygulama dosyayı denetler: boyut, sürümdeki SHA-256, paket adı, sürüm ve imzalama anahtarı. Kurmak için dosyaya siz dokunursunuz; uygulama hiçbir şey kurmaz. Oynatma listeleri, favoriler ve ayarlar korunur. |
| Mac, Windows, Linux | Windows ve Linux: bir pencere **Sürüm sayfasını aç** veya **Daha sonra hatırlat** seçeneklerini sunar. Mac: **Sürüm sayfasını aç** veya **Daha sonra**. Yeni dosyayı kendiniz indirir ve kurarsınız. |

## Kamera penceresi

Kamera penceresi dört platformda da uygulamanın içindedir. Varsayılan olarak **açıktır**. Kapatmak için **Ayarlar → Kameralar** bölümündeki **Güvenlik kamerası** anahtarını kullanın. Kapalıyken oynatıcı çubuğundaki **Kamera** düğmesi gizlenir.

<p align="center">
  <img src="docs/screenshots/etv13-mac-camera.png" alt="Mac'te Episode IPTV: kanalın üzerinde kamera penceresi (test görüntüsü)" width="760">
</p>

| Özellik | Ayrıntılar |
|---|---|
| Kamera penceresi | Oynatıcı çubuğundaki **Kamera** düğmesi, kanalın üzerinde küçük bir pencere açar. Kanal oynatılmaya devam eder. |
| Yer değiştirme | Kamera ile kanalın yerini değiştirin: kamera tam ekrana, kanal küçük pencereye geçer. |
| Pencere düğmeleri | Önceki / sonraki kamera, yer değiştirme, pencere boyutu (üç boyut), pencere konumu (dört köşe), kapat. |
| Cihazlar | **Hikvision** ve **Dahua** kayıt cihazları ve kameraları veya **Özel bağlantı** (`rtsp://…`). |
| Kayıt cihazı adresi | Kayıt cihazının IP adresi veya ana bilgisayar adı, örneğin `192.0.2.10`. RTSP portu ayrı bir alandır (genelde 554). |
| Ana akış / alt akış | Küçük pencere alt akışı kullanır. **Tam ekranda net görüntü** (varsayılan olarak kapalı), kamera tam ekrandayken ana akışı kullanır. |
| Bağlantı | TCP üzerinden RTSP. **Ses yok**: kamera penceresi ses oynatmaz. |
| Giriş | Kendiniz girdiğiniz tek bir kullanıcı adı ve tek bir parola. Bunlar cihazda saklanır ve **şifrelenmez**. |
| Bilgisayardan veya telefondan giriş (yalnızca Android) | **Adresi göster**, box üzerinde yalnızca yerel ağınızda küçük bir web sayfası başlatır. Ağınızın içinde düz HTTP kullanır; kapattığınızda, 20 dakika sonra veya uygulama arka plana geçtiğinde durur. Mac, Windows ve Linux'ta alanları Ayarlar'da yazarsınız. |

## Telefon kumandası

<p align="center"><img src="docs/screenshots/etv14-remote.jpg" alt="Episode IPTV ve telefondaki web kumandası" width="760"></p>

Episode IPTV'yi telefonunuzdaki tarayıcıdan kontrol edin. Uygulama gerekmez. Telefon ve oynatıcı aynı ev ağında olmalıdır (tek modem veya Wi-Fi). Kumanda yalnızca ev ağınızın içinde çalışır: oynatıcı internete hiçbir şey göndermez.

**Oynatıcıda kumanda panelini açın**

- Android TV box, telefon veya tablet, Windows, Linux: yan menünün altındaki telefon düğmesine basın veya **Ayarlar → Telefon kumandası** bölümünü açın. Oynatıcıdaki menüde ayrıca **Kumanda bağla** vardır.
- Mac: ana ekran menüsünde veya oynatıcı menüsünde **Kumanda bağla**'yı seçin ya da **Ayarlar → Telefon kumandası** bölümünü açın.

Panelde bir QR kod, oynatıcının adresi ve bir kod görünür. Kod 5 dakika geçerlidir, sonra yenisi çıkar.

**Telefonu bağlayın**

1. Oynatıcıda kumanda panelini açın.
2. Telefon kamerasını QR koda tutun ve bağlantıyı açın.
3. Kumanda tarayıcıda açılır: Android'de Chrome'da, iPhone'da Safari'de.
4. İsteğe bağlı: ana ekrana bir simge ekleyin. Android'de Chrome: menü **⋮ → Ana ekrana ekle**. iPhone'da Safari: **Paylaş → Ana Ekrana Ekle**.

**Kumanda neler yapar**: oklar ve OK, Geri, Menü, kanal yukarı ve aşağı, kanal numarası, ses düzeyi ve sessiz, duraklatma, 30 sn geri sarma, canlı yayın, kanal listesi, yayın akışı, arşiv, favori, kamera, ayarlar.

**Kapatma**: **Ayarlar → Telefon kumandası → Telefondan kontrol**: **Kapalı**. Tek bir telefonun bağlantısını kesmek için aynı ekrandaki **Bağlı telefonlar** listesini kullanın.

En fazla 8 telefon bağlanabilir. Kumanda **Bağlı değil** gösterirse oynatıcıda kumanda panelini açın ve yeni QR kodu tarayın.

## Kurulum

### Android

1. `Episode-IPTV-cam.apk` dosyasını [son sürümden](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) indirin.
2. Dosyayı bir USB belleğe kopyalayın veya doğrudan cihazda indirin.
3. Dosya yöneticiniz veya tarayıcınız için **bilinmeyen kaynaklardan** kurulumlara izin verin. Android 8 ve üzerinde dosyayı açtığınızda Android bunu ister.
4. Dosyayı bir dosya yöneticisiyle açın ve **Yükle** düğmesine basın.
5. **Google Play Protect**, mağaza dışından kurulan uygulamalar için uyarı gösterebilir. Uyarı bu sürüm sayfasından aldığınız kendi dosyanız için çıkarsa **Daha fazla ayrıntı** düğmesine, sonra **Yine de yükle** düğmesine basın. Play Protect'i kapatmayın.
6. **Episode IPTV** uygulamasını açın. İlk ekranda **Oynatma listesi ekle** seçeneğini seçin: **Dosyadan**, **Bağlantıdan** veya **Telefondan** (QR kodunu tarayın).
7. Bir kanal seçin ve **OK** düğmesine basın. Tam ekran için tekrar **OK** düğmesine basın.

**1.2 sürümünden güncelleme.** Kameralı 1.2 sürümü (`Episode IPTV cam`, paket `dev.tv.app.cam`) yerinde güncellenir: **Ayarlar → Güncellemeler** bölümünü kullanın veya `Episode-IPTV-cam.apk` dosyasını eskisinin üzerine kurun. Verileriniz korunur. Güncellemeden sonra ekrandaki ad "Episode IPTV" olur. Kamerasız uygulama (`dev.tv.app`) ayrı bir uygulamadır: [Dosyaları indirme](#dosyaları-indirme) bölümündeki nota bakın.

**İmzalama.** APK bir debug anahtarıyla imzalanmıştır; bu anahtar önceki sürümlerle aynıdır. Bir uygulama mağazası için değil, kendi cihazınız için yapılmıştır.

Bilgisayarla kurma (ADB):

```
adb connect <box-address>:5555
adb install -r Episode-IPTV-cam.apk
```

### Mac

1. `Episode-IPTV-for-Mac-1.4.0.dmg` dosyasını [son sürümden](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) indirin ve açın.
2. **Episode IPTV** uygulamasını **Applications** klasörüne sürükleyin. Eski "Episode IPTV for Mac" uygulaması varsa bundan sonra silebilirsiniz; ayarlarınız kalır.
3. İlk açılışta macOS, tanımlanmamış bir geliştirici hakkında uyarır. Uygulamaya sağ tıklayıp **Aç** seçeneğini seçin veya **Sistem Ayarları → Gizlilik ve Güvenlik** bölümünü açıp **Yine de Aç** seçeneğini seçin.
4. Oynatma listenizi bir dosyadan veya bir bağlantıdan ekleyin.

Daha fazlası: [`mac/README.tr.md`](mac/README.tr.md).

### Windows

1. `episode-iptv-1.4.0-x64.msi` dosyasını [son sürümden](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) indirin ve açın. VLC kurmanız gerekmez: kurulum dosyasının içindedir.
2. SmartScreen "Windows bilgisayarınızı korudu" iletisini gösterirse **Ek bilgi**, sonra **Yine de çalıştır** seçeneğini seçin.
3. Episode IPTV'yi **Başlat → Episode Lab → Episode IPTV** yoluyla veya masaüstü kısayoluyla açın ve oynatma listenizi ekleyin.

### Linux

1. `episode-iptv_1.4.0-1_amd64.deb` dosyasını [son sürümden](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) indirin.
2. apt ile kurun: `sudo apt install ./episode-iptv_1.4.0-1_amd64.deb`. apt ayrıca libvlc5, vlc-plugin-base ve ffmpeg paketlerini de kurar.
3. Episode IPTV'yi uygulama menüsünden açın ve oynatma listenizi ekleyin.

## Gereksinimler

| Platform | Gereksinimler |
|---|---|
| Android | Android 7.0 veya daha yeni (API 24); uygulama Android 15'i (API 35) hedefler. ARM işlemci: 32 bit (`armeabi-v7a`) veya 64 bit (`arm64-v8a`), ikisi tek APK içinde. x86 cihazlara **kurulmaz**. |
| Mac | macOS 13 Ventura veya daha yeni. Intel veya Apple Silicon. |
| Windows | Windows 10 veya 11, 64 bit (x64). VideoLAN tarafından VLC media player bileşenlerini içerir; lisans LGPL/GPL, kaynak: videolan.org. |
| Linux | x86-64, apt'li Debian tabanlı bir sistem (Ubuntu, Debian). libvlc5, vlc-plugin-base ve ffmpeg paketleri. Yalnızca Ubuntu 26.04 üzerinde denenmiştir. |

## Platform farklılıkları

Dört uygulama ekranları ve işlevlerin çoğunu paylaşır. Farklar şunlardır:

| İşlev | Android | Mac | Windows | Linux |
|---|---|---|---|---|
| Motorlar | Media3 ve VLC | VLC | VLC | VLC |
| Telefondan oynatma listesi (QR kodu) | var | yok | yok | yok |
| Telefondan veya bilgisayardan kamera kurulumu (web sayfası) | var | yok | yok | yok |
| Oynatıcıda çözünürlük seçimi | var | var | yok (bkz. Bilinen sınırlamalar) | yok (bkz. Bilinen sınırlamalar) |
| Donanım / yazılım kod çözme seçimi | var | var | var | yok (yazılım kod çözme) |
| Ses çıkışı (standart / doğrudan alıcıya), TV ekran modu | var | yok | yok | yok |
| Güncelleme | APK'yı indirir; kurulumu siz yaparsınız | sürüm sayfasını açar | sürüm sayfasını açar | sürüm sayfasını açar |
| Kontrol | kumanda, hava faresi, dokunmatik | klavye ve fare, menü çubuğu | klavye ve fare | klavye ve fare |

## Bilinen sınırlamalar

- Son dosyalar: MSI, sistemde VLC bulunmayan bir sanal makinede Windows 10 üzerine kuruldu ve başlatıldı (kurulum dosyasındaki VLC kullanıldı); video aynı koddan yapılmış bir deneme sürümünde denendi. deb kurulmadan başlatıldı; Linux'ta video aynı koddan yapılmış bir deneme sürümünde denendi. DMG demo modunda başlatıldı; APK bir TV kutusunda değil, Android 14 emülatöründe çalıştırıldı.
- Uygulama içinden 1.2 sürümünden güncelleme hiçbir platformda çalıştırılmadı.
- Windows: ses, donanım kod çözme ve Windows ile başlatma denetlenmedi. Windows'ta yalnızca İngilizce arayüz denetlendi.
- Windows ve Linux: çözünürlük seçimi henüz yoktur.
- Linux: yalnızca Ubuntu 26.04 üzerinde denenmiştir.
- Arşiv (catch-up), Mac, Windows ve Linux'ta gerçek kanallarla denetlenmedi.
- Kamera penceresinde ses yoktur.
- Arayüz çevirileri ekranda yalnızca kısmen denetlendi.

## Oynatma listesi mi lazım?

Uygulamanın kendi oynatma listesi yoktur. Ücretsiz deneme süresi sunan bir oynatma listesi sağlayıcısıyla test edildi. Ortak bağlantısı: https://episode-lab.github.io/go/iptv/

## Ekran görüntüleri

Uygulama kendi kanallarını göstermez. Ekran görüntüleri herkese açık test yayınlarını kullanır.

<p align="center">
  <img src="docs/screenshots/etv13-android-player.jpg" alt="Android'de Episode IPTV: bir kanal oynatılıyor" width="760">
</p>
<p align="center">Android: bir kanal oynatılıyor.</p>

| Mac: Ayarlar, Görünüm | Linux (Ubuntu) | Windows 10 |
|---|---|---|
| ![Mac'te Episode IPTV: Ayarlar, Görünüm: dil, ana ekran, panel boyutu ve saydamlığı](docs/screenshots/etv13-mac-settings-language.jpg) | ![Linux'ta (Ubuntu) Episode IPTV: bir kanal oynatılıyor](docs/screenshots/etv13-linux-player.png) | ![Windows 10'da Episode IPTV: bir kanal oynatılıyor](docs/screenshots/etv13-windows-player.jpg) |

Android ayar bölümleri (önceki sürüm):

<p align="center">
  <img src="docs/screenshots/etv-settings.png" alt="Bir Android TV box üzerinde Episode IPTV ayarları: Look, Player, Picture, Sound, Playlists and guide, Timer and start-up, Cameras" width="760">
</p>

Ekran görüntülerindeki demo video: Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Kaynaktan derleme

**Android.** JDK 17 ve Android SDK (platform 35) gerekir.

```
./gradlew test                  # unit tests
./gradlew assembleV1cRelease    # Episode IPTV (Episode-IPTV-cam.apk)
```

APK dosyaları `app/build/outputs/apk/` içinde oluşur. İndirmeden sonra `gradlew` çalıştırılabilir değilse önce `chmod +x gradlew` komutunu çalıştırın. `v1` derlemesi (paket `dev.tv.app`, kamerasız) kodda hâlâ durur ama artık yayımlanmaz.

| Derleme | Paket | Başlatıcıdaki ad |
|---|---|---|
| `v1c` | `dev.tv.app.cam` | Episode IPTV |
| `v1` (yayımlanmaz) | `dev.tv.app` | Episode IPTV |

**Windows ve Linux.** Kod `desktop/` içindedir (Kotlin, Compose Multiplatform, vlcj). JDK 17 gerekir. Hedef sistemde derleyin:

```
cd desktop
./gradlew packageReleaseDeb     # Linux: .deb (needs dpkg-deb)
gradlew.bat packageReleaseMsi   # Windows: .msi
```

**Mac.** Bkz. [`mac/README.tr.md`](mac/README.tr.md).

## Gizlilik

Hesap yok, analiz yok, geliştiricinin sunucusu yok. Uygulama, eklediğiniz oynatma listesi, rehber, logo ve kamera adreslerine ve güncelleme denetimi için `api.github.com` adresine bağlanır. Ayrıntılar: [PRIVACY.tr.md](PRIVACY.tr.md).

## Lisans

[Mozilla Public License 2.0](LICENSE). Bu projenin dosyalarını değiştirirseniz değiştirilen dosyalar MPL 2.0 altında kalır ve telif hakkı bildirimlerini korursunuz. © 2026 Episode Lab.

Üçüncü taraf bileşenler ve lisansları: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) (İngilizce).

> **Çeviri hakkında.** Bu sayfa bir yapay zekâ modeli tarafından çevrilmiştir ve hata içerebilir. Bir hata fark ederseniz epiai.lab [at] gmail.com adresine yazın veya [GitHub'da bir kayıt açın](https://github.com/Episode-lab/Episode-IPTV-Player/issues) ve hatanın yerini belirtin.
>
> Bu çeviri ile İngilizce metin arasında fark olursa İngilizce metin geçerlidir.
