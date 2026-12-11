# machi-regions APIリファレンス

[English](api-reference.md)

Node.js・Python・Javaは同じ地域データをパッケージに同梱します。呼び出しにネットワーク接続は不要です。セットアップは [Node.js版](../nodejs/README.ja.md)、[Python版](../python/README.ja.md)、[Java版](../java/README.ja.md) を参照してください。

## 関数と戻り値

コードは先頭ゼロを含む文字列です。都道府県は2桁（`"03"`）、市区町村・行政区は5桁（`"03201"`）を渡します。

| 操作 | Node.js / Java | Python | 結果 |
| --- | --- | --- | --- |
| 都道府県一覧 | `listPrefectures()` | `list_prefectures()` | `items` にコード順の都道府県 |
| 都道府県辞書 | `prefecturesByCode()` | `prefectures_by_code()` | `byCode` / `by_code` に2桁コードから都道府県への読み取り専用の辞書。列挙順は未規定 |
| 市区町村・行政区一覧 | `listMunicipalities(prefectureCode, …)` | `list_municipalities(prefecture_code, …)` | `items` にコード順の一覧。不正・未登録のコードには空の一覧 |
| 都道府県逆引き | `getPrefecture(code)` | `get_prefecture(code)` | `item` に都道府県。不正・未登録のコードには `null` / `None` |
| 市区町村・行政区逆引き | `getMunicipality(code)` | `get_municipality(code)` | `item` に市区町村・行政区の詳細。不正・未登録のコードには `null` / `None` |
| 都道府県とその市区町村を一括取得 | `getPrefectureWithMunicipalities(prefectureCode, …)` | `get_prefecture_with_municipalities(prefecture_code, …)` | 都道府県フィールドと `municipalities` をトップレベルに返す。不正・未登録のコードには `null` / `None` |

一覧と一括取得には、政令指定都市本体を省き、行政区を残すオプションがあります。省略時は本体も含みます。

| 言語 | 指定方法の例 |
| --- | --- |
| Node.js | `listMunicipalities("01", { excludeDesignatedCities: true })` |
| Python | `list_municipalities("01", exclude_designated_cities=True)` |
| Java | `MachiRegions.listMunicipalities("01", true)` |

辞書に未登録のコードは含まれません。取得時はNode.jsで `undefined`、Javaの `Map.get` で `null`、Pythonの添字アクセスで `KeyError` になります。Pythonの `dict` 相当の `get` を使うと `None` を返します。

## 名前からの検索

| 操作 | Node.js / Java | Python |
| --- | --- | --- |
| 都道府県を名前で検索 | `searchPrefectures(query)` | `search_prefectures(query)` |
| 市区町村・行政区を名前で検索 | `searchMunicipalities(query, …)` | `search_municipalities(query, …)` |

表示名・カタカナ読み・ローマ字のどれでも検索できます。市区町村は、郡を省いた名前（「紫波町」）、行政区の区名だけ（「中央区」）、都道府県名を付けた名前（「岩手県紫波町」「北海道中央区」、読みの「いわてけんしわちょう」、ローマ字の「Iwate-ken Shiwa-cho」）でも引けます。都道府県名だけでは市区町村を返しません。都道府県ごとの一覧には `listMunicipalities` を使います。

検索語は、全角・半角、平仮名・片仮名、空白、ローマ字の大文字・小文字と長音記号（`Chūō`）の違いを区別しません。名前では「ヶ」「ヵ」「ケ」と「之」「ノ」「の」を同じ文字として扱います。名前のキーでは、登録された文字の置き換え（﨑・髙など）も使います。地名ごとの旧字体・略字は登録した別名で扱います（例: 「粕屋郡」→ 糟屋郡、「塩釜市」→ 塩竈市、「竜ケ崎市」→ 龍ケ崎市）。別名の一覧は同梱の `search-aliases.json` にあります。結果に返す名前は常にABRの表記です。ローマ字はハイフンも除いて比べます。正規化して空になった検索キーは照合しません。都道府県名を付けたキーは、その後に文字が続く場合の完全一致・前方一致に使います。

### 戻り値

一覧と同じ `items`・`source`・`asOf` に、件数のフィールドが付きます。`items` の項目は逆引きと同じで、市区町村には `prefectureCode` が含まれます。

