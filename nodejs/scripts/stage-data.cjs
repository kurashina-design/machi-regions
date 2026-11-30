const { copyFileSync, mkdirSync } = require("node:fs");
const { resolve } = require("node:path");

const root = resolve(__dirname, "../..");
const dataDirectory = resolve(__dirname, "../data");
mkdirSync(dataDirectory, { recursive: true });
for (const name of ["regions.json", "search-aliases.json"]) {
  copyFileSync(resolve(root, "data", name), resolve(dataDirectory, name));
}
// npm のパッケージに、ライセンス・適用範囲・出典の文書を同梱する。
for (const name of ["LICENSE", "LICENSING.md", "NOTICE"]) {
  copyFileSync(resolve(root, name), resolve(__dirname, "..", name));
}
