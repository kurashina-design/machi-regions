import { searchPrefectures } from "@kurashina-design/machi-regions";

// The 都, 道, 府 and 県 suffixes can be left out.
for (const query of ["とうきょう", "大阪", "Hokkaido", "ｷｮｳﾄ"]) {
  const p = searchPrefectures(query).items[0];
  console.log(query, "->", p.code, p.name, p.nameRomaji);
}
