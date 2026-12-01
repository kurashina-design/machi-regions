import {
  getMunicipality,
  getPrefecture,
  listMunicipalities,
  listPrefectures,
  searchMunicipalities,
  searchPrefectures,
} from "@kurashina-design/machi-regions";
import { McpServer } from "@modelcontextprotocol/server";
import { createRequire } from "node:module";
import * as z from "zod/v4";

// The package.json next to dist/ is always included in the npm package, so the server reports the installed version.
export const VERSION: string = (createRequire(import.meta.url)("../package.json") as { version: string }).version;
export const ATTRIBUTION = "出典: デジタル庁「アドレス・ベース・レジストリ」（Kurashina Design が machi-regions で加工）";
export const INTERNAL_ERROR = "Internal error in machi-regions-mcp. Please report it with the tool name and arguments.";

const instructions = `Use search_municipalities when starting from a Japanese place name. Only treat the first search result as a unique answer when topMatchType is "exact" and topMatchCount is 1; otherwise ask the user or narrow the search with prefectureCode. Codes are strings with leading zeros. If a search has no matches, try a prefecture or county prefix, kana, or another spelling. When using the data in an answer, include the supplied attribution. asOf is the date the bundled data was checked against the latest Address Base Registry and the official code list of Japan's Ministry of Internal Affairs and Communications; source.lastModified is the date of the original file.`;

const sourceSchema = z.strictObject({
  publisher: z.string(), dataset: z.string(), url: z.string(), license: z.string(), processedBy: z.string(),
  lastModified: z.string(),
});
const prefectureSchema = z.strictObject({
  code: z.string(), name: z.string(), nameKana: z.string(), nameRomaji: z.string(),
  latitude: z.number().nullable(), longitude: z.number().nullable(),
});
const municipalitySchema = z.strictObject({
  code: z.string(), prefectureCode: z.string(), name: z.string(), nameKana: z.string(), nameRomaji: z.string(),
  municipalityType: z.enum(["city", "town", "village", "designated_city", "designated_city_ward", "special_ward"]),
  county: z.string().nullable(), countyKana: z.string().nullable(), countyRomaji: z.string().nullable(),
  city: z.string(), cityKana: z.string(), cityRomaji: z.string(),
  ward: z.string().nullable(), wardKana: z.string().nullable(), wardRomaji: z.string().nullable(),
  town: z.string().nullable(), townKana: z.string().nullable(), townRomaji: z.string().nullable(),
  latitude: z.number().nullable(), longitude: z.number().nullable(),
});
const municipalityListItemSchema = municipalitySchema.pick({
  code: true, name: true, nameKana: true, municipalityType: true,
});
const matchFields = {
  totalMatches: z.number().int().nonnegative(),
  topMatchType: z.enum(["exact", "prefix", "partial"]).nullable(),
  topMatchCount: z.number().int().nonnegative(),
};
const provenanceFields = { source: sourceSchema, asOf: z.string(), attribution: z.string() };

const code2 = z.string({ error: "Use a two-digit string including any leading zero, for example \"03\"." }).regex(/^[0-9]{2}$/, "Use a two-digit string including any leading zero, for example \"03\".");
const code5 = z.string({ error: "Use a five-digit string including any leading zero, for example \"03201\"." }).regex(/^[0-9]{5}$/, "Use a five-digit string including any leading zero, for example \"03201\".");
const query = z.string({ error: "Enter the name as a string of 1 to 100 characters." }).min(1, "Enter 1 to 100 characters.").max(100, "Enter no more than 100 characters.");
const annotations = { readOnlyHint: true, idempotentHint: true, openWorldHint: false } as const;

type Api = {
  getMunicipality: typeof getMunicipality;
  getPrefecture: typeof getPrefecture;
  listMunicipalities: typeof listMunicipalities;
  listPrefectures: typeof listPrefectures;
  searchMunicipalities: typeof searchMunicipalities;
  searchPrefectures: typeof searchPrefectures;
};

const defaultApi: Api = {
  getMunicipality, getPrefecture, listMunicipalities, listPrefectures, searchMunicipalities, searchPrefectures,
};

function success(value: Record<string, unknown>) {
  return { structuredContent: value, content: [{ type: "text" as const, text: JSON.stringify(value) }] };
}

function guarded<T extends object>(toolName: string, handler: (args: T) => Record<string, unknown>) {
  return async (args: T) => {
    try {
      return success(handler(args));
    } catch (error) {
      console.error(`[${toolName}]`, error);
      return { isError: true as const, content: [{ type: "text" as const, text: INTERNAL_ERROR }] };
    }
  };
}

