# LIMS-android-v3

## APKのリリース

Gitタグをpushすると、GitHub Actionsがそのコミットで単体テストとリリースビルドを実行します。署名の検証後、同じタグのGitHub Releaseに `LIMS-android.apk` と `SHA256SUMS` を添付します。

### 初回の署名設定

GitHubのリポジトリ設定で **Settings → Secrets and variables → Actions → Repository secrets** に以下を登録します。配布済みのAPKを上書き更新する場合は、そのAPKと同じ署名鍵を使用してください。キーストアの原本はリポジトリの外に保管します。

| Secret | 値 |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | 配布用キーストア全体をBase64にした文字列 |
| `ANDROID_KEYSTORE_PASSWORD` | キーストアのパスワード |
| `ANDROID_KEY_ALIAS` | 署名鍵のエイリアス |
| `ANDROID_KEY_PASSWORD` | 署名鍵のパスワード。キーストアと共通なら同じ値 |

### タグの付け方

ワークフローを含むリリース対象のコミットにタグを付けてpushします。

```sh
git tag -a v1.0.0 -m "LIMS Android 1.0.0"
git push origin v1.0.0
```

- `v1.0.0` は通常のRelease、`v1.0.0-alpha.1` や `v1.0.0-rc.1` はプレリリースになります。
- `X.Y.Z` 形式（先頭の `v`、プレリリース識別子、ビルドメタデータは任意）のタグでは、APKの `versionName` に先頭の `v` を除いた値を設定します。それ以外のタグも通常のReleaseを作成し、アプリの既定の `versionName` を使用します。
- 配布APKの `versionCode` は、このワークフローの実行番号に1を加えた値です。同じ実行の再試行では同じ値になります。
- 同じタグのワークフローを再実行すると、そのReleaseのAPKとチェックサムを置き換えます。Actionsの実行画面からも、同じ2ファイルを30日間ダウンロードできます。
