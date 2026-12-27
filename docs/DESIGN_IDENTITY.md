# ShotDial — Design Identity Specification (`docs/DESIGN_IDENTITY.md`)

## 1. Visual Archetype & Brand Mood
- **Archetype:** **Darkroom Studio**
- **Mood:** Precision specialty coffee laboratory & analog chronograph. Tactile darkroom carbon surfaces paired with warm copper crema, botanical sage extraction accents, and warm oat parchment in daylight mode. Zero clutter, zero purple/generic Material defaults, zero sign-up walls.
- **UX Navigation Paradigm:** **Circular Dial & Telemetry HUD** — a focused heads-up workstation anchored by an always-visible active-bean + grinder telemetry bar and a radial-inspired 4-station HUD selector (`Timer`, `Compass`, `Grinder`, `Vault`).

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
Material You Dynamic Color (`dynamicLightColorScheme` / `dynamicDarkColorScheme`) is exposed as an **optional toggle** in Settings (`useDynamicColor`, default `false`) so ShotDial's Darkroom Studio palette defines first impression and store screenshots.

### Light Theme — Warm Oat Lab (`#FBF8F3`)
| Token | Hex | Contrast Check |
| --- | --- | --- |
| `background` / `surface` | `#FBF8F3` | Base daylight surface |
| `surfaceContainerLow` | `#F2ECE2` | Card resting surface |
| `surfaceContainer` | `#EAE1D3` | HUD dock & dial bezel |
| `surfaceContainerHigh` | `#E1D6C5` | Active pill / elevated card |
| `onBackground` / `onSurface` | `#1A1714` | `16.4:1` vs `#FBF8F3` |
| `onSurfaceVariant` | `#4E4740` | `8.1:1` vs `#FBF8F3`, `7.1:1` vs `#F2ECE2` |
| `primary` | `#8C3B1E` | `7.1:1` vs `#FFFFFF` |
| `onPrimary` | `#FFFFFF` | Primary CTA ink |
| `primaryContainer` | `#FADCD1` | `onPrimaryContainer`: `#381104` (`12.1:1`) |
| `secondary` | `#355E4B` | `7.3:1` vs `#FFFFFF` |
| `onSecondary` | `#FFFFFF` | Secondary CTA ink |
| `secondaryContainer` | `#D2E8DC` | `onSecondaryContainer`: `#0E2B1E` (`11.8:1`) |
| `tertiary` | `#735100` | `6.6:1` vs `#FFFFFF` |
| `onTertiary` | `#FFFFFF` | Brass/degas highlight ink |
| `error` | `#B3261E` | `onError`: `#FFFFFF` (`5.9:1`) |
| `outline` / `outlineVariant` | `#756B60` / `#CFC5B7` | Hairline studio dividers |

### Dark Theme — Darkroom Studio (`#11100F`)
| Token | Hex | Contrast Check |
| --- | --- | --- |
| `background` / `surface` | `#11100F` | OLED-deep darkroom surface |
| `surfaceContainerLow` | `#1A1816` | Card resting surface |
| `surfaceContainer` | `#23201D` | HUD dock & dial bezel |
| `surfaceContainerHigh` | `#2D2925` | Active pill / elevated card |
| `onBackground` / `onSurface` | `#F5EFE6` | `16.2:1` vs `#11100F` |
| `onSurfaceVariant` | `#C7BDB0` | `9.4:1` vs `#11100F`, `7.6:1` vs `#23201D` |
| `primary` | `#E89272` | `7.8:1` vs `#11100F` |
| `onPrimary` | `#2F0E03` | `7.3:1` vs `#E89272` |
| `primaryContainer` | `#6F2B13` | `onPrimaryContainer`: `#FFDBD0` (`9.2:1`) |
| `secondary` | `#82C2A3` | `8.9:1` vs `#11100F` |
| `onSecondary` | `#072619` | `8.6:1` vs `#82C2A3` |
| `secondaryContainer` | `#1E4634` | `onSecondaryContainer`: `#C7F0DB` (`9.5:1`) |
| `tertiary` | `#E6BE68` | `onTertiary`: `#291D00` (`9.1:1`) |
| `error` | `#F2B8B5` | `onError`: `#601410` (`7.3:1`) |
| `outline` / `outlineVariant` | `#93897C` / `#46403A` | Subtle instrument hairlines |

## 3. Typography Pairing & Tabular Numerals
- **Display & Roast Titles:** `Fraunces` (bundled under `res/font/` — editorial serif presence for bean origins, roasters, and brew headers).
- **Telemetry, Shot Timers & Ratios:** `IBM Plex Mono` (bundled under `res/font/` with `fontFeatureSettings = "tnum"` applied across every timer, EY%, TDS%, dose/yield weight, micron delta, and price).
- **Scaling & `150%` `fontScale` Resilience:** All HUD pills, chips, buttons, and telemetry cards use `Modifier.defaultMinSize(minHeight = 48.dp)`, flexible wrapping (`FlowRow` / `weight` with `maxLines` + `TextOverflow.Ellipsis`), and scrollable containers so zero text clips or overlaps at `1.5x` system font scaling on 360dp narrow phones.

## 4. Signature Interactive Compose `Canvas` Controls & Haptics
1. **Concentric Spring-Haptic Shot Timer Arc (`ShotTimerDialCanvas`):**
   - Multi-ring darkroom chronograph rendered in Compose `Canvas` with sweep-gradient active progress arc, radial tick marks, animated `spring(dampingRatio = 0.65f, stiffness = 320f)` phase ring, and dynamic flow-stage markers (`Pre-Infusion`, `Ramp`, `First Drop`, `Pull` for Espresso; `Bloom`, `Pulse 1`, `Pulse 2`, `Drawdown` for Pour-Over).
   - Triggers `HapticFeedbackType.LongPress` / `TextHandleMove` at bloom/pre-infusion transitions and stage marks.
2. **Pinch/Tap 2D Extraction Compass (`ExtractionCompassCanvas`):**
   - Interactive 2D Cartesian compass (`X = Sour <-> Bitter`, `Y = Weak <-> Strong`) supporting pinch-to-zoom, pan, and direct tap placement of tasting coordinates.
   - Highlights the Barista Hustle sweet-spot bullseye, plots recent historical shots for the active bean, and draws a live correction vector from the tapped/calculated shot toward the ideal extraction zone.

## 5. Native Android Superpowers
1. **Quick Settings Tile (`ShotTimerTileService`):** Launches `MainActivity` directly into an armed/running Instant Espresso Shot Timer from anywhere in Android.
2. **Jetpack Glance Home Screen Widget (`ActiveBeanGlanceWidget`):** Displays the active coffee bean name, days post-roast freshness, active grinder, and current click + micron setting with instant deep-link into ShotDial.
3. **App Shortcuts (`shortcuts.xml`):** Long-press launcher shortcuts for **Instant Shot Timer** and **2D Extraction Compass**.

## 6. Accessibility & Testing Guarantees
- Minimum `48.dp` touch targets on all interactive HUD buttons, dial tabs, and steppers.
- Explicit `contentDescription` on all icons and custom canvases (including spoken state summaries for the timer ring and compass coordinates).
- Edge-to-edge (`enableEdgeToEdge()`) with explicit `WindowInsets.safeDrawing` / `navigationBarsPadding()` / `imePadding()`.
- Root Compose container applies `Modifier.semantics { testTagsAsResourceId = true }` and deterministic `Modifier.testTag(...)` hooks across every screen and control.
