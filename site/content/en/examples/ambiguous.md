---
title: "Same name, different places"
description: "伊達市 is in Hokkaido and in Fukushima. Decide when the first result is safe to use."
demo: ambiguous
category: search
order: 2
uses: [topMatchType, topMatchCount, prefectureCode]
---

## How it works

Japan has many municipalities with the same name: 伊達市, 府中市, and eleven wards named 中央区. Taking `items[0]` blindly can give the wrong place.

Use the first item **only when all three hold**:

- `items` is not empty,
- `topMatchType` is `"exact"`,
- `topMatchCount` is `1`.

Otherwise, ask the user or search again with `prefectureCode`. `topMatchCount` is the number of items that tie with the first one, so it is also how many choices to show.

## In each language

::code-group

```js [Node.js]
import { searchMunicipalities } from "@kurashina-design/machi-regions";

// Use the first item only when it is the one exact match.
function uniqueCode(result) {
  const unique = result.items.length > 0 && result.topMatchType === "exact" && result.topMatchCount === 1;
  return unique ? result.items[0].code : null;
}

const result = searchMunicipalities("伊達市");
console.log(uniqueCode(result) ?? "ask the user");
for (const m of result.items.slice(0, result.topMatchCount)) console.log(m.code, m.prefectureCode, m.name);

// Narrow the search to Fukushima (07).
console.log(uniqueCode(searchMunicipalities("伊達市", { prefectureCode: "07" })));
```

```python [Python]
from machi_regions import search_municipalities


# Use the first item only when it is the one exact match.
def unique_code(result):
    unique = result["items"] and result["top_match_type"] == "exact" and result["top_match_count"] == 1
    return result["items"][0]["code"] if unique else None


result = search_municipalities("伊達市")
print(unique_code(result) or "ask the user")
for m in result["items"][: result["top_match_count"]]:
    print(m["code"], m["prefecture_code"], m["name"])

# Narrow the search to Fukushima (07).
print(unique_code(search_municipalities("伊達市", prefecture_code="07")))
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MatchType;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities("伊達市");
// Use the first item only when it is the one exact match.
boolean unique = !result.items().isEmpty() && result.topMatchType() == MatchType.EXACT && result.topMatchCount() == 1;
System.out.println(unique ? result.items().get(0).code() : "ask the user");
for (Municipality m : result.items().subList(0, result.topMatchCount())) {
  System.out.println(m.code() + " " + m.prefectureCode() + " " + m.name());
}

// Narrow the search to Fukushima (07).
MunicipalitySearchOptions fukushima = MunicipalitySearchOptions.builder().prefectureCode("07").build();
RegionSearchResult<Municipality> narrowed = MachiRegions.searchMunicipalities("伊達市", fukushima);
System.out.println(narrowed.topMatchType() == MatchType.EXACT && narrowed.topMatchCount() == 1
    ? narrowed.items().get(0).code() : null);
```

::

Output:

```text
ask the user
01233 01 伊達市
07213 07 伊達市
07213
```
