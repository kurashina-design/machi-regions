---
title: "Same name, different places"
description: "伊達市 is in Hokkaido and in Fukushima. Decide when the first result is safe to use."
demo: ambiguous
category: search
order: 2
uses: [topMatchType, topMatchCount, prefectureCode]
---

## How it works

Japan has many municipalities with the same name: 伊達市, 府中市, and eleven wards named 中央区. Taking `items[0]` blindly can give the wrong place.

Use the first item **only when all three hold**:

- `items` is not empty,
- `topMatchType` is `"exact"`,
- `topMatchCount` is `1`.

Otherwise, ask the user or search again with `prefectureCode`. `topMatchCount` is the number of items that tie with the first one, so it is also how many choices to show.

## On the server

```python [Python]
result = search_municipalities(text)
if result["items"] and result["top_match_type"] == "exact" and result["top_match_count"] == 1:
    code = result["items"][0]["code"]
```

```java [Java]
var result = MachiRegions.searchMunicipalities(text);
if (!result.items().isEmpty() && result.topMatchType() == MatchType.EXACT && result.topMatchCount() == 1) {
  String code = result.items().get(0).code();
}
```
