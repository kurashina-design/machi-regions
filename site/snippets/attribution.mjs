import { listMunicipalities } from "@kurashina-design/machi-regions";

// Every response carries the source and the date the data is valid for.
const { source, asOf } = listMunicipalities("03");
console.log(`出典: ${source.publisher}「${source.dataset}」（${source.lastModified}更新）を ${source.processedBy} が machi-regions で加工`);
console.log(`as of ${asOf}, ${source.license}, ${source.url}`);
