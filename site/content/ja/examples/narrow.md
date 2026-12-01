---
title: "絞り込みと件数"
description: "1つの都道府県に絞り、政令指定都市を省き、返す件数を抑えます。"
demo: narrow
category: search
order: 3
uses: [prefectureCode, excludeDesignatedCities, limit, totalMatches]
---

## しくみ

- `prefectureCode` は1つの都道府県に絞ります。未登録のコードなら該当なし、`null` は指定なしです。
- `excludeDesignatedCities` は政令指定都市そのものを省き、行政区を残します。
- `limit` は `items` の件数の上限です。`totalMatches` は絞り込みの後、上限を当てる前の件数です。0にすると `items` は空ですが、件数は返ります。
- `limit` は整数で渡します。それ以外の値は推測せず、`TypeError`（Node.js・Python）にします。

## 各言語で

::code-group

```js [Node.js]
import { searchMunicipalities } from "@kurashina-design/machi-regions";

const all = searchMunicipalities("中央区", { limit: 3 });
console.log(all.totalMatches, all.items.map((m) => m.code).join(" "));

// Only Osaka (27).
const osaka = searchMunicipalities("中央区", { prefectureCode: "27" });
console.log(osaka.totalMatches, osaka.items[0].code, osaka.items[0].name);

// Count the wards of Sapporo without the city itself. A limit of 0 returns only the counts.
const counts = searchMunicipalities("札幌市", { excludeDesignatedCities: true, limit: 0 });
console.log(counts.totalMatches, counts.items.length);
```

```python [Python]
from machi_regions import search_municipalities

all_wards = search_municipalities("中央区", limit=3)
print(all_wards["total_matches"], " ".join(m["code"] for m in all_wards["items"]))

# Only Osaka (27).
osaka = search_municipalities("中央区", prefecture_code="27")
print(osaka["total_matches"], osaka["items"][0]["code"], osaka["items"][0]["name"])

# Count the wards of Sapporo without the city itself. A limit of 0 returns only the counts.
counts = search_municipalities("札幌市", exclude_designated_cities=True, limit=0)
print(counts["total_matches"], len(counts["items"]))
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

RegionSearchResult<Municipality> all = MachiRegions.searchMunicipalities("中央区",
    MunicipalitySearchOptions.builder().limit(3).build());
StringBuilder codes = new StringBuilder();
for (Municipality m : all.items()) codes.append(codes.length() > 0 ? " " : "").append(m.code());
System.out.println(all.totalMatches() + " " + codes);

// Only Osaka (27).
RegionSearchResult<Municipality> osaka = MachiRegions.searchMunicipalities("中央区",
    MunicipalitySearchOptions.builder().prefectureCode("27").build());
System.out.println(osaka.totalMatches() + " " + osaka.items().get(0).code() + " " + osaka.items().get(0).name());

// Count the wards of Sapporo without the city itself. A limit of 0 returns only the counts.
RegionSearchResult<Municipality> counts = MachiRegions.searchMunicipalities("札幌市",
    MunicipalitySearchOptions.builder().excludeDesignatedCities(true).limit(0).build());
System.out.println(counts.totalMatches() + " " + counts.items().size());
```

::

出力:

```text
11 01101 11105 12101
1 27128 大阪市中央区
10 0
```
