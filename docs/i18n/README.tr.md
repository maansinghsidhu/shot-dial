# ShotDial (`shot-dial`)

Darkroom Studio estetiğiyle tasarlanmış hassas espresso shot zamanlayıcısı, 2D ekstraksiyon pusulası, öğütücü mikron dönüştürücüsü ve çekirdek kasası.

## Tasarım ve Mimari Öne Çıkanlar
- **Tasarım Arketipi:** Darkroom Studio (zengin kömür yüzeyler `#11100F`, sıcak kağıt vurguları `#FBF8F3`, pişmiş toprak `#8C3B1E` ve orman yeşili `#355E4B`).
- **Tipografi:** Fraunces (Görüntü) + IBM Plex Mono (tablo zamanlayıcıları ve TDS/EY sayıları).
- **Çift Sürüm (Dual Flavors):** %100 açık kaynaklı `foss` varyantı (izleyici yok, çevrimdışı) ve isteğe bağlı Google oturum açma ile Firebase Cloud Firestore senkronizasyonuna sahip `play` varyantı.
- **Yerel Android Süper Güçleri:** Anında espresso kronometresi için Hızlı Ayarlar kutucuğu ve aktif çekirdek Glance widget'ı.

## Free vs Pro Özellikleri
- **Free Sürüm:** %100 çevrimdışı espresso ve pour-over zamanlayıcısı, 2D ekstraksiyon pusulası, öğütücü tıklama mikron dönüştürücüsü ve kavurma yaşı tazelik takibi.
- **Pro Sürüm:** Yapay zeka kahve paketi tarayıcısı (Firebase AI Logic Gemini 2.5), çoklu cihaz bulut kasa senkronizasyonu, kafe SOP PDF dışa aktarımı ve geçmiş ekstraksiyon trend grafikleri.

## Derleme ve Test
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Gizlilik Garantisi
ShotDial, zorunlu kayıt olmaksızın %100 çevrimdışı çalışır.
Gizlilik Politikası: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Tüm hakları saklıdır.