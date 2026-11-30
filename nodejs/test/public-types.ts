import { getMunicipality, listMunicipalities, prefecturesByCode, searchMunicipalities } from "@kurashina-design/machi-regions";
import type { MatchType, MunicipalityType, RegionSearchResult, Municipality } from "@kurashina-design/machi-regions";

const result = getMunicipality("01667");
if (result !== null) {
  const kind: MunicipalityType = result.item.municipalityType;
  const town: string | null = result.item.town;
  // @ts-expect-error MunicipalityType accepts only the six documented values.
  const invalid: MunicipalityType = "ordinary_municipality";
  // @ts-expect-error Entries are read-only.
  result.item.town = "変更";
}

const prefecture = prefecturesByCode().byCode["03"];
const name: string | undefined = prefecture?.name;
const kinds: MunicipalityType[] = listMunicipalities("01").items.map(item => item.municipalityType);

const found: RegionSearchResult<Municipality> = searchMunicipalities("紫波町", { prefectureCode: "03", limit: 5 });
const matchType: MatchType | null = found.topMatchType;
const prefectureCode: string = found.items[0].prefectureCode;
// @ts-expect-error limit is a number.
searchMunicipalities("紫波町", { limit: "5" });
