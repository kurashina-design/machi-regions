# machi-regions

[日本語](README.ja.md)

Names and codes of Japanese prefectures, municipalities and the wards of designated cities, for offline use from Node.js, Python and Java, with name search and a local MCP server. Use it for prefecture and municipality pickers in forms, to validate submitted region codes, and to aggregate by region.

- 47 prefectures and 1,918 municipalities and wards, each with its code, name, katakana reading, romanized name and representative point. Municipalities also carry their type and county.
- Codes are strings with leading zeros: two digits for prefectures (`"03"`) and five for municipalities and wards (`"03201"`).
- The data is bundled in every package, so nothing is fetched at run time.
- Built from the Digital Agency's [Address Base Registry](https://dataset.address-br.digital.go.jp/) and checked against the Ministry of Internal Affairs and Communications' list of local government codes on 2026-12-02 (`asOf`).

Website and documentation: <https://machi-regions.kurashina.jp/>

## Packages

The packages share one dataset, one API and one version number.

| Package | Install | Documentation |
| --- | --- | --- |
| Node.js 22+ | `npm install @kurashina-design/machi-regions` | [nodejs/README.md](nodejs/README.md) |
| Python 3.11+ | `pip install machi-regions` | [python/README.md](python/README.md) |
| Java 8+ | `jp.kurashina:machi-regions` on Maven Central | [java/README.md](java/README.md) |
| MCP server | `npx -y @kurashina-design/machi-regions-mcp` | [mcp/README.md](mcp/README.md) |

The functions, options and fields of all three libraries are in the [API reference](docs/api-reference.md). The rules name search follows are in [name search matching rules](docs/name-search.md).

## Quick start

```js
import { getMunicipality, listMunicipalities, searchMunicipalities } from "@kurashina-design/machi-regions";

listMunicipalities("03").items;               // municipalities of Iwate in code order
getMunicipality("03201")?.item.name;          // "盛岡市"
getMunicipality("99999");                     // null for an unknown code

const found = searchMunicipalities("福岡県粕屋郡粕屋町");
if (found.items.length > 0 && found.topMatchType === "exact" && found.topMatchCount === 1) {
  console.log(found.items[0].code);           // "40349" (糟屋郡粕屋町, found through a variant spelling)
}
```

Python uses the same names in snake_case (`list_municipalities`, `get_municipality`, `search_municipalities`), and Java has them as static methods of `MachiRegions`. Every result carries its source (`source`) and the date the data was checked (`asOf`).

Name search accepts names, katakana or hiragana readings and romanized names, with or without the county or a prefecture in front, and common variant spellings. Several municipalities share a name (伊達市 is in Hokkaido and in Fukushima), so take the first item as the answer only when `topMatchType` is `"exact"` and `topMatchCount` is 1.

## Data

[data/regions.json](data/regions.json) holds the 47 prefectures and 1,918 municipalities and wards. The municipalities include the designated cities themselves, their wards and the six villages of the Northern Territories listed in the Address Base Registry. A county is given in the `county` field of its towns and villages, not as an item of its own.

The data comes from the prefecture and municipality masters of the Digital Agency's [Address Base Registry](https://dataset.address-br.digital.go.jp/). Kurashina Design extracted the codes and composed the display names, such as 千代田区, 福岡市中央区 and 紫波郡紫波町. `sources` in the JSON records the download URL, the last-modified date and the SHA-256 of the extracted CSV of each source.

`latitude` and `longitude` are the registry's representative point in degrees, JGD2011 (EPSG:6668), taken from the [prefecture](https://data.address-br.digital.go.jp/mt_pref_pos/mt_pref_pos_all.csv.zip) and [municipality](https://data.address-br.digital.go.jp/mt_city_pos/mt_city_pos_all.csv.zip) position extensions. Both are `null` when there is no point.

[data/search-aliases.json](data/search-aliases.json) is the table of variant spellings for name search (for example 粕屋郡 for 糟屋郡). It is made by this project, not taken from the registry. When you add an entry, the checks in `python/tests/test_api.py` make sure the alias does not collide with the name of another municipality.

## Versioning

