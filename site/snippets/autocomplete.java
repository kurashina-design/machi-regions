import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

// Suggestions for a search box, best match first.
MunicipalitySearchOptions options = MunicipalitySearchOptions.builder().limit(3).build();
RegionSearchResult<Municipality> result = MachiRegions.searchMunicipalities("ちゅうお", options);
for (Municipality m : result.items()) {
  System.out.println(m.code() + " " + m.name() + " " + m.nameRomaji());
}
System.out.println("and " + (result.totalMatches() - result.items().size()) + " more");
