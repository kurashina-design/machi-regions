# machi-regions Java版

全メソッドの引数・戻り値とフィールドは [APIリファレンス](../docs/api-reference.md) を参照してください。

実行環境はJava 8以降です。ソースからのビルドにはJDK 17以降とMavenを使い、Java 8向けにコンパイルします。ビルド時にリポジトリ共通の [regions.json](../data/regions.json) をJARに同梱します。実行時はJAR内のJSONを読み込むため、データの取得にネットワーク接続は不要です。

## ビルドとテスト

リポジトリのルートで実行します。

```sh
mvn -f java/pom.xml verify
```

Node.js版・Python版と同じ[共通テストケース](../tests/api-cases.json)を実行し、`java/target/machi-regions-0.0.0.jar` を生成します。別のローカルMavenプロジェクトから使う場合は `mvn -f java/pom.xml install` を実行し、次の依存関係を追加してください。Mavenが実行時のJSON読み込みに使うJacksonも解決します。

```xml
<dependency>
  <groupId>jp.kurashina</groupId>
  <artifactId>machi-regions</artifactId>
  <version>0.0.0</version>
</dependency>
```

Maven Central では `jp.kurashina:machi-regions` として公開する予定です。`0.0.0` は開発版の番号で、最初の版は `1.0.0` です。Javaのパッケージ名とモジュール名（`Automatic-Module-Name`）は `jp.kurashina.machiregions` です。

`mvn verify` は、本体のJARのほかにソースJARとJavadoc JARも生成します。3つのJARには `META-INF/` に `LICENSE`、`LICENSING.md`、`NOTICE` が入ります。[Package CI](../.github/workflows/ci.yml) は共通テストをJava 8で実行し、生成したJARの同梱データが共通データと一致すること、JARと実行時の依存関係だけを使って別のディレクトリからJava 8でAPIを呼び出せることを確かめます。

## API

`municipalityType()` は `MachiRegions.MunicipalityType` を返します。たとえば札幌市中央区は `DESIGNATED_CITY_WARD` で、JacksonでJSONにすると `"municipalityType": "designated_city_ward"` になります。

結果の型（`Prefecture`、`Municipality`、`RegionList` など）は読み取り専用で、このライブラリのメソッドだけが作ります。公開のコンストラクタはありません。

市区町村の一覧と逆引きでは、`county()` と `town()` で郡名と町・村の名前を取得できます。カナとローマ字は `countyKana()`、`countyRomaji()`、`townKana()`、`townRomaji()` です。該当しない場合は `null` です。

```java
import jp.kurashina.machiregions.MachiRegions;

public class Example {
    public static void main(String[] args) {
        MachiRegions.PrefectureWithMunicipalities hokkaido =
                MachiRegions.getPrefectureWithMunicipalities("01", true);
        if (hokkaido != null) {
            System.out.println(hokkaido.name());
            for (MachiRegions.MunicipalityOption municipality : hokkaido.municipalities()) {
                System.out.println(municipality.code() + " " + municipality.name());
            }
        }
    }
}
```

| メソッド | 結果 |
| --- | --- |
| `listPrefectures()` | コード順の都道府県一覧を `items()` に返す |
| `prefecturesByCode()` | 2桁コードをキーにした都道府県の読み取り専用マップを `byCode()` に返す |
| `listMunicipalities(prefectureCode)` | 市区町村・行政区のコード順の一覧を `items()` に返す |
| `getPrefecture(code)` | 都道府県を `item()` に返す |
| `getMunicipality(code)` | 市区町村・行政区を `item()` に返す。所属都道府県コードは `item().prefectureCode()` で取得できる |
| `getPrefectureWithMunicipalities(prefectureCode)` | 都道府県の項目をトップレベルに、市区町村・行政区の一覧を `municipalities()` に返す |
| `searchPrefectures(query)` | 名前・カナ・ローマ字で都道府県を検索し、一致した順に `items()` に返す |
| `searchMunicipalities(query, options)` | 名前・カナ・ローマ字で市区町村・行政区を検索し、一致した順に `items()` に返す。`options` は省略できる |

各結果には `source()` と `asOf()` が付きます。コードは先頭のゼロを含む文字列です。不正・未登録のコードに対し、`listMunicipalities` は空の一覧を、3つの `get` メソッドは `null` を返します。コード辞書の列挙順は保証しません。

都道府県と市区町村・行政区の `latitude()` と `longitude()` は、ABR代表点の緯度と経度（JGD2011）を `Double` で返します。代表点がない場合は両方とも `null` です。

`listMunicipalities` と `getPrefectureWithMunicipalities` の第2引数に `true` を渡すと、札幌市などの政令指定都市本体を省き、その行政区を残します。第2引数を省略すると `false` になります。

### 名前からの検索

```java
MachiRegions.RegionSearchResult<MachiRegions.Municipality> found = MachiRegions.searchMunicipalities(
        "福岡県粕屋郡粕屋町",
        MachiRegions.MunicipalitySearchOptions.builder().limit(20).build());
if (!found.items().isEmpty() && found.topMatchType() == MachiRegions.MatchType.EXACT
        && found.topMatchCount() == 1) {
    System.out.println(found.items().get(0).code()); // 40349（糟屋郡粕屋町）
}
```

検索結果には `items()` のほかに、該当件数の `totalMatches()`、先頭の一致の種類の `topMatchType()`、先頭と同じ順位の件数の `topMatchCount()` が付きます。`MunicipalitySearchOptions.builder()` では `prefectureCode`、`excludeDesignatedCities`、`limit` を指定できます。照合の規則は[名前検索の照合規則](../docs/name-search.md)を参照してください。
