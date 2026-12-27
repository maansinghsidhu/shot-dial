# ShotDial (`shot-dial`)

Minuteur d'espresso de précision, boussole d'extraction 2D, convertisseur de microns et coffre à grains conçus dans l'esthétique Darkroom Studio.

## Points Clés du Design et de l'Architecture
- **Archétype de Design :** Darkroom Studio (surfaces charbon riches `#11100F`, reflets papier chaud `#FBF8F3`, terracotta `#8C3B1E` et accents vert forêt `#355E4B`).
- **Typographie :** Fraunces (Display) + IBM Plex Mono (compteurs tabulaires et chiffres TDS/EY).
- **Dual Flavors :** Variante 100% open-source `foss` (sans traqueurs, hors-ligne) et variante `play` avec connexion Google optionnelle et synchronisation Firebase Cloud Firestore.
- **Superpouvoirs Android Natifs :** Tuile de paramètres rapides pour chronographe instantané et widget Glance du grain actif.

## Fonctionnalités Free vs Pro
- **Version Free :** Minuteur espresso et pour-over 100% hors-ligne, boussole d'extraction 2D, convertisseur de clics en microns et suivi de la fraîcheur.
- **Version Pro :** Scanner de paquets par IA (Firebase AI Logic Gemini 2.5), synchro Cloud multi-appareil, export PDF SOP pour cafés et graphiques de tendance historiques.

## Compilation et Tests
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Garantie de Confidentialité
ShotDial fonctionne 100% hors-ligne sans inscription obligatoire.
Politique de Confidentialité : https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Tous droits réservés.