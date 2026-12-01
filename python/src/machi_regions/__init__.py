"""Offline prefecture and municipality data for Japan."""

from collections.abc import Mapping
from importlib.resources import files
import json
import re
from types import MappingProxyType
from typing import Any, Optional, cast, overload

from . import _search
from ._types import (
    ApiResponse,
    MatchType,
    DataSource,
    JsonValue,
    Municipality,
    MunicipalityList,
    MunicipalityLookup,
    MunicipalityOption,
    MunicipalitySearch,
    MunicipalityType,
    Prefecture,
    PrefectureCodeIndex,
    PrefectureList,
    PrefectureLookup,
    PrefectureSearch,
    PrefectureWithMunicipalities,
    RegionValue,
)

__all__ = [
    "ApiResponse",
    "DataSource",
    "JsonValue",
    "MatchType",
    "Municipality",
    "MunicipalityList",
    "MunicipalityLookup",
    "MunicipalityOption",
    "MunicipalitySearch",
    "MunicipalityType",
    "Prefecture",
    "PrefectureCodeIndex",
    "PrefectureList",
    "PrefectureLookup",
    "PrefectureSearch",
    "PrefectureWithMunicipalities",
    "list_prefectures",
    "prefectures_by_code",
    "list_municipalities",
    "get_prefecture",
    "get_prefecture_with_municipalities",
    "get_municipality",
    "search_prefectures",
    "search_municipalities",
    "to_json_compatible",
]

def _snake_case(key: str) -> str:
    return re.sub(r"[A-Z]", lambda match: "_" + match[0].lower(), key)


def _camel_case(key: str) -> str:
    return re.sub(r"_([a-z])", lambda match: match[1].upper(), key)


def _region(record: dict[str, RegionValue]) -> Mapping[str, RegionValue]:
    return MappingProxyType({_snake_case(key): value for key, value in record.items()})


def _source(record: dict[str, str]) -> DataSource:
    return MappingProxyType({
        _snake_case(key): record[key]
        for key in ("publisher", "dataset", "url", "license", "processedBy", "lastModified")
    })


def _municipality(record: dict) -> Municipality:
    is_town = record["municipalityType"] in ("town", "village")
    return cast(Municipality, _region({
        **record,
        "town": record["city"] if is_town else None,
        "townKana": record["cityKana"] if is_town else None,
        "townRomaji": record["cityRomaji"] if is_town else None,
    }))


def _read_json(name: str) -> dict[str, Any]:
    return cast(dict[str, Any], json.loads(files(__package__).joinpath(name).read_text(encoding="utf-8")))


def _load_data() -> tuple[
    str, DataSource, DataSource, tuple[Prefecture, ...], dict[str, Municipality], dict[str, Any]
]:
    data = _read_json("regions.json")
    prefectures = tuple(cast(Prefecture, _region(item)) for item in data["prefectures"])
    municipalities = {item["code"]: _municipality(item) for item in data["municipalities"]}
    return (
        data["asOf"],
        _source(data["sources"]["prefectures"]),
        _source(data["sources"]["municipalities"]),
        prefectures,
        municipalities,
        data,
    )


_as_of, _prefecture_source, _municipality_source, _prefectures, _municipalities, _data = _load_data()
_by_code = MappingProxyType({item["code"]: item for item in _prefectures})


def _search_entries(data: dict[str, Any]) -> tuple[
    dict[str, str], tuple[_search._Entry, ...], tuple[_search._Entry, ...]
]:
    municipality_aliases, county_aliases, characters = _search.alias_tables(_read_json("search-aliases.json"))
    prefecture_records = {record["code"]: record for record in data["prefectures"]}
    prefecture_entries = tuple(
        _search.prefecture_entry(record, _by_code[record["code"]], characters)
        for record in data["prefectures"]
    )
    municipality_entries = tuple(
        _search.municipality_entry(
            record, _municipalities[record["code"]], prefecture_records[record["prefectureCode"]],
            municipality_aliases, county_aliases, characters,
        )
        for record in data["municipalities"]
    )
    return characters, prefecture_entries, municipality_entries


_search_characters, _prefecture_entries, _municipality_entries = _search_entries(_data)
del _data


def _municipality_lists() -> tuple[
    dict[str, tuple[MunicipalityOption, ...]], dict[str, tuple[MunicipalityOption, ...]]
]:
    by_prefecture: dict[str, list[MunicipalityOption]] = {}
    without_designated_cities: dict[str, list[MunicipalityOption]] = {}
    for item in _municipalities.values():
        prefecture_code = item["prefecture_code"]
        option = cast(MunicipalityOption, MappingProxyType({
            key: item[key] for key in (
                "code", "name", "name_kana", "name_romaji", "latitude", "longitude", "municipality_type",
                "county", "county_kana", "county_romaji", "town", "town_kana", "town_romaji",
            )
        }))
        by_prefecture.setdefault(prefecture_code, []).append(option)
        if item["municipality_type"] != "designated_city":
            without_designated_cities.setdefault(prefecture_code, []).append(option)
    return (
        {code: tuple(items) for code, items in by_prefecture.items()},
        {code: tuple(items) for code, items in without_designated_cities.items()},
    )


_by_prefecture, _without_designated_cities = _municipality_lists()


def list_prefectures() -> PrefectureList:
    """Return all prefectures in two-digit code order, with source and reference date."""
    return {"items": _prefectures, "source": _prefecture_source, "as_of": _as_of}


