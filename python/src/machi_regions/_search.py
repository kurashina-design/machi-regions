"""Name search shared by search_prefectures and search_municipalities.

The rules follow docs/name-search.md and must stay identical to the Node.js and Java
implementations. Keep each step in the same order as the design document.
"""

from collections.abc import Iterable, Mapping, Sequence
from dataclasses import dataclass
import unicodedata
from typing import Any, Optional

# Whitespace removed from queries and keys, fixed instead of relying on str.strip().
_WHITESPACE = frozenset("\t\n\x0b\x0c\r \x85\xa0　")
_SMALL_KE = {"ヶ": "ケ", "ヵ": "ケ", "之": "ノ"}

EXACT, PREFIX, PARTIAL = 0, 1, 2
MATCH_TYPES = ("exact", "prefix", "partial")
# Match stages, compared after the match type.
BASIC, VARIANT, ALIAS = 0, 1, 2

INT32_MIN, INT32_MAX = -2147483648, 2147483647


def base_form(text: str) -> str:
    """Apply the steps shared by every key: NFKC, whitespace removal, hiragana to katakana."""
    normalized = unicodedata.normalize("NFKC", text)
    return "".join(
        chr(ord(char) + 0x60) if 0x3041 <= ord(char) <= 0x3096 else char
        for char in normalized
        if char not in _WHITESPACE
    )


def name_form(text: str, characters: Mapping[str, str]) -> str:
    """Apply the steps used only for name keys to a base form, one character at a time."""
    result = []
    for char in text:
        char = _SMALL_KE.get(char, char)
        result.append(characters.get(char, char))
    return "".join(result)


def romaji_form(text: str) -> str:
    """Apply the steps used only for romaji keys to a base form."""
    decomposed = unicodedata.normalize("NFKD", text)
    return "".join(
        chr(ord(char) + 0x20) if "A" <= char <= "Z" else char
        for char in decomposed
        if not 0x0300 <= ord(char) <= 0x036F and char != "-"
    )


@dataclass(frozen=True)
class _NameKey:
    basic: str
    variant: str
    official: bool
    # Normalized prefecture name for keys that start with it, otherwise None.
    prefix_basic: Optional[str] = None
    prefix_variant: Optional[str] = None


@dataclass(frozen=True)
class _Entry:
    code: str
    item: Any
    names: tuple[_NameKey, ...]
    kana: tuple[str, ...]
    romaji: tuple[str, ...]
    designated_city: bool = False
    prefecture_code: Optional[str] = None
    # Kana and romaji keys that start with the prefecture, each paired with that prefix.
    prefixed_kana: tuple[tuple[str, str], ...] = ()
    prefixed_romaji: tuple[tuple[str, str], ...] = ()


def _name_key(text: str, official: bool, characters: Mapping[str, str],
              prefecture: Optional[str] = None) -> _NameKey:
    basic = base_form(text)
    if prefecture is None:
        return _NameKey(basic, name_form(basic, characters), official)
    prefix = base_form(prefecture)
    return _NameKey(basic, name_form(basic, characters), official,
                    prefix, name_form(prefix, characters))


def _unique(values: Iterable[str]) -> tuple[str, ...]:
    return tuple(dict.fromkeys(value for value in values if value))


def prefecture_entry(record: Mapping[str, Any], item: Any, characters: Mapping[str, str]) -> _Entry:
    return _Entry(
        code=record["code"],
        item=item,
        names=(_name_key(record["name"], True, characters),),
        kana=_unique([base_form(record["nameKana"])]),
        romaji=_unique([romaji_form(base_form(record["nameRomaji"]))]),
    )


def municipality_name_texts(
    record: Mapping[str, Any],
    municipality_aliases: Mapping[str, Sequence[str]],
    county_aliases: Mapping[tuple[str, str], Sequence[str]],
) -> list[tuple[str, bool]]:
    """Return the name keys before normalization, each with whether it is the official name."""
    county = record["county"] or ""
    rest = record["name"][len(county):]
    bases = [(rest, True)] + [(name, False) for name in municipality_aliases.get(record["code"], ())]
    texts: list[tuple[str, bool]] = []
    if county:
        counties = [(county, True)] + [
            (name, False) for name in county_aliases.get((record["prefectureCode"], county), ())
        ]
        for county_text, county_official in counties:
            for base, base_official in bases:
                texts.append((county_text + base, county_official and base_official))
    texts.extend(bases)
    if record["ward"]:
        texts.append((record["ward"], True))
    return texts


