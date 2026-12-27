# ShotDial Gizlilik Politikası

**Yürürlük Tarihi:** Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, UK  
**İletişim E-postası:** maanindersinghsidhu@gmail.com  
**Telefon:** +447821354276

## 1. Çevrimdışı Öncelikli ve Yerel Veri Depolama
ShotDial, çevrimdışı öncelikli mimariyle kurulmuştur. Kahve çekirdeği kasanız, ekstraksiyon kayıtlarınız, TDS/EY hesaplamalarınız, öğütücü bıçak kalibrasyonlarınız ve tercihleriniz Android Room and DataStore kullanılarak cihazınızda yerel olarak saklanır. Temel özellikler hesap veya internet bağlantısı gerektirmez.

## 2. İsteğe Bağlı Bulut Senkronizasyonu ve Google Kimlik Doğrulama
Stüdyo Tercihlerinde (`OPTIONAL CLOUD VAULT SYNC`) Google ile oturum açmayı açıkça seçerseniz, ShotDial Google Credential Manager ve izole edilmiş Firebase Identity Platform (`shot-dial-8qdbo`) kullanarak kimlik doğrular. Yalnızca çekirdek profilleriniz, öğütme kalibrasyonlarınız ve shot günlükleriniz Cloud Firestore (`shot-dial`) üzerindeki özel kullanıcı belgenizle senkronize edilir. İstediğiniz zaman oturumu kapatabilir ve ShotDial'ı %100 yerel olarak kullanmaya devam edebilirsiniz.

## 3. Yapay Zeka Kahve Paketi Tarayıcısı
Pro kilit açma altında **Paket Fotoğrafını Tara** seçeneğine dokunduğunuzda, seçilen görüntü kavurucu, menşe, süreç, kavurma tarihi ve tadım notlarını çıkarmak amacıyla güvenli bir şekilde Firebase AI Logic'e (Gemini 2.5 Flash) iletilir. Arka planda sürekli kamera erişimi veya veri toplama gerçekleşmez.

## 4. Ödemeler ve Google Play Billing
Abonelikler ve ömür boyu Pro kilit açmaları yalnızca Google Play Billing aracılığıyla işlenir. Northfield Software LTD ödeme kartı bilgilerini toplamaz veya saklamaz.

## 5. Dışa Aktarımlar ve Kullanıcı Kontrolü
Shot günlüklerinizi ve çekirdek kasanızı istendiğinde CSV, JSON yedekleme, Markdown reçete kartları veya PDF SOP sayfaları olarak dışa aktarabilir ya da uygulama içinde tekil öğeleri silebilirsiniz.

## 6. İletişim
Gizlilik sorguları veya veri silme talepleri için **maanindersinghsidhu@gmail.com** adresine ulaşın.