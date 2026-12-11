# machi-regions

[日本語](https://github.com/kurashina-design/machi-regions/blob/main/python/README.ja.md)

Names, codes, readings and representative points of Japanese prefectures (47) and municipalities and wards (1,918), for offline use. Use it for prefecture and municipality pickers in forms, to validate submitted region codes, and to aggregate by region. Node.js and Java versions with the same data and API are also available.

- Data as of 2026-12-02: extracted from the Digital Agency's Address Base Registry (files last modified 2024-03-12) and checked against the ministry's list of local government codes.
- Codes are strings with leading zeros: two digits for prefectures (`"03"`) and five for municipalities and wards (`"03201"`).
- The data is bundled in the package, so nothing is fetched at run time.

## Install

```sh
pip install machi-regions
```

Python 3.11 or later. The wheel includes `py.typed`, so type checkers see the return type of every public function and the type of each key.

## Usage

```python
from machi_regions import (
    get_municipality,
    get_prefecture,
    get_prefecture_with_municipalities,
    list_municipalities,
    list_prefectures,
    prefectures_by_code,
)

prefectures = list_prefectures()["items"]          # the 47 prefectures in code order
iwate = prefectures_by_code()["by_code"]["03"]
hokkaido_options = list_municipalities("01", exclude_designated_cities=True)["items"]
hokkaido = get_prefecture_with_municipalities("01")
print(hokkaido["name"])                             # 北海道
assert get_prefecture("03")["item"] == iwate
print(get_municipality("03201")["item"]["name_romaji"])  # Morioka-shi
```

Keys are snake_case (`name_kana`, `municipality_type`, `as_of` and so on). Responses are dictionaries, `items` is a tuple in code order, and the `by_code` map and every item are read-only mappings. The iteration order of the map is unspecified. For an invalid or unknown code, the municipality list is an empty tuple and lookups return `None`.

`exclude_designated_cities=True` leaves out designated cities such as Sapporo and keeps their wards. It works with `list_municipalities` and `get_prefecture_with_municipalities`.

Municipality lists and lookups carry `municipality_type`, a `MunicipalityType`: one of `"city"`, `"town"`, `"village"`, `"designated_city"`, `"designated_city_ward"` and `"special_ward"`.

```python
from machi_regions import MunicipalityType, get_municipality

result = get_municipality("01667")
if result is not None:
    kind: MunicipalityType = result["item"]["municipality_type"]
    print(kind)  # village
```

The county is in `county` and a town or village name in `town`, with readings in `county_kana`, `county_romaji`, `town_kana` and `town_romaji`; each is `None` when it does not apply. `latitude` and `longitude` are the registry's representative point in degrees (JGD2011), both `None` when there is no point.

### Search by name

```python
from machi_regions import search_municipalities

found = search_municipalities("福岡県粕屋郡粕屋町", limit=20)
# Take the first item as the answer only when it is the one exact match
if found["items"] and found["top_match_type"] == "exact" and found["top_match_count"] == 1:
    print(found["items"][0]["code"])  # 40349 (糟屋郡粕屋町)
```

`search_prefectures(query)` and `search_municipalities(query, *, prefecture_code=None, exclude_designated_cities=False, limit=None)` search by name, reading or romanized name. A name without the county, a name with the prefecture in front and hiragana also work. Variant spellings such as 粕屋郡 (officially 糟屋郡) are handled by registered aliases. Results also carry the number of matches in `total_matches`, the match type of the first item in `top_match_type` and the number of items ranked equal to it in `top_match_count`. A `limit` that is not an `int` raises `TypeError`. See the [name search matching rules](https://github.com/kurashina-design/machi-regions/blob/main/docs/name-search.md).

### Converting to JSON

Use `to_json_compatible` to make JSON with the same camelCase keys as the Node.js and Java versions.

```python
import json
from machi_regions import get_prefecture, to_json_compatible

print(json.dumps(to_json_compatible(get_prefecture("03")), ensure_ascii=False))
# {"item": {"code": "03", "name": "岩手県", "nameKana": "イワテケン", ...}, "source": {..., "lastModified": "2024-03-12"}, "asOf": "2026-12-02"}
```

To keep the snake_case keys, use `json.dumps(result, default=dict)`.

Arguments, results and every field are described in the [API reference](https://github.com/kurashina-design/machi-regions/blob/main/docs/api-reference.md).

## Data source

Processed by Kurashina Design from the prefecture master, the municipality master and their position extensions of the Digital Agency's [Address Base Registry](https://dataset.address-br.digital.go.jp/). The terms of use are the [Public Data License 1.0 (PDL1.0)](https://www.digital.go.jp/policies/base_registry_address_tos). The sources and the processing are described in the bundled `machi_regions/NOTICE`.

## License

The code is under the [Apache License 2.0](https://github.com/kurashina-design/machi-regions/blob/main/LICENSE), and the bundled region data under the Public Data License 1.0 (PDL1.0). The package metadata states this as `Apache-2.0 AND LicenseRef-PDL-1.0`. See [LICENSING.md](https://github.com/kurashina-design/machi-regions/blob/main/LICENSING.md) for which terms apply to what and how to credit the data. The names and logos of machi-regions, Kurashina Design and jomon-imago are not licensed.

Copyright 2026 Tomohiro Kaneda (Kurashina Design)

## Installing from source and development

Run from the repository root. The build copies the shared data and `NOTICE` into the package.

```sh
python3 -m pip install ./python
python3 -m unittest discover -s python/tests
```

To check the published types, install the wheel and mypy in a test environment and run `python -m mypy --strict python/tests/public_types.py` from the repository root. There is also a [console example](https://github.com/kurashina-design/machi-regions/blob/main/python/examples/README.md).

## Links

- [Website](https://machi-regions.kurashina.jp/)
- [Source code and the other languages](https://github.com/kurashina-design/machi-regions)
- [Report an issue](https://github.com/kurashina-design/machi-regions/issues)
