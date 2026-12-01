---
title: "Municipality types by prefecture"
description: "Count cities, towns, villages and wards for all 47 prefectures."
demo: type-stats
category: data
order: 2
uses: [municipalityType, listMunicipalities]
---

## How it works

`municipalityType` makes simple statistics easy: Nagano has the most villages, and Tokyo is the only prefecture with special wards. `excludeDesignatedCities: true` counts each designated city through its wards, so no area is counted twice.

## In each language

::code-group

```js [Node.js]
import { listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

// Count each type. Designated cities are left out, so each place is counted once through its wards.
function countTypes(prefectureCode) {
  const counts = {};
  for (const m of listMunicipalities(prefectureCode, { excludeDesignatedCities: true }).items) {
    counts[m.municipalityType] = (counts[m.municipalityType] ?? 0) + 1;
  }
  return counts;
}

const nagano = countTypes("20");
console.log(Object.entries(nagano).map(([type, n]) => `${type}=${n}`).join(" "));

const villages = (p) => countTypes(p.code).village ?? 0;
const top = [...listPrefectures().items].sort((a, b) => villages(b) - villages(a)).slice(0, 3);
console.log(top.map((p) => `${p.name} ${villages(p)}`).join(", "));
```

```python [Python]
from collections import Counter

from machi_regions import list_municipalities, list_prefectures


# Count each type. Designated cities are left out, so each place is counted once through its wards.
def count_types(prefecture_code):
    items = list_municipalities(prefecture_code, exclude_designated_cities=True)["items"]
    return Counter(m["municipality_type"] for m in items)


nagano = count_types("20")
print(" ".join(f"{type_}={n}" for type_, n in nagano.items()))


def villages(p):
    return count_types(p["code"])["village"]


top = sorted(list_prefectures()["items"], key=villages, reverse=True)[:3]
print(", ".join(f"{p['name']} {villages(p)}" for p in top))
```

```java [Java]
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;
import jp.kurashina.machiregions.MachiRegions.Prefecture;

// Count each type. Designated cities are left out, so each place is counted once through its wards.
Function<String, Map<String, Integer>> countTypes = prefectureCode -> {
  Map<String, Integer> counts = new LinkedHashMap<>();
  for (MunicipalityOption m : MachiRegions.listMunicipalities(prefectureCode, true).items()) {
    counts.merge(m.municipalityType().value(), 1, Integer::sum);
  }
  return counts;
};

Map<String, Integer> nagano = countTypes.apply("20");
System.out.println(nagano.entrySet().stream()
    .map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining(" ")));

Function<Prefecture, Integer> villages = p -> countTypes.apply(p.code()).getOrDefault("village", 0);
List<Prefecture> top = MachiRegions.listPrefectures().items().stream()
    .sorted(Comparator.comparing(villages).reversed()).limit(3).collect(Collectors.toList());
System.out.println(top.stream().map(p -> p.name() + " " + villages.apply(p)).collect(Collectors.joining(", ")));
```

::

Output:

```text
city=19 town=23 village=35
長野県 35, 北海道 21, 沖縄県 19
```
