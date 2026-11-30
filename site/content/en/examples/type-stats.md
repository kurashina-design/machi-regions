---
title: "Municipality types by prefecture"
description: "Count cities, towns, villages and wards for all 47 prefectures."
demo: type-stats
category: data
order: 2
uses: [municipalityType, listMunicipalities]
---

## How it works

`municipalityType` makes simple statistics easy: Nagano has the most villages, and Tokyo is the only prefecture with special wards. `excludeDesignatedCities: true` counts each designated city through its wards, so no area is counted twice.

```python [Python]
from collections import Counter
Counter(m["municipality_type"] for m in list_municipalities("20", exclude_designated_cities=True)["items"])
```
