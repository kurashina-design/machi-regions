# machi-regions

[English](README.md)

日本の都道府県・市区町村・政令指定都市の行政区の名前とコードを、Node.js・Python・Javaでオフライン利用するためのライブラリです。名前検索と、ローカルのMCPサーバーも提供します。フォームの都道府県・市区町村の選択肢、送信された地域コードの検証、地域別の集計に使えます。

- 都道府県47件と市区町村・行政区1,918件。それぞれにコード、名前、カタカナ読み、ローマ字表記、代表点があります。市区町村には区分と郡も入ります。
- コードは先頭のゼロを含む文字列です。都道府県は2桁（`"03"`）、市区町村・行政区は5桁（`"03201"`）です。
- データは各パッケージに同梱しているので、実行時に何も取得しません。
- デジタル庁の[アドレス・ベース・レジストリ](https://dataset.address-br.digital.go.jp/)から作り、2026-12-11に総務省の全国地方公共団体コードの一覧と照合しました（`asOf`）。

Webサイトとドキュメント: <https://machi-regions.kurashina.jp/ja>

## パッケージ

どのパッケージも、同じデータ、同じAPI、同じ版番号です。

| パッケージ | インストール | ドキュメント |
| --- | --- | --- |
| Node.js 22以降 | `npm install @kurashina-design/machi-regions` | [nodejs/README.ja.md](nodejs/README.ja.md) |
| Python 3.11以降 | `pip install machi-regions` | [python/README.ja.md](python/README.ja.md) |
| Java 8以降 | Maven Central の `jp.kurashina:machi-regions` | [java/README.ja.md](java/README.ja.md) |
| MCPサーバー | `npx -y @kurashina-design/machi-regions-mcp` | [mcp/README.ja.md](mcp/README.ja.md) |

3言語の関数、オプション、フィールドは [APIリファレンス](docs/api-reference.ja.md) にあります。名前検索の規則は [名前検索の照合規則](docs/name-search.ja.md) にあります。

## 使い始める

```js
import { getMunicipality, listMunicipalities, searchMunicipalities } from "@kurashina-design/machi-regions";

listMunicipalities("03").items;               // 岩手県の市区町村（コード順）
getMunicipality("03201")?.item.name;          // "盛岡市"
getMunicipality("99999");                     // 未登録のコードなら null

const found = searchMunicipalities("福岡県粕屋郡粕屋町");
if (found.items.length > 0 && found.topMatchType === "exact" && found.topMatchCount === 1) {
  console.log(found.items[0].code);           // "40349"（糟屋郡粕屋町。表記揺れの別名で一致）
}
```

Pythonは同じ名前のスネークケース（`list_municipalities`、`get_municipality`、`search_municipalities`）、Javaは `MachiRegions` の静的メソッドです。どの結果にも、出典の `source` と、データを確かめた日の `asOf` が付きます。

名前検索は、名前、カタカナ・ひらがなの読み、ローマ字表記で引けます。郡や都道府県名を前に付けてもよく、よくある表記揺れも扱います。同じ名前の市区町村があるので（「伊達市」は北海道と福島県）、先頭の1件を答えにするのは、`topMatchType` が `"exact"` で `topMatchCount` が1のときだけにしてください。

## データ

[regions.json](data/regions.json) は都道府県47件と市区町村・行政区1,918件を収録しています。市区町村には、ABRに掲載されている政令指定都市本体とその行政区、北方領土の6村が含まれます。郡は項目にはならず、町村の `county` に入ります。

出典はデジタル庁の[アドレス・ベース・レジストリ](https://dataset.address-br.digital.go.jp/)の都道府県マスターと市区町村マスターです。Kurashina Design がコードの抽出と表示名（「千代田区」「福岡市中央区」「紫波郡紫波町」など）の組み立てを行いました。出典ごとのダウンロードURL、配布ファイルの更新日、展開後のCSVの SHA-256 を JSON の `sources` に記録しています。

`latitude`（緯度）と `longitude`（経度）は、[都道府県](https://data.address-br.digital.go.jp/mt_pref_pos/mt_pref_pos_all.csv.zip)と[市区町村](https://data.address-br.digital.go.jp/mt_city_pos/mt_city_pos_all.csv.zip)の位置参照拡張から取ったABR代表点です。単位は度、座標参照系はJGD2011（EPSG:6668）です。代表点がない場合は両方とも `null` です。

[search-aliases.json](data/search-aliases.json) は、名前検索で使う表記揺れの表です（「粕屋郡」→ 糟屋郡など）。ABRのデータではなく、このプロジェクトが作成したものです。項目を追加するときは、別名が別の市区町村の名前とぶつからないことを `python/tests/test_api.py` の検査で確かめます。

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

変更の一覧は [CHANGELOG.ja.md](CHANGELOG.ja.md) にあります。

## 開発とテスト

[Package CI](.github/workflows/ci.yml) は、`main` へのプッシュとプルリクエストで実行されます。GitHubのActions画面から手動で実行することもできます。ソースではなく、公開するものと同じ配布物を試します。

| ジョブ | 確かめること |
| --- | --- |
| Node.js 22・24 | npmパッケージを一時ディレクトリにインストールし、共通APIテスト、ESMのimport、strictなTypeScriptの型を確かめる |
| MCP（Node.js 22・24） | 本体とMCPのnpmパッケージを空の利用側プロジェクトに入れ、旧版・2026-07-28版のstdio接続を確かめる |
| Python 3.11 | sdistからwheelを作り、新しい仮想環境にインストールして共通APIテストと `mypy --strict` を実行する |
| Java | JDK 17でビルドし、Java 8で共通APIテストと配布JARの動作を確かめる |
| Webサイト | 型検査と静的生成を行い、すべての使用例を3言語で実行して出力を比べる |

各ジョブは配布物に含まれる地域データを共通JSONと照合し、Pythonのジョブは全パッケージの版番号が同じことを確かめます。成功したジョブの配布物は、Actionsの実行結果から7日間ダウンロードできます。

3言語で同じ [APIテストケース](tests/api-cases.json) を使います。Node.js版の依存関係とPython版をインストールした後、リポジトリルートから実行します。

```sh
npm --prefix nodejs test
npm --prefix mcp test
python3 -m unittest discover -s python/tests
mvn -f java/pom.xml verify
```

PythonのジョブはDockerで手元でも再現できます。CIと同じ [scripts/ci/python-package.sh](scripts/ci/python-package.sh) をPython 3.11のコンテナで実行し、手元の作業ツリーには書き込みません。

```sh
docker compose run --rm python311
```

### Webサイト

`site/` は、英語と日本語のドキュメントと、動くデモ付きの使用例14件を載せたWebサイトです（Nuxt・Nuxt UI・Nuxt Content）。Node.js版のソースを直接読み込むので、どのデモもこのリポジトリのデータで動きます。

```sh
cd site
npm install
npm run dev       # http://localhost:4700
npm run generate  # 静的サイトを .output/public に書き出す
npm run preview   # 書き出したサイトを http://localhost:4710 で確認
```

使用例を追加するときは、`site/app/examples/` に Vue の単一ファイルコンポーネントを置き、`site/content/en/examples/` と `site/content/ja/examples/` に同じ名前の Markdown を書きます。ページには、そのファイルがそのままソースとして表示されます。

使用例の最後の節「各言語で」は、`site/snippets/` の Node.js・Python・Java のコードと、3言語がそろって出すべき出力（`.out`）から作ります。コードを変えたら次のようにページを更新します。CI は同じ確認（`check`）を Node.js 22・Python 3.11・Java 8 で行い、3言語の出力が一致しない、またはページが古いと失敗します。

```sh
(cd nodejs && npm run build)
mvn -q -f java/pom.xml -DskipTests package dependency:copy-dependencies -DincludeScope=runtime
python3 scripts/site_snippets.py write --java-classpath "java/target/machi-regions-1.0.0.jar:java/target/dependency/*"
```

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
  --as-of 2026-12-11 \
  --output data/regions.json

curl -fL https://www.soumu.go.jp/main_content/000925835.xlsx -o /tmp/mic-codes.xlsx  # 総務省のページから最新のExcelファイルのURLを確かめる
python3 scripts/check_mic_codes.py /tmp/mic-codes.xlsx
```

同じ入力CSVと日付からは同じJSONが生成されます。配布URLの内容が更新された場合は、`csvSha256` で元データの変更を確認できます。

## ライセンス

コードは [Apache License 2.0](LICENSE) です。同梱の地域データ（`data/regions.json` と各パッケージの `regions.json`）は、デジタル庁「アドレス・ベース・レジストリ」を加工したもので、公共データ利用規約（第1.0版）（PDL1.0）に従います。適用範囲、データを使うときの出典の書き方、名前とロゴの扱いは [LICENSING.md](LICENSING.md)、データの出典と加工内容は [NOTICE](NOTICE) にあります。

machi-regions は Kurashina Design が開発しています。jomon-imago は Kurashina Design のブランドです。

Copyright 2026 Tomohiro Kaneda (Kurashina Design)
