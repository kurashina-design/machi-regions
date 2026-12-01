import { searchMunicipalities } from "@kurashina-design/machi-regions";

// Use the first item only when it is the one exact match.
function uniqueCode(result) {
  const unique = result.items.length > 0 && result.topMatchType === "exact" && result.topMatchCount === 1;
  return unique ? result.items[0].code : null;
}

const result = searchMunicipalities("伊達市");
console.log(uniqueCode(result) ?? "ask the user");
for (const m of result.items.slice(0, result.topMatchCount)) console.log(m.code, m.prefectureCode, m.name);

// Narrow the search to Fukushima (07).
console.log(uniqueCode(searchMunicipalities("伊達市", { prefectureCode: "07" })));
