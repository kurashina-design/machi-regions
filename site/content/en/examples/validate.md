---
title: "Check stored codes"
description: "Find codes that lost a leading zero, use full-width digits, or no longer exist."
demo: validate
category: codes
order: 2
uses: [getMunicipality]
---

## How it works

Data imported from spreadsheets often has codes such as `3201` (the zero was dropped) or `２２１００` (full-width digits). Codes of municipalities that merged also stop existing.

- First check the format: exactly five ASCII digits.
- Then `getMunicipality(code)`: `null` means the code is not a current municipality, for example `13100` (the Tokyo special wards as a whole) or an old code.
- Report problems instead of fixing them silently. Adding a zero or converting digits is a decision for the owner of the data.
