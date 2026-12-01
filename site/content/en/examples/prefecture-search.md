---
title: "Prefecture search"
description: "Find prefectures by name, kana or romaji, with the same rules as municipalities."
demo: prefecture-search
category: search
order: 4
uses: [searchPrefectures]
---

## How it works

`searchPrefectures(query)` uses the same normalization and ranking as the municipality search. The 都, 道, 府 and 県 suffixes can be left out, so 東京 and とうきょう both find 東京都.

## In each language

::code-group

```js [Node.js]
import { searchPrefectures } from "@kurashina-design/machi-regions";

// The 都, 道, 府 and 県 suffixes can be left out.
for (const query of ["とうきょう", "大阪", "Hokkaido", "ｷｮｳﾄ"]) {
  const p = searchPrefectures(query).items[0];
  console.log(query, "->", p.code, p.name, p.nameRomaji);
}
```

```python [Python]
from machi_regions import search_prefectures

# The 都, 道, 府 and 県 suffixes can be left out.
for query in ["とうきょう", "大阪", "Hokkaido", "ｷｮｳﾄ"]:
    p = search_prefectures(query)["items"][0]
    print(query, "->", p["code"], p["name"], p["name_romaji"])
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Prefecture;

// The 都, 道, 府 and 県 suffixes can be left out.
for (String query : new String[] {"とうきょう", "大阪", "Hokkaido", "ｷｮｳﾄ"}) {
  Prefecture p = MachiRegions.searchPrefectures(query).items().get(0);
  System.out.println(query + " -> " + p.code() + " " + p.name() + " " + p.nameRomaji());
}
```

::

Output:

```text
とうきょう -> 13 東京都 Tokyo
大阪 -> 27 大阪府 Osaka
Hokkaido -> 01 北海道 Hokkaido
ｷｮｳﾄ -> 26 京都府 Kyoto
```
