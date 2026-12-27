# ShotDial (`shot-dial`)

Timer espresso di precisione, bussola d'estrazione 2D, convertitore micron per macinino e caveau di chicchi in estetica Darkroom Studio.

## Punti Salienti di Design e Architettura
- **Archetipo di Design:** Darkroom Studio (superfici carbone profondo `#11100F`, riflessi caldi in carta `#FBF8F3`, terracotta `#8C3B1E` e verde bosco `#355E4B`).
- **Tipografia:** Fraunces (Display) + IBM Plex Mono (timer tabulari e valori TDS/EY).
- **Dual Flavors:** Variante `foss` 100% open-source (zero tracker, offline) e variante `play` con login Google opzionale e sincronizzazione Firebase Cloud Firestore.
- **Superpoteri Android Nativi:** Tile Quick Settings per cronografo istantaneo e widget Glance per il chicco attivo.

## Funzionalità Free vs Pro
- **Versione Free:** Timer espresso e pour-over 100% offline, bussola d'estrazione 2D, convertitore clic-micron e tracciamento freschezza.
- **Versione Pro:** Scanner etichette IA (Firebase AI Logic Gemini 2.5), sincronizzazione cloud multi-dispositivo, export PDF SOP e grafici storici EY%.

## Compilazione e Test
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Garanzia di Privacy
ShotDial funziona al 100% offline senza registrazione obbligatoria.
Informativa sulla Privacy: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Tutti i diritti riservati.