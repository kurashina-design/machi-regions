---
title: "Filters and limits"
description: "Narrow a search to one prefecture, drop designated cities, and cap the number of items."
demo: narrow
category: search
order: 3
uses: [prefectureCode, excludeDesignatedCities, limit, totalMatches]
---

## How it works

- `prefectureCode` keeps only one prefecture. An unknown code gives no match; `null` means no filter.
- `excludeDesignatedCities` drops the parent designated cities and keeps their wards.
- `limit` caps `items`. `totalMatches` is counted after the filters and before the limit. A limit of 0 returns no items but still returns the counts.
- `limit` must be a whole number. Other values throw `TypeError` (Node.js and Python) instead of being guessed.
