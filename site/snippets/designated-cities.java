import java.util.Arrays;
import java.util.List;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;

List<MunicipalityOption> all = MachiRegions.listMunicipalities("01").items();
// Leave out designated cities such as 札幌市 and keep their wards.
List<MunicipalityOption> wards = MachiRegions.listMunicipalities("01", true).items();

System.out.println(all.size() + " " + wards.size());
for (MunicipalityOption m : Arrays.asList(all.get(0), wards.get(0))) {
  System.out.println(m.code() + " " + m.name() + " " + m.municipalityType().value());
}
