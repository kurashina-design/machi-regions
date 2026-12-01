---
title: "Search-as-you-type input"
description: "An input menu that suggests municipalities from a name, kana or romaji."
demo: autocomplete
category: forms
order: 2
uses: [searchMunicipalities, limit]
---

## How it works

- `searchMunicipalities(query, { limit: 10 })` ranks the matches: exact, then prefix, then partial. The menu keeps that order and does not filter again (`ignore-filter`).
- `limit` only cuts the list. `totalMatches` still tells you how many matched, so you can show "and 12 more".
- Hiragana, katakana, half-width kana and romaji all work, with or without spaces and macrons.

## In each language

::code-group

```js [Node.js]
import { searchMunicipalities } from "@kurashina-design/machi-regions";

// Suggestions for a search box, best match first.
const result = searchMunicipalities("ちゅうお", { limit: 3 });
for (const m of result.items) console.log(m.code, m.name, m.nameRomaji);
console.log(`and ${result.totalMatches - result.items.length} more`);
```

```python [Python]
from machi_regions import search_municipalities

# Suggestions for a search box, best match first.
result = search_municipalities("ちゅうお", limit=3)
for m in result["items"]:
    print(m["code"], m["name"], m["name_romaji"])
print(f"and {result['total_matches'] - len(result['items'])} more")
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

// Suggestions for a search box, best match first.
MunicipalitySearchOptions options = MunicipalitySearchOptions.builder().limit(3).build();
RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities("ちゅうお", options);
for (Municipality m : result.items()) {
  System.out.println(m.code() + " " + m.name() + " " + m.nameRomaji());
}
System.out.println("and " + (result.totalMatches() - result.items().size()) + " more");
```

::

Output:

```text
01101 札幌市中央区 Sapporo-shi Chuo-ku
11105 さいたま市中央区 Saitama-shi Chuo-ku
12101 千葉市中央区 Chiba-shi Chuo-ku
and 11 more
```
