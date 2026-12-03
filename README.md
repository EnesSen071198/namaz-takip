# Salahly: Namaz Vakitleri ve Takip (Android)

<img src="docs/logo.png" width="128" alt="Salahly logosu">

Tamamen ücretsiz, reklamsız, hesap gerektirmeyen namaz vakti ve takip uygulaması.

## Özellikler (MVP)
- **Şehir / ilçe seçimi:** listeden elle veya GPS ile otomatik (Google Play Services gerekmez)
- **Diyanet vakitleri:** 30 gün önceden indirilir, internet yokken de çalışır (Room veritabanı)
- **Geri sayım:** sıradaki vakte kalan süre (saat:dakika:saniye)
- **Bildirimler:** her vakit için ayrı "vakit girince" ve "X dk kala" (5–60 dk) ayarı
  - Güneş için "sabah namazının çıkmasına X dk kala" hatırlatması
  - Vakit bildiriminde **Kıldım ✓** butonu
- **Widget'lar:** küçük (sıradaki vakit + canlı geri sayım), geniş (6 vakit + geri sayım)
- **Kıldım takibi:** ana ekranda her vakit için işaret, günlük 5/5 özeti

## Kurulum (telefona)
1. GitHub'da **Releases → latest** sayfasından `Salahly.apk` dosyasını telefona indirin.
2. "Bilinmeyen kaynaklardan yükleme" izni verin ve kurun.
3. İlk açılışta konum seçin, bildirim ve "tam zamanlı alarm" izinlerini verin.

Her `main` push'unda GitHub Actions yeni APK derler. Sabit debug anahtarı (`app/debug.keystore`)
kullanıldığı için yeni sürüm eskisinin üzerine güncelleme olarak kurulur. Play Store'a yüklemeden önce
gerçek bir release anahtarı oluşturulmalıdır.

## Teknik yapı
| Katman | Teknoloji |
|---|---|
| Arayüz | Jetpack Compose (Material 3) |
| Veri | Room (vakit önbelleği + kıldım kayıtları), DataStore (ayarlar) |
| Arka plan | AlarmManager exact alarm (bildirim), WorkManager (12 saatte bir önbellek tazeleme) |
| Widget | RemoteViews + Chronometer geri sayım (saniyelik güncelleme gerekmez, pil dostu) |
| Veri kaynağı | `ezanvakti.emushaf.net` (Diyanet vakitlerini yayınlayan ücretsiz servis) |

## Sonraki adımlar
- Kaza namazı sayacı, seri (streak) ve haftalık/aylık istatistik
- Kıble pusulası, Ramazan modu (imsak/iftar sayacı)
- Ezan sesi seçimi, karanlık tema ince ayarı
