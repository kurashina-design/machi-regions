"""Generate the shared regional dataset from nationwide ABR archives."""

import argparse
import csv
from datetime import date
import hashlib
import io
import json
from pathlib import Path
import re
from zipfile import ZipFile


CATALOG = "https://dataset.address-br.digital.go.jp/"
TERMS = "https://www.digital.go.jp/policies/base_registry_address_tos"
POSITION_SRID = "EPSG:6668"


def read_master(path, kind, dataset, last_modified, required):
    filename = f"mt_{kind}_all.csv"
    with ZipFile(path) as archive:
        content = archive.read(filename)
    reader = csv.DictReader(io.StringIO(content.decode("utf-8-sig"), newline=""))
    if not set(required) <= set(reader.fieldnames or ()):
        raise ValueError(f"{filename}: required columns are missing")
    rows = []
    for row in reader:
        if None in row or any(row[field] is None for field in required):
            raise ValueError(f"{filename}:{reader.line_num}: malformed row")
        rows.append(row)
    return rows, {
        "publisher": "デジタル庁",
        "dataset": f"アドレス・ベース・レジストリ {dataset}",
        "url": CATALOG,
        "downloadUrl": f"https://data.address-br.digital.go.jp/mt_{kind}/{filename}.zip",
        "license": "PDL-1.0",
        "termsUrl": TERMS,
        "processedBy": "kurashina-design",
        "lastModified": last_modified.isoformat(),
        "csvSha256": hashlib.sha256(content).hexdigest(),
    }


def validate_code(code):
    if not re.fullmatch(r"[0-9]{6}", code):
        raise ValueError(f"Invalid local government code: {code!r}")
    total = sum(int(digit) * weight for digit, weight in zip(code[:5], (6, 5, 4, 3, 2)))
    if int(code[-1]) != (11 - total % 11) % 10:
        raise ValueError(f"Invalid check digit: {code}")


def read_positions(path, kind, name, last_modified, code_length):
    rows, source = read_master(
        path, kind, f"{name}位置参照拡張", last_modified,
        ("lg_code", "rep_lat", "rep_lon", "rep_srid"),
    )
    positions = {}
    for row in rows:
        code = row["lg_code"]
        validate_code(code)
        short_code = code[:code_length]
        if short_code in positions or (code[2:5] == "000") != (code_length == 2):
            raise ValueError(f"Invalid or duplicate position code: {code}")

        latitude, longitude = row["rep_lat"].strip(), row["rep_lon"].strip()
        if not latitude or not longitude:
            positions[short_code] = (None, None)
            continue

        if row["rep_srid"] != POSITION_SRID:
            raise ValueError(f"Unexpected position CRS for {code}: {row['rep_srid']!r}")
        latitude, longitude = float(latitude), float(longitude)
        if not (-90 <= latitude <= 90 and -180 <= longitude <= 180):
            raise ValueError(f"Invalid coordinates: {code}")
        positions[short_code] = (latitude, longitude)

    return positions, {**source, "crs": POSITION_SRID}


def is_active(row, as_of):
    start = date.fromisoformat(row["efct_date"])
    end = date.fromisoformat(row["ablt_date"]) if row["ablt_date"] else None
    return start <= as_of and (end is None or as_of < end)


