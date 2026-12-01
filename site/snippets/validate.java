import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.Municipality;
import jp.kurashina.machiregions.MachiRegions.RegionLookup;

// Codes as they might come from a spreadsheet or an old database.
for (String code : new String[] {"03201", "3201", "２２１００", "13100", "12345"}) {
  String status;
  if (!code.matches("[0-9]{5}")) {
    status = "format: five ASCII digits expected";
  } else {
    RegionLookup<Municipality> found = MachiRegions.getMunicipality(code);
    status = found != null ? "ok: " + found.item().name() : "unknown: not a current municipality";
  }
  System.out.println(code + " " + status);
}
