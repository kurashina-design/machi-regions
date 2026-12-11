---
title: "表記揺れ"
description: "人が書きがちな10通りの地名と、それぞれが見つける正式名。"
demo: variants
category: search
order: 1
uses: [searchMunicipalities, search-aliases.json]
---

## しくみ

検索語と名前の両方を、比べる前にそろえます。

- 全角と半角、ひらがなとカタカナ、途中も含めた空白の違いを区別しません。
- 名前では「ヶ」「ヵ」「ケ」を同じ文字とし、「之」「ノ」「の」も同じ文字とします。
- ローマ字は、大文字と小文字、長音記号（`Chūō`）、ハイフンを区別しません。
- 地名ごとの旧字体・略字は、`search-aliases.json` に別名として登録しています。例: 粕屋郡 → 糟屋郡、塩釜市 → 塩竈市。結果の名前は常にABRの正式な表記です。

別名で一致したものは、正式な表記で一致したものの後に並びます。詳しくは[照合規則](https://github.com/kurashina-design/machi-regions/blob/main/docs/name-search.ja.md)を参照してください。

## 各言語で

::code-group

```js [Node.js]
import { searchMunicipalities } from "@kurashina-design/machi-regions";

const queries = ["しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"];
for (const query of queries) {
  const result = searchMunicipalities(query);
  const m = result.items[0];
  console.log(`${query} -> ${m.code} ${m.name} (${result.topMatchType})`);
}
```

```python [Python]
from machi_regions import search_municipalities

queries = ["しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"]
for query in queries:
    result = search_municipalities(query)
    m = result["items"][0]
    print(f"{query} -> {m['code']} {m['name']} ({result['top_match_type']})")
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

String[] queries = {"しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"};
for (String query : queries) {
  RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities(query);
  Municipality m = result.items().get(0);
  System.out.println(query + " -> " + m.code() + " " + m.name() + " (" + result.topMatchType().value() + ")");
}
```

::

出力:

```text
しわちょう -> 03321 紫波郡紫波町 (exact)
ｼﾜﾁｮｳ -> 03321 紫波郡紫波町 (exact)
shiwa cho -> 03321 紫波郡紫波町 (exact)
Shiwa-chō -> 03321 紫波郡紫波町 (exact)
ふくおかけん かすやまち -> 40349 糟屋郡粕屋町 (exact)
粕屋郡粕屋町 -> 40349 糟屋郡粕屋町 (exact)
塩釜市 -> 04203 塩竈市 (exact)
```