| フィールド | Python | 内容 |
| --- | --- | --- |
| `items` | `items` | 一致した項目。完全一致、前方一致、部分一致の順。同じ種類では、正式な表記で一致したもの、「ヶ」などの揺れで一致したもの、別名で一致したものの順。その次はコード順 |
| `totalMatches` | `total_matches` | 絞り込みの後、件数の上限を適用する前の該当件数 |
| `topMatchType` | `top_match_type` | 先頭の項目の一致の種類。`"exact"`・`"prefix"`・`"partial"`。該当なしなら `null` / `None` |
| `topMatchCount` | `top_match_count` | 先頭の項目と同じ順位の件数。該当なしなら0 |

同じ名前の市区町村は複数あります（「伊達市」は北海道と福島県）。先頭の1件を答えとして使うのは、`items` が空でなく、`topMatchType` が `"exact"` で `topMatchCount` が1のときにしてください。

### 市区町村の検索のオプション

| オプション | 内容 |
| --- | --- |
| `prefectureCode` | 2桁の都道府県コードで絞り込む。未登録のコードなら該当なし。`null` / `None` は指定なし |
| `excludeDesignatedCities` | 政令指定都市本体を省き、行政区を残す |
| `limit` | 返す項目数の上限。省略または `null` / `None` で上限なし。0以下なら `items` は空で、件数は返る |

| 言語 | 指定方法の例 |
| --- | --- |
| Node.js | `searchMunicipalities("中央区", { prefectureCode: "01", limit: 20 })` |
| Python | `search_municipalities("中央区", prefecture_code="01", limit=20)` |
| Java | `MachiRegions.searchMunicipalities("中央区", MunicipalitySearchOptions.builder().prefectureCode("01").limit(20).build())` |

`limit` は符号付き32ビットの整数です。Node.jsは整数でない値（`1.5`、`NaN`、真偽値、文字列など）に `TypeError`、範囲外の値に `RangeError` を投げます。Pythonは `int` 以外（`bool` と `float` を含む）に `TypeError`、範囲外の値に `ValueError` を送出します。オプションは検索語より先に確かめます。検索語が空文字、空白だけ、文字列以外（`null` / `None` を含む）の場合は、例外にせず空の `items` を返します。

3言語で同じ結果になることを保証するのは、ASCII、全角英数字、平仮名、片仮名、半角片仮名、CJK統合漢字、ラテン文字の補助と拡張A、およびその結合文字でできた検索語です。それ以外の文字を含む検索語は、実行環境のUnicodeの版によって結果が変わることがあります。照合と並び順の規則の詳細は [名前検索の照合規則](name-search.ja.md) にあります。

## 項目のフィールド

以下はNode.jsとJavaのフィールド名です。Javaは `nameRomaji()` のようなアクセサー、Pythonは `item["name_romaji"]` のようなスネークケースのキーを使います。

| フィールド | 型と意味 | 対象 |
| --- | --- | --- |
| `code` | 文字列の地域コード | 全項目 |
| `name`、`nameKana`、`nameRomaji` | 表示名、カタカナ読み、ローマ字。市区町村では該当する郡・市区町村・行政区を順につなぐ。ローマ字の区切りは半角空白 | 全項目 |
| `latitude`、`longitude` | ABR代表点の緯度・経度。単位は度、座標参照系はJGD2011（EPSG:6668）。代表点がない場合は両方とも `null` / `None` | 全項目 |
| `municipalityType` | 市区町村・行政区の区分 | 市区町村の一覧と詳細 |
| `county`、`countyKana`、`countyRomaji` | 郡名と読み。郡に属さない場合はすべて `null` / `None` | 市区町村の一覧と詳細 |
| `town`、`townKana`、`townRomaji` | 町・村の名前と読み。市・区の場合はすべて `null` / `None` | 市区町村の一覧と詳細 |
| `prefectureCode` | 所属都道府県の2桁コード | 市区町村の詳細 |
| `city`、`cityKana`、`cityRomaji` | 市・区・町・村の名前と読み。政令指定都市の行政区では親の市名 | 市区町村の詳細 |
| `ward`、`wardKana`、`wardRomaji` | 政令指定都市の行政区名と読み。該当しなければすべて `null` / `None` | 市区町村の詳細 |

