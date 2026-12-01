import data from "../data/regions.json";
import aliases from "../data/search-aliases.json";
import type { RegionsDataset } from "./dataset";
import {
  aliasTables, checkLimit, municipalityEntry, prefectureEntry, search,
  type SearchAliases, type SearchEntry,
} from "./search";
import type {
  DataSource,
  ListMunicipalitiesOptions,
  Municipality,
  MunicipalityOption,
  MunicipalityType,
  Prefecture,
  PrefectureCodeIndex,
  PrefectureWithMunicipalities,
  RegionList,
  RegionLookup,
  RegionSearchResult,
  SearchMunicipalitiesOptions,
} from "./types";

export type {
  DataSource,
  ListMunicipalitiesOptions,
  Municipality,
  MunicipalityOption,
  MunicipalityType,
  Prefecture,
  PrefectureCodeIndex,
  PrefectureWithMunicipalities,
  RegionList,
  RegionLookup,
  RegionOption,
  RegionSearchResult,
  MatchType,
  SearchMunicipalitiesOptions,
} from "./types";

const dataset: RegionsDataset = data;
const { asOf } = dataset;

function publicSource({ publisher, dataset, url, license, processedBy, lastModified }: DataSource) {
  return Object.freeze({ publisher, dataset, url, license, processedBy, lastModified });
}

const prefectureSource = publicSource(dataset.sources.prefectures);
const municipalitySource = publicSource(dataset.sources.municipalities);
const prefectures = Object.freeze(dataset.prefectures.map((item) => Object.freeze(item)));
const prefecturesByCodeEntries: Partial<Record<string, Prefecture>> = Object.create(null);
for (const item of prefectures) {
  prefecturesByCodeEntries[item.code] = item;
}
// Keep code lookups free of inherited keys and show just the entries in Node.js logs.
Object.defineProperty(prefecturesByCodeEntries, Symbol.for("nodejs.util.inspect.custom"), {
  value: () => ({ ...prefecturesByCodeEntries }),
});
const prefectureCodeIndex = Object.freeze(prefecturesByCodeEntries);
const municipalitiesByCode = new Map(
  dataset.municipalities.map((item) => {
    const municipalityType = readMunicipalityType(item.municipalityType);
    const isTown = municipalityType === "town" || municipalityType === "village";
    return [item.code, Object.freeze({
      ...item,
      municipalityType,
      town: isTown ? item.city : null,
      townKana: isTown ? item.cityKana : null,
      townRomaji: isTown ? item.cityRomaji : null,
    })];
  }),
);

function readMunicipalityType(value: string): MunicipalityType {
  switch (value) {
    case "city":
    case "town":
    case "village":
    case "designated_city":
    case "designated_city_ward":
    case "special_ward":
      return value;
    default:
      throw new Error(`Unknown municipality type: ${value}`);
  }
}

const designatedCityCodes = new Set(
  dataset.municipalities
    .filter(({ municipalityType }) => municipalityType === "designated_city")
    .map(({ code }) => code),
);

const municipalitiesByPrefecture = new Map<string, MunicipalityOption[]>();
for (const item of municipalitiesByCode.values()) {
  const {
    prefectureCode, code, name, nameKana, nameRomaji, latitude, longitude, municipalityType,
    county, countyKana, countyRomaji, town, townKana, townRomaji,
  } = item;
  const items = municipalitiesByPrefecture.get(prefectureCode) ?? [];
  items.push(Object.freeze({
    code, name, nameKana, nameRomaji, latitude, longitude, municipalityType,
    county, countyKana, countyRomaji, town, townKana, townRomaji,
  }));
  municipalitiesByPrefecture.set(prefectureCode, items);
}
const municipalitiesWithoutDesignatedCities = new Map<string, readonly MunicipalityOption[]>();
for (const [prefectureCode, items] of municipalitiesByPrefecture) {
  Object.freeze(items);
  if (items.some(({ code }) => designatedCityCodes.has(code))) {
    municipalitiesWithoutDesignatedCities.set(
      prefectureCode,
      Object.freeze(items.filter(({ code }) => !designatedCityCodes.has(code))),
    );
  }
}
const emptyOptions: readonly MunicipalityOption[] = Object.freeze([]);

