---
title: "Designated cities and their wards"
description: "Show either Sapporo itself or its ten wards, with one option."
demo: designated-cities
category: forms
order: 3
uses: [excludeDesignatedCities, municipalityType]
---

## How it works

- A designated city (`designated_city`, such as 札幌市 01100) and its wards (`designated_city_ward`, 01101 to 01110) are separate items with separate codes.
- `excludeDesignatedCities: true` leaves out the city itself and keeps the wards. Use it when a form should ask for one level only and the ward is the answer you need.
- `municipalityType` tells you which is which: `city`, `town`, `village`, `designated_city`, `designated_city_ward` or `special_ward` (the 23 wards of Tokyo).

## In each language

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

Output:

```text
195 194
01100 札幌市 designated_city
01101 札幌市中央区 designated_city_ward
```