def prefectures_by_code() -> PrefectureCodeIndex:
    """Return a read-only mapping by two-digit code. Its iteration order is unspecified."""
    return {"by_code": _by_code, "source": _prefecture_source, "as_of": _as_of}


def list_municipalities(
    prefecture_code: str, *, exclude_designated_cities: bool = False
) -> MunicipalityList:
    """Return options in code order, or an empty tuple for an unknown prefecture code.

    When exclude_designated_cities is true, omit designated cities and keep their wards.
    """
    index = _without_designated_cities if exclude_designated_cities else _by_prefecture
    items = index.get(prefecture_code, ()) if isinstance(prefecture_code, str) else ()
    return {"items": items, "source": _municipality_source, "as_of": _as_of}


def get_prefecture_with_municipalities(
    prefecture_code: str, *, exclude_designated_cities: bool = False
) -> Optional[PrefectureWithMunicipalities]:
    """Return a prefecture and its municipality options, or None for an unknown code.

    The exclusion option applies to the municipality list. The source describes that list.
    """
    prefecture = _by_code.get(prefecture_code) if isinstance(prefecture_code, str) else None
    if prefecture is None:
        return None

    result = list_municipalities(
        prefecture_code, exclude_designated_cities=exclude_designated_cities
    )
    return {
        "code": prefecture["code"],
        "name": prefecture["name"],
        "name_kana": prefecture["name_kana"],
        "name_romaji": prefecture["name_romaji"],
        "latitude": prefecture["latitude"],
        "longitude": prefecture["longitude"],
        "municipalities": result["items"],
        "source": result["source"],
        "as_of": result["as_of"],
    }


def get_prefecture(code: str) -> Optional[PrefectureLookup]:
    """Look up a two-digit prefecture code. Return None for an unknown code."""
    item = _by_code.get(code) if isinstance(code, str) else None
    if item is None:
        return None
    return {"item": item, "source": _prefecture_source, "as_of": _as_of}


def get_municipality(code: str) -> Optional[MunicipalityLookup]:
    """Look up a five-digit municipality or ward code. Return None for an unknown code."""
    item = _municipalities.get(code) if isinstance(code, str) else None
    if item is None:
        return None
    return {"item": item, "source": _municipality_source, "as_of": _as_of}


def search_prefectures(query: str) -> PrefectureSearch:
    """Search prefectures by name, kana, or romaji. Return matches in rank order.

    Matches are ranked exact, prefix, then partial; ties are in code order. total_matches,
    top_match_type, and top_match_count tell whether the first item is the only best match.
    An empty, blank, or non-string query returns no items.
    """
    result = _search.search(_prefecture_entries, query, _search_characters)
    return cast(PrefectureSearch, {
        **result, "source": _prefecture_source, "as_of": _as_of,
    })


def search_municipalities(
    query: str,
    *,
    prefecture_code: Optional[str] = None,
    exclude_designated_cities: bool = False,
    limit: Optional[int] = None,
) -> MunicipalitySearch:
    """Search municipalities and wards by name, kana, or romaji. Return matches in rank order.

    Names may include the prefecture (岩手県紫波町) and may omit the county (紫波町). Registered
    spelling variants such as 粕屋郡 for 糟屋郡 also match, ranked after the official spelling.
    prefecture_code narrows the search; an unknown code returns no items. limit caps the items
    after ranking; None means no limit and zero or less returns no items, while the counts still
    cover every match. Raise TypeError if limit is not an int (bool and float included) and
    ValueError if it is outside the signed 32-bit range.
    """
    checked_limit = _search.check_limit(limit)
    entries = _municipality_entries
    if prefecture_code is not None:
        entries = tuple(entry for entry in entries if entry.prefecture_code == prefecture_code)
    if exclude_designated_cities:
        entries = tuple(entry for entry in entries if not entry.designated_city)
    result = _search.search(entries, query, _search_characters, checked_limit)
    return cast(MunicipalitySearch, {
        **result, "source": _municipality_source, "as_of": _as_of,
    })


@overload
def to_json_compatible(value: None) -> None: ...


@overload
def to_json_compatible(value: ApiResponse) -> dict[str, JsonValue]: ...


@overload
def to_json_compatible(value: Optional[ApiResponse]) -> Optional[dict[str, JsonValue]]: ...


def to_json_compatible(value: Optional[ApiResponse]) -> Optional[dict[str, JsonValue]]:
    """Convert a response to plain dicts and lists with the camelCase keys used by Node.js and Java.

    Pass the returned value to json.dumps. None, returned for an unknown code, stays None.
    Codes used as keys in by_code are kept as they are. The response structure is not checked at
    run time; raise TypeError for a non-mapping input or a value that JSON cannot represent.
    For snake_case keys, use json.dumps(result, default=dict) instead.
    """
    if value is None:
        return None
    if not isinstance(value, Mapping):
        raise TypeError(f"Expected a mapping response or None, got {type(value).__name__}")
    return _json_object(value)


def _json_object(value: Mapping[str, object]) -> dict[str, JsonValue]:
    return {_camel_case(key): _json_value(item) for key, item in value.items()}


def _json_value(value: object) -> JsonValue:
    if value is None or isinstance(value, (bool, int, float, str)):
        return value
    if isinstance(value, Mapping):
        return _json_object(value)
    if isinstance(value, (tuple, list)):
        return [_json_value(item) for item in value]
    raise TypeError(f"Cannot convert {type(value).__name__} to a JSON value")
