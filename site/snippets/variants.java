import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

String[] queries = {"しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"};
for (String query : queries) {
  RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities(query);
  Municipality m = result.items().get(0);
  System.out.println(query + " -> " + m.code() + " " + m.name() + " (" + result.topMatchType().value() + ")");
}