export function createMcpServer(api: Api = defaultApi): McpServer {
  const server = new McpServer(
    { name: "machi-regions", version: VERSION, title: "machi-regions（日本の都道府県・市区町村）" },
    { instructions },
  );

  server.registerTool("search_municipalities", {
    title: "市区町村を名前で検索 / Search municipalities",
    description: "Search Japanese municipalities (cities, towns, villages, and wards) by name, kana, or romaji. Accepts values such as \"紫波町\", \"岩手県紫波町\", \"しわちょう\", \"Shiwa-cho\", or \"Iwate-ken Shiwa-cho\", and variants such as \"粕屋郡\". A romaji prefecture needs its suffix (-ken, -to, -fu), as in \"Tokyo-to Fuchu-shi\". Several municipalities can share a name. Only use the first item as a unique answer when topMatchType is exact and topMatchCount is 1.",
    inputSchema: z.strictObject({
      query: query.describe("Name, kana, or romaji; 1 to 100 characters."),
      prefectureCode: code2.optional().describe("Optional two-digit prefecture code including a leading zero, for example \"03\"."),
      excludeDesignatedCities: z.boolean().optional().describe("Set true to omit designated-city parent entries while retaining their wards."),
      limit: z.number().int().min(1).max(100).default(20).describe("Maximum result count, an integer from 1 to 100; defaults to 20."),
    }),
    outputSchema: z.strictObject({ items: z.array(municipalitySchema), ...matchFields, ...provenanceFields }),
    annotations,
  }, guarded("search_municipalities", ({ query, prefectureCode, excludeDesignatedCities, limit }) => ({
    ...api.searchMunicipalities(query, { prefectureCode, excludeDesignatedCities, limit }), attribution: ATTRIBUTION,
  })));

  server.registerTool("search_prefectures", {
    title: "都道府県を名前で検索 / Search prefectures",
    description: "Search Japan's prefectures by name, kana, or romaji, for example \"岩手県\", \"いわて\", or \"Iwate\".",
    inputSchema: z.strictObject({ query: query.describe("Prefecture name, kana, or romaji; 1 to 100 characters.") }),
    outputSchema: z.strictObject({ items: z.array(prefectureSchema), ...matchFields, ...provenanceFields }),
    annotations,
  }, guarded("search_prefectures", ({ query }) => ({ ...api.searchPrefectures(query), attribution: ATTRIBUTION })));

  server.registerTool("get_municipality", {
    title: "市区町村をコードで取得 / Get municipality",
    description: "Look up one Japanese municipality or ward by its five-digit code. A missing code returns item: null.",
    inputSchema: z.strictObject({ code: code5.describe("Five-digit municipality code including a leading zero, for example \"03201\".") }),
    outputSchema: z.strictObject({ item: municipalitySchema.nullable(), ...provenanceFields }), annotations,
  }, guarded("get_municipality", ({ code }) => {
    const found = api.getMunicipality(code);
    const fallback = api.listMunicipalities(code.slice(0, 2));
    return { item: found?.item ?? null, source: found?.source ?? fallback.source, asOf: found?.asOf ?? fallback.asOf, attribution: ATTRIBUTION };
  }));

  server.registerTool("get_prefecture", {
    title: "都道府県をコードで取得 / Get prefecture",
    description: "Look up one Japanese prefecture by its two-digit code. A missing code returns item: null.",
    inputSchema: z.strictObject({ code: code2.describe("Two-digit prefecture code including a leading zero, for example \"03\".") }),
    outputSchema: z.strictObject({ item: prefectureSchema.nullable(), ...provenanceFields }), annotations,
  }, guarded("get_prefecture", ({ code }) => {
    const found = api.getPrefecture(code);
    const fallback = api.listPrefectures();
    return { item: found?.item ?? null, source: found?.source ?? fallback.source, asOf: found?.asOf ?? fallback.asOf, attribution: ATTRIBUTION };
  }));

  server.registerTool("list_municipalities", {
    title: "都道府県の市区町村一覧 / List municipalities",
    description: "List municipalities and wards in one prefecture. Items contain only code, name, nameKana, and municipalityType; use get_municipality for full details.",
    inputSchema: z.strictObject({
      prefectureCode: code2.describe("Two-digit prefecture code including a leading zero, for example \"01\"."),
      excludeDesignatedCities: z.boolean().optional().describe("Set true to omit designated-city parent entries while retaining their wards."),
    }),
    outputSchema: z.strictObject({ items: z.array(municipalityListItemSchema), ...provenanceFields }), annotations,
  }, guarded("list_municipalities", ({ prefectureCode, excludeDesignatedCities }) => {
    const result = api.listMunicipalities(prefectureCode, { excludeDesignatedCities });
    return {
      ...result,
      items: result.items.map(({ code, name, nameKana, municipalityType }) => ({ code, name, nameKana, municipalityType })),
      attribution: ATTRIBUTION,
    };
  }));

  server.registerTool("list_prefectures", {
    title: "都道府県一覧 / List prefectures",
    description: "List all 47 Japanese prefectures with codes, names, readings, romaji, and representative coordinates.",
    inputSchema: z.strictObject({}),
    outputSchema: z.strictObject({ items: z.array(prefectureSchema), ...provenanceFields }), annotations,
  }, guarded("list_prefectures", () => ({ ...api.listPrefectures(), attribution: ATTRIBUTION })));

  return server;
}
