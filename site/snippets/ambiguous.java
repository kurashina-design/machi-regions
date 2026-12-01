import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MatchType;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities("伊達市");
// Use the first item only when it is the one exact match.
boolean unique = !result.items().isEmpty() && result.topMatchType() == MatchType.EXACT && result.topMatchCount() == 1;
System.out.println(unique ? result.items().get(0).code() : "ask the user");
for (Municipality m : result.items().subList(0, result.topMatchCount())) {
  System.out.println(m.code() + " " + m.prefectureCode() + " " + m.name());
}

// Narrow the search to Fukushima (07).
MunicipalitySearchOptions fukushima = MunicipalitySearchOptions.builder().prefectureCode("07").build();
RegionSearchResult<Municipality> narrowed = MachiRegions.searchMunicipalities("伊達市", fukushima);
System.out.println(narrowed.topMatchType() == MatchType.EXACT && narrowed.topMatchCount() == 1
    ? narrowed.items().get(0).code() : null);
