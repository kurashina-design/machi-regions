---
title: "Place names to codes"
description: "Convert a list of typed place names to codes, and flag the ones a person must check."
demo: address-to-code
category: codes
order: 3
uses: [searchMunicipalities, topMatchCount]
---

## How it works

A batch version of [Same name, different places](/examples/ambiguous):

- A unique exact match is converted automatically.
- A tie (府中市) or no match is flagged, with the candidates, for a person to decide.
- 北海道 alone is a prefecture name, so the municipality search returns nothing; use the prefecture search or a list for it.

The same rule keeps AI assistants honest. The [MCP server](/docs/mcp-server) tells the model to accept only unique exact matches.

## In each language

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

Output:

```text
岩手県紫波町 -> 03321
Sapporo-shi Chuo-ku -> 01101
府中市 -> check: 東京都府中市 / 広島県府中市
北海道 -> not found
```
