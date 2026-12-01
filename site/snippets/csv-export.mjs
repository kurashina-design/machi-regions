import { listMunicipalities } from "@kurashina-design/machi-regions";

// Toyama (16). The names contain no commas or quotes, so the fields need no quoting.
const { items, source, asOf } = listMunicipalities("16");
const columns = ["code", "name", "nameKana", "municipalityType", "latitude", "longitude"];
console.log(columns.join(","));
for (const m of items) console.log(columns.map((column) => m[column]).join(","));
// Keep the credit the data license asks for together with the data.
console.log(`# ${source.publisher} ${source.dataset}, processed by ${source.processedBy}, as of ${asOf}`);
