---
title: "コードから引く"
description: "5桁のコードから、名前、読み、種類、代表点を引きます。"
demo: lookup
category: codes
order: 1
uses: [getMunicipality, getPrefecture]
---

## しくみ

- `getMunicipality(code)` は `{ item, source, asOf }` を返します。現在の市区町村のコードでなければ `null` です。
- 市区町村コードの先頭2桁は都道府県コードなので、`getPrefecture(code.slice(0, 2))` で都道府県が分かります。
- コードは先頭のゼロを含む**文字列**です。データベースや表計算でも文字列のまま扱います。`01101` を数値で保存すると `1101` になってしまいます。

```python [Python]
found = get_municipality("01101")
found["item"]["name"] if found else None  # "札幌市中央区"
```

```java [Java]
var found = MachiRegions.getMunicipality("01101"); // 未登録なら null
```
