package jp.kurashina.machiregions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MachiRegionsTest {
    private final ObjectMapper json = new ObjectMapper();

    @TestFactory
    List<DynamicTest> sharedApiCases() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        try (InputStream input = getClass().getResourceAsStream("/api-cases.json")) {
            assertNotNull(input);
            for (JsonNode testCase : json.readTree(input)) {
                String name = testCase.get("function").asText();
                JsonNode argument = testCase.path("args").path(0);
                String code = argument.isTextual() ? argument.asText() : null;
                JsonNode options = testCase.path("options");
                tests.add(DynamicTest.dynamicTest(name + " " + code + " " + options, () -> {
                    JsonNode result = json.valueToTree(call(name, code, options));
                    for (JsonNode check : testCase.get("checks")) {
                        JsonNode value = result;
                        for (JsonNode key : check.get("path")) {
                            value = key.isIntegralNumber() ? value.path(key.asInt()) : value.path(key.asText());
                        }
                        if (check.path("missing").asBoolean()) {
                            assertTrue(value.isMissingNode(), check.get("path").toString());
                        } else if (check.has("codes")) {
                            List<JsonNode> codes = new ArrayList<>();
                            value.forEach(item -> codes.add(item.get("code")));
                            assertEquals(json.valueToTree(check.get("codes")), json.valueToTree(codes),
                                    check.get("path").toString());
                        } else {
                            assertEquals(check.get("equals"), value, check.get("path").toString());
                        }
                    }
                }));
            }
        }
        return tests;
    }

    private Object call(String name, String code, JsonNode options) {
        boolean exclude = options.path("excludeDesignatedCities").asBoolean();
        switch (name) {
            case "listPrefectures":
                return MachiRegions.listPrefectures();
            case "prefecturesByCode":
                return MachiRegions.prefecturesByCode();
            case "getPrefecture":
                return MachiRegions.getPrefecture(code);
            case "getMunicipality":
                return MachiRegions.getMunicipality(code);
            case "listMunicipalities":
                return options.isMissingNode()
                        ? MachiRegions.listMunicipalities(code) : MachiRegions.listMunicipalities(code, exclude);
            case "getPrefectureWithMunicipalities":
                return options.isMissingNode()
                        ? MachiRegions.getPrefectureWithMunicipalities(code)
                        : MachiRegions.getPrefectureWithMunicipalities(code, exclude);
            case "searchPrefectures":
                return MachiRegions.searchPrefectures(code);
            case "searchMunicipalities":
                if (options.isMissingNode()) {
                    return MachiRegions.searchMunicipalities(code);
                }
                MachiRegions.MunicipalitySearchOptions.Builder builder = MachiRegions.MunicipalitySearchOptions.builder()
                        .prefectureCode(options.path("prefectureCode").asText(null))
                        .excludeDesignatedCities(exclude);
                if (options.has("limit")) {
                    builder.limit(options.get("limit").asInt());
                }
                return MachiRegions.searchMunicipalities(code, builder.build());
            default:
                throw new IllegalArgumentException("Unknown API function: " + name);
        }
    }

    @Test
    void valueTypesHaveNoPublicConstructors() {
        // Values come only from MachiRegions, so no caller can build one that breaks its documented
        // invariants (for example a municipality without municipalityType). Adding a public way to
        // build them later is a minor release; removing one would be a major release.
        Class<?>[] types = {
            MachiRegions.Prefecture.class,
            MachiRegions.MunicipalityOption.class,
            MachiRegions.Municipality.class,
            MachiRegions.DataSource.class,
            MachiRegions.RegionList.class,
            MachiRegions.RegionSearchResult.class,
            MachiRegions.RegionLookup.class,
            MachiRegions.PrefectureCodeIndex.class,
            MachiRegions.PrefectureWithMunicipalities.class,
        };
        for (Class<?> type : types) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                assertTrue(!Modifier.isPublic(constructor.getModifiers()) && !Modifier.isProtected(constructor.getModifiers()),
                        constructor.toString());
            }
        }
    }

    @Test
    void publishedCollectionsAreReadOnly() {
        assertThrows(UnsupportedOperationException.class, () -> MachiRegions.prefecturesByCode().byCode().clear());
        assertThrows(UnsupportedOperationException.class, () -> MachiRegions.listPrefectures().items().clear());
        assertThrows(UnsupportedOperationException.class, () -> MachiRegions.listMunicipalities("01").items().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> MachiRegions.getPrefectureWithMunicipalities("01").municipalities().clear());
    }

    @Test
    void searchItemsAreTheLookupItemsAndReadOnly() {
        MachiRegions.RegionSearchResult<MachiRegions.Municipality> result = MachiRegions.searchMunicipalities("盛岡市");
        assertTrue(result.items().get(0) == MachiRegions.getMunicipality("03201").item());
        assertThrows(UnsupportedOperationException.class, () -> result.items().clear());
    }

    @Test
    void searchTreatsNullQueryAndOptionsAsEmpty() {
        assertTrue(MachiRegions.searchMunicipalities(null).items().isEmpty());
        assertEquals(0, MachiRegions.searchPrefectures(null).totalMatches());
        assertEquals(2, MachiRegions.searchMunicipalities("伊達市", null).totalMatches());
    }

    @Test
    void searchLimitCanBeRemovedAgain() {
        MachiRegions.MunicipalitySearchOptions options =
                MachiRegions.MunicipalitySearchOptions.builder().limit(1).noLimit().build();
        assertEquals(2, MachiRegions.searchMunicipalities("伊達市", options).items().size());
    }

    @Test
    void nullCodesAreTreatedAsUnknown() {
        assertTrue(MachiRegions.listMunicipalities(null).items().isEmpty());
        assertNull(MachiRegions.getPrefecture(null));
        assertNull(MachiRegions.getMunicipality(null));
        assertNull(MachiRegions.getPrefectureWithMunicipalities(null));
    }
}
