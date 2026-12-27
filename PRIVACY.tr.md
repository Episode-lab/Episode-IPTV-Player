[English](PRIVACY.md) · [Русский](PRIVACY.ru.md) · [Українська](PRIVACY.uk.md) · [Deutsch](PRIVACY.de.md) · [Français](PRIVACY.fr.md) · **Türkçe** · [Español](PRIVACY.es.md)

# Gizlilik

Bu sayfa Android, Mac, Windows ve Linux için Episode IPTV 1.3 hakkındadır.

## Uygulamanın yapmadıkları

- Hesap yok, analiz yok, reklam yok.
- Geliştiricinin bu uygulama için sunucusu yoktur. Uygulama geliştiriciye hiçbir şey göndermez.

## Uygulamanın bağlandığı adresler

- **Kendi adresleriniz.** Uygulama, eklediğiniz oynatma listelerindeki oynatma listesi, TV rehberi, logo ve yayın adreslerine ve girdiğiniz kamera veya kayıt cihazı adreslerine bağlanır. Bu sunucular sağlayıcınıza, size veya diğer üçüncü taraflara aittir. IP adresinizi görürler. Uygulama bir oynatma listesini veya rehberi yüklerken sabit, tarayıcıya benzer bir `User-Agent` başlığı gönderir.
- **Güncelleme denetimi: `api.github.com`.** Uygulama GitHub'dan bu projenin son sürümünü sorar (`/repos/Episode-lab/Episode-IPTV-Player/releases/latest`). İstekte yalnızca iki başlık vardır: uygulama sürümünü içeren `User-Agent` (örneğin `EpisodeIPTV/v1.3` veya `EpisodeIPTVMac/1.3.0`) ve `Accept`. Hiçbir tanımlayıcı içermez. GitHub, her web sunucusu gibi IP adresinizi görür.
  - Sıklık: **Ayarlar → Güncellemeler** bölümünde **Açılışta**, **Her gün**, **Her hafta** veya **Kapalı**. Varsayılan **Her gün**. **Güncellemeleri denetle** düğmesi hemen denetler.
  - Android: **Güncellemeyi indir** düğmesine bastığınızda Android indirme yöneticisi dosyayı `github.com` ve dosya sunucusundan **Downloads** klasörüne kaydeder. Uygulama dosyayı yalnızca denetlemek için okur ve kurmaz.
  - Mac, Windows ve Linux: uygulama sürüm sayfasını tarayıcınızda açar. Hiçbir şey indirmez.

## Yerel web sayfası (yalnızca Android)

**Telefondan** (oynatma listesi ekleme) ve **Bilgisayardan veya telefondan girin** (kamera kurulumu), ilgili ekran açık olduğu sürece cihazda yalnızca yerel ağınızda küçük bir web sayfası başlatır. Sayfa ağınızın içinde düz HTTP kullanır. Adreste rastgele bir kod vardır. Kamera sayfası kayıtlı parolayı asla göstermez.

## Cihazınızda neler saklanır

- Oynatma listeleri, favoriler, son izlenen kanallar ve ayarlar cihazınızda kalır.
- Girdiğiniz kullanıcı adı ve parola dahil kamera ayarları cihazda saklanır ve **şifrelenmez**. Android: uygulamanın özel ayarlarında; bu uygulama için Android yedeklemesi kapalıdır. Mac: uygulama ayarlarında. Windows ve Linux: uygulama veri klasöründeki `camera.properties` dosyasında (Windows: `%APPDATA%\Episode IPTV`; Linux: `~/.local/share/episode-iptv`).
- Kamera penceresi **Ayarlar → Kameralar** bölümünden kapatılabilir (**Güvenlik kamerası** anahtarı).

Sorularınız varsa epiai.lab [at] gmail.com adresine yazın.

> **Çeviri hakkında.** Bu sayfa bir yapay zekâ modeli tarafından çevrilmiştir ve hata içerebilir. Bir hata fark ederseniz epiai.lab [at] gmail.com adresine yazın veya [GitHub'da bir kayıt açın](https://github.com/Episode-lab/Episode-IPTV-Player/issues) ve hatanın yerini belirtin.
>
> Bu çeviri ile İngilizce metin arasında fark olursa İngilizce metin geçerlidir.
