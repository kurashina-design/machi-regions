package jp.kurashina.machiregions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

/** Offline access to the bundled prefecture and municipality data. */
public final class MachiRegions {
    private static final Index INDEX = loadIndex();

    private MachiRegions() {}

    /** Returns prefectures in code order. */
    public static RegionList<Prefecture> listPrefectures() {
        return INDEX.prefectures;
    }

    /** Returns a read-only code map with unspecified iteration order. */
    public static PrefectureCodeIndex prefecturesByCode() {
        return INDEX.prefectureCodes;
    }

    /** Returns municipality options in code order, including designated cities. */
    public static RegionList<MunicipalityOption> listMunicipalities(String prefectureCode) {
        return listMunicipalities(prefectureCode, false);
    }

    /**
     * Lists municipality options in code order.
     *
     * @param prefectureCode two-digit prefecture code, including any leading zero
     * @param excludeDesignatedCities whether to omit designated cities and keep their wards
     * @return a list with source and reference date, empty for an unknown or invalid code
     */
    public static RegionList<MunicipalityOption> listMunicipalities(
            String prefectureCode, boolean excludeDesignatedCities) {
        Map<String, List<MunicipalityOption>> lists = excludeDesignatedCities ? INDEX.withoutDesignatedCities : INDEX.municipalityLists;
        List<MunicipalityOption> items = prefectureCode == null ? Collections.emptyList()
                : lists.getOrDefault(prefectureCode, Collections.emptyList());
        return new RegionList<>(items, INDEX.municipalitySource, INDEX.asOf);
    }

    /**
     * Searches prefectures by name, kana, or romaji and returns matches in rank order.
     *
     * <p>Matches are ranked exact, prefix, then partial; ties are in code order. A null, empty, or
     * blank query returns no items.
     */
    public static RegionSearchResult<Prefecture> searchPrefectures(String query) {
        return NameSearch.search(INDEX.prefectureEntries, query, INDEX.searchTables, null,
                INDEX.prefectures.source(), INDEX.asOf);
    }

    /** Searches municipalities and wards without options. */
    public static RegionSearchResult<Municipality> searchMunicipalities(String query) {
        return searchMunicipalities(query, MunicipalitySearchOptions.builder().build());
    }

    /**
     * Searches municipalities and wards by name, kana, or romaji and returns matches in rank order.
     *
     * <p>Names may include the prefecture (岩手県紫波町) and may omit the county (紫波町).
     * Registered spelling variants such as 粕屋郡 for 糟屋郡 also match, ranked after the official
     * spelling. Use the first item only when the items are not empty, the top match type is
     * {@link MatchType#EXACT}, and the top match count is one.
     *
     * @param query name, kana, or romaji; null, empty, or blank returns no items
     * @param options prefecture filter, designated city exclusion, and item limit; null means none
     * @return matches with counts taken after filtering and before the limit
     */
    public static RegionSearchResult<Municipality> searchMunicipalities(
            String query, MunicipalitySearchOptions options) {
        MunicipalitySearchOptions checked = options == null ? MunicipalitySearchOptions.builder().build() : options;
        List<NameSearch.Entry<Municipality>> entries = new ArrayList<>();
        for (NameSearch.Entry<Municipality> entry : INDEX.municipalityEntries) {
            if ((checked.prefectureCode() == null || checked.prefectureCode().equals(entry.prefectureCode))
                    && !(checked.excludeDesignatedCities() && entry.designatedCity)) {
                entries.add(entry);
            }
        }
        return NameSearch.search(entries, query, INDEX.searchTables, checked.limit(),
                INDEX.municipalitySource, INDEX.asOf);
    }

    /** Returns a prefecture by its two-digit code, or null. */
    public static RegionLookup<Prefecture> getPrefecture(String code) {
        Prefecture item = code == null ? null : INDEX.prefectureCodes.byCode().get(code);
        return item == null ? null : new RegionLookup<>(item, INDEX.prefectures.source(), INDEX.asOf);
    }

    /** Returns a municipality or ward by its five-digit code, or null. */
    public static RegionLookup<Municipality> getMunicipality(String code) {
        Municipality item = code == null ? null : INDEX.municipalitiesByCode.get(code);
        return item == null ? null : new RegionLookup<>(item, INDEX.municipalitySource, INDEX.asOf);
    }

    /** Returns a prefecture and its municipality options, including designated cities. */
    public static PrefectureWithMunicipalities getPrefectureWithMunicipalities(String code) {
        return getPrefectureWithMunicipalities(code, false);
    }

