# ShotDial プライバシーポリシー

**発効日：** 2026年12月  
**開発者：** Northfield Software LTD (Maani Singh)  
**登録住所：** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス：** maanindersinghsidhu@gmail.com  
**電話番号：** +447821354276

## 1. オフラインファーストとローカルデータストレージ
ShotDialはオフラインファーストで構築されています。コーヒー豆のボルト、抽出ログ、屈折計TDS/EY計算、グラインダーの刃のキャリブレーション、環境設定は、Android RoomとDataStoreを使用してデバイス上にローカルに保存されます。コア機能にアカウントやインターネット接続は必要ありません。

## 2. オプションのクラウド同期とGoogle認証
スタジオ環境設定（`OPTIONAL CLOUD VAULT SYNC`）でGoogleサインインを明示的に選択した場合、ShotDialはGoogle Credential Managerとテナント分離されたFirebase Identity Platform（`shot-dial-8qdbo`）を使用して認証を行います。Cloud Firestore上のプライベートユーザードキュメント（`shot-dial`）には、コーヒー豆のプロファイル、グラインダーのキャリブレーション、抽出ログのみが同期されます。いつでもサインアウトして、ShotDialを引き続き100%ローカルで使用できます。

## 3. AIコーヒー豆袋スキャナー
Proアンロック時に**豆袋の写真をスキャン**をタップすると、選択した画像はロースター、産地、精製方法、焙煎日、カッピングノートの抽出のみを目的として、Firebase AI Logic（Gemini 2.5 Flash）に安全に送信されます。バックグラウンドでの常時カメラアクセスやデータ収集は行われません。

## 4. 決済とGoogle Play Billing
サブスクリプションおよび永続的なProアンロックは、Google Play Billingを通じてのみ処理されます。Northfield Software LTDは決済カード情報を収集・保存しません。

## 5. エクスポートとユーザーコントロール
抽出ログや豆ボルトはいつでもCSV、JSONバックアップ、Markdownレシピカード、PDF SOPシートとしてエクスポートできるほか、アプリ内で個別の豆やログを削除できます。

## 6. 連絡先
プライバシーに関するお問い合わせやデータ削除のご要望は、**maanindersinghsidhu@gmail.com**までご連絡ください。