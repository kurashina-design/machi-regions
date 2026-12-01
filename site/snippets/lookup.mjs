import { getMunicipality, getPrefecture } from "@kurashina-design/machi-regions";

const found = getMunicipality("01101"); // null when the code is unknown
if (found) {
  const m = found.item;
  // The first two digits are the prefecture code.
  const prefecture = getPrefecture(m.code.slice(0, 2)).item;
  console.log(m.code, prefecture.name, m.name, m.nameKana, m.nameRomaji);
  console.log(m.municipalityType, m.city, m.ward, m.latitude, m.longitude);
}
console.log(getMunicipality("1101") ? "found" : "not found");
