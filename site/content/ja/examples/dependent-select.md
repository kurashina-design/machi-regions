---
title: "都道府県と市区町村の選択欄"
description: "都道府県を選ぶと、その市区町村を選べる2段の選択欄。保存するのはコード、表示するのは名前です。"
demo: dependent-select
category: forms
order: 1
uses: [listPrefectures, listMunicipalities, getMunicipality]
---

## しくみ

- `listPrefectures()` は47都道府県をコード順に返します。`listMunicipalities(code)` は1つの都道府県の市区町村・行政区をコード順に返します。
- 保存するのは名前ではなく**コード**（`"03201"`）にします。名前は合併などで変わることがあり、ほかのシステムとやり取りするのはコードです。
- 都道府県を変えたら、市区町村の選択を消します。前のコードは別の都道府県のものだからです。

## 各言語で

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

出力:

```text
47 03 岩手県
33 03201 盛岡市
```
