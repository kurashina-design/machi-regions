"""Compare data/regions.json with the MIC list of local government codes.

The Ministry of Internal Affairs and Communications (MIC, 総務省) publishes the list of
prefecture and municipality codes as an Excel file at
https://www.soumu.go.jp/denshijiti/code.html. Run this check before moving asOf forward:
every code in the dataset must be in that list with the same name, and the other way round.
A name may differ only when the MIC spelling is registered as a search alias of that code.

    python3 scripts/check_mic_codes.py /tmp/mic-codes.xlsx

Only the standard library is used. Exits with 1 and prints each difference when they differ.
"""

import argparse
import json
from pathlib import Path
import re
import sys
import unicodedata
import xml.etree.ElementTree as ET
from zipfile import ZipFile

MAIN = "{http://schemas.openxmlformats.org/spreadsheetml/2006/main}"
RELATIONSHIPS = "{http://schemas.openxmlformats.org/officeDocument/2006/relationships}"
ROOT = Path(__file__).resolve().parents[1]


def check_digit(code5):
    total = sum(int(digit) * weight for digit, weight in zip(code5, (6, 5, 4, 3, 2)))
    return str((11 - total % 11) % 10)


def read_workbook(path):
    """Return {six-digit code: name} from every sheet. The name is the municipality, or the
    prefecture for a prefecture row."""
    with ZipFile(path) as archive:
        strings = []
        if "xl/sharedStrings.xml" in archive.namelist():
            for item in ET.fromstring(archive.read("xl/sharedStrings.xml")).iter(f"{MAIN}si"):
                # Plain text is si/t, rich text is si/r/t. Skip the phonetic guides in si/rPh.
                texts = item.findall(f"{MAIN}t") + item.findall(f"{MAIN}r/{MAIN}t")
                strings.append("".join(text.text or "" for text in texts))
        workbook = ET.fromstring(archive.read("xl/workbook.xml"))
        links = ET.fromstring(archive.read("xl/_rels/workbook.xml.rels"))
        targets = {link.get("Id"): link.get("Target") for link in links}
        rows = {}
        for sheet in workbook.iter(f"{MAIN}sheet"):
            target = targets[sheet.get(f"{RELATIONSHIPS}id")].lstrip("/")
            name = target if target.startswith("xl/") else f"xl/{target}"
            for row in ET.fromstring(archive.read(name)).iter(f"{MAIN}row"):
                values = []
                for cell in row.findall(f"{MAIN}c"):
                    value = cell.find(f"{MAIN}v")
                    if value is None:
                        values.append("")
                    elif cell.get("t") == "s":
                        values.append(strings[int(value.text)])
                    else:
                        values.append(value.text or "")
                if len(values) >= 3 and re.fullmatch(r"[0-9]{6}", values[0]):
                    rows[values[0]] = values[2] or values[1]
    return rows


def dataset_names(dataset):
    """Return {six-digit code: name} in the form the MIC list uses: municipalities without
    their county, prefectures by their own name."""
    names = {}
    for item in dataset["prefectures"]:
        code5 = item["code"] + "000"
        names[code5 + check_digit(code5)] = item["name"]
    for item in dataset["municipalities"]:
        name = item["name"][len(item["county"] or ""):]
        names[item["code"] + check_digit(item["code"])] = name
    return names


def normalize(name):
    # The MIC list and the ABR may differ only in width or compatibility forms.
    return unicodedata.normalize("NFKC", name).replace("ヶ", "ケ")


def registered_aliases(aliases):
    """Return {six-digit code: names} from the municipality aliases of search-aliases.json."""
    return {
        entry["code"] + check_digit(entry["code"]): set(entry["names"])
        for entry in aliases["municipalities"]
    }


def compare(mic, ours, aliases):
    """Return the differences, and the names that differ only by a registered alias."""
    problems, notes = [], []
    for code in sorted(mic.keys() - ours.keys()):
        problems.append(f"{code} {mic[code]}: in the MIC list only")
    for code in sorted(ours.keys() - mic.keys()):
        problems.append(f"{code} {ours[code]}: in regions.json only")
    for code in sorted(mic.keys() & ours.keys()):
        if normalize(mic[code]) == normalize(ours[code]):
            continue
        # The MIC list writes some names in simpler characters (梼原町 for 檮原町). Accept
        # those only when they are registered aliases, so the name search finds them too.
        if mic[code] in aliases.get(code, ()):
            notes.append(f"{code}: MIC {mic[code]!r} is a registered alias of {ours[code]!r}")
        else:
            problems.append(f"{code}: MIC {mic[code]!r}, regions.json {ours[code]!r}")
    return problems, notes


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("workbook", type=Path, help="the MIC code list (.xlsx)")
    parser.add_argument("--regions", type=Path, default=ROOT / "data" / "regions.json")
    parser.add_argument("--aliases", type=Path, default=ROOT / "data" / "search-aliases.json")
    args = parser.parse_args()

    dataset = json.loads(args.regions.read_text(encoding="utf-8"))
    mic = read_workbook(args.workbook)
    ours = dataset_names(dataset)
    aliases = registered_aliases(json.loads(args.aliases.read_text(encoding="utf-8")))
    problems, notes = compare(mic, ours, aliases)
    for note in notes:
        print(note)
    for problem in problems:
        print(problem)
    if problems:
        print(f"{len(problems)} differences", file=sys.stderr)
        return 1
    print(f"{len(ours)} codes and names match the MIC list (asOf {dataset['asOf']})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
