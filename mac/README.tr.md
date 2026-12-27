[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · **Türkçe** · [Español](README.es.md)

# Episode IPTV: Mac için IPTV oynatıcı

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](../LICENSE)
![Platform: macOS](https://img.shields.io/badge/Platform-macOS_13%2B-lightgrey)
![CPU: Intel and Apple Silicon](https://img.shields.io/badge/CPU-Intel_%7C_Apple_Silicon-blue)
![Engine: VLCKit](https://img.shields.io/badge/Engine-VLCKit_(LGPL_2.1)-orange)
![Version: 1.4.0](https://img.shields.io/badge/Version-1.4.0-orange)

**Episode IPTV, macOS için ücretsiz bir IPTV oynatıcıdır.** Kendiniz eklediğiniz M3U oynatma listelerini oynatır. Uygulamada **hiç kanal ve hiç oynatma listesi yoktur**. Aynı uygulama Android, Windows ve Linux'ta da çalışır: bkz. [ana README](../README.tr.md). macOS 13 Ventura veya daha yeni sürümü olan Intel Mac'lerde ve Apple Silicon Mac'lerde çalışır. macOS 12 ve daha eski sürümler desteklenmez.

[Android, Windows ve Linux için Episode IPTV](../README.tr.md) · [Episode Lab](https://episode-lab.github.io) projesinin bir parçası

> **Sorumluluk reddi.** Bu bir deneydir; bilgi amacıyla ve kişisel, ticari olmayan kullanım için yayımlanmıştır. Olduğu gibi, garanti olmadan sunulur. Oynattığınız içerikten ve sağlayıcınızın ile ülkenizin kurallarına uymaktan tamamen siz sorumlusunuz. [DISCLAIMER.tr.md](../DISCLAIMER.tr.md) dosyasını okuyun. Gizlilik: [PRIVACY.tr.md](../PRIVACY.tr.md).

![Mac'te Episode IPTV: bir kanal oynatılıyor, kontrol çubuğu açık](../docs/screenshots/etv13-mac-player.jpg)

## Özellikler

| Özellik | Ayrıntılar |
|---|---|
| Görünüm | Android uygulamasıyla aynı ekranlar: dört ana ekran düzeni (önizlemeli menü, ızgara, karolar, önce video), beş vurgu rengi, koyu tema. **Yan panel boyutu** (Büyük, Standart, Küçük) ve **Panel saydamlığı** (Opak, %25, %50, Saydam). Pencere yeniden boyutlandırılır ve tam ekrana geçer. |
| Oynatma listeleri | Birden çok oynatma listesi: M3U / M3U8 dosyası, normal veya kısa bağlantı, Google Drive, Dropbox ve GitHub dosya bağlantıları. Eklemek için bir dosyayı pencerenin üzerine bırakın. 18+ içerikli gruplar gizlenebilir. |
| Kanallar | Gruplar, favoriler, son izlenen kanallar, kanala veya programa göre arama, kanal numaraları (rakamları yazın), önceki kanala dönüş. |
| TV rehberi | Oynatma listesinden veya kendi bağlantınızdan XMLTV, listede program ilerlemesi, 7 gün geriye ve 3 gün ileriye gün görünümü. |
| Arşiv | Arşivi olan kanallar için catch-up: geçmiş bir programı izleyin, mevcut programı baştan başlatın, canlı yayını duraklatıp sonra devam edin. 1.3 sürümünde gerçek kanallarla denetlenmedi. |
| Oynatıcı | Sarma çubuğu olan kontrol çubuğu, çözünürlük, görüntü biçimi (her kanal için saklanır), ses ve altyazı parçaları, arabellek boyutu, ses seviyesi dengeleme, yazılım kod çözme, etkinlik olmadığında durdurma. |
| Kamera penceresi | Bir IP kamera (Hikvision, Dahua veya kendi `rtsp://` bağlantınız) kanalın üzerinde küçük bir pencerede; yerlerini değiştirebilirsiniz. Ses yok. Varsayılan olarak açıktır; Ayarlar'daki **Güvenlik kamerası** anahtarıyla kapatın. Kullanıcı adı ve parola uygulama ayarlarında saklanır, **şifrelenmez**. |
| Telefon kumandası | Oynatıcıyı aynı ev ağındaki telefonunuzun tarayıcısından kontrol edin. Uygulama kurmanız gerekmez. Ana ekran menüsünde veya oynatıcı menüsünde **Kumanda bağla**'yı seçin ya da **Ayarlar → Telefon kumandası** bölümünü açın. Bkz. [Telefon kumandası](#telefon-kumandası). |
| Diller | İngilizce, Rusça, Ukraynaca, Almanca, Fransızca, Türkçe ve İspanyolca. İlk açılış İngilizcedir; dili Ayarlar'dan değiştirin. **Tercih edilen ses dili**: akıştaki gibi veya 7 dilden biri. Bazı çeviriler bir yapay zekâ modeliyle yapılmıştır. |
| Güncellemeler | Uygulama menüsünde ve Ayarlar'da **Güncellemeleri denetle…**. Denetim sıklığı: Açılışta, Her gün, Her hafta veya Kapalı (varsayılan Her gün). Daha yeni bir sürüm olduğunda sorar: **Sürüm sayfasını aç** veya **Daha sonra**. Kendi başına hiçbir şey indirmez veya kurmaz. |
| Gizlilik | Hesap yok, analiz yok. Uygulama, eklediğiniz adreslere ve güncelleme denetimi için `api.github.com` adresine bağlanır. Denetim yalnızca uygulama sürümünü içeren `User-Agent` başlığını ve bir `Accept` başlığını gönderir. |

![Mac'te Episode IPTV: kanalın üzerinde kamera penceresi (test görüntüsü)](../docs/screenshots/etv13-mac-camera.png)

## Kurulum

1. [Son sürümü](https://github.com/Episode-lab/Episode-IPTV-Player/releases/latest) açın ve `Episode-IPTV-for-Mac-1.4.0.dmg` dosyasını indirin.
2. dmg dosyasına çift tıklayın. Bir pencere açılır.
3. `Episode IPTV` uygulamasını o penceredeki `Applications` klasörüne sürükleyin. Önceki bir sürümdeki oynatma listeleriniz, favorileriniz ve ayarlarınız kalır, çünkü uygulama tanımlayıcısı değişmedi. Eski "Episode IPTV for Mac" uygulaması varsa (sürüm 1.2 ve öncesi), bundan sonra silebilirsiniz.
4. **Yalnızca ilk açılışta:** uygulama kod imzalı değildir ve macOS tanımlanmamış bir geliştirici hakkında uyarır. Uygulamaya sağ tıklayın, **Aç** seçeneğini seçin, sonra tekrar **Aç** düğmesine tıklayın. Veya **Sistem Ayarları → Gizlilik ve Güvenlik** bölümünü açın ve **Yine de Aç** seçeneğini seçin.
5. macOS uygulamanın hasarlı olduğunu söylerse Terminal'i açın ve şunu çalıştırın: `xattr -dr com.apple.quarantine "/Applications/Episode IPTV.app"`
6. **Bağlantıdan** düğmesine tıklayın ve sağlayıcınızın oynatma listesi bağlantısını yapıştırın. Veya **Dosyadan** düğmesine tıklayın.

![Mac'te Episode IPTV: Ayarlar, Görünüm: dil, ana ekran, panel boyutu ve saydamlığı](../docs/screenshots/etv13-mac-settings-language.jpg)

Ekran görüntülerindeki demo video: Big Buck Bunny, © Blender Foundation (peach.blender.org), CC BY 3.0.

## Telefon kumandası

Episode IPTV'yi telefonunuzdaki tarayıcıdan kontrol edin. Uygulama gerekmez. Telefon ve Mac aynı ev ağında olmalıdır (tek modem veya Wi-Fi). Kumanda yalnızca ev ağınızın içinde çalışır: oynatıcı internete hiçbir şey göndermez.

1. Ana ekran menüsünde veya oynatıcı menüsünde **Kumanda bağla**'yı seçin ya da **Ayarlar → Telefon kumandası** bölümünü açın. Panelde bir QR kod, oynatıcının adresi ve bir kod görünür. Kod 5 dakika geçerlidir.
2. Telefon kamerasını QR koda tutun ve bağlantıyı açın.
3. Kumanda tarayıcıda açılır: Android'de Chrome'da, iPhone'da Safari'de.
4. Kumandayı kapatmak için **Ayarlar → Telefon kumandası** bölümünü açın ve **Telefondan kontrol** seçeneğini **Kapalı** yapın.

En fazla 8 telefon bağlanabilir. Tek bir telefonun bağlantısını kesmek için aynı bölümdeki **Bağlı telefonlar** listesini kullanın.

## Tuşlar

| Tuş | İşlem |
|---|---|
| ↑ / ↓ | Oynatıcı: sonraki / önceki kanal. Ana ekran: listede gezinme |
| ← / → | Oynatıcı: geri / ileri sarma. Ana ekran: önceki / sonraki grup |
| Return | Oynatıcı: kontrol çubuğunu göster. Ana ekran: kanalı oynat |
| Rakamlar | O numaralı kanala git |
| Backspace veya tek bir 0 | Önceki kanal |
| Boşluk | Duraklat / sürdür |
| F veya çift tıklama | Tam ekran |
| M | Sesi kapat |
| ⌥↑ / ⌥↓ veya + / − | Ses düzeyi |
| L | Kanal listesi |
| G | TV rehberi |
| Esc | Geri |
| ⌘D | Favorilere ekle |
| ⌘F | Ara |
| ⌘1 … ⌘4 | Ana ekran düzeni |
| ⌘, | Ayarlar |

Tüm komutlar menü çubuğunda da vardır: **Dosya**, **Görünüm** ve **Kanal**.

## Gereksinimler

macOS 13 Ventura veya daha yeni. Intel ve Apple Silicon (evrensel sürüm).

## Kaynaktan derleme

1. Xcode Command Line Tools kurun: `xcode-select --install`.
2. VLCKit'i (VideoLAN) indirin ve `VLCKit.framework` klasörünü `mac/Vendor/` içine koyun. Dosya bu depo için çok büyüktür.
3. `mac` klasörünün içinde `bash build.sh` komutunu çalıştırın. Uygulama `build/` içinde oluşur.

`TEST=1 bash build.sh`, kendi adı, tanımlayıcısı, ayarları ve veri klasörü olan bir test derlemesi üretir. Ayrı bir veri klasörüyle çalıştırmak için `IPTV_DEMO=1` ayarlayın (ekran görüntüleri için yararlıdır). Demo modunda `IPTV_SILENT=1` sesi kapatır ve uygulama, `local.iptvplayer.demo.command` dağıtılmış bildirimi üzerinden komut kabul eder, örneğin `go settings` veya `shot 01-home`. Görüntüler `IPTV_SHOT_DIR` içindeki klasöre gider. Pencere görüntüsü videoyu içermez: `frame` komutu mevcut video karesini kaydeder.

## Lisans

[MPL-2.0](../LICENSE). Oynatma motoru VLCKit, LGPL 2.1 ile lisanslıdır; metin `Vendor/VLCKit-LICENSE.txt` dosyasında ve uygulamanın içindedir.

> **Çeviri hakkında.** Bu sayfa bir yapay zekâ modeli tarafından çevrilmiştir ve hata içerebilir. Bir hata fark ederseniz epiai.lab [at] gmail.com adresine yazın veya [GitHub'da bir kayıt açın](https://github.com/Episode-lab/Episode-IPTV-Player/issues) ve hatanın yerini belirtin.
>
> Bu çeviri ile İngilizce metin arasında fark olursa İngilizce metin geçerlidir.
