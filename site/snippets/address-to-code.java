import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MatchType;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.Prefecture;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

Map<String, Prefecture> prefectures = MachiRegions.prefecturesByCode().byCode();
MunicipalitySearchOptions options = MunicipalitySearchOptions.builder().limit(5).build();

// Convert only a unique exact match. Everything else goes to a person.
for (String text : new String[] {"岩手県紫波町", "Sapporo-shi Chuo-ku", "府中市", "北海道"}) {
  RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities(text, options);
  if (result.topMatchType() == MatchType.EXACT && result.topMatchCount() == 1) {
    System.out.println(text + " -> " + result.items().get(0).code());
  } else if (result.totalMatches() == 0) {
    System.out.println(text + " -> not found");
  } else {
    List<String> candidates = new ArrayList<String>();
    for (Municipality m : result.items().subList(0, result.topMatchCount())) {
      candidates.add(prefectures.get(m.prefectureCode()).name() + m.name());
    }
    System.out.println(text + " -> check: " + String.join(" / ", candidates));
  }
}
