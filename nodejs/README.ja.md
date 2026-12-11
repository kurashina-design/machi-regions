# machi-regions

[English](https://github.com/kurashina-design/machi-regions/blob/main/nodejs/README.md)

日本の都道府県（47件）と市区町村・行政区（1,918件）の名前・コード・読み・代表点を、オフラインで使うためのライブラリです。フォームの選択肢、送信された地域コードの検証、地域別の集計に使えます。Python版・Java版も同じデータと同じAPIで提供しています。

- データ基準日: 2026-12-11（デジタル庁 アドレス・ベース・レジストリの 2024-03-12 更新版から抽出し、総務省のコード一覧と照合）
- コードは先頭のゼロを含む文字列です。都道府県は2桁（`"03"`）、市区町村・行政区は5桁（`"03201"`）です。
- データはパッケージに同梱しているので、実行時にネットワーク接続は不要です。

## インストール

```sh
npm install @kurashina-design/machi-regions
```

Node.js 22 以降で動きます（`engines`）。CIでは Node.js 22 と 24 で検証しています。TypeScriptの型定義を同梱しています。

## 使い方

ES Modules と CommonJS のどちらからも使えます。

```js
import { getMunicipality, listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const prefectures = listPrefectures().items;      // コード順の47都道府県
const iwate = listMunicipalities("03").items;     // 岩手県の市区町村
const morioka = getMunicipality("03201");         // 未登録のコードなら null
const belongsToIwate = morioka?.item.prefectureCode === "03";
```

```js
const { listMunicipalities } = require("@kurashina-design/machi-regions");

// 札幌市本体を省き、札幌市中央区などの行政区を残す
const hokkaido = listMunicipalities("01", { excludeDesignatedCities: true }).items;
```

| 関数 | 結果 |
| --- | --- |
| `listPrefectures()` | コード順の都道府県一覧を `items` に返す |
| `prefecturesByCode()` | 2桁コードから都道府県を引く読み取り専用の辞書を `byCode` に返す。列挙順は保証しない |
| `listMunicipalities(prefectureCode, options?)` | コード順の市区町村・行政区一覧を `items` に返す。未登録のコードには空の一覧 |
| `getPrefecture(code)` | 都道府県を `item` に返す。未登録のコードには `null` |
| `getMunicipality(code)` | 市区町村・行政区の詳細を `item` に返す。未登録のコードには `null` |
| `getPrefectureWithMunicipalities(code, options?)` | 都道府県とその市区町村・行政区の一覧を返す。未登録のコードには `null` |
| `searchPrefectures(query)` | 名前・カナ・ローマ字で都道府県を検索し、一致した順に `items` に返す |
| `searchMunicipalities(query, options?)` | 名前・カナ・ローマ字で市区町村・行政区を検索し、一致した順に `items` に返す |

どの結果にも、出典の `source` とデータ基準日の `asOf` が付きます。結果は凍結したオブジェクトで、`JSON.stringify` でそのままJSONにできます。

### 名前からの検索

```js
import { searchMunicipalities } from "@kurashina-design/machi-regions";

const found = searchMunicipalities("福岡県粕屋郡粕屋町", { limit: 20 });
// 先頭の1件を答えにするのは、完全一致が1件だけのとき
if (found.items.length > 0 && found.topMatchType === "exact" && found.topMatchCount === 1) {
  console.log(found.items[0].code); // "40349"（糟屋郡粕屋町）
}
```

郡を省いた名前、都道府県名を付けた名前、ひらがな、ローマ字でも引けます。「粕屋郡」（正しくは糟屋郡）のような表記揺れは、登録した別名で扱います。結果には、該当件数の `totalMatches`、先頭の一致の種類の `topMatchType`、先頭と同じ順位の件数の `topMatchCount` が付きます。オプションは `prefectureCode`、`excludeDesignatedCities`、`limit` です。

引数・戻り値・各フィールドの意味は [APIリファレンス](https://github.com/kurashina-design/machi-regions/blob/main/docs/api-reference.ja.md) を参照してください。検索の照合規則は[名前検索の照合規則](https://github.com/kurashina-design/machi-regions/blob/main/docs/name-search.ja.md)にあります。

## リポジトリのサンプル

[リポジトリ](https://github.com/kurashina-design/machi-regions)の `nodejs/` で `npm ci` を実行した後、次を試せます。

- `npm run example:console` は、公開関数の呼び出し結果をターミナルに表示します。別の地域を調べるには[コンソールサンプル](https://github.com/kurashina-design/machi-regions/blob/main/nodejs/examples/console/index.mjs)を書き換えてください。
- `npm run example` は、2段プルダウンのサンプルを起動します。表示されるURL（既定は <http://127.0.0.1:3000>）を開きます。都道府県を変えると市区町村・行政区の選択がクリアされ、候補が入れ替わります。「選択を確認」を押すと、サーバーが送信されたコードの所属関係を照合します。

## データの出典

デジタル庁「[アドレス・ベース・レジストリ](https://dataset.address-br.digital.go.jp/)」の都道府県マスター、市区町村マスター、各位置参照拡張を Kurashina Design が加工して作成しました。利用条件は[公共データ利用規約（第1.0版）（PDL1.0）](https://www.digital.go.jp/policies/base_registry_address_tos)です。出典と加工内容の詳細はパッケージに同梱した `NOTICE` にあります。

## ライセンス

コードは [Apache License 2.0](https://github.com/kurashina-design/machi-regions/blob/main/LICENSE)、同梱の地域データは公共データ利用規約（第1.0版）（PDL1.0）に従います。パッケージのメタデータでは `Apache-2.0 AND LicenseRef-PDL-1.0` と表します。適用範囲と、データを使うときの出典の書き方は [LICENSING.md](https://github.com/kurashina-design/machi-regions/blob/main/LICENSING.md) を参照してください。machi-regions、Kurashina Design、jomon-imago の名前とロゴはライセンスの許諾に含まれません。

Copyright 2026 Tomohiro Kaneda (Kurashina Design)

## リンク

- [Webサイト](https://machi-regions.kurashina.jp/ja)
- [ソースコードとほかの言語版](https://github.com/kurashina-design/machi-regions)
- [不具合の報告](https://github.com/kurashina-design/machi-regions/issues)
