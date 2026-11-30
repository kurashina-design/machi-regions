import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { createRequire } from "node:module";
import { dirname, join } from "node:path";
import { Client } from "@modelcontextprotocol/client";
import { StdioClientTransport } from "@modelcontextprotocol/client/stdio";

const require = createRequire(import.meta.url);
const coreEntry = require.resolve("@kurashina-design/machi-regions");
const corePackage = JSON.parse(readFileSync(join(dirname(coreEntry), "..", "..", "package.json"), "utf8"));
const mcpPackage = require("@kurashina-design/machi-regions-mcp/package.json");
assert.equal(corePackage.version, mcpPackage.version);
assert.equal(mcpPackage.dependencies["@kurashina-design/machi-regions"], mcpPackage.version);

for (const [expectedEra, versionNegotiation] of [
  ["legacy", { mode: "legacy" }],
  ["modern", { mode: { pin: "2026-07-28" } }],
]) {
  const client = new Client({ name: "package-smoke", version: "0.0.0" }, { versionNegotiation });
  const serverEntry = require.resolve("@kurashina-design/machi-regions-mcp/dist/index.js");
  const transport = new StdioClientTransport({
    command: process.execPath,
    args: [serverEntry],
    stderr: "pipe",
  });
  try {
    await client.connect(transport);
    assert.equal(client.getProtocolEra(), expectedEra);
    assert.match(client.getInstructions(), /search_municipalities/);
    const result = await client.callTool({
      name: "search_municipalities",
      arguments: { query: "盛岡市", prefectureCode: "03" },
    });
    assert.equal(result.isError, undefined);
    assert.equal(result.structuredContent.items[0].code, "03201");
    assert.deepEqual(JSON.parse(result.content[0].text), result.structuredContent);
  } finally {
    await client.close();
  }
}
