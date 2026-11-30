---
title: "A dot map of Japan"
description: "Plot the representative point of every municipality with plain SVG."
demo: dot-map
category: data
order: 1
uses: [latitude, longitude, listMunicipalities]
---

## How it works

- Every prefecture and municipality has `latitude` and `longitude`: the Address Base Registry's representative point (JGD2011, in degrees). It is a point inside the area, not its center or its boundary.
- About 1,900 dots are few enough to draw with SVG. A simple projection is enough for an overview; use a map library for real maps.
- Hover a dot to see its name. Click one to select its prefecture.
