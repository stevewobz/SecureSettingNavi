# GrapheneOS 日本語環境用 安全設定ナビ

GrapheneOS を中心とした Android 端末で、安全・プライバシー関連の設定画面へ移動しやすくする日本語アプリです。設定項目の説明や手順を確認し、アプリ内検索から目的の項目を探せます。端末や Android のバージョンによって、利用できる設定画面は異なります。

アプリはインターネット権限を要求せず、情報を収集しません。設定の変更は、利用者自身が Android の設定画面で行います。

## ダウンロード

[SafeSecureNavi.apk をダウンロード](downloads/SafeSecureNavi.apk)

SHA-256: `da47f989059a6f0c5583da3bd9bf9bd251fc5dc227551dd143a00d90559cb18c`

## 対応環境

- Android 13（API 33）以降
- GrapheneOS を推奨します。Android のバージョンや端末によって、開ける設定画面や表示項目は異なります。

## スクリーンショット

### アプリ別の権限・通知・ユーザー補助など

![アプリ別の権限・通知・ユーザー補助など](screenshots/app-permissions-accessibility.jpg)

### プライバシー設定

![プライバシー設定](screenshots/privacy-settings.jpg)

### 通信・ネットワーク設定

![通信・ネットワーク設定](screenshots/network-settings.jpg)

### ロック画面・PIN

![ロック画面・PIN](screenshots/lock-screen-pin.jpeg)

### Exploit protection

![Exploit protection](screenshots/exploit-protection.jpeg)

### システム設定

![システム設定](screenshots/system-settings.jpeg)

## ビルド

Android Studio でこのプロジェクトを開くか、プロジェクトのルートで次を実行してください。

```sh
./gradlew assembleDebug
```

## ライセンス

このプロジェクトは独自のソース公開・非商用ライセンスで提供されます。商用利用は禁止されています。詳細は [LICENSE](LICENSE) を確認してください。このライセンスは OSI 認定のオープンソースライセンスではありません。