# Romaji suffix of a prefecture, chosen by the last character of its name. 北海道 has none.
_PREFECTURE_SUFFIXES = {"県": "ken", "都": "to", "府": "fu"}


def prefecture_prefixes(prefecture: Mapping[str, Any]) -> tuple[str, str]:
    """Return the normalized kana and romaji prefixes, such as イワテケン and iwateken."""
    suffix = _PREFECTURE_SUFFIXES.get(prefecture["name"][-1], "")
    return base_form(prefecture["nameKana"]), romaji_form(base_form(prefecture["nameRomaji"] + suffix))


def municipality_entry(
    record: Mapping[str, Any],
    item: Any,
    prefecture: Mapping[str, Any],
    municipality_aliases: Mapping[str, Sequence[str]],
    county_aliases: Mapping[tuple[str, str], Sequence[str]],
    characters: Mapping[str, str],
) -> _Entry:
    prefecture_name = prefecture["name"]
    names: list[_NameKey] = []
    for text, official in municipality_name_texts(record, municipality_aliases, county_aliases):
        names.append(_name_key(text, official, characters))
        names.append(_name_key(prefecture_name + text, official, characters, prefecture_name))
    kana = [record["nameKana"]]
    romaji = [record["nameRomaji"]]
    if record["county"]:
        kana.append(record["nameKana"][len(record["countyKana"]):])
        romaji.append(record["nameRomaji"][len(record["countyRomaji"]):])
    if record["ward"]:
        kana.append(record["wardKana"])
        romaji.append(record["wardRomaji"])
    kana_keys = _unique(base_form(text) for text in kana)
    romaji_keys = _unique(romaji_form(base_form(text)) for text in romaji)
    kana_prefix, romaji_prefix = prefecture_prefixes(prefecture)
    return _Entry(
        code=record["code"],
        item=item,
        names=tuple(names),
        kana=kana_keys,
        romaji=romaji_keys,
        designated_city=record["municipalityType"] == "designated_city",
        prefecture_code=record["prefectureCode"],
        prefixed_kana=tuple((kana_prefix + key, kana_prefix) for key in kana_keys),
        prefixed_romaji=tuple((romaji_prefix + key, romaji_prefix) for key in romaji_keys),
    )


def _match(query: str, key: str, allow_partial: bool = True) -> Optional[int]:
    if query == key:
        return EXACT
    if key.startswith(query):
        return PREFIX
    if allow_partial and query in key:
        return PARTIAL
    return None


def _match_name(query: str, key: str, prefix: Optional[str]) -> Optional[int]:
    if not query:
        return None
    if prefix is None:
        return _match(query, key)
    # Prefecture-prefixed keys apply only when the query continues past the prefecture name.
    if len(query) > len(prefix) and query.startswith(prefix):
        return _match(query, key, allow_partial=False)
    return None


def query_forms(query: str, characters: Mapping[str, str]) -> tuple[str, str, str]:
    """Normalize a query once into its basic, name, and romaji forms."""
    basic = base_form(query)
    return basic, name_form(basic, characters), romaji_form(basic)


def rank(entry: _Entry, forms: tuple[str, str, str]) -> Optional[tuple[int, int]]:
    """Return the best (match type, stage) of an entry for normalized query forms, or None."""
    basic, variant, romaji = forms
    best: Optional[tuple[int, int]] = None

    def consider(match: Optional[int], stage: int) -> None:
        nonlocal best
        if match is not None and (best is None or (match, stage) < best):
            best = (match, stage)

    for key in entry.names:
        if key.official:
            consider(_match_name(basic, key.basic, key.prefix_basic), BASIC)
            consider(_match_name(variant, key.variant, key.prefix_variant), VARIANT)
        else:
            consider(_match_name(variant, key.variant, key.prefix_variant), ALIAS)
    if basic:
        for kana in entry.kana:
            consider(_match(basic, kana), BASIC)
    if romaji:
        for text in entry.romaji:
            consider(_match(romaji, text), BASIC)
    for key, prefix in entry.prefixed_kana:
        consider(_match_name(basic, key, prefix), BASIC)
    for key, prefix in entry.prefixed_romaji:
        consider(_match_name(romaji, key, prefix), BASIC)
    return best


