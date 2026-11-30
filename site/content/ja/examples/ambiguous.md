---
title: "同じ名前の別の場所"
description: "伊達市は北海道にも福島県にもあります。先頭の結果を使ってよいときを判断します。"
demo: ambiguous
category: search
order: 2
uses: [topMatchType, topMatchCount, prefectureCode]
---

## しくみ

日本には同じ名前の市区町村がたくさんあります。伊達市、府中市、そして中央区は11か所にあります。`items[0]` をそのまま使うと、間違えることがあります。

先頭の項目を答えにするのは、**次の3つがすべて成り立つときだけ**にします。

- `items` が空でない
- `topMatchType` が `"exact"`
- `topMatchCount` が `1`

それ以外は、利用者に確かめるか、`prefectureCode` で絞り込んで検索し直します。`topMatchCount` は先頭と同じ順位の件数なので、示す候補の数としても使えます。

## サーバー側では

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
