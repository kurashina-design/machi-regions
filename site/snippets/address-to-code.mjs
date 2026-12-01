import { prefecturesByCode, searchMunicipalities } from "@kurashina-design/machi-regions";

const prefectures = prefecturesByCode().byCode;

// Convert only a unique exact match. Everything else goes to a person.
for (const text of ["岩手県紫波町", "Sapporo-shi Chuo-ku", "府中市", "北海道"]) {
  const result = searchMunicipalities(text, { limit: 5 });
  if (result.topMatchType === "exact" && result.topMatchCount === 1) {
    console.log(text, "->", result.items[0].code);
  } else if (result.totalMatches === 0) {
    console.log(text, "-> not found");
  } else {
    const candidates = result.items.slice(0, result.topMatchCount).map((m) => prefectures[m.prefectureCode].name + m.name);
    console.log(text, "-> check:", candidates.join(" / "));
  }
}
