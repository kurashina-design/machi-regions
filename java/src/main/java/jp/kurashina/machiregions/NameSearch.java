package jp.kurashina.machiregions;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Name search shared by searchPrefectures and searchMunicipalities.
 *
 * <p>The rules follow docs/name-search.md and must stay identical to the Node.js and
 * Python implementations. Keep each step in the same order as the design document.
 */
final class NameSearch {
    static final int EXACT = 0;
    static final int PREFIX = 1;
    static final int PARTIAL = 2;
    // Match stages, compared after the match type.
    static final int BASIC = 0;
    static final int VARIANT = 1;
    static final int ALIAS = 2;

    private NameSearch() {}

    /** data/search-aliases.json. */
    static final class Aliases {
        @JsonProperty
        List<MunicipalityAlias> municipalities = Collections.emptyList();
        @JsonProperty
        List<CountyAlias> counties = Collections.emptyList();
        @JsonProperty
        List<CharacterAlias> characters = Collections.emptyList();
    }

    static final class MunicipalityAlias {
        @JsonProperty
        String code;
        @JsonProperty
        List<String> names;
    }

    static final class CountyAlias {
        @JsonProperty
        String prefectureCode;
        @JsonProperty
        String county;
        @JsonProperty
        List<String> names;
    }

    static final class CharacterAlias {
        @JsonProperty
        String from;
        @JsonProperty
        String to;
    }

    /** Alias lookups built from {@link Aliases}. */
    static final class Tables {
        final Map<String, List<String>> municipalities = new HashMap<>();
        final Map<String, List<String>> counties = new HashMap<>();
        final Map<Integer, String> characters = new HashMap<>();

        Tables(Aliases aliases) {
            for (MunicipalityAlias alias : aliases.municipalities) {
                municipalities.put(alias.code, alias.names);
            }
            for (CountyAlias alias : aliases.counties) {
                counties.put(alias.prefectureCode + ":" + alias.county, alias.names);
            }
            for (CharacterAlias alias : aliases.characters) {
                characters.put(alias.from.codePointAt(0), alias.to);
            }
        }
    }