def search(entries: Sequence[_Entry], query: object, characters: Mapping[str, str],
           limit: Optional[int] = None) -> dict[str, Any]:
    """Return matched items in rank order with the counts described in the design document."""
    ranked: list[tuple[tuple[int, int], str, Any]] = []
    if isinstance(query, str):
        forms = query_forms(query, characters)
        for entry in entries:
            best = rank(entry, forms)
            if best is not None:
                ranked.append((best, entry.code, entry.item))
    ranked.sort(key=lambda value: (value[0], value[1]))
    top = ranked[0][0] if ranked else None
    items = tuple(item for _, _, item in ranked)
    if limit is not None:
        items = items[:max(limit, 0)]
    return {
        "items": items,
        "total_matches": len(ranked),
        "top_match_type": MATCH_TYPES[top[0]] if top else None,
        "top_match_count": sum(1 for value in ranked if value[0] == top) if top else 0,
    }


def check_limit(limit: object) -> Optional[int]:
    """Validate limit before the query is looked at. None means no limit."""
    if limit is None:
        return None
    if isinstance(limit, bool) or not isinstance(limit, int):
        raise TypeError(f"limit must be an int or None, got {type(limit).__name__}")
    if not INT32_MIN <= limit <= INT32_MAX:
        raise ValueError(f"limit must be a signed 32-bit integer, got {limit}")
    return limit


def alias_tables(aliases: Mapping[str, Any]) -> tuple[
    dict[str, tuple[str, ...]], dict[tuple[str, str], tuple[str, ...]], dict[str, str]
]:
    municipalities = {entry["code"]: tuple(entry["names"]) for entry in aliases["municipalities"]}
    counties = {
        (entry["prefectureCode"], entry["county"]): tuple(entry["names"]) for entry in aliases["counties"]
    }
    characters = {entry["from"]: entry["to"] for entry in aliases["characters"]}
    return municipalities, counties, characters


def check_aliases(dataset: Mapping[str, Any], aliases: Mapping[str, Any]) -> list[str]:
    """Return problems in the alias table, checked on expanded and normalized exact-match keys."""
    municipality_aliases, county_aliases, characters = alias_tables(aliases)
    records = dataset["municipalities"]
    prefecture_names = {record["code"]: record["name"] for record in dataset["prefectures"]}
    problems: list[str] = []

    codes = {record["code"] for record in records}
    counties = {(record["prefectureCode"], record["county"]) for record in records if record["county"]}
    problems += [f"unknown municipality code {code}" for code in municipality_aliases if code not in codes]
    problems += [f"unknown county {code} {name}" for code, name in county_aliases if (code, name) not in counties]
    names = "".join(
        record[field] or "" for record in [*records, *dataset["prefectures"]]
        for field in ("name", "county", "city", "ward") if field in record
    )
    problems += [f"character {char} appears in the data" for char in characters if char in names]

    # Normalized exact-match key -> code -> basic forms of that code's official keys.
    index: dict[str, dict[str, set[str]]] = {}
    for record in records:
        texts = municipality_name_texts(record, municipality_aliases, county_aliases)
        official_variants = {
            name_form(base_form(text), characters) for text, official in texts if official
        }
        prefecture = prefecture_names[record["prefectureCode"]]
        for text, official in texts:
            for full in (text, prefecture + text):
                basic = base_form(full)
                variant = name_form(basic, characters)
                if not official and name_form(base_form(text), characters) in official_variants:
                    problems.append(f"alias {text} of {record['code']} equals its official name")
                codes_for_key = index.setdefault(variant, {})
                officials = codes_for_key.setdefault(record["code"], set())
                if official:
                    officials.add(basic)
    for variant, codes_for_key in index.items():
        if len(codes_for_key) < 2:
            continue
        # Allowed only when every code has the key as an official name before name-only steps,
        # like 伊達市 in two prefectures.
        shared = set.intersection(*codes_for_key.values())
        if not shared:
            problems.append(f"key {variant} is shared by {', '.join(sorted(codes_for_key))}")
    return sorted(set(problems))
