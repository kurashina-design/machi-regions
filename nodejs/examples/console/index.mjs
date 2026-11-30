// @ts-check
import {
  getMunicipality,
  getPrefecture,
  getPrefectureWithMunicipalities,
  listPrefectures,
  prefecturesByCode,
} from "@kurashina-design/machi-regions";

//console.log(listPrefectures());
const prefectures = prefecturesByCode().byCode;
//console.log(prefectures);
console.log(getPrefectureWithMunicipalities('01'));
//console.log({...prefectures});

/*

console.log(getMunicipality("03201"));
const { byCode } = prefecturesByCode();
console.log(byCode["03"]); // { code: "03", name: "岩手県", nameRomaji: "Iwate" }
console.log(byCode["99"]); // undefined

 */
/*console.log(getPrefecture("03"));*/