    /** Apply the steps shared by every key: NFKC, whitespace removal, hiragana to katakana. */
    static String baseForm(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFKC);
        StringBuilder result = new StringBuilder(normalized.length());
        for (int index = 0; index < normalized.length(); ) {
            int point = normalized.codePointAt(index);
            index += Character.charCount(point);
            if (isWhitespace(point)) {
                continue;
            }
            result.appendCodePoint(point >= 0x3041 && point <= 0x3096 ? point + 0x60 : point);
        }
        return result.toString();
    }

    // Fixed instead of String.trim() or Character.isWhitespace(), which differ from Node.js and Python.
    private static boolean isWhitespace(int point) {
        return (point >= 0x09 && point <= 0x0D) || point == 0x20 || point == 0x85 || point == 0xA0
                || point == 0x3000;
    }

    /** Apply the steps used only for name keys to a base form, one character at a time. */
    static String nameForm(String text, Map<Integer, String> characters) {
        StringBuilder result = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); ) {
            int point = text.codePointAt(index);
            index += Character.charCount(point);
            if (point == 'ヶ' || point == 'ヵ') {
                point = 'ケ';
            } else if (point == '之') {
                point = 'ノ';
            }
            String replacement = characters.get(point);
            if (replacement == null) {
                result.appendCodePoint(point);
            } else {
                result.append(replacement);
            }
        }
        return result.toString();
    }

    /** Apply the steps used only for romaji keys to a base form. */
    static String romajiForm(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFKD);
        StringBuilder result = new StringBuilder(decomposed.length());
        for (int index = 0; index < decomposed.length(); ) {
            int point = decomposed.codePointAt(index);
            index += Character.charCount(point);
            if ((point >= 0x0300 && point <= 0x036F) || point == '-') {
                continue;
            }
            result.appendCodePoint(point >= 'A' && point <= 'Z' ? point + 0x20 : point);
        }
        return result.toString();
    }

    private static final class NameKey {
        final String basic;
        final String variant;
        final boolean official;
        // Normalized prefecture name for keys that start with it, otherwise null.
        final String prefixBasic;
        final String prefixVariant;

        NameKey(String text, boolean official, Map<Integer, String> characters, String prefecture) {
            this.basic = baseForm(text);
            this.variant = nameForm(basic, characters);
            this.official = official;
            this.prefixBasic = prefecture == null ? null : baseForm(prefecture);
            this.prefixVariant = prefixBasic == null ? null : nameForm(prefixBasic, characters);
        }
    }

    /** A search target with its keys and the item returned when it matches. */
    static final class Entry<T> {
        final String code;
        final T item;
        final List<NameKey> names;
        final List<String> kana;
        final List<String> romaji;
        final boolean designatedCity;
        final String prefectureCode;
        // Kana and romaji keys that start with the prefecture, each paired with that prefix.
        final List<PrefixedKey> prefixedKana;
        final List<PrefixedKey> prefixedRomaji;

        private Entry(String code, T item, List<NameKey> names, List<String> kana, List<String> romaji,
                boolean designatedCity, String prefectureCode,
                List<PrefixedKey> prefixedKana, List<PrefixedKey> prefixedRomaji) {
            this.code = code;
            this.item = item;
            this.names = names;
            this.kana = kana;
            this.romaji = romaji;
            this.designatedCity = designatedCity;
            this.prefectureCode = prefectureCode;
            this.prefixedKana = prefixedKana;
            this.prefixedRomaji = prefixedRomaji;
        }
    }

    static final class PrefixedKey {
        final String key;
        final String prefix;

        PrefixedKey(String key, String prefix) {
            this.key = key;
            this.prefix = prefix;
        }
    }

    private static List<PrefixedKey> prefixed(String prefix, List<String> keys) {
        List<PrefixedKey> result = new ArrayList<>();
        for (String key : keys) {
            result.add(new PrefixedKey(prefix + key, prefix));
        }
        return result;
    }

    private static List<String> unique(List<String> values) {
        Set<String> result = new LinkedHashSet<>();
        for (String value : values) {
            if (!value.isEmpty()) {
                result.add(value);
            }
        }
        return new ArrayList<>(result);
    }

    static Entry<MachiRegions.Prefecture> prefectureEntry(MachiRegions.Prefecture item, Tables tables) {
        List<NameKey> names = Collections.singletonList(new NameKey(item.name(), true, tables.characters, null));
        return new Entry<>(item.code(), item, names,
                unique(Collections.singletonList(baseForm(item.nameKana()))),
                unique(Collections.singletonList(romajiForm(baseForm(item.nameRomaji())))),
                false, null, Collections.<PrefixedKey>emptyList(), Collections.<PrefixedKey>emptyList());
    }

    /** Romaji suffix of a prefecture, chosen by the last character of its name. 北海道 has none. */
    private static String prefectureSuffix(String name) {
        switch (name.substring(name.length() - 1)) {
            case "県":
                return "ken";
            case "都":
                return "to";
            case "府":
                return "fu";
            default:
                return "";
        }
    }

    /** Normalized kana prefix of a prefecture, such as イワテケン. */
    static String kanaPrefix(MachiRegions.Prefecture prefecture) {
        return baseForm(prefecture.nameKana());
    }

    /** Normalized romaji prefix of a prefecture, such as iwateken. */
    static String romajiPrefix(MachiRegions.Prefecture prefecture) {
        return romajiForm(baseForm(prefecture.nameRomaji() + prefectureSuffix(prefecture.name())));
    }

    private static final class NameText {
        final String text;
        final boolean official;

        NameText(String text, boolean official) {
            this.text = text;
            this.official = official;
        }
    }

    /** Return the name keys before normalization, each with whether it is the official name. */
    private static List<NameText> municipalityNameTexts(MachiRegions.Municipality record, Tables tables) {
        String county = record.county() == null ? "" : record.county();
        List<NameText> bases = new ArrayList<>();
        bases.add(new NameText(record.name().substring(county.length()), true));
        for (String name : tables.municipalities.getOrDefault(record.code(), Collections.<String>emptyList())) {
            bases.add(new NameText(name, false));
        }
        List<NameText> texts = new ArrayList<>();
        if (!county.isEmpty()) {
            List<NameText> counties = new ArrayList<>();
            counties.add(new NameText(county, true));
            for (String name : tables.counties.getOrDefault(
                    record.prefectureCode() + ":" + county, Collections.<String>emptyList())) {
                counties.add(new NameText(name, false));
            }
            for (NameText countyText : counties) {
                for (NameText base : bases) {
                    texts.add(new NameText(countyText.text + base.text, countyText.official && base.official));
                }
            }
        }
        texts.addAll(bases);
        if (record.ward() != null) {
            texts.add(new NameText(record.ward(), true));
        }
        return texts;
    }

    static Entry<MachiRegions.Municipality> municipalityEntry(
            MachiRegions.Municipality record, MachiRegions.Prefecture prefecture, Tables tables) {
        String prefectureName = prefecture.name();
        List<NameKey> names = new ArrayList<>();
        for (NameText text : municipalityNameTexts(record, tables)) {
            names.add(new NameKey(text.text, text.official, tables.characters, null));
            names.add(new NameKey(prefectureName + text.text, text.official, tables.characters, prefectureName));
        }
        List<String> kana = new ArrayList<>();
        List<String> romaji = new ArrayList<>();
        kana.add(record.nameKana());
        romaji.add(record.nameRomaji());
        if (record.county() != null) {
            kana.add(record.nameKana().substring(record.countyKana().length()));
            romaji.add(record.nameRomaji().substring(record.countyRomaji().length()));
        }
        if (record.ward() != null) {
            kana.add(record.wardKana());
            romaji.add(record.wardRomaji());
        }
        List<String> kanaKeys = new ArrayList<>();
        for (String text : kana) {
            kanaKeys.add(baseForm(text));
        }
        List<String> romajiKeys = new ArrayList<>();
        for (String text : romaji) {
            romajiKeys.add(romajiForm(baseForm(text)));
        }
        List<String> uniqueKana = unique(kanaKeys);
        List<String> uniqueRomaji = unique(romajiKeys);
        return new Entry<>(record.code(), record, names, uniqueKana, uniqueRomaji,
                record.municipalityType() == MachiRegions.MunicipalityType.DESIGNATED_CITY,
                record.prefectureCode(),
                prefixed(kanaPrefix(prefecture), uniqueKana), prefixed(romajiPrefix(prefecture), uniqueRomaji));
    }

    private static int match(String query, String key, boolean allowPartial) {
        if (query.equals(key)) {
            return EXACT;
        }
        if (key.startsWith(query)) {
            return PREFIX;
        }
        if (allowPartial && key.contains(query)) {
            return PARTIAL;
        }
        return -1;
    }

    private static int matchName(String query, String key, String prefix) {
        if (query.isEmpty()) {
            return -1;
        }
        if (prefix == null) {
            return match(query, key, true);
        }
        // Prefecture-prefixed keys apply only when the query continues past the prefecture name.
        if (query.length() > prefix.length() && query.startsWith(prefix)) {
            return match(query, key, false);
        }
        return -1;
    }

    /** Best match type and stage of an entry, encoded as type * 3 + stage, or -1 for no match. */
    private static int rank(Entry<?> entry, String basic, String variant, String romaji) {
        int best = -1;
        for (NameKey key : entry.names) {
            if (key.official) {
                best = better(best, matchName(basic, key.basic, key.prefixBasic), BASIC);
                best = better(best, matchName(variant, key.variant, key.prefixVariant), VARIANT);
            } else {
                best = better(best, matchName(variant, key.variant, key.prefixVariant), ALIAS);
            }
        }
        if (!basic.isEmpty()) {
            for (String key : entry.kana) {
                best = better(best, match(basic, key, true), BASIC);
            }
        }
        if (!romaji.isEmpty()) {
            for (String key : entry.romaji) {
                best = better(best, match(romaji, key, true), BASIC);
            }
        }
        for (PrefixedKey key : entry.prefixedKana) {
            best = better(best, matchName(basic, key.key, key.prefix), BASIC);
        }
        for (PrefixedKey key : entry.prefixedRomaji) {
            best = better(best, matchName(romaji, key.key, key.prefix), BASIC);
        }
        return best;
    }

    private static int better(int best, int type, int stage) {
        if (type < 0) {
            return best;
        }
        int candidate = type * 3 + stage;
        return best < 0 || candidate < best ? candidate : best;
    }

    private static final class Ranked<T> {
        final int rank;
        final String code;
        final T item;

        Ranked(int rank, String code, T item) {
            this.rank = rank;
            this.code = code;
            this.item = item;
        }
    }

    /** Matched items in rank order with the counts described in the design document. */
    static <T> MachiRegions.RegionSearchResult<T> search(
            List<Entry<T>> entries, String query, Tables tables, Integer limit,
            MachiRegions.DataSource source, String asOf) {
        List<Ranked<T>> ranked = new ArrayList<>();
        if (query != null) {
            String basic = baseForm(query);
            String variant = nameForm(basic, tables.characters);
            String romaji = romajiForm(basic);
            for (Entry<T> entry : entries) {
                int found = rank(entry, basic, variant, romaji);
                if (found >= 0) {
                    ranked.add(new Ranked<>(found, entry.code, entry.item));
                }
            }
        }
        Collections.sort(ranked, (a, b) -> a.rank != b.rank ? Integer.compare(a.rank, b.rank) : a.code.compareTo(b.code));
        int count = limit == null ? ranked.size() : Math.min(ranked.size(), Math.max(limit, 0));
        List<T> items = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            items.add(ranked.get(index).item);
        }
        MachiRegions.MatchType topType = null;
        int topCount = 0;
        if (!ranked.isEmpty()) {
            int top = ranked.get(0).rank;
            topType = MachiRegions.MatchType.values()[top / 3];
            for (Ranked<T> value : ranked) {
                if (value.rank == top) {
                    topCount++;
                }
            }
        }
        return new MachiRegions.RegionSearchResult<>(items, ranked.size(), topType, topCount, source, asOf);
    }
}
