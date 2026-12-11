# Name search matching rules

[日本語](name-search.ja.md)

These rules define how `searchPrefectures` and `searchMunicipalities` (`search_prefectures` and `search_municipalities` in Python) match a query and order the results. The Node.js, Python and Java implementations follow them and return the same results for the same query. When you change the implementation, change all three languages together, in the order given here.

Usage and results are described in the [API reference](api-reference.md#search-by-name).

## Search keys

Each item gets the following search keys, and the query matches the item if it matches any of them. When an item matches several keys, only the best rank is kept and the item is returned once.

| Key | Prefecture example | Municipality example (紫波郡紫波町) | Ward example (札幌市中央区) |
| --- | --- | --- | --- |
| Display name | 岩手県 | 紫波郡紫波町 | 札幌市中央区 |
| Name without the county | — | 紫波町 | — |
| Ward name alone | — | — | 中央区 |
| Prefecture name + each key above | — | 岩手県紫波郡紫波町, 岩手県紫波町 | 北海道札幌市中央区, 北海道中央区 |
| Katakana | イワテケン | シワグンシワチョウ, シワチョウ | サッポロシチュウオウク, チュウオウク |
| Prefecture katakana + the katakana above | — | イワテケンシワグンシワチョウ, イワテケンシワチョウ | ホッカイドウサッポロシチュウオウク, ホッカイドウチュウオウク |
| Romanized | Iwate | Shiwa-gun Shiwa-cho, Shiwa-cho | Sapporo-shi Chuo-ku, Chuo-ku |
| Romanized prefecture (with its suffix) + the romanized names above | — | Iwate-ken Shiwa-gun Shiwa-cho, Iwate-ken Shiwa-cho | Hokkaido Sapporo-shi Chuo-ku, Hokkaido Chuo-ku |
| Aliases (registered ones only) | — | For example 粕屋郡粕屋町 in Fukuoka | — |

- Keys with the prefecture are made by joining the names on the candidate's side, not by cutting the prefecture off the query.
- Keys with the prefecture are used for exact and prefix matches only, and only when the normalized query starts with the prefecture name and at least one character follows. They are not used for partial matches, so 北海道 alone does not match any municipality.
- Katakana and romanized names get keys with the prefecture by the same rule (いわてけんしわちょう, Iwate-ken Shiwa-cho). The prefecture's katakana is its reading in the data as it is (イワテケン, トウキョウト).
- The romanized prefecture gets a suffix from the last character of its name: `ken` for 県, `to` for 都, `fu` for 府, and none for Hokkaido (`Iwate-ken`, `Tokyo-to`, `Osaka-fu`, `Hokkaido`). `Iwate` without the suffix is not accepted in front. If `Osaka` were accepted, `Osaka-shi` would also prefix-match `Osaka` + `Shijonawate-shi` (四條畷市), and many names that equal their prefectural capital would bring extra candidates.

## Normalization

Before matching, the query and the search keys go through the same normalization. Returned names always keep the registry's spelling.

### Steps for every key

1. Normalize to NFKC. This unifies full-width letters and digits, half-width katakana and decomposed voiced marks (`カ` + U+3099 → `ガ`).
2. Remove every space, in the middle as well as at the ends. Spaces are fixed as U+0009 to U+000D, U+0020, U+0085, U+00A0 and U+3000. Each language's `trim()` or `strip()` is not used, because they remove different characters.
3. Turn hiragana (U+3041 to U+3096) into katakana by adding 0x60 to the code point.

### Extra steps by kind of key

- **Name keys** (display name, name without the county, ward name alone, with the prefecture, aliases):
  1. Replace ヶ and ヵ with ケ, and 之 with ノ.
  2. Then apply the character replacement table (below).
  - Both depend on which key is compared, not on whether the query contains kanji. For example, 上の国町 becomes 上ノ国町 through step 3 of the common steps and matches 上ノ国町 (01362).
- **Katakana keys**: no extra steps.
- **Romanized keys**:
  1. Decompose with NFKD and remove combining diacritical marks (U+0300 to U+036F).
  2. Lower-case ASCII `A` to `Z` only.
  3. Remove `-`.
  - `Chūō-ku`, `Chu`+U+0304+`o-ku`, `chuo ku` and `ChuoKu` all become `chuoku`.

For each kind of key, a query that is empty after normalization is not matched against that kind. For example, `"-"` is empty after the romanized normalization and matches no romanized key. A query that is empty for every kind returns empty `items`.

### Where the three languages agree

The result of Unicode normalization can depend on the Unicode version of the runtime. The three languages are guaranteed to agree only for queries made of the following characters. Other characters do not raise an error, but the results may differ between languages.

- Printable ASCII, and full-width letters, digits and symbols (U+FF01 to U+FF5E)
- Hiragana (U+3041 to U+3096), katakana (U+30A1 to U+30FA), the long vowel mark (U+30FC), half-width katakana (U+FF61 to U+FF9F) and the combining voiced and semi-voiced marks (U+3099, U+309A)
- CJK unified ideographs (U+4E00 to U+9FFF) and the characters in the alias and replacement tables
- Latin-1 Supplement and Latin Extended-A (U+00C0 to U+017F) and combining diacritical marks (U+0300 to U+036F)
- The space characters above

## Aliases and character replacements

The table of variants is [`data/search-aliases.json`](../data/search-aliases.json), and the same content is bundled in all three packages.

- `municipalities`: aliases of names without the county. Keys with the county or the prefecture are made from them in the same way. For example, the alias 天竜村 of 天龍村 (20413) makes the keys 天竜村, 下伊那郡天竜村, 長野県天竜村 and 長野県下伊那郡天竜村.
- `counties`: aliases of county names. For every town and village in the county, keys are made with the county part of the display name replaced. For example, 福岡県粕屋郡粕屋町 and 粕屋郡粕屋町 are exact matches for 粕屋町 (40349).
- When both the county and the town or village have aliases, keys are made for every combination of county name (official and aliases) and name without the county (official and aliases), each also with the prefecture. Only the combination of official names counts as the official spelling; the others count as aliases.
- `characters`: single characters replaced everywhere. The replacement is applied once, character by character from the start, to both the query and the name keys. A replaced character is not replaced again.

Only characters that appear in no name in the data, and that make no name equal to another municipality's, are replaced everywhere. For example, replacing 嶋 with 島 everywhere would give 鹿嶋市 and 鹿島市 the same key. Such variants are registered as aliases of the municipality instead.

### Checks when the table changes

The tests check the exact-match keys built the same way as in production. They fail when:

- a key made from an alias equals a key made from the official name of another municipality;
- keys made from aliases are the same for two different municipalities;
- a character replacement makes a key from an official name newly equal to another municipality's;
- a replaced character appears in a name in the data, a registered code or county does not exist, or an alias equals the official name.

Official names that are the same (伊達市 in Hokkaido and in Fukushima, for example) are allowed, because that is how the data is.

## Match types and order

Results are ordered by comparing, in turn:

1. Match type: exact, then prefix, then partial
2. Match stage: matched with the common steps only, then with ヶ, 之 or character replacements, then through an alias
3. Code order

`topMatchCount` is the number of items equal to the first in 1 and 2. Code order (3) is not considered when counting.

| Query | Result | `topMatchType` | `topMatchCount` |
| --- | --- | --- | --- |
| 府中 | 府中市 (13206), 府中市 (34208), 府中町 (34302) | prefix | 3 |
| 伊達市 | 01233, 07213 | exact | 2 |
| Kashima-shi | 08222, 41207, 高島市 (25212, a partial match in `Takashima-shi`) | exact | 2 |
| 鎌ヶ谷 | 鎌ケ谷市 (12224) | prefix | 1 |
| 天竜 | 浜松市天竜区 (22140), 天龍村 (20413, a prefix match through the alias 天竜村) | prefix | 1 |
| 幌市中 | 札幌市中央区 (01101) | partial | 1 |
| 北海道 | No municipality matches | `null` | 0 |

These examples are also checked by the shared test cases in [`tests/api-cases.json`](../tests/api-cases.json).
