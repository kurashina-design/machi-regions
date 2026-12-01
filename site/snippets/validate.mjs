import { getMunicipality } from "@kurashina-design/machi-regions";

function check(code) {
  if (!/^[0-9]{5}$/.test(code)) return "format: five ASCII digits expected";
  const found = getMunicipality(code);
  return found ? `ok: ${found.item.name}` : "unknown: not a current municipality";
}

// Codes as they might come from a spreadsheet or an old database.
for (const code of ["03201", "3201", "２２１００", "13100", "12345"]) console.log(code, check(code));
