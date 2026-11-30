---
title: "Designated cities and their wards"
description: "Show either Sapporo itself or its ten wards, with one option."
demo: designated-cities
category: forms
order: 3
uses: [excludeDesignatedCities, municipalityType]
---

## How it works

- A designated city (`designated_city`, such as 札幌市 01100) and its wards (`designated_city_ward`, 01101 to 01110) are separate items with separate codes.
- `excludeDesignatedCities: true` leaves out the city itself and keeps the wards. Use it when a form should ask for one level only and the ward is the answer you need.
- `municipalityType` tells you which is which: `city`, `town`, `village`, `designated_city`, `designated_city_ward` or `special_ward` (the 23 wards of Tokyo).

## On the server

```python [Python]
list_municipalities("01", exclude_designated_cities=True)
```

```java [Java]
MachiRegions.listMunicipalities("01", true);
```
