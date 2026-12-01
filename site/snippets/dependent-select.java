import java.util.List;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;
import jp.kurashina.machiregions.MachiRegions.Prefecture;

// Options for two selects: store the code, show the name.
List<Prefecture> prefectures = MachiRegions.listPrefectures().items();
List<MunicipalityOption> municipalities = MachiRegions.listMunicipalities("03").items();

System.out.println(prefectures.size() + " " + prefectures.get(2).code() + " " + prefectures.get(2).name());
System.out.println(municipalities.size() + " " + municipalities.get(0).code() + " " + municipalities.get(0).name());
