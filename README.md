# ShotDial (`shot-dial`)

Precision espresso shot timer, 2D extraction compass, grinder micron dial-in converter, and coffee bean vault designed in Darkroom Studio aesthetics.

## Design Highlights & Architecture
- **Design Archetype:** Darkroom Studio (Rich charcoal surfaces `#11100F`, warm paper highlights `#FBF8F3`, terracotta `#8C3B1E` and forest green `#355E4B` accents).
- **Typography:** Fraunces (Display) + IBM Plex Mono (Tabular timers and TDS/EY numbers).
- **Dual Flavors:** Fully open-source `foss` variant (zero trackers, offline first) and `play` variant with optional Google sign-in and Firebase Cloud Firestore sync.
- **Native Android Superpowers:** Quick Settings Tile for instant espresso chronograph and Jetpack Glance active bean widget.

## Free vs Pro Features
- **Free Tier:** 100% offline espresso & pour-over timer, 2D extraction compass, grinder micron click converter, and roast age freshness tracking.
- **Pro Tier:** AI coffee bag label scanner (Firebase AI Logic Gemini 2.5), multi-device bean vault sync, PDF dial-in export, and historical extraction trend charts.

## Build & Test
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Privacy Guarantee
ShotDial works 100% offline with zero forced registration.
Privacy Policy: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. All rights reserved.
