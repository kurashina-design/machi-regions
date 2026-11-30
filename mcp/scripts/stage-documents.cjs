const { copyFileSync, existsSync, statSync } = require("node:fs");
const { join, resolve } = require("node:path");

const packageRoot = resolve(__dirname, "..");
const repositoryRoot = resolve(packageRoot, "..");

for (const name of ["LICENSE", "LICENSING.md", "NOTICE"]) {
  const source = join(repositoryRoot, name);
  if (!existsSync(source) || statSync(source).size === 0) {
    throw new Error(`Required repository document is missing or empty: ${source}`);
  }
  copyFileSync(source, join(packageRoot, name));
}
