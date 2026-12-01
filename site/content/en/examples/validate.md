---
title: "Check stored codes"
description: "Find codes that lost a leading zero, use full-width digits, or no longer exist."
demo: validate
category: codes
order: 2
uses: [getMunicipality]
---

## How it works

Data imported from spreadsheets often has codes such as `3201` (the zero was dropped) or `２２１００` (full-width digits). Codes of municipalities that merged also stop existing.

- First check the format: exactly five ASCII digits.
- Then `getMunicipality(code)`: `null` means the code is not a current municipality, for example `13100` (the Tokyo special wards as a whole) or an old code.
- Report problems instead of fixing them silently. Adding a zero or converting digits is a decision for the owner of the data.

## In each language

::code-group

```js [Node.js]
import { getMunicipality } from "@kurashina-design/machi-regions";

function check(code) {
  if (!/^[0-9]{5}$/.test(code)) return "format: five ASCII digits expected";
  const found = getMunicipality(code);
  return found ? `ok: ${found.item.name}` : "unknown: not a current municipality";
}

// Codes as they might come from a spreadsheet or an old database.
for (const code of ["03201", "3201", "２２１００", "13100", "12345"]) console.log(code, check(code));
```

```python [Python]
import re

from machi_regions import get_municipality


def check(code):
    if not re.fullmatch(r"[0-9]{5}", code):
        return "format: five ASCII digits expected"
    found = get_municipality(code)
    return f"ok: {found['item']['name']}" if found else "unknown: not a current municipality"


# Codes as they might come from a spreadsheet or an old database.
for code in ["03201", "3201", "２２１００", "13100", "12345"]:
    print(code, check(code))
```

```java [Java]
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.RegionLookup;

// Codes as they might come from a spreadsheet or an old database.
for (String code : new String[] {"03201", "3201", "２２１００", "13100", "12345"}) {
  String status;
  if (!code.matches("[0-9]{5}")) {
    status = "format: five ASCII digits expected";
  } else {
    RegionLookup<Municipality> found = MachiRegions.getMunicipality(code);
    status = found != null ? "ok: " + found.item().name() : "unknown: not a current municipality";
  }
  System.out.println(code + " " + status);
}
```

::

Output:

```text
03201 ok: 盛岡市
3201 format: five ASCII digits expected
２２１００ format: five ASCII digits expected
13100 unknown: not a current municipality
12345 unknown: not a current municipality
```
