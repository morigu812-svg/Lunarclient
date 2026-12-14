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

ゲームへの認証済みセッションの引き渡し、アセットの取り込み、SDL の初期化や画面管理の一部、デスクトップ用シェーダーとバッファーの変換の一部、Vulkan の汎用パイプラインや複数のレンダーパスなどが残っています。ゲームのメニューやワールドは開けません。

`node auth.test.mjs` は外部に接続せず模擬応答で認証を検証します。`node runtime.test.cjs` は入力イベントと音声キューを検証します。`node bridge.test.cjs` は模擬デバイス通知、間接描画の引数、配列の境界、シェーダー変換の一部を検証します。

## Vulkan と WebGPU の検査

拡張版の ZIP では、SDLVulkan のサービスプロバイダーから WebGPU を初期化します。ブラウザ専用の Java と JavaScript による部分実装です。OS の Vulkan ドライバーや、任意のネイティブライブラリはロードしません。

- GameIO が 26.4 の BufferBuilder で確認音の波形を作り、CanvasVK が POSITION_COLOR の頂点を VMA の一時マッピングで転送します。VMA のバッファーは一時マッピングと CPU からの書き込みを扱います。画像には専用の割り当てを使用します。
- ProbeShader はこの検査用に作ったシェーダーです。[naga-wasm 31.1.0](https://github.com/kekkon-nexus/naga-wasm) の JS と WASM を同梱し、SPIR-V を検証して WGSL に変換します。ライセンスは naga-license.txt にあります。
- 単一のキュー、RGBA8 の描画先、専用の描画パイプラインを使用します。描画結果の左半分は直接描画、右半分は間接描画です。中央の行で色が付いた画素数を調べ、WebGPU のキャンバスから表示用の画面に転送します。WebGPU が使えない場合は WebGL 2 の検査に移ります。
- Vulkan のメソッド定義数にはデータ構造の読み書きも含みます。ゲームの描画処理全体を動かした実績ではありません。任意のシェーダーや記述子セット、画像やメモリの一般的な割り当て、複数のキューや未完了の操作を待つ処理などに制限があります。

### 本体と互換コードの境界

GameAdapter は利用者の ZIP 内の VulkanUtils、VulkanPhysicalDevice、VulkanFeatureSets、VulkanBackend を直接呼び出します。GPU デバイスの生成テストではデバッグと検証レイヤーを無効にします。ゲームの起動処理とは別に呼び出す診断です。タイトル画面には進みません。

- 26.4 の JAR のバイトコードから直接参照される Vulkan 関連メソッドは 746 件です。名前、引数、戻り値の一致は WebGPU での完全な互換性を示しません。実行時に名前で検索するフィールドも一部あります。
- 検査用の波形を 3 区間に分け、BaseVertex、BaseInstance、DrawIndex の値が一致する場合だけ着色します。シェーダー変換では位置番号 27 から 29 とグループ 0 のバインド番号 999 を予約しています。間接描画の引数は CPU 側でも読める必要があります。インスタンスの繰り返しは最大 256 回です。
- 一つの描画キューで順番に処理します。同期のためにキューの完了を待つので、フレームレートは未検証です。タイムスタンプと間接描画の開始インスタンス指定は端末の WebGPU 機能に依存します。
- 色の描画先は 1 枚、画像は 2D の単一レベルです。ゲーム用シェーダーのコンパイルや複数の描画先、深度を含むパイプラインは未完成です。Windows のハンドル共有は拒否します。ベンダー固有の診断処理も制限されています。

### ビルドと検査

先に Node.js 24 で `node generate-vk.cjs generated-vk` を実行し、vk-structs.json の定義から互換クラスを生成します。次のコンパイルには generated-vk 内の Java ファイルも含めてください。

Java 25 のコンパイラで、手元の正規クライアントと依存 JAR をクラスパスに指定します。ルートの Java ファイルから Region.java、Check.java、CommandCheck.java、VulkanCheck.java を除外して空の出力ディレクトリへコンパイルします。出力ディレクトリ内に次のサービス登録ファイルを UTF-8（BOM なし）で作り、出力ディレクトリの中身だけを boot25.jar にまとめます。

- ファイル名は `META-INF/services/org.lwjgl.sdl.SDLVulkan$Driver` です。
- 内容は `org.lwjgl.vulkan.WebGPUDriver` の 1 行です。

同じクラスパスの先頭に boot25.jar を入れ、テスト用の Java ファイルを別にコンパイルします。org.lwjgl.vulkan.CommandCheck はコマンド記録、範囲外の入力、セマフォを検査します。VulkanCheck はブラウザ外でドライバーが誤って有効にならないことを検査します。Node.js 24 の `node webgpu.test.mjs` は同梱の WASM による変換と、不正なシェーダーや描画引数の拒否を検査します。GPU 出力は HTTPS または localhost の java25.html から拡張版 ZIP で検査します。
