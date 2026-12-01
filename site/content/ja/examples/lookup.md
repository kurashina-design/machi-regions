---
title: "コードから引く"
description: "5桁のコードから、名前、読み、種類、代表点を引きます。"
demo: lookup
category: codes
order: 1
uses: [getMunicipality, getPrefecture]
---

## しくみ

- `getMunicipality(code)` は `{ item, source, asOf }` を返します。現在の市区町村のコードでなければ `null` です。
- 市区町村コードの先頭2桁は都道府県コードなので、`getPrefecture(code.slice(0, 2))` で都道府県が分かります。
- コードは先頭のゼロを含む**文字列**です。データベースや表計算でも文字列のまま扱います。`01101` を数値で保存すると `1101` になってしまいます。

## 各言語で

::code-group

```js [Node.js]
import { getMunicipality, getPrefecture } from "@kurashina-design/machi-regions";

const found = getMunicipality("01101"); // null when the code is unknown
if (found) {
  const m = found.item;
  // The first two digits are the prefecture code.
  const prefecture = getPrefecture(m.code.slice(0, 2)).item;
  console.log(m.code, prefecture.name, m.name, m.nameKana, m.nameRomaji);
  console.log(m.municipalityType, m.city, m.ward, m.latitude, m.longitude);
}
console.log(getMunicipality("1101") ? "found" : "not found");
```

```python [Python]
from machi_regions import get_municipality, get_prefecture

found = get_municipality("01101")  # None when the code is unknown
if found:
    m = found["item"]
    # The first two digits are the prefecture code.
    prefecture = get_prefecture(m["code"][:2])["item"]
    print(m["code"], prefecture["name"], m["name"], m["name_kana"], m["name_romaji"])
    print(m["municipality_type"], m["city"], m["ward"], m["latitude"], m["longitude"])
print("found" if get_municipality("1101") else "not found")
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.Prefecture;
import jp.kurashina.machiregions.MachiRegions.RegionLookup;

RegionLookup<Municipality> found = MachiRegions.getMunicipality("01101"); // null when the code is unknown
if (found != null) {
  Municipality m = found.item();
  // The first two digits are the prefecture code.
  Prefecture prefecture = MachiRegions.getPrefecture(m.code().substring(0, 2)).item();
  System.out.println(m.code() + " " + prefecture.name() + " " + m.name() + " " + m.nameKana() + " " + m.nameRomaji());
  System.out.println(m.municipalityType().value() + " " + m.city() + " " + m.ward() + " " + m.latitude() + " " + m.longitude());
}
System.out.println(MachiRegions.getMunicipality("1101") != null ? "found" : "not found");
```

::

出力:

```text
01101 北海道 札幌市中央区 サッポロシチュウオウク Sapporo-shi Chuo-ku
designated_city_ward 札幌市 中央区 43.061414 141.35389
not found
```
