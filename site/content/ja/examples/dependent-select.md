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

## サーバー側では

```python [Python]
from machi_regions import list_municipalities, list_prefectures

prefectures = list_prefectures()["items"]
municipalities = list_municipalities("03")["items"]
```

```java [Java]
var prefectures = MachiRegions.listPrefectures().items();
var municipalities = MachiRegions.listMunicipalities("03").items();
```
