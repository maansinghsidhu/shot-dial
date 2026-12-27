# ShotDial (`shot-dial`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #26 of 150 (Wave 1 · Position #26/30)
- **Package ID:** `com.northfield.shotdial`
- **Google Play Title (`<= 30` chars):** `ShotDial: Espresso & Pour-Over`
- **Cluster & Pillar:** `C3` — Specialty Beverage, Fermentation, Pizza, BBQ & Precision Culinary Labs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `shot-dial-8qdbo`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `shot-dial`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Barista shot timer, grinder micron dial-in map & extraction compass
- **Competitor Gap Verified:** Filtru draws heavy Play Store backlash for locking core espresso dialing tools and brew logs behind a subscription and neglecting Android parity, while open-source Beanconqueror is praised for utility yet criticized for an intimidating, cluttered UI. Specialty baristas want a streamlined, tactile shot timer, extraction compass, and grinder click mapper that works offline immediately.
- **Primary ASO Keyword:** `espresso timer dial in`
- **Secondary ASO Keywords:** `coffee extraction yield calculator`, `pour over brew timer`, `grinder micron chart`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Circular Dial & Telemetry HUD**
- **Design Archetype:** Darkroom Studio
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FBF8F3` · Dark Surface: `#11100F`
  - Primary Accent: `#8C3B1E` · Secondary Accent: `#355E4B`
- **Typography Pairing:** Fraunces (Display/Roast Titles) + IBM Plex Mono (Tabular Shot Timers & TDS) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Concentric spring-haptic shot timer arc with flow-stage markers paired with a pinch/tap 2D Extraction Compass canvas
- **Native Android Superpower:** Quick Settings Tile to launch instant Espresso Shot Timer and Jetpack Glance active-bean dial-in widget showing current grind setting
- **Permissions Policy:** `android.permission.POST_NOTIFICATIONS`

## 3. Core Pure-Kotlin Domain Engine
Real-time espresso & pour-over multi-stage timer (pre-infusion, ramp, first-drop, total pull, bloom/pour intervals); Extraction Yield EY = (TDS% * BeverageWeight) / DoseWeight and Brew Ratio solver; Barista Hustle Espresso & Pour-Over Compass 2D coordinate mapper (Sour/Bitter vs Weak/Strong); grinder micron-per-click step converter across popular burrs (Comandante, 1Zpresso, Niche, DF64) with roast-age degassing curve.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline zero-ad espresso & pour-over shot timer with bloom/pre-infusion haptic cues and EY/TDS calculator
- Interactive 2D Extraction Compass showing exact taste-adjustment direction (finer/coarser/dose/yield)
- Offline grinder click-to-micron converter and single-bag roast-age freshness tracker
- CSV/Markdown shot dial-in card export for sharing recipes

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`shotdial_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`shotdial_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`shotdial_pro_lifetime`): `$49.99`
- **Pro Features:**
- AI coffee-bag label OCR & origin/roast-curve importer via Firebase AI Logic (gemini-2.5-flash)
- Multi-device bean vault & grinder calibration sync via Firebase Auth and Cloud Firestore
- Shareable cafe-grade PDF dial-in SOP sheet for baristas and roasters
- Unlimited bean archive, multi-grinder comparison matrix, and historical extraction-yield trend charts
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Photo Picker coffee-bag label scanner using gemini-2.5-flash structured output to extract roaster, origin, process, roast date, altitude, and tasting notes plus a starting grind-micron recommendation.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`coffee_beans`, `grinder_profiles`, `extraction_shots`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-espresso-shot-timer-and-ey-compass.yaml`
- `.maestro/02-grinder-click-micron-dial-in.yaml`
- `.maestro/03-pro-bag-label-ai-scan-and-vault.yaml`
