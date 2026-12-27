# ShotDial (`shot-dial`)

Temporizador de espresso de precisión, brújula de extracción 2D, conversor de micras de molinillo y bóveda de granos de café diseñados con estética de estudio Darkroom.

## Aspectos Destacados de Diseño y Arquitectura
- **Arquetipo de Diseño:** Darkroom Studio (superficies ricas en carbón `#11100F`, reflejos de papel cálido `#FBF8F3`, terracota `#8C3B1E` y acentos verde bosque `#355E4B`).
- **Tipografía:** Fraunces (Display) + IBM Plex Mono (temporizadores tabulares y números TDS/EY).
- **Dual Flavors:** Variante `foss` 100% de código abierto (sin rastreadores, offline) y variante `play` con inicio de sesión de Google opcional y sincronización con Firebase Cloud Firestore.
- **Superpoderes Android Nativos:** Tile de Configuración Rápida para cronógrafo de espresso instantáneo y widget Glance de grano activo.

## Funciones Free vs Pro
- **Versión Free:** Temporizador de espresso y pour-over 100% offline, brújula de extracción 2D, conversor de clics de molinillo a micras y seguimiento de frescura por edad de tueste.
- **Versión Pro:** Escáner de etiquetas de bolsas de café por IA (Firebase AI Logic Gemini 2.5), sincronización de bóveda en la nube multidispositivo, exportación de PDF SOP para cafeterías y gráficos históricos de tendencia de extracción.

## Compilación y Pruebas
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Garantía de Privacidad
ShotDial funciona 100% offline sin registro obligatorio.
Política de Privacidad: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Todos los derechos reservados.