#!/usr/bin/env python3
"""Check that every package and install example uses the same version.

machi-regions releases the Node.js, Python and Java packages and the MCP server together
under one version number. Run this before a release; CI and the release workflow run it too.

    python3 scripts/check_versions.py            # check, and print the version
    python3 scripts/check_versions.py --tag REF  # also require REF to be refs/tags/v<version>
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


def all_matches(pattern, path):
    found = re.findall(pattern, read(path), re.MULTILINE)
    if not found:
        raise ValueError(f"No version found in {path} for {pattern}")
    return found


def collect():
    core = json.loads(read("nodejs/package.json"))
    lock = json.loads(read("nodejs/package-lock.json"))
    mcp = json.loads(read("mcp/package.json"))
    server = json.loads(read("server.json"))
    versions = {
        "nodejs/package.json": core["version"],
        "nodejs/package-lock.json": lock["version"],
        "nodejs/package-lock.json (packages)": lock["packages"][""]["version"],
        "mcp/package.json": mcp["version"],
        "mcp/package.json (dependency on the core package)": mcp["dependencies"][core["name"]],
        "python/pyproject.toml": all_matches(r'^version = "([^"]+)"', "python/pyproject.toml")[0],
        "java/pom.xml": all_matches(
            r"<artifactId>machi-regions</artifactId>\s*<version>([^<]+)</version>", "java/pom.xml")[0],
        "server.json": server["version"],
    }
    for number, package in enumerate(server["packages"], 1):
        versions[f"server.json (package {number})"] = package["version"]
    # Install examples and build commands that name the version.
    examples = {
        "README.md": r"machi-regions-([0-9][^/\"]*?)\.jar",
        "java/README.md": r"<version>([^<]+)</version>|machi-regions-([0-9][^`]*?)\.jar",
        "README.ja.md": r"machi-regions-([0-9][^/\"]*?)\.jar",
        "java/README.ja.md": r"<version>([^<]+)</version>|machi-regions-([0-9][^`]*?)\.jar",
        "site/content/en/docs/1.getting-started.md": r"<version>([^<]+)</version>",
        "site/content/ja/docs/1.getting-started.md": r"<version>([^<]+)</version>",
        "site/app/pages/index.vue": r"<version>([^<]+)</version>",
    }
    for path, pattern in examples.items():
        for number, match in enumerate(all_matches(pattern, path), 1):
            value = next(part for part in match if part) if isinstance(match, tuple) else match
            versions[f"{path} (example {number})"] = value
    return versions


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--tag", metavar="REF", help="a Git ref such as $GITHUB_REF that must be refs/tags/v<version>")
    args = parser.parse_args()

    versions = collect()
    expected = versions["nodejs/package.json"]
    mismatched = {path: value for path, value in versions.items() if value != expected}
    if mismatched:
        lines = [f"Expected version {expected} everywhere, but found:"]
        lines += [f"  {path}: {value}" for path, value in sorted(mismatched.items())]
        print("\n".join(lines), file=sys.stderr)
        return 1
    if args.tag is not None and args.tag != f"refs/tags/v{expected}":
        print(f"Run the release from the tag v{expected}, not {args.tag}.", file=sys.stderr)
        return 1
    print(f"All {len(versions)} version references are {expected}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
