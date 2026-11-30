---
title: "入力しながら候補を出す"
description: "名前・読み・ローマ字から、市区町村の候補を出す入力欄。"
demo: autocomplete
category: forms
order: 2
uses: [searchMunicipalities, limit]
---

## しくみ

- `searchMunicipalities(query, { limit: 10 })` は、完全一致、前方一致、部分一致の順に並べて返します。入力欄はこの順を保ち、もう一度絞り込みません（`ignore-filter`）。
- `limit` は返す件数を減らすだけです。`totalMatches` には該当した件数が入るので、「ほかに12件」のように表示できます。
- ひらがな、カタカナ、半角カナ、ローマ字のどれでも、空白や長音記号の有無を問わず引けます。

## サーバー側では

同じ候補を返すAPIの例です。

```python [Python]
from machi_regions import search_municipalities, to_json_compatible

result = search_municipalities("しわ", limit=10)
payload = to_json_compatible(result)  # Node.js・Java と同じ camelCase の JSON
```

```java [Java]
var options = MunicipalitySearchOptions.builder().limit(10).build();
var result = MachiRegions.searchMunicipalities("しわ", options);
```
