<script setup lang="ts">
import { searchMunicipalities } from "@kurashina-design/machi-regions";

// Different ways people write the same places. Each one finds the official ABR name.
const queries = [
  "粕屋郡粕屋町", // registered county variant of 糟屋郡
  "ふくおかけん かすやまち", // prefecture and name in hiragana
  "ｶｽﾔﾏﾁ", // half-width katakana
  "竜ケ崎市", // registered variant of 龍ケ崎市
  "塩釜市", // registered variant of 塩竈市
  "鎌ヶ谷市", // small ヶ is the same as ケ
  "上の国町", // の is the same as ノ in names
  "Chūō-ku", // romaji with macrons
  "chuo ku", // romaji without them
  "  紫波 町 ", // spaces anywhere are ignored
];

const rows = queries.map((query) => {
  const result = searchMunicipalities(query, { limit: 1 });
  return { query, result, first: result.items[0] };
});

// Site helper: shows these values live next to the demo.
useDemoState({ first: rows[0]!.result });
</script>

<template>
  <div class="overflow-x-auto">
    <table class="w-full text-sm">
      <thead class="text-left text-xs text-muted">
        <tr>
          <th class="py-2 pr-3">
            Query
          </th>
          <th class="py-2 pr-3">
            First match
          </th>
          <th class="py-2">
            Type · count
          </th>
        </tr>
      </thead>
      <tbody class="divide-y divide-default">
        <tr
          v-for="row in rows"
          :key="row.query"
        >
          <td class="py-2 pr-3">
            <code class="whitespace-pre">{{ JSON.stringify(row.query) }}</code>
          </td>
          <td class="py-2 pr-3">
            <span v-if="row.first">{{ row.first.name }} <code class="text-xs text-muted">{{ row.first.code }}</code></span>
            <span
              v-else
              class="text-muted"
            >—</span>
          </td>
          <td class="py-2 text-xs text-muted">
            {{ row.result.topMatchType }} · {{ row.result.topMatchCount }}
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
