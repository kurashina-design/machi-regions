---
title: "表記揺れ"
description: "人が書きがちな10通りの地名と、それぞれが見つける正式名。"
demo: variants
category: search
order: 1
uses: [searchMunicipalities, search-aliases.json]
---

## しくみ

検索語と名前の両方を、比べる前にそろえます。

- 全角と半角、ひらがなとカタカナ、途中も含めた空白の違いを区別しません。
- 名前では「ヶ」「ヵ」「ケ」を同じ文字とし、「之」「ノ」「の」も同じ文字とします。
- ローマ字は、大文字と小文字、長音記号（`Chūō`）、ハイフンを区別しません。
- 地名ごとの旧字体・略字は、`search-aliases.json` に別名として登録しています。例: 粕屋郡 → 糟屋郡、塩釜市 → 塩竈市。結果の名前は常にABRの正式な表記です。

別名で一致したものは、正式な表記で一致したものの後に並びます。詳しくは[照合規則](https://github.com/kurashina-design/machi-regions/blob/main/docs/name-search.md)を参照してください。
