import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.DataSource;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;
import jp.kurashina.machiregions.MachiRegions.RegionList;

// Toyama (16). The names contain no commas or quotes, so the fields need no quoting.
RegionList<MunicipalityOption> result = MachiRegions.listMunicipalities("16");
System.out.println("code,name,nameKana,municipalityType,latitude,longitude");
for (MunicipalityOption m : result.items()) {
  System.out.println(String.join(",", m.code(), m.name(), m.nameKana(), m.municipalityType().value(),
      String.valueOf(m.latitude()), String.valueOf(m.longitude())));
}
// Keep the credit the data license asks for together with the data.
DataSource source = result.source();
System.out.println("# " + source.publisher() + " " + source.dataset() + ", processed by " + source.processedBy()
    + ", as of " + result.asOf());