def generate(pref_rows, city_rows, as_of):
    prefectures = {}
    for row in pref_rows:
        if not is_active(row, as_of):
            continue
        code = row["lg_code"]
        validate_code(code)
        pref_code = code[:2]
        if code[2:5] != "000" or pref_code in prefectures or not row["pref"]:
            raise ValueError(f"Invalid or duplicate prefecture: {code}")
        if not row["pref_kana"].strip() or not row["pref_roma"].strip():
            raise ValueError(f"Missing prefecture reading or romanization: {code}")
        prefectures[pref_code] = {
            "code": pref_code,
            "name": row["pref"],
            "nameKana": row["pref_kana"],
            "nameRomaji": row["pref_roma"],
        }

    if set(prefectures) != {f"{code:02d}" for code in range(1, 48)}:
        raise ValueError("Expected all 47 prefectures")

    municipalities = {}
    cities = set()
    for row in city_rows:
        if not is_active(row, as_of):
            continue
        code = row["lg_code"]
        validate_code(code)
        short_code, pref_code = code[:5], code[:2]
        county, city, ward = row["county"], row["city"], row["ward"]
        if (
            short_code in municipalities
            or short_code[2:] == "000"
            or pref_code not in prefectures
            or prefectures[pref_code]["name"] != row["pref"]
            or not city
            or (county and ward)
        ):
            raise ValueError(f"Invalid or duplicate municipality: {code}")

        parts = ("county", "city", "ward")
        for part in parts:
            for suffix in ("kana", "roma"):
                if bool(row[part]) != bool(row[f"{part}_{suffix}"].strip()):
                    raise ValueError(f"Inconsistent {part}_{suffix}: {code}")

        municipalities[short_code] = {
            "code": short_code,
            "prefectureCode": pref_code,
            "name": county + city + ward,
            "nameKana": "".join(row[f"{part}_kana"] for part in parts if row[part]),
            "nameRomaji": " ".join(row[f"{part}_roma"] for part in parts if row[part]),
            "county": county or None,
            "countyKana": row["county_kana"] if county else None,
            "countyRomaji": row["county_roma"] if county else None,
            "city": city,
            "cityKana": row["city_kana"],
            "cityRomaji": row["city_roma"],
            "ward": ward or None,
            "wardKana": row["ward_kana"] if ward else None,
            "wardRomaji": row["ward_roma"] if ward else None,
        }
        if not county and not ward:
            cities.add((pref_code, city))

    if {item["prefectureCode"] for item in municipalities.values()} != set(prefectures):
        raise ValueError("Expected municipalities in all 47 prefectures")
    for item in municipalities.values():
        if item["ward"] and (item["prefectureCode"], item["city"]) not in cities:
            raise ValueError(f"Missing parent city for ward: {item['code']}")

    return {
        "prefectures": [prefectures[code] for code in sorted(prefectures)],
        "municipalities": classify_municipalities(
            [municipalities[code] for code in sorted(municipalities)]
        ),
    }


def classify_municipalities(items):
    cities_with_wards = {
        (item["prefectureCode"], item["city"]) for item in items if item["ward"]
    }
    classified = []
    for item in items:
        if item["ward"]:
            kind = "designated_city_ward"
        elif not item["county"] and (item["prefectureCode"], item["city"]) in cities_with_wards:
            kind = "designated_city"
        elif "13101" <= item["code"] <= "13123":
            kind = "special_ward"
        elif item["city"].endswith("町"):
            kind = "town"
        elif item["city"].endswith("村"):
            kind = "village"
        elif item["city"].endswith("市"):
            kind = "city"
        else:
            raise ValueError(f"Unknown municipality type: {item['code']}")
        classified.append({"municipalityType": kind, **item})
    return classified


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--pref", type=Path, required=True)
    parser.add_argument("--city", type=Path, required=True)
    parser.add_argument("--pref-last-modified", type=date.fromisoformat, required=True)
    parser.add_argument("--city-last-modified", type=date.fromisoformat, required=True)
    parser.add_argument("--pref-pos", type=Path)
    parser.add_argument("--city-pos", type=Path)
    parser.add_argument("--pref-pos-last-modified", type=date.fromisoformat)
    parser.add_argument("--city-pos-last-modified", type=date.fromisoformat)
    parser.add_argument("--as-of", type=date.fromisoformat, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()

    shared_columns = ("lg_code", "pref", "efct_date", "ablt_date")
    pref_rows, pref_source = read_master(
        args.pref, "pref", "都道府県マスター", args.pref_last_modified,
        shared_columns + ("pref_kana", "pref_roma"),
    )
    city_rows, city_source = read_master(
        args.city, "city", "市区町村マスター", args.city_last_modified,
        shared_columns + (
            "county", "county_kana", "county_roma",
            "city", "city_kana", "city_roma",
            "ward", "ward_kana", "ward_roma",
        ),
    )
    data = {
        "asOf": args.as_of.isoformat(),
        "sources": {"prefectures": pref_source, "municipalities": city_source},
        **generate(pref_rows, city_rows, args.as_of),
    }
    for key, kind, name, path, modified, code_length in (
        ("prefectures", "pref_pos", "都道府県マスター", args.pref_pos, args.pref_pos_last_modified, 2),
        ("municipalities", "city_pos", "市区町村マスター", args.city_pos, args.city_pos_last_modified, 5),
    ):
        if (path is None) != (modified is None):
            parser.error(f"--{kind.replace('_', '-')} and its last-modified date must be supplied together")
        positions = {}
        if path is not None:
            positions, source = read_positions(path, kind, name, modified, code_length)
            data["sources"][f"{key}Position"] = source
        for item in data[key]:
            item["latitude"], item["longitude"] = positions.get(item["code"], (None, None))

    with args.output.open("w", encoding="utf-8", newline="\n") as output:
        output.write(json.dumps(data, ensure_ascii=False, indent=2) + "\n")


if __name__ == "__main__":
    main()
