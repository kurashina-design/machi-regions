import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.MunicipalitySearchOptions;
import jp.kurashina.machiregions.MachiRegions.RegionSearchResult;

RegionSearchResult<Municipality> all = MachiRegions.searchMunicipalities("中央区",
    MunicipalitySearchOptions.builder().limit(3).build());
StringBuilder codes = new StringBuilder();
for (Municipality m : all.items()) codes.append(codes.length() > 0 ? " " : "").append(m.code());
System.out.println(all.totalMatches() + " " + codes);

// Only Osaka (27).
RegionSearchResult<Municipality> osaka = MachiRegions.searchMunicipalities("中央区",
    MunicipalitySearchOptions.builder().prefectureCode("27").build());
System.out.println(osaka.totalMatches() + " " + osaka.items().get(0).code() + " " + osaka.items().get(0).name());

// Count the wards of Sapporo without the city itself. A limit of 0 returns only the counts.
RegionSearchResult<Municipality> counts = MachiRegions.searchMunicipalities("札幌市",
    MunicipalitySearchOptions.builder().excludeDesignatedCities(true).limit(0).build());
System.out.println(counts.totalMatches() + " " + counts.items().size());
