"""Verify bundled region data, search aliases, license files, and metadata needed by package consumers."""

import argparse
import fnmatch
import json
from pathlib import Path
import tarfile
from zipfile import ZipFile


ROOT = Path(__file__).resolve().parents[1]
SHARED_DATA = ROOT / "data" / "regions.json"
SHARED_ALIASES = ROOT / "data" / "search-aliases.json"
LICENSE_EXPRESSION = "Apache-2.0 AND LicenseRef-PDL-1.0"

# Repository files that each package must contain unchanged, by archive member pattern.
BUNDLED_DOCUMENTS = {
    ".tgz": {
        "package/LICENSE": "LICENSE",
        "package/LICENSING.md": "LICENSING.md",
        "package/NOTICE": "NOTICE",
    },
    ".whl": {
        "machi_regions/NOTICE": "NOTICE",
        "machi_regions-*.dist-info/licenses/LICENSE": "LICENSE",
        "machi_regions-*.dist-info/licenses/LICENSING.md": "LICENSING.md",
        "machi_regions-*.dist-info/licenses/NOTICE": "NOTICE",
    },
    ".jar": {
        "META-INF/LICENSE": "LICENSE",
        "META-INF/LICENSING.md": "LICENSING.md",
        "META-INF/NOTICE": "NOTICE",
    },
}


def find_member(names, pattern):
    matches = fnmatch.filter(names, pattern)
    if len(matches) != 1:
        raise SystemExit(f"Expected one archive member matching {pattern}, found {len(matches)}")
    return matches[0]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("package", type=Path)
    package = parser.parse_args().package
    if package.suffix not in BUNDLED_DOCUMENTS:
        parser.error(f"Unsupported package format: {package.name}")
    expected = SHARED_DATA.read_bytes()
    expected_aliases = SHARED_ALIASES.read_bytes()

    if package.suffix == ".tgz":
        with tarfile.open(package, "r:gz") as archive:
            names = archive.getnames()

            def read(name):
                stream = archive.extractfile(name)
                if stream is None:
                    raise SystemExit(f"{package.name}: {name} is not a readable file")
                with stream:
                    return stream.read()

            for declaration in ("package/dist/src/index.d.ts", "package/dist/src/types.d.ts"):
                if declaration not in names:
                    raise SystemExit(f"The npm package is missing {declaration}")
            # TypeScript reformats imported JSON when emitting it.
            data_matches = json.loads(read("package/dist/data/regions.json")) == json.loads(expected)
            aliases_match = json.loads(read("package/dist/data/search-aliases.json")) == json.loads(expected_aliases)
            manifest = json.loads(read("package/package.json"))
            if manifest.get("license") != LICENSE_EXPRESSION:
                raise SystemExit(f"{package.name}: package.json license is {manifest.get('license')!r}")
            documents = {pattern: read(find_member(names, pattern))
                         for pattern in BUNDLED_DOCUMENTS[".tgz"]}
    else:
        with ZipFile(package) as archive:
            names = archive.namelist()
            if package.suffix == ".whl":
                if "machi_regions/py.typed" not in names:
                    raise SystemExit("The wheel is missing machi_regions/py.typed")
                data_matches = archive.read("machi_regions/regions.json") == expected
                aliases_match = archive.read("machi_regions/search-aliases.json") == expected_aliases
                metadata = archive.read(find_member(names, "machi_regions-*.dist-info/METADATA"))
                if f"License-Expression: {LICENSE_EXPRESSION}".encode() not in metadata.splitlines():
                    raise SystemExit(f"{package.name}: METADATA lacks License-Expression: {LICENSE_EXPRESSION}")
            else:
                data_matches = archive.read("jp/kurashina/machiregions/regions.json") == expected
                aliases_match = archive.read("jp/kurashina/machiregions/search-aliases.json") == expected_aliases
            documents = {pattern: archive.read(find_member(names, pattern))
                         for pattern in BUNDLED_DOCUMENTS[package.suffix]}

    for pattern, source in BUNDLED_DOCUMENTS[package.suffix].items():
        if documents[pattern] != (ROOT / source).read_bytes():
            raise SystemExit(f"{package.name}: {pattern} differs from the repository {source}")
    if not data_matches:
        raise SystemExit(f"{package.name}: bundled regions.json differs from the shared dataset")
    if not aliases_match:
        raise SystemExit(f"{package.name}: bundled search-aliases.json differs from the shared table")
    print(f"{package.name}: bundled regions.json, search-aliases.json, license files, and NOTICE "
          "match the repository")


if __name__ == "__main__":
    main()
