# machi-regions API reference

[日本語](api-reference.ja.md)

The Node.js, Python and Java packages bundle the same region data, and no call uses the network. For setup, see the [Node.js](../nodejs/README.md), [Python](../python/README.md) and [Java](../java/README.md) READMEs.

## Functions and results

Codes are strings with leading zeros: two digits for a prefecture (`"03"`) and five for a municipality or ward (`"03201"`).

| Operation | Node.js / Java | Python | Result |
| --- | --- | --- | --- |
| List prefectures | `listPrefectures()` | `list_prefectures()` | Prefectures in code order in `items` |
| Prefectures by code | `prefecturesByCode()` | `prefectures_by_code()` | A read-only map from two-digit code to prefecture in `byCode` / `by_code`. Its iteration order is unspecified |
| List municipalities and wards | `listMunicipalities(prefectureCode, …)` | `list_municipalities(prefecture_code, …)` | A list in code order in `items`. An empty list for an invalid or unknown code |
| Look up a prefecture | `getPrefecture(code)` | `get_prefecture(code)` | The prefecture in `item`. `null` / `None` for an invalid or unknown code |
| Look up a municipality or ward | `getMunicipality(code)` | `get_municipality(code)` | The municipality or ward with details in `item`. `null` / `None` for an invalid or unknown code |
| A prefecture with its municipalities | `getPrefectureWithMunicipalities(prefectureCode, …)` | `get_prefecture_with_municipalities(prefecture_code, …)` | The prefecture's fields and `municipalities` at the top level. `null` / `None` for an invalid or unknown code |

The list and the prefecture-with-municipalities call can leave out the designated cities themselves and keep their wards. By default the cities are included.

| Language | Example |
| --- | --- |
| Node.js | `listMunicipalities("01", { excludeDesignatedCities: true })` |
| Python | `list_municipalities("01", exclude_designated_cities=True)` |
| Java | `MachiRegions.listMunicipalities("01", true)` |

An unknown code is not in the map: Node.js gives `undefined`, Java's `Map.get` gives `null`, and indexing in Python raises `KeyError`. Python's `get`, as on a `dict`, returns `None`.

## Search by name

| Operation | Node.js / Java | Python |
| --- | --- | --- |
| Search prefectures by name | `searchPrefectures(query)` | `search_prefectures(query)` |
| Search municipalities and wards by name | `searchMunicipalities(query, …)` | `search_municipalities(query, …)` |

The query can be the display name, the katakana reading or the romanized name. A municipality is also found by its name without the county (紫波町), by the ward name alone (中央区) and with the prefecture in front (岩手県紫波町, 北海道中央区, the reading いわてけんしわちょう, or the romanized Iwate-ken Shiwa-cho). A prefecture name alone does not return municipalities; use `listMunicipalities` to list a prefecture's municipalities.

The query ignores differences between full-width and half-width characters, hiragana and katakana, spaces, and the case and long-vowel marks of romanized names (`Chūō`). In names, ヶ, ヵ and ケ are treated as the same character, as are 之, ノ and の. Name keys also use registered character replacements (such as 﨑 and 髙). Old or simplified forms specific to a place are handled by registered aliases (for example 粕屋郡 → 糟屋郡, 塩釜市 → 塩竈市, 竜ケ崎市 → 龍ケ崎市); the bundled `search-aliases.json` lists them. Results always use the registry's spelling. Romanized names are also compared without hyphens. A query that becomes empty after normalization matches nothing. Keys with the prefecture in front are used only for exact and prefix matches when more characters follow the prefecture name.

### Result

A search result has the same `items`, `source` and `asOf` as a list, plus match counts. Items are the same as in a lookup, so a municipality includes `prefectureCode`.

| Field | Python | Meaning |
| --- | --- | --- |
| `items` | `items` | The matching items: exact matches, then prefix matches, then partial matches. Within each, matches on the official spelling come first, then matches through variants such as ヶ, then matches through aliases, and then code order |
| `totalMatches` | `total_matches` | The number of matches after filtering and before the limit |
| `topMatchType` | `top_match_type` | The match type of the first item: `"exact"`, `"prefix"` or `"partial"`. `null` / `None` when nothing matches |
| `topMatchCount` | `top_match_count` | The number of items ranked equal to the first. 0 when nothing matches |

Several municipalities share a name (伊達市 is in Hokkaido and in Fukushima). Take the first item as the answer only when `items` is not empty, `topMatchType` is `"exact"` and `topMatchCount` is 1.

### Options for municipality search

| Option | Meaning |
| --- | --- |
| `prefectureCode` | Only municipalities of this two-digit prefecture code. An unknown code matches nothing. `null` / `None` means no filter |
| `excludeDesignatedCities` | Leave out the designated cities themselves and keep their wards |
| `limit` | The most items to return. Omitted or `null` / `None` means no limit. At 0 or below, `items` is empty and the counts are still returned |

| Language | Example |
| --- | --- |
| Node.js | `searchMunicipalities("中央区", { prefectureCode: "01", limit: 20 })` |
| Python | `search_municipalities("中央区", prefecture_code="01", limit=20)` |
| Java | `MachiRegions.searchMunicipalities("中央区", MunicipalitySearchOptions.builder().prefectureCode("01").limit(20).build())` |

