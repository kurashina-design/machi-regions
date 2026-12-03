---
title: "Export CSV"
description: "Download the municipalities of a prefecture as a spreadsheet-friendly CSV."
demo: csv-export
category: data
order: 3
uses: [listMunicipalities, source, asOf]
---

## How it works

- The list items already have every column needed here, including `nameRomaji`, `municipalityType`, `latitude` and `longitude`. Use `getMunicipality` only for the extra fields such as `city` and `ward`.
- A UTF-8 byte order mark helps spreadsheet apps read the Japanese text.
- The last line keeps the source credit and the `asOf` date with the data, as the data license asks.

## In each language

::code-group

```js [Node.js]
import { listMunicipalities } from "@kurashina-design/machi-regions";

// Toyama (16). The names contain no commas or quotes, so the fields need no quoting.
const { items, source, asOf } = listMunicipalities("16");
const columns = ["code", "name", "nameKana", "municipalityType", "latitude", "longitude"];
console.log(columns.join(","));
for (const m of items) console.log(columns.map((column) => m[column]).join(","));
// Keep the credit the data license asks for together with the data.
console.log(`# ${source.publisher} ${source.dataset}, processed by ${source.processedBy}, as of ${asOf}`);
```

```python [Python]
import csv
import sys

from machi_regions import list_municipalities

# Toyama (16).
result = list_municipalities("16")
columns = ["code", "name", "name_kana", "municipality_type", "latitude", "longitude"]
writer = csv.writer(sys.stdout, lineterminator="\n")
writer.writerow(["code", "name", "nameKana", "municipalityType", "latitude", "longitude"])
for m in result["items"]:
    writer.writerow([m[column] for column in columns])
# Keep the credit the data license asks for together with the data.
source = result["source"]
print(f"# {source['publisher']} {source['dataset']}, processed by {source['processed_by']}, as of {result['as_of']}")
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.DataSource;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;
import jp.kurashina.machiregions.MachiRegions.RegionList;

// Toyama (16). The names contain no commas or quotes, so the fields need no quoting.
RegionList<MunicipalityOption> result = MachiRegions.listMunicipalities("16");
System.out.println("code,name,nameKana,municipalityType,latitude,longitude");
for (MunicipalityOption m : result.items()) {
  System.out.println(String.join(",", m.code(), m.name(), m.nameKana(), m.municipalityType().value(),
      String.valueOf(m.latitude()), String.valueOf(m.longitude())));
}
// Keep the credit the data license asks for together with the data.
DataSource source = result.source();
System.out.println("# " + source.publisher() + " " + source.dataset() + ", processed by " + source.processedBy()
    + ", as of " + result.asOf());
```

::

Output:

```text
code,name,nameKana,municipalityType,latitude,longitude
16201,富山市,トヤマシ,city,36.695982,137.213449
16202,高岡市,タカオカシ,city,36.754099,137.025717
16204,魚津市,ウオヅシ,city,36.827367,137.40919
16205,氷見市,ヒミシ,city,36.855978,136.972868
16206,滑川市,ナメリカワシ,city,36.764394,137.34118
16207,黒部市,クロベシ,city,36.871437,137.447897
16208,砺波市,トナミシ,city,36.647467,136.962167
16209,小矢部市,オヤベシ,city,36.675531,136.868653
16210,南砺市,ナントシ,city,36.557451,136.875395
16211,射水市,イミズシ,city,36.730462,137.075391
16321,中新川郡舟橋村,ナカニイカワグンフナハシムラ,village,36.703525,137.307372
16322,中新川郡上市町,ナカニイカワグンカミイチマチ,town,36.698429,137.362586
16323,中新川郡立山町,ナカニイカワグンタテヤママチ,town,36.663346,137.313658
16342,下新川郡入善町,シモニイカワグンニュウゼンマチ,town,36.933578,137.502128
16343,下新川郡朝日町,シモニイカワグンアサヒマチ,town,36.946179,137.559868
# デジタル庁 アドレス・ベース・レジストリ 市区町村マスター, processed by Kurashina Design, as of 2026-12-02
```
