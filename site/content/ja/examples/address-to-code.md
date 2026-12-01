---
title: "地名からコードへ"
description: "入力された地名の一覧をコードに変え、人が確かめるべきものに印を付けます。"
demo: address-to-code
category: codes
order: 3
uses: [searchMunicipalities, topMatchCount]
---

## しくみ

[同じ名前の別の場所](/ja/examples/ambiguous)を一括で行う例です。

- 完全一致が1件だけなら、自動でコードにします。
- 同点（府中市）や該当なしは、候補を添えて印を付け、人に判断を任せます。
- 「北海道」だけは都道府県名なので、市区町村の検索では何も返りません。都道府県の検索や一覧を使います。

同じ規則は、AI アシスタントの誤答も防ぎます。[MCP サーバー](/ja/docs/mcp-server)は、完全一致が1件のときだけ答えにするようモデルに伝えます。

## 各言語で

::code-group

```js [Node.js]
import { prefecturesByCode, searchMunicipalities } from "@kurashina-design/machi-regions";

const prefectures = prefecturesByCode().byCode;

// Convert only a unique exact match. Everything else goes to a person.
for (const text of ["岩手県紫波町", "Sapporo-shi Chuo-ku", "府中市", "北海道"]) {
  const result = searchMunicipalities(text, { limit: 5 });
  if (result.topMatchType === "exact" && result.topMatchCount === 1) {
    console.log(text, "->", result.items[0].code);
  } else if (result.totalMatches === 0) {
    console.log(text, "-> not found");
  } else {
    const candidates = result.items.slice(0, result.topMatchCount).map((m) => prefectures[m.prefectureCode].name + m.name);
    console.log(text, "-> check:", candidates.join(" / "));
  }
}
```

```python [Python]
from machi_regions import prefectures_by_code, search_municipalities

prefectures = prefectures_by_code()["by_code"]

# Convert only a unique exact match. Everything else goes to a person.
for text in ["岩手県紫波町", "Sapporo-shi Chuo-ku", "府中市", "北海道"]:
    result = search_municipalities(text, limit=5)
    if result["top_match_type"] == "exact" and result["top_match_count"] == 1:
        print(text, "->", result["items"][0]["code"])
    elif result["total_matches"] == 0:
        print(text, "-> not found")
    else:
        top = result["items"][: result["top_match_count"]]
        candidates = [prefectures[m["prefecture_code"]]["name"] + m["name"] for m in top]
        print(text, "-> check:", " / ".join(candidates))
```

```java [Java]
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MatchType;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.Prefecture;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

Map<String, Prefecture> prefectures = MachiRegions.prefecturesByCode().byCode();
MunicipalitySearchOptions options = MunicipalitySearchOptions.builder().limit(5).build();

// Convert only a unique exact match. Everything else goes to a person.
for (String text : new String[] {"岩手県紫波町", "Sapporo-shi Chuo-ku", "府中市", "北海道"}) {
  RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities(text, options);
  if (result.topMatchType() == MatchType.EXACT && result.topMatchCount() == 1) {
    System.out.println(text + " -> " + result.items().get(0).code());
  } else if (result.totalMatches() == 0) {
    System.out.println(text + " -> not found");
  } else {
    List<String> candidates = new ArrayList<String>();
    for (Municipality m : result.items().subList(0, result.topMatchCount())) {
      candidates.add(prefectures.get(m.prefectureCode()).name() + m.name());
    }
    System.out.println(text + " -> check: " + String.join(" / ", candidates));
  }
}
```

::

出力:

```text
岩手県紫波町 -> 03321
Sapporo-shi Chuo-ku -> 01101
府中市 -> check: 東京都府中市 / 広島県府中市
北海道 -> not found
```
