---
title: "都道府県の検索"
description: "名前・読み・ローマ字で都道府県を探します。規則は市区町村の検索と同じです。"
demo: prefecture-search
category: search
order: 4
uses: [searchPrefectures]
---

## しくみ

`searchPrefectures(query)` は、市区町村の検索と同じ正規化と並び順を使います。「都」「道」「府」「県」は省いてもよく、「東京」でも「とうきょう」でも東京都が見つかります。

```python [Python]
search_prefectures("とうきょう")["items"][0]["code"]  # "13"
```

```java [Java]
MachiRegions.searchPrefectures("とうきょう").items().get(0).code(); // "13"
```
