---
title: "政令指定都市と行政区"
description: "札幌市そのものか、その10の区かを、1つのオプションで切り替えます。"
demo: designated-cities
category: forms
order: 3
uses: [excludeDesignatedCities, municipalityType]
---

## しくみ

- 政令指定都市（`designated_city`、例: 札幌市 01100）と行政区（`designated_city_ward`、01101〜01110）は、別々のコードを持つ別々の項目です。
- `excludeDesignatedCities: true` にすると、市そのものを省き、行政区を残します。フォームで1段だけ選ばせたいときや、区まで知りたいときに使います。
- どちらかは `municipalityType` で分かります。値は `city`、`town`、`village`、`designated_city`、`designated_city_ward`、`special_ward`（東京23区）です。

## 各言語で

::code-group

```js [Node.js]
import { listMunicipalities } from "@kurashina-design/machi-regions";

const all = listMunicipalities("01").items;
// Leave out designated cities such as 札幌市 and keep their wards.
const wards = listMunicipalities("01", { excludeDesignatedCities: true }).items;

console.log(all.length, wards.length);
for (const m of [all[0], wards[0]]) console.log(m.code, m.name, m.municipalityType);
```

```python [Python]
from machi_regions import list_municipalities

all_items = list_municipalities("01")["items"]
# Leave out designated cities such as 札幌市 and keep their wards.
wards = list_municipalities("01", exclude_designated_cities=True)["items"]

print(len(all_items), len(wards))
for m in [all_items[0], wards[0]]:
    print(m["code"], m["name"], m["municipality_type"])
```

```java [Java]
import java.util.Arrays;
import java.util.List;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;

List<MunicipalityOption> all = MachiRegions.listMunicipalities("01").items();
// Leave out designated cities such as 札幌市 and keep their wards.
List<MunicipalityOption> wards = MachiRegions.listMunicipalities("01", true).items();

System.out.println(all.size() + " " + wards.size());
for (MunicipalityOption m : Arrays.asList(all.get(0), wards.get(0))) {
  System.out.println(m.code() + " " + m.name() + " " + m.municipalityType().value());
}
```

::

出力:

```text
195 194
01100 札幌市 designated_city
01101 札幌市中央区 designated_city_ward
```
