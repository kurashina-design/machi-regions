---
title: "Place names to codes"
description: "Convert a list of typed place names to codes, and flag the ones a person must check."
demo: address-to-code
category: codes
order: 3
uses: [searchMunicipalities, topMatchCount]
---

## How it works

A batch version of [Same name, different places](/examples/ambiguous):

- A unique exact match is converted automatically.
- A tie (府中市) or no match is flagged, with the candidates, for a person to decide.
- 北海道 alone is a prefecture name, so the municipality search returns nothing; use the prefecture search or a list for it.

The same rule keeps AI assistants honest. The [MCP server](/docs/mcp-server) tells the model to accept only unique exact matches.
