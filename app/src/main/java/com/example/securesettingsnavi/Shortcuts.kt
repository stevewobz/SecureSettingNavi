package com.example.securesettingsnavi

/**
 * ショートカットの中身（日本語の説明・開く画面・その後の手順）をここにまとめています。
 * 項目の追加・文言の修正はこのファイルだけで済むようにしてあります。
 *
 * 調査元: GrapheneOS の Settings アプリのソース（ブランチ 17-qpr2、2026-12-09 時点）。
 * GrapheneOS 独自の深い画面（Exploit protection など）は、普通のアプリからは直接開けない作りに
 * なっているため、「手前の画面まで開く＋残りの手順を日本語で案内」という形にしています。
 */

/** どこまで開けるか */
enum class Reach(val label: String) {
    /** その設定がある画面そのものを開ける */
    DIRECT("直接ひらく"),

    /** 目的の行を光らせた状態で開く（あと1タップ） */
    HIGHLIGHT("あと1タップ"),

    /** 手前の画面まで開き、残りのタップを案内する */
    NEAR("手前まで＋案内"),
}

/** 一覧の見出し */
enum class Category(val title: String) {
    LOCK("ロック画面・PIN"),
    EXPLOIT("端末の防御（Exploit protection）"),
    PRIVACY("プライバシー"),
    APPS("アプリごとの設定・要注意な許可"),
    NETWORK("通信・ネットワーク"),
    SYSTEM("システム"),
}

/**
 * 開く画面の指定。
 * forPackage = true のときは「package:アプリのパッケージ名」を付けて開きます（アプリ別の画面用）。
 * settingsPackage を指定すると、そのアプリ（通常は設定アプリ）に限定して開きます。
 * highlightKey を指定すると、開いた画面の中でその行までスクロールし、色を付けて目立たせます。
 */
data class Target(
    val action: String,
    val forPackage: Boolean = false,
    val settingsPackage: String? = null,
    val highlightKey: String? = null,
)

/** 別ルート（うまく出ない時の2つ目の開き方） */
data class AltRoute(
    val buttonLabel: String,
    val targets: List<Target>,
    val note: String,
)

data class Shortcut(
    val id: String,
    val category: Category,
    /** 日本語の名前 */
    val title: String,
    /** 端末の画面上で実際に表示される文字（英語のままの項目は英語で） */
    val onScreenLabel: String?,
    /** 何をする設定か（1〜2文） */
    val summary: String,
    /** なぜ安全のために大事か */
    val why: String,
    val reach: Reach,
    /** 上から順に試して、最初に開けたものを使う */
    val targets: List<Target>,
    /** 画面が開いた後にユーザーがする操作 */
    val steps: List<String> = emptyList(),
    /** 押す前に必ず読んでほしい注意 */
    val warning: String? = null,
    val altRoute: AltRoute? = null,
    /** true の項目はタップすると「アプリ選択」画面へ進む */
    val opensAppPicker: Boolean = false,
    /** 実機でまだ確認できていない点があれば書く（開発用のメモ。画面にも小さく出します） */
    val unverified: String? = null,
)

// ---- よく使う開き先 ----

/** 「セキュリティとプライバシー」トップ。GrapheneOS では Safety Center の画面に転送されます。 */
private val SECURITY_AND_PRIVACY = listOf(
    Target("android.settings.SECURITY_SETTINGS"),
    Target("android.intent.action.SAFETY_CENTER"),
)

/** 「その他のセキュリティとプライバシー」 */
private val MORE_SECURITY_PRIVACY = listOf(
    Target("com.android.settings.MORE_SECURITY_PRIVACY_SETTINGS"),
    Target("android.settings.PRIVACY_ADVANCED_SETTINGS"),
)

/** 設定アプリのパッケージ名（GrapheneOS も同じ） */
private const val SETTINGS_PKG = "com.android.settings"

/**
 * 「セキュリティとプライバシー」画面の中の、特定の行を光らせて開く。
 * 開けなかった場合は、ふつうに「セキュリティとプライバシー」のトップを開く。
 * 行の名前（key）は GrapheneOS の設定アプリのソース safety_center_main_page.xml にあるもの。
 */
private fun securityPageHighlighting(key: String): List<Target> =
    listOf(Target("android.intent.action.SAFETY_CENTER", settingsPackage = SETTINGS_PKG, highlightKey = key)) +
        SECURITY_AND_PRIVACY

