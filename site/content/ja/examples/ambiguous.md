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

## 各言語で

::code-group

```js [Node.js]
import { searchMunicipalities } from "@kurashina-design/machi-regions";

// Use the first item only when it is the one exact match.
function uniqueCode(result) {
  const unique = result.items.length > 0 && result.topMatchType === "exact" && result.topMatchCount === 1;
  return unique ? result.items[0].code : null;
}

const result = searchMunicipalities("伊達市");
console.log(uniqueCode(result) ?? "ask the user");
for (const m of result.items.slice(0, result.topMatchCount)) console.log(m.code, m.prefectureCode, m.name);

// Narrow the search to Fukushima (07).
console.log(uniqueCode(searchMunicipalities("伊達市", { prefectureCode: "07" })));
```

```python [Python]
from machi_regions import search_municipalities


# Use the first item only when it is the one exact match.
def unique_code(result):
    unique = result["items"] and result["top_match_type"] == "exact" and result["top_match_count"] == 1
    return result["items"][0]["code"] if unique else None


result = search_municipalities("伊達市")
print(unique_code(result) or "ask the user")
for m in result["items"][: result["top_match_count"]]:
    print(m["code"], m["prefecture_code"], m["name"])

# Narrow the search to Fukushima (07).
print(unique_code(search_municipalities("伊達市", prefecture_code="07")))
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MatchType;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities("伊達市");
// Use the first item only when it is the one exact match.
boolean unique = !result.items().isEmpty() && result.topMatchType() == MatchType.EXACT && result.topMatchCount() == 1;
System.out.println(unique ? result.items().get(0).code() : "ask the user");
for (Municipality m : result.items().subList(0, result.topMatchCount())) {
  System.out.println(m.code() + " " + m.prefectureCode() + " " + m.name());
}

// Narrow the search to Fukushima (07).
MunicipalitySearchOptions fukushima = MunicipalitySearchOptions.builder().prefectureCode("07").build();
RegionSearchResult<Municipality> narrowed = MachiRegions.searchMunicipalities("伊達市", fukushima);
System.out.println(narrowed.topMatchType() == MatchType.EXACT && narrowed.topMatchCount() == 1
    ? narrowed.items().get(0).code() : null);
```

::

出力:

```text
ask the user
01233 01 伊達市
07213 07 伊達市
07213
```
