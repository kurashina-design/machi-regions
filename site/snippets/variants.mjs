import { searchMunicipalities } from "@kurashina-design/machi-regions";

const queries = ["しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"];
for (const query of queries) {
  const result = searchMunicipalities(query);
  const m = result.items[0];
  console.log(`${query} -> ${m.code} ${m.name} (${result.topMatchType})`);
}
