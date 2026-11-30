import jp.kurashina.machiregions.MachiRegions;

public class JavaPackageSmoke {
    public static void main(String[] args) {
        MachiRegions.PrefectureWithMunicipalities hokkaido =
                MachiRegions.getPrefectureWithMunicipalities("01", true);
        if (hokkaido == null || !"北海道".equals(hokkaido.name())
                || hokkaido.municipalities().isEmpty()
                || !"01101".equals(hokkaido.municipalities().get(0).code())) {
            throw new AssertionError("The packaged JAR did not return Hokkaido and its expected first ward");
        }
        MachiRegions.RegionLookup<MachiRegions.Municipality> result = MachiRegions.getMunicipality("01667");
        if (result == null || result.item().municipalityType() != MachiRegions.MunicipalityType.VILLAGE) {
            throw new AssertionError("The packaged JAR did not expose the expected municipality type");
        }
        MachiRegions.RegionSearchResult<MachiRegions.Municipality> found = MachiRegions.searchMunicipalities(
                "福岡県粕屋郡粕屋町", MachiRegions.MunicipalitySearchOptions.builder().limit(1).build());
        if (found.items().isEmpty() || !"40349".equals(found.items().get(0).code())
                || found.topMatchType() != MachiRegions.MatchType.EXACT || found.topMatchCount() != 1) {
            throw new AssertionError("The packaged JAR did not find the municipality through its county alias");
        }
        System.out.println("Packaged JAR API verified.");
    }
}
