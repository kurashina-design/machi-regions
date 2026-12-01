"""Public types for the dictionary-shaped API responses."""

from collections.abc import Iterator, ItemsView, KeysView, Mapping, ValuesView
from typing import Literal, Optional, Protocol, TypeVar, TypedDict, Union, overload

MunicipalityType = Literal[
    "city", "town", "village", "designated_city", "designated_city_ward", "special_ward"
]
MatchType = Literal["exact", "prefix", "partial"]
"""名前検索の一致の種類。完全一致、前方一致、部分一致。"""
RegionValue = Optional[Union[str, float]]
_Value = TypeVar("_Value", covariant=True)


class _ReadOnlyFields(Protocol[_Value]):
    def __len__(self) -> int: ...
    def __iter__(self) -> Iterator[str]: ...
    def __contains__(self, key: object, /) -> bool: ...
    def keys(self) -> KeysView[str]: ...
    def items(self) -> ItemsView[str, _Value]: ...
    def values(self) -> ValuesView[_Value]: ...
    def get(self, key: str, /) -> Optional[_Value]: ...


class DataSource(_ReadOnlyFields[str], Protocol):
    @overload
    def __getitem__(self, key: Literal["publisher", "dataset", "url", "license", "processed_by", "last_modified"], /) -> str: ...

    @overload
    def __getitem__(self, key: str, /) -> str: ...

class Prefecture(_ReadOnlyFields[RegionValue], Protocol):
    @overload
    def __getitem__(self, key: Literal["code", "name", "name_kana", "name_romaji"], /) -> str: ...

    @overload
    def __getitem__(self, key: Literal["latitude", "longitude"], /) -> Optional[float]: ...

    @overload
    def __getitem__(self, key: str, /) -> RegionValue: ...

class MunicipalityOption(_ReadOnlyFields[RegionValue], Protocol):
    @overload
    def __getitem__(self, key: Literal["code", "name", "name_kana", "name_romaji"], /) -> str: ...

    @overload
    def __getitem__(self, key: Literal["municipality_type"], /) -> MunicipalityType: ...

    @overload
    def __getitem__(self, key: Literal["latitude", "longitude"], /) -> Optional[float]: ...

    @overload
    def __getitem__(self, key: Literal["county", "county_kana", "county_romaji", "town", "town_kana", "town_romaji"], /) -> Optional[str]: ...

    @overload
    def __getitem__(self, key: str, /) -> RegionValue: ...

class Municipality(_ReadOnlyFields[RegionValue], Protocol):
    @overload
    def __getitem__(self, key: Literal["code", "name", "name_kana", "name_romaji"], /) -> str: ...

    @overload
    def __getitem__(self, key: Literal["municipality_type"], /) -> MunicipalityType: ...

    @overload
    def __getitem__(self, key: Literal["latitude", "longitude"], /) -> Optional[float]: ...

    @overload
    def __getitem__(self, key: Literal["county", "county_kana", "county_romaji", "town", "town_kana", "town_romaji"], /) -> Optional[str]: ...

    @overload
    def __getitem__(self, key: Literal["prefecture_code", "city", "city_kana", "city_romaji"], /) -> str: ...

    @overload
    def __getitem__(self, key: Literal["ward", "ward_kana", "ward_romaji"], /) -> Optional[str]: ...

    @overload
    def __getitem__(self, key: str, /) -> RegionValue: ...

class _ResponseMetadata(TypedDict):
    source: DataSource
    as_of: str


class PrefectureList(_ResponseMetadata):
    items: tuple[Prefecture, ...]


class MunicipalityList(_ResponseMetadata):
    items: tuple[MunicipalityOption, ...]


class PrefectureLookup(_ResponseMetadata):
    item: Prefecture


class MunicipalityLookup(_ResponseMetadata):
    item: Municipality


class PrefectureCodeIndex(_ResponseMetadata):
    by_code: Mapping[str, Prefecture]


class PrefectureWithMunicipalities(_ResponseMetadata):
    code: str
    name: str
    name_kana: str
    name_romaji: str
    latitude: Optional[float]
    longitude: Optional[float]
    municipalities: tuple[MunicipalityOption, ...]


class _SearchMetadata(_ResponseMetadata):
    total_matches: int
    """絞り込みの後、limit を適用する前の該当件数。"""
    top_match_type: Optional[MatchType]
    """先頭の項目の一致の種類。該当なしなら None。"""
    top_match_count: int
    """先頭の項目と同じ順位の件数。該当なしなら0。"""


class PrefectureSearch(_SearchMetadata):
    items: tuple[Prefecture, ...]


class MunicipalitySearch(_SearchMetadata):
    items: tuple[Municipality, ...]


ApiResponse = Union[
    PrefectureList,
    MunicipalityList,
    PrefectureLookup,
    MunicipalityLookup,
    PrefectureCodeIndex,
    PrefectureWithMunicipalities,
    PrefectureSearch,
    MunicipalitySearch,
]
"""公開関数が返すレスポンス。"""

JsonValue = Union[None, bool, int, float, str, list["JsonValue"], dict[str, "JsonValue"]]
"""json.dumps にそのまま渡せる値。"""
