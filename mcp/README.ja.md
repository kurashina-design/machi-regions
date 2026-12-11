# machi-regions MCPサーバー

[English](https://github.com/kurashina-design/machi-regions/blob/main/mcp/README.md)

日本の都道府県・市区町村・行政区を、コード、名前、読み、ローマ字から検索できるローカルMCPサーバーです。サーバーの実行中は外部通信を行いません。

## 起動

```json
{
  "mcpServers": {
    "machi-regions": {
      "command": "npx",
      "args": ["-y", "@kurashina-design/machi-regions-mcp"]
    }
  }
}
```

Claude Code では次のように登録できます。

```bash
claude mcp add machi-regions -- npx -y @kurashina-design/machi-regions-mcp
```

初回のパッケージ取得にはネットワーク接続が必要です。ネットワークのない環境では、先にグローバルインストールして実行ファイルを指定します。

```bash
npm install -g @kurashina-design/machi-regions-mcp
claude mcp add machi-regions -- machi-regions-mcp
```

Node.js 22 以降で動きます。

## ツール

- `search_municipalities`: 市区町村・行政区を名前、読み、ローマ字で検索
- `search_prefectures`: 都道府県を名前、読み、ローマ字で検索
- `get_municipality`: 5桁コードで1件取得
- `get_prefecture`: 2桁コードで1件取得
- `list_municipalities`: 都道府県内の市区町村・行政区を一覧
- `list_prefectures`: 47都道府県を一覧

検索語は1〜100文字です。`search_municipalities` の `limit` は1〜100で、既定値は20です。コードは先頭のゼロを含む文字列で渡してください。どの結果にも、出典と、データと一緒に表示する出典表示の文が付きます。

## データとライセンス

コードは Apache License 2.0、同梱データは公共データ利用規約（第1.0版）に基づきます。詳しくはパッケージまたは[リポジトリ](https://github.com/kurashina-design/machi-regions)の `LICENSING.md` と `NOTICE` を参照してください。
