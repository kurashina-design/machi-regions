# Changelog

[日本語](CHANGELOG.ja.md)

All notable changes to machi-regions are recorded here. The Node.js, Python and Java packages and
the MCP server are released together under the same version number.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow
[Semantic Versioning](https://semver.org/):

- **Major**: changes that break the API.
- **Minor**: new features and data updates, such as mergers, splits, renamed municipalities,
  changed types, representative points and search aliases. This includes removing a code when
  municipalities merge. Data updates list every code that was added, removed or renamed.
- **Patch**: bug fixes that do not change the data.

The date of the data is given by `asOf` and `source.lastModified` in every response, not by the
version number.

## [1.0.0] - Unreleased

The first release.

### Added

- Libraries for Node.js 22+ (`@kurashina-design/machi-regions`), Python 3.11+ (`machi-regions`)
  and Java 8+ (`jp.kurashina:machi-regions`) with the same API in each language. They bundle the
  data and make no network calls.
- 47 prefectures and 1,918 municipalities and wards of designated cities, with two-digit and
  five-digit codes as strings, names, katakana readings, romanized names, municipality types and
  representative points (latitude and longitude, JGD2011).
- List prefectures, a prefecture's municipalities (optionally without the designated cities
  themselves) and a prefecture with its municipalities; look up a prefecture or a municipality by
  code; get a read-only map of prefectures by code.
- Name search for prefectures and municipalities by name, katakana reading or romanized name,
  with a prefecture prefix, common variant spellings, a prefecture filter and a limit. Results
  report the total matches and the type and count of the best matches, so ambiguous names such as
  伊達市 can be handled safely.
- Source attribution in every response (`source`, including `processedBy` and `lastModified`)
  and the date the data was checked (`asOf`).
- Conversion to JSON with the same camelCase fields in every language.
- A local MCP server (`@kurashina-design/machi-regions-mcp`, command `machi-regions-mcp`) with six
  tools over stdio: `search_municipalities`, `search_prefectures`, `get_municipality`,
  `get_prefecture`, `list_municipalities` and `list_prefectures`.

### Data

- Built from the prefecture and municipality masters and their position extensions of the
  Digital Agency's Address Base Registry, last modified 2024-03-12, and checked against the
  latest Address Base Registry files and the Ministry of Internal Affairs and Communications'
  list of local government codes on 2026-12-02 (`asOf`).

### License

- Code under the Apache License 2.0; bundled data under the Public Data License 1.0
  (`Apache-2.0 AND LicenseRef-PDL-1.0`). See `LICENSING.md` and `NOTICE`.

[1.0.0]: https://github.com/kurashina-design/machi-regions/releases/tag/v1.0.0