`limit` is a signed 32-bit integer. Node.js throws `TypeError` for a value that is not an integer (`1.5`, `NaN`, a boolean, a string and so on) and `RangeError` for a value out of range. Python raises `TypeError` for anything but an `int` (including `bool` and `float`) and `ValueError` for a value out of range. Options are checked before the query. An empty query, one of only spaces, or one that is not a string (including `null` / `None`) returns empty `items` instead of raising.

The three languages are guaranteed to give the same result for queries made of ASCII, full-width letters and digits, hiragana, katakana, half-width katakana, CJK unified ideographs, Latin-1 Supplement and Latin Extended-A, and their combining marks. A query with other characters may give results that depend on the Unicode version of the runtime. The matching and ordering rules are in [name search matching rules](name-search.md).

## Item fields

These are the field names in Node.js and Java. Java uses accessors such as `nameRomaji()`, and Python uses snake_case keys such as `item["name_romaji"]`.

| Field | Type and meaning | In |
| --- | --- | --- |
| `code` | The region code as a string | All items |
| `name`, `nameKana`, `nameRomaji` | The display name, katakana reading and romanized name. For a municipality, the county, municipality and ward parts that apply are joined in order. Parts of a romanized name are separated by a space | All items |
| `latitude`, `longitude` | The registry's representative point in degrees, JGD2011 (EPSG:6668). Both `null` / `None` when there is no point | All items |
| `municipalityType` | The type of municipality or ward | Municipality lists and details |
| `county`, `countyKana`, `countyRomaji` | The county and its reading. All `null` / `None` outside a county | Municipality lists and details |
| `town`, `townKana`, `townRomaji` | The town or village name and its reading. All `null` / `None` for a city or ward | Municipality lists and details |
| `prefectureCode` | The two-digit code of the prefecture | Municipality details |
| `city`, `cityKana`, `cityRomaji` | The name of the city, ward, town or village and its reading. For a ward of a designated city, the parent city | Municipality details |
| `ward`, `wardKana`, `wardRomaji` | The ward of a designated city and its reading. All `null` / `None` otherwise | Municipality details |

`municipalityType` (`municipality_type` in Python) is one of six values. Java's enum constants are upper case (such as `DESIGNATED_CITY_WARD`), and Jackson writes them as these lower-case values.

| Value | Type | Example |
| --- | --- | --- |
| `city` | City | 盛岡市 |
| `town` | Town | 紫波町 |
| `village` | Village | 鶴居村 |
| `designated_city` | Designated city itself | 札幌市 |
| `designated_city_ward` | Ward of a designated city | 札幌市中央区 |
| `special_ward` | Special ward of Tokyo | 千代田区 |

The type is determined from the registry's fields and codes when the shared data is generated. The option that leaves out designated cities removes the `designated_city` items.

## Source and reference date

Responses carry their source in `source` and the reference date in `asOf` (`as_of` in Python, as `YYYY-MM-DD`). A prefecture with its municipalities carries the source of the municipality list.

`asOf` is the date for which the prefectures and municipalities valid on that day were extracted, according to the start and end dates in the bundled registry data. It is the date on which the registry files were confirmed to be the latest and the codes and names were confirmed to match the ministry's list of prefecture and municipality codes. Changes not yet in either are not covered.

The source fields are `publisher`, `dataset`, `url` (where it is distributed), `license` (terms of use), `processedBy` / `processed_by` (who processed it) and `lastModified` / `last_modified` (the last-modified date of the source file, `YYYY-MM-DD` from the HTTP `Last-Modified` of the download). Prefecture results give the prefecture master's date, and municipality results the municipality master's. The sources of the representative points are in `sources` of the [shared data](../data/regions.json).

## Converting to JSON

All three languages make JSON with the same keys from the same call. Keys are camelCase.

| Language | How |
| --- | --- |
| Node.js | `JSON.stringify(result)` |
| Python | `json.dumps(to_json_compatible(result), ensure_ascii=False)` |
| Java | `writeValueAsString(result)` on a Jackson `ObjectMapper` |

Python's `to_json_compatible(result)` returns a copy in which read-only mappings become `dict`, tuples become `list` and keys become camelCase like Node.js and Java. Region codes used as keys of `by_code` stay as they are. `None` for an unknown code stays `None`. The type annotation accepts only responses of the public functions and `None`, but the structure is not checked at run time. A value that is not a mapping, or one that contains values JSON cannot hold (anything but strings, numbers, booleans, `None`, mappings, tuples and lists), raises `TypeError`. The return type is `dict[str, JsonValue]`. To keep the snake_case keys, use `json.dumps(result, default=dict)`.

## Types in the packages

- **Node.js** uses the TypeScript declarations in the npm package. Public types can be imported from the package with `import type`. [Public type definitions](../nodejs/src/types.ts)
- **Python** uses the type annotations and `py.typed` in the wheel. Result types can be imported from the package, and type checkers see `item["municipality_type"]` as `MunicipalityType`. Responses are dictionaries, lists are tuples, and items and the code map are read-only mappings. [Public type definitions](../python/src/machi_regions/_types.py)
- **Java** uses the public classes, generics and enums of the JAR. For example, a municipality lookup is `MachiRegions.RegionLookup<MachiRegions.Municipality>`. When an accessor can return `null` is described above. Result types are read-only and have no public constructors. Jackson can write them as JSON, but reading JSON back into them is not part of the API. [Public API](../java/src/main/java/jp/kurashina/machiregions/MachiRegions.java)
