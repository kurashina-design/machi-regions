import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.Prefecture;
import jp.kurashina.machiregions.MachiRegions.RegionLookup;

RegionLookup<Municipality> found = MachiRegions.getMunicipality("01101"); // null when the code is unknown
if (found != null) {
  Municipality m = found.item();
  // The first two digits are the prefecture code.
  Prefecture prefecture = MachiRegions.getPrefecture(m.code().substring(0, 2)).item();
  System.out.println(m.code() + " " + prefecture.name() + " " + m.name() + " " + m.nameKana() + " " + m.nameRomaji());
  System.out.println(m.municipalityType().value() + " " + m.city() + " " + m.ward() + " " + m.latitude() + " " + m.longitude());
}
System.out.println(MachiRegions.getMunicipality("1101") != null ? "found" : "not found");
