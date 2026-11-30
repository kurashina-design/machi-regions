---
title: "Prefecture search"
description: "Find prefectures by name, kana or romaji, with the same rules as municipalities."
demo: prefecture-search
category: search
order: 4
uses: [searchPrefectures]
---

## How it works

`searchPrefectures(query)` uses the same normalization and ranking as the municipality search. The 都, 道, 府 and 県 suffixes can be left out, so 東京 and とうきょう both find 東京都.

```python [Python]
search_prefectures("とうきょう")["items"][0]["code"]  # "13"
```

```java [Java]
MachiRegions.searchPrefectures("とうきょう").items().get(0).code(); // "13"
```
