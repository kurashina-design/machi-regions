---
title: "保存済みのコードを検査する"
description: "先頭のゼロが消えたコード、全角の数字、もう存在しないコードを見つけます。"
demo: validate
category: codes
order: 2
uses: [getMunicipality]
---

## しくみ

表計算から取り込んだデータには、`3201`（ゼロが消えた）や `２２１００`（全角の数字）のようなコードがよく混ざります。合併した市町村のコードも、もう存在しません。

- まず形を確かめます。半角の数字ちょうど5桁です。
- 次に `getMunicipality(code)` を呼びます。`null` なら現在の市区町村のコードではありません。例: `13100`（東京都の特別区部全体）や古いコード。
- 黙って直さずに、問題として報告します。ゼロを補うか、数字を変換するかは、データの持ち主が決めることです。

## 各言語で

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

出力:

```text
03201 ok: 盛岡市
3201 format: five ASCII digits expected
２２１００ format: five ASCII digits expected
13100 unknown: not a current municipality
12345 unknown: not a current municipality
```
