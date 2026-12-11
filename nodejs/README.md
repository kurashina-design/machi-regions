# machi-regions

[日本語](https://github.com/kurashina-design/machi-regions/blob/main/nodejs/README.ja.md)

Names, codes, readings and representative points of Japanese prefectures (47) and municipalities and wards (1,918), for offline use. Use it for prefecture and municipality pickers in forms, to validate submitted region codes, and to aggregate by region. Python and Java versions with the same data and API are also available.

- Data as of 2026-12-02: extracted from the Digital Agency's Address Base Registry (files last modified 2024-03-12) and checked against the ministry's list of local government codes.
- Codes are strings with leading zeros: two digits for prefectures (`"03"`) and five for municipalities and wards (`"03201"`).
- The data is bundled in the package, so nothing is fetched at run time.

## Install

```sh
npm install @kurashina-design/machi-regions
```

Node.js 22 or later (`engines`); CI tests Node.js 22 and 24. TypeScript declarations are included.

## Usage

The package works from both ES modules and CommonJS.

```js
import { getMunicipality, listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const prefectures = listPrefectures().items;      // the 47 prefectures in code order
const iwate = listMunicipalities("03").items;     // municipalities of Iwate
const morioka = getMunicipality("03201");         // null for an unknown code
const belongsToIwate = morioka?.item.prefectureCode === "03";
```

```js
const { listMunicipalities } = require("@kurashina-design/machi-regions");

// Leave out Sapporo itself and keep its wards, such as 札幌市中央区
const hokkaido = listMunicipalities("01", { excludeDesignatedCities: true }).items;
```

| Function | Result |
| --- | --- |
| `listPrefectures()` | Prefectures in code order in `items` |
| `prefecturesByCode()` | A read-only map from two-digit code to prefecture in `byCode`. Its iteration order is unspecified |
| `listMunicipalities(prefectureCode, options?)` | Municipalities and wards in code order in `items`. An empty list for an unknown code |
| `getPrefecture(code)` | The prefecture in `item`. `null` for an unknown code |
| `getMunicipality(code)` | The municipality or ward with details in `item`. `null` for an unknown code |
| `getPrefectureWithMunicipalities(code, options?)` | The prefecture with its municipalities and wards. `null` for an unknown code |
| `searchPrefectures(query)` | Prefectures matching a name, reading or romanized name in `items`, best first |
| `searchMunicipalities(query, options?)` | Municipalities and wards matching a name, reading or romanized name in `items`, best first |

Every result carries its source in `source` and the reference date in `asOf`. Results are frozen objects and can be passed to `JSON.stringify` as they are.

### Search by name

```js
import { searchMunicipalities } from "@kurashina-design/machi-regions";

const found = searchMunicipalities("福岡県粕屋郡粕屋町", { limit: 20 });
// Take the first item as the answer only when it is the one exact match
if (found.items.length > 0 && found.topMatchType === "exact" && found.topMatchCount === 1) {
  console.log(found.items[0].code); // "40349" (糟屋郡粕屋町)
}
```

A name without the county, a name with the prefecture in front, hiragana and romanized names all work. Variant spellings such as 粕屋郡 (officially 糟屋郡) are handled by registered aliases. Results also carry the number of matches in `totalMatches`, the match type of the first item in `topMatchType` and the number of items ranked equal to it in `topMatchCount`. The options are `prefectureCode`, `excludeDesignatedCities` and `limit`.

Arguments, results and every field are described in the [API reference](https://github.com/kurashina-design/machi-regions/blob/main/docs/api-reference.md), and the matching rules in [name search matching rules](https://github.com/kurashina-design/machi-regions/blob/main/docs/name-search.md).

## Examples in the repository

In `nodejs/` of the [repository](https://github.com/kurashina-design/machi-regions), run `npm ci` and then:

- `npm run example:console` prints the results of the public functions. Edit [the console example](https://github.com/kurashina-design/machi-regions/blob/main/nodejs/examples/console/index.mjs) to look at another region.
- `npm run example` starts a two-level picker at the URL it prints (<http://127.0.0.1:3000> by default). Changing the prefecture clears the municipality and replaces its options, and the server checks that the submitted codes belong together.

## Data source

Processed by Kurashina Design from the prefecture master, the municipality master and their position extensions of the Digital Agency's [Address Base Registry](https://dataset.address-br.digital.go.jp/). The terms of use are the [Public Data License 1.0 (PDL1.0)](https://www.digital.go.jp/policies/base_registry_address_tos). The sources and the processing are described in the bundled `NOTICE`.

## License

The code is under the [Apache License 2.0](https://github.com/kurashina-design/machi-regions/blob/main/LICENSE), and the bundled region data under the Public Data License 1.0 (PDL1.0). The package metadata states this as `Apache-2.0 AND LicenseRef-PDL-1.0`. See [LICENSING.md](https://github.com/kurashina-design/machi-regions/blob/main/LICENSING.md) for which terms apply to what and how to credit the data. The names and logos of machi-regions, Kurashina Design and jomon-imago are not licensed.

Copyright 2026 Tomohiro Kaneda (Kurashina Design)

## Links

- [Website](https://machi-regions.kurashina.jp/)
- [Source code and the other languages](https://github.com/kurashina-design/machi-regions)
- [Report an issue](https://github.com/kurashina-design/machi-regions/issues)
