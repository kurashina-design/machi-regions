// Name search shared by searchPrefectures and searchMunicipalities.
// The rules follow docs/name-search.md and must stay identical to the Python and Java
// implementations. Keep each step in the same order as the design document.

import type { MatchType } from "./types";

/** data/search-aliases.json の構造。 */
export interface SearchAliases {
  readonly municipalities: readonly { readonly code: string; readonly names: readonly string[] }[];
  readonly counties: readonly {
    readonly prefectureCode: string;
    readonly county: string;
    readonly names: readonly string[];
  }[];
  readonly characters: readonly { readonly from: string; readonly to: string }[];
}

// Whitespace removed from queries and keys, fixed instead of relying on String.prototype.trim().
const whitespace = new Set(["\t", "\n", "\u000b", "\f", "\r", " ", "\u0085", " ", "　"]);
const smallKe: Readonly<Record<string, string>> = { "ヶ": "ケ", "ヵ": "ケ", "之": "ノ" };

const EXACT = 0;
const PREFIX = 1;
const PARTIAL = 2;
const matchTypes: readonly MatchType[] = ["exact", "prefix", "partial"];
// Match stages, compared after the match type.
const BASIC = 0;
const VARIANT = 1;
const ALIAS = 2;

const INT32_MIN = -2147483648;
const INT32_MAX = 2147483647;

export type CharacterTable = ReadonlyMap<string, string>;

/** Apply the steps shared by every key: NFKC, whitespace removal, hiragana to katakana. */
export function baseForm(text: string): string {
  let result = "";
  for (const char of text.normalize("NFKC")) {
    if (whitespace.has(char)) continue;
    const point = char.codePointAt(0)!;
    result += point >= 0x3041 && point <= 0x3096 ? String.fromCodePoint(point + 0x60) : char;
  }
  return result;
}

/** Apply the steps used only for name keys to a base form, one character at a time. */
export function nameForm(text: string, characters: CharacterTable): string {
  let result = "";
  for (const original of text) {
    const char = smallKe[original] ?? original;
    result += characters.get(char) ?? char;
  }
  return result;
}

/** Apply the steps used only for romaji keys to a base form. */
export function romajiForm(text: string): string {
  let result = "";
  for (const char of text.normalize("NFKD")) {
    const point = char.codePointAt(0)!;
    if ((point >= 0x0300 && point <= 0x036f) || char === "-") continue;
    result += char >= "A" && char <= "Z" ? String.fromCharCode(point + 0x20) : char;
  }
  return result;
}

interface NameKey {
  readonly basic: string;
  readonly variant: string;
  readonly official: boolean;
  /** Normalized prefecture name for keys that start with it. */
  readonly prefixBasic?: string;
  readonly prefixVariant?: string;
}

export interface SearchEntry<Item> {
  readonly code: string;
  readonly item: Item;
  readonly names: readonly NameKey[];
  readonly kana: readonly string[];
  readonly romaji: readonly string[];
  readonly designatedCity: boolean;
  readonly prefectureCode?: string;
  /** Kana and romaji keys that start with the prefecture, each paired with that prefix. */
  readonly prefixedKana: readonly PrefixedKey[];
  readonly prefixedRomaji: readonly PrefixedKey[];
}

interface PrefixedKey {
  readonly key: string;
  readonly prefix: string;
}

interface NameRecord {
  readonly code: string;
  readonly name: string;
  readonly nameKana: string;
  readonly nameRomaji: string;
}

interface MunicipalityRecord extends NameRecord {
  readonly prefectureCode: string;
  readonly municipalityType: string;
  readonly county: string | null;
  readonly countyKana: string | null;
  readonly countyRomaji: string | null;
  readonly ward: string | null;
  readonly wardKana: string | null;
  readonly wardRomaji: string | null;
}

export interface AliasTables {
  readonly municipalities: ReadonlyMap<string, readonly string[]>;
  readonly counties: ReadonlyMap<string, readonly string[]>;
  readonly characters: CharacterTable;
}

