---
title: "出典を表示する"
description: "データの出どころと基準日を、利用規約に沿って表示します。"
demo: attribution
category: data
order: 4
uses: [source, lastModified, asOf]
---

## しくみ

すべての戻り値に、`source`（提供者、データセット、URL、利用条件、加工者、元のファイルの更新日 `lastModified`）と、基準日 `asOf` が付いています。`asOf` は、同梱データをABRの最新版と総務省のコード一覧で確かめた日で、その日に有効な都道府県・市区町村を表します。同梱データは公共データ利用規約（第1.0版）に従い、次のことが求められます。

- 出典を表示すること
- 加工したことを示すこと

デモのような表示で両方を満たせます。詳しくは[データとライセンス](/ja/docs/data-and-license)を参照してください。
