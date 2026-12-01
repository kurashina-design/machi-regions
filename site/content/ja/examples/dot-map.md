---
title: "日本のドットマップ"
description: "すべての市区町村の代表点を、素のSVGで描きます。"
demo: dot-map
category: data
order: 1
uses: [latitude, longitude, listMunicipalities]
---

## しくみ

- 都道府県と市区町村は、`latitude` と `longitude` を持っています。アドレス・ベース・レジストリの代表点（JGD2011、単位は度）で、区域の中の1点です。中心や境界ではありません。
- 約1,900の点なら、SVGでそのまま描けます。全体を見るには簡単な投影で足ります。本格的な地図には地図のライブラリを使ってください。
- 点に重ねると名前が出ます。クリックすると、その都道府県を選びます。

## 各言語で

::code-group

```js [Node.js]
import { listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const points = listPrefectures().items
  .flatMap((p) => listMunicipalities(p.code, { excludeDesignatedCities: true }).items)
  .filter((m) => m.latitude !== null && m.longitude !== null);

// A simple equirectangular projection is enough for an overview.
const circles = points.map((m) => {
  const x = ((m.longitude - 122) * 20).toFixed(1);
  const y = ((46 - m.latitude) * 24).toFixed(1);
  return `<circle cx="${x}" cy="${y}" r="1.5"><title>${m.name}</title></circle>`;
});
const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 520 560">${circles.join("")}</svg>`;

console.log(points.length);
console.log(circles[0]);
```

```python [Python]
from machi_regions import list_municipalities, list_prefectures

points = [
    m
    for p in list_prefectures()["items"]
    for m in list_municipalities(p["code"], exclude_designated_cities=True)["items"]
    if m["latitude"] is not None and m["longitude"] is not None
]

# A simple equirectangular projection is enough for an overview.
circles = [
    f'<circle cx="{(m["longitude"] - 122) * 20:.1f}" cy="{(46 - m["latitude"]) * 24:.1f}" r="1.5">'
    f'<title>{m["name"]}</title></circle>'
    for m in points
]
svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 520 560">{"".join(circles)}</svg>'

print(len(points))
print(circles[0])
```

```java [Java]
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;

List<MunicipalityOption> points = MachiRegions.listPrefectures().items().stream()
    .flatMap(p -> MachiRegions.listMunicipalities(p.code(), true).items().stream())
    .filter(m -> m.latitude() != null && m.longitude() != null)
    .collect(Collectors.toList());

// A simple equirectangular projection is enough for an overview.
List<String> circles = points.stream().map(m -> String.format(Locale.ROOT,
    "<circle cx=\"%.1f\" cy=\"%.1f\" r=\"1.5\"><title>%s</title></circle>",
    (m.longitude() - 122) * 20, (46 - m.latitude()) * 24, m.name())).collect(Collectors.toList());
String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 520 560\">" + String.join("", circles) + "</svg>";

System.out.println(points.size());
System.out.println(circles.get(0));
```

::

出力:

```text
1898
<circle cx="387.1" cy="70.5" r="1.5"><title>札幌市中央区</title></circle>
```
