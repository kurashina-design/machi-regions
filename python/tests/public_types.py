"""Static type checks for consumers of an installed wheel."""

import json
from typing import Optional

from machi_regions import (
    JsonValue,
    MatchType,
    MunicipalitySearch,
    MunicipalityType,
    Prefecture,
    get_municipality,
    get_prefecture_with_municipalities,
    list_municipalities,
    prefectures_by_code,
    search_municipalities,
    to_json_compatible,
)

result = get_municipality("01667")
if result is not None:
    kind: MunicipalityType = result["item"]["municipality_type"]
    town: Optional[str] = result["item"]["town"]
    result["item"]["town"] = "変更"  # type: ignore[index]

prefecture: Optional[Prefecture] = prefectures_by_code()["by_code"].get("03")
kinds: list[MunicipalityType] = [
    item["municipality_type"] for item in list_municipalities("01")["items"]
]
invalid: MunicipalityType = "ordinary_municipality"  # type: ignore[assignment]

hokkaido = get_prefecture_with_municipalities("01")
if hokkaido is not None:
    payload: dict[str, JsonValue] = to_json_compatible(hokkaido)
    text: str = json.dumps(payload, ensure_ascii=False)

# An unknown code gives None, and the conversion keeps that visible.
maybe_payload: Optional[dict[str, JsonValue]] = to_json_compatible(get_municipality("99999"))
missing: dict[str, JsonValue] = to_json_compatible(get_municipality("99999"))  # type: ignore[assignment]
to_json_compatible({"not": "a response"})  # type: ignore[call-overload]
to_json_compatible(object())  # type: ignore[call-overload]

found: MunicipalitySearch = search_municipalities("紫波町", prefecture_code="03", limit=5)
match_type: Optional[MatchType] = found["top_match_type"]
total: int = found["total_matches"]
found_payload: dict[str, JsonValue] = to_json_compatible(found)
search_municipalities("紫波町", limit="5")  # type: ignore[arg-type]