/** 「Exploit protection」の行を光らせて開く */
private val EXPLOIT_ROW = securityPageHighlighting("safety_center_exploit_protection")

/** 「デバイスのロック解除」の行を光らせて開く */
private val DEVICE_UNLOCK_ROW = securityPageHighlighting("device_unlock_subpage")

private const val HIGHLIGHT_NOTE =
    "行が光らない場合は、設定アプリを一度閉じて（最近使ったアプリの一覧から上にスワイプ）からもう一度試してください。"

private const val STEP_OPEN_SECURITY = "「セキュリティとプライバシー」の画面が開きます"
private const val STEP_EXPLOIT = "色が付いて光っている「Exploit protection」をタップ（光っていなければ下の方を探してください）"
private const val STEP_UNLOCK = "色が付いて光っている「デバイスのロック解除」をタップ（光っていなければ上の方を探してください）"

val SHORTCUTS: List<Shortcut> = listOf(

    // ===================== ロック画面・PIN =====================
    Shortcut(
        id = "security_privacy_top",
        category = Category.LOCK,
        title = "「セキュリティとプライバシー」のトップ",
        onScreenLabel = "セキュリティとプライバシー",
        summary = "画面ロック、Duress password、Exploit protection、アプリのセキュリティ、アカウント、端末を探す機能などの入口がまとまった画面です。",
        why = "安全に関わる設定はほとんどこの画面から入ります。迷ったらまずここを開いてください。",
        reach = Reach.DIRECT,
        targets = SECURITY_AND_PRIVACY,
    ),
    Shortcut(
        id = "scramble_pin",
        category = Category.LOCK,
        title = "PINの数字の並びをシャッフル（スクランブルPIN）",
        onScreenLabel = "Scramble PIN input layout",
        summary = "ロックを解除するたびに、PIN入力の数字ボタンの並びがバラバラに変わります。",
        why = "指の動きや画面に残った指の跡から、後ろからのぞいてPINを読み取られにくくなります。",
        reach = Reach.NEAR,
        targets = DEVICE_UNLOCK_ROW,
        steps = listOf(
            STEP_OPEN_SECURITY,
            STEP_UNLOCK,
            "「画面ロック」の右にある歯車アイコンをタップ",
            "「Scramble PIN input layout」をオンにする",
            "※ 画面ロックにPINを使っている時だけ表示されます（パターン・パスワードでは出ません）",
        ),
        altRoute = AltRoute(
            buttonLabel = "別ルートで開く",
            targets = listOf(Target("android.app.action.SET_NEW_PASSWORD")),
            note = "今のPINを入力すると「画面ロックの選択」画面になり、下の方に「Scramble PIN input layout」が出る場合があります。" +
                "この画面ではロックの種類を選び直さず、スイッチだけ操作して戻ってください。",
        ),
        unverified = "別ルートの画面にスイッチが出るかは、OSの内部設定によって変わります（実機で要確認）。",
    ),
    Shortcut(
        id = "duress_password",
        category = Category.LOCK,
        title = "緊急消去用のPIN（Duress password）",
        onScreenLabel = "Duress password",
        summary = "普段のPINとは別に「緊急用のPIN／パスワード」を登録できます。ロック画面でそれを入力すると、端末のデータがすべて消去されます。",
        why = "ロック解除を無理やり迫られた時に、データを守るための最終手段です。",
        reach = Reach.NEAR,
        targets = DEVICE_UNLOCK_ROW,
        steps = listOf(
            STEP_OPEN_SECURITY,
            STEP_UNLOCK,
            "「Duress password」をタップして設定",
            "※ 端末の持ち主（オーナー）のユーザーでだけ表示されます",
        ),
        warning = "緊急用のPINを入力すると、データは元に戻せない形で消去されます。試しに入力することは絶対にしないでください。普段のPINと間違えにくいものにしてください。",
    ),
    Shortcut(
        id = "fingerprint_second_factor",
        category = Category.LOCK,
        title = "指紋＋PINの2段階ロック解除",
        onScreenLabel = "Second factor PIN",
        summary = "指紋で解除した直後に、短いPINの入力も求めるようにできます。",
        why = "寝ている間などに指を勝手に当てられても、PINがなければ開けなくなります。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.FINGERPRINT_SETTINGS")),
        steps = listOf(
            "今の画面ロック（PIN）を入力",
            "指紋の設定画面の「Second factor PIN」をタップ",
            "「Set PIN」でPINを登録",
        ),
    ),
    Shortcut(
        id = "change_screen_lock",
        category = Category.LOCK,
        title = "画面ロックの種類・PINを変更",
        onScreenLabel = "画面ロックの選択",
        summary = "PINの桁数を増やしたり、英数字のパスワードに変えたりできます。",
        why = "6桁以上のPINや英数字のパスワードにすると、総当たりで破られにくくなります。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.app.action.SET_NEW_PASSWORD")),
        steps = listOf(
            "今の画面ロックを入力",
            "新しいロックの種類（PIN／パスワード）を選んで登録",
        ),
    ),
    Shortcut(
        id = "lockscreen_notifications",
        category = Category.LOCK,
        title = "ロック画面に出す通知の内容",
        onScreenLabel = "ロック画面上の通知",
        summary = "ロック中の画面に、メッセージの本文などをどこまで表示するかを決めます。",
        why = "机に置いたスマホの画面から、他人にメッセージの中身を読まれるのを防げます。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.LOCK_SCREEN_NOTIFICATIONS_SETTINGS")),
    ),

    // ===================== 端末の防御（Exploit protection） =====================
    Shortcut(
        id = "exploit_protection_page",
        category = Category.EXPLOIT,
        title = "Exploit protection の画面（まとめて見る）",
        onScreenLabel = "Exploit protection",
        summary = "自動再起動・USB-Cポート・電波の自動オフ・アプリへの攻撃対策など、GrapheneOS独自の防御設定がまとまった画面です。",
        why = "GrapheneOSの強みがいちばん詰まった画面です。購入後に一度、全体を確認しておくと安心です。",
        reach = Reach.HIGHLIGHT,
        targets = EXPLOIT_ROW,
        steps = listOf(
            STEP_OPEN_SECURITY,
            STEP_EXPLOIT,
            "中の各項目は、このアプリの下の一覧にそれぞれ日本語の説明があります",
        ),
        unverified = "行を光らせる動きはソースから確認したもので、実機では未確認です。" + HIGHLIGHT_NOTE,
    ),
    Shortcut(
        id = "auto_reboot",
        category = Category.EXPLOIT,
        title = "一定時間で自動再起動（Auto reboot）",
        onScreenLabel = "Auto reboot",
        summary = "指定した時間、ロック解除されないままだと自動で再起動します。",
        why = "再起動した直後は、最初にPINを入れるまでデータが暗号化された状態に戻ります。盗まれた端末から中身を取り出されにくくなります。",
        reach = Reach.NEAR,
        targets = EXPLOIT_ROW,
        steps = listOf(
            STEP_OPEN_SECURITY,
            STEP_EXPLOIT,
            "「Auto reboot」をタップして時間を選ぶ",
        ),
    ),
    Shortcut(
        id = "usbc_port",
        category = Category.EXPLOIT,
        title = "USB-Cポートの制限",
        onScreenLabel = "USB-C port",
        summary = "ロック中のUSB-Cでのデータ通信を止めるなど、ポートの使い方を制限します。",
        why = "ロック中の端末にケーブルをつないでデータを抜こうとする手口を防ぎます。",
        reach = Reach.NEAR,
        targets = EXPLOIT_ROW,
        steps = listOf(
            STEP_OPEN_SECURITY,
            STEP_EXPLOIT,
            "「USB-C port」をタップして動作を選ぶ",
            "※ Pixel Tablet では「USB-C port and pogo pins」と表示されます",
        ),
        warning = "「Off」にすると充電もできなくなる設定があります。選ぶ前に説明をよく読んでください。",
    ),
    Shortcut(
        id = "radio_auto_off",
        category = Category.EXPLOIT,
        title = "Wi-Fi・Bluetooth・NFCの自動オフ",
        onScreenLabel = "Turn off Wi-Fi / Bluetooth / NFC automatically",
        summary = "使っていない状態が続いたら、Wi-Fi・Bluetooth・NFCを自動でオフにします。",
        why = "電波を出しっぱなしにしないことで、外から狙われる入口を減らせます。電池の節約にもなります。",
        reach = Reach.NEAR,
        targets = EXPLOIT_ROW,
        steps = listOf(
            STEP_OPEN_SECURITY,
            STEP_EXPLOIT,
            "「Turn off Wi-Fi automatically」「Turn off Bluetooth automatically」「Turn off NFC automatically」をそれぞれ設定",
        ),
    ),
    Shortcut(
        id = "app_exploit_protection",
        category = Category.EXPLOIT,
        title = "アプリへの攻撃対策（上級者向け）",
        onScreenLabel = "App exploit protection",
        summary = "メモリ保護（Hardened memory allocator / Memory tagging）、Secure app spawning、Native code debugging、WebView JIT などの初期設定をまとめて変えられます。",
        why = "アプリの不具合を狙った攻撃を防ぐ仕組みです。GrapheneOSの初期状態で強めに設定されています。",
        reach = Reach.NEAR,
        targets = EXPLOIT_ROW,
        steps = listOf(
            STEP_OPEN_SECURITY,
            STEP_EXPLOIT,
            "下の「App exploit protection」の中から項目を選ぶ",
        ),
        warning = "基本は初期設定のままがおすすめです。特定のアプリが動かない時だけ、アプリ別の設定（アプリ情報の「Exploit protection compatibility mode」など）で調整してください。",
    ),
    Shortcut(
        id = "memtag",
        category = Category.EXPLOIT,
        title = "高度なメモリ保護",
        onScreenLabel = "高度なメモリ保護",
        summary = "対応機種（Pixel 8 以降）で、メモリを使った攻撃を検知・防止する機能の設定画面です。",
        why = "アプリやOSの不具合を突いた攻撃が成功しにくくなります。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.ADVANCED_MEMORY_PROTECTION_SETTINGS")),
        unverified = "非対応機種では開けないか、項目が表示されません。",
    ),

    // ===================== プライバシー =====================
    Shortcut(
        id = "sensors_default",
        category = Category.PRIVACY,
        title = "センサー権限の初期設定",
        onScreenLabel = "Allow Sensors permission to apps by default",
        summary = "新しく入れるアプリに、加速度・ジャイロなどのセンサーを最初から使わせるかを決めます。",
        why = "オフにすると、センサーを使った行動の推測や端末の識別を防ぎやすくなります。必要なアプリだけ個別に許可できます。",
        reach = Reach.DIRECT,
        targets = MORE_SECURITY_PRIVACY,
        steps = listOf(
            "「その他のセキュリティとプライバシー」の画面が開きます",
            "「Allow Sensors permission to apps by default」をオン／オフ",
        ),
    ),
    Shortcut(
        id = "screenshot_exif",
        category = Category.PRIVACY,
        title = "スクリーンショットに日時を記録するか",
        onScreenLabel = "Save screenshot timestamp to EXIF",
        summary = "スクリーンショットの画像ファイルに、撮った日時の情報を残すかどうかを決めます。",
        why = "画像を人に送る時に、撮影日時がファイルに残らないようにできます。",
        reach = Reach.DIRECT,
        targets = MORE_SECURITY_PRIVACY,
        steps = listOf(
            "「その他のセキュリティとプライバシー」の画面が開きます",
            "「Save screenshot timestamp to EXIF」をオン／オフ",
        ),
    ),
    Shortcut(
        id = "more_security_privacy",
        category = Category.PRIVACY,
        title = "その他のセキュリティとプライバシー（一覧）",
        onScreenLabel = "その他のセキュリティとプライバシー",
        summary = "SIMの保護、Android OS の確認、システムの異常終了の通知など、細かい安全設定がまとまった画面です。",
        why = "GrapheneOS 独自の細かい設定の多くがここにあります。",
        reach = Reach.DIRECT,
        targets = MORE_SECURITY_PRIVACY,
    ),
    Shortcut(
        id = "location",
        category = Category.PRIVACY,
        title = "位置情報",
        onScreenLabel = "位置情報",
        summary = "位置情報のオン／オフ、Wi-Fi・Bluetoothのスキャン、ネットワーク位置情報などの設定です。",
        why = "位置を使うアプリと方法を絞ることで、行動の記録を残しにくくなります。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.LOCATION_SOURCE_SETTINGS")),
        steps = listOf(
            "細かい設定は「位置情報サービス」の中にあります（Wi-Fi のスキャン、Bluetooth のスキャン、Network location など）",
        ),
    ),
    Shortcut(
        id = "privacy_dashboard",
        category = Category.PRIVACY,
        title = "プライバシー（権限の使用状況）",
        onScreenLabel = "プライバシー",
        summary = "どのアプリがいつカメラ・マイク・位置情報を使ったかを確認できます。",
        why = "知らないうちに権限を使っているアプリを見つけられます。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.PRIVACY_SETTINGS")),
    ),

    // ===================== アプリごとの設定・要注意な許可 =====================
    Shortcut(
        id = "per_app",
        category = Category.APPS,
        title = "アプリを選んで設定（ネット接続・センサー・ストレージ範囲・連絡先範囲）",
        onScreenLabel = "Network / Sensors / Storage Scopes / Contact Scopes",
        summary = "アプリを選ぶと、そのアプリの設定画面（アプリ情報）や、アプリの表示言語の画面を開きます。",
        why = "GrapheneOS ではアプリごとにインターネット接続やセンサーを止めたり、見せるファイル・連絡先を限定したりできます。",
        reach = Reach.DIRECT,
        targets = emptyList(),
        opensAppPicker = true,
    ),
    Shortcut(
        id = "unknown_sources",
        category = Category.APPS,
        title = "提供元不明アプリのインストール許可",
        onScreenLabel = "不明なアプリのインストール",
        summary = "ストア以外からアプリを入れられるアプリの一覧です。",
        why = "使っていないアプリに許可が残っていると、知らないアプリを入れられる危険があります。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.MANAGE_UNKNOWN_APP_SOURCES")),
    ),
    Shortcut(
        id = "notification_access",
        category = Category.APPS,
        title = "通知へのアクセス",
        onScreenLabel = "通知へのアクセス",
        summary = "他のアプリの通知（メッセージの本文など）を読めるアプリの一覧です。",
        why = "認証コードなどの通知を読み取られないよう、心当たりのないアプリはオフにしましょう。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")),
    ),
    Shortcut(
        id = "accessibility",
        category = Category.APPS,
        title = "ユーザー補助（画面を操作できるアプリ）",
        onScreenLabel = "ユーザー補助",
        summary = "画面の内容を読んだり操作したりできるアプリの一覧です。",
        why = "悪いアプリにこの許可を与えると、画面の内容をすべて見られてしまいます。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.ACCESSIBILITY_SETTINGS")),
    ),
    Shortcut(
        id = "usage_access",
        category = Category.APPS,
        title = "使用状況へのアクセス",
        onScreenLabel = "使用状況へのアクセス",
        summary = "他のアプリの使用履歴を見られるアプリの一覧です。",
        why = "どのアプリをいつ使ったかという行動の記録を、他のアプリに見られないようにできます。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.USAGE_ACCESS_SETTINGS")),
    ),

    // ===================== 通信・ネットワーク =====================
    Shortcut(
        id = "vpn_lockdown",
        category = Category.NETWORK,
        title = "VPNの常時接続と、VPN以外の通信をブロック",
        onScreenLabel = "VPN",
        summary = "VPNを常につなぎ、VPNが切れている間は通信させないようにできます。",
        why = "VPNが途切れた瞬間に、守られていない通信が流れるのを防ぎます。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.VPN_SETTINGS")),
        steps = listOf(
            "使っているVPNの右の歯車アイコンをタップ",
            "「VPN の常時接続」と「VPN 以外の接続をブロック」をオン",
        ),
    ),
    Shortcut(
        id = "private_dns",
        category = Category.NETWORK,
        title = "プライベートDNS",
        onScreenLabel = "プライベート DNS",
        summary = "アクセス先の名前を調べる通信（DNS）を暗号化します。",
        why = "どのサイトにアクセスしたかを、回線の途中で見られにくくなります。",
        reach = Reach.NEAR,
        targets = listOf(Target("android.settings.WIRELESS_SETTINGS")),
        steps = listOf(
            "「ネットワークとインターネット」の画面が開きます",
            "「プライベート DNS」をタップして設定",
        ),
    ),
    Shortcut(
        id = "mobile_network",
        category = Category.NETWORK,
        title = "モバイル回線（LTEのみ・2Gを無効）",
        onScreenLabel = "優先ネットワークの種類 / 2G を許可",
        summary = "使う回線の種類を「LTE」に限定したり、古い2G回線を使わないようにしたりできます。",
        why = "古い2G回線は暗号が弱く、偽の基地局を使った盗聴に悪用されやすいためです。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.NETWORK_OPERATOR_SETTINGS")),
        steps = listOf(
            "SIMの設定画面が開きます",
            "「優先ネットワークの種類」で LTE を選ぶ（電波が弱い地域では 5G を含む設定のほうが良い場合もあります）",
            "「2G を許可」をオフ",
        ),
        unverified = "SIMが入っていない端末では開けません。",
    ),
    Shortcut(
        id = "cellular_security",
        category = Category.NETWORK,
        title = "モバイルネットワークのセキュリティ",
        onScreenLabel = "モバイル ネットワーク セキュリティ",
        summary = "暗号化されていない回線への接続を知らせる・避けるなどの設定です。",
        why = "偽の基地局などにつながった時に気づきやすくなります。",
        reach = Reach.DIRECT,
        targets = listOf(
            Target("android.settings.CELLULAR_NETWORK_SECURITY"),
            Target("android.settings.NETWORK_OPERATOR_SETTINGS"),
        ),
        unverified = "対応していない機種・SIMでは表示されません。",
    ),
    Shortcut(
        id = "wifi_privacy",
        category = Category.NETWORK,
        title = "Wi-FiのMACアドレスのランダム化",
        onScreenLabel = "プライバシー（ランダム MAC）",
        summary = "Wi-Fiにつなぐ時の端末の識別番号（MACアドレス）を、つなぐたびに変えるかどうかを選びます。",
        why = "お店や駅のWi-Fiで、同じ端末として追跡されにくくなります。",
        reach = Reach.NEAR,
        targets = listOf(Target("android.settings.WIFI_SETTINGS")),
        steps = listOf(
            "Wi-Fi の画面が開きます",
            "つないでいるネットワークの右の歯車アイコンをタップ",
            "「プライバシー」でランダムな MAC の使い方を選ぶ",
        ),
    ),

    // ===================== システム =====================
    Shortcut(
        id = "system_update",
        category = Category.SYSTEM,
        title = "システムアップデート",
        onScreenLabel = "System update",
        summary = "OSの更新の確認や、更新後の自動再起動などの設定です。",
        why = "安全のためのいちばんの基本は、OSを最新に保つことです。",
        reach = Reach.NEAR,
        targets = listOf(Target("android.settings.SYSTEM_UPDATE_SETTINGS")),
        steps = listOf(
            "開けなかった場合は設定のトップが開きます",
            "「システム」→「System update」をタップ",
        ),
        unverified = "GrapheneOS の更新アプリがこの開き方に対応しているかは実機で要確認です。",
    ),
    Shortcut(
        id = "users",
        category = Category.SYSTEM,
        title = "複数ユーザー・ゲスト",
        onScreenLabel = "複数ユーザー",
        summary = "仕事用・プライベート用などでユーザーを分けたり、ゲストを使ったりする設定です。",
        why = "用途ごとにアプリとデータを完全に分けられます。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.USER_SETTINGS")),
    ),
    Shortcut(
        id = "trusted_credentials",
        category = Category.SYSTEM,
        title = "信頼できる認証情報（証明書）",
        onScreenLabel = "信頼できる認証情報",
        summary = "端末が信頼している証明書の一覧です。自分で入れた証明書もここで確認・削除できます。",
        why = "見覚えのない証明書があると、通信をのぞき見される恐れがあります。",
        reach = Reach.DIRECT,
        targets = listOf(Target("com.android.settings.TRUSTED_CREDENTIALS")),
    ),
    Shortcut(
        id = "developer_options",
        category = Category.SYSTEM,
        title = "開発者向けオプション（USBデバッグ）",
        onScreenLabel = "開発者向けオプション",
        summary = "USBデバッグなど、開発用の設定です。",
        why = "USBデバッグは使い終わったら必ずオフにしましょう。オンのままだと、PCから端末を操作される入口になります。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.APPLICATION_DEVELOPMENT_SETTINGS")),
        unverified = "開発者向けオプションを有効にしていない端末では開けません（「デバイス情報」の「ビルド番号」を7回タップで有効になります）。",
    ),
    Shortcut(
        id = "device_info",
        category = Category.SYSTEM,
        title = "デバイス情報（ビルド番号の確認）",
        onScreenLabel = "デバイス情報",
        summary = "機種名やOSのビルド番号を確認できます。",
        why = "問い合わせの時や、最新版になっているかの確認に使います。",
        reach = Reach.DIRECT,
        targets = listOf(Target("android.settings.DEVICE_INFO_SETTINGS")),
    ),
)

/** アプリを選んだあとに出す手順の説明 */
val PER_APP_STEPS: List<String> = listOf(
    "インターネット接続を止める：「権限」→「Network」→「許可しない」",
    "センサーを止める：「権限」→「Sensors」→「許可しない」",
    "見せるファイルを限定する：アプリ情報の「Storage Scopes」",
    "見せる連絡先を限定する：アプリ情報の「Contact Scopes」",
    "アプリが動かない時：アプリ情報の「Exploit protection compatibility mode」をオン（必要な時だけ）",
)
