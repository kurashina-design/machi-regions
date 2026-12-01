import assert from "node:assert/strict";
import test from "node:test";
import * as regions from "@kurashina-design/machi-regions";
import { Client, InMemoryTransport } from "@modelcontextprotocol/client";
import { StdioClientTransport } from "@modelcontextprotocol/client/stdio";
import { ATTRIBUTION, INTERNAL_ERROR, VERSION, createMcpServer } from "../dist/server.js";
import { readFileSync } from "node:fs";

async function connected(api, versionNegotiation) {
  const server = createMcpServer(api);
  const client = new Client(
    { name: "machi-regions-mcp-test", version: "0.0.0" },
    versionNegotiation ? { versionNegotiation } : undefined,
  );
  const [clientTransport, serverTransport] = InMemoryTransport.createLinkedPair();
  await Promise.all([server.connect(serverTransport), client.connect(clientTransport)]);
  return { server, client };
}

async function close(pair) {
  await pair.client.close();
  await pair.server.close();
}

function parsed(result) {
  assert.equal(result.isError, undefined);
  assert.deepEqual(JSON.parse(result.content[0].text), result.structuredContent);
  assert.equal(result.structuredContent.attribution, ATTRIBUTION);
  return result.structuredContent;
}

test("lists six strict, read-only tools and exposes instructions", async () => {
  const pair = await connected(regions);
  try {
    assert.match(pair.client.getInstructions(), /search_municipalities/);
    const { tools } = await pair.client.listTools();
    assert.deepEqual(tools.map(({ name }) => name), [
      "search_municipalities", "search_prefectures", "get_municipality",
      "get_prefecture", "list_municipalities", "list_prefectures",
    ]);
    for (const tool of tools) {
      assert.equal(tool.inputSchema.additionalProperties, false);
      assert.equal(tool.annotations.readOnlyHint, true);
      assert.equal(tool.annotations.idempotentHint, true);
      assert.equal(tool.annotations.openWorldHint, false);
      assert.ok(tool.outputSchema);
    }
  } finally {
    await close(pair);
  }
});

test("returns searches, lookups, and compact lists as text and structured content", async () => {
  const pair = await connected(regions);
  try {
    const municipalitySearch = parsed(await pair.client.callTool({
      name: "search_municipalities", arguments: { query: "粕屋郡", prefectureCode: "40" },
    }));
    assert.equal(municipalitySearch.items[0].county, "糟屋郡");
    assert.equal(municipalitySearch.items.length <= 20, true);

    const prefectureSearch = parsed(await pair.client.callTool({
      name: "search_prefectures", arguments: { query: "Iwate" },
    }));
    assert.equal(prefectureSearch.items[0].code, "03");

    const municipality = parsed(await pair.client.callTool({
      name: "get_municipality", arguments: { code: "03201" },
    }));
    assert.equal(municipality.item.name, "盛岡市");

    const prefecture = parsed(await pair.client.callTool({
      name: "get_prefecture", arguments: { code: "03" },
    }));
    assert.equal(prefecture.item.name, "岩手県");

    const municipalities = parsed(await pair.client.callTool({
      name: "list_municipalities", arguments: { prefectureCode: "01" },
    }));
    assert.equal(Object.keys(municipalities.items[0]).sort().join(","), "code,municipalityType,name,nameKana");
    assert.equal(Buffer.byteLength(JSON.stringify(municipalities)) < 30_000, true);

    const prefectures = parsed(await pair.client.callTool({ name: "list_prefectures", arguments: {} }));
    assert.equal(prefectures.items.length, 47);
  } finally {
    await close(pair);
  }
});

test("returns null lookups with provenance", async () => {
  const pair = await connected(regions);
  try {
    for (const [name, code] of [["get_municipality", "99999"], ["get_prefecture", "99"]]) {
      const value = parsed(await pair.client.callTool({ name, arguments: { code } }));
      assert.equal(value.item, null);
      assert.ok(value.source.publisher);
      assert.match(value.source.lastModified, /^\d{4}-\d{2}-\d{2}$/);
      assert.match(value.asOf, /^\d{4}-\d{2}-\d{2}$/);
    }
  } finally {
    await close(pair);
  }
});

