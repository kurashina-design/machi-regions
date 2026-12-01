import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;
import jp.kurashina.machiregions.MachiRegions.Prefecture;

// Count each type. Designated cities are left out, so each place is counted once through its wards.
Function<String, Map<String, Integer>> countTypes = prefectureCode -> {
  Map<String, Integer> counts = new LinkedHashMap<>();
  for (MunicipalityOption m : MachiRegions.listMunicipalities(prefectureCode, true).items()) {
    counts.merge(m.municipalityType().value(), 1, Integer::sum);
  }
  return counts;
};

Map<String, Integer> nagano = countTypes.apply("20");
System.out.println(nagano.entrySet().stream()
    .map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining(" ")));

Function<Prefecture, Integer> villages = p -> countTypes.apply(p.code()).getOrDefault("village", 0);
List<Prefecture> top = MachiRegions.listPrefectures().items().stream()
    .sorted(Comparator.comparing(villages).reversed()).limit(3).collect(Collectors.toList());
System.out.println(top.stream().map(p -> p.name() + " " + villages.apply(p)).collect(Collectors.joining(", ")));
