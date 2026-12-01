import { listMunicipalities } from "@kurashina-design/machi-regions";

const all = listMunicipalities("01").items;
// Leave out designated cities such as 札幌市 and keep their wards.
const wards = listMunicipalities("01", { excludeDesignatedCities: true }).items;

console.log(all.length, wards.length);
for (const m of [all[0], wards[0]]) console.log(m.code, m.name, m.municipalityType);
