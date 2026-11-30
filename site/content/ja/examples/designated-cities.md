---
title: "政令指定都市と行政区"
description: "札幌市そのものか、その10の区かを、1つのオプションで切り替えます。"
demo: designated-cities
category: forms
order: 3
uses: [excludeDesignatedCities, municipalityType]
---

## しくみ

- 政令指定都市（`designated_city`、例: 札幌市 01100）と行政区（`designated_city_ward`、01101〜01110）は、別々のコードを持つ別々の項目です。
- `excludeDesignatedCities: true` にすると、市そのものを省き、行政区を残します。フォームで1段だけ選ばせたいときや、区まで知りたいときに使います。
- どちらかは `municipalityType` で分かります。値は `city`、`town`、`village`、`designated_city`、`designated_city_ward`、`special_ward`（東京23区）です。

## サーバー側では

```python [Python]
list_municipalities("01", exclude_designated_cities=True)
```

```java [Java]
MachiRegions.listMunicipalities("01", true);
```
