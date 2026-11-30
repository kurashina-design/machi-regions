const assert = require("node:assert/strict");
const { test } = require("node:test");
const { inspect } = require("node:util");
const api = require("@kurashina-design/machi-regions");
const cases = require("../../tests/api-cases.json");

for (const { function: name, args = [], options, checks } of cases) {
  const parameters = options ? [...args, options] : args;
  test(`${name} ${JSON.stringify(parameters)}`, () => {
    const result = api[name](...parameters);
    for (const { path, equals, missing, codes } of checks) {
      const value = path.reduce((object, key) => object[key], result);
      if (codes) {
        assert.deepEqual(value.map(({ code }) => code), codes, JSON.stringify(path));
      } else {
        assert.deepEqual(value, missing ? undefined : equals, JSON.stringify(path));
      }
    }
  });
}

test("prefecture code index displays its entries as a plain object", () => {
  const { byCode } = api.prefecturesByCode();
  assert.equal(inspect(byCode), inspect({ ...byCode }));
  assert.equal(byCode["99"], undefined);
  assert.equal(byCode.toString, undefined);
  assert(Object.isFrozen(byCode));
});

test("search limit must be a signed 32-bit integer", () => {
  for (const limit of [1.5, Number.NaN, Number.POSITIVE_INFINITY, true, "3", 3n]) {
    assert.throws(() => api.searchMunicipalities("伊達市", { limit }), TypeError, String(limit));
  }
  for (const limit of [2147483648, -2147483649]) {
    assert.throws(() => api.searchMunicipalities("伊達市", { limit }), RangeError, String(limit));
  }
  assert.equal(api.searchMunicipalities("伊達市", { limit: 1.0 }).items.length, 1);
  assert.equal(api.searchMunicipalities("伊達市", { limit: null }).items.length, 2);
  assert.equal(api.searchMunicipalities("伊達市", { limit: 2147483647 }).totalMatches, 2);
});

test("search treats a null prefecture code as no filter", () => {
  assert.equal(api.searchMunicipalities("伊達市", { prefectureCode: null }).totalMatches, 2);
});

test("search checks options before the query", () => {
  assert.throws(() => api.searchMunicipalities("", { limit: 1.5 }), TypeError);
});

test("search ignores non-string queries", () => {
  for (const query of [undefined, null, 3, ["盛岡市"]]) {
    assert.deepEqual(api.searchMunicipalities(query).items, []);
    assert.equal(api.searchPrefectures(query).totalMatches, 0);
  }
});

test("search items are the lookup items and are frozen", () => {
  const { items } = api.searchMunicipalities("盛岡市");
  assert.equal(items[0], api.getMunicipality("03201").item);
  assert(Object.isFrozen(items));
});
