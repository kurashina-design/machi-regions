---
title: "Spelling variants"
description: "Ten ways people write place names, and the official name each one finds."
demo: variants
category: search
order: 1
uses: [searchMunicipalities, search-aliases.json]
---

## How it works

The search normalizes both the query and the names before comparing them:

- Full-width and half-width forms, hiragana and katakana, and spaces anywhere are treated the same.
- In names, ヶ, ヵ and ケ are the same, and so are 之, ノ and の.
- Romaji ignores case, macrons (`Chūō`) and hyphens.
- Old or simplified characters for specific places are registered as aliases in `search-aliases.json`, for example 粕屋郡 for 糟屋郡 and 塩釜市 for 塩竈市. The result always uses the official ABR name.

A match through an alias ranks after a match on the official spelling. The full rules are in [the matching rules](https://github.com/kurashina-design/machi-regions/blob/main/docs/name-search.md).

## In each language

::code-group

```js [Node.js]
import { searchMunicipalities } from "@kurashina-design/machi-regions";

const queries = ["しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"];
for (const query of queries) {
  const result = searchMunicipalities(query);
  const m = result.items[0];
  console.log(`${query} -> ${m.code} ${m.name} (${result.topMatchType})`);
}
```

```python [Python]
from machi_regions import search_municipalities

queries = ["しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"]
for query in queries:
    result = search_municipalities(query)
    m = result["items"][0]
    print(f"{query} -> {m['code']} {m['name']} ({result['top_match_type']})")
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

String[] queries = {"しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"};
for (String query : queries) {
  RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities(query);
  Municipality m = result.items().get(0);
  System.out.println(query + " -> " + m.code() + " " + m.name() + " (" + result.topMatchType().value() + ")");
}
```

::

Output:

```text
しわちょう -> 03321 紫波郡紫波町 (exact)
ｼﾜﾁｮｳ -> 03321 紫波郡紫波町 (exact)
shiwa cho -> 03321 紫波郡紫波町 (exact)
Shiwa-chō -> 03321 紫波郡紫波町 (exact)
ふくおかけん かすやまち -> 40349 糟屋郡粕屋町 (exact)
粕屋郡粕屋町 -> 40349 糟屋郡粕屋町 (exact)
塩釜市 -> 04203 塩竈市 (exact)
```
