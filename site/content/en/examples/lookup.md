---
title: "Look up a code"
description: "Turn a five-digit code into the name, reading, type and representative point."
demo: lookup
category: codes
order: 1
uses: [getMunicipality, getPrefecture]
---

## How it works

- `getMunicipality(code)` returns `{ item, source, asOf }`, or `null` for a code that is not a current municipality.
- The first two digits of a municipality code are its prefecture code, so `getPrefecture(code.slice(0, 2))` finds the prefecture.
- Codes are **strings** with leading zeros. Keep them as text in databases and spreadsheets; `01101` stored as a number becomes `1101`.

```python [Python]
found = get_municipality("01101")
found["item"]["name"] if found else None  # "札幌市中央区"
```

```java [Java]
var found = MachiRegions.getMunicipality("01101"); // null when unknown
```