const searchTables = aliasTables(aliases as SearchAliases);
const prefectureEntries: readonly SearchEntry<Prefecture>[] = prefectures.map(
  (item) => prefectureEntry(item, item, searchTables.characters),
);
const municipalityEntries: readonly SearchEntry<Municipality>[] = dataset.municipalities.map(
  (record) => municipalityEntry(
    record, municipalitiesByCode.get(record.code)!, prefectureCodeIndex[record.prefectureCode]!, searchTables,
  ),
);

/** 都道府県の表示名、2桁コード、カタカナ読み、ローマ字表記の一覧を返す。 */
export function listPrefectures(): RegionList<Prefecture> {
  return { items: prefectures, source: prefectureSource, asOf };
}

/**
 * 全都道府県を2桁コードで引ける読み取り専用の辞書を返す。
 * 未登録のキーは undefined。コード順の表示には listPrefectures() を使う。
 */
export function prefecturesByCode(): PrefectureCodeIndex {
  return { byCode: prefectureCodeIndex, source: prefectureSource, asOf };
}

/**
 * 2桁の都道府県コードを指定して、市区町村・行政区の一覧を取得する。
 * コードが不正または未登録の場合、items は空配列。
 * options.excludeDesignatedCities が true の場合は政令指定都市本体を省き、行政区を残す。
 */
export function listMunicipalities(
  prefectureCode: string,
  options: ListMunicipalitiesOptions = {},
): RegionList<MunicipalityOption> {
  const { excludeDesignatedCities = false } = options;
  const filtered = excludeDesignatedCities
    ? municipalitiesWithoutDesignatedCities.get(prefectureCode)
    : undefined;
  return {
    items: filtered ?? municipalitiesByPrefecture.get(prefectureCode) ?? emptyOptions,
    source: municipalitySource,
    asOf,
  };
}

/**
 * 2桁のコードから都道府県と市区町村・行政区の一覧を取得する。
 * 除外オプションと出典は市区町村一覧に適用する。不正・未登録のコードには null を返す。
 */
export function getPrefectureWithMunicipalities(
  prefectureCode: string,
  options: ListMunicipalitiesOptions = {},
): PrefectureWithMunicipalities | null {
  const prefecture = getPrefecture(prefectureCode)?.item;
  if (!prefecture) return null;

  const { items, source, asOf } = listMunicipalities(prefectureCode, options);
  return { ...prefecture, municipalities: items, source, asOf };
}

/** 2桁コードで都道府県を取得する。不正または未登録のコードには null を返す。 */
export function getPrefecture(code: string): RegionLookup<Prefecture> | null {
  const item = typeof code === "string" ? prefectureCodeIndex[code] : undefined;
  return item ? { item, source: prefectureSource, asOf } : null;
}

/** 5桁コードで市区町村・行政区を取得する。不正または未登録のコードには null を返す。 */
export function getMunicipality(code: string): RegionLookup<Municipality> | null {
  const item = municipalitiesByCode.get(code);
  return item ? { item, source: municipalitySource, asOf } : null;
}

/**
 * 都道府県を名前・カタカナ読み・ローマ字で検索する。
 * 完全一致、前方一致、部分一致の順に並べ、同じ順位はコード順。
 * 空文字・空白だけ・文字列以外の検索語には空の items を返す。
 */
export function searchPrefectures(query: string): RegionSearchResult<Prefecture> {
  return { ...search(prefectureEntries, query, searchTables.characters), source: prefectureSource, asOf };
}

/**
 * 市区町村・行政区を名前・カタカナ読み・ローマ字で検索する。
 * 都道府県名付き（"岩手県紫波町"）や郡を省いた名前（"紫波町"）でも引ける。登録した表記揺れ
 * （"粕屋郡" など）は正式な表記の後に並ぶ。先頭の1件を採用してよいのは、items が空でなく、
 * topMatchType が "exact" で topMatchCount が1のとき。
 * options.limit が符号付き32ビットの整数でなければ TypeError、範囲外なら RangeError を投げる。
 */
export function searchMunicipalities(
  query: string,
  options: SearchMunicipalitiesOptions = {},
): RegionSearchResult<Municipality> {
  const { prefectureCode, excludeDesignatedCities = false } = options;
  const limit = checkLimit(options.limit);
  const entries = municipalityEntries.filter((entry) =>
    // null means no filter, as None does in Python and null in Java.
    (prefectureCode == null || entry.prefectureCode === prefectureCode)
    && !(excludeDesignatedCities && entry.designatedCity));
  return {
    ...search(entries, query, searchTables.characters, limit),
    source: municipalitySource,
    asOf,
  };
}
