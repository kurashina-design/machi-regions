---
title: "日本のドットマップ"
description: "すべての市区町村の代表点を、素のSVGで描きます。"
demo: dot-map
category: data
order: 1
uses: [latitude, longitude, listMunicipalities]
---

## しくみ

- 都道府県と市区町村は、`latitude` と `longitude` を持っています。アドレス・ベース・レジストリの代表点（JGD2011、単位は度）で、区域の中の1点です。中心や境界ではありません。
- 約1,900の点なら、SVGでそのまま描けます。全体を見るには簡単な投影で足ります。本格的な地図には地図のライブラリを使ってください。
- 点に重ねると名前が出ます。クリックすると、その都道府県を選びます。
