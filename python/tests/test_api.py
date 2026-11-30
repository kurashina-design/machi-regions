from collections.abc import Mapping
import json
from pathlib import Path
import re
import unittest

import machi_regions
from machi_regions import _search


def snake_case(key):
    return re.sub(r"[A-Z]", lambda match: "_" + match[0].lower(), key)


class ApiTests(unittest.TestCase):
    def test_common_cases(self):
        fixture = Path(__file__).resolve().parents[2] / "tests" / "api-cases.json"
        for case in json.loads(fixture.read_text(encoding="utf-8")):
            name = case["function"]
            with self.subTest(function=name, args=case.get("args"), options=case.get("options")):
                result = getattr(machi_regions, snake_case(name))(
                    *case.get("args", []),
                    **{snake_case(key): value for key, value in case.get("options", {}).items()},
                )
                for check in case["checks"]:
                    value = result
                    for key in check["path"]:
                        if isinstance(value, Mapping):
                            value = value.get(snake_case(key), _MISSING)
                        else:
                            value = value[key]
                    if check.get("missing"):
                        self.assertIs(value, _MISSING)
                    elif "codes" in check:
                        self.assertEqual([item["code"] for item in value], check["codes"], check["path"])
                    else:
                        self.assertEqual(list(value) if isinstance(value, tuple) else value,
                                         check["equals"], check["path"])

    def test_json_compatible_output_uses_shared_camel_case_keys(self):
        fixture = Path(__file__).resolve().parents[2] / "tests" / "api-cases.json"
        for case in json.loads(fixture.read_text(encoding="utf-8")):
            name = case["function"]
            with self.subTest(function=name, args=case.get("args"), options=case.get("options")):
                result = getattr(machi_regions, snake_case(name))(
                    *case.get("args", []),
                    **{snake_case(key): value for key, value in case.get("options", {}).items()},
                )
                converted = machi_regions.to_json_compatible(result)
                self.assertEqual(json.loads(json.dumps(converted, ensure_ascii=False)), converted)
                for check in case["checks"]:
                    value = converted
                    for key in check["path"]:
                        value = value.get(key, _MISSING) if isinstance(value, dict) else value[key]
                    if check.get("missing"):
                        self.assertIs(value, _MISSING)
                    elif "codes" in check:
                        self.assertEqual([item["code"] for item in value], check["codes"], check["path"])
                    else:
                        self.assertEqual(value, check["equals"], check["path"])

    def test_json_compatible_output_is_a_copy(self):
        converted = machi_regions.to_json_compatible(machi_regions.get_prefecture("03"))
        converted["item"]["name"] = "変更"
        self.assertEqual(machi_regions.get_prefecture("03")["item"]["name"], "岩手県")

    def test_json_compatible_keeps_none_and_rejects_other_input(self):
        self.assertIsNone(machi_regions.to_json_compatible(machi_regions.get_municipality("99999")))
        for value in ("03", ["03"], object()):
            with self.assertRaises(TypeError):
                machi_regions.to_json_compatible(value)
        with self.assertRaises(TypeError):
            machi_regions.to_json_compatible({"item": object()})

    def test_prefecture_index_is_read_only(self):
        index = machi_regions.prefectures_by_code()["by_code"]
        self.assertEqual(len(index), 47)
        with self.assertRaises(TypeError):
            index["03"] = None
        with self.assertRaises(TypeError):
            index["03"]["name"] = "変更"

    def test_search_limit_must_be_a_32_bit_int(self):
        for limit in (1.5, 1.0, True, "3", float("nan"), float("inf")):
            with self.subTest(limit=limit), self.assertRaises(TypeError):
                machi_regions.search_municipalities("伊達市", limit=limit)
        for limit in (2147483648, -2147483649):
            with self.subTest(limit=limit), self.assertRaises(ValueError):
                machi_regions.search_municipalities("伊達市", limit=limit)
        self.assertEqual(machi_regions.search_municipalities("伊達市", limit=2147483647)["total_matches"], 2)

    def test_search_checks_options_before_the_query(self):
        with self.assertRaises(TypeError):
            machi_regions.search_municipalities("", limit=1.5)

    def test_search_ignores_non_string_queries(self):
        for query in (None, 3, ["盛岡市"]):
            with self.subTest(query=query):
                self.assertEqual(machi_regions.search_municipalities(query)["items"], ())
                self.assertEqual(machi_regions.search_prefectures(query)["total_matches"], 0)

    def test_search_items_are_the_lookup_items(self):
        item = machi_regions.search_municipalities("盛岡市")["items"][0]
        self.assertIs(item, machi_regions.get_municipality("03201")["item"])

    def test_bundled_search_aliases_pass_the_data_checks(self):
        root = Path(__file__).resolve().parents[2]
        dataset = json.loads((root / "data" / "regions.json").read_text(encoding="utf-8"))
        aliases = json.loads((root / "data" / "search-aliases.json").read_text(encoding="utf-8"))
        self.assertEqual(_search.check_aliases(dataset, aliases), [])

    def test_prefixed_kana_and_romaji_keys_add_no_ties(self):
        # A prefecture-prefixed kana or romaji key must not equal another municipality's
        # unprefixed key, or a query with the prefecture would tie with an unrelated place.
        entries = machi_regions._municipality_entries
        owners = {}
        for entry in entries:
            for key in entry.kana + entry.romaji:
                owners.setdefault(key, set()).add(entry.code)
        for entry in entries:
            for key, _ in entry.prefixed_kana + entry.prefixed_romaji:
                self.assertEqual(owners.get(key, set()) - {entry.code}, set(), key)

    def test_alias_checks_report_new_collisions(self):
        root = Path(__file__).resolve().parents[2]
        dataset = json.loads((root / "data" / "regions.json").read_text(encoding="utf-8"))
        empty = {"municipalities": [], "counties": [], "characters": []}
        cases = {
            # Two aliases that are equal once ヶ and ケ are treated alike.
            "alias and alias": {**empty, "municipalities": [
                {"code": "08208", "names": ["竜ヶ崎市"]}, {"code": "20413", "names": ["竜ケ崎市"]},
            ]},
            # An alias that is another municipality's official name.
            "alias and official": {**empty, "municipalities": [{"code": "08222", "names": ["鹿島市"]}]},
            # A character replacement that makes two official names equal.
            "character": {**empty, "characters": [{"from": "嶋", "to": "島"}]},
            "unknown code": {**empty, "municipalities": [{"code": "99999", "names": ["架空市"]}]},
            "unknown county": {**empty, "counties": [
                {"prefectureCode": "40", "county": "架空郡", "names": ["仮空郡"]},
            ]},
            "same as official": {**empty, "municipalities": [{"code": "14207", "names": ["茅ケ崎市"]}]},
        }
        for name, aliases in cases.items():
            with self.subTest(name):
                self.assertNotEqual(_search.check_aliases(dataset, aliases), [])
        self.assertEqual(_search.check_aliases(dataset, empty), [])


_MISSING = object()
