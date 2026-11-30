---
title: "CSVに書き出す"
description: "都道府県の市区町村を、表計算で開きやすいCSVでダウンロードします。"
demo: csv-export
category: data
order: 3
uses: [listMunicipalities, getMunicipality, asOf]
---

## しくみ

- 一覧でコードを得て、`getMunicipality` で `latitude` などの全項目を加えます。
- UTF-8 のバイト順マークを付けると、表計算ソフトが日本語を正しく読めます。
- 最後の行に出典と基準日（`asOf`）を入れ、データの利用規約が求める出典の表示をデータと一緒に保ちます。

```python [Python]
import csv, sys
from machi_regions import get_municipality, list_municipalities

writer = csv.writer(sys.stdout)
writer.writerow(["code", "name", "nameKana"])
for m in list_municipalities("03")["items"]:
    writer.writerow([m["code"], m["name"], m["name_kana"]])
```
