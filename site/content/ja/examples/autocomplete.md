---
title: "入力しながら候補を出す"
description: "名前・読み・ローマ字から、市区町村の候補を出す入力欄。"
demo: autocomplete
category: forms
order: 2
uses: [searchMunicipalities, limit]
---

## しくみ

- `searchMunicipalities(query, { limit: 10 })` は、完全一致、前方一致、部分一致の順に並べて返します。入力欄はこの順を保ち、もう一度絞り込みません（`ignore-filter`）。
- `limit` は返す件数を減らすだけです。`totalMatches` には該当した件数が入るので、「ほかに12件」のように表示できます。
- ひらがな、カタカナ、半角カナ、ローマ字のどれでも、空白や長音記号の有無を問わず引けます。

## 各言語で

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

出力:

```text
01101 札幌市中央区 Sapporo-shi Chuo-ku
11105 さいたま市中央区 Saitama-shi Chuo-ku
12101 千葉市中央区 Chiba-shi Chuo-ku
and 11 more
```
