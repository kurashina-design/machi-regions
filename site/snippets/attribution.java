import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.DataSource;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;
import jp.kurashina.machiregions.MachiRegions.RegionList;

// Every response carries the source and the date the data is valid for.
RegionList<MunicipalityOption> result = MachiRegions.listMunicipalities("03");
DataSource source = result.source();
System.out.println("出典: " + source.publisher() + "「" + source.dataset() + "」（" + source.lastModified()
    + "更新）を " + source.processedBy() + " が machi-regions で加工");
System.out.println("as of " + result.asOf() + ", " + source.license() + ", " + source.url());
