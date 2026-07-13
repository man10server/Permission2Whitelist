# Permission2Whitelist

ワールドごとに参加可否をパーミッションで制御する Paper プラグインです。指定パーミッションを持っていないプレイヤーはそのワールドに入れません。

## パーミッション

| パーミッション | デフォルト | 説明 |
| --- | --- | --- |
| `perm2whitelist.access.<pattern>` | OP | 指定パターンに合致するワールドへの入室を許可する。存在するワールド名はサーバー上で自動生成される。 |
| `perm2whitelist.bypass` | OP | 全ワールドのチェックを素通りする。 |
| `perm2whitelist.admin` | OP | `/perm2whitelist` コマンドを実行できる。 |

ワールド一覧はサーバー起動時と `WorldLoadEvent` / `WorldUnloadEvent` 発火時、および `/perm2whitelist reload` 実行時にパーミッション一覧へ反映されます。

`<pattern>` ではワールド名と一致するか判定するパターンを使用できます。

- `*` — 任意の0文字以上にマッチする（例: `test*` は `test`, `test1` など `test` で始まるワールド）

## コマンド

| コマンド | 説明 |
| --- | --- |
| `/perm2whitelist help` | コマンド一覧を表示。 |
| `/perm2whitelist reload` | 現在ロードされているワールドから `perm2whitelist.access.*` パーミッション一覧を再構築。 |
| `/perm2whitelist message <text>` | 入室拒否時のメッセージを設定する。`&` カラーコードが使える。 |

全サブコマンドの実行には `perm2whitelist.admin` が必要です。


## 設定 (`plugins/Permission2Whitelist/config.yml`)

```yaml
# Message shown when a player is denied entry to a world.
# Legacy color codes with '&' are supported (e.g. &c for red).
deny-message: '&cYou do not have permission to enter this world.'
```

`/perm2whitelist message <text>` で設定するとこのファイルに保存されます。
