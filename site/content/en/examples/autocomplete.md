---
title: "Search-as-you-type input"
description: "An input menu that suggests municipalities from a name, kana or romaji."
demo: autocomplete
category: forms
order: 2
uses: [searchMunicipalities, limit]
---

## How it works

- `searchMunicipalities(query, { limit: 10 })` ranks the matches: exact, then prefix, then partial. The menu keeps that order and does not filter again (`ignore-filter`).
- `limit` only cuts the list. `totalMatches` still tells you how many matched, so you can show "and 12 more".
- Hiragana, katakana, half-width kana and romaji all work, with or without spaces and macrons.

## On the server

An API endpoint for the same suggestions:

```python [Python]
from machi_regions import search_municipalities, to_json_compatible

result = search_municipalities("しわ", limit=10)
payload = to_json_compatible(result)  # camelCase JSON, the same as Node.js and Java
```

```java [Java]
var options = MunicipalitySearchOptions.builder().limit(10).build();
var result = MachiRegions.searchMunicipalities("しわ", options);
```
