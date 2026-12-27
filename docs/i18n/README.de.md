# ShotDial (`shot-dial`)

Präzisions-Espresso-Timer, 2D-Extraktionskompass, Mühlen-Mikron-Konverter und Bohnentresor in Darkroom-Studio-Ästhetik.

## Design- & Architektur-Highlights
- **Design-Archetyp:** Darkroom Studio (dunkle Kohle-Oberflächen `#11100F`, warme Papier-Highlights `#FBF8F3`, Terrakotta `#8C3B1E` und Waldgrün `#355E4B`).
- **Typografie:** Fraunces (Display) + IBM Plex Mono (tabellarische Timer und TDS/EY-Werte).
- **Dual Flavors:** 100% Open-Source `foss`-Variante (keine Tracker, offline) und `play`-Variante mit optionalem Google-Login und Firebase Cloud Firestore-Sync.
- **Native Android-Superkräfte:** Schnelleinstellungskachel für den Espresso-Chronographen und Glance-Widget für aktive Bohnen.

## Free vs. Pro Funktionen
- **Free-Stufe:** 100% Offline-Espresso- & Pour-Over-Timer, 2D-Extraktionskompass, Mühlen-Mikron-Konverter und Frischeverfolgung.
- **Pro-Stufe:** KI-Kaffeebeutel-Scanner (Firebase AI Logic Gemini 2.5), Multi-Device-Cloud-Tresor-Sync, Cafe-SOP-PDF-Export und historische EY%-Trenddiagramme.

## Kompilierung & Tests
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Datenschutzgarantie
ShotDial arbeitet zu 100% offline ohne Zwangsanmeldung.
Datenschutzrichtlinie: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Alle Rechte vorbehalten.