import { listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

// Count each type. Designated cities are left out, so each place is counted once through its wards.
function countTypes(prefectureCode) {
  const counts = {};
  for (const m of listMunicipalities(prefectureCode, { excludeDesignatedCities: true }).items) {
    counts[m.municipalityType] = (counts[m.municipalityType] ?? 0) + 1;
  }
  return counts;
}

const nagano = countTypes("20");
console.log(Object.entries(nagano).map(([type, n]) => `${type}=${n}`).join(" "));

const villages = (p) => countTypes(p.code).village ?? 0;
const top = [...listPrefectures().items].sort((a, b) => villages(b) - villages(a)).slice(0, 3);
console.log(top.map((p) => `${p.name} ${villages(p)}`).join(", "));
