# ShotDial (`shot-dial`)

Temporizador de espresso de precisão, bússola de extração 2D, conversor de micras de moedor e cofre de grãos projetados em estética Darkroom Studio.

## Destaques de Design e Arquitetura
- **Arquétipo de Design:** Darkroom Studio (superfícies ricas em carvão `#11100F`, destaques em papel quente `#FBF8F3`, terracota `#8C3B1E` e verde floresta `#355E4B`).
- **Tipografia:** Fraunces (Display) + IBM Plex Mono (cronômetros tabulares e números TDS/EY).
- **Dual Flavors:** Variante 100% open-source `foss` (sem rastreadores, offline) e variante `play` com login opcional do Google e sincronização com Firebase Cloud Firestore.
- **Superpoderes Android Nativos:** Tile de Configurações Rápidas para cronógrafo instantâneo e widget Glance de grão ativo.

## Recursos Free vs Pro
- **Versão Free:** Timer de espresso e pour-over 100% offline, bússola de extração 2D, conversor de cliques em micras e rastreamento de frescor por idade da torra.
- **Versão Pro:** Scanner de rótulos por IA (Firebase AI Logic Gemini 2.5), sincronização de cofre em nuvem multi-dispositivo, exportação de PDF SOP para cafeterias e gráficos históricos de extração.

## Compilação e Testes
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Garantia de Privacidade
O ShotDial funciona 100% offline sem cadastros obrigatórios.
Política de Privacidade: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Todos os direitos reservados.