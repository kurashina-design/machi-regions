---
title: "Export CSV"
description: "Download the municipalities of a prefecture as a spreadsheet-friendly CSV."
demo: csv-export
category: data
order: 3
uses: [listMunicipalities, getMunicipality, asOf]
---

## How it works

- The list gives the codes; `getMunicipality` adds the full fields such as `latitude`.
- A UTF-8 byte order mark helps spreadsheet apps read the Japanese text.
- The last line keeps the source credit and the `asOf` date with the data, as the data license asks.

```python [Python]
import csv, sys
from machi_regions import get_municipality, list_municipalities

writer = csv.writer(sys.stdout)
writer.writerow(["code", "name", "nameKana"])
for m in list_municipalities("03")["items"]:
    writer.writerow([m["code"], m["name"], m["name_kana"]])
```