test("rejects unknown arguments and invalid limits for every tool", async () => {
  const pair = await connected(regions);
  try {
    const calls = [
      ["search_municipalities", { query: "盛岡市", extra: true }],
      ["search_prefectures", { query: "岩手", extra: true }],
      ["get_municipality", { code: "03201", extra: true }],
      ["get_prefecture", { code: "03", extra: true }],
      ["list_municipalities", { prefectureCode: "03", extra: true }],
      ["list_prefectures", { extra: true }],
    ];
    for (const [name, args] of calls) {
      const result = await pair.client.callTool({ name, arguments: args });
      assert.equal(result.isError, true, name);
      assert.match(result.content[0].text, /Input validation error/);
    }
    for (const [name, args, hint] of [
      ["get_municipality", { code: 3201 }, /five-digit string including any leading zero/],
      ["get_prefecture", { code: 3 }, /two-digit string including any leading zero/],
      ["list_municipalities", { prefectureCode: 1 }, /two-digit string including any leading zero/],
      ["search_municipalities", { query: 1 }, /string of 1 to 100 characters/],
    ]) {
      const result = await pair.client.callTool({ name, arguments: args });
      assert.equal(result.isError, true, name);
      assert.match(result.content[0].text, hint, name);
    }
    const tooLarge = await pair.client.callTool({
      name: "search_municipalities", arguments: { query: "市", limit: 101 },
    });
    assert.equal(tooLarge.isError, true);
  } finally {
    await close(pair);
  }
});

test("redacts unexpected exceptions and logs them only to stderr", async () => {
  const secret = "/private/internal/path";
  const originalError = console.error;
  const stderr = [];
  console.error = (...values) => stderr.push(values.join(" "));
  const pair = await connected({ ...regions, searchPrefectures() { throw new Error(secret); } });
  try {
    const result = await pair.client.callTool({ name: "search_prefectures", arguments: { query: "岩手" } });
    assert.equal(result.isError, true);
    assert.equal(result.content[0].text, INTERNAL_ERROR);
    assert.equal(JSON.stringify(result).includes(secret), false);
    assert.equal(stderr.some((line) => line.includes(secret)), true);
  } finally {
    console.error = originalError;
    await close(pair);
  }
});

test("serves both legacy and modern protocol eras over stdio", async () => {
  for (const [expectedEra, versionNegotiation] of [
    ["legacy", { mode: "legacy" }],
    ["modern", { mode: { pin: "2026-07-28" } }],
  ]) {
    const client = new Client(
      { name: "machi-regions-mcp-stdio-test", version: "0.0.0" },
      { versionNegotiation },
    );
    const transport = new StdioClientTransport({
      command: process.execPath,
      args: [new URL("../dist/index.js", import.meta.url).pathname],
      stderr: "pipe",
    });
    try {
      await client.connect(transport);
      assert.equal(client.getProtocolEra(), expectedEra);
      assert.match(client.getInstructions(), /leading zeros/);
      const value = parsed(await client.callTool({ name: "get_prefecture", arguments: { code: "13" } }));
      assert.equal(value.item.name, "東京都");
    } finally {
      await client.close();
    }
  }
});

test("reports one version across package.json, server.json, and serverInfo", async () => {
  const packageJson = JSON.parse(readFileSync(new URL("../package.json", import.meta.url), "utf8"));
  const serverJson = JSON.parse(readFileSync(new URL("../../server.json", import.meta.url), "utf8"));
  assert.equal(VERSION, packageJson.version);
  assert.equal(serverJson.name, packageJson.mcpName);
  assert.equal(serverJson.version, packageJson.version);
  const npmPackages = serverJson.packages.filter((entry) => entry.registryType === "npm");
  assert.equal(npmPackages.length, 1);
  assert.equal(npmPackages[0].identifier, packageJson.name);
  assert.equal(npmPackages[0].version, packageJson.version);
  const pair = await connected(regions);
  try {
    assert.equal(pair.client.getServerVersion().version, packageJson.version);
  } finally {
    await close(pair);
  }
});
