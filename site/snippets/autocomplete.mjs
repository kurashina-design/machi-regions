import { searchMunicipalities } from "@kurashina-design/machi-regions";

// Suggestions for a search box, best match first.
const result = searchMunicipalities("ちゅうお", { limit: 3 });
for (const m of result.items) console.log(m.code, m.name, m.nameRomaji);
console.log(`and ${result.totalMatches - result.items.length} more`);
