---
title: "Spelling variants"
description: "Ten ways people write place names, and the official name each one finds."
demo: variants
category: search
order: 1
uses: [searchMunicipalities, search-aliases.json]
---

## How it works

The search normalizes both the query and the names before comparing them:

- Full-width and half-width forms, hiragana and katakana, and spaces anywhere are treated the same.
- In names, ヶ, ヵ and ケ are the same, and so are 之, ノ and の.
- Romaji ignores case, macrons (`Chūō`) and hyphens.
- Old or simplified characters for specific places are registered as aliases in `search-aliases.json`, for example 粕屋郡 for 糟屋郡 and 塩釜市 for 塩竈市. The result always uses the official ABR name.

A match through an alias ranks after a match on the official spelling. The full rules are in [the matching rules](https://github.com/kurashina-design/machi-regions/blob/main/docs/name-search.md).
