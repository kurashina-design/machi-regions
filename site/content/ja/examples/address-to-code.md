---
title: "地名からコードへ"
description: "入力された地名の一覧をコードに変え、人が確かめるべきものに印を付けます。"
demo: address-to-code
category: codes
order: 3
uses: [searchMunicipalities, topMatchCount]
---

## しくみ

[同じ名前の別の場所](/ja/examples/ambiguous)を一括で行う例です。

- 完全一致が1件だけなら、自動でコードにします。
- 同点（府中市）や該当なしは、候補を添えて印を付け、人に判断を任せます。
- 「北海道」だけは都道府県名なので、市区町村の検索では何も返りません。都道府県の検索や一覧を使います。

同じ規則は、AI アシスタントの誤答も防ぎます。[MCP サーバー](/ja/docs/mcp-server)は、完全一致が1件のときだけ答えにするようモデルに伝えます。