The Node.js, Python and Java packages and the MCP server are released together under one version number that follows [Semantic Versioning](https://semver.org/).

| Change | Version | Example |
| --- | --- | --- |
| An API change that breaks compatibility (removing or renaming a function or field, changing the shape of a result) | Major | 1.4.0 → 2.0.0 |
| New features and data updates (mergers, splits, renamed municipalities, changed types or representative points, new variant spellings) | Minor | 1.4.0 → 1.5.0 |
| Bug fixes that do not change the data | Patch | 1.4.0 → 1.4.1 |

- A municipality code that disappears in a merger is a data update and ships in a minor version: the API keeps its shape, and the data keeps matching the municipalities that exist. Release notes list every code that was added, removed or renamed.
- How recent the data is shows in `asOf` (the date on which the prefectures and municipalities were valid) and `source.lastModified` (the last-modified date of the source files), not in the version number. Release notes state both.
- With a range such as `^1.0.0`, data updates arrive automatically and breaking changes do not.

Changes are listed in [CHANGELOG.md](CHANGELOG.md).

## Development

[Package CI](.github/workflows/ci.yml) runs on pushes to `main`, on pull requests and by hand from the Actions tab. It tests what would be published, not the source tree.

| Job | What it checks |
| --- | --- |
| Node.js 22 and 24 | Installs the npm package in a temporary directory and runs the shared API tests, the ESM import and strict TypeScript types |
| MCP (Node.js 22 and 24) | Installs the core and MCP npm packages in an empty project and connects over stdio with both protocol eras |
| Python 3.11 | Builds the wheel from the sdist, installs it in a new virtual environment and runs the shared API tests and `mypy --strict` |
| Java | Builds with JDK 17 and runs the shared API tests and the packaged JAR on Java 8 |
| Website | Type-checks and generates the site, and runs every example in three languages to compare their output |

Every job compares the bundled data with the shared JSON, and the Python job checks that every package uses the same version. Artifacts of a successful run can be downloaded from the Actions tab for seven days.

The three languages share the [API test cases](tests/api-cases.json). After installing the Node.js dependencies and the Python package, run from the repository root:

```sh
npm --prefix nodejs test
npm --prefix mcp test
python3 -m unittest discover -s python/tests
mvn -f java/pom.xml verify
```

The Python job can be reproduced with Docker. It runs the same [scripts/ci/python-package.sh](scripts/ci/python-package.sh) in a Python 3.11 container and writes nothing to your working tree.

```sh
docker compose run --rm python311
```

### Website

`site/` is the website with English and Japanese documentation and 14 examples with live demos (Nuxt, Nuxt UI and Nuxt Content). It imports the Node.js sources directly, so every demo runs on the data in this repository.

```sh
cd site
npm install
npm run dev       # http://localhost:4700
npm run generate  # writes the static site to .output/public
npm run preview   # serves the generated site at http://localhost:4710
```

To add an example, put a Vue single-file component in `site/app/examples/` and write Markdown files of the same name in `site/content/en/examples/` and `site/content/ja/examples/`. The page shows the component file as its source.

The last section of each example, "In each language", is made from the Node.js, Python and Java code in `site/snippets/` and the output all three must print (`.out`). After changing the code, update the pages as follows. CI runs the same comparison (`check`) on Node.js 22, Python 3.11 and Java 8 and fails if the outputs differ or a page is out of date.

```sh
(cd nodejs && npm run build)
mvn -q -f java/pom.xml -DskipTests package dependency:copy-dependencies -DincludeScope=runtime
python3 scripts/site_snippets.py write --java-classpath "java/target/machi-regions-0.0.0.jar:java/target/dependency/*"
```

## Regenerating the data

The generator needs only the Python 3.11+ standard library. Each `--*-last-modified` is the date from the HTTP `Last-Modified` of the ZIP download and becomes `source.lastModified`. `--as-of` is the date on which rows are valid according to the start and end dates in the CSV, and becomes `asOf`.

Set `asOf` to the date you checked both of the following. Moving the date without checking would suggest the data is guaranteed up to that day.

1. The four registry files are the latest. Check the HTTP `Last-Modified` and compare the SHA-256 of each extracted CSV with `csvSha256` in `sources` of `data/regions.json`. If they changed, regenerate with the new dates and review the diff.
2. The codes and names match the Excel file of the ministry's [list of prefecture and municipality codes](https://www.soumu.go.jp/denshijiti/code.html). `scripts/check_mic_codes.py` compares them; a ministry spelling that matches a registered variant (such as 梼原町) is not a difference.

Changes not yet in the registry or in the ministry's list cannot be covered. `asOf` is the date for which rows valid on that day were extracted from the bundled registry data.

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

curl -fL https://www.soumu.go.jp/main_content/000925835.xlsx -o /tmp/mic-codes.xlsx  # check the latest file URL on the ministry's page
python3 scripts/check_mic_codes.py /tmp/mic-codes.xlsx
```

The same CSV files and dates always produce the same JSON. If a download URL starts serving new content, `csvSha256` shows that the source changed.

## License

The code is under the [Apache License 2.0](LICENSE). The bundled region data (`data/regions.json` and the `regions.json` in each package) is processed from the Digital Agency's Address Base Registry and is under the Public Data License 1.0 (PDL1.0). [LICENSING.md](LICENSING.md) explains which terms apply to what, how to credit the data and how the names and logos may be used; [NOTICE](NOTICE) lists the sources and the processing.

machi-regions is developed by Kurashina Design. jomon-imago is a brand of Kurashina Design.

Copyright 2026 Tomohiro Kaneda (Kurashina Design)