    /**
     * Looks up a prefecture and lists its municipality options.
     *
     * @param code two-digit prefecture code, including any leading zero
     * @param excludeDesignatedCities whether to omit designated cities and keep their wards
     * @return the prefecture with the municipality list's source and reference date,
     *         or {@code null} for an unknown or invalid code
     */
    public static PrefectureWithMunicipalities getPrefectureWithMunicipalities(
            String code, boolean excludeDesignatedCities) {
        RegionLookup<Prefecture> prefecture = getPrefecture(code);
        if (prefecture == null) {
            return null;
        }
        Prefecture item = prefecture.item();
        RegionList<MunicipalityOption> municipalities = listMunicipalities(code, excludeDesignatedCities);
        return new PrefectureWithMunicipalities(
                item.code(), item.name(), item.nameKana(), item.nameRomaji(),
                municipalities.items(), municipalities.source(), municipalities.asOf(),
                item.latitude(), item.longitude());
    }

    /** Prefecture names, two-digit code, and optional ABR representative coordinates. */
    public static final class Prefecture {
        private final String code;
        private final String name;
        private final String nameKana;
        private final String nameRomaji;
        private final Double latitude;
        private final Double longitude;

        public Prefecture(
                String code,
                String name,
                String nameKana,
                String nameRomaji) {
            this(code, name, nameKana, nameRomaji, null, null);
        }

