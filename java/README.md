# machi-regions for Java

[日本語](README.ja.md)

Every method's arguments and results and every field are described in the [API reference](../docs/api-reference.md).

It runs on Java 8 or later. Building from source needs JDK 17 or later and Maven, and compiles for Java 8. The build bundles the shared [regions.json](../data/regions.json) in the JAR, and the library reads it from the JAR, so no network connection is needed for the data.

## Build and test

Run from the repository root.

```sh
mvn -f java/pom.xml verify
```

This runs the same [shared test cases](../tests/api-cases.json) as the Node.js and Python versions and produces `java/target/machi-regions-1.0.0.jar`. To use it from another local Maven project, run `mvn -f java/pom.xml install` and add the following dependency. Maven also resolves Jackson, which the library uses to read the JSON at run time.

```xml
<dependency>
  <groupId>jp.kurashina</groupId>
  <artifactId>machi-regions</artifactId>
  <version>1.0.0</version>
</dependency>
```

It is published on Maven Central as `jp.kurashina:machi-regions`. The Java package and module name (`Automatic-Module-Name`) is `jp.kurashina.machiregions`.

Besides the main JAR, `mvn verify` produces a sources JAR and a Javadoc JAR. All three JARs carry `LICENSE`, `LICENSING.md` and `NOTICE` in `META-INF/`. [Package CI](../.github/workflows/ci.yml) runs the shared tests on Java 8, checks that the data bundled in the JAR matches the shared data, and calls the API on Java 8 from another directory using only the JAR and its run-time dependencies.

## API

Result types (`Prefecture`, `Municipality`, `RegionList` and so on) are read-only and are created only by this library's methods; they have no public constructors.

`municipalityType()` returns a `MachiRegions.MunicipalityType`. For example, 札幌市中央区 is `DESIGNATED_CITY_WARD`, and Jackson writes it as `"municipalityType": "designated_city_ward"`.

Municipality lists and lookups give the county in `county()` and a town or village name in `town()`, with readings in `countyKana()`, `countyRomaji()`, `townKana()` and `townRomaji()`. Each is `null` when it does not apply.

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

| Method | Result |
| --- | --- |
| `listPrefectures()` | Prefectures in code order in `items()` |
| `prefecturesByCode()` | A read-only map from two-digit code to prefecture in `byCode()` |
| `listMunicipalities(prefectureCode)` | Municipalities and wards in code order in `items()` |
| `getPrefecture(code)` | The prefecture in `item()` |
| `getMunicipality(code)` | The municipality or ward in `item()`. `item().prefectureCode()` gives its prefecture code |
| `getPrefectureWithMunicipalities(prefectureCode)` | The prefecture's fields at the top level and its municipalities and wards in `municipalities()` |
| `searchPrefectures(query)` | Prefectures matching a name, reading or romanized name in `items()`, best first |
| `searchMunicipalities(query, options)` | Municipalities and wards matching a name, reading or romanized name in `items()`, best first. `options` can be omitted |

Every result has `source()` and `asOf()`. Codes are strings with leading zeros. For an invalid or unknown code, `listMunicipalities` returns an empty list and the three `get` methods return `null`. The iteration order of the code map is unspecified.

`latitude()` and `longitude()` of prefectures, municipalities and wards return the registry's representative point (JGD2011) as `Double`. Both are `null` when there is no point.

Passing `true` as the second argument of `listMunicipalities` and `getPrefectureWithMunicipalities` leaves out designated cities such as Sapporo and keeps their wards. Without it, the argument is `false`.

### Search by name

```java
MachiRegions.RegionSearchResult<MachiRegions.Municipality> found = MachiRegions.searchMunicipalities(
        "福岡県粕屋郡粕屋町",
        MachiRegions.MunicipalitySearchOptions.builder().limit(20).build());
if (!found.items().isEmpty() && found.topMatchType() == MachiRegions.MatchType.EXACT
        && found.topMatchCount() == 1) {
    System.out.println(found.items().get(0).code()); // 40349 (糟屋郡粕屋町)
}
```

Besides `items()`, a search result has the number of matches in `totalMatches()`, the match type of the first item in `topMatchType()` and the number of items ranked equal to it in `topMatchCount()`. `MunicipalitySearchOptions.builder()` sets `prefectureCode`, `excludeDesignatedCities` and `limit`. See the [name search matching rules](../docs/name-search.md).
