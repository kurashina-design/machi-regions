import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import jp.kurashina.machiregions.MachiRegions;
import jp.kurashina.machiregions.MachiRegions.MunicipalityOption;

List<MunicipalityOption> points = MachiRegions.listPrefectures().items().stream()
    .flatMap(p -> MachiRegions.listMunicipalities(p.code(), true).items().stream())
    .filter(m -> m.latitude() != null && m.longitude() != null)
    .collect(Collectors.toList());

// A simple equirectangular projection is enough for an overview.
List<String> circles = points.stream().map(m -> String.format(Locale.ROOT,
    "<circle cx=\"%.1f\" cy=\"%.1f\" r=\"1.5\"><title>%s</title></circle>",
    (m.longitude() - 122) * 20, (46 - m.latitude()) * 24, m.name())).collect(Collectors.toList());
String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 520 560\">" + String.join("", circles) + "</svg>";

System.out.println(points.size());
System.out.println(circles.get(0));
