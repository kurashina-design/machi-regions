// The package is CommonJS. Check that ES module consumers get every function as a named import.
import assert from "node:assert/strict";
import test from "node:test";
import * as api from "@kurashina-design/machi-regions";
import { getMunicipality, searchMunicipalities } from "@kurashina-design/machi-regions";

test("named imports from an ES module", () => {
  for (const name of [
    "listPrefectures", "prefecturesByCode", "listMunicipalities", "getPrefecture",
    "getPrefectureWithMunicipalities", "getMunicipality", "searchPrefectures", "searchMunicipalities",
  ]) {
    assert.equal(typeof api[name], "function", name);
  }
  assert.equal(getMunicipality("03201")?.item.name, "盛岡市");
  assert.equal(searchMunicipalities("紫波町").items[0]?.code, "03321");
});
