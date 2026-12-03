---
title: "Credit the source"
description: "Show where the data comes from and how fresh it is, as the data license asks."
demo: attribution
category: data
order: 4
uses: [source, lastModified, asOf]
---

## How it works

Every response includes `source` (publisher, dataset, URL, license, processor, and `lastModified`, the date of the original file) and `asOf`, the date the regions are valid for. `asOf` is the day the bundled data was checked against the latest Address Base Registry and the official code list of the Ministry of Internal Affairs and Communications. The bundled data is under the Public Data License (Version 1.0), which asks you to:

- credit the source, and
- say that the data was processed.

A credit such as the one in the demo covers both. See [Data and license](/docs/data-and-license).

## In each language

::code-group

```js [Node.js]
import { listMunicipalities } from "@kurashina-design/machi-regions";

// Every response carries the source and the date the data is valid for.
const { source, asOf } = listMunicipalities("03");
console.log(`出典: ${source.publisher}「${source.dataset}」（${source.lastModified}更新）を ${source.processedBy} が machi-regions で加工`);
console.log(`as of ${asOf}, ${source.license}, ${source.url}`);
```

```python [Python]
from machi_regions import list_municipalities

# Every response carries the source and the date the data is valid for.
result = list_municipalities("03")
source = result["source"]
print(f"出典: {source['publisher']}「{source['dataset']}」（{source['last_modified']}更新）を {source['processed_by']} が machi-regions で加工")
print(f"as of {result['as_of']}, {source['license']}, {source['url']}")
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.DataSource;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;
import jp.kurashina.machiregions.MachiRegions.RegionList;

// Every response carries the source and the date the data is valid for.
RegionList<MunicipalityOption> result = MachiRegions.listMunicipalities("03");
DataSource source = result.source();
System.out.println("出典: " + source.publisher() + "「" + source.dataset() + "」（" + source.lastModified()
    + "更新）を " + source.processedBy() + " が machi-regions で加工");
System.out.println("as of " + result.asOf() + ", " + source.license() + ", " + source.url());
```

::

Output:

```text
出典: デジタル庁「アドレス・ベース・レジストリ 市区町村マスター」（2024-03-12更新）を Kurashina Design が machi-regions で加工
as of 2026-12-02, PDL-1.0, https://dataset.address-br.digital.go.jp/
```
