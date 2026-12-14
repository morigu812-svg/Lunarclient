# KazuClient 26.4 の認証と起動確認

[認証用サーバー](https://kazuclient-auth.onrender.com/java25.html) と従来の静的サイトは別のサービスです。ログインの有効化にはアプリ登録と API 承認が必要です。ZIP は端末内で照合します。ブラウザで実行する Java 25 と起動確認用のアダプターには、アカウントの認証情報を渡しません。起動処理は必須引数の検査で止まります。

## 所有権確認用サーバー

`auth-server.mjs` は実アカウントでは未検証です。起動コマンドは Node.js 24 の `node auth-server.mjs` です。同じプロセスからページと認証経路を配信します。静的サイトにファイルを置くだけでは有効になりません。

- Microsoft Entra で個人用 Microsoft アカウントを扱える Web アプリを登録します。リダイレクト URI は`https://kazuclient-auth.onrender.com/auth/callback` です。[Microsoft の認可コードフロー](https://learn.microsoft.com/en-us/entra/identity-platform/v2-oauth2-auth-code-flow)を参照してください。
- [Minecraft API の利用申請](https://aka.ms/mce-reviewappid)の承認状況を確認します。認証には [Xbox のサイト登録](https://learn.microsoft.com/en-us/gaming/gdk/docs/services/fundamentals/s2s-auth-calls/service-authentication/live-website-authentication?view=gdk-2604)も関係します。
- HTTPS 終端の内側で単一プロセスとして実行します。元の Host を保持し、認可コードを含むクエリ文字列や Cookie をログに記録しないようにします。HTTP ポートは外部に直接公開しません。

| サーバー環境変数 | 内容 |
| --- | --- |
| PUBLIC_ORIGIN | このサーバーを公開する HTTPS のオリジン。末尾のスラッシュは除きます |
| MS_CLIENT_ID | 登録したアプリケーションの ID |
| MS_CLIENT_SECRET | サーバーのシークレット管理機能で設定します。GitHub、HTML、チャットには書きません |
| MC_API_APPROVED | 実際に承認された場合のみ `yes` を指定します。この値で承認は取得できません |
| PORT | 内部で待ち受けるポート。既定値は 8080 です |

Microsoft の認可コードを PKCE とともに交換し、Xbox、XSTS、Minecraft Services、所有権、プロフィールの順で照合します。アクセストークンは所有権確認後に保存しません。確認したプロフィールはサーバーのメモリに最大 15 分間保持します。サイトからログアウトするとそのセッションを削除します。プロセスを再起動するとセッションは失われます。

## 未対応部分

ゲームへの認証済みセッションの引き渡し、アセットの取り込み、SDL の初期化や画面管理の一部、デスクトップ用シェーダーとバッファーの変換の一部、Vulkan ドライバーの実装などが残っています。ゲームのメニューやワールドは開けません。

`node auth.test.mjs` は外部に接続せず模擬応答で認証を検証します。`node runtime.test.cjs` は入力イベントと音声キューを検証します。`node bridge.test.cjs` は模擬デバイス通知、間接描画の引数、配列の境界、シェーダー変換の一部を検証します。