export function aliasTables(aliases: SearchAliases): AliasTables {
  return {
    municipalities: new Map(aliases.municipalities.map(({ code, names }) => [code, names])),
    counties: new Map(aliases.counties.map(({ prefectureCode, county, names }) => [
      `${prefectureCode}:${county}`, names,
    ])),
    characters: new Map(aliases.characters.map(({ from, to }) => [from, to])),
  };
}

function nameKey(text: string, official: boolean, characters: CharacterTable, prefecture?: string): NameKey {
  const basic = baseForm(text);
  const variant = nameForm(basic, characters);
  if (prefecture === undefined) return { basic, variant, official };
  const prefixBasic = baseForm(prefecture);
  return { basic, variant, official, prefixBasic, prefixVariant: nameForm(prefixBasic, characters) };
}

function unique(values: Iterable<string>): readonly string[] {
  return [...new Set([...values].filter((value) => value !== ""))];
}

export function prefectureEntry<Item>(
  record: NameRecord, item: Item, characters: CharacterTable,
): SearchEntry<Item> {
  return {
    code: record.code,
    item,
    names: [nameKey(record.name, true, characters)],
    kana: unique([baseForm(record.nameKana)]),
    romaji: unique([romajiForm(baseForm(record.nameRomaji))]),
    designatedCity: false,
    prefixedKana: [],
    prefixedRomaji: [],
  };
}

// Romaji suffix of a prefecture, chosen by the last character of its name. 北海道 has none.
const prefectureSuffixes: Readonly<Record<string, string>> = { "県": "ken", "都": "to", "府": "fu" };

/** Return the normalized kana and romaji prefixes, such as イワテケン and iwateken. */
export function prefecturePrefixes(prefecture: NameRecord): [kana: string, romaji: string] {
  const suffix = prefectureSuffixes[prefecture.name.slice(-1)] ?? "";
  return [baseForm(prefecture.nameKana), romajiForm(baseForm(prefecture.nameRomaji + suffix))];
}

/** Return the name keys before normalization, each with whether it is the official name. */
function municipalityNameTexts(
  record: MunicipalityRecord, tables: AliasTables,
): [text: string, official: boolean][] {
  const county = record.county ?? "";
  const rest = record.name.slice(county.length);
  const bases: [string, boolean][] = [
    [rest, true],
    ...(tables.municipalities.get(record.code) ?? []).map((name): [string, boolean] => [name, false]),
  ];
  const texts: [string, boolean][] = [];
  if (county) {
    const counties: [string, boolean][] = [
      [county, true],
      ...(tables.counties.get(`${record.prefectureCode}:${county}`) ?? [])
        .map((name): [string, boolean] => [name, false]),
    ];
    for (const [countyText, countyOfficial] of counties) {
      for (const [base, baseOfficial] of bases) {
        texts.push([countyText + base, countyOfficial && baseOfficial]);
      }
    }
  }
  texts.push(...bases);
  if (record.ward) texts.push([record.ward, true]);
  return texts;
}

export function municipalityEntry<Item>(
  record: MunicipalityRecord, item: Item, prefecture: NameRecord, tables: AliasTables,
): SearchEntry<Item> {
  const prefectureName = prefecture.name;
  const names: NameKey[] = [];
  for (const [text, official] of municipalityNameTexts(record, tables)) {
    names.push(nameKey(text, official, tables.characters));
    names.push(nameKey(prefectureName + text, official, tables.characters, prefectureName));
  }
  const kana = [record.nameKana];
  const romaji = [record.nameRomaji];
  if (record.county) {
    kana.push(record.nameKana.slice(record.countyKana!.length));
    romaji.push(record.nameRomaji.slice(record.countyRomaji!.length));
  }
  if (record.ward) {
    kana.push(record.wardKana!);
    romaji.push(record.wardRomaji!);
  }
  const kanaKeys = unique(kana.map(baseForm));
  const romajiKeys = unique(romaji.map((text) => romajiForm(baseForm(text))));
  const [kanaPrefix, romajiPrefix] = prefecturePrefixes(prefecture);
  return {
    code: record.code,
    item,
    names,
    kana: kanaKeys,
    romaji: romajiKeys,
    designatedCity: record.municipalityType === "designated_city",
    prefectureCode: record.prefectureCode,
    prefixedKana: kanaKeys.map((key) => ({ key: kanaPrefix + key, prefix: kanaPrefix })),
    prefixedRomaji: romajiKeys.map((key) => ({ key: romajiPrefix + key, prefix: romajiPrefix })),
  };
}

