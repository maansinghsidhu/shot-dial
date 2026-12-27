# ShotDial (`shot-dial`)

Timer espresso presisi, kompas ekstraksi 2D, konverter mikron grinder, dan brankas biji kopi yang dirancang dengan estetika Darkroom Studio.

## Sorotan Desain & Arsitektur
- **Arketipe Desain:** Darkroom Studio (permukaan arang kaya `#11100F`, sorotan kertas hangat `#FBF8F3`, terakota `#8C3B1E`, dan hijau hutan `#355E4B`).
- **Tipografi:** Fraunces (Tampilan) + IBM Plex Mono (timer tabular dan angka TDS/EY).
- **Dual Flavors:** Varian 100% open-source `foss` (tanpa pelacak, offline) dan varian `play` dengan login Google opsional dan sinkronisasi Firebase Cloud Firestore.
- **Superpower Android Asli:** Ubin Quick Settings untuk kronograf espresso instan dan widget Glance biji aktif.

## Fitur Free vs Pro
- **Tier Free:** Timer espresso & pour-over 100% offline, kompas ekstraksi 2D, konverter klik grinder ke mikron, dan pelacakan kesegaran usia sangrai.
- **Tier Pro:** Pemindai label kemasan kopi AI (Firebase AI Logic Gemini 2.5), sinkronisasi brankas cloud multi-perangkat, ekspor PDF SOP kafe, dan grafik tren ekstraksi historis.

## Build & Pengujian
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Jaminan Privasi
ShotDial bekerja 100% offline tanpa wajib registrasi akun.
Kebijakan Privasi: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Seluruh hak cipta dilindungi undang-undang.