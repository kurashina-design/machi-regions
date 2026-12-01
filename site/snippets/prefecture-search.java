import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Prefecture;

// The 都, 道, 府 and 県 suffixes can be left out.
for (String query : new String[] {"とうきょう", "大阪", "Hokkaido", "ｷｮｳﾄ"}) {
  Prefecture p = MachiRegions.searchPrefectures(query).items().get(0);
  System.out.println(query + " -> " + p.code() + " " + p.name() + " " + p.nameRomaji());
}