function match(query: string, key: string, allowPartial = true): number | undefined {
  if (query === key) return EXACT;
  if (key.startsWith(query)) return PREFIX;
  if (allowPartial && key.includes(query)) return PARTIAL;
  return undefined;
}

function matchName(query: string, key: string, prefix: string | undefined): number | undefined {
  if (!query) return undefined;
  if (prefix === undefined) return match(query, key);
  // Prefecture-prefixed keys apply only when the query continues past the prefecture name.
  if (query.length > prefix.length && query.startsWith(prefix)) return match(query, key, false);
  return undefined;
}

type Rank = readonly [type: number, stage: number];

function better(candidate: Rank, best: Rank | undefined): boolean {
  return best === undefined || candidate[0] < best[0] || (candidate[0] === best[0] && candidate[1] < best[1]);
}

function rank<Item>(entry: SearchEntry<Item>, basic: string, variant: string, romaji: string): Rank | undefined {
  let best: Rank | undefined;
  const consider = (type: number | undefined, stage: number) => {
    if (type !== undefined && better([type, stage], best)) best = [type, stage];
  };
  for (const key of entry.names) {
    if (key.official) {
      consider(matchName(basic, key.basic, key.prefixBasic), BASIC);
      consider(matchName(variant, key.variant, key.prefixVariant), VARIANT);
    } else {
      consider(matchName(variant, key.variant, key.prefixVariant), ALIAS);
    }
  }
  if (basic) for (const key of entry.kana) consider(match(basic, key), BASIC);
  if (romaji) for (const key of entry.romaji) consider(match(romaji, key), BASIC);
  for (const { key, prefix } of entry.prefixedKana) consider(matchName(basic, key, prefix), BASIC);
  for (const { key, prefix } of entry.prefixedRomaji) consider(matchName(romaji, key, prefix), BASIC);
  return best;
}

export interface SearchCounts<Item> {
  readonly items: readonly Item[];
  readonly totalMatches: number;
  readonly topMatchType: MatchType | null;
  readonly topMatchCount: number;
}

/** Return matched items in rank order with the counts described in the design document. */
export function search<Item>(
  entries: readonly SearchEntry<Item>[], query: unknown, characters: CharacterTable, limit?: number,
): SearchCounts<Item> {
  const ranked: { rank: Rank; code: string; item: Item }[] = [];
  if (typeof query === "string") {
    const basic = baseForm(query);
    const variant = nameForm(basic, characters);
    const romaji = romajiForm(basic);
    for (const entry of entries) {
      const found = rank(entry, basic, variant, romaji);
      if (found) ranked.push({ rank: found, code: entry.code, item: entry.item });
    }
  }
  ranked.sort((a, b) => a.rank[0] - b.rank[0] || a.rank[1] - b.rank[1] || compare(a.code, b.code));
  const top = ranked[0]?.rank;
  let items = ranked.map(({ item }) => item);
  if (limit !== undefined) items = items.slice(0, Math.max(limit, 0));
  return Object.freeze({
    items: Object.freeze(items),
    totalMatches: ranked.length,
    topMatchType: top ? matchTypes[top[0]] ?? null : null,
    topMatchCount: top ? ranked.filter(({ rank }) => rank[0] === top[0] && rank[1] === top[1]).length : 0,
  });
}

function compare(a: string, b: string): number {
  return a < b ? -1 : a > b ? 1 : 0;
}

/** Validate limit before the query is looked at. undefined and null mean no limit. */
export function checkLimit(limit: unknown): number | undefined {
  if (limit === undefined || limit === null) return undefined;
  if (typeof limit !== "number" || !Number.isInteger(limit)) {
    throw new TypeError(`limit must be an integer or undefined, got ${String(limit)}`);
  }
  if (limit < INT32_MIN || limit > INT32_MAX) {
    throw new RangeError(`limit must be a signed 32-bit integer, got ${limit}`);
  }
  return limit;
}
