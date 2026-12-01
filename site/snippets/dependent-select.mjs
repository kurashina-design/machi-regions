import { listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

// Options for two selects: store the code, show the name.
const prefectures = listPrefectures().items.map((p) => ({ value: p.code, label: p.name }));
const municipalities = listMunicipalities("03").items.map((m) => ({ value: m.code, label: m.name }));

console.log(prefectures.length, prefectures[2].value, prefectures[2].label);
console.log(municipalities.length, municipalities[0].value, municipalities[0].label);
