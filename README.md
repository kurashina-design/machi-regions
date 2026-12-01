# machi-regions

日本の都道府県・市区町村・行政区の名前とコードを、Node.js・Python・Javaでオフライン利用するためのライブラリです。

## 共通データ

3言語の関数、引数、レスポンスの型とフィールドは [APIリファレンス](docs/api-reference.md) を参照してください。

[regions.json](data/regions.json) は都道府県47件と市区町村・行政区1,918件を収録しています。市区町村の配列には、ABRに掲載されている政令指定都市本体とその行政区、北方領土の6村が含まれます。郡は町村の `county` に入ります。

[search-aliases.json](data/search-aliases.json) は、名前検索で使う表記揺れの表です（「粕屋郡」→ 糟屋郡など）。ABRのデータではなく、このプロジェクトが作成したものです。項目を追加するときは、別名が別の市区町村の名前とぶつからないことを `python/tests/test_api.py` の検査で確かめます。

都道府県コードは2桁、市区町村・行政区のコードは5桁の文字列です。市区町村・行政区には都道府県コードと、表示名を構成する郡・市区町村・行政区の内訳が入ります。表示名の例は「千代田区」「福岡市中央区」「紫波郡紫波町」です。

出典はデジタル庁の[アドレス・ベース・レジストリ](https://dataset.address-br.digital.go.jp/)の都道府県マスターと市区町村マスターです。Kurashina Design がコードの抽出と表示名の組み立てを行い、共通JSONに加工しました。出典ごとのダウンロードURL、配布ファイルの更新日、展開後のCSVの SHA-256 を JSON の `sources` に記録しています。[アドレス・ベース・レジストリの利用規約（PDL-1.0）](https://www.digital.go.jp/policies/base_registry_address_tos)

都道府県と市区町村・行政区の各項目には、ABR代表点の `latitude`（緯度）と `longitude`（経度）が入ります。単位は度、座標参照系はJGD2011（EPSG:6668）です。代表点がない場合は両方とも `null` です。「紫波郡紫波町」の座標は紫波町の代表点です。

代表点はデジタル庁の[都道府県位置参照拡張](https://data.address-br.digital.go.jp/mt_pref_pos/mt_pref_pos_all.csv.zip)と[市区町村位置参照拡張](https://data.address-br.digital.go.jp/mt_city_pos/mt_city_pos_all.csv.zip)をKurashina Designが加工したものです。位置参照CSVの出典は共通JSONの `sources.prefecturesPosition` と `sources.municipalitiesPosition` に記録しています。

## Node.js版

`nodejs/` にNode.js版のソースとサンプルがあります。各言語で使う元データと生成スクリプトは、ルートの `data/` と `scripts/` にあります。

```sh
cd nodejs
npm ci
npm run build
```

```js
import { getMunicipality, listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const prefectures = listPrefectures();
const iwate = listMunicipalities("03");
const morioka = getMunicipality("03201");
const belongsToIwate = morioka?.item.prefectureCode === "03";
```

| 関数 | 結果 |
| --- | --- |
| `listPrefectures()` | 都道府県の表示名、2桁コード、カタカナ読み、ローマ字表記を `items` に返す |
| `prefecturesByCode()` | 2桁コードをキーにした全都道府県の読み取り専用辞書を `byCode` に返す |
| `listMunicipalities(prefectureCode, options?)` | 市区町村・行政区の表示名、5桁コード、カタカナ読み、ローマ字表記を `items` に返す |
| `getPrefecture(code)` | 都道府県の表示名、コード、カタカナ読み、ローマ字表記を `item` に返す |
| `getPrefectureWithMunicipalities(code, options?)` | 都道府県の情報をトップレベルに、その市区町村・行政区の一覧を `municipalities` に返す |
| `getMunicipality(code)` | 一覧の項目に加え、所属都道府県コードと郡・市区町村・行政区ごとの名前、カタカナ読み、ローマ字表記を `item` に返す |
| `searchPrefectures(query)` | 名前・カナ・ローマ字で都道府県を検索し、一致した順に `items` に返す |
| `searchMunicipalities(query, options?)` | 名前・カナ・ローマ字で市区町村・行政区を検索し、一致した順に `items` に返す。表記揺れの別名は `data/search-aliases.json` にある。詳しくは[APIリファレンス](docs/api-reference.md#名前からの検索) |

カタカナ読みは `nameKana`、ローマ字表記は `nameRomaji` に入ります。市区町村・行政区は、ABRの郡・市区町村・行政区のうち該当する部分を順につなぎます。たとえば福岡市中央区は `フクオカシチュウオウク` と `Fukuoka-shi Chuo-ku` です。逆引きで該当する郡や行政区がない場合、それぞれの名前・読み・ローマ字表記は `null` です。

各結果には出典の `source` と抽出基準日の `asOf` が含まれます。不正・未登録のコードを渡すと、市区町村一覧は空の `items` を返し、逆引きは `null` を返します。ビルド時に共通JSONをパッケージ用にコピーするため、実行時はオフラインで利用できます。[TypeScriptの型定義](nodejs/src/types.ts)

都道府県を起点にデータを扱う場合は、`getPrefectureWithMunicipalities("01")` を使います。結果の `name` は「北海道」で、`municipalities` に一覧が入ります。不正・未登録のコードには `null` を返します。どちらの関数も `excludeDesignatedCities` を指定できます。

`listMunicipalities` の第2引数に `{ excludeDesignatedCities: true }` を渡すと、政令指定都市本体を一覧から省き、その行政区を残します。既定値は `false` です。政令指定都市本体も `getMunicipality` で逆引きできます。

```js
// 札幌市を省き、札幌市中央区や札幌市北区は残す。
const hokkaido = listMunicipalities("01", { excludeDesignatedCities: true });
```

`prefecturesByCode().byCode["03"]` は岩手県の項目を返し、未登録コードには `undefined` を返します。辞書の列挙順は保証しません。コード順で表示する場合は `listPrefectures().items` を使います。

### コンソールのサンプル

`nodejs/` で `npm ci` の後に `npm run example:console` を実行すると、公開関数の呼び出し結果がターミナルに表示されます。別の地域を調べるには [コンソールサンプル](nodejs/examples/console/index.mjs) のコードを書き換えてください。

### 2段プルダウンのサンプル

`nodejs/` で `npm ci` の後に `npm run example` を実行し、ターミナルに表示されるURL（既定は <http://127.0.0.1:3000>）を開きます。都道府県を変えると市区町村・行政区の選択がクリアされ、候補が入れ替わります。「選択を確認」を押すと、サーバーが送信されたコードの所属関係を照合します。

一覧の各項目と逆引きの両方で、郡名を `county`、町・村の名前を `town` に返します。それぞれに `Kana` と `Romaji` のフィールドがあり、該当しない場合は `null` です。逆引きの `city` は市・区・町・村を含む既存の市区町村名です。

### 市区町村の区分

市区町村の一覧と逆引きは `municipalityType`（Pythonでは `municipality_type`）を返します。都道府県と一緒に取得する市区町村一覧にも含まれます。

| 値 | 区分 | 例 |
| --- | --- | --- |
| `city` | 一般の市 | 盛岡市 |
| `town` | 町 | 紫波町 |
| `village` | 村 | 鶴居村 |
| `designated_city` | 政令指定都市本体 | 札幌市 |
| `designated_city_ward` | 政令指定都市の行政区 | 札幌市中央区 |
| `special_ward` | 東京都の特別区 | 千代田区 |

分類は共通データの生成時にABRの項目とコードから判定します。政令指定都市本体の除外オプションは `designated_city` の項目を省きます。

## Python版

リポジトリルートで `python3 -m pip install ./python` を実行すると、共通JSONを同梱したPython版をインストールできます。公開関数の使い方は [Python版のREADME](python/README.md) を参照してください。

## Java版

実行環境はJava 8以降です。JDK 17以降とMavenを使い、リポジトリのルートで `mvn -f java/pom.xml verify` を実行すると、共通JSONを同梱したJava 8対応のJARが生成されます。[Java版のビルド手順とAPIの使用例](java/README.md)

## MCPサーバー

`@kurashina-design/machi-regions-mcp` は、AIクライアントから6つの検索・取得・一覧ツールを使えるローカルMCPサーバーです。本体と同じ版のデータを使い、実行中は外部通信を行いません。

```bash
npx -y @kurashina-design/machi-regions-mcp
```

クライアントへの登録方法、ツール一覧、入力制約は [MCPサーバーのREADME](mcp/README.md) を参照してください。

## Webサイト

`site/` は、英語と日本語のドキュメントと、動くデモ付きの使用例14件を載せたWebサイトです（Nuxt・Nuxt UI・Nuxt Content）。Node.js版のソースを直接読み込むので、どのデモもこのリポジトリのデータで動きます。公開先は https://machi-regions.kurashina.jp/ の予定です。リポジトリが公開されるまで、[Pages](.github/workflows/pages.yml) のワークフローは実行されません。

```bash
cd site
npm install
npm run dev       # http://localhost:4700
npm run generate  # 静的サイトを .output/public に書き出す
npm run preview   # 書き出したサイトを http://localhost:4710 で確認
```

使用例を追加するときは、`site/app/examples/` に Vue の単一ファイルコンポーネントを置き、`site/content/en/examples/` と `site/content/ja/examples/` に同じ名前の Markdown を書きます。ページには、そのファイルがそのままソースとして表示されます。

使用例の最後の節「各言語で」は、`site/snippets/` の Node.js・Python・Java のコードと、3言語がそろって出すべき出力（`.out`）から作ります。コードを変えたら次のようにページを更新します。CI は同じ確認（`check`）を Node.js 22・Python 3.11・Java 8 で行い、3言語の出力が一致しない、またはページが古いと失敗します。

```bash
(cd nodejs && npm run build)
mvn -q -f java/pom.xml -DskipTests package dependency:copy-dependencies -DincludeScope=runtime
python3 scripts/site_snippets.py write --java-classpath "java/target/machi-regions-0.0.0.jar:java/target/dependency/*"
```

## バージョン

Node.js・Python・Javaの3つのパッケージとMCPサーバーは、同じバージョン番号で公開します。番号は [Semantic Versioning](https://semver.org/lang/ja/) に従います。

| 変更 | 上げる番号 | 例 |
| --- | --- | --- |
| 互換性を壊すAPIの変更（関数・フィールドの削除や改名、戻り値の形の変更） | メジャー | 1.4.0 → 2.0.0 |
| 機能の追加と、地域データの更新（合併・分割・名称変更・区分の変更・代表点の変更、表記揺れの追加） | マイナー | 1.4.0 → 1.5.0 |
| データを変えないバグ修正 | パッチ | 1.4.0 → 1.4.1 |

- 合併などで市区町村コードがなくなることも、データの更新としてマイナーで公開します。APIの形は変わらず、実在する市区町村を正しく表すための変更だからです。追加・削除・名称変更したコードは、リリースノートに一覧にします。
- データの新しさは、バージョン番号ではなく `asOf`（その日に有効な都道府県・市区町村）と `source.lastModified`（元の配布ファイルの更新日）で示します。リリースノートにも書きます。
- `^1.0.0` のように指定すると、データの更新は自動で届き、互換性を壊す変更は届きません。

## 開発とテスト

[Package CI](.github/workflows/ci.yml) は、`main` へのプッシュとプルリクエストで実行されます。GitHubのActions画面から手動で実行することもできます。

| ジョブ | 配布物の検証 |
| --- | --- |
| Node.js 22・24 | npmパッケージを一時ディレクトリにインストールして共通APIテストとESMのimportを実行 |
| MCP (Node.js 22・24) | 本体とMCPのnpmパッケージを空の利用側ディレクトリに入れ、旧版・2026-07-28版のstdio接続を実行 |
| Python 3.11 | sdistからwheelを作り、新しい仮想環境にインストールして共通APIテストと `mypy --strict` を実行 |
| Java | JDK 17でビルドし、Java 8で共通APIテストと配布JARの動作確認を実行 |

各ジョブは配布物に含まれる地域データを共通JSONと照合します。

PythonのジョブはDockerで手元でも再現できます。CIと同じ [scripts/ci/python-package.sh](scripts/ci/python-package.sh) をPython 3.11のコンテナで実行し、手元の作業ツリーには書き込みません。

```sh
docker compose run --rm python311
```成功したジョブの配布物は、Actionsの実行結果から7日間ダウンロードできます。

Node.js版の依存関係とPython版をインストールした後、リポジトリルートから実行します。3言語で同じ [APIテストケース](tests/api-cases.json) を使います。

```sh
npm --prefix nodejs test
npm --prefix mcp test
python3 -m unittest discover -s python/tests
mvn -f java/pom.xml verify
```

## ライセンス

コードは [Apache License 2.0](LICENSE) です。同梱の地域データ（`data/regions.json` と各パッケージの `regions.json`）は、デジタル庁「アドレス・ベース・レジストリ」を加工したもので、公共データ利用規約（第1.0版）（PDL1.0）に従います。適用範囲、データを使うときの出典の書き方、名前とロゴの扱いは [LICENSING.md](LICENSING.md)、データの出典と加工内容は [NOTICE](NOTICE) にあります。

machi-regions は Kurashina Design が開発しています。jomon-imago は Kurashina Design のブランドです。

Copyright 2026 Tomohiro Kaneda (Kurashina Design)

## 再生成

Python 3.11以降の標準ライブラリで生成できます。各 `--*-last-modified` はZIP配布時の HTTP `Last-Modified` に基づく日付で、公開APIの `source.lastModified` になります。`--as-of` はCSV内の施行日・廃止日でどの日に有効な行を抽出するかの基準日で、公開APIの `asOf` になります。

`asOf` には、次の2つを確かめた日を指定します。確かめずに日付だけを進めると、その日までのデータを保証したように見えるので、必ず両方を行います。

1. ABRの4つの配布ファイルが最新であること。HTTP `Last-Modified` を確かめ、展開後のCSVの SHA-256 を `data/regions.json` の `sources` の `csvSha256` と比べます。変わっていれば、新しい日付で生成し直し、差分を確かめます。
2. 生成したデータのコードと名前が、総務省「[都道府県コード及び市区町村コード](https://www.soumu.go.jp/denshijiti/code.html)」のExcelファイルと一致すること。`scripts/check_mic_codes.py` で確かめます。総務省の表記が登録済みの表記揺れ（梼原町など）と一致する名前は、違いとして扱いません。

ABRや総務省の一覧に、まだ反映されていない変更までは保証できません。`asOf` は「同梱したABRの施行日・廃止日に基づき、この日に有効な行を抽出した日」です。

```sh
curl -fL https://data.address-br.digital.go.jp/mt_pref/mt_pref_all.csv.zip -o /tmp/mt_pref_all.csv.zip
curl -fL https://data.address-br.digital.go.jp/mt_city/mt_city_all.csv.zip -o /tmp/mt_city_all.csv.zip
curl -fL https://data.address-br.digital.go.jp/mt_pref_pos/mt_pref_pos_all.csv.zip -o /tmp/mt_pref_pos_all.csv.zip
curl -fL https://data.address-br.digital.go.jp/mt_city_pos/mt_city_pos_all.csv.zip -o /tmp/mt_city_pos_all.csv.zip

python3 scripts/generate_regions.py \
  --pref /tmp/mt_pref_all.csv.zip \
  --city /tmp/mt_city_all.csv.zip \
  --pref-last-modified 2024-03-12 \
  --city-last-modified 2024-03-12 \
  --pref-pos /tmp/mt_pref_pos_all.csv.zip \
  --city-pos /tmp/mt_city_pos_all.csv.zip \
  --pref-pos-last-modified 2024-03-12 \
  --city-pos-last-modified 2024-03-14 \
  --as-of 2026-12-02 \
  --output data/regions.json

curl -fL https://www.soumu.go.jp/main_content/000925835.xlsx -o /tmp/mic-codes.xlsx  # 総務省のページから最新のExcelファイルのURLを確かめる
python3 scripts/check_mic_codes.py /tmp/mic-codes.xlsx
```

同じ入力CSVと日付からは同じJSONが生成されます。配布URLの内容が更新された場合は、`csvSha256` で元データの変更を確認できます。
