# 変更履歴

[English](CHANGELOG.md)

machi-regions の主な変更をここに記録します。Node.js・Python・Java のパッケージと MCP サーバーは、同じ版番号でそろえて公開します。

書式は [Keep a Changelog](https://keepachangelog.com/ja/1.1.0/) に、版番号は [セマンティックバージョニング](https://semver.org/lang/ja/) に従います。

- **メジャー**：API の互換性を壊す変更。
- **マイナー**：機能の追加と、データの更新（合併・分割・名称変更・区分・代表点・検索の表記揺れ）。合併などによる市区町村コードの削除も含みます。データの更新では、追加・削除・名称変更したコードをすべて書きます。
- **パッチ**：データを変えない不具合修正。

データの日付は版番号ではなく、各レスポンスの `asOf` と `source.lastModified` で示します。

## [1.0.0] - 2026-12-11

最初の版です。

### 追加

- Node.js 22 以降（`@kurashina-design/machi-regions`）、Python 3.11 以降（`machi-regions`）、Java 8 以降（`jp.kurashina:machi-regions`）のライブラリ。3言語で同じ API です。データを同梱し、ネットワークに接続しません。
- 都道府県47件と、市区町村・政令指定都市の行政区1,918件。2桁と5桁の文字列のコード、名前、カタカナ読み、ローマ字表記、区分、代表点（緯度・経度、JGD2011）。
- 都道府県の一覧、都道府県ごとの市区町村の一覧（政令指定都市本体を省くこともできる）、都道府県とその市区町村をまとめた取得、コードからの都道府県・市区町村の逆引き、都道府県コードの読み取り専用の辞書。
- 都道府県と市区町村の名前検索。名前・カタカナ読み・ローマ字表記で検索でき、都道府県を前に付けた形、よくある表記揺れ、都道府県での絞り込み、件数の上限に対応します。結果には該当件数と、最上位の一致の種類と件数が付くので、「伊達市」のように同名がある場合も安全に扱えます。
- 各レスポンスの出典（`source`。`processedBy` と `lastModified` を含む）と、データを確かめた日（`asOf`）。
- 3言語で同じ camelCase のフィールドになる JSON への変換。
- ローカルの MCP サーバー（`@kurashina-design/machi-regions-mcp`、コマンド `machi-regions-mcp`）。stdio で6つのツール（`search_municipalities`、`search_prefectures`、`get_municipality`、`get_prefecture`、`list_municipalities`、`list_prefectures`）を提供します。

### データ

- デジタル庁のアドレス・ベース・レジストリの都道府県マスター・市区町村マスターと、その位置参照拡張から作りました。配布ファイルの更新日は 2024-03-12 です。2026-12-11 に、アドレス・ベース・レジストリの最新の配布ファイルと総務省の全国地方公共団体コードの一覧で最新であることを確かめました（`asOf`）。

### ライセンス

- コードは Apache License 2.0、同梱データは公共データ利用規約 第1.0版（`Apache-2.0 AND LicenseRef-PDL-1.0`）。詳しくは `LICENSING.md` と `NOTICE` を参照してください。

[1.0.0]: https://github.com/kurashina-design/machi-regions/releases/tag/v1.0.0
