---
title: "Prefecture and municipality selects"
description: "Two linked selects: choose a prefecture, then one of its municipalities. Store the code, show the name."
demo: dependent-select
category: forms
order: 1
uses: [listPrefectures, listMunicipalities, getMunicipality]
---

## How it works

- `listPrefectures()` returns the 47 prefectures in code order. `listMunicipalities(code)` returns the municipalities and wards of one prefecture, also in code order.
- Store the **code** (`"03201"`), not the name. Names can change in a merger; codes are what other systems exchange.
- When the prefecture changes, clear the municipality, because the old code belongs to another prefecture.

## In each language

::code-group

```js [Node.js]
import { listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

// Options for two selects: store the code, show the name.
const prefectures = listPrefectures().items.map((p) => ({ value: p.code, label: p.name }));
const municipalities = listMunicipalities("03").items.map((m) => ({ value: m.code, label: m.name }));

console.log(prefectures.length, prefectures[2].value, prefectures[2].label);
console.log(municipalities.length, municipalities[0].value, municipalities[0].label);
```

```python [Python]
from machi_regions import list_municipalities, list_prefectures

# Options for two selects: store the code, show the name.
prefectures = [{"value": p["code"], "label": p["name"]} for p in list_prefectures()["items"]]
municipalities = [{"value": m["code"], "label": m["name"]} for m in list_municipalities("03")["items"]]

print(len(prefectures), prefectures[2]["value"], prefectures[2]["label"])
print(len(municipalities), municipalities[0]["value"], municipalities[0]["label"])
```

```java [Java]
import java.util.List;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;
import jp.kurashina.machiregions.MachiRegions.Prefecture;

// Options for two selects: store the code, show the name.
List<Prefecture> prefectures = MachiRegions.listPrefectures().items();
List<MunicipalityOption> municipalities = MachiRegions.listMunicipalities("03").items();

System.out.println(prefectures.size() + " " + prefectures.get(2).code() + " " + prefectures.get(2).name());
System.out.println(municipalities.size() + " " + municipalities.get(0).code() + " " + municipalities.get(0).name());
```

::

Output:

```text
47 03 岩手県
33 03201 盛岡市
```
