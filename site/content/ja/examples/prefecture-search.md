---
title: "都道府県の検索"
description: "名前・読み・ローマ字で都道府県を探します。規則は市区町村の検索と同じです。"
demo: prefecture-search
category: search
order: 4
uses: [searchPrefectures]
---

## しくみ

`searchPrefectures(query)` は、市区町村の検索と同じ正規化と並び順を使います。「都」「道」「府」「県」は省いてもよく、「東京」でも「とうきょう」でも東京都が見つかります。

## 各言語で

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

出力:

```text
とうきょう -> 13 東京都 Tokyo
大阪 -> 27 大阪府 Osaka
Hokkaido -> 01 北海道 Hokkaido
ｷｮｳﾄ -> 26 京都府 Kyoto
```
