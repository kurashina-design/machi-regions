---
title: "絞り込みと件数"
description: "1つの都道府県に絞り、政令指定都市を省き、返す件数を抑えます。"
demo: narrow
category: search
order: 3
uses: [prefectureCode, excludeDesignatedCities, limit, totalMatches]
---

## しくみ

- `prefectureCode` は1つの都道府県に絞ります。未登録のコードなら該当なし、`null` は指定なしです。
- `excludeDesignatedCities` は政令指定都市そのものを省き、行政区を残します。
- `limit` は `items` の件数の上限です。`totalMatches` は絞り込みの後、上限を当てる前の件数です。0にすると `items` は空ですが、件数は返ります。
- `limit` は整数で渡します。それ以外の値は推測せず、`TypeError`（Node.js・Python）にします。
