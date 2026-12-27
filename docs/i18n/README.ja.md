# ShotDial (`shot-dial`)

ダークルームスタジオのエステティックでデザインされた、高精度エスプレッソタイマー、2D抽出コンパス、グラインダミクロンコンバーター、コーヒー豆ボルト。

## デザインとアーキテクチャのハイライト
- **デザインアーキタイプ：** Darkroom Studio（リッチなチャコール表面 `#11100F`、温かみのあるペーパーハイライト `#FBF8F3`、テラコッタ `#8C3B1E`、フォレストグリーン `#355E4B`）。
- **タイポグラフィ：** Fraunces (ディスプレイ) + IBM Plex Mono (表形式タイマーおよびTDS/EY数値)。
- **デュアルフレーバー：** 100%オープンソースの `foss` バリアント（トラッカーなし、オフライン）と、オプションのGoogleサインインおよびFirebase Cloud Firestore同期を備えた `play` バリアント。
- **ネイティブAndroidスーパーパワー：** 瞬時クロノグラフ用のクイック設定タイルと、アクティブ豆を表示するGlanceウィジェット。

## Free vs Pro 機能
- **Freeプラン：** 100%オフラインのエスプレッソ＆ハンドドリップタイマー、2D抽出コンパス、グラインダークリックミクロンコンバーター、焙煎経過日数による鮮度トラッキング。
- **Proプラン：** AIコーヒー豆袋スキャナー（Firebase AI Logic Gemini 2.5）、マルチデバイスクラウドボルト同期、カフェSOP PDFエクスポート、過去の抽出トレンドチャート。

## ビルドとテスト
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## プライバシー保証
ShotDialは強制的なアカウント登録なしで100%オフラインで動作します。
プライバシーポリシー：https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. All rights reserved.