`municipalityType`（Pythonでは `municipality_type`）の値は次の6つです。Javaのenum定数は大文字（`DESIGNATED_CITY_WARD` など）で、JacksonのJSON出力はこの小文字の値に揃います。

| 値 | 区分 | 例 |
| --- | --- | --- |
| `city` | 一般の市 | 盛岡市 |
| `town` | 町 | 紫波町 |
| `village` | 村 | 鶴居村 |
| `designated_city` | 政令指定都市本体 | 札幌市 |
| `designated_city_ward` | 政令指定都市の行政区 | 札幌市中央区 |
| `special_ward` | 東京都の特別区 | 千代田区 |

区分は共通データの生成時にABRの項目とコードから判定します。政令指定都市本体を省くオプションは、`designated_city` の項目を省きます。

## 出典と基準日

該当するレスポンスには、出典の `source` と基準日の `asOf`（Pythonでは `as_of`、形式は `YYYY-MM-DD`）が付きます。一括取得の出典は市区町村一覧のものです。

`asOf` は、同梱したABRの施行日・廃止日に基づき、この日に有効な都道府県・市区町村を抽出した基準日です。ABRの配布ファイルが最新であることと、総務省の「都道府県コード及び市区町村コード」とコード・名前が一致することを確かめた日を使います。ABRと総務省の一覧のどちらにも反映されていない変更までは保証しません。

出典のフィールドは `publisher`（提供者）、`dataset`（データセット名）、`url`（配布元）、`license`（利用条件）、`processedBy` / `processed_by`（加工主体）、`lastModified` / `last_modified`（元の配布ファイルの更新日。配布元の HTTP `Last-Modified` から取った `YYYY-MM-DD`）です。都道府県の結果は都道府県マスター、市区町村の結果は市区町村マスターの日付です。代表点の出典は [共通データ](../data/regions.json) の `sources` に記録しています。

## JSONへの変換

3言語とも、同じ呼び出しから同じキー名のJSONを作れます。キーはcamelCaseです。

| 言語 | 方法 |
| --- | --- |
| Node.js | `JSON.stringify(result)` |
| Python | `json.dumps(to_json_compatible(result), ensure_ascii=False)` |
| Java | Jacksonの `ObjectMapper` で `writeValueAsString(result)` |

Pythonの `to_json_compatible(result)` は、読み取り専用のマッピングを `dict` に、タプルを `list` に変換し、キーをNode.js・Javaと同じcamelCaseにした複製を返します。`by_code` のキーの地域コードはそのままです。未登録のコードで返った `None` は `None` のまま返します。型注釈では引数を公開関数のレスポンスと `None` に限っていますが、実行時にレスポンスの構造までは検証しません。マッピング以外の値を渡した場合と、JSONにできない値（文字列・数値・真偽値・`None`・マッピング・タプル・リスト以外）を含む場合は `TypeError` になります。戻り値の型は `dict[str, JsonValue]` です。Python内でsnake_caseのまま扱う場合は `json.dumps(result, default=dict)` を使います。

## 配布物の型

- **Node.js** は、npmパッケージに同梱したTypeScriptの宣言ファイルを参照します。公開型はパッケージから `import type` で読み込めます。[公開型の定義](../nodejs/src/types.ts)
- **Python** は、wheelに同梱した型注釈と `py.typed` を参照します。戻り値の型はパッケージから読み込め、型チェッカーは `item["municipality_type"]` を `MunicipalityType` として扱います。レスポンスの外側は辞書、一覧はタプル、項目とコード辞書は読み取り専用のマッピングです。[公開型の定義](../python/src/machi_regions/_types.py)
- **Java** は、JARの公開クラス、ジェネリクス、enumを参照します。たとえば逆引きの市区町村は `MachiRegions.RegionLookup<MachiRegions.Municipality>` です。アクセサーの戻り値が `null` になり得る条件は上記のとおりです。結果の型は読み取り専用で、公開のコンストラクタはありません。JacksonでJSONにはできますが、JSONから結果の型を作り直すことはAPIとして保証しません。[公開APIの定義](../java/src/main/java/jp/kurashina/machiregions/MachiRegions.java)
