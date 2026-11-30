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

## On the server

```python [Python]
from machi_regions import list_municipalities, list_prefectures

prefectures = list_prefectures()["items"]
municipalities = list_municipalities("03")["items"]
```

```java [Java]
var prefectures = MachiRegions.listPrefectures().items();
var municipalities = MachiRegions.listMunicipalities("03").items();
```
