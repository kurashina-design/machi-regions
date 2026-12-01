import { searchMunicipalities } from "@kurashina-design/machi-regions";

const all = searchMunicipalities("中央区", { limit: 3 });
console.log(all.totalMatches, all.items.map((m) => m.code).join(" "));

// Only Osaka (27).
const osaka = searchMunicipalities("中央区", { prefectureCode: "27" });
console.log(osaka.totalMatches, osaka.items[0].code, osaka.items[0].name);

// Count the wards of Sapporo without the city itself. A limit of 0 returns only the counts.
const counts = searchMunicipalities("札幌市", { excludeDesignatedCities: true, limit: 0 });
console.log(counts.totalMatches, counts.items.length);