        @JsonCreator
        public Prefecture(
                @JsonProperty("code") String code,
                @JsonProperty("name") String name,
                @JsonProperty("nameKana") String nameKana,
                @JsonProperty("nameRomaji") String nameRomaji,
                @JsonProperty("latitude") Double latitude,
                @JsonProperty("longitude") Double longitude) {
            this.code = code;
            this.name = name;
            this.nameKana = nameKana;
            this.nameRomaji = nameRomaji;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        @JsonProperty("code")
        public String code() {
            return code;
        }

        @JsonProperty("name")
        public String name() {
            return name;
        }

        @JsonProperty("nameKana")
        public String nameKana() {
            return nameKana;
        }

        @JsonProperty("nameRomaji")
        public String nameRomaji() {
            return nameRomaji;
        }

        @JsonProperty("latitude")
        public Double latitude() {
            return latitude;
        }

        @JsonProperty("longitude")
        public Double longitude() {
            return longitude;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Prefecture)) {
                return false;
            }
            Prefecture value = (Prefecture) other;
            return Objects.equals(code, value.code)
                && Objects.equals(name, value.name)
                && Objects.equals(nameKana, value.nameKana)
                && Objects.equals(nameRomaji, value.nameRomaji)
                && Objects.equals(latitude, value.latitude)
                && Objects.equals(longitude, value.longitude);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code, name, nameKana, nameRomaji, latitude, longitude);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "Prefecture[", "]")
                    .add("code=" + code)
                    .add("name=" + name)
                    .add("nameKana=" + nameKana)
                    .add("nameRomaji=" + nameRomaji)
                    .add("latitude=" + latitude)
                    .add("longitude=" + longitude)
                    .toString();
        }
    }

    /** Municipality classification. JSON uses the lowercase underscore-separated value. */
    public enum MunicipalityType {
        CITY, TOWN, VILLAGE, DESIGNATED_CITY, DESIGNATED_CITY_WARD, SPECIAL_WARD;

        @JsonValue
        public String value() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** How a search result matched: whole key, start of a key, or anywhere in a key. */
    public enum MatchType {
        EXACT, PREFIX, PARTIAL;

        @JsonValue
        public String value() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /**
     * Options for {@link #searchMunicipalities(String, MunicipalitySearchOptions)}.
     * Build with {@link #builder()}; unset options mean no filter and no limit.
     */
    public static final class MunicipalitySearchOptions {
        private final String prefectureCode;
        private final boolean excludeDesignatedCities;
        private final Integer limit;

        private MunicipalitySearchOptions(Builder builder) {
            this.prefectureCode = builder.prefectureCode;
            this.excludeDesignatedCities = builder.excludeDesignatedCities;
            this.limit = builder.limit;
        }

        public static Builder builder() {
            return new Builder();
        }

        /** Two-digit prefecture code to search in, or null for every prefecture. */
        public String prefectureCode() {
            return prefectureCode;
        }

        /** Whether designated cities are omitted while their wards are kept. */
        public boolean excludeDesignatedCities() {
            return excludeDesignatedCities;
        }

        /** Maximum number of items, or null for no limit. Zero or less returns no items. */
        public Integer limit() {
            return limit;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MunicipalitySearchOptions)) {
                return false;
            }
            MunicipalitySearchOptions value = (MunicipalitySearchOptions) other;
            return Objects.equals(prefectureCode, value.prefectureCode)
                && excludeDesignatedCities == value.excludeDesignatedCities
                && Objects.equals(limit, value.limit);
        }

        @Override
        public int hashCode() {
            return Objects.hash(prefectureCode, excludeDesignatedCities, limit);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "MunicipalitySearchOptions[", "]")
                    .add("prefectureCode=" + prefectureCode)
                    .add("excludeDesignatedCities=" + excludeDesignatedCities)
                    .add("limit=" + limit)
                    .toString();
        }

        /** Builder for {@link MunicipalitySearchOptions}. */
        public static final class Builder {
            private String prefectureCode;
            private boolean excludeDesignatedCities;
            private Integer limit;

            private Builder() {}

            /** Searches only in this two-digit prefecture code; null searches every prefecture. */
            public Builder prefectureCode(String prefectureCode) {
                this.prefectureCode = prefectureCode;
                return this;
            }

            /** Omits designated cities and keeps their wards. */
            public Builder excludeDesignatedCities(boolean excludeDesignatedCities) {
                this.excludeDesignatedCities = excludeDesignatedCities;
                return this;
            }

            /** Returns at most this many items after ranking. Zero or less returns no items. */
            public Builder limit(int limit) {
                this.limit = limit;
                return this;
            }

            /** Removes the item limit. */
            public Builder noLimit() {
                this.limit = null;
                return this;
            }

            public MunicipalitySearchOptions build() {
                return new MunicipalitySearchOptions(this);
            }
        }
    }

    /** List entry with display names, classification, county and town or village details. */
    public static final class MunicipalityOption {
        private final MunicipalityType municipalityType;
        private final String code;
        private final String name;
        private final String nameKana;
        private final String nameRomaji;
        private final Double latitude;
        private final Double longitude;
        private final String county;
        private final String countyKana;
        private final String countyRomaji;
        private final String town;
        private final String townKana;
        private final String townRomaji;

        public MunicipalityOption(
                String code,
                String name,
                String nameKana,
                String nameRomaji) {
            this(code, name, nameKana, nameRomaji, null, null);
        }

        public MunicipalityOption(
                String code,
                String name,
                String nameKana,
                String nameRomaji,
                Double latitude,
                Double longitude) {
            this(code, name, nameKana, nameRomaji, latitude, longitude, null);
        }

        private MunicipalityOption(Municipality item) {
            this(item.code(), item.name(), item.nameKana(), item.nameRomaji(),
                    item.latitude(), item.longitude(), item);
        }

        private MunicipalityOption(
                String code, String name, String nameKana, String nameRomaji,
                Double latitude, Double longitude, Municipality item) {
            this.municipalityType = item == null ? null : item.municipalityType();
            this.code = code;
            this.name = name;
            this.nameKana = nameKana;
            this.nameRomaji = nameRomaji;
            this.latitude = latitude;
            this.longitude = longitude;
            this.county = item == null ? null : item.county();
            this.countyKana = item == null ? null : item.countyKana();
            this.countyRomaji = item == null ? null : item.countyRomaji();
            this.town = item == null ? null : item.town();
            this.townKana = item == null ? null : item.townKana();
            this.townRomaji = item == null ? null : item.townRomaji();
        }

        @JsonProperty("county")
        public String county() {
            return county;
        }

        @JsonProperty("municipalityType")
        public MunicipalityType municipalityType() {
            return municipalityType;
        }

        @JsonProperty("countyKana")
        public String countyKana() {
            return countyKana;
        }

        @JsonProperty("countyRomaji")
        public String countyRomaji() {
            return countyRomaji;
        }

        @JsonProperty("town")
        public String town() {
            return town;
        }

        @JsonProperty("townKana")
        public String townKana() {
            return townKana;
        }

        @JsonProperty("townRomaji")
        public String townRomaji() {
            return townRomaji;
        }

        @JsonProperty("code")
        public String code() {
            return code;
        }

        @JsonProperty("name")
        public String name() {
            return name;
        }

        @JsonProperty("nameKana")
        public String nameKana() {
            return nameKana;
        }

        @JsonProperty("nameRomaji")
        public String nameRomaji() {
            return nameRomaji;
        }

        @JsonProperty("latitude")
        public Double latitude() {
            return latitude;
        }

        @JsonProperty("longitude")
        public Double longitude() {
            return longitude;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MunicipalityOption)) {
                return false;
            }
            MunicipalityOption value = (MunicipalityOption) other;
            return Objects.equals(code, value.code)
                && Objects.equals(name, value.name)
                && Objects.equals(nameKana, value.nameKana)
                && Objects.equals(nameRomaji, value.nameRomaji)
                && Objects.equals(latitude, value.latitude)
                && Objects.equals(longitude, value.longitude)
                && Objects.equals(county, value.county)
                && Objects.equals(countyKana, value.countyKana)
                && Objects.equals(countyRomaji, value.countyRomaji)
                && Objects.equals(town, value.town)
                && Objects.equals(townKana, value.townKana)
                && Objects.equals(townRomaji, value.townRomaji)
                && municipalityType == value.municipalityType;
        }

        @Override
        public int hashCode() {
            return Objects.hash(code, name, nameKana, nameRomaji, latitude, longitude,
                    county, countyKana, countyRomaji, town, townKana, townRomaji, municipalityType);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "MunicipalityOption[", "]")
                    .add("code=" + code)
                    .add("name=" + name)
                    .add("nameKana=" + nameKana)
                    .add("nameRomaji=" + nameRomaji)
                    .add("latitude=" + latitude)
                    .add("longitude=" + longitude)
                    .add("county=" + county)
                    .add("countyKana=" + countyKana)
                    .add("countyRomaji=" + countyRomaji)
                    .add("town=" + town)
                    .add("townKana=" + townKana)
                    .add("townRomaji=" + townRomaji)
                    .add("municipalityType=" + municipalityType)
                    .toString();
        }
    }

    /** Lookup entry that also identifies the prefecture, municipality proper and ward. */
    public static final class Municipality {
        private final MunicipalityType municipalityType;
        private final String code;
        private final String prefectureCode;
        private final String name;
        private final String nameKana;
        private final String nameRomaji;
        private final Double latitude;
        private final Double longitude;
        private final String county;
        private final String countyKana;
        private final String countyRomaji;
        private final String city;
        private final String cityKana;
        private final String cityRomaji;
        private final String ward;
        private final String wardKana;
        private final String wardRomaji;

        public Municipality(
                String code,
                String prefectureCode,
                String name,
                String nameKana,
                String nameRomaji,
                String county,
                String countyKana,
                String countyRomaji,
                String city,
                String cityKana,
                String cityRomaji,
                String ward,
                String wardKana,
                String wardRomaji) {
            this(code, prefectureCode, name, nameKana, nameRomaji,
                    county, countyKana, countyRomaji, city, cityKana, cityRomaji, ward, wardKana, wardRomaji, null, null);
        }

        public Municipality(
                String code,
                String prefectureCode,
                String name,
                String nameKana,
                String nameRomaji,
                String county,
                String countyKana,
                String countyRomaji,
                String city,
                String cityKana,
                String cityRomaji,
                String ward,
                String wardKana,
                String wardRomaji,
                Double latitude,
                Double longitude) {
            this(code, prefectureCode, name, nameKana, nameRomaji,
                    county, countyKana, countyRomaji, city, cityKana, cityRomaji,
                    ward, wardKana, wardRomaji, latitude, longitude, null);
        }

        @JsonCreator
        public Municipality(
                @JsonProperty("code") String code,
                @JsonProperty("prefectureCode") String prefectureCode,
                @JsonProperty("name") String name,
                @JsonProperty("nameKana") String nameKana,
                @JsonProperty("nameRomaji") String nameRomaji,
                @JsonProperty("county") String county,
                @JsonProperty("countyKana") String countyKana,
                @JsonProperty("countyRomaji") String countyRomaji,
                @JsonProperty("city") String city,
                @JsonProperty("cityKana") String cityKana,
                @JsonProperty("cityRomaji") String cityRomaji,
                @JsonProperty("ward") String ward,
                @JsonProperty("wardKana") String wardKana,
                @JsonProperty("wardRomaji") String wardRomaji,
                @JsonProperty("latitude") Double latitude,
                @JsonProperty("longitude") Double longitude,
                @JsonProperty("municipalityType") MunicipalityType municipalityType) {
            this.municipalityType = municipalityType;
            this.code = code;
            this.prefectureCode = prefectureCode;
            this.name = name;
            this.nameKana = nameKana;
            this.nameRomaji = nameRomaji;
            this.latitude = latitude;
            this.longitude = longitude;
            this.county = county;
            this.countyKana = countyKana;
            this.countyRomaji = countyRomaji;
            this.city = city;
            this.cityKana = cityKana;
            this.cityRomaji = cityRomaji;
            this.ward = ward;
            this.wardKana = wardKana;
            this.wardRomaji = wardRomaji;
        }

        @JsonProperty("code")
        public String code() {
            return code;
        }

        @JsonProperty("prefectureCode")
        public String prefectureCode() {
            return prefectureCode;
        }

        @JsonProperty("municipalityType")
        public MunicipalityType municipalityType() {
            return municipalityType;
        }

        @JsonProperty("name")
        public String name() {
            return name;
        }

        @JsonProperty("nameKana")
        public String nameKana() {
            return nameKana;
        }

        @JsonProperty("nameRomaji")
        public String nameRomaji() {
            return nameRomaji;
        }

        @JsonProperty("latitude")
        public Double latitude() {
            return latitude;
        }

        @JsonProperty("longitude")
        public Double longitude() {
            return longitude;
        }

        @JsonProperty("county")
        public String county() {
            return county;
        }

        @JsonProperty("countyKana")
        public String countyKana() {
            return countyKana;
        }

        @JsonProperty("countyRomaji")
        public String countyRomaji() {
            return countyRomaji;
        }

        @JsonProperty("city")
        public String city() {
            return city;
        }

        private boolean isTown() {
            return ward == null && city != null && (city.endsWith("町") || city.endsWith("村"));
        }

        @JsonProperty(value = "town", access = JsonProperty.Access.READ_ONLY)
        public String town() {
            return isTown() ? city : null;
        }

        @JsonProperty(value = "townKana", access = JsonProperty.Access.READ_ONLY)
        public String townKana() {
            return isTown() ? cityKana : null;
        }

        @JsonProperty(value = "townRomaji", access = JsonProperty.Access.READ_ONLY)
        public String townRomaji() {
            return isTown() ? cityRomaji : null;
        }


        @JsonProperty("cityKana")
        public String cityKana() {
            return cityKana;
        }

        @JsonProperty("cityRomaji")
        public String cityRomaji() {
            return cityRomaji;
        }

        @JsonProperty("ward")
        public String ward() {
            return ward;
        }

        @JsonProperty("wardKana")
        public String wardKana() {
            return wardKana;
        }

        @JsonProperty("wardRomaji")
        public String wardRomaji() {
            return wardRomaji;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Municipality)) {
                return false;
            }
            Municipality value = (Municipality) other;
            return Objects.equals(code, value.code)
                && Objects.equals(prefectureCode, value.prefectureCode)
                && Objects.equals(name, value.name)
                && Objects.equals(nameKana, value.nameKana)
                && Objects.equals(nameRomaji, value.nameRomaji)
                && Objects.equals(latitude, value.latitude)
                && Objects.equals(longitude, value.longitude)
                && Objects.equals(county, value.county)
                && Objects.equals(countyKana, value.countyKana)
                && Objects.equals(countyRomaji, value.countyRomaji)
                && Objects.equals(city, value.city)
                && Objects.equals(cityKana, value.cityKana)
                && Objects.equals(cityRomaji, value.cityRomaji)
                && Objects.equals(ward, value.ward)
                && Objects.equals(wardKana, value.wardKana)
                && Objects.equals(wardRomaji, value.wardRomaji)
                && municipalityType == value.municipalityType;
        }

        @Override
        public int hashCode() {
            return Objects.hash(code, prefectureCode, name, nameKana, nameRomaji, latitude, longitude, county, countyKana, countyRomaji, city, cityKana, cityRomaji, ward, wardKana, wardRomaji, municipalityType);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "Municipality[", "]")
                    .add("code=" + code)
                    .add("prefectureCode=" + prefectureCode)
                    .add("name=" + name)
                    .add("nameKana=" + nameKana)
                    .add("nameRomaji=" + nameRomaji)
                    .add("latitude=" + latitude)
                    .add("longitude=" + longitude)
                    .add("county=" + county)
                    .add("countyKana=" + countyKana)
                    .add("countyRomaji=" + countyRomaji)
                    .add("city=" + city)
                    .add("cityKana=" + cityKana)
                    .add("cityRomaji=" + cityRomaji)
                    .add("ward=" + ward)
                    .add("wardKana=" + wardKana)
                    .add("wardRomaji=" + wardRomaji)
                    .add("municipalityType=" + municipalityType)
                    .toString();
        }
    }

    /** Attribution for the address master used in an API response. */
    public static final class DataSource {
        private final String publisher;
        private final String dataset;
        private final String url;
        private final String license;
        private final String processedBy;
        private final String lastModified;

        @JsonCreator
        public DataSource(
                @JsonProperty("publisher") String publisher,
                @JsonProperty("dataset") String dataset,
                @JsonProperty("url") String url,
                @JsonProperty("license") String license,
                @JsonProperty("processedBy") String processedBy,
                @JsonProperty("lastModified") String lastModified) {
            this.publisher = publisher;
            this.dataset = dataset;
            this.url = url;
            this.license = license;
            this.processedBy = processedBy;
            this.lastModified = lastModified;
        }

        @JsonProperty("publisher")
        public String publisher() {
            return publisher;
        }

        @JsonProperty("dataset")
        public String dataset() {
            return dataset;
        }

        @JsonProperty("url")
        public String url() {
            return url;
        }

        @JsonProperty("license")
        public String license() {
            return license;
        }

        @JsonProperty("processedBy")
        public String processedBy() {
            return processedBy;
        }

        /**
         * Returns the date the source file was last modified, taken from its HTTP Last-Modified.
         *
         * @return an ISO date (YYYY-MM-DD)
         */
        @JsonProperty("lastModified")
        public String lastModified() {
            return lastModified;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof DataSource)) {
                return false;
            }
            DataSource value = (DataSource) other;
            return Objects.equals(publisher, value.publisher)
                && Objects.equals(dataset, value.dataset)
                && Objects.equals(url, value.url)
                && Objects.equals(license, value.license)
                && Objects.equals(processedBy, value.processedBy)
                && Objects.equals(lastModified, value.lastModified);
        }

        @Override
        public int hashCode() {
            return Objects.hash(publisher, dataset, url, license, processedBy, lastModified);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "DataSource[", "]")
                    .add("publisher=" + publisher)
                    .add("dataset=" + dataset)
                    .add("url=" + url)
                    .add("license=" + license)
                    .add("processedBy=" + processedBy)
                    .add("lastModified=" + lastModified)
                    .toString();
        }
    }

    /** Code-ordered entries, source attribution, and an ISO date (YYYY-MM-DD). */
    public static final class RegionList<T> {
        private final List<T> items;
        private final DataSource source;
        private final String asOf;

        public RegionList(
                List<T> items,
                DataSource source,
                String asOf) {
            this.items = Collections.unmodifiableList(new ArrayList<>(items));
            this.source = source;
            this.asOf = asOf;
        }

        @JsonProperty("items")
        public List<T> items() {
            return items;
        }

        @JsonProperty("source")
        public DataSource source() {
            return source;
        }

        @JsonProperty("asOf")
        public String asOf() {
            return asOf;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof RegionList<?>)) {
                return false;
            }
            RegionList<?> value = (RegionList<?>) other;
            return Objects.equals(items, value.items)
                && Objects.equals(source, value.source)
                && Objects.equals(asOf, value.asOf);
        }

        @Override
        public int hashCode() {
            return Objects.hash(items, source, asOf);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "RegionList[", "]")
                    .add("items=" + items)
                    .add("source=" + source)
                    .add("asOf=" + asOf)
                    .toString();
        }
    }

    /**
     * Search matches in rank order with counts, source attribution, and an ISO date (YYYY-MM-DD).
     * Items are ordered by match type, then official spelling before variants and aliases, then code.
     */
    public static final class RegionSearchResult<T> {
        private final List<T> items;
        private final int totalMatches;
        private final MatchType topMatchType;
        private final int topMatchCount;
        private final DataSource source;
        private final String asOf;

        public RegionSearchResult(
                List<T> items,
                int totalMatches,
                MatchType topMatchType,
                int topMatchCount,
                DataSource source,
                String asOf) {
            this.items = Collections.unmodifiableList(new ArrayList<>(items));
            this.totalMatches = totalMatches;
            this.topMatchType = topMatchType;
            this.topMatchCount = topMatchCount;
            this.source = source;
            this.asOf = asOf;
        }

        @JsonProperty("items")
        public List<T> items() {
            return items;
        }

        /** Number of matches after filtering and before the limit. */
        @JsonProperty("totalMatches")
        public int totalMatches() {
            return totalMatches;
        }

        /** Match type of the first item, or null when nothing matched. */
        @JsonProperty("topMatchType")
        public MatchType topMatchType() {
            return topMatchType;
        }

        /** Number of matches ranked the same as the first item, or zero when nothing matched. */
        @JsonProperty("topMatchCount")
        public int topMatchCount() {
            return topMatchCount;
        }

        @JsonProperty("source")
        public DataSource source() {
            return source;
        }

        @JsonProperty("asOf")
        public String asOf() {
            return asOf;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof RegionSearchResult<?>)) {
                return false;
            }
            RegionSearchResult<?> value = (RegionSearchResult<?>) other;
            return Objects.equals(items, value.items)
                && totalMatches == value.totalMatches
                && topMatchType == value.topMatchType
                && topMatchCount == value.topMatchCount
                && Objects.equals(source, value.source)
                && Objects.equals(asOf, value.asOf);
        }

        @Override
        public int hashCode() {
            return Objects.hash(items, totalMatches, topMatchType, topMatchCount, source, asOf);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "RegionSearchResult[", "]")
                    .add("items=" + items)
                    .add("totalMatches=" + totalMatches)
                    .add("topMatchType=" + topMatchType)
                    .add("topMatchCount=" + topMatchCount)
                    .add("source=" + source)
                    .add("asOf=" + asOf)
                    .toString();
        }
    }

    /** A matched entry, source attribution, and an ISO date (YYYY-MM-DD). */
    public static final class RegionLookup<T> {
        private final T item;
        private final DataSource source;
        private final String asOf;

        public RegionLookup(
                T item,
                DataSource source,
                String asOf) {
            this.item = item;
            this.source = source;
            this.asOf = asOf;
        }

        @JsonProperty("item")
        public T item() {
            return item;
        }

        @JsonProperty("source")
        public DataSource source() {
            return source;
        }

        @JsonProperty("asOf")
        public String asOf() {
            return asOf;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof RegionLookup<?>)) {
                return false;
            }
            RegionLookup<?> value = (RegionLookup<?>) other;
            return Objects.equals(item, value.item)
                && Objects.equals(source, value.source)
                && Objects.equals(asOf, value.asOf);
        }

        @Override
        public int hashCode() {
            return Objects.hash(item, source, asOf);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "RegionLookup[", "]")
                    .add("item=" + item)
                    .add("source=" + source)
                    .add("asOf=" + asOf)
                    .toString();
        }
    }

    /** Read-only prefecture map, source attribution, and an ISO date (YYYY-MM-DD). */
    public static final class PrefectureCodeIndex {
        private final Map<String, Prefecture> byCode;
        private final DataSource source;
        private final String asOf;

        public PrefectureCodeIndex(
                Map<String, Prefecture> byCode,
                DataSource source,
                String asOf) {
            this.byCode = Collections.unmodifiableMap(new HashMap<>(byCode));
            this.source = source;
            this.asOf = asOf;
        }

        @JsonProperty("byCode")
        public Map<String, Prefecture> byCode() {
            return byCode;
        }

        @JsonProperty("source")
        public DataSource source() {
            return source;
        }

        @JsonProperty("asOf")
        public String asOf() {
            return asOf;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PrefectureCodeIndex)) {
                return false;
            }
            PrefectureCodeIndex value = (PrefectureCodeIndex) other;
            return Objects.equals(byCode, value.byCode)
                && Objects.equals(source, value.source)
                && Objects.equals(asOf, value.asOf);
        }

        @Override
        public int hashCode() {
            return Objects.hash(byCode, source, asOf);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "PrefectureCodeIndex[", "]")
                    .add("byCode=" + byCode)
                    .add("source=" + source)
                    .add("asOf=" + asOf)
                    .toString();
        }
    }

    /** Prefecture fields with code-ordered municipality options and their source and reference date. */
    public static final class PrefectureWithMunicipalities {
        private final String code;
        private final String name;
        private final String nameKana;
        private final String nameRomaji;
        private final Double latitude;
        private final Double longitude;
        private final List<MunicipalityOption> municipalities;
        private final DataSource source;
        private final String asOf;

        public PrefectureWithMunicipalities(
                String code,
                String name,
                String nameKana,
                String nameRomaji,
                List<MunicipalityOption> municipalities,
                DataSource source,
                String asOf) {
            this(code, name, nameKana, nameRomaji, municipalities, source, asOf, null, null);
        }

        public PrefectureWithMunicipalities(
                String code,
                String name,
                String nameKana,
                String nameRomaji,
                List<MunicipalityOption> municipalities,
                DataSource source,
                String asOf,
                Double latitude,
                Double longitude) {
            this.code = code;
            this.name = name;
            this.nameKana = nameKana;
            this.nameRomaji = nameRomaji;
            this.latitude = latitude;
            this.longitude = longitude;
            this.municipalities = Collections.unmodifiableList(new ArrayList<>(municipalities));
            this.source = source;
            this.asOf = asOf;
        }

        @JsonProperty("code")
        public String code() {
            return code;
        }

        @JsonProperty("name")
        public String name() {
            return name;
        }

        @JsonProperty("nameKana")
        public String nameKana() {
            return nameKana;
        }

        @JsonProperty("nameRomaji")
        public String nameRomaji() {
            return nameRomaji;
        }

        @JsonProperty("latitude")
        public Double latitude() {
            return latitude;
        }

        @JsonProperty("longitude")
        public Double longitude() {
            return longitude;
        }

        @JsonProperty("municipalities")
        public List<MunicipalityOption> municipalities() {
            return municipalities;
        }

        @JsonProperty("source")
        public DataSource source() {
            return source;
        }

        @JsonProperty("asOf")
        public String asOf() {
            return asOf;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PrefectureWithMunicipalities)) {
                return false;
            }
            PrefectureWithMunicipalities value = (PrefectureWithMunicipalities) other;
            return Objects.equals(code, value.code)
                && Objects.equals(name, value.name)
                && Objects.equals(nameKana, value.nameKana)
                && Objects.equals(nameRomaji, value.nameRomaji)
                && Objects.equals(latitude, value.latitude)
                && Objects.equals(longitude, value.longitude)
                && Objects.equals(municipalities, value.municipalities)
                && Objects.equals(source, value.source)
                && Objects.equals(asOf, value.asOf);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code, name, nameKana, nameRomaji, latitude, longitude, municipalities, source, asOf);
        }

        @Override
        public String toString() {
            return new StringJoiner(", ", "PrefectureWithMunicipalities[", "]")
                    .add("code=" + code)
                    .add("name=" + name)
                    .add("nameKana=" + nameKana)
                    .add("nameRomaji=" + nameRomaji)
                    .add("latitude=" + latitude)
                    .add("longitude=" + longitude)
                    .add("municipalities=" + municipalities)
                    .add("source=" + source)
                    .add("asOf=" + asOf)
                    .toString();
        }
    }

    private static final class Sources {
        @JsonProperty
        private DataSource prefectures;
        @JsonProperty
        private DataSource municipalities;
    }

    private static final class Dataset {
        @JsonProperty
        private String asOf;
        @JsonProperty
        private Sources sources;
        @JsonProperty
        private List<Prefecture> prefectures;
        @JsonProperty
        private List<Municipality> municipalities;
    }

    private static final class Index {
        private final String asOf;
        private final DataSource municipalitySource;
        private final RegionList<Prefecture> prefectures;
        private final PrefectureCodeIndex prefectureCodes;
        private final Map<String, Municipality> municipalitiesByCode;
        private final Map<String, List<MunicipalityOption>> municipalityLists;
        private final Map<String, List<MunicipalityOption>> withoutDesignatedCities;
        private final NameSearch.Tables searchTables;
        private final List<NameSearch.Entry<Prefecture>> prefectureEntries;
        private final List<NameSearch.Entry<Municipality>> municipalityEntries;

        private Index(
                String asOf, DataSource municipalitySource,
                RegionList<Prefecture> prefectures, PrefectureCodeIndex prefectureCodes,
                Map<String, Municipality> municipalitiesByCode,
                Map<String, List<MunicipalityOption>> municipalityLists,
                Map<String, List<MunicipalityOption>> withoutDesignatedCities,
                NameSearch.Tables searchTables,
                List<NameSearch.Entry<Prefecture>> prefectureEntries,
                List<NameSearch.Entry<Municipality>> municipalityEntries) {
            this.searchTables = searchTables;
            this.prefectureEntries = prefectureEntries;
            this.municipalityEntries = municipalityEntries;
            this.asOf = asOf;
            this.municipalitySource = municipalitySource;
            this.prefectures = prefectures;
            this.prefectureCodes = prefectureCodes;
            this.municipalitiesByCode = municipalitiesByCode;
            this.municipalityLists = municipalityLists;
            this.withoutDesignatedCities = withoutDesignatedCities;
        }
    }

    private static <T> T readResource(String name, Class<T> type) {
        try (InputStream input = MachiRegions.class.getResourceAsStream(name)) {
            if (input == null) {
                throw new IllegalStateException("Bundled " + name + " is missing");
            }
            return JsonMapper.builder()
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build()
                    .readValue(input, type);
        } catch (IOException error) {
            throw new UncheckedIOException("Could not load bundled " + name, error);
        }
    }

    private static Index loadIndex() {
        Dataset dataset = readResource("regions.json", Dataset.class);
        NameSearch.Tables searchTables = new NameSearch.Tables(readResource("search-aliases.json", NameSearch.Aliases.class));

        Map<String, Prefecture> prefecturesByCode = new HashMap<>();
        for (Prefecture item : dataset.prefectures) {
            prefecturesByCode.put(item.code(), item);
        }

        Map<String, Municipality> municipalitiesByCode = new HashMap<>();
        Map<String, List<MunicipalityOption>> municipalityLists = new HashMap<>();
        Map<String, List<MunicipalityOption>> withoutDesignatedCities = new HashMap<>();
        for (Municipality item : dataset.municipalities) {
            municipalitiesByCode.put(item.code(), item);
            MunicipalityOption option = new MunicipalityOption(item);
            String prefectureCode = item.prefectureCode();
            municipalityLists.computeIfAbsent(prefectureCode, key -> new ArrayList<>()).add(option);

            if (item.municipalityType() != MunicipalityType.DESIGNATED_CITY) {
                withoutDesignatedCities.computeIfAbsent(prefectureCode, key -> new ArrayList<>()).add(option);
            }
        }
        municipalityLists.replaceAll((code, items) -> Collections.unmodifiableList(items));
        withoutDesignatedCities.replaceAll((code, items) -> Collections.unmodifiableList(items));

        List<NameSearch.Entry<Prefecture>> prefectureEntries = new ArrayList<>();
        for (Prefecture item : dataset.prefectures) {
            prefectureEntries.add(NameSearch.prefectureEntry(item, searchTables));
        }
        List<NameSearch.Entry<Municipality>> municipalityEntries = new ArrayList<>();
        for (Municipality item : dataset.municipalities) {
            municipalityEntries.add(NameSearch.municipalityEntry(
                    item, prefecturesByCode.get(item.prefectureCode()), searchTables));
        }

        String asOf = dataset.asOf;
        DataSource prefectureSource = dataset.sources.prefectures;
        return new Index(
                asOf, dataset.sources.municipalities,
                new RegionList<>(dataset.prefectures, prefectureSource, asOf),
                new PrefectureCodeIndex(prefecturesByCode, prefectureSource, asOf),
                Collections.unmodifiableMap(municipalitiesByCode), Collections.unmodifiableMap(municipalityLists),
                Collections.unmodifiableMap(withoutDesignatedCities),
                searchTables, Collections.unmodifiableList(prefectureEntries),
                Collections.unmodifiableList(municipalityEntries));
    }
}
