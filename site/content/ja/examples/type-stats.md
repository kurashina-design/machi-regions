---
title: "都道府県ごとの種類の内訳"
description: "47都道府県の市、町、村、区を数えます。"
demo: type-stats
category: data
order: 2
uses: [municipalityType, listMunicipalities]
---

## しくみ

`municipalityType` があれば、簡単な集計ができます。村が最も多いのは長野県で、特別区があるのは東京都だけです。`excludeDesignatedCities: true` にすると、政令指定都市を行政区で数えるので、同じ区域を二重に数えません。

```python [Python]
from collections import Counter
Counter(m["municipality_type"] for m in list_municipalities("20", exclude_designated_cities=True)["items"])
```
