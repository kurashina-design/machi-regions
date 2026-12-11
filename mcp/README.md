# machi-regions MCP server

[日本語](https://github.com/kurashina-design/machi-regions/blob/main/mcp/README.ja.md)

An offline MCP server for accurate Japanese prefecture and municipality lookup and name search, backed by the Address Base Registry data bundled with `machi-regions`. It searches prefectures, municipalities and wards of designated cities by code, name, reading or romanized name, and makes no network calls while it runs.

## Setup

```json
{
  "mcpServers": {
    "machi-regions": {
      "command": "npx",
      "args": ["-y", "@kurashina-design/machi-regions-mcp"]
    }
  }
}
```

In Claude Code:

```bash
claude mcp add machi-regions -- npx -y @kurashina-design/machi-regions-mcp
```

The first run needs the network to download the package. Without a network, install it globally first and register the command.

```bash
npm install -g @kurashina-design/machi-regions-mcp
claude mcp add machi-regions -- machi-regions-mcp
```

Node.js 22 or later.

## Tools

- `search_municipalities`: search municipalities and wards by name, reading or romanized name
- `search_prefectures`: search prefectures by name, reading or romanized name
- `get_municipality`: get one municipality or ward by its five-digit code
- `get_prefecture`: get one prefecture by its two-digit code
- `list_municipalities`: list the municipalities and wards of a prefecture
- `list_prefectures`: list the 47 prefectures

Queries are 1 to 100 characters. The `limit` of `search_municipalities` is 1 to 100 and defaults to 20. Pass codes as strings with leading zeros. Every result carries its source and an attribution line to show with the data.

## Data and license

The code is under the Apache License 2.0, and the bundled data under the Public Data License 1.0 (PDL1.0). See `LICENSING.md` and `NOTICE` in the package or the [repository](https://github.com/kurashina-design/machi-regions).
