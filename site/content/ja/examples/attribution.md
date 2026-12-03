---
title: "出典を表示する"
description: "データの出どころと基準日を、利用規約に沿って表示します。"
demo: attribution
category: data
order: 4
uses: [source, lastModified, asOf]
---

## しくみ

すべての戻り値に、`source`（提供者、データセット、URL、利用条件、加工者、元のファイルの更新日 `lastModified`）と、基準日 `asOf` が付いています。`asOf` は、同梱データをABRの最新版と総務省のコード一覧で確かめた日で、その日に有効な都道府県・市区町村を表します。同梱データは公共データ利用規約（第1.0版）に従い、次のことが求められます。

- 出典を表示すること
- 加工したことを示すこと

デモのような表示で両方を満たせます。詳しくは[データとライセンス](/ja/docs/data-and-license)を参照してください。

## 各言語で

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

出力:

```text
出典: デジタル庁「アドレス・ベース・レジストリ 市区町村マスター」（2024-03-12更新）を Kurashina Design が machi-regions で加工
as of 2026-12-02, PDL-1.0, https://dataset.address-br.digital.go.jp/
```